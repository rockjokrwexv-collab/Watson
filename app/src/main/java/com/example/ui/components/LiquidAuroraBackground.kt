package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.model.AssistantMode
import com.example.model.PilotThemeMode
import com.example.ui.theme.LocalThemeMode
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class AuroraPalette(
    val primaryTop: Color,
    val secondaryRight: Color,
    val accentMid: Color,
    val bottomPool: Color,
    val baseTop: Color,
    val baseMid: Color,
    val baseBottom: Color
)

@Composable
fun LiquidAuroraBackground(
    mode: AssistantMode,
    modifier: Modifier = Modifier
) {
    val themeMode = LocalThemeMode.current
    val infiniteTransition = rememberInfiniteTransition(label = "aurora_drift")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 15000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aurora_phase"
    )

    val targetPalette = when (themeMode) {
        PilotThemeMode.DAYLIGHT -> when (mode) {
            AssistantMode.IDLE -> AuroraPalette(
                primaryTop = Color(0xFFFDA4AF),
                secondaryRight = Color(0xFFFECDD3),
                accentMid = Color(0xFFFB7185),
                bottomPool = Color(0xFFFECACA),
                baseTop = Color(0xFFFFF8F8),
                baseMid = Color(0xFFFFEEF0),
                baseBottom = Color(0xFFFFF5F6)
            )
            AssistantMode.LISTENING -> AuroraPalette(
                primaryTop = Color(0xFFFB7185),
                secondaryRight = Color(0xFFFCA5A5),
                accentMid = Color(0xFFF43F5E),
                bottomPool = Color(0xFFFDA4AF),
                baseTop = Color(0xFFFFF4F5),
                baseMid = Color(0xFFFFE4E7),
                baseBottom = Color(0xFFFFF1F2)
            )
            AssistantMode.THINKING -> AuroraPalette(
                primaryTop = Color(0xFFF472B6),
                secondaryRight = Color(0xFFFDA4AF),
                accentMid = Color(0xFFE11D48),
                bottomPool = Color(0xFFFBCFE8),
                baseTop = Color(0xFFFFF5F9),
                baseMid = Color(0xFFFCE7F3),
                baseBottom = Color(0xFFFFF1F5)
            )
            AssistantMode.SPEAKING -> AuroraPalette(
                primaryTop = Color(0xFFF87171),
                secondaryRight = Color(0xFFFDA4AF),
                accentMid = Color(0xFFFB7185),
                bottomPool = Color(0xFFFECDD3),
                baseTop = Color(0xFFFFF6F6),
                baseMid = Color(0xFFFFE7EA),
                baseBottom = Color(0xFFFFF3F4)
            )
            AssistantMode.OFFLINE -> AuroraPalette(
                primaryTop = Color(0xFFCBD5E1),
                secondaryRight = Color(0xFFE2E8F0),
                accentMid = Color(0xFF94A3B8),
                bottomPool = Color(0xFFCBD5E1),
                baseTop = Color(0xFFF8FAFC),
                baseMid = Color(0xFFF1F5F9),
                baseBottom = Color(0xFFE2E8F0)
            )
        }
        PilotThemeMode.TITAN -> when (mode) {
            AssistantMode.IDLE -> AuroraPalette(
                primaryTop = Color(0xFF5D6E3B),
                secondaryRight = Color(0xFF424B2D),
                accentMid = Color(0xFFA89977),
                bottomPool = Color(0xFF4B5632),
                baseTop = Color(0xFF151713),
                baseMid = Color(0xFF21241D),
                baseBottom = Color(0xFF121410)
            )
            AssistantMode.LISTENING -> AuroraPalette(
                primaryTop = Color(0xFF7B8E4E),
                secondaryRight = Color(0xFF586637),
                accentMid = Color(0xFFD2BE95),
                bottomPool = Color(0xFF60703B),
                baseTop = Color(0xFF171A14),
                baseMid = Color(0xFF272B21),
                baseBottom = Color(0xFF121410)
            )
            AssistantMode.THINKING -> AuroraPalette(
                primaryTop = Color(0xFF9E844A),
                secondaryRight = Color(0xFF545E38),
                accentMid = Color(0xFFC89B54),
                bottomPool = Color(0xFF4B5632),
                baseTop = Color(0xFF191A14),
                baseMid = Color(0xFF28271E),
                baseBottom = Color(0xFF121410)
            )
            AssistantMode.SPEAKING -> AuroraPalette(
                primaryTop = Color(0xFF8C9E5E),
                secondaryRight = Color(0xFFB3A382),
                accentMid = Color(0xFFD2BE95),
                bottomPool = Color(0xFF556237),
                baseTop = Color(0xFF181A15),
                baseMid = Color(0xFF262A21),
                baseBottom = Color(0xFF121410)
            )
            AssistantMode.OFFLINE -> AuroraPalette(
                primaryTop = Color(0xFF4E5248),
                secondaryRight = Color(0xFF3A3D36),
                accentMid = Color(0xFF6B7063),
                bottomPool = Color(0xFF343730),
                baseTop = Color(0xFF121310),
                baseMid = Color(0xFF1A1C18),
                baseBottom = Color(0xFF0E0F0C)
            )
        }
        PilotThemeMode.DEEP_LIQUID -> when (mode) {
            AssistantMode.IDLE -> AuroraPalette(
                primaryTop = Color(0xFFB91C1C),
                secondaryRight = Color(0xFF881337),
                accentMid = Color(0xFFE11D48),
                bottomPool = Color(0xFF991B1B),
                baseTop = Color(0xFF0C0306),
                baseMid = Color(0xFF1A050B),
                baseBottom = Color(0xFF080204)
            )
            AssistantMode.LISTENING -> AuroraPalette(
                primaryTop = Color(0xFFEF4444),
                secondaryRight = Color(0xFFF43F5E),
                accentMid = Color(0xFFFB7185),
                bottomPool = Color(0xFFDC2626),
                baseTop = Color(0xFF140307),
                baseMid = Color(0xFF28060F),
                baseBottom = Color(0xFF080204)
            )
            AssistantMode.THINKING -> AuroraPalette(
                primaryTop = Color(0xFF9F1239),
                secondaryRight = Color(0xFF701A75),
                accentMid = Color(0xFFBE185D),
                bottomPool = Color(0xFF881337),
                baseTop = Color(0xFF0E030A),
                baseMid = Color(0xFF1F0615),
                baseBottom = Color(0xFF080204)
            )
            AssistantMode.SPEAKING -> AuroraPalette(
                primaryTop = Color(0xFFF43F5E),
                secondaryRight = Color(0xFFFB7185),
                accentMid = Color(0xFFDC2626),
                bottomPool = Color(0xFFE11D48),
                baseTop = Color(0xFF120408),
                baseMid = Color(0xFF240811),
                baseBottom = Color(0xFF080204)
            )
            AssistantMode.OFFLINE -> AuroraPalette(
                primaryTop = Color(0xFF475569),
                secondaryRight = Color(0xFF334155),
                accentMid = Color(0xFF64748B),
                bottomPool = Color(0xFF3F2329),
                baseTop = Color(0xFF090A0F),
                baseMid = Color(0xFF12131A),
                baseBottom = Color(0xFF07080C)
            )
        }
    }

    val colorSpec = tween<Color>(durationMillis = 900, easing = FastOutSlowInEasing)
    val primaryTop by animateColorAsState(targetPalette.primaryTop, colorSpec, label = "aurora_primary")
    val secondaryRight by animateColorAsState(targetPalette.secondaryRight, colorSpec, label = "aurora_secondary")
    val accentMid by animateColorAsState(targetPalette.accentMid, colorSpec, label = "aurora_accent")
    val bottomPool by animateColorAsState(targetPalette.bottomPool, colorSpec, label = "aurora_bottom")
    val baseTop by animateColorAsState(targetPalette.baseTop, colorSpec, label = "aurora_base_top")
    val baseMid by animateColorAsState(targetPalette.baseMid, colorSpec, label = "aurora_base_mid")
    val baseBottom by animateColorAsState(targetPalette.baseBottom, colorSpec, label = "aurora_base_bottom")

    val intensity by animateFloatAsState(
        targetValue = when (themeMode) {
            PilotThemeMode.DAYLIGHT -> when (mode) {
                AssistantMode.LISTENING -> 0.72f
                AssistantMode.THINKING -> 0.66f
                AssistantMode.SPEAKING -> 0.68f
                AssistantMode.IDLE -> 0.56f
                AssistantMode.OFFLINE -> 0.36f
            }
            PilotThemeMode.TITAN -> when (mode) {
                AssistantMode.LISTENING -> 0.86f
                AssistantMode.THINKING -> 0.80f
                AssistantMode.SPEAKING -> 0.82f
                AssistantMode.IDLE -> 0.68f
                AssistantMode.OFFLINE -> 0.40f
            }
            PilotThemeMode.DEEP_LIQUID -> when (mode) {
                AssistantMode.LISTENING -> 0.98f
                AssistantMode.THINKING -> 0.92f
                AssistantMode.SPEAKING -> 0.94f
                AssistantMode.IDLE -> 0.80f
                AssistantMode.OFFLINE -> 0.44f
            }
        },
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "aurora_intensity"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(baseTop, baseMid, baseBottom),
                    start = Offset.Zero,
                    end = Offset(1000f, 2200f)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val primaryCenter = Offset(
                x = w * 0.16f + cos(phase) * w * 0.11f,
                y = h * 0.14f + sin(phase * 0.8f) * h * 0.06f
            )
            val primaryRadius = maxOf(w, h) * 0.62f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryTop.copy(alpha = intensity * 0.64f),
                        primaryTop.copy(alpha = intensity * 0.28f),
                        Color.Transparent
                    ),
                    center = primaryCenter,
                    radius = primaryRadius
                ),
                radius = primaryRadius,
                center = primaryCenter
            )

            val secondaryCenter = Offset(
                x = w * 0.88f + sin(phase + 1.3f) * w * 0.09f,
                y = h * 0.32f + cos(phase * 0.9f) * h * 0.08f
            )
            val secondaryRadius = maxOf(w, h) * 0.56f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        secondaryRight.copy(alpha = intensity * 0.58f),
                        secondaryRight.copy(alpha = intensity * 0.25f),
                        Color.Transparent
                    ),
                    center = secondaryCenter,
                    radius = secondaryRadius
                ),
                radius = secondaryRadius,
                center = secondaryCenter
            )

            val accentCenter = Offset(
                x = w * 0.54f + cos(phase * 1.15f) * w * 0.08f,
                y = h * 0.54f + sin(phase * 0.7f) * h * 0.06f
            )
            val accentRadius = maxOf(w, h) * 0.45f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentMid.copy(alpha = intensity * 0.34f),
                        Color.Transparent
                    ),
                    center = accentCenter,
                    radius = accentRadius
                ),
                radius = accentRadius,
                center = accentCenter
            )

            val bottomCenter = Offset(
                x = w * 0.26f + sin(phase + 3.0f) * w * 0.14f,
                y = h * 0.86f + cos(phase + 2.0f) * h * 0.06f
            )
            val bottomRadius = maxOf(w, h) * 0.58f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        bottomPool.copy(alpha = intensity * 0.54f),
                        bottomPool.copy(alpha = intensity * 0.22f),
                        Color.Transparent
                    ),
                    center = bottomCenter,
                    radius = bottomRadius
                ),
                radius = bottomRadius,
                center = bottomCenter
            )
        }
    }
}
