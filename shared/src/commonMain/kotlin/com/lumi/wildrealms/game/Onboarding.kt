package com.lumi.wildrealms.game

/**
 * Estado del tutorial de primer arranque (port de lumi_onboarded).
 * El overlay vive en la plataforma; aquí solo el flag persistido.
 */
class Onboarding(private val store: FlagStore) {
    interface FlagStore {
        fun get(key: String): String?
        fun set(key: String, value: String)
    }

    var active = false
        private set

    /** Se llama al arrancar una run: activa el overlay solo la primera vez. */
    fun beginRun(): Boolean {
        if (store.get(KEY) == "1") {
            active = false
            return false
        }
        active = true
        return true
    }

    fun dismiss() {
        store.set(KEY, "1")
        active = false
    }

    companion object { const val KEY = "lumi_onboarded" }
}
