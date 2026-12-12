package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localization.LocalAppStrings
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * ChatFlash Splash Screen:
 * - Pure deep black background (#000000)
 * - 3D Equilateral Triangle Logo divided into 3 faceted parts:
 *   1. Top part: Gradient from Orange to Red (#FF9100 -> #FF1744)
 *   2. Right part: Gradient from Pink to Purple (#FF4081 -> #7C4DFF)
 *   3. Bottom-Left part: Gradient from Turquoise to Green (#00E5FF -> #00E676)
 * - Animation phases:
 *   1. Initial: 3 separated pieces appear from top, right, and left.
 *   2. Fusion (الاندماج): Pieces glide synchronously to the center and merge seamlessly.
 *   3. Text Reveal: "ChatFlash" appears right below the triangle with an intense ambient glow.
 */
@Composable
fun ChatFlashSplashScreen(
    onSplashFinished: () -> Unit
) {
    val strings = LocalAppStrings.current
    // Animation progress states
    val piecesAlpha = remember { Animatable(0f) }
    val mergeProgress = remember { Animatable(0f) } // 0f = fully separated, 1f = fully merged
    val fusionFlash = remember { Animatable(0f) }   // 0f to 1f to 0f shockwave flash
    val textAlpha = remember { Animatable(0f) }
    val textScale = remember { Animatable(0.85f) }
    val textGlow = remember { Animatable(0f) }
    val screenAlpha = remember { Animatable(1f) }

    var isDismissed by remember { mutableStateOf(false) }

    // Subtle ambient breathing glow once assembled
    val infiniteTransition = rememberInfiniteTransition(label = "splash_infinite")
    val pulseGlow by infiniteTransition.animateFloat(
        initialValue = 0.75f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_glow"
    )

    LaunchedEffect(Unit) {
        // Step 1: Fade in the 3 separated pieces (0 -> 300ms)
        piecesAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 350, easing = LinearEasing)
        )

        // Step 2: The Merge (الاندماج) - pieces move together towards center (350ms -> 1200ms)
        mergeProgress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )

        // Step 3: Impact Flash & Shockwave at point of contact
        launch {
            fusionFlash.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing)
            )
            fusionFlash.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 350, easing = LinearEasing)
            )
        }

        // Step 4: Text Reveal "ChatFlash" right after fusion with Glow (1200ms -> 1800ms)
        launch {
            textScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        launch {
            textGlow.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing)
            )
        }
        textAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing)
        )

        // Step 5: Hold on screen to admire the logo
        delay(1200)

        // Step 6: Smooth fade out of the entire splash screen into the main app
        screenAlpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing)
        )
        isDismissed = true
        onSplashFinished()
    }

    if (!isDismissed) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF000000)) // Pure deep black background
                .alpha(screenAlpha.value)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    isDismissed = true
                    onSplashFinished()
                }
                .testTag("chatflash_splash_screen"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Animated 3D Equilateral Triangle with 3 Faceted Pieces
                Box(
                    modifier = Modifier.size(190.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Ambient background glow behind the triangle
                    if (mergeProgress.value > 0.4f) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .scale(1.2f * pulseGlow)
                        ) {
                            val center = Offset(size.width / 2f, size.height * 0.52f)
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFFFF4081).copy(alpha = 0.22f * mergeProgress.value),
                                        Color(0xFF00E5FF).copy(alpha = 0.18f * mergeProgress.value),
                                        Color(0xFFFF9100).copy(alpha = 0.14f * mergeProgress.value),
                                        Color.Transparent
                                    ),
                                    center = center,
                                    radius = size.width * 0.65f
                                ),
                                center = center,
                                radius = size.width * 0.65f
                            )
                        }
                    }

                    // The 3D Triangle Pieces Canvas
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(piecesAlpha.value)
                    ) {
                        draw3DTriangleParts(
                            mergeProgress = mergeProgress.value,
                            fusionFlash = fusionFlash.value
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // "ChatFlash" Brand Typography with Glow Effect
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .alpha(textAlpha.value)
                        .scale(textScale.value)
                ) {
                    // Glow Layer Behind Text (Multiple Soft Color Auras)
                    if (textGlow.value > 0f) {
                        Text(
                            text = "ChatFlash",
                            color = Color(0xFF00E5FF).copy(alpha = 0.45f * textGlow.value * pulseGlow),
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.SansSerif,
                            letterSpacing = 2.sp,
                            modifier = Modifier.graphicsLayer {
                                translationX = -1.5f
                                translationY = 1.5f
                                alpha = 0.6f
                            }
                        )
                        Text(
                            text = "ChatFlash",
                            color = Color(0xFFFF4081).copy(alpha = 0.45f * textGlow.value * pulseGlow),
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.SansSerif,
                            letterSpacing = 2.sp,
                            modifier = Modifier.graphicsLayer {
                                translationX = 1.5f
                                translationY = -1.5f
                                alpha = 0.6f
                            }
                        )
                        Text(
                            text = "ChatFlash",
                            color = Color(0xFFFF9100).copy(alpha = 0.35f * textGlow.value),
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.SansSerif,
                            letterSpacing = 2.sp,
                            modifier = Modifier.graphicsLayer {
                                translationY = 2.5f
                                alpha = 0.5f
                            }
                        )
                    }

                    // Main Sharp Text
                    Text(
                        text = "ChatFlash",
                        color = Color.White,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.SansSerif,
                        letterSpacing = 2.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Tagline fading in softly
                Text(
                    text = strings.appTagline,
                    color = Color(0xFF94A3B8).copy(alpha = textAlpha.value * 0.9f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.5.sp,
                    modifier = Modifier.alpha(textAlpha.value)
                )
            }
        }
    }
}

/**
 * Draws the 3D Equilateral Triangle split into 3 faceted sections:
 * - Top piece: Orange -> Red
 * - Right piece: Pink -> Purple
 * - Bottom-Left piece: Turquoise -> Green
 *
 * Each piece has 3D facet bevels with light/shadow shading to give authentic 3D depth.
 */
private fun DrawScope.draw3DTriangleParts(
    mergeProgress: Float, // 0f = separated, 1f = converged
    fusionFlash: Float    // 0f to 1f impact pulse
) {
    val w = size.width
    val h = size.height

    // Equilateral triangle geometry
    val cx = w / 2f
    val cy = h * 0.52f
    val radius = w * 0.44f

    // Vertices of equilateral triangle
    // Top apex (Angle -90 deg)
    val vt = Offset(cx, cy - radius)
    // Bottom Right vertex (Angle +30 deg)
    val vr = Offset(cx + radius * (sqrt(3.0) / 2.0).toFloat(), cy + radius * 0.5f)
    // Bottom Left vertex (Angle +150 deg)
    val vl = Offset(cx - radius * (sqrt(3.0) / 2.0).toFloat(), cy + radius * 0.5f)
    // Center point
    val center = Offset(cx, cy)

    // Midpoints of outer edges
    val mTopRight = Offset((vt.x + vr.x) / 2f, (vt.y + vr.y) / 2f)
    val mTopLeft = Offset((vt.x + vl.x) / 2f, (vt.y + vl.y) / 2f)
    val mBottom = Offset((vl.x + vr.x) / 2f, (vl.y + vr.y) / 2f)

    // Separation offset distance: 68dp at start, 0dp when merged
    val maxSeparation = 70.dp.toPx()
    val separation = maxSeparation * (1f - mergeProgress)

    // 1. Top Part (الجزء العلوي): Moves from the top (offset vertically upwards)
    // Direction: Vector (0, -1)
    val topOffset = Offset(0f, -separation)

    // 2. Right Part (الجزء الأيمن): Moves from the right (offset downwards and right)
    // Direction: Vector (sqrt(3)/2, 0.5)
    val rightOffset = Offset(separation * (sqrt(3.0) / 2.0).toFloat(), separation * 0.5f)

    // 3. Bottom-Left Part (الجزء الأيسر السفلي): Moves from the left (offset downwards and left)
    // Direction: Vector (-sqrt(3)/2, 0.5)
    val leftOffset = Offset(-separation * (sqrt(3.0) / 2.0).toFloat(), separation * 0.5f)

    // --- DRAW PIECE 1: Top Part (Orange to Red) ---
    drawTopFacetPiece(
        vt = vt + topOffset,
        mTopRight = mTopRight + topOffset,
        center = center + topOffset,
        mTopLeft = mTopLeft + topOffset
    )

    // --- DRAW PIECE 2: Right Part (Pink to Purple) ---
    drawRightFacetPiece(
        vr = vr + rightOffset,
        mBottom = mBottom + rightOffset,
        center = center + rightOffset,
        mTopRight = mTopRight + rightOffset
    )

    // --- DRAW PIECE 3: Bottom-Left Part (Turquoise to Green) ---
    drawLeftFacetPiece(
        vl = vl + leftOffset,
        mTopLeft = mTopLeft + leftOffset,
        center = center + leftOffset,
        mBottom = mBottom + leftOffset
    )

    // Fusion Flash & Center Sparkle
    if (fusionFlash > 0.01f) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.95f * fusionFlash),
                    Color(0xFF00E5FF).copy(alpha = 0.7f * fusionFlash),
                    Color(0xFFFF4081).copy(alpha = 0.4f * fusionFlash),
                    Color.Transparent
                ),
                center = center,
                radius = radius * 0.9f * (0.4f + fusionFlash * 0.6f)
            ),
            center = center,
            radius = radius * 0.9f * (0.4f + fusionFlash * 0.6f)
        )
    }

    // Outer subtle contour highlight when assembled
    if (mergeProgress >= 0.98f) {
        val outerPath = Path().apply {
            moveTo(vt.x, vt.y)
            lineTo(vr.x, vr.y)
            lineTo(vl.x, vl.y)
            close()
        }
        drawPath(
            path = outerPath,
            color = Color.White.copy(alpha = 0.18f),
            style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

/**
 * Top Piece: Divided into 2 3D facets (Left & Right halves) meeting at ridge line VT -> Center.
 * Colors: Gradient from Orange to Red (#FF9100 -> #FF1744 / #D50000).
 */
private fun DrawScope.drawTopFacetPiece(
    vt: Offset,
    mTopRight: Offset,
    center: Offset,
    mTopLeft: Offset
) {
    // Left Facet (Light angle - bright vibrant Orange into Red)
    val leftFacet = Path().apply {
        moveTo(vt.x, vt.y)
        lineTo(center.x, center.y)
        lineTo(mTopLeft.x, mTopLeft.y)
        close()
    }
    drawPath(
        path = leftFacet,
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFFFFAB40), // Bright Amber-Orange
                Color(0xFFFF6D00), // Pure Vivid Orange
                Color(0xFFFF1744)  // Radiant Red
            ),
            start = vt,
            end = center
        ),
        style = Fill
    )

    // Right Facet (Deeper angle - Orange into deep Crimson Red)
    val rightFacet = Path().apply {
        moveTo(vt.x, vt.y)
        lineTo(mTopRight.x, mTopRight.y)
        lineTo(center.x, center.y)
        close()
    }
    drawPath(
        path = rightFacet,
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFFFF6D00), // Vivid Orange
                Color(0xFFFF1744), // Red
                Color(0xFFD50000)  // Deep Red / 3D Shadow facet
            ),
            start = vt,
            end = center
        ),
        style = Fill
    )

    // Ridge Line VT -> Center for 3D bevel definition
    drawLine(
        brush = Brush.linearGradient(
            colors = listOf(Color.White.copy(alpha = 0.7f), Color.White.copy(alpha = 0.2f)),
            start = vt,
            end = center
        ),
        start = vt,
        end = center,
        strokeWidth = 1.2.dp.toPx(),
        cap = StrokeCap.Round
    )

    // Outer edge stroke
    val borderPath = Path().apply {
        moveTo(mTopLeft.x, mTopLeft.y)
        lineTo(vt.x, vt.y)
        lineTo(mTopRight.x, mTopRight.y)
    }
    drawPath(
        path = borderPath,
        color = Color(0xFFFFD180).copy(alpha = 0.5f),
        style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)
    )
}

/**
 * Right Piece: Divided into 2 3D facets meeting at ridge line VR -> Center.
 * Colors: Gradient from Pink to Purple (#FF4081 -> #7C4DFF / #651FFF).
 */
private fun DrawScope.drawRightFacetPiece(
    vr: Offset,
    mBottom: Offset,
    center: Offset,
    mTopRight: Offset
) {
    // Upper Facet (Pink into Electric Magenta)
    val upperFacet = Path().apply {
        moveTo(vr.x, vr.y)
        lineTo(center.x, center.y)
        lineTo(mTopRight.x, mTopRight.y)
        close()
    }
    drawPath(
        path = upperFacet,
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFFFF80AB), // Soft Bright Pink
                Color(0xFFFF4081), // Vivid Neon Pink
                Color(0xFFD500F9)  // Electric Magenta
            ),
            start = vr,
            end = center
        ),
        style = Fill
    )

    // Lower Facet (Vivid Pink into Deep Royal Purple)
    val lowerFacet = Path().apply {
        moveTo(vr.x, vr.y)
        lineTo(mBottom.x, mBottom.y)
        lineTo(center.x, center.y)
        close()
    }
    drawPath(
        path = lowerFacet,
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFFFF4081), // Pink
                Color(0xFFAA00FF), // Violet Purple
                Color(0xFF651FFF)  // Deep Royal Purple / Shadow
            ),
            start = vr,
            end = center
        ),
        style = Fill
    )

    // Ridge Line VR -> Center
    drawLine(
        brush = Brush.linearGradient(
            colors = listOf(Color.White.copy(alpha = 0.7f), Color.White.copy(alpha = 0.2f)),
            start = vr,
            end = center
        ),
        start = vr,
        end = center,
        strokeWidth = 1.2.dp.toPx(),
        cap = StrokeCap.Round
    )

    // Outer edge stroke
    val borderPath = Path().apply {
        moveTo(mTopRight.x, mTopRight.y)
        lineTo(vr.x, vr.y)
        lineTo(mBottom.x, mBottom.y)
    }
    drawPath(
        path = borderPath,
        color = Color(0xFFFF80AB).copy(alpha = 0.5f),
        style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)
    )
}

/**
 * Bottom-Left Piece: Divided into 2 3D facets meeting at ridge line VL -> Center.
 * Colors: Gradient from Turquoise to Green (#00E5FF -> #00E676 / #10B981).
 */
private fun DrawScope.drawLeftFacetPiece(
    vl: Offset,
    mTopLeft: Offset,
    center: Offset,
    mBottom: Offset
) {
    // Upper Facet (Vibrant Cyan/Turquoise into Spring Green)
    val upperFacet = Path().apply {
        moveTo(vl.x, vl.y)
        lineTo(mTopLeft.x, mTopLeft.y)
        lineTo(center.x, center.y)
        close()
    }
    drawPath(
        path = upperFacet,
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFF84FFFF), // Bright Pale Turquoise
                Color(0xFF00E5FF), // Pure Neon Turquoise
                Color(0xFF00E676)  // Bright Emerald Green
            ),
            start = vl,
            end = center
        ),
        style = Fill
    )

    // Lower Facet (Turquoise into Deep Emerald Green)
    val lowerFacet = Path().apply {
        moveTo(vl.x, vl.y)
        lineTo(center.x, center.y)
        lineTo(mBottom.x, mBottom.y)
        close()
    }
    drawPath(
        path = lowerFacet,
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFF00E5FF), // Turquoise
                Color(0xFF00E676), // Green
                Color(0xFF00C853)  // Deep Emerald Green / Shadow
            ),
            start = vl,
            end = center
        ),
        style = Fill
    )

    // Ridge Line VL -> Center
    drawLine(
        brush = Brush.linearGradient(
            colors = listOf(Color.White.copy(alpha = 0.7f), Color.White.copy(alpha = 0.2f)),
            start = vl,
            end = center
        ),
        start = vl,
        end = center,
        strokeWidth = 1.2.dp.toPx(),
        cap = StrokeCap.Round
    )

    // Outer edge stroke
    val borderPath = Path().apply {
        moveTo(mBottom.x, mBottom.y)
        lineTo(vl.x, vl.y)
        lineTo(mTopLeft.x, mTopLeft.y)
    }
    drawPath(
        path = borderPath,
        color = Color(0xFF84FFFF).copy(alpha = 0.5f),
        style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)
    )
}
