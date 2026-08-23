package com.lumi.wildrealms.game

import com.lumi.wildrealms.config.GAME
import com.lumi.wildrealms.data.Abilities
import com.lumi.wildrealms.data.AbilityId
import com.lumi.wildrealms.data.BonusType
import com.lumi.wildrealms.data.Buildings
import com.lumi.wildrealms.data.buildingCostSafe
import kotlin.math.max

data class PlayerStats(
    val maxHealth: Int,
    val health: Int,
    val speed: Double,
    val damage: Double,
    val fireRate: Double,
    val projSpeed: Double,
    val range: Double,
    val critChance: Double,
    val critMult: Double,
    val magnet: Double,
    val regen: Double,
    val xpGain: Double,
    val coinGain: Double,
)

/** Creature passive bonus aggregator (value x level summed across owned creatures). */
class CreatureBonusAggregator(private val owned: List<Pair<String, Int>>) {
    fun get(key: String): Double =
        owned.sumOf { (defId, level) ->
            (com.lumi.wildrealms.data.Creatures.byId(defId)?.takeIf { it.bonusKey == key }?.bonusPerLevel ?: 0.0) * level
        }
}

/**
 * Recomputes player stats from run abilities + sanctuary buildings + creature passives.
 * Pure port of Player.buildStats.
 */
fun buildStats(
    prevHealth: Int,
    abilityLevel: (AbilityId) -> Int,
    sanctuaryLevels: Map<String, Int>,
    creatureBonuses: Map<String, Double>,
): PlayerStats {
    val base = GAME.player
    fun pct(id: AbilityId, key: String): Double {
        val lvl = abilityLevel(id)
        if (lvl <= 0) return 0.0
        return abilityValue(Abilities.ALL.getValue(id), key, lvl) / 100.0
    }
    fun flat(id: AbilityId, key: String): Double {
        val lvl = abilityLevel(id)
        if (lvl <= 0) return 0.0
        return abilityValue(Abilities.ALL.getValue(id), key, lvl)
    }

    fun building(id: String): Int = sanctuaryLevels[id] ?: 0
    fun bonus(key: String): Double = creatureBonuses[key] ?: 0.0

    val maxHealth = ((base.maxHealth + Buildings.treeOfLife.bonus * building("treeOfLife")) * (1 + bonus("maxHealthPct"))).toInt()
    return PlayerStats(
        maxHealth = maxHealth.coerceAtLeast(1),
        health = minOf(prevHealth, maxHealth.coerceAtLeast(1)),
        speed = speed,
        damage = damage,
        fireRate = fireRate,
        projSpeed = base.projSpeed,
        range = base.range,
        critChance = critChance,
        critMult = base.critMult,
        magnet = magnet,
        regen = regen,
        xpGain = xpGain,
        coinGain = coinGain,
    )
}