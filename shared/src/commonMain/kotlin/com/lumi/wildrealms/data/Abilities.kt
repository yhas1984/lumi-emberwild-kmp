package com.lumi.wildrealms.data

import com.lumi.wildrealms.core.jsRound
import kotlin.math.floor
import kotlinx.serialization.Serializable

const val ABILITY_MAX_LEVEL = 5

@Serializable
data class AbilityDef(
    val id: AbilityId,
    val name: String,
    val emoji: String,
    /** 0xAARRGGBB or RGB int, same convention as the TS version. */
    val color: Long,
    val rarity: Rarity,
    /** Per-stat level arrays; index 0 = level 1. Every array has exactly ABILITY_MAX_LEVEL entries. */
    val values: Map<String, List<Double>>,
    val desc: String,
)

enum class Rarity(val weight: Int) {
    COMMON(60), RARE(25), EPIC(10), LEGENDARY(4), MYTHIC(1)
}

@Serializable
enum class AbilityId {
    fireOrb, chainLightning, windBlades, iceAura, multiShot,
    attackSpeed, moveSpeed, critChance, healing, magnet
}

object Abilities {
    val fireOrb = AbilityDef(
        AbilityId.fireOrb, "Fire Orb", "🔥", 0xff6b35, Rarity.RARE,
        mapOf("orbs" to listOf(1.0, 1, 2, 2, 3), "damage" to listOf(8.0, 10, 12, 15, 18), "radius" to listOf(64.0, 66, 68, 72, 76)),
        "Summons {orbs} orbital fire orb(s) dealing {damage} damage."
    )
    val chainLightning = AbilityDef(
        AbilityId.chainLightning, "Chain Lightning", "⚡", 0xffd23f, Rarity.EPIC,
        mapOf("jumps" to listOf(2.0, 3, 4, 5, 6), "damage" to listOf(10.0, 13, 16, 20, 25), "range" to listOf(140.0, 150, 160, 170, 180)),
        "Attacks chain to {jumps} enemies dealing {damage} lightning damage."
    )
    val windBlades = AbilityDef(
        AbilityId.windBlades, "Wind Blades", "🌀", 0x38d9ff, Rarity.RARE,
        mapOf("blades" to listOf(4.0, 6, 8, 10, 12), "damage" to listOf(12.0, 14, 17, 20, 24)),
        "Launches {blades} wind blades around you dealing {damage} damage."
    )
    val iceAura = AbilityDef(
        AbilityId.iceAura, "Ice Aura", "❄️", 0x6bc8ff, Rarity.COMMON,
        mapOf("radius" to listOf(90.0, 100, 110, 125, 140), "slow" to listOf(20.0, 25, 30, 35, 40), "dps" to listOf(3.0, 4, 5, 7, 9)),
        "Chills enemies in a {radius} radius: {slow}% slow and {dps} DPS."
    )
    val multiShot = AbilityDef(
        AbilityId.multiShot, "Multi Shot", "🎯", 0xffa94d, Rarity.COMMON,
        mapOf("projectiles" to listOf(2.0, 2, 3, 3, 4), "spread" to listOf(10.0, 14, 12, 14, 12)),
        "Fires {projectiles} projectiles in a spread."
    )
    val attackSpeed = AbilityDef(
        AbilityId.attackSpeed, "Attack Speed", "⚔️", 0xff8787, Rarity.COMMON,
        mapOf("pct" to listOf(8.0, 16, 24, 32, 40)),
        "Attack speed +{pct}%."
    )
    val moveSpeed = AbilityDef(
        AbilityId.moveSpeed, "Movement Speed", "👟", 0x74c0fc, Rarity.COMMON,
        mapOf("pct" to listOf(6.0, 12, 18, 25, 32)),
        "Movement speed +{pct}%."
    )
    val critChance = AbilityDef(
        AbilityId.critChance, "Critical Chance", "💢", 0xffc94d, Rarity.RARE,
        mapOf("pct" to listOf(5.0, 9, 13, 18, 24)),
        "Critical chance +{pct}%."
    )
    val healing = AbilityDef(
        AbilityId.healing, "Healing", "💚", 0x69db7c, Rarity.COMMON,
        mapOf("hps" to listOf(1.0, 2, 3, 4, 6)),
        "Regenerate {hps} HP per second."
    )
    val magnet = AbilityDef(
        AbilityId.magnet, "Magnet", "🧲", 0x9775fa, Rarity.COMMON,
        mapOf("radius" to listOf(60.0, 120, 180, 260, 360)),
        "XP pickup radius +{radius}."
    )

    val ALL: Map<AbilityId, AbilityDef> = listOf(
        fireOrb, chainLightning, windBlades, iceAura, multiShot,
        attackSpeed, moveSpeed, critChance, healing, magnet
    ).associateBy { it.id }
}

fun abilityValue(def: AbilityDef, key: String, level: Int): Double {
    val arr = def.values[key] ?: return 0.0
    if (arr.isEmpty()) return 0.0
    val idx = (level - 1).coerceIn(0, arr.size - 1)
    return arr[idx]
}

fun isAbilityMaxed(level: Int): Boolean = level >= ABILITY_MAX_LEVEL

fun allAbilitiesMaxed(levelOf: (AbilityId) -> Int): Boolean =
    Abilities.ALL.keys.all { isAbilityMaxed(levelOf(it)) }

fun abilityDesc(def: AbilityDef, level: Int): String =
    def.desc.replace(Regex("\\{(\\w+)\\}")) { m -> abilityValue(def, m.groupValues[1], level).let { v -> if (v == floor(v)) "${v.toInt()}" else "$v" } }
