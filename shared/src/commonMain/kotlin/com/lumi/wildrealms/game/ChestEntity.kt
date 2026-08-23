package com.lumi.wildrealms.game

import com.lumi.wildrealms.core.Rng
import com.lumi.wildrealms.data.ChestLoot
import com.lumi.wildrealms.data.DifficultyDef
import com.lumi.wildrealms.data.Loot

enum class ChestTier { WOODEN, SILVER, GOLD, MYTHIC }

/** Cofre físico en el mundo que el jugador abre al tocarlo. */
class ChestEntity(
    val id: Int,
    val tier: ChestTier,
    var x: Double,
    var y: Double,
) {
    var opened = false
        private set

    fun open(): ChestLoot {
        if (opened) error("chest already opened")
        opened = true
        return Loot.rollChest(tier.name)
    }
}

object ChestFactory {
    /** Elige tier por peso (WOODEN 50 / SILVER 30 / GOLD 15 / MYTHIC 5). */
    fun randomTier(): ChestTier =
        when (Rng.weightedPick(ChestTier.entries.toList()) { weight(it) }) {
            ChestTier.SILVER -> ChestTier.SILVER
            ChestTier.GOLD -> ChestTier.GOLD
            ChestTier.MYTHIC -> ChestTier.MYTHIC
            else -> ChestTier.WOODEN
        }

    private fun weight(t: ChestTier): Int = when (t) {
        ChestTier.WOODEN -> 50
        ChestTier.SILVER -> 30
        ChestTier.GOLD -> 15
        ChestTier.MYTHIC -> 5
    }

    fun bossChest(): ChestTier =
        if (Rng.chance(0.25)) ChestTier.MYTHIC else ChestTier.GOLD

    fun create(id: Int, x: Double, y: Double, tier: ChestTier): ChestEntity =
        ChestEntity(id, tier, x, y)
}
