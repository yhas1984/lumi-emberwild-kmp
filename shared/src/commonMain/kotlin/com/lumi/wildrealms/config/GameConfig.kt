package com.lumi.wildrealms.config

import com.lumi.wildrealms.core.jsRound
import kotlin.math.pow

/** Central game balance configuration (port of data/gameConfig.ts). */
object GAME {
    const val width = 720.0
    const val height = 1280.0
    const val worldWidth = 900.0
    const val worldHeight = 1600.0
    const val runDuration = 300.0
    const val bossAt = 300.0

    data class PlayerBase(
        val maxHealth: Int,
        val speed: Double,
        val damage: Double,
        val fireRate: Double,
        val projSpeed: Double,
        val range: Double,
        val critChance: Double,
        val critMult: Double,
        val magnet: Double,
        val regen: Double,
    )

    val player = PlayerBase(
        maxHealth = 100, speed = 230.0, damage = 12.0, fireRate = 1.4,
        projSpeed = 520.0, range = 300.0, critChance = 0.05, critMult = 1.6,
        magnet = 90.0, regen = 0.0,
    )

    fun xpToNext(level: Int): Int = jsRound(10 * 1.16.pow((level - 1).toDouble()))
    fun accountXpToNext(level: Int): Int = jsRound(100 * 1.25.pow((level - 1).toDouble()))

    data class Waves(
        val startInterval: Double,
        val endInterval: Double,
        val maxEnemies: Int,
        val eliteChance: Double,
        val bossIncomingSeconds: Double,
    )

    val waves = Waves(startInterval = 1.4, endInterval = 0.55, maxEnemies = 40, eliteChance = 0.08, bossIncomingSeconds = 8.0)

    data class Boss(val health: Int, val damage: Int, val speed: Double)
    val boss = Boss(health = 5500, damage = 16, speed = 95.0)

    data class RunRewards(
        val victoryCoins: Int,
        val defeatCoins: Int,
        val victoryXp: Int,
        val defeatXp: Int,
        val accountXpPerKill: Int,
        val accountXpPerSecond: Int,
        val accountXpPerBoss: Int,
        val accountLevelUpGems: Int,
    )

    val runRewards = RunRewards(
        victoryCoins = 100, defeatCoins = 15, victoryXp = 60, defeatXp = 20,
        accountXpPerKill = 2, accountXpPerSecond = 1, accountXpPerBoss = 40, accountLevelUpGems = 10,
    )

    data class Chests(val eliteChestChance: Double, val bossChest: String, val bossChestMythicChance: Double)
    val chests = Chests(eliteChestChance = 0.22, bossChest = "GOLD", bossChestMythicChance = 0.25)

    data class Eggs(val bossEggChance: Double, val creatureMaxLevel: Int)
    val eggs = Eggs(bossEggChance = 0.12, creatureMaxLevel = 5)
}
