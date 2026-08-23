package com.lumi.wildrealms.data

import kotlinx.serialization.Serializable

enum class DifficultyId { normal, hard, nightmare, infernal }

@Serializable
data class DifficultyDef(
    val id: DifficultyId,
    val name: String,
    val emoji: String,
    val enemyHp: Double,
    val enemyDmg: Double,
    val spawnInterval: Double,
    val eliteChanceAdd: Double,
    val bossHp: Double,
    val bossDmg: Double,
    val rewardMult: Double,
    val xpMult: Double,
)

object Difficulties {
    val normal = DifficultyDef(DifficultyId.normal, "Normal", "🌱", 1.0, 1.0, 1.0, 0.0, 1.0, 1.0, 1.0, 1.0)
    val hard = DifficultyDef(DifficultyId.hard, "Difícil", "🔥", 1.5, 1.25, 0.85, 0.04, 2.2, 1.3, 1.3, 1.25)
    val nightmare = DifficultyDef(DifficultyId.nightmare, "Pesadilla", "🌑", 2.2, 1.6, 0.72, 0.08, 3.6, 1.7, 1.7, 1.6)
    val infernal = DifficultyDef(DifficultyId.infernal, "Infernal", "💀", 3.2, 2.1, 0.6, 0.12, 5.5, 2.2, 2.2, 2.0)

    val ALL = listOf(normal, hard, nightmare, infernal)
    private val byId = ALL.associateBy { it.id }
    val DEFAULT = normal

    fun byId(id: DifficultyId?): DifficultyDef = byId[id] ?: DEFAULT

    /** The tier after [current], or null when the hardest is active. */
    fun next(current: DifficultyDef): DifficultyDef? {
        val idx = ALL.indexOfFirst { it.id == current.id }
        return if (idx in 0 until ALL.size - 1) ALL[idx + 1] else null
    }

    /** Unlock index is clamped to the catalog size. */
    fun clampUnlocked(index: Int): Int = index.coerceIn(0, ALL.size - 1)
}
