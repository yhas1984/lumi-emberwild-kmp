package com.lumi.wildrealms.core

import kotlin.math.floor
import kotlin.random.Random

/**
 * Deterministic-friendly RNG helpers (port of src/utils/rng.ts).
 * Uses Kotlin Random so tests can seed it for reproducibility.
 */
object Rng {
    private var random: Random = Random.Default

    fun seed(seed: Int) {
        random = Random(seed)
    }

    fun next(): Double = random.nextDouble()

    /** Inclusive integer range [min, max]. */
    fun randInt(min: Int, max: Int): Int {
        if (max <= min) return min
        return min + random.nextInt(max - min + 1)
    }

    fun chance(probability: Double): Boolean = random.nextDouble() < probability

    fun <T> pick(items: List<T>): T = items[random.nextInt(items.size)]

    /** Weighted pick; weights of 0 are never selected. Returns null when total weight is 0. */
    fun <T> weightedPick(items: List<T>, weightOf: (T) -> Double): T? {
        val total = items.sumOf(weightOf)
        if (total <= 0.0) return null
        var roll = random.nextDouble() * total
        for (item in items) {
            roll -= weightOf(item)
            if (roll <= 0.0) return item
        }
        return items.last()
    }
}

/** Round half away from zero like Math.round in JS/TS (negative halves go up). */
fun jsRound(value: Double): Int {
    return floor(value + 0.5).toInt()
}
