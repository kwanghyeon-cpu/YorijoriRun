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
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

private const val TAG = "Leaderboard"

private const val PREFS_NAME = "yorijori_run_prefs"
private const val KEY_HIGH_SCORE = "highway_high_score"
private const val KEY_GAMES_PLAYED = "games_played"
private const val KEY_PLAYS_DAY = "plays_day"
private const val KEY_PLAYS_TODAY = "plays_today"
private const val KEY_DAILY_DAY = "daily_day"
private const val KEY_DAILY_BEST = "daily_best"

/** Show the game-over interstitial roughly this often, not on every single run. */
private const val INTERSTITIAL_EVERY_N_GAMES = 10

class GameSessionViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences(PREFS_NAME, Application.MODE_PRIVATE)

    val leaderboardRepository: LeaderboardRepository = FirestoreLeaderboardRepository()

    var selectedCityId by mutableStateOf(GameCatalog.cities.first().id)
    var selectedCarId by mutableStateOf(GameCatalog.cars.first().id)

    var highScore by mutableIntStateOf(prefs.getInt(KEY_HIGH_SCORE, 0))
        private set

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
        if (score > highScore) {
            highScore = score
            prefs.edit().putInt(KEY_HIGH_SCORE, score).apply()
        }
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
        playsToday += 1
        prefs.edit()
            .putInt(KEY_GAMES_PLAYED, gamesPlayed)
            .putString(KEY_PLAYS_DAY, todayKey())
            .putInt(KEY_PLAYS_TODAY, playsToday)
            .apply()
        return gamesPlayed % INTERSTITIAL_EVERY_N_GAMES == 0
    }

    /** The boards a finished run is ranked on: today's challenge, or all time plus this week. */
    fun boardsForCurrentRun(): List<Board> {
        val challenge = daily
        return if (challenge != null) listOf(Board.daily(challenge.dayKey)) else listOf(Board.ALL_TIME, Board.weekly())
    }

    /** Submits [lastRunScore] to [boards]; [onDone] runs afterwards either way (the leaderboard screen opens). */
    fun submitToLeaderboard(name: String, boards: List<Board>, onDone: () -> Unit) {
        val score = lastRunScore
        val ride = currentRideId
        viewModelScope.launch {
            runStartJob?.join()
            try {
                // Shown highlighted even if one board refused it.
                justSubmittedName = LeaderboardRules.cleanName(name)
                leaderboardRepository.submitScore(name, score, ride, currentRunId, boards)
            } catch (e: Exception) {
                Log.e(TAG, "submitScore failed", e)
            }
            onDone()
        }
    }

    /** Call before navigating to the leaderboard without submitting a new score. */
    fun clearJustSubmitted() {
        justSubmittedName = null
    }
}
