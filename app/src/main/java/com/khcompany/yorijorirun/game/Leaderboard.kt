package com.khcompany.yorijorirun.game

data class LeaderboardEntry(
    val name: String,
    val score: Int,
    /** The character the run was played with (GameCatalog car id); null for entries from app 1.1.1 and older. */
    val ride: String? = null,
)

/** Which ranking: all time, this week (keyed by its Monday), or one day's challenge (keyed by the day). */
enum class BoardKind { ALL_TIME, WEEKLY, DAILY }

data class Board(val kind: BoardKind, val key: String = "") {
    companion object {
        val ALL_TIME = Board(BoardKind.ALL_TIME)
        fun weekly(nowMillis: Long = System.currentTimeMillis()) = Board(BoardKind.WEEKLY, ChallengeCalendar.weekKey(nowMillis))
        fun daily(dayKey: String) = Board(BoardKind.DAILY, dayKey)
    }
}

interface LeaderboardRepository {
    suspend fun fetchTopScores(board: Board, limit: Int = 10): List<LeaderboardEntry>

    /**
     * Records that a run has started (firestore.rules times scores against it) and returns its id, or null
     * when the server could not be reached. [dayKey] is the daily challenge's day, null for a normal run.
     */
    suspend fun startRun(ride: String, dayKey: String?): String?

    /**
     * Adds the score to each of [boards]. With a [runId] the entries are run-backed; without one only the
     * all-time board can take it (as a plain {name, score}, accepted for a while for older apps).
     * Throws only when the score landed on none of the boards.
     */
    suspend fun submitScore(name: String, score: Int, ride: String, runId: String?, boards: List<Board>)
}

object LeaderboardRules {
    const val TOP = 10

    /** The name as it is stored: trimmed, at most 12 characters, "PLAYER" when blank. */
    fun cleanName(name: String): String = name.trim().take(12).ifBlank { "PLAYER" }

    /** True if [score] would land inside a board whose current top entries are [top]. */
    fun qualifies(top: List<LeaderboardEntry>, score: Int, limit: Int = TOP): Boolean =
        score > 0 && (top.size < limit || score > top.last().score)

    /** Points still missing to enter a full top [limit], or null when it already qualifies or the board isn't full. */
    fun pointsToTop(top: List<LeaderboardEntry>, score: Int, limit: Int = TOP): Int? =
        if (top.size >= limit && score <= top.last().score) top.last().score - score + 1 else null
}
