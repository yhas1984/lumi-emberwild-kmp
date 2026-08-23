package com.lumi.wildrealms

import com.lumi.wildrealms.save.DailyLogic
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DailyLogicTest {

    @Test
    fun firstClaimStartsStreakOne() {
        val r = DailyLogic.computeDailyClaim("", 0, "2026-08-22", alreadyClaimed = false)
        assertTrue(r.canClaim)
        assertEquals(1, r.nextStreak)
        assertEquals(50, r.reward?.amount)
    }

    @Test
    fun consecutiveDayAdvancesStreak() {
        val r = DailyLogic.computeDailyClaim("2026-08-21", 3, "2026-08-22", alreadyClaimed = false)
        assertTrue(r.canClaim)
        assertEquals(4, r.nextStreak)
    }

    @Test
    fun graceDayForgivesOneMiss() {
        val r = DailyLogic.computeDailyClaim("2026-08-20", 3, "2026-08-22", alreadyClaimed = false)
        assertTrue(r.canClaim)
        assertEquals(4, r.nextStreak)
    }

    @Test
    fun twoMissedDaysBreakChain() {
        val r = DailyLogic.computeDailyClaim("2026-08-19", 5, "2026-08-22", alreadyClaimed = false)
        assertTrue(r.canClaim)
        assertEquals(1, r.nextStreak)
    }

    @Test
    fun sameDayIsAlreadyClaimed() {
        val r = DailyLogic.computeDailyClaim("2026-08-22", 4, "2026-08-22", alreadyClaimed = true)
        assertFalse(r.canClaim)
        assertTrue(r.alreadyClaimedToday)
    }

    @Test
    fun dayKeyConversionRoundTrips() {
        val key = DailyLogic.todayKey(0L)
        assertEquals("1970-01-01", key)
        assertEquals(0L, DailyLogic.parsePublic(key))
    }
}