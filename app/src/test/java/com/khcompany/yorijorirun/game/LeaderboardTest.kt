package com.khcompany.yorijorirun.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LeaderboardTest {

    private fun board(vararg scores: Int) = scores.sortedDescending().mapIndexed { i, s -> LeaderboardEntry("P$i", s) }

    @Test
    fun qualifyingNeedsARoomySlotOrABetterScore() {
        assertTrue("an empty board always has room", LeaderboardRules.qualifies(emptyList(), 50))
        assertFalse("a zero score never qualifies", LeaderboardRules.qualifies(emptyList(), 0))
        val full = board(*IntArray(10) { 1000 + it })
        assertFalse(LeaderboardRules.qualifies(full, 50))
        assertFalse("a tie with the last place is not enough", LeaderboardRules.qualifies(full, 1000))
        assertTrue(LeaderboardRules.qualifies(full, 1001))
    }

    @Test
    fun pointsToTop_onlyForAFullBoardThatTheScoreMisses() {
        val full = board(*IntArray(10) { 1000 + it })
        assertEquals(951, LeaderboardRules.pointsToTop(full, 50))
        assertNull(LeaderboardRules.pointsToTop(full, 5000))
        assertNull(LeaderboardRules.pointsToTop(board(10, 20), 5))
    }

    @Test
    fun namesAreTrimmedAndCapped() {
        assertEquals("PLAYER", LeaderboardRules.cleanName("   "))
        assertEquals("ABCDEFGHIJKL", LeaderboardRules.cleanName("  ABCDEFGHIJKLMNOP "))
    }

    @Test
    fun weeklyBoardIsKeyedByItsMonday() {
        assertEquals(BoardKind.WEEKLY, Board.weekly(0L).kind)
        assertEquals("19691229", Board.weekly(0L).key) // 1970-01-01 was a Thursday
    }

    @Test
    fun rankComesFromTheScoresAbove_percentRoundsUp() {
        val r = LeaderboardRules.rankFrom(56, 470)
        assertEquals(BoardRank(57, 470, false), r)
        assertEquals(13, LeaderboardRules.topPercent(r))
        assertEquals(1, LeaderboardRules.topPercent(LeaderboardRules.rankFrom(0, 999)))
        // The board count stops at the cap: no share then, it would be inflated (500th of 5,000 is not "top 50%").
        assertNull(LeaderboardRules.topPercent(LeaderboardRules.rankFrom(0, 1000)))
        assertNull(LeaderboardRules.topPercent(LeaderboardRules.rankFrom(499, 1000)))
        // The player's own entry may not be on the board yet: total is at least the rank.
        assertEquals(10, LeaderboardRules.rankFrom(9, 5).total)
        assertEquals(100, LeaderboardRules.topPercent(LeaderboardRules.rankFrom(9, 5)))
        assertTrue(LeaderboardRules.rankFrom(LeaderboardRules.RANK_COUNT_CAP, LeaderboardRules.RANK_COUNT_CAP).capped)
        assertTrue(!LeaderboardRules.rankFrom(LeaderboardRules.RANK_COUNT_CAP - 1, 5_000).capped)
        assertEquals(1_000, LeaderboardRules.RANK_COUNT_CAP)
    }

    @Test
    fun myRankLineShowsOnlyForABestBelowAFullTop10() {
        val full = board(1000, 900, 800, 700, 600, 500, 400, 300, 200, 100)
        assertTrue(LeaderboardRules.showsMyRank(full, 50))
        assertFalse("already on the list", LeaderboardRules.showsMyRank(full, 100))
        assertFalse("no best yet", LeaderboardRules.showsMyRank(full, 0))
        assertFalse("the list isn't full", LeaderboardRules.showsMyRank(board(1000, 900), 50))
    }
}
