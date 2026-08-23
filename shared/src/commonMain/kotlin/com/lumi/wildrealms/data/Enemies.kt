package com.lumi.wildrealms.data

import kotlinx.serialization.Serializable

enum class Behavior { chase, sine, burst, ranged }

@Serializable
data class EnemyDef(
    val id: EnemyId,
    val name: String,
    val color: Long,
    val radius: Int,
    val health: Int,
    val damage: Int,
    val speed: Double,
    val xpReward: Int,
    val behavior: Behavior,
    val coins: List<Int>,
)

@Serializable
enum class EnemyId { slime, bat, spider, wolf, spitter, mimic }

object Enemies {
    val slime = EnemyDef(EnemyId.slime, "Slime", 0x4ecb6f, 20, 18, 8, 70.0, 3, Behavior.chase, listOf(1, 2))
    val bat = EnemyDef(EnemyId.bat, "Bat", 0x8b5cf6, 15, 14, 6, 135.0, 2, Behavior.sine, listOf(1, 2))
    val spider = EnemyDef(EnemyId.spider, "Spider", 0x3c3c4d, 17, 30, 10, 55.0, 5, Behavior.chase, listOf(1, 3))
    val wolf = EnemyDef(EnemyId.wolf, "Wolf", 0x8b8f9e, 21, 14, 14, 120.0, 6, Behavior.burst, listOf(2, 3))
    val spitter = EnemyDef(EnemyId.spitter, "Spitter", 0x6bd6a0, 17, 20, 7, 60.0, 4, Behavior.ranged, listOf(1, 2))
    val mimic = EnemyDef(EnemyId.mimic, "Mimic", 0x7a6f9e, 13, 10, 5, 150.0, 2, Behavior.chase, listOf(1, 2))

    val ALL: Map<EnemyId, EnemyDef> = listOf(slime, bat, spider, wolf, spitter, mimic).associateBy { it.id }
}

fun enemyHpScale(minute: Int): Double = 1 + 0.18 * minute
fun enemyDmgScale(minute: Int): Double = 1 + 0.1 * minute

/** Wave composition per elapsed minute (index 0 = minute 0..1). */
val WAVE_MIX: Array<Map<EnemyId, Int>> = arrayOf(
    mapOf(EnemyId.slime to 5, EnemyId.bat to 3, EnemyId.spider to 1, EnemyId.wolf to 0, EnemyId.spitter to 0, EnemyId.mimic to 0),
    mapOf(EnemyId.slime to 4, EnemyId.bat to 4, EnemyId.spider to 2, EnemyId.wolf to 1, EnemyId.spitter to 1, EnemyId.mimic to 1),
    mapOf(EnemyId.slime to 3, EnemyId.bat to 4, EnemyId.spider to 3, EnemyId.wolf to 2, EnemyId.spitter to 2, EnemyId.mimic to 2),
    mapOf(EnemyId.slime to 2, EnemyId.bat to 4, EnemyId.spider to 3, EnemyId.wolf to 3, EnemyId.spitter to 2, EnemyId.mimic to 3),
    mapOf(EnemyId.slime to 2, EnemyId.bat to 3, EnemyId.spider to 4, EnemyId.wolf to 4, EnemyId.spitter to 3, EnemyId.mimic to 4),
)

fun waveMixFor(minute: Int): Map<EnemyId, Int> =
    WAVE_MIX[minute.coerceIn(0, WAVE_MIX.size - 1)]
