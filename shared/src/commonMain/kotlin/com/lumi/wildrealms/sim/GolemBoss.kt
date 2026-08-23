package com.lumi.wildrealms.sim

import com.lumi.wildrealms.data.DifficultyDef
import com.lumi.wildrealms.data.EnemyId
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

enum class BossState { INTRO, FIGHT, DEAD }

/**
 * The Ancient Golem as pure simulation logic: phase thresholds, attack rotation
 * (radial burst / AoE slam / charge dash / minion summon) and defeat callback.
 */
class GolemBoss(
    var x: Double,
    var y: Double,
    maxHealth: Int,
    baseDamage: Int,
    val speed: Double,
    private val difficulty: DifficultyDef,
) {
    companion object {
        const val RADIUS = 52.0
        const val INTRO_MS = 650.0
        const val SLAM_RADIUS = 135.0
        const val SLAM_TELEGRAPH_MS = 850.0
        const val DASH_TELEGRAPH_MS = 750.0
        const val DASH_SPEED_MULT = 3.2
        const val DASH_DURATION_MS = 650.0
    }

    var state = BossState.INTRO
    var health = maxHealth
    var maxHealth = maxHealth
        private set
    var phase = 0
        private set

    var onPlayerDamage: ((Double) -> Unit)? = null
    var onSummonMinions: ((Double, Double) -> Unit)? = null
    var onDefeated: (() -> Unit)? = null

    /** Spawned boss projectiles for the renderer/simulation to consume. */
    val projectiles = mutableListOf<BossProjectile>()

    private var nextAttack = INTRO_MS + 900.0
    private var dashUntil = 0.0
    private var elapsed = 0.0
    private var vx = 0.0
    private var vy = 0.0

    val damage: Double
        get() = Math.round(GAME_BOSS_DAMAGE * difficulty.bossDmg * (1.0 + 0.08)).toDouble()

    fun takeDamage(amount: Double): Boolean {
        if (state == BossState.DEAD || health <= 0) return false
        health -= amount
        if (health <= 0.0) {
            health = 0.0
            state = BossState.DEAD
            onDefeated?.invoke()
            return true
        }
        val prev = phase
        if (health < maxHealth * 0.66) phase = maxOf(phase, 1)
        if (health < maxHealth * 0.33) phase = maxOf(phase, 2)
        return false
    }

    /** Advances the boss; returns true when the player should take contact damage this step. */
    fun update(deltaMs: Double, playerX: Double, playerY: Double): Boolean {
        if (state == BossState.DEAD) return false
        elapsed += deltaMs

        // Boss projectiles fly and expire.
        val it = projectiles.iterator()
        while (it.hasNext()) {
            val p = it.next()
            p.life += deltaMs
            p.x += p.vx * deltaMs / 1000.0
            p.y += p.vy * deltaMs / 1000.0
            if (p.life > 4000) it.remove()
        }

        if (state == BossState.INTRO) {
            if (elapsed >= INTRO_MS) {
                state = BossState.FIGHT
                nextAttack = elapsed + 900.0
            }
            return false
        }

        // Chase or dash.
        val ang = atan2(playerY - y, playerX - x)
        if (elapsed >= dashUntil) {
            vx = cos(ang) * speed
            vy = sin(ang) * speed
        }
        x += vx * deltaMs / 1000.0
        y += vy * deltaMs / 1000.0

        if (elapsed >= nextAttack) {
            nextAttack = elapsed + if (phase >= 2) 2600.0 else 3400.0
            cast(playerX, playerY)
        }

        // Contact damage.
        val dx = playerX - x
        val dy = playerY - y
        return sqrt(dx * dx + dy * dy) < RADIUS + Simulation.PLAYER_RADIUS
    }

    private fun cast(playerX: Double, playerY: Double) {
        val roll = ((elapsed / 100).toInt()) % (if (phase >= 1) 4 else 2)
        when (roll) {
            0 -> radialBurst()
            1 -> slamAt(playerX, playerY)
            2 -> chargeDash(playerX, playerY)
            else -> summon()
        }
    }

    private fun radialBurst() {
        val count = 14 + phase * 2
        val speed = 205.0 + phase * 20
        for (i in 0 until count) {
            val a = i * 2 * PI / count
            projectiles.add(BossProjectile(x, y, a, speed, damage))
        }
    }

    private fun slamAt(px: Double, py: Double) {
        val d = sqrt((px - x) * (px - x) + (py - y) * (py - y))
        if (d < SLAM_RADIUS + 30) {
            onPlayerDamage?.invoke(damage * 1.4)
        }
    }

    private fun chargeDash(px: Double, py: Double) {
        val ang = atan2(py - y, px - x)
        val dist = min(sqrt((px - x) * (px - x) + (py - y) * (py - y)), 420.0)
        vx = cos(ang) * speed * DASH_SPEED_MULT
        vy = sin(ang) * speed * DASH_SPEED_MULT
        dashUntil = elapsed + DASH_DURATION_MS
    }

    private fun summon() {
        onSummonMinions?.invoke(x, y)
    }
}

data class BossProjectile(var x: Double, var y: Double, val angle: Double, val speed: Double, val damage: Double) {
    var life = 0.0
    var vx = cos(angle) * speed
    var vy = sin(angle) * speed
}

private const val PI = Math.PI
private const val GAME_BOSS_DAMAGE = 16.0
