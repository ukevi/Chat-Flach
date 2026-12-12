package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun GeminiSparkleIcon(
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    animated: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "gemini_sparkle")
    val rotation by if (animated) {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(6000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "rotation"
        )
    } else {
        androidx.compose.runtime.remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    }

    val pulseScale by if (animated) {
        infiniteTransition.animateFloat(
            initialValue = 0.85f,
            targetValue = 1.15f,
            animationSpec = infiniteRepeatable(
                animation = tween(1500, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse"
        )
    } else {
        androidx.compose.runtime.remember { androidx.compose.runtime.mutableFloatStateOf(1f) }
    }

    val gradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFF4A80F0),
            Color(0xFF9D65F9),
            Color(0xFFED5F88),
            Color(0xFF24D0E7)
        ),
        start = Offset(0f, 0f),
        end = Offset(size.value * 2, size.value * 2)
    )

    Canvas(modifier = modifier.size(size)) {
        val width = this.size.width
        val height = this.size.height
        val cx = width / 2f
        val cy = height / 2f

        rotate(degrees = rotation, pivot = Offset(cx, cy)) {
            val scale = pulseScale
            val r = (width / 2f) * scale
            val innerR = r * 0.28f

            val path = Path().apply {
                moveTo(cx, cy - r)
                // Top to right
                quadraticTo(cx + innerR, cy - innerR, cx + r, cy)
                // Right to bottom
                quadraticTo(cx + innerR, cy + innerR, cx, cy + r)
                // Bottom to left
                quadraticTo(cx - innerR, cy + innerR, cx - r, cy)
                // Left to top
                quadraticTo(cx - innerR, cy - innerR, cx, cy - r)
                close()
            }

            drawPath(
                path = path,
                brush = gradient
            )

            // Small secondary mini sparkle in bottom-right
            val miniR = r * 0.35f
            val miniCx = cx + r * 0.55f
            val miniCy = cy - r * 0.55f
            val miniInner = miniR * 0.25f

            val miniPath = Path().apply {
                moveTo(miniCx, miniCy - miniR)
                quadraticTo(miniCx + miniInner, miniCy - miniInner, miniCx + miniR, miniCy)
                quadraticTo(miniCx + miniInner, miniCy + miniInner, miniCx, miniCy + miniR)
                quadraticTo(miniCx - miniInner, miniCy + miniInner, miniCx - miniR, miniCy)
                quadraticTo(miniCx - miniInner, miniCy - miniInner, miniCx, miniCy - miniR)
                close()
            }

            drawPath(
                path = miniPath,
                brush = gradient
            )
        }
    }
}
