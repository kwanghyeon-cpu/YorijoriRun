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
}
