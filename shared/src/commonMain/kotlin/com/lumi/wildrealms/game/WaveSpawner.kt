package com.lumi.wildrealms.game

import com.lumi.wildrealms.core.Rng
import com.lumi.wildrealms.data.DifficultyDef
import com.lumi.wildrealms.data.Enemies
import com.lumi.wildrealms.data.EnemyId
import com.lumi.wildrealms.data.waveMixFor
import kotlin.math.min

data class SpawnDecision(
    val enemyId: EnemyId,
    val elite: Boolean,
    /** Scaled stats at spawn time (minute curves + difficulty multipliers). */
    val health: Int,
    val damage: Int,
    val speed: Double,
    val xpReward: Int,
)

/**
 * Decides WHEN and WHAT to spawn. The platform renderer consumes [update]
 * decisions and materialises the entities.
 */
class WaveSpawner(private val difficulty: DifficultyDef) {
    private var nextSpawn = 0.0
    private var stopped = false

    fun start(nowSeconds: Double) {
        nextSpawn = nowSeconds + 0.9
        stopped = false
    }

    fun stop() { stopped = true }

    fun update(
        gameTime: Double,
        minute: Int,
        aliveEnemies: Int,
        maxEnemies: Int,
        startInterval: Double,
        endInterval: Double,
    ): SpawnDecision? {
        if (stopped || gameTime < nextSpawn) return null
        val t = min(1.0, minute / 4.0)
        val interval = lerp(startInterval, endInterval, t) * difficulty.spawnInterval
        nextSpawn = gameTime + interval
        if (aliveEnemies >= maxEnemies) return null

        val mix = waveMixFor(minute)
        val id = Rng.weightedPick(mix.keys.toList()) { (mix[it] ?: 0).toDouble() } ?: EnemyId.slime
        val def = Enemies.ALL.getValue(id)
        val elite = Rng.chance(GAME_ELITE_CHANCE + difficulty.eliteChanceAdd)
        val eliteScale = if (elite) 4 else 1
        val hpScale = (1 + 0.18 * minute) * eliteScale * difficulty.enemyHp
        val dmgScale = (1 + 0.1 * minute) * (if (elite) 1.5 else 1) * difficulty.enemyDmg
        return SpawnDecision(
            enemyId = id,
            elite = elite,
            health = Math.round(def.health * hpScale).toInt(),
            damage = Math.round(def.damage * dmgScale).toInt(),
            speed = def.speed * (if (elite) 0.85 else 1),
            xpReward = def.xpReward * (if (elite) 6 else 1),
        )
    }

    companion object {
        const val GAME_ELITE_CHANCE = 0.08
    }
}

private fun lerp(a: Double, b: Double, t: Double) = a + (b - a) * min(t, 1.0)
