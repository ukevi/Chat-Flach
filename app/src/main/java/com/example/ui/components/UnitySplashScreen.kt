package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/**
 * Authentic "Made with Unity" Splash Screen shown on initial app startup,
 * giving the complete look and feel of a Unity engine export.
 */
@Composable
fun UnitySplashScreen(
    onSplashFinished: () -> Unit
) {
    ChatFlashSplashScreen(onSplashFinished = onSplashFinished)
}

/**
 * Vector rendering of the iconic Unity 3D tripartite arrow/cube logo.
 */
@Composable
fun UnityLogoVector(
    modifier: Modifier = Modifier,
    alpha: Float = 1f,
    tint: Color = Color.White
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val radius = w * 0.42f
        val color = tint.copy(alpha = alpha)

        val strokeWidth = w * 0.12f

        // Draw the 3 interlocking directional wings of the Unity logo
        // Top arrow (pointing at 90 deg up)
        drawUnityWing(cx, cy, radius, -90f, color, strokeWidth)
        // Bottom-Right arrow (pointing at 30 deg down-right)
        drawUnityWing(cx, cy, radius, 30f, color, strokeWidth)
        // Bottom-Left arrow (pointing at 150 deg down-left)
        drawUnityWing(cx, cy, radius, 150f, color, strokeWidth)

        // Center cube diamond
        val centerSize = radius * 0.32f
        val centerPath = Path().apply {
            moveTo(cx, cy - centerSize)
            lineTo(cx + centerSize, cy)
            lineTo(cx, cy + centerSize)
            lineTo(cx - centerSize, cy)
            close()
        }
        drawPath(path = centerPath, color = color)
    }
}

private fun DrawScope.drawUnityWing(
    cx: Float,
    cy: Float,
    radius: Float,
    angleDegrees: Float,
    color: Color,
    strokeWidth: Float
) {
    val angleRad = Math.toRadians(angleDegrees.toDouble())
    val tipX = cx + (radius * Math.cos(angleRad)).toFloat()
    val tipY = cy + (radius * Math.sin(angleRad)).toFloat()

    val leftAngleRad = Math.toRadians((angleDegrees + 130).toDouble())
    val rightAngleRad = Math.toRadians((angleDegrees - 130).toDouble())

    val innerRadius = radius * 0.45f
    val p1X = tipX + (innerRadius * Math.cos(leftAngleRad)).toFloat()
    val p1Y = tipY + (innerRadius * Math.sin(leftAngleRad)).toFloat()

    val p2X = tipX + (innerRadius * Math.cos(rightAngleRad)).toFloat()
    val p2Y = tipY + (innerRadius * Math.sin(rightAngleRad)).toFloat()

    val path = Path().apply {
        moveTo(p1X, p1Y)
        lineTo(tipX, tipY)
        lineTo(p2X, p2Y)
    }

    drawPath(
        path = path,
        color = color,
        style = Stroke(
            width = strokeWidth,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
    )
}
