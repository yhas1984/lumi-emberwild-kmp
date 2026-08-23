package com.lumi.wildrealms

import com.lumi.wildrealms.core.Rng
import com.lumi.wildrealms.core.jsRound
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RngTest {

    @Test
    fun randIntIsInclusiveInRange() {
        Rng.seed(42)
        repeat(200) {
            val v = Rng.randInt(2, 5)
            assertTrue(v in 2..5)
        }
        assertEquals(3, Rng.randInt(3, 3))
    }

    @Test
    fun weightedPickNeverSelectsZeroWeight() {
        Rng.seed(7)
        val items = listOf("a", "b")
        repeat(100) {
            val picked = Rng.weightedPick(items) { if (it == "a") 1.0 else 0.0 }
            assertEquals("a", picked)
        }
    }

    @Test
    fun jsRoundMatchesJsSemantics() {
        assertEquals(3, jsRound(2.5))
        assertEquals(-2, jsRound(-2.5))
        assertEquals(2, jsRound(2.4))
    }
}
