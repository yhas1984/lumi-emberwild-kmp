package com.lumi.wildrealms.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp

/**
 * Joystick virtual: arrastra desde cualquier punto del área.
 * Expone ejes normalizados (-1..1) para la simulación compartida.
 */
@Composable
fun VirtualJoystick(
    onAxis: (x: Float, y: Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val knob = remember { mutableFloatStateOf(Offset.Zero) }
    val radiusPx = 140f

    Canvas(
        modifier = modifier
            .size(300.dp)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { start -> knob.value = start },
                    onDrag = { change, _ ->
                        change.consume()
                        val dx = change.position.x - knob.value.x
                        val dy = change.position.y - knob.value.y
                        val len = kotlin.math.sqrt(dx * dx + dy * dy)
                        if (len > 0f) {
                            val clamped = (len / radiusPx).coerceAtMost(1f)
                            onAxis(dx / len * clamped, dy / len * clamped)
                        }
                    },
                    onDragEnd = { onAxis(0f, 0f) },
                    onDragCancel = { onAxis(0f, 0f) },
                )
            },
    ) {
        // Base del stick
        drawCircle(color = Color(0x333B4A7A), radius = radiusPx, center = center)
        drawCircle(color = Color(0x663B4A7A), radius = radiusPx, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 6f), center = center)
        // Knob en la posición del dedo relativa al centro
        val kx = (knob.value.x - size.width / 2).coerceIn(-radiusPx, radiusPx)
        val ky = (knob.value.y - size.height / 2).coerceIn(-radiusPx, radiusPx)
        drawCircle(color = Color(0xCCFFD76B), radius = 42f, center = Offset(size.width / 2 + kx, size.height / 2 + ky))
    }
}
