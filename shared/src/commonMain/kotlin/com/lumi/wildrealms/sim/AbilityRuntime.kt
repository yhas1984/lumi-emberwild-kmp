package com.lumi.wildrealms.sim

import com.lumi.wildrealms.data.Abilities
import com.lumi.wildrealms.data.AbilityId
import com.lumi.wildrealms.data.abilityValue
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Runs the acquired abilities' continuous effects on top of a [Simulation].
 * Levels come from the run; effects mirror the TypeScript implementations.
 */
class AbilityRuntime(
    private val sim: Simulation,
    private val levelOf: (AbilityId) -> Int,
) {
    private var orbAngle = 0.0
    private val orbHitCooldown = mutableMapOf<Int, Double>() // enemyId -> last hit ms
    private var windBladeTimer = 2500.0 - 1200.0 // first cast sooner
    private var iceTickAcc = 0.0

    fun update(deltaMs: Double) {
        val fireLevel = levelOf(AbilityId.fireOrb)
        if (fireLevel > 0) updateOrbs(fireLevel, deltaMs)

        val bladeLevel = levelOf(AbilityId.windBlades)
        if (bladeLevel > 0) {
            windBladeTimer -= deltaMs
            if (windBladeTimer <= 0) {
                windBladeTimer += 2500.0
                launchWindBlades(bladeLevel)
            }
        }

        val iceLevel = levelOf(AbilityId.iceAura)
        if (iceLevel > 0) updateIceAura(iceLevel, deltaMs)
    }

    /** Called by the combat layer whenever a player projectile lands on an enemy. */
    fun onProjectileHit(enemy: Enemy, chainJumps: Int, chainDamage: Double, chainRange: Double) {
        if (chainJumps <= 0) return
        var current = enemy
        val visited = mutableSetOf(current.id)
        repeat(chainJumps) {
            var best: Enemy? = null
            var bestD = chainRange
            for (e in sim.enemies) {
                if (e.health <= 0 || e.id in visited) continue
                val d = hypot(e.x - current.x, e.y - current.y)
                if (d < bestD) { bestD = d; best = e }
            }
            val target = best ?: return@repeat
            visited.add(target.id)
            target.health -= chainDamage
            current = target
        }
    }

    private fun updateOrbs(level: Int, deltaMs: Double) {
        val def = Abilities.ALL.getValue(AbilityId.fireOrb)
        val radius = abilityValue(def, "radius", level)
        val damage = abilityValue(def, "damage", level)
        val count = abilityValue(def, "orbs", level).toInt()
        orbAngle += (2.6 * deltaMs) / 1000.0
        val now = sim.time
        for (i in 0 until count) {
            val a = orbAngle + (i * 2 * PI / count)
            val ox = sim.playerX + cos(a) * radius
            val oy = sim.playerY + sin(a) * radius
            for (e in sim.enemies) {
                if (e.health <= 0) continue
                val dx = e.x - ox
                val dy = e.y - oy
                val rr = e.radius + 18
                if (dx * dx + dy * dy <= rr * rr) {
                    val last = orbHitCooldown[e.id] ?: 0.0
                    if (now - last > 450) {
                        orbHitCooldown[e.id] = now
                        e.health -= damage
                    }
                }
            }
        }
    }

    private fun launchWindBlades(level: Int) {
        val def = Abilities.ALL.getValue(AbilityId.windBlades)
        val blades = abilityValue(def, "blades", level).toInt()
        val damage = abilityValue(def, "damage", level)
        for (i in 0 until blades) {
            val angle = (i * 2 * PI / blades)
            sim.projectiles.add(Projectile(sim.nextEntityId++, sim.playerX, sim.playerY, angle, 360.0, damage, true, false))
        }
    }

    private fun updateIceAura(level: Int, deltaMs: Double) {
        val def = Abilities.ALL.getValue(AbilityId.iceAura)
        val radius = abilityValue(def, "radius", level)
        val slowPct = abilityValue(def, "slow", level)
        val dps = abilityValue(def, "dps", level)
        iceTickAcc += deltaMs
        val doTick = iceTickAcc >= 500
        if (doTick) iceTickAcc -= 500
        val slowFactor = 1 - slowPct / 100.0
        for (e in sim.enemies) {
            if (e.health <= 0) continue
            val dx = e.x - sim.playerX
            val dy = e.y - sim.playerY
            val d2 = dx * dx + dy * dy
            if (d2 <= radius * radius) {
                e.slowFactor = slowFactor
                e.slowUntilMs = sim.time + 600
                if (doTick) e.health -= dps * 0.5
            }
        }
    }

    private fun hypot(dx: Double, dy: Double): Double = sqrt(dx * dx + dy * dy)
}
