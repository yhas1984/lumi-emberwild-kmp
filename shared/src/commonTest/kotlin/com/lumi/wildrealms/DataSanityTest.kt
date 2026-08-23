package com.lumi.wildrealms

import com.lumi.wildrealms.data.Abilities
import com.lumi.wildrealms.data.AbilityId
import com.lumi.wildrealms.data.Difficulties
import com.lumi.wildrealms.data.DifficultyId
import com.lumi.wildrealms.data.Enemies
import com.lumi.wildrealms.data.abilityValue
import com.lumi.wildrealms.data.allAbilitiesMaxed
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DataSanityTest {

    @Test
    fun everyAbilityHasExactlyFiveLevelsPerStat() {
        for (def in Abilities.ALL.values) {
            for ((_, arr) in def.values) {
                assertEquals(5, arr.size, def.id.name)
            }
        }
        assertEquals(10, Abilities.ALL.size)
    }

    @Test
    fun abilityValueClampsOutOfRangeLevels() {
        val maxed = abilityValue(Abilities.fireOrb, "damage", 9)
        assertEquals(abilityValue(Abilities.fireOrb, "damage", 5), maxed)
        assertEquals(abilityValue(Abilities.fireOrb, "damage", 0), abilityValue(Abilities.fireOrb, "damage", 1))
    }

    @Test
    fun allAbilitiesMaxedRequiresEveryAbilityAtFive() {
        assertTrue(allAbilitiesMaxed { 5 })
        assertFalse(allAbilitiesMaxed { if (it == AbilityId.fireOrb) 4 else 5 })
    }

    @Test
    fun difficultiesAreStrictlyIncreasing() {
        val tiers = Difficulties.ALL
        assertEquals(listOf("normal", "hard", "nightmare", "infernal"), tiers.map { it.id.name })
        for (i in 1 until tiers.size) {
            val prev = tiers[i - 1]
            val cur = tiers[i]
            assertTrue(cur.enemyHp > prev.enemyHp)
            assertTrue(cur.enemyDmg > prev.enemyDmg)
            assertTrue(cur.bossHp > prev.bossHp)
            assertTrue(cur.spawnInterval < prev.spawnInterval)
        }
    }

    @Test
    fun difficultyByIdFallsBackToNormalAndClampsUnlocked() {
        assertEquals(Difficulties.normal, Difficulties.byId(null))
        assertEquals(Difficulties.normal, Difficulties.byId(DifficultyId.normal))
        assertEquals(Difficulties.hard, Difficulties.byId(DifficultyId.hard))
        assertEquals(3, Difficulties.clampUnlocked(99))
        assertEquals(0, Difficulties.clampUnlocked(-5))
    }

    @Test
    fun enemiesCatalogHasSixEntries() {
        assertEquals(6, Enemies.ALL.size)
        assertTrue(Enemies.ALL.keys.containsAll(EnemyId.entries))
    }
}
