package com.lumi.wildrealms.data

data class ShopItemDef(
    val id: String,
    val name: String,
    val emoji: String,
    val description: String,
    val costGems: Int,
    val kind: String, // "egg" | "coins"
    val amount: Int? = null,
)

object Shop {
    val ITEMS: List<ShopItemDef> = listOf(
        ShopItemDef("egg", "Mysterious Egg", "🥚", "Hatch a random creature instantly.", 40, "egg"),
        ShopItemDef("coins1000", "Coin Pouch", "💰", "Instantly gain 1,000 coins.", 15, "coins", amount = 1000),
    )
}
