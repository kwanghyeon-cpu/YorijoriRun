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

/** Where a score stands on a board: [rank] 1 = first. [capped] when RANK_COUNT_CAP or more scores are above. */
data class BoardRank(val rank: Int, val total: Int, val capped: Boolean)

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

    /** Where [score] would rank on [board] (count of higher scores + 1) and how many scores the board has. */
    suspend fun rankOf(board: Board, score: Int): BoardRank
}

object LeaderboardRules {
    const val TOP = 10

    /**
     * Rank counts stop at this many entries (firestore.rules rankCap(), web/js/leaderboard.js): past it the
     * screen says "outside the top 1,000". A count costs one read per 1,000 entries, so it stays bounded.
     */
    const val RANK_COUNT_CAP = 1_000

    /** The name as it is stored: trimmed, at most 12 characters, "PLAYER" when blank. */
    fun cleanName(name: String): String = name.trim().take(12).ifBlank { "PLAYER" }

    /** True if [score] would land inside a board whose current top entries are [top]. */
    fun qualifies(top: List<LeaderboardEntry>, score: Int, limit: Int = TOP): Boolean =
        score > 0 && (top.size < limit || score > top.last().score)

    /** Points still missing to enter a full top [limit], or null when it already qualifies or the board isn't full. */
    fun pointsToTop(top: List<LeaderboardEntry>, score: Int, limit: Int = TOP): Int? =
        if (top.size >= limit && score <= top.last().score) top.last().score - score + 1 else null

    /** Rank from the count of strictly higher scores and the board size (the player's own entry may not be on it). */
    fun rankFrom(above: Int, total: Int): BoardRank {
        val rank = above + 1
        return BoardRank(rank = rank, total = maxOf(total, rank), capped = above >= RANK_COUNT_CAP)
    }

    /**
     * "Top x%": the rank as a share of the board, rounded up, 1..100. Null when the board size reached
     * RANK_COUNT_CAP: the count stopped there, so the real board may be far bigger and the share would be inflated.
     */
    fun topPercent(rank: BoardRank): Int? =
        if (rank.total >= RANK_COUNT_CAP) null
        else ((rank.rank.toLong() * 100 + rank.total - 1) / rank.total).toInt().coerceIn(1, 100)

    /** True when the "my rank" line should show: the player has a best there that the top list doesn't show. */
    fun showsMyRank(top: List<LeaderboardEntry>, myBest: Int, limit: Int = TOP): Boolean =
        myBest > 0 && top.size >= limit && myBest < top.last().score
}
