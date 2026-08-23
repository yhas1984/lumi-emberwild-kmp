package com.lumi.wildrealms.data

import com.lumi.wildrealms.core.Rng

data class ChestLoot(val coins: Int, val gems: Int)

data class ChestTier(val type: String, val coins: List<Int>, val gems: List<Int>, val weight: Int)

object Loot {
    val tiers = listOf(
        ChestTier("WOODEN", listOf(10, 25), listOf(0, 1), 50),
        ChestTier("SILVER", listOf(30, 60), listOf(2, 4), 30),
        ChestTier("GOLD", listOf(70, 140), listOf(6, 12), 15),
        ChestTier("MYTHIC", listOf(160, 320), listOf(15, 30), 5),
    )
    private val byType = tiers.associateBy { it.type }

    fun tier(type: String): ChestTier? = byType[type]

    /** Rolls loot within the tier ranges using the shared RNG. */
    fun rollChest(type: String): ChestLoot {
        val t = byType[type] ?: tiers.first()
        return ChestLoot(Rng.randInt(t.coins[0], t.coins[1]), Rng.randInt(t.gems[0], t.gems[1]))
    }

    fun pickWeightedTier(): String {
        val picked = Rng.weightedPick(tiers) { it.weight.toDouble() }
        return picked?.type ?: "WOODEN"
    }
}
