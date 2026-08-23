package com.lumi.wildrealms.game

import com.lumi.wildrealms.core.Rng
import com.lumi.wildrealms.data.Loot
import com.lumi.wildrealms.data.ChestLoot
import com.lumi.wildrealms.data.DifficultyDef

data class LootOption(
    val label: String,
    val emoji: String,
    val coins: Int,
    val gems: Int,
    val xp: Int,
)

/** Generates 1..N distinct loot options for gold/mythic chests and applies the pick. */
class ChestChoice(private val difficulty: DifficultyDef) {
    fun generateOptions(chestType: String, count: Int = 3): List<LootOption> {
        val options = mutableListOf<LootOption>()
        val seen = mutableSetOf<String>()
        var guard = 0
        while (options.size < count && guard < 30) {
            guard += 1
            val roll = Rng.randInt(0, 2)
            when (roll) {
                0 -> {
                    val loot = scaledChest(chestType)
                    val label = "Botín: ${loot.coins} monedas"
                    if (seen.add(label)) options.add(LootOption(label, "🪙", loot.coins, 0, 0))
                }
                1 -> {
                    val loot = scaledChest(chestType)
                    val gems = (loot.gems * difficulty.rewardMult).toInt().coerceAtLeast(1)
                    val label = "Gemas: $gems"
                    if (seen.add(label)) options.add(LootOption(label, "💎", 0, gems, 0))
                }
                else -> {
                    val xp = Rng.randInt(20, 60)
                    val label = "XP: $xp"
                    if (seen.add(label)) options.add(LootOption(label, "✨", 0, 0, xp))
                }
            }
        }
        return options
    }

    private fun scaledChest(chestType: String): ChestLoot {
        val base = Loot.rollChest(chestType)
        return ChestLoot((base.coins * difficulty.rewardMult).toInt(), base.gems)
    }
}
