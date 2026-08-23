package com.lumi.wildrealms.save

import com.lumi.wildrealms.data.Difficulties
import com.lumi.wildrealms.data.DifficultyId
import kotlinx.serialization.Serializable

const val SAVE_VERSION = 3

@Serializable
data class SaveData(
    val saveVersion: Int = SAVE_VERSION,
    val account: Account = Account(),
    val currency: Currency = Currency(),
    val creatures: List<CreatureInstance> = emptyList(),
    val sanctuary: Map<String, Int> = mapOf("treeOfLife" to 0, "forge" to 0, "hatchery" to 0, "portal" to 0),
    val missionsClaimed: List<String> = emptyList(),
    val settings: Settings = Settings(),
    val statistics: Statistics = Statistics(),
    val daily: Daily = Daily(),
) {
    @Serializable
    data class Account(
        val level: Int = 1,
        val xp: Int = 0,
        val difficulty: DifficultyId = DifficultyId.normal,
        val difficultyUnlocked: Int = 0,
    )

    @Serializable
    data class Currency(val coins: Int = 0, val gems: Int = 0)

    @Serializable
    data class CreatureInstance(val defId: String, val level: Int = 1)

    @Serializable
    data class Settings(val sfx: Boolean = true, val music: Boolean = true, val shake: Boolean = true)

    @Serializable
    data class Statistics(
        val totalKills: Int = 0,
        val totalRuns: Int = 0,
        val bestTime: Int = 0,
        val totalCoins: Int = 0,
        val totalBosses: Int = 0,
        val totalChests: Int = 0,
    )

    @Serializable
    data class Daily(val lastClaimDay: String = "", val streak: Int = 0)
}

/** Defensive migration from any persisted shape to the current schema (port of migrateSave). */
fun migrateSave(
    saveVersion: Int?,
    accountLevel: Int?,
    accountXp: Int?,
    difficultyRaw: String?,
    difficultyUnlocked: Int?,
    coins: Int?,
    gems: Int?,
): SaveData {
    val base = SaveData()
    val idOrNull = difficultyRaw?.let { raw ->
        Difficulties.ALL.firstOrNull { it.id.name == raw }?.id
    }
    return base.copy(
        saveVersion = SAVE_VERSION,
        account = base.account.copy(
            level = accountLevel ?: base.account.level,
            xp = accountXp ?: base.account.xp,
            difficulty = idOrNull ?: DifficultyId.normal,
            difficultyUnlocked = Difficulties.clampUnlocked(difficultyUnlocked ?: 0),
        ),
        currency = base.currency.copy(
            coins = coins ?: 0,
            gems = gems ?: 0,
        ),
    )
}
