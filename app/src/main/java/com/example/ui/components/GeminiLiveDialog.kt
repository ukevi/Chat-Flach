package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.localization.LocalAppStrings
import com.example.ui.theme.GeminiBlue
import com.example.ui.theme.GeminiCyan
import com.example.ui.theme.GeminiPink
import com.example.ui.theme.GeminiPurple
import com.example.ui.viewmodel.LiveCallState

@Composable
fun GeminiLiveDialog(
    callState: LiveCallState,
    currentText: String,
    soundLevel: Float,
    onToggleMic: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .testTag("gemini_live_screen"),
            color = Color(0xFF0B0E14)
        ) {
            val infiniteTransition = rememberInfiniteTransition(label = "live_orb")

            val baseOrbScale by infiniteTransition.animateFloat(
                initialValue = 0.95f,
                targetValue = if (callState == LiveCallState.LISTENING) 1.15f
                              else if (callState == LiveCallState.SPEAKING) 1.22f
                              else 1.02f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        if (callState == LiveCallState.SPEAKING) 800
                        else if (callState == LiveCallState.LISTENING) 1200
                        else 2400,
                        easing = FastOutSlowInEasing
                    ),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "orb_scale"
            )

            val rotation by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        if (callState == LiveCallState.PROCESSING) 3000 else 9000,
                        easing = LinearEasing
                    ),
                    repeatMode = RepeatMode.Restart
                ),
                label = "orb_rotation"
            )

            // Dynamic scale accounting for real-time microphone volume
            val dynamicScale = baseOrbScale + (soundLevel * 0.35f)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RainbowTriangleLogo(size = 28.dp, animated = true)
                        Column {
                            Text(
                                text = "Chat Flash Live",
                                color = Color.White,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = strings.liveSubtitle,
                                color = Color(0xFF94A3B8),
                                fontSize = 11.sp
                            )
                        }
                    }

                    // Live Status Pill
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = when (callState) {
                            LiveCallState.LISTENING -> Color(0xFF064E3B)
                            LiveCallState.PROCESSING -> Color(0xFF78350F)
                            LiveCallState.SPEAKING -> Color(0xFF4C1D95)
                            LiveCallState.PAUSED -> Color(0xFF262626)
                        }
                    ) {
                        Text(
                            text = when (callState) {
                                LiveCallState.LISTENING -> strings.liveListening
                                LiveCallState.PROCESSING -> strings.liveProcessing
                                LiveCallState.SPEAKING -> strings.liveSpeaking
                                LiveCallState.PAUSED -> strings.livePaused
                            },
                            color = when (callState) {
                                LiveCallState.LISTENING -> Color(0xFF34D399)
                                LiveCallState.PROCESSING -> Color(0xFFFBBF24)
                                LiveCallState.SPEAKING -> Color(0xFFC084FC)
                                LiveCallState.PAUSED -> Color(0xFFA3A3A3)
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                // Center animated visual orb & dynamic dialogue
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier.size(240.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val baseRadius = (size.width / 3.2f) * dynamicScale

                            // Outer ambient halo glow
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        when (callState) {
                                            LiveCallState.SPEAKING -> GeminiPink.copy(alpha = 0.45f)
                                            LiveCallState.LISTENING -> Color(0xFF10B981).copy(alpha = 0.35f)
                                            LiveCallState.PROCESSING -> Color(0xFFF59E0B).copy(alpha = 0.35f)
                                            LiveCallState.PAUSED -> Color(0xFF6B7280).copy(alpha = 0.2f)
                                        },
                                        GeminiPurple.copy(alpha = 0.2f),
                                        Color.Transparent
                                    ),
                                    center = Offset(cx, cy),
                                    radius = baseRadius * 1.6f
                                ),
                                radius = baseRadius * 1.6f,
                                center = Offset(cx, cy)
                            )

                            // Inner dynamic sweep orb
                            drawCircle(
                                brush = Brush.sweepGradient(
                                    colors = when (callState) {
                                        LiveCallState.SPEAKING -> listOf(
                                            GeminiPink,
                                            GeminiPurple,
                                            GeminiBlue,
                                            Color(0xFFF43F5E),
                                            GeminiPink
                                        )
                                        LiveCallState.LISTENING -> listOf(
                                            Color(0xFF10B981),
                                            Color(0xFF06B6D4),
                                            GeminiBlue,
                                            Color(0xFF34D399),
                                            Color(0xFF10B981)
                                        )
                                        LiveCallState.PROCESSING -> listOf(
                                            Color(0xFFF59E0B),
                                            Color(0xFFEC4899),
                                            Color(0xFF8B5CF6),
                                            Color(0xFFF59E0B)
                                        )
                                        LiveCallState.PAUSED -> listOf(
                                            Color(0xFF4B5563),
                                            Color(0xFF374151),
                                            Color(0xFF6B7280),
                                            Color(0xFF4B5563)
                                        )
                                    },
                                    center = Offset(cx, cy)
                                ),
                                radius = baseRadius,
                                center = Offset(cx, cy)
                            )
                        }

                        // Sparkling center icon
                        GeminiSparkleIcon(
                            size = 56.dp,
                            animated = true
                        )
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    // Voice quality badge
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF1E293B).copy(alpha = 0.8f)
                    ) {
                        Text(
                            text = strings.liveVoiceBadge,
                            color = Color(0xFF93C5FD),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = currentText,
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        lineHeight = 25.sp,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }

                // Bottom Action Controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Toggle Mic
                    val isMicActive = callState != LiveCallState.PAUSED

                    Box(
                        modifier = Modifier
                            .size(66.dp)
                            .clip(CircleShape)
                            .background(
                                if (isMicActive) Color(0xFF10B981) else Color(0xFF2C2D30)
                            )
                            .clickable { onToggleMic() }
                            .testTag("gemini_live_mic_toggle"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isMicActive) Icons.Default.Mic else Icons.Default.MicOff,
                            contentDescription = if (isMicActive) strings.micTurnOff else strings.micTurnOn,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    // End Live
                    Box(
                        modifier = Modifier
                            .size(66.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEF4444))
                            .clickable { onDismiss() }
                            .testTag("gemini_live_end_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CallEnd,
                            contentDescription = strings.endVoiceCall,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }
    }
}
