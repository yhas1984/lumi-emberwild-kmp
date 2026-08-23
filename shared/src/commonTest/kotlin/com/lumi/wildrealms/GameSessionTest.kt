package com.lumi.wildrealms

import com.lumi.wildrealms.data.AbilityId
import com.lumi.wildrealms.data.Difficulties
import com.lumi.wildrealms.game.GameSession
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GameSessionTest {

    private fun session(): GameSession = GameSession(Difficulties.normal)

    @Test
    fun runStartsAndSpawnsWaves() {
        val s = session()
        s.start()
        var spawnedAny = false
        // ~10s at 60fps steps.
        repeat(600) {
            s.step(16.67, 0.0, 0.0)
            if (s.sim.enemies.isNotEmpty()) spawnedAny = true
        }
        assertTrue(spawnedAny, "waves should spawn within 10s")
    }

    @Test
    fun bossBannerTriggersAtFiveMinutes() {
        val s = session()
        s.start()
        // Fast-forward to just before the boss.
        s.sim.time = GAME_BOSS_AT - 1.0
        s.step(16.67, 0.0, 0.0) // crosses into >= bossAt
        assertTrue(s.bannerRemaining > 0 || s.boss != null, "banner or boss should appear")
    }

    @Test
    fun killingBossFiresVictory() {
        val s = session()
        s.start()
        s.sim.time = GAME_BOSS_AT - 0.5
        var victory = false
        s.onVictory = { victory = true }
        // Advance past banner + spawn.
        repeat(400) { s.step(16.67, 0.0, 0.0); if (victory) return@repeat }
        val g = s.boss ?: return@repeat
        g.takeDamage(999999.0) // kill through the game's own defeat path
        repeat(200) { if (victory) return@repeat; s.step(16.67, 0.0, 0.0) }
        assertTrue(victory, "onVictory must fire after the golem dies")
    }

    @Test
    fun endlessScalingGrowsWithTime() {
        val early = com.lumi.wildrealms.game.EndlessMode.scaling(60.0)
        val late = com.lumi.wildrealms.game.EndlessMode.scaling(600.0)
        assertTrue(late.enemyHpMult > early.enemyHpMult)
        assertTrue(late.intervalMult < early.intervalMult)
    }

    @Test
    fun chooseAbilityAppliesAndResyncs() {
        val s = session()
        s.start()
        s.chooseAbility(AbilityId.fireOrb)
        assertEquals(1, s.core.abilityLevel(AbilityId.fireOrb))
        assertTrue(s.sim.stats.health > 0)
    }

    companion object { const val GAME_BOSS_AT = 300.0 }
}
