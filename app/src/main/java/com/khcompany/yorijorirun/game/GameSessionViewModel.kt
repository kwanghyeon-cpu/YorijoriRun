package com.khcompany.yorijorirun.game

import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import java.text.SimpleDateFormat
import java.time.LocalDate
import com.khcompany.yorijorirun.widget.DailyGoalWidget
import java.util.Date
import java.util.Locale
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TAG = "Leaderboard"

private const val KEY_HIGH_SCORE = "highway_high_score"
private const val KEY_GAMES_PLAYED = "games_played"
private const val KEY_PLAYS_DAY = "plays_day"
private const val KEY_PLAYS_TODAY = "plays_today"
private const val KEY_DAILY_DAY = "daily_day"
private const val KEY_DAILY_BEST = "daily_best"
private const val KEY_WEEK = "week_key"
private const val KEY_WEEK_BEST = "week_best"
private const val KEY_CITY = "last_city"
private const val KEY_CAR = "last_car"

/** Give up waiting for a leaderboard send after this long (offline, Firestore just queues it). */
private const val SUBMIT_TIMEOUT_MS = 12_000L

/** Show the game-over interstitial roughly this often, not on every single run. */
private const val INTERSTITIAL_EVERY_N_GAMES = 10

class GameSessionViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = DailyPrefs.prefs(application)

    val leaderboardRepository: LeaderboardRepository = FirestoreLeaderboardRepository()

    // The last city and character are remembered, so after the first run PLAY goes straight to the path.
    var selectedCityId by mutableStateOf(GameCatalog.cityById(prefs.getString(KEY_CITY, null)).id)
    var selectedCarId by mutableStateOf(GameCatalog.carById(prefs.getString(KEY_CAR, null)).id)

    /** True once the player has picked a city and character at least once (they're saved from then on). */
    var hasSavedRide by mutableStateOf(prefs.contains(KEY_CITY) && prefs.contains(KEY_CAR))
        private set

    /** Call when a run starts from the character screen: remembers this city and character for next time. */
    fun saveRide() {
        prefs.edit().putString(KEY_CITY, selectedCityId).putString(KEY_CAR, selectedCarId).apply()
        hasSavedRide = true
    }

    var highScore by mutableIntStateOf(prefs.getInt(KEY_HIGH_SCORE, 0))
        private set

    /** Best normal run per character on this device (0 = none yet; runs before this existed aren't split). */
    var rideBests by mutableStateOf(GameCatalog.cars.associate { it.id to prefs.getInt(rideBestKey(it.id), 0) })
        private set

    private fun rideBestKey(rideId: String) = "best_ride_$rideId"

    /**
     * The daily challenge being played, or null for a normal run (city and character from the select
     * screens). Set by [startDaily] / [startNormal].
     */
    var daily by mutableStateOf<DailyChallenge?>(null)
        private set

    fun startNormal() {
        daily = null
    }

    /** Switches to today's challenge (fixed city, character and obstacle dice) and returns it. */
    fun startDaily(): DailyChallenge = DailyChallenge.today().also { daily = it }

    /** Today's challenge, for the home screen (recomputed when the day changes). */
    fun todaysChallenge(): DailyChallenge = DailyChallenge.today()

    /** Best score in today's daily challenge on this device (0 when not played today). */
    fun dailyBest(dayKey: String): Int =
        if (prefs.getString(KEY_DAILY_DAY, null) == dayKey) prefs.getInt(KEY_DAILY_BEST, 0) else 0

    /** The character the current run is played with. */
    val currentRideId: String get() = daily?.rideId ?: selectedCarId

    /** The current run's server id (see LeaderboardRepository.startRun), once the server has it. */
    private var currentRunId: String? = null
    private var runStartJob: Job? = null

    /** Call when a run (or a restart) begins: registers it on the server so its score can be ranked. */
    fun onRunStarted() {
        currentRunId = null
        runStartJob?.cancel()
        val ride = currentRideId
        val day = daily?.dayKey
        runStartJob = viewModelScope.launch {
            currentRunId = leaderboardRepository.startRun(ride, day)
        }
    }

    /** False when the run never reached the server, so it can only go on the all-time board (as a plain score). */
    val runIsRegistered: Boolean get() = currentRunId != null

    fun reportScore(score: Int) {
        lastRunScore = score
        val challenge = daily
        if (challenge != null) {
            if (score > dailyBest(challenge.dayKey)) {
                prefs.edit().putString(KEY_DAILY_DAY, challenge.dayKey).putInt(KEY_DAILY_BEST, score).apply()
            }
            return
        }
        val ride = currentRideId
        if (score > (rideBests[ride] ?: 0)) {
            rideBests = rideBests + (ride to score)
            prefs.edit().putInt(rideBestKey(ride), score).apply()
        }
        if (score > weeklyBest()) {
            prefs.edit().putString(KEY_WEEK, ChallengeCalendar.weekKey(System.currentTimeMillis())).putInt(KEY_WEEK_BEST, score).apply()
        }
        if (score > highScore) {
            highScore = score
            prefs.edit().putInt(KEY_HIGH_SCORE, score).apply()
        }
    }

    /** Best normal run this week (UTC, the weekly board's week) on this device. */
    private fun weeklyBest(): Int =
        if (prefs.getString(KEY_WEEK, null) == ChallengeCalendar.weekKey(System.currentTimeMillis())) prefs.getInt(KEY_WEEK_BEST, 0) else 0

    /** The player's best on [board] on this device, for the "my rank" line outside the TOP 10. */
    fun myBest(board: Board): Int = when (board.kind) {
        BoardKind.ALL_TIME -> highScore
        BoardKind.WEEKLY -> if (board.key == ChallengeCalendar.weekKey(System.currentTimeMillis())) weeklyBest() else 0
        BoardKind.DAILY -> dailyBest(board.key)
    }

    /** Score from the run that just ended, so the leaderboard flow can reference it after nav. */
    var lastRunScore by mutableIntStateOf(0)
        private set

    /** Name just submitted for [lastRunScore], so the leaderboard screen can highlight it. */
    var justSubmittedName by mutableStateOf<String?>(null)
        private set

    private var gamesPlayed = prefs.getInt(KEY_GAMES_PLAYED, 0)

    private fun todayKey(): String = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())

    /** Completed runs today (resets at local midnight); shown on the game-over screen. */
    var playsToday by mutableIntStateOf(
        if (prefs.getString(KEY_PLAYS_DAY, null) == todayKey()) prefs.getInt(KEY_PLAYS_TODAY, 0) else 0,
    )
        private set

    /** Call once per completed run. Returns true on every [INTERSTITIAL_EVERY_N_GAMES]th game. */
    fun onGameOverAndShouldShowInterstitial(): Boolean {
        gamesPlayed += 1
        // The app can stay open past midnight: start a new day's count then.
        if (prefs.getString(KEY_PLAYS_DAY, null) != todayKey()) playsToday = 0
        playsToday += 1
        prefs.edit()
            .putInt(KEY_GAMES_PLAYED, gamesPlayed)
            .putString(KEY_PLAYS_DAY, todayKey())
            .putInt(KEY_PLAYS_TODAY, playsToday)
            .apply()
        return gamesPlayed % INTERSTITIAL_EVERY_N_GAMES == 0
    }

    private var goalState = DailyPrefs.read(prefs)

    /** Today's goal, progress toward it and the play streak (see DailyGoals). */
    var goals by mutableStateOf(DailyGoals.view(goalState, LocalDate.now().toEpochDay()))
        private set

    /** True right after the run that met today's goal, for the game-over line. */
    var goalJustDone by mutableStateOf(false)
        private set

    /** Re-reads the day (the home screen can stay open past midnight). */
    fun refreshGoals() {
        goals = DailyGoals.view(goalState, LocalDate.now().toEpochDay())
    }

    /** Call at every game over, after [onGameOverAndShouldShowInterstitial] has counted the run. */
    fun recordRun(score: Int, seconds: Int, nearMisses: Int, water: Int) {
        val today = LocalDate.now().toEpochDay()
        val (state, justDone) = DailyGoals.record(goalState, today, RunStats(score, seconds, nearMisses, water, playsToday))
        goalState = state
        DailyPrefs.write(prefs, state)
        goals = DailyGoals.view(state, today)
        goalJustDone = justDone
        DailyGoalWidget.refresh(getApplication())
    }

    /** The boards a finished run is ranked on: today's challenge, or all time plus this week. */
    fun boardsForCurrentRun(): List<Board> {
        val challenge = daily
        return if (challenge != null) listOf(Board.daily(challenge.dayKey)) else listOf(Board.ALL_TIME, Board.weekly())
    }

    // A send that timed out is still queued by Firestore and goes through once the phone is back
    // online. A retry of the same score and name waits for that send instead of sending it twice.
    private var pendingSubmit: Deferred<Unit>? = null
    private var pendingKey: Pair<String, Int>? = null

    /**
     * Submits [lastRunScore] to [boards]. [onDone] runs once it landed on at least one board (the
     * leaderboard screen opens); [onFailed] runs when it landed nowhere, so the game-over screen can
     * say why and offer a retry.
     */
    fun submitToLeaderboard(name: String, boards: List<Board>, onDone: () -> Unit, onFailed: (Throwable) -> Unit) {
        val score = lastRunScore
        val ride = currentRideId
        val key = name to score
        val send = pendingSubmit?.takeIf { it.isActive && pendingKey == key }
            ?: viewModelScope.async {
                runStartJob?.join()
                leaderboardRepository.submitScore(name, score, ride, currentRunId, boards)
            }.also {
                pendingSubmit = it
                pendingKey = key
            }
        viewModelScope.launch {
            try {
                withTimeout(SUBMIT_TIMEOUT_MS) { send.await() }
                pendingSubmit = null
                justSubmittedName = LeaderboardRules.cleanName(name)
                onDone()
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "submitScore timed out", e)
                onFailed(e)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "submitScore failed", e)
                if (pendingSubmit === send) pendingSubmit = null
                onFailed(e)
            }
        }
    }

    /** Call before navigating to the leaderboard without submitting a new score. */
    fun clearJustSubmitted() {
        justSubmittedName = null
    }
}
