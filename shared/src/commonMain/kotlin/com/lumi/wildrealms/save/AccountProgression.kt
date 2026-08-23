package com.lumi.wildrealms.save

import com.lumi.wildrealms.config.GAME

data class AccountLevelUp(val newLevel: Int, val gemsGranted: Int)

/** Curva de XP de cuenta (port de GameManager.addAccountXp). */
object AccountProgression {
    /**
     * Aplica XP a la cuenta y devuelve las subidas de nivel ocurridas.
     * Cada subida otorga gemas (GAME.runRewards.accountLevelUpGems).
     */
    fun applyXp(data: SaveData, amount: Int): List<AccountLevelUp> {
        if (amount <= 0) return emptyList()
        var xp = data.account.xp + amount
        var level = data.account.level
        var gems = data.currency.gems
        val levelUps = mutableListOf<AccountLevelUp>()
        while (xp >= GAME.accountXpToNext(level)) {
            xp -= GAME.accountXpToNext(level)
            level += 1
            gems += GAME.runRewards.accountLevelUpGems
            levelUps.add(AccountLevelUp(level, GAME.runRewards.accountLevelUpGems))
        }
        // Escribimos de vuelta en la instancia (data class mutada por el caller).
        data.account = data.account.copy(xp = xp, level = level)
        data.currency = data.currency.copy(gems = gems)
        return levelUps
    }
}
