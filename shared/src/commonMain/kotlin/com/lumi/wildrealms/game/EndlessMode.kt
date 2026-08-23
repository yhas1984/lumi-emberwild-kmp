package com.lumi.wildrealms.game

import kotlin.math.pow

/**
 * Post-boss infinite mode: multipliers keep growing with every extra minute,
 * and the final score rewards deep runs.
 */
object EndlessMode {

    data class Scaling(val enemyHpMult: Double, val enemyDmgMult: Double, val intervalMult: Double)

    /**
     * @param extraSeconds seconds survived past the 5-minute boss kill.
     */
    fun scaling(extraSeconds: Double): Scaling {
        val m = (extraSeconds / 60.0).coerceAtLeast(0.0)
        val hp = 1.0 * Math.pow(1.35, m)
        val dmg = 1.0 * Math.pow(1.15, m)
        val interval = 1.0 / Math.pow(1.12, m)
        return Scaling(hp, dmg, interval)
    }

    /** Score formula shared by leaderboard entries. */
    fun score(timeSeconds: Double, kills: Int, victory: Boolean, endlessMinutes: Double): Long {
        val base = timeSeconds.toLong() * 10 + kills.toLong() * 25 + (if (victory) 5000L else 0L)
        val bonus = (endlessMinutes * 1000).toLong()
        return base + bonus
    }
}
