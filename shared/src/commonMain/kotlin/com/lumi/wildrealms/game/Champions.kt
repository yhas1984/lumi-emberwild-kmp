package com.lumi.wildrealms.game

import com.lumi.wildrealms.core.Rng

enum class ChampionKind { IRONBRUTE, HEXWEAVER, STORMCALLER }

data class ChampionSpawn(val kind: ChampionKind, val name: String, val healthMult: Double, val damageMult: Double, val speed: Double)

/** Spawns one named champion every ~2 minutes of run time. */
object Champions {
    private const val INTERVAL_SECONDS = 120.0

    /** Returns true exactly once when a champion is due at [time] seconds. */
    fun due(time: Double, spawnedCount: Int): Boolean =
        time >= INTERVAL_SECONDS * (spawnedCount + 1)

    fun next(spawnedCount: Int): ChampionSpawn {
        val kinds = ChampionKind.entries
        val kind = kinds[spawnedCount % kinds.size]
        return when (kind) {
            ChampionKind.IRONBRUTE -> ChampionSpawn(kind, "Ironbrute", 8.0, 2.0, 55.0)
            ChampionKind.HEXWEAVER -> ChampionSpawn(kind, "Hexweaver", 5.0, 2.5, 75.0)
            ChampionKind.STORMCALLER -> ChampionSpawn(kind, "Stormcaller", 6.0, 2.2, 95.0)
        }
    }
}
