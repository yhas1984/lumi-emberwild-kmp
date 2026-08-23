package com.lumi.wildrealms

import com.lumi.wildrealms.game.ChestFactory
import com.lumi.wildrealms.game.ChestTier
import com.lumi.wildrealms.game.ReviveFlow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ReviveFlowTest {

    @Test
    fun firstDeathOffersRevive() {
        val flow = ReviveFlow()
        val offer = flow.onPlayerDeath()
        assertTrue(offer is com.lumi.wildrealms.game.ReviveOffer.Pending)
    }

    @Test
    fun secondDeathDoesNotOfferRevive() {
        val flow = ReviveFlow()
        flow.onPlayerDeath()
        flow.completeRewardedAd()
        val second = flow.onPlayerDeath()
        assertTrue(second is com.lumi.wildrealms.game.ReviveOffer.Declined)
    }

    @Test
    fun declineAlsoConsumesTheOffer() {
        val flow = ReviveFlow()
        flow.onPlayerDeath()
        flow.decline("user_refused")
        val again = flow.onPlayerDeath()
        assertTrue(again is com.lumi.wildrealms.game.ReviveOffer.Declined)
        assertEquals(false, flow.available)
    }
}

class ChestFactoryTest {

    @Test
    fun randomTierIsAlwaysAValidTier() {
        repeat(50) {
            val t = ChestFactory.randomTier()
            assertTrue(t in ChestTier.entries)
        }
    }

    @Test
    fun openReturnsLootOnce() {
        val chest = ChestFactory.create(1, 10.0, 10.0, ChestTier.GOLD)
        val loot = chest.open()
        assertTrue(loot.coins > 0 || loot.gems > 0)
        var threw = false
        try { chest.open() } catch (e: Exception) { threw = true }
        assertTrue(threw, "re-opening must fail")
    }

    @Test
    fun bossChestIsGoldOrMythic() {
        repeat(20) {
            val t = ChestFactory.bossChest()
            assertTrue(t == ChestTier.GOLD || t == ChestTier.MYTHIC)
        }
    }
}
