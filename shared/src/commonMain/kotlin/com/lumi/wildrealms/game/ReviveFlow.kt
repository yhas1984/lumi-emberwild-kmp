package com.lumi.wildrealms.game

/** Estado de la oferta de revivir dentro de una run. */
sealed class ReviveOffer {
    object None : ReviveOffer()
    data class Pending(val deathCount: Int) : ReviveOffer()
    data class Accepted(val restoredFullHealth: Boolean) : ReviveOffer()
    data class Declined(val reason: String) : ReviveOffer()
}

/**
 * Máquina de estados del revive: se ofrece solo la primera muerte de cada run,
 * requiere completar un ad recompensado (el shell nativo lo confirma).
 */
class ReviveFlow {
    var deathCount = 0
        private set
    private var used = false

    /** El jugador muere: ¿corresponde ofrecer revive? */
    fun onPlayerDeath(): ReviveOffer {
        deathCount += 1
        if (used) return ReviveOffer.Declined("already_used")
        return ReviveOffer.Pending(deathCount)
    }

    /** El ad recompensado terminó correctamente. */
    fun completeRewardedAd(): ReviveOffer.Accepted {
        used = true
        return ReviveOffer.Accepted(restoredFullHealth = true)
    }

    /** El jugador rechaza o falla el ad. */
    fun decline(reason: String): ReviveOffer.Declined = ReviveOffer.Declined(reason)

    val available: Boolean get() = !used
}
