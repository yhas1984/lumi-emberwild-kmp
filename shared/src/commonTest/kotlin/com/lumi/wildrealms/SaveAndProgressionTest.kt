package com.lumi.wildrealms

import com.lumi.wildrealms.game.Onboarding
import com.lumi.wildrealms.save.AccountProgression
import com.lumi.wildrealms.save.SaveData
import com.lumi.wildrealms.save.SaveManagerLite
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AccountProgressionTest {

    @Test
    fun xpAccumulatesUntilLevelUp() {
        val data = SaveData()
        val ups = AccountProgression.applyXp(data, 9)
        assertEquals(0, ups.size)
        assertEquals(9, data.account.xp)
        // Level 1 -> 2 cuesta 10.
        val ups2 = AccountProgression.applyXp(data, 5)
        assertEquals(1, ups2.size)
        assertEquals(2, data.account.level)
        assertEquals(4, data.account.xp)
    }

    @Test
    fun levelUpGrantsGems() {
        val data = SaveData()
        AccountProgression.applyXp(data, 100) // sube varios niveles
        assertTrue(data.currency.gems >= 10, "level ups must grant gems")
        assertTrue(data.account.level > 1)
    }

    @Test
    fun zeroXpDoesNothing() {
        val data = SaveData()
        AccountProgression.applyXp(data, 0)
        assertEquals(1, data.account.level)
    }
}

class SaveMigrationTest {

    @Test
    fun migrateV2AddsDifficultyDefaults() {
        val mgr = SaveManagerLite()
        val raw = """{"saveVersion":2,"account":{"level":3,"xp":10},"currency":{"coins":55,"gems":7}}"""
        val d = mgr.loadFromJson(raw)
        assertEquals("normal", d.account.difficulty.name.lowercase())
        assertEquals(0, d.account.difficultyUnlocked)
        assertEquals(3, d.account.level)
        assertEquals(55, d.currency.coins)
    }

    @Test
    fun loadRawJsonObjectMigratesDefensively() {
        val mgr = SaveManagerLite()
        val d = mgr.load(
            kotlinx.serialization.json.buildJsonObject {
                put("saveVersion", kotlinx.serialization.json.JsonPrimitive(2))
                put("account", kotlinx.serialization.json.buildJsonObject {
                    put("level", kotlinx.serialization.json.JsonPrimitive(2))
                })
            }
        )
        assertEquals(com.lumi.wildrealms.data.DifficultyId.normal, d.account.difficulty)
        assertEquals(0, d.account.difficultyUnlocked)
    }

    @Test
    fun portFeedsGameCoreWithPersistedDifficulty() {
        val mgr = SaveManagerLite()
        val port = mgr.asPort()
        val core = com.lumi.wildrealms.game.GameCore(port)
        core.startRun()
        core.endRun(victory = true, time = 100.0)
        // Tras la primera victoria el save debe haber desbloqueado hard.
        assertEquals(1, mgr.data.account.difficultyUnlocked)
        assertEquals("hard", mgr.data.account.difficulty.name.lowercase())
    }
}

class OnboardingTest {

    private class MemStore : Onboarding.FlagStore {
        private val map = mutableMapOf<String, String>()
        override fun get(key: String): String? = map[key]
        override fun set(key: String, value: String) { map[key] = value }
    }

    @Test
    fun activatesOnlyOnFirstRun() {
        val store = MemStore()
        val ob = Onboarding(store)
        assertTrue(ob.beginRun())
        ob.dismiss()
        val second = Onboarding(store)
        assertEquals(false, second.beginRun())
    }
}
