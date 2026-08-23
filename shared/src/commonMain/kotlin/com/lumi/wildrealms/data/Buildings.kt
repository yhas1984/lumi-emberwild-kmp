package com.lumi.wildrealms.data

import com.lumi.wildrealms.core.jsRound

enum class BonusType { maxHealthFlat, damagePct, xpPct, coinPct }

data class BuildingDef(
    val id: String,
    val name: String,
    val emoji: String,
    val description: String,
    val baseCost: Int,
    val costGrowth: Double,
    val bonus: Double,
    val bonusType: BonusType,
)

object Buildings {
    val treeOfLife = BuildingDef("treeOfLife", "Tree of Life", "🌳", "Adds max health to every expedition.", 50, 1.7, 5.0, BonusType.maxHealthFlat)
    val forge = BuildingDef("forge", "Forge", "⚒️", "Increases damage in every expedition.", 60, 1.7, 0.05, BonusType.damagePct)
    val hatchery = BuildingDef("hatchery", "Hatchery", "🥚", "Increases XP gained during runs.", 60, 1.7, 0.05, BonusType.xpPct)
    val portal = BuildingDef("portal", "Portal", "🌀", "Increases coins earned during runs.", 80, 1.7, 0.05, BonusType.coinPct)

    val ALL = listOf(treeOfLife, forge, hatchery, portal)
    private val byId = ALL.associateBy { it.id }

    fun byId(id: String): BuildingDef? = byId[id]

    /** Geometric cost curve rounded like the TS version. */
    fun cost(def: BuildingDef, currentLevel: Int): Int =
        jsRound(def.baseCost * Math.pow(def.costGrowth, currentLevel.toDouble()))
}
