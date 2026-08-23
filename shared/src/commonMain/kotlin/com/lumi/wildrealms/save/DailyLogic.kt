package com.lumi.wildrealms.save

import com.lumi.wildrealms.core.Rng

data class DailyRewardDef(val day: Int, val type: String, val amount: Int)

val DAILY_REWARDS: List<DailyRewardDef> = listOf(
    DailyRewardDef(1, "coins", 50),
    DailyRewardDef(2, "coins", 75),
    DailyRewardDef(3, "chest", 1),
    DailyRewardDef(4, "coins", 100),
    DailyRewardDef(5, "gems", 5),
    DailyRewardDef(6, "chest", 2),
    DailyRewardDef(7, "chest", 3),
)

data class DailyClaimResult(
    val canClaim: Boolean,
    val rewardIndex: Int,
    val nextStreak: Int,
    val reward: DailyRewardDef?,
    val alreadyClaimedToday: Boolean,
)

/**
 * Pure daily-claim decision (port of dailyLogic.computeDailyClaim).
 * One missed day is forgiven; two or more reset the streak.
 */
object DailyLogic {
    fun computeDailyClaim(lastClaimDayKey: String, streak: Int, todayKey: String, alreadyClaimed: Boolean): DailyClaimResult {
        if (alreadyClaimedToday || lastClaimDayKey == todayKey) {
            return DailyClaimResult(false, (streak - 1).coerceIn(0, 6), streak, null, alreadyClaimedToday)
        }
        val dayNumber = (streak % 7) + 1
        val nextStreak: Int
        if (lastClaimDayKey.isEmpty()) {
            nextStreak = 1
        } else {
            val diff = daysBetween(lastClaimDayKey, todayKey)
            nextStreak = when {
                diff <= 0 -> streak // same day or clock anomaly
                diff == 1 -> streak + 1
                diff == 2 -> streak + 1 // grace: one missed day forgiven
                else -> 1 // chain broken
            }
        }
        val idx = (nextStreak - 1).coerceIn(0, 6)
        return DailyClaimResult(true, idx, nextStreak, DAILY_REWARDS[idx], false)
    }

    /** Days between two YYYY-MM-DD keys. */
    fun daysBetween(fromKey: String, toKey: String): Int {
        val from = parseDay(fromKey) ?: return -1
        val to = parseDay(toKey) ?: return -1
        return ((to - from) / 86_400_000L).toInt()
    }

    fun todayKey(epochMillis: Long): String {
        val days = epochMillis / 86_400_000L
        val y = days / 365 - 0 // simplified ISO conversion below
        return epochToIso(days)
    }

    private fun epochToIso(days: Long): String {
        var d = days
        var year = 1970L
        while (d >= daysInYear(year)) { d -= daysInYear(year); year += 1 }
        while (d < 0) { year -= 1; d += daysInYear(year) }
        val leap = isLeap(year)
        val lengths = intArrayOf(31, if (leap) 29 else 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
        var month = 0
        while (d >= lengths[month]) { d -= lengths[month]; month += 1 }
        val mStr = (month + 1).toString().padStart(2, '0')
        val dStr = (d + 1).toString().padStart(2, '0')
        return "$year-$mStr-$dStr"
    }

    private fun daysInYear(year: Long): Long = if (isLeap(year)) 366 else 365
    private fun isLeap(year: Long): Boolean = (year % 4 == 0L && year % 100 != 0L) || year % 400 == 0L

    /** Parses a YYYY-MM-DD key to epoch millis; null when malformed. */
    fun parsePublic(key: String): Long? = parseDay(key)

    private fun parseDay(key: String): Long? {
        val parts = key.split("-")
        if (parts.size != 3) return null
        val y = parts[0].toLongOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        val d = parts[2].toLongOrNull() ?: return null
        var days = 0L
        var year = 1970L
        while (year < y) { days += daysInYear(year); year += 1 }
        val lengths = intArrayOf(31, if (isLeap(y)) 29 else 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
        for (i in 0 until (m - 1)) days += lengths[i]
        days += d - 1
        return days * 86_400_000L
    }
}