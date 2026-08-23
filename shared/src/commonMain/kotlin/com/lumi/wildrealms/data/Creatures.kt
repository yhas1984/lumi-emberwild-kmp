package com.lumi.wildrealms.data

import kotlinx.serialization.Serializable

enum class CreatureRarity { COMMON, RARE, EPIC, LEGENDARY, MYTHIC }

@Serializable
data class CreatureDef(
    val id: String,
    val name: String,
    val emoji: String,
    val rarity: CreatureRarity,
    val description: String,
    /** Passive bonus key -> per-level value. */
    val bonusKey: String,
    val bonusPerLevel: Double,
)

object Creatures {
    val emberFox = CreatureDef("emberFox", "Ember Fox", "🦊", CreatureRarity.RARE, "+2% de daño por nivel", "damagePct", 0.02)
    val babyDragon = CreatureDef("babyDragon", "Baby Dragon", "🐲", CreatureRarity.EPIC, "+3% de daño por nivel", "damagePct", 0.03)
    val frostWolf = CreatureDef("frostWolf", "Frost Wolf", "🐺", CreatureRarity.COMMON, "+3% velocidad por nivel", "moveSpeedPct", 0.03)
    val moonBunny = CreatureDef("moonBunny", "Moon Bunny", "🐰", CreatureRarity.COMMON, "+1 regeneración por nivel", "regenFlat", 1.0)
    val forestTurtle = CreatureDef("forestTurtle", "Forest Turtle", "🐢", CreatureRarity.COMMON, "+5 vida máxima por nivel", "maxHealthFlat", 5.0)
    val voidCat = CreatureDef("voidCat", "Void Cat", "🐈‍⬛", CreatureRarity.EPIC, "+4% XP por nivel", "xpPct", 0.04)
    val celestialStag = CreatureDef("celestialStag", "Celestial Stag", "🦌", CreatureRarity.MYTHIC, "+6% daño y +6% XP por nivel", "damagePct", 0.06)
    val forestSprite = CreatureDef("forestSprite", "Forest Sprite", "🧚", CreatureRarity.RARE, "+3% monedas por nivel", "coinPct", 0.03)
    val stormHawk = CreatureDef("stormHawk", "Storm Hawk", "🦅", CreatureRarity.EPIC, "+7% velocidad por nivel", "moveSpeedPct", 0.07)
    val lavaSnail = CreatureDef("lavaSnail", "Lava Snail", "🐌", CreatureRarity.RARE, "+6% vida por nivel", "maxHealthPct", 0.06)
    val nightOwl = CreatureDef("nightOwl", "Night Owl", "🦉", CreatureRarity.LEGENDARY, "+8% crítico por nivel", "critChanceFlat", 0.08)

    val LIST = listOf(
        emberFox, babyDragon, frostWolf, moonBunny, forestTurtle,
        voidCat, celestialStag, forestSprite, stormHawk, lavaSnail, nightOwl,
    )
    private val byId = LIST.associateBy { it.id }

    fun byId(id: String): CreatureDef? = byId[id]

    fun hatchPool(rarity: CreatureRarity): List<CreatureDef> = LIST.filter { it.rarity == rarity }
}
