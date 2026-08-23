package com.lumi.wildrealms.core

import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

/** Core math helpers (port of src/utils/math.ts). */
fun clamp(value: Double, minValue: Double, maxValue: Double): Double =
    max(minValue, min(maxValue, value))

fun clamp(value: Int, minValue: Int, maxValue: Int): Int =
    max(minValue, min(maxValue, value))

fun lerp(a: Double, b: Double, t: Double): Double = a + (b - a) * clamp(t, 0.0, 1.0)

fun dist(x1: Double, y1: Double, x2: Double, y2: Double): Double =
    hypot(x2 - x1, y2 - y1)

fun formatTime(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return "$m:${s.toString().padStart(2, '0')}"
}
