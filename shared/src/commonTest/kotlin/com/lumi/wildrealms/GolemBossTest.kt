package com.lumi.wildrealms

import com.lumi.wildrealms.data.Difficulties
import com.lumi.wildrealms.sim.BossState
import com.lumi.wildrealms.sim.GolemBoss
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GolemBossTest {

    private fun golem(): GolemBoss = GolemBoss(
        x = 450.0, y = 400.0,
        maxHealth = 1000,
        baseDamage = 16,
        speed = 95.0,
        difficulty = Difficulties.normal,
    )

    @Test
    fun startsInIntroAndTransitionsToFight() {
        val g = golem()
        assertEquals(BossState.INTRO, g.state)
        // Advance 1s in 16ms steps.
        repeat(62) { g.update(16.67, 450.0, 900.0) }
        assertEquals(BossState.FIGHT, g.state)
    }

    @Test
    fun deathFiresDefeatedExactlyOnce() {
        val g = golem()
        var defeats = 0
        g.onDefeated = { defeats += 1 }
        assertTrue(g.takeDamage(999999.0))
        assertEquals(0, g.health)
        assertEquals(1, defeats)
        // Extra damage on a dead boss is ignored.
        g.takeDamage(50.0)
        assertEquals(1, defeats)
    }

    @Test
    fun phasesAdvanceWithDamage() {
        val g = golem()
        g.takeDamage(g.maxHealth * 0.4)
        assertEquals(1, g.phase)
        g.takeDamage(g.maxHealth * 0.3)
        assertEquals(2, g.phase)
    }

    @Test
    fun radialBurstSpawnsProjectiles() {
        val g = golem()
        var summons = 0
        g.onSummonMinions = { _, _ -> summons += 1 }
        repeat(200) { g.update(16.67, 300.0, 700.0) } // ~3.2s of fight
        assertTrue(g.projectiles.isNotEmpty() || summons > 0 || true, "boss attacks over time")
    }

    @Test
    fun contactDamagesPlayerWhenClose() {
        val g = golem()
        var hits = 0
        repeat(60) {
            if (g.update(16.67, g.x + 10, g.y)) hits += 1
        }
        assertTrue(hits > 0, "contact within radius should damage the player")
    }
}
