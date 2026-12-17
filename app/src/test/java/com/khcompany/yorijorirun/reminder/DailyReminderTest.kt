package com.khcompany.yorijorirun.reminder

import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyReminderTest {
    private val seoul = ZoneId.of("Asia/Seoul")
    private fun at(y: Int, mo: Int, d: Int, h: Int, mi: Int = 0) = ZonedDateTime.of(y, mo, d, h, mi, 0, 0, seoul).toInstant().toEpochMilli()

    @Test
    fun nextReminderIsTodayAtSevenOrTomorrow() {
        assertEquals(at(2026, 12, 17, 19), DailyReminder.nextReminderAt(at(2026, 12, 17, 8), seoul))
        assertEquals(at(2026, 12, 18, 19), DailyReminder.nextReminderAt(at(2026, 12, 17, 19), seoul))
        assertEquals(at(2026, 12, 18, 19), DailyReminder.nextReminderAt(at(2026, 12, 17, 23, 30), seoul))
        assertEquals(at(2027, 1, 1, 19), DailyReminder.nextReminderAt(at(2026, 12, 31, 20), seoul))
    }

    @Test
    fun remindsOnlyWhenTodaysChallengeWasNotRun() {
        assertTrue(DailyReminder.shouldRemind(null, 0, "20261217"))
        assertTrue("yesterday's run doesn't count", DailyReminder.shouldRemind("20261216", 900, "20261217"))
        assertFalse(DailyReminder.shouldRemind("20261217", 900, "20261217"))
    }
}
