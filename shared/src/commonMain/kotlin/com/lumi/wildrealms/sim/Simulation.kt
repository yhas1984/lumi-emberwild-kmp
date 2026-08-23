package com.lumi.wildrealms.sim

import com.lumi.wildrealms.config.GAME
import com.lumi.wildrealms.data.Abilities
import com.lumi.wildrealms.data.AbilityId
import com.lumi.wildrealms.data.Behavior
import com.lumi.wildrealms.data.EnemyDef
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

data class Vec(val x: Double, val y: Double) {
    operator fun plus(o: Vec) = Vec(x + o.x, y + o.y)
    operator fun times(s: Double) = Vec(x * s, y * s)
}

class Enemy(
    val id: Int,
    val defId: String,
    val radius: Double,
    var x: Double,
    var y: Double,
    var health: Double,
    val maxHealth: Double,
    val damage: Double,
    val speed: Double,
    val xpReward: Int,
    val behavior: Behavior,
    val elite: Boolean,
) {
    internal var onKilledInternal: ((Enemy) -> Unit)? = null
    internal var sinePhase = Random.nextDouble() * Math.PI * 2
    internal var burstUntil = 0.0
    internal var nextShot = 0.0
    var slowFactor = 1.0
    var slowUntilMs = 0.0
}

class Projectile(
    val id: Int,
    var x: Double,
    var y: Double,
    val angle: Double,
    val speed: Double,
    val damage: Double,
    val isPlayer: Boolean,
    val crit: Boolean,
) {
    var life = 0.0
    val maxLife = 2600.0
    var vx = cos(angle) * speed
    var vy = sin(angle) * speed
}

/**
 * Deterministic shared simulation of a run (port of GameScene.update).
 * Platform renderers draw this state; all gameplay rules live here.
 */
class Simulation(
    val difficultyEnemyHp: Double,
    val difficultyEnemyDmg: Double,
    private val rng: Random = Random.Default,
) {
    companion object {
        const val PLAYER_RADIUS = 13.0
        const val PROJ_RADIUS = 6.0
        const val MAX_LIFE_MS = 2600.0
    }

    var time = 0.0
    var playerX = GAME.worldWidth / 2
    var playerY = GAME.worldHeight / 2
    lateinit var stats: com.lumi.wildrealms.game.PlayerStats

    val enemies = mutableListOf<Enemy>()
    val projectiles = mutableListOf<Projectile>()
    var invulnUntilMs = 0.0
    var onPlayerHit: ((Double) -> Unit)? = null
    var onEnemyKilled: ((Enemy) -> Unit)? = null
    var nextEntityId = 1
    private var attackTimer = 0.0

    /** Adds an externally constructed enemy (GameSession scaling path). */
    fun addExternal(e: Enemy) {
        enemies.add(e)
    }

    fun spawnEnemy(def: EnemyDef, x: Double, y: Double, minute: Int, elite: Boolean, hpScaleMult: Double, dmgScaleMult: Double): Enemy {
        val hpScale = (1 + 0.18 * minute) * (if (elite) 4 else 1) * difficultyEnemyHp * hpScaleMult
        val dmgScale = (1 + 0.1 * minute) * (if (elite) 1.5 else 1) * difficultyEnemyDmg * dmgScaleMult
        val e = Enemy(
            id = nextEntityId++,
            defId = def.id.name,
            radius = def.radius.toDouble(),
            x = x, y = y,
            health = Math.round(def.health * hpScale).toDouble(),
            maxHealth = Math.round(def.health * hpScale).toDouble(),
            damage = Math.round(def.damage * dmgScale).toDouble(),
            speed = def.speed * (if (elite) 0.85 else 1),
            xpReward = def.xpReward * (if (elite) 6 else 1),
            behavior = def.behavior,
            elite = elite,
        )
        enemies.add(e)
        return e
    }

    fun spawnPlayerProjectile(angle: Double, damage: Double, crit: Boolean) {
        projectiles.add(Projectile(nextEntityId++, playerX, playerY, angle, stats.projSpeed, damage, true, crit))
    }

    /** One fixed-timestep simulation step. */
    fun step(deltaMs: Double, moveAxisX: Double, moveAxisY: Double) {
        time += deltaMs
        // Player movement (normalized axis).
        val len = sqrt(moveAxisX * moveAxisX + moveAxisY * moveAxisY)
        val nx = if (len > 1) moveAxisX / len else moveAxisX
        val ny = if (len > 1) moveAxisY / len else moveAxisY
        playerX += nx * stats.speed * deltaMs / 1000.0
        playerY += ny * stats.speed * deltaMs / 1000.0

        // Regen.
        if (stats.regen > 0 && stats.health in 1 until stats.maxHealth) {
            stats.health = minOf(stats.maxHealth, stats.health + 1)
        }

        // Auto-attack at the nearest target in range.
        attackTimer += deltaMs
        val cd = 1000.0 / stats.fireRate
        if (attackTimer >= cd) {
            attackTimer -= cd
            val target = nearestTarget()
            if (target != null) {
                val angle = atan2(target.y - playerY, target.x - playerX)
                val crit = rng.nextDouble() < stats.critChance
                val dmg = stats.damage * (if (crit) stats.critMult else 1.0)
                projectiles.add(Projectile(nextEntityId++, playerX, playerY, angle, stats.projSpeed, dmg, true, crit))
            }
        }

        // Projectiles motion + collisions.
        val projIt = projectiles.iterator()
        while (projIt.hasNext()) {
            val p = projIt.next()
            p.life += deltaMs
            p.x += p.vx * deltaMs / 1000.0
            p.y += p.vy * deltaMs / 1000.0
            if (p.life > MAX_LIFE_MS || p.x < 0 || p.x > GAME.worldWidth || p.y < 0 || p.y > GAME.worldHeight) {
                projIt.remove()
                continue
            }
            if (!p.isPlayer) continue
            for (e in enemies) {
                if (e.health <= 0) continue
                val dx = e.x - p.x
                val dy = e.y - p.y
                val rr = e.radius + PROJ_RADIUS
                if (dx * dx + dy * dy <= rr * rr) {
                    e.health -= p.damage
                    projIt.remove()
                    break
                }
            }
        }

        // Enemies died this frame?
        enemies.removeAll { e ->
            if (e.health <= 0) {
                onEnemyKilled?.invoke(e)
                e.onKilledInternal?.invoke(e)
                true
            } else false
        }

        // Enemy movement toward the player.
        for (e in enemies) {
            if (e.health <= 0) continue
            val dx = playerX - e.x
            val dy = playerY - e.y
            val d = sqrt(dx * dx + dy * dy).coerceAtLeast(1.0)
            val ang = atan2(dy, dx)
            when (e.behavior) {
                Behavior.chase -> { e.x += dx / d * e.speed * deltaMs / 1000; e.y += dy / d * e.speed * deltaMs / 1000 }
                Behavior.sine -> { /* simplified straight chase */ e.x += dx / d * e.speed * deltaMs / 1000; e.y += dy / d * e.speed * deltaMs / 1000 }
                else -> { e.x += dx / d * e.speed * deltaMs / 1000; e.y += dy / d * e.speed * deltaMs / 1000 }
            }
        }
    }

    private fun nearestTarget(): Enemy? {
        val rangeSq = stats.range * stats.range
        var best: Enemy? = null
        var bestD = rangeSq
        for (e in enemies) {
            if (e.health <= 0) continue
            val dx = e.x - playerX
            val dy = e.y - playerY
            val d2 = dx * dx + dy * dy
            if (d2 < bestD) { bestD = d2; best = e }
        }
        return best
    }
}