package com.lumi.wildrealms.telemetry

/**
 * Buffer de eventos en memoria (port del patrón MockAnalyticsService):
 * permite a los tests e2e afirmar comportamientos sin backend.
 */
class GameEventBuffer {
    data class Event(val event: String, val payload: Map<String, Any?>, val atMillis: Long)

    private val buffer = ArrayDeque<Event>()

    fun track(event: String, payload: Map<String, Any?> = emptyMap(), atMillis: Long = 0L) {
        buffer.addLast(Event(event, payload, atMillis))
        if (buffer.size > MAX) buffer.removeFirst()
    }

    fun all(): List<Event> = buffer.toList()

    fun count(event: String): Int = buffer.count { it.event == event }

    fun has(event: String): Boolean = buffer.any { it.event == event }

    fun clear() = buffer.clear()

    companion object { private const val MAX = 500 }
}
