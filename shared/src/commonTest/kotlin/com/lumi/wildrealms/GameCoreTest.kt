package com.lumi.wildrealms

import com.lumi.wildrealms.data.DifficultyId
import com.lumi.wildrealms.game.GameCore
import com.lumi.wildrealms.game.XpLogic
import com.lumi.wildrealms.save.SaveData
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GameCoreTest {

    private class FakeSave(var difficulty: DifficultyId? = null, var unlocked: Int = 0) : GameCore.SavePort {
        var xp = 0
        var runs = 0
        var best = 0
        var gems = 0
        override fun currentDifficultyId(): DifficultyId? = difficulty
        override fun difficultyUnlockedIndex(): Int = unlocked
        override fun update(transform: (GameCore.SaveWriter) -> Unit) {
            val w = object : GameCore.SaveWriter {
                override fun setDifficulty(id: DifficultyId) { difficulty = id }
                override fun setDifficultyUnlocked(index: Int) { unlocked = index }
                override fun addAccountXp(amount: Int) { xp += amount }
                override fun addTotalRuns() { runs += 1 }
                override fun bumpBestTime(seconds: Int) { if (seconds > best) best = seconds }
                override fun addGems(amount: Int) { gems += amount }
            }
            transform(w)
        }
    }

    @Test
    fun abilityLevelClampsAtFive() {
        val core = GameCore(FakeSave())
        core.startRun()
        repeat(8) { core.addAbility(AbilityId.fireOrb) }
        assertEquals(5, core.abilityLevel(AbilityId.fireOrb))
    }

    @Test
    fun firstVictoryUnlocksAndSelectsHard() {
        val save = FakeSave(difficulty = DifficultyId.normal, unlocked = 0)
        val core = GameCore(save)
        core.startRun()
        val result = core.endRun(victory = true, time = 300.0)
        assertEquals(DifficultyId.hard, result.unlockedNext?.first)
        assertEquals("hard", save.difficulty?.name)
        assertEquals(1, save.unlocked)
    }

    @Test
    fun victoryOnAlreadyUnlockedTierDoesNotDoubleUnlock() {
        val save = FakeSave(difficulty = DifficultyId.normal, unlocked = 1)
        val core = GameCore(save)
        core.startRun().kills = 10
        val result = core.endRun(victory = true, time = 100.0)
        assertNull(result.unlockedNext)
        assertEquals(1, save.unlocked)
    }

    @Test
    fun defeatGrantsDefeatCoinsAndKeepsSelection() {
        val save = FakeSave(difficulty = DifficultyId.normal, unlocked = 0)
        val core = GameCore(save)
        val run = core.startRun()
        run.kills = 5
        run.coinsEarned = 40
        val result = core.endRun(victory = false, time = 60.0)
        assertEquals(40 + 15, result.coinsEarned)
        assertNull(result.unlockedNext)
        assertTrue(result.victory.not())
    }

    @Test
    fun xpLevelsUpWithCurve() {
        val run = com.lumi.wildrealms.game.RunState()
        // level 1 -> 2 costs 10 xp
        XpLogic.addXp(run, 12.0, 1.0)
        assertEquals(2, run.level)
        assertEquals(2, run.xp)
    }
}
