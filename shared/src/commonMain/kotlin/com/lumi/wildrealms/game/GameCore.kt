package com.lumi.wildrealms.game

import com.lumi.wildrealms.data.Abilities
import com.lumi.wildrealms.data.AbilityId
import com.lumi.wildrealms.data.Difficulties
import com.lumi.wildrealms.data.DifficultyDef
import com.lumi.wildrealms.data.DifficultyId
import com.lumi.wildrealms.config.GAME

/** Per-run mutable state (port of RunState in GameManager.ts). */
class RunState {
    var time: Double = 0.0
    var kills: Int = 0
    var coinsEarned: Int = 0
    var level: Int = 1
    var xp: Int = 0
    val abilities: MutableMap<AbilityId, Int> = mutableMapOf()
    var bossDefeated: Boolean = false
    var pendingEggs: Int = 0
    var reviveUsed: Boolean = false
}

data class RunResult(
    val victory: Boolean,
    val time: Double,
    val kills: Int,
    val coinsEarned: Int,
    val level: Int,
    val eggs: Int,
    val difficulty: DifficultyId,
    val unlockedNext: Pair<DifficultyId, String>? = null,
)

/**
 * Pure game-lifecycle core: runs, abilities, difficulty unlocks and rewards.
 * Rendering-free so it is fully unit-testable on every platform.
 */
class GameCore(private val save: SavePort) {

    interface SavePort {
        /** Persisted difficulty id (defaults to normal when absent). */
        fun currentDifficultyId(): DifficultyId?
        /** Highest unlocked tier index (clamped by caller). */
        fun difficultyUnlockedIndex(): Int
        /** Apply a mutation to the persisted save atomically. */
        fun update(transform: (SaveWriter) -> Unit)
    }

    interface SaveWriter {
        fun setDifficulty(id: DifficultyId)
        fun setDifficultyUnlocked(index: Int)
        fun addAccountXp(amount: Int)
        fun addTotalRuns()
        fun bumpBestTime(seconds: Int)
        fun addGems(amount: Int)
    }

    var run: RunState? = null
        private set

    var analyticsListener: ((event: String, payload: Map<String, Any?>) -> Unit)? = null

    private fun track(event: String, payload: Map<String, Any?> = emptyMap()) {
        analyticsListener?.invoke(event, payload)
    }

    fun startRun(): RunState {
        val state = RunState().also { run = it }
        track("run_started")
        return state
    }

    fun addAbility(id: AbilityId) {
        val r = run ?: return
        val cur = r.abilities[id] ?: 0
        val next = minOf(cur + 1, 5)
        r.abilities[id] = next
        track("ability_selected", mapOf("ability" to id.name, "level" to next))
    }

    fun abilityLevel(id: AbilityId): Int = run?.abilities?.get(id) ?: 0

    fun addEgg() {
        run?.let { it.pendingEggs += 1 }
    }

    fun currentDifficulty(): DifficultyDef =
        Difficulties.byId(save.currentDifficultyId())

    fun difficultyUnlockedIndex(): Int =
        Difficulties.clampUnlocked(save.difficultyUnlockedIndex())

    fun abandonRun() {
        run = null
    }

    fun endRun(victory: Boolean, time: Double): RunResult {
        val diff = currentDifficulty()
        val r = run
            ?: return RunResult(victory, 0.0, 0, 0, 1, 0, diff.id, null)

        // Victory on the highest unlocked tier unlocks (and auto-selects) the next one.
        var unlockedNext: Pair<DifficultyId, String>? = null
        if (victory) {
            val unlocked = difficultyUnlockedIndex()
            val activeIdx = Difficulties.ALL.indexOfFirst { it.id == diff.id }
            if (activeIdx == unlocked && unlocked < Difficulties.ALL.size - 1) {
                val next = Difficulties.ALL[unlocked + 1]
                unlockedNext = next.id to next.name
                save.update { w ->
                    w.setDifficultyUnlocked(unlocked + 1)
                    w.setDifficulty(next.id)
                }
            }
        }

        val baseCoins = (if (victory) GAME.runRewards.victoryCoins else GAME.runRewards.defeatCoins) * diff.rewardMult
        val coinsEarned = r.coinsEarned + baseCoins

        val xpGain = (
            (GAME.runRewards.accountXpPerKill * r.kills +
                GAME.runRewards.accountXpPerSecond * time.toInt() +
                (if (victory) GAME.runRewards.accountXpPerBoss else 0)) * diff.xpMult
            ).toInt()

        track(if (victory) "run_completed" else "player_died", mapOf("time" to time, "kills" to r.kills))

        val result = RunResult(
            victory = victory,
            time = time,
            kills = r.kills,
            coinsEarned = coinsEarned,
            level = r.level,
            eggs = r.pendingEggs,
            difficulty = diff.id,
            unlockedNext = unlockedNext,
        )

        save.update { w ->
            w.addAccountXp(xpGain)
            w.addTotalRuns()
            w.bumpBestTime(time.toInt())
        }
        run = null
        return result
    }
}
