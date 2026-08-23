package com.lumi.wildrealms.game

import com.lumi.wildrealms.config.GAME
import com.lumi.wildrealms.data.DifficultyDef
import com.lumi.wildrealms.data.Enemies
import com.lumi.wildrealms.data.EnemyId
import com.lumi.wildrealms.sim.AbilityRuntime
import com.lumi.wildrealms.sim.GolemBoss
import com.lumi.wildrealms.sim.Simulation

class GameSession(
    val difficulty: DifficultyDef,
    maxEnemies: Int = GAME.waves.maxEnemies,
    savePort: GameCore.SavePort? = null,
) {
    val core = GameCore(savePort ?: NoopSavePort(difficulty.id))
    val sim = Simulation(difficulty.enemyHp, difficulty.enemyDmg)
    private val waves = WaveSpawner(difficulty)

    var boss: GolemBoss? = null
        private set
    var endless = false
    var ended = false
        private set
    var championCount = 0
        private set
    var bannerRemaining = -1.0
        private set

    var onVictory: (() -> Unit)? = null
    var onPlayerHit: ((Double) -> Unit)? = null
    var onEnemyKilled: ((enemyId: String, elite: Boolean, x: Double, y: Double) -> Unit)? = null
    var onLevelUp: ((newLevel: Int, levelsGained: Int) -> Unit)? = null
    var onBossSpawned: ((GolemBoss) -> Unit)? = null

    fun start() {
        core.startRun()
        sim.stats = buildStats(
            prevHealth = GAME.player.maxHealth,
            abilityLevel = { core.abilityLevel(it) },
            sanctuaryLevels = emptyMap(),
            creatureBonuses = emptyMap(),
        )
        sim.playerX = GAME.worldWidth / 2
        sim.playerY = GAME.worldHeight / 2
        waves.start(0.9)
    }

    fun chooseAbility(id: com.lumi.wildrealms.data.AbilityId) {
        core.addAbility(id)
        resyncStats()
    }

    fun resyncStats() {
        val run = core.run ?: return
        sim.stats = buildStats(
            prevHealth = sim.stats.health,
            abilityLevel = { core.abilityLevel(it) },
            sanctuaryLevels = emptyMap(),
            creatureBonuses = emptyMap(),
        )
    }

    fun step(deltaMs: Double, moveAxisX: Double, moveAxisY: Double): Boolean {
        if (ended || core.run == null) return false
        sim.step(deltaMs, moveAxisX, moveAxisY)

        if (!endless && boss == null && !core.run!!.bossDefeated && sim.time >= GAME.bossAt) {
            triggerBossBanner()
        }
        if (bannerRemaining > 0) {
            bannerRemaining -= deltaMs
            if (bannerRemaining <= 0) spawnGolem()
        } else if (!endless || boss == null) {
            val minute = (sim.time / 60).toInt()
            waves.update(sim.time, minute, sim.enemies.size, GAME.waves.maxEnemies, GAME.waves.startInterval, GAME.waves.endInterval)?.let { d ->
                spawnScaled(d.enemyId, d.elite, minute, d.health.toDouble(), d.damage.toDouble(), d.speed)
            }
        }
        updateChampions()
        updateBoss(deltaMs)
        return true
    }

    private fun updateChampions() {
        if (endless) return
        if (boss != null) return // no champions during the boss fight
        if (Champions.due(sim.time, championCount)) {
            val spec = Champions.next(championCount)
            championCount += 1
            onChampionSpawned?.invoke(spec)
            spawnScaled(com.lumi.wildrealms.data.EnemyId.spider, elite = true, minute = (sim.time / 60).toInt(), healthMult = spec.healthMult, damageMult = spec.damageMult, speedOverride = spec.speed)
        }
    }

    private fun updateBoss(deltaMs: Double) {
        val g = boss ?: return
        val contact = g.update(deltaMs, sim.playerX, sim.playerY)
        if (contact && sim.stats.health > 0) {
            onPlayerHit?.invoke(g.damage)
        }
        for (bp in g.projectiles) {
            val dx = bp.x - sim.playerX
            val dy = bp.y - sim.playerY
            val rr = Simulation.PROJ_RADIUS + 6
            if (dx * dx + dy * dy <= rr * rr) {
                onPlayerHit?.invoke(bp.damage)
                bp.life += 10000.0
            }
        }
    }

    private fun triggerBossBanner() {
        waves.stop()
        bannerRemaining = 3200.0
    }

    private fun spawnGolem() {
        val run = core.run ?: return
        val x = sim.playerX.coerceIn(240.0, GAME.worldWidth - 240)
        val y = (sim.playerY - 430.0).coerceIn(260.0, GAME.worldHeight - 260)
        val lvl = minOf(maxOf(0, run.level - 1), 30)
        val hp = Math.round(GAME.boss.health * difficulty.bossHp * (1 + 0.28 * lvl)).toInt()
        val dmg = Math.round(GAME.boss.damage * difficulty.bossDmg * (1 + 0.08 * lvl)).toInt()
        val golem = GolemBoss(x, y, hp, dmg, GAME.boss.speed, difficulty)
        golem.onSummonMinions = { bx, by ->
            repeat(3) {
                spawnScaled(EnemyId.slime, elite = false, minute = (sim.time / 60).toInt(), healthMult = 0.5, damageMult = 0.8, speedOverride = 70.0, nearX = bx, nearY = by)
            }
        }
        golem.onPlayerDamage = { dmg -> onPlayerHit?.invoke(dmg) }
        golem.onDefeated = {
            run.bossDefeated = true
            onVictory?.invoke()
        }
        boss = golem
        onBossSpawned?.invoke(golem)
    }

    /** Enters infinite mode after the boss kill. */
    fun continueEndless() {
        endless = true
        waves.start(sim.time + 1.0)
    }

    fun finishRun(victory: Boolean): com.lumi.wildrealms.game.RunResult {
        ended = true
        return core.endRun(victory, sim.time)
    }

    private fun spawnScaled(
        id: EnemyId,
        elite: Boolean,
        minute: Int,
        healthMult: Double,
        damageMult: Double,
        speedOverride: Double?,
        nearX: Double? = null,
        nearY: Double? = null,
    ) {
        val def = Enemies.ALL.getValue(id)
        val hpScale = (1 + 0.18 * minute) * (if (elite) 4 else 1) * difficulty.enemyHp * healthMult
        val dmgScale = (1 + 0.1 * minute) * (if (elite) 1.5 else 1) * difficulty.enemyDmg * damageMult
        val ex = (nearX ?: edgeX()).coerceIn(60.0, GAME.worldWidth - 60)
        val ey = (nearY ?: edgeY()).coerceIn(60.0, GAME.worldHeight - 60)
        val enemy = Enemy(
            id = nextEntityId(),
            defId = def.id.name,
            radius = def.radius.toDouble(),
            x = ex,
            y = ey,
            health = Math.round(def.health * hpScale).toDouble(),
            maxHealth = Math.round(def.health * hpScale).toDouble(),
            damage = Math.round(def.damage * dmgScale).toInt().toDouble(),
            speed = speedOverride ?: def.speed,
            xpReward = def.xpReward * (if (elite) 6 else 1),
            behavior = def.behavior,
            elite = elite,
        )
        addToSim(enemy)
    }

    private fun edgeX(): Double = if (sim.playerX > GAME.worldWidth / 2) GAME.worldWidth - 80 else 80
    private fun edgeY(): Double = if (sim.playerY > GAME.worldHeight / 2) GAME.worldHeight - 80 else 80

    private fun nextEntityId(): Int = (sim.enemies.maxOfOrNull { it.id } ?: 0) + 1

    private fun addToSim(e: Enemy) {
        sim.addExternal(e)
        e.onKilledInternal = { killed ->
            val gain = com.lumi.wildrealms.game.XpLogic.addXp(core.run!!, killed.xpReward.toDouble(), sim.stats.xpGain)
            if (gain.levelsGained > 0) onLevelUp?.invoke(core.run!!.level, gain.levelsGained)
            onEnemyKilled?.invoke(killed.defId, killed.elite, killed.x, killed.y)
        }
    }

    private class NoopSavePort(val id: com.lumi.wildrealms.data.DifficultyId) : GameCore.SavePort {
        override fun currentDifficultyId(): com.lumi.wildrealms.data.DifficultyId? = id
        override fun difficultyUnlockedIndex(): Int = 0
        override fun update(transform: (GameCore.SaveWriter) -> Unit) {}
    }
}
