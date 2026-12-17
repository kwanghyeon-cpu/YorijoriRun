package com.khcompany.yorijorirun.game

import android.content.Context
import android.content.SharedPreferences

/**
 * Where today's goal and the play streak ([DailyState]) are kept: the game's preferences file. Shared by
 * GameSessionViewModel (writes after each run) and the home-screen widget (reads). The "daily_*" keys in
 * the same file belong to the daily challenge's best, so these use "goal_*".
 */
object DailyPrefs {
    const val PREFS_NAME = "yorijori_run_prefs"
    private const val KEY_GOAL_DAY = "goal_day"
    private const val KEY_GOAL_BEST = "goal_best"
    private const val KEY_STREAK_DAY = "streak_day"
    private const val KEY_STREAK = "streak"
    private const val KEY_BEST_STREAK = "best_streak"

    fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun read(prefs: SharedPreferences) = DailyState(
        day = prefs.getLong(KEY_GOAL_DAY, -1L),
        best = prefs.getInt(KEY_GOAL_BEST, 0),
        streakDay = prefs.getLong(KEY_STREAK_DAY, -1L),
        streak = prefs.getInt(KEY_STREAK, 0),
        bestStreak = prefs.getInt(KEY_BEST_STREAK, 0),
    )

    fun write(prefs: SharedPreferences, state: DailyState) {
        prefs.edit()
            .putLong(KEY_GOAL_DAY, state.day)
            .putInt(KEY_GOAL_BEST, state.best)
            .putLong(KEY_STREAK_DAY, state.streakDay)
            .putInt(KEY_STREAK, state.streak)
            .putInt(KEY_BEST_STREAK, state.bestStreak)
            .apply()
    }
}
