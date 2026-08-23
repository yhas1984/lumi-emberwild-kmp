package com.lumi.wildrealms.game

import com.lumi.wildrealms.config.GAME

data class XpGain(val levelsGained: Int)

/** Pure level-up math over a run: XP in, levels out (port of XPSystem.collect). */
object XpLogic {
    fun addXp(run: RunState, gainedRaw: Double, xpGainMult: Double): XpGain {
        val gained = Math.round(gainedRaw * xpGainMult).toInt()
        run.xp += gained
        var gainedLevels = 0
        while (run.xp >= GAME.xpToNext(run.level)) {
            run.xp -= GAME.xpToNext(run.level)
            run.level += 1
            gainedLevels += 1
        }
        return XpGain(gainedLevels)
    }
}
