package com.lumi.wildrealms.data

import kotlinx.serialization.Serializable

@Serializable
data class MissionDef(
    val id: String,
    val title: String,
    val description: String,
    val goal: Int,
    /** Lifetime statistic key the mission tracks. */
    val stat: MissionStat,
    val rewardCoins: Int = 0,
    val rewardGems: Int = 0,
)

enum class MissionStat { totalKills, bestTime, totalChests, totalBosses, totalCoins, totalRuns }

object Missions {
    val ALL: List<MissionDef> = listOf(
        MissionDef("kill_100", "Slayer", "Defeat 100 enemies", 100, MissionStat.totalKills, rewardCoins = 150),
        MissionDef("survive_3", "Survivor", "Survive 3 minutes in a run", 180, MissionStat.bestTime, rewardCoins = 100),
        MissionDef("chests_2", "Treasure Hunter", "Open 2 chests", 2, MissionStat.totalChests, rewardGems = 10),
        MissionDef("boss_1", "Boss Slayer", "Defeat 1 boss", 1, MissionStat.totalBosses, rewardGems = 20),
        MissionDef("coins_500", "Rich", "Collect 500 coins", 500, MissionStat.totalCoins, rewardCoins = 300),
        MissionDef("play_10", "Explorer", "Complete 10 runs", 10, MissionStat.totalRuns, rewardGems = 15),
        MissionDef("chests_5", "Chest Collector", "Open 5 chests", 5, MissionStat.totalChests, rewardGems = 25),
        MissionDef("boss_3", "Golem Hunter", "Defeat 3 bosses", 3, MissionStat.totalBosses, rewardCoins = 500),
        MissionDef("survive_5", "Survivor V", "Survive a full 5-minute run", 300, MissionStat.bestTime, rewardCoins = 400),
        MissionDef("kill_1000", "Warden", "Defeat 1000 enemies", 1000, MissionStat.totalKills, rewardCoins = 1000),
        MissionDef("boss_5", "Golem Crusher", "Defeat 5 bosses", 5, MissionStat.totalBosses, rewardGems = 50),
        MissionDef("runs_25", "Veteran", "Complete 25 runs", 25, MissionStat.totalRuns, rewardGems = 25),
        MissionDef("chests_10", "Hoarder", "Open 10 chests", 10, MissionStat.totalChests, rewardGems = 40),
    )
}
