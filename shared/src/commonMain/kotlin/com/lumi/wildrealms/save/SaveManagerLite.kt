package com.lumi.wildrealms.save

import com.lumi.wildrealms.game.GameCore
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * Gestor de guardado ligero (port de SaveManager): carga con migración,
 * actualización atómica y un puerto compatible con GameCore.
 */
class SaveManagerLite {
    var data: SaveData = SaveData()
        private set

    /** Carga desde JSON crudo aplicando la migración defensiva. */
    fun loadFromJson(raw: String?): SaveData {
        data = if (raw.isNullOrBlank()) {
            SaveData()
        } else {
            runCatching { Json.decodeFromString(SaveData.serializer(), raw) }.getOrElse { SaveData() }
        }
        return data
    }

    fun load(raw: JsonObject?): SaveData {
        val v = raw?.get("saveVersion")?.let { it.jsonPrimitive.int } ?: 0
        val lvl = raw?.get("account")?.jsonObject?.get("level")?.let { it.jsonPrimitive.int }
        val xp = raw?.get("account")?.jsonObject?.get("xp")?.let { it.jsonPrimitive.int }
        val diffRaw = raw?.get("account")?.jsonObject?.get("difficulty")?.let { it.jsonPrimitive.content }
        val unlocked = raw?.get("account")?.jsonObject?.get("difficultyUnlocked")?.let { it.jsonPrimitive.int }
        val coins = raw?.get("currency")?.jsonObject?.get("coins")?.let { it.jsonPrimitive.int }
        val gems = raw?.get("currency")?.jsonObject?.get("gems")?.let { it.jsonPrimitive.int }
        data = migrateSave(v, lvl, xp, diffRaw, unlocked, coins, gems)
        return data
    }

    /** Actualización atómica del save. */
    fun update(transform: (SaveData) -> Unit): SaveData {
        transform(data)
        return data
    }

    /** Puerto que consume GameCore. */
    fun asPort(): GameCore.SavePort = object : GameCore.SavePort {
        override fun currentDifficultyId(): com.lumi.wildrealms.data.DifficultyId? =
            Difficulties.ALL.firstOrNull { it.id == data.account.difficulty }?.id

        override fun difficultyUnlockedIndex(): Int = data.account.difficultyUnlocked

        override fun update(transform: (GameCore.SaveWriter) -> Unit) {
            transform(object : GameCore.SaveWriter {
                override fun setDifficulty(id: com.lumi.wildrealms.data.DifficultyId) {
                    data.account = data.account.copy(difficulty = id)
                }
                override fun setDifficultyUnlocked(index: Int) {
                    data.account = data.account.copy(difficultyUnlocked = index)
                }
                override fun addAccountXp(amount: Int) {
                    AccountProgression.applyXp(data, amount)
                }
                override fun addTotalRuns() {
                    data.statistics = data.statistics.copy(totalRuns = data.statistics.totalRuns + 1)
                }
                override fun bumpBestTime(seconds: Int) {
                    if (seconds > data.statistics.bestTime) {
                        data.statistics = data.statistics.copy(bestTime = seconds)
                    }
                }
                override fun addGems(amount: Int) {
                    data.currency = data.currency.copy(gems = data.currency.gems + amount)
                }
            })
        }
    }
}
