package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AssistantMode
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class BloodSplashDroplet(
    val angleRad: Float,
    val maxTravelFraction: Float,
    val baseRadiusDp: Float,
    val gravityDropDp: Float,
    val colorMix: Float
)

private fun generateSplashBatch(seed: Int): List<BloodSplashDroplet> {
    val rng = Random(seed)
    return List(16) { idx ->
        val evenAngle = (idx / 16f) * (2f * PI.toFloat())
        val jitter = (rng.nextFloat() - 0.5f) * 0.34f
        BloodSplashDroplet(
            angleRad = evenAngle + jitter,
            maxTravelFraction = 0.72f + rng.nextFloat() * 0.26f,
            baseRadiusDp = 2.0f + rng.nextFloat() * 3.0f,
            gravityDropDp = 3f + rng.nextFloat() * 8f,
            colorMix = rng.nextFloat()
        )
    }
}

@Composable
fun GeminiLiquidOrb(
    mode: AssistantMode,
    micRmsDb: Float,
    enabled: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isOffline = mode == AssistantMode.OFFLINE || !enabled
    val cdOrb = stringResource(
        if (isOffline) R.string.cd_mic_disabled_offline else R.string.cd_voice_orb
    )
    val infiniteTransition = rememberInfiniteTransition(label = "orb_anim")

    var splashCount by remember { mutableIntStateOf(0) }
    val splashProgress = remember { Animatable(1f) }
    val droplets = remember(splashCount) {
        if (splashCount == 0) emptyList() else generateSplashBatch(splashCount * 31 + 7)
    }

    LaunchedEffect(splashCount) {
        if (splashCount > 0) {
            splashProgress.snapTo(0f)
            splashProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 820, easing = FastOutSlowInEasing)
            )
        }
    }

    val slowRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "halo_slow_spin"
    )

    val fastRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "halo_fast_spin"
    )

    val pulsePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1700, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_ring"
    )

    val breathPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_breath"
    )

    // Continuous smooth wave phase for real-time audio wave animation
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "voice_wave_phase"
    )

    // Smoothly normalize mic volume (0f..1f) and fade wave visualization in/out during listening
    val normalizedMicLevel = (micRmsDb / 10f).coerceIn(0f, 1f)
    val smoothedMicLevel by animateFloatAsState(
        targetValue = if (mode == AssistantMode.LISTENING) normalizedMicLevel else 0f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 340f),
        label = "smoothed_mic_level"
    )
    val listeningWaveWeight by animateFloatAsState(
        targetValue = if (mode == AssistantMode.LISTENING) 1f else 0f,
        animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
        label = "listening_wave_weight"
    )

    val themeMode = com.example.ui.theme.LocalThemeMode.current
    val isTitan = themeMode == com.example.model.PilotThemeMode.TITAN
    val isDaylight = themeMode == com.example.model.PilotThemeMode.DAYLIGHT

    val colorAnimSpec = tween<Color>(durationMillis = 850, easing = FastOutSlowInEasing)
    val primaryGlow by animateColorAsState(
        targetValue = if (isTitan) {
            when (mode) {
                AssistantMode.IDLE -> Color(0xFF7C8E4E)
                AssistantMode.LISTENING -> Color(0xFFA3B86C)
                AssistantMode.THINKING -> Color(0xFFC89B54)
                AssistantMode.SPEAKING -> Color(0xFFD2BE95)
                AssistantMode.OFFLINE -> Color(0xFF6B7063)
            }
        } else {
            when (mode) {
                AssistantMode.IDLE -> Color(0xFFDC2626)
                AssistantMode.LISTENING -> Color(0xFFEF4444)
                AssistantMode.THINKING -> Color(0xFF9F1239)
                AssistantMode.SPEAKING -> Color(0xFFF43F5E)
                AssistantMode.OFFLINE -> Color(0xFF64748B)
            }
        },
        animationSpec = colorAnimSpec,
        label = "orb_primary_glow"
    )
    val secondaryGlow by animateColorAsState(
        targetValue = if (isTitan) {
            when (mode) {
                AssistantMode.IDLE -> Color(0xFF424B2C)
                AssistantMode.LISTENING -> Color(0xFFD2BE95)
                AssistantMode.THINKING -> Color(0xFF4B5632)
                AssistantMode.SPEAKING -> Color(0xFFEDE2C8)
                AssistantMode.OFFLINE -> Color(0xFF494D43)
            }
        } else {
            when (mode) {
                AssistantMode.IDLE -> Color(0xFF881337)
                AssistantMode.LISTENING -> Color(0xFFFB7185)
                AssistantMode.THINKING -> Color(0xFF701A75)
                AssistantMode.SPEAKING -> Color(0xFFFDA4AF)
                AssistantMode.OFFLINE -> Color(0xFF475569)
            }
        },
        animationSpec = colorAnimSpec,
        label = "orb_secondary_glow"
    )
    val tertiaryGlow by animateColorAsState(
        targetValue = if (isTitan) {
            when (mode) {
                AssistantMode.IDLE -> Color(0xFFB39F78)
                AssistantMode.LISTENING -> Color(0xFF566337)
                AssistantMode.THINKING -> Color(0xFFA68952)
                AssistantMode.SPEAKING -> Color(0xFF8C9E5E)
                AssistantMode.OFFLINE -> Color(0xFF31342D)
            }
        } else {
            when (mode) {
                AssistantMode.IDLE -> Color(0xFFE11D48)
                AssistantMode.LISTENING -> Color(0xFF991B1B)
                AssistantMode.THINKING -> Color(0xFFBE185D)
                AssistantMode.SPEAKING -> Color(0xFFE11D48)
                AssistantMode.OFFLINE -> Color(0xFF334155)
            }
        },
        animationSpec = colorAnimSpec,
        label = "orb_tertiary_glow"
    )

    val activeHaloRotation = when (mode) {
        AssistantMode.LISTENING, AssistantMode.THINKING -> fastRotation
        AssistantMode.SPEAKING -> (slowRotation + fastRotation) * 0.5f
        AssistantMode.IDLE -> slowRotation
        AssistantMode.OFFLINE -> 0f
    }

    val targetScale = when (mode) {
        AssistantMode.LISTENING -> {
            val ambientPulse = sin(wavePhase * 1.5f) * (0.008f + smoothedMicLevel * 0.018f)
            1.015f + smoothedMicLevel * 0.065f + ambientPulse
        }
        AssistantMode.THINKING -> 1.03f + sin(breathPhase) * 0.03f
        AssistantMode.SPEAKING -> 1.03f + sin(breathPhase * 2.2f) * 0.04f
        AssistantMode.IDLE -> 1.0f + sin(breathPhase) * 0.015f
        AssistantMode.OFFLINE -> 0.96f
    }
    val sphereScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(dampingRatio = 0.60f, stiffness = 320f),
        label = "sphere_scale"
    )

    val targetHaloScale = when (mode) {
        AssistantMode.LISTENING -> {
            val haloPulse = sin(wavePhase * 1.5f - 0.5f) * (0.010f + smoothedMicLevel * 0.022f)
            1.01f + smoothedMicLevel * 0.075f + haloPulse
        }
        AssistantMode.SPEAKING -> 1.02f + sin(breathPhase * 2.2f) * 0.025f
        AssistantMode.OFFLINE -> 0.94f
        else -> 1.0f
    }
    val haloScale by animateFloatAsState(
        targetValue = targetHaloScale,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 280f),
        label = "halo_scale"
    )

    val haloAlpha by animateFloatAsState(
        targetValue = when (mode) {
            AssistantMode.LISTENING -> 0.98f
            AssistantMode.THINKING -> 0.92f
            AssistantMode.SPEAKING -> 0.90f
            AssistantMode.IDLE -> 0.72f
            AssistantMode.OFFLINE -> 0.28f
        },
        animationSpec = tween(durationMillis = 450),
        label = "halo_alpha"
    )

    val sparkleRotation by animateFloatAsState(
        targetValue = when (mode) {
            AssistantMode.LISTENING -> 18f
            AssistantMode.THINKING -> 45f
            AssistantMode.SPEAKING -> 10f
            AssistantMode.IDLE, AssistantMode.OFFLINE -> 0f
        },
        animationSpec = spring(dampingRatio = 0.7f),
        label = "sparkle_rot"
    )

    Box(
        modifier = modifier.size(204.dp),
        contentAlignment = Alignment.Center
    ) {
        // Feathered transparent-edge glowing liquid-blood halo
        Canvas(
            modifier = Modifier
                .size(204.dp)
                .scale(haloScale)
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        ) {
            rotate(degrees = activeHaloRotation) {
                drawCircle(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            primaryGlow.copy(alpha = haloAlpha),
                            secondaryGlow.copy(alpha = haloAlpha),
                            tertiaryGlow.copy(alpha = haloAlpha * 0.90f),
                            primaryGlow.copy(alpha = haloAlpha)
                        )
                    ),
                    radius = size.minDimension * 0.45f
                )
            }
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to Color.White,
                    0.56f to Color.White.copy(alpha = 0.80f),
                    0.82f to Color.White.copy(alpha = 0.22f),
                    1.0f to Color.Transparent
                ),
                radius = size.minDimension * 0.45f,
                blendMode = BlendMode.DstIn
            )
        }

        // Expanding scarlet wave ring when listening or speaking
        if (mode == AssistantMode.LISTENING || mode == AssistantMode.SPEAKING) {
            Canvas(
                modifier = Modifier
                    .size(204.dp)
                    .scale(haloScale)
            ) {
                val micBoost = if (mode == AssistantMode.LISTENING) smoothedMicLevel * 0.025f else 0f
                val waveRadius = size.minDimension * (0.35f + pulsePhase * (0.11f + micBoost))
                val waveAlpha = (1f - pulsePhase) * (0.58f + smoothedMicLevel * 0.24f).coerceAtMost(0.85f)
                drawCircle(
                    color = primaryGlow.copy(alpha = waveAlpha),
                    radius = waveRadius,
                    style = Stroke(width = (1.8f + smoothedMicLevel * 1.2f).dp.toPx())
                )
            }
        }

        // 3D Volumetric Liquid Glass Sphere
        val interactionSource = remember { MutableInteractionSource() }
        Box(
            modifier = Modifier
                .size(140.dp)
                .scale(sphereScale)
                .shadow(
                    elevation = 24.dp,
                    shape = CircleShape,
                    ambientColor = primaryGlow.copy(alpha = if (isDaylight) 0.45f else 0.65f),
                    spotColor = secondaryGlow.copy(alpha = if (isDaylight) 0.45f else 0.65f)
                )
                .clip(CircleShape)
                .background(
                    brush = Brush.radialGradient(
                        colors = when {
                            isDaylight -> listOf(
                                Color(0xCCFFFFFF),
                                Color(0x88FDA4AF),
                                primaryGlow.copy(alpha = 0.55f),
                                Color(0xCC881337)
                            )
                            isTitan -> listOf(
                                Color(0x52EDE2C8),
                                primaryGlow.copy(alpha = 0.42f),
                                secondaryGlow.copy(alpha = 0.50f),
                                Color(0xCC181A16)
                            )
                            else -> listOf(
                                Color(0x66FFE4E6),
                                primaryGlow.copy(alpha = 0.40f),
                                secondaryGlow.copy(alpha = 0.42f),
                                Color(0x88240308)
                            )
                        },
                        center = Offset(102f, 84f),
                        radius = 310f
                    )
                )
                .border(
                    width = 1.8.dp,
                    brush = Brush.linearGradient(
                        colors = when {
                            isDaylight -> listOf(
                                Color.White,
                                primaryGlow.copy(alpha = 0.65f),
                                Color(0xCC9F1239)
                            )
                            isTitan -> listOf(
                                Color(0xE6EDE2C8),
                                Color(0x668C9E5E),
                                primaryGlow.copy(alpha = 0.90f)
                            )
                            else -> listOf(
                                Color(0xEBFFE4E6),
                                Color(0x45FB7185),
                                primaryGlow.copy(alpha = 0.88f)
                            )
                        }
                    ),
                    shape = CircleShape
                )
                .clickable(
                    enabled = enabled && mode != AssistantMode.OFFLINE,
                    interactionSource = interactionSource,
                    indication = ripple(
                        bounded = true,
                        color = if (isTitan) Color(0xFFEDE2C8) else Color(0xFFFFE4E6)
                    ),
                    role = Role.Button,
                    onClick = {
                        splashCount += 1
                        onClick()
                    }
                )
                .semantics {
                    contentDescription = cdOrb
                }
                .testTag("voice_orb_button"),
            contentAlignment = Alignment.Center
        ) {
            val waveBackTop = if (isTitan) Color(0xFF6B784B) else Color(0xFFBE123C)
            val waveBackBottom = if (isTitan) Color(0xFF2B3123) else Color(0xFF7F1D1D)
            val waveFrontTop = if (isTitan) Color(0xFFD2BE95) else Color(0xFFFB7185)
            val waveFrontBottom = if (isTitan) Color(0xFF5D6E3B) else Color(0xFFDC2626)
            val crestHighlight = if (isTitan) Color(0xFFEDE2C8) else Color(0xFFFFE4E6)
            val specularTint = if (isTitan) Color(0xCCEDE2C8) else Color(0xCCFFF1F2)

            Canvas(modifier = Modifier.size(140.dp)) {
                val w = size.width
                val h = size.height
                val cx = w / 2f
                val cy = h / 2f

                // Internal drifting liquid pocket inside 3D glass sphere
                val innerOrbOffset = Offset(
                    x = w * (0.55f + 0.12f * cos(breathPhase)),
                    y = h * (0.60f + 0.10f * sin(breathPhase))
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            primaryGlow.copy(alpha = 0.56f),
                            tertiaryGlow.copy(alpha = 0.28f),
                            Color.Transparent
                        ),
                        center = innerOrbOffset,
                        radius = w * 0.50f
                    ),
                    radius = w * 0.50f,
                    center = innerOrbOffset
                )

                // Real-time liquid wave visualization inside the orb during listening mode
                if (listeningWaveWeight > 0.01f) {
                    val steps = 40
                    val baselineY = h * (0.64f - smoothedMicLevel * 0.10f)
                    val fluidAmp = (4.dp.toPx() + smoothedMicLevel * 16.dp.toPx()) * listeningWaveWeight

                    val backWavePath = Path().apply {
                        moveTo(0f, h)
                        for (i in 0..steps) {
                            val xNorm = i.toFloat() / steps
                            val x = xNorm * w
                            val env = sin(xNorm * PI.toFloat())
                            val yOffset = (sin(xNorm * 2.4f * PI.toFloat() + wavePhase) * 0.7f +
                                sin(xNorm * 4.5f * PI.toFloat() - wavePhase * 1.4f) * 0.3f) *
                                fluidAmp * (0.45f + 0.55f * env)
                            lineTo(x, baselineY + yOffset)
                        }
                        lineTo(w, h)
                        close()
                    }
                    drawPath(
                        path = backWavePath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                waveBackTop.copy(alpha = 0.62f * listeningWaveWeight),
                                waveBackBottom.copy(alpha = 0.80f * listeningWaveWeight)
                            ),
                            startY = baselineY - fluidAmp,
                            endY = h
                        )
                    )

                    val frontWavePath = Path().apply {
                        moveTo(0f, h)
                        for (i in 0..steps) {
                            val xNorm = i.toFloat() / steps
                            val x = xNorm * w
                            val env = sin(xNorm * PI.toFloat())
                            val yOffset = (sin(xNorm * 2.8f * PI.toFloat() - wavePhase * 1.3f + 1.4f) * 0.72f +
                                cos(xNorm * 5.2f * PI.toFloat() + wavePhase * 1.8f) * 0.28f) *
                                fluidAmp * (0.4f + 0.6f * env)
                            lineTo(x, baselineY + 3.dp.toPx() + yOffset)
                        }
                        lineTo(w, h)
                        close()
                    }
                    drawPath(
                        path = frontWavePath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                waveFrontTop.copy(alpha = 0.45f * listeningWaveWeight),
                                waveFrontBottom.copy(alpha = 0.68f * listeningWaveWeight)
                            ),
                            startY = baselineY - fluidAmp,
                            endY = h
                        )
                    )

                    val ribbonAmp = (3.5.dp.toPx() + smoothedMicLevel * 22.dp.toPx()) * listeningWaveWeight
                    val ribbonPath = Path().apply {
                        for (i in 0..steps) {
                            val xNorm = i.toFloat() / steps
                            val x = xNorm * w
                            val edgeTaper = sin(xNorm * PI.toFloat())
                            val harmonic = sin(xNorm * 4f * PI.toFloat() + wavePhase * 2f) * 0.65f +
                                sin(xNorm * 7f * PI.toFloat() - wavePhase * 2.5f) * 0.35f
                            val y = cy + harmonic * ribbonAmp * edgeTaper
                            if (i == 0) moveTo(x, y) else lineTo(x, y)
                        }
                    }
                    drawPath(
                        path = ribbonPath,
                        color = waveFrontTop.copy(alpha = 0.55f * listeningWaveWeight),
                        style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawPath(
                        path = ribbonPath,
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                crestHighlight.copy(alpha = 0.95f * listeningWaveWeight),
                                waveFrontTop.copy(alpha = 0.95f * listeningWaveWeight),
                                crestHighlight.copy(alpha = 0.95f * listeningWaveWeight),
                                Color.Transparent
                            )
                        ),
                        style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // Subtle splash droplets colliding with and sliding on the inner glass wall
                val t = splashProgress.value
                if (splashCount > 0 && t < 1f) {
                    val sphereRadius = w * 0.48f
                    val impactPhase = (t / 0.55f).coerceIn(0f, 1f)
                    val fadeAlpha = when {
                        t < 0.20f -> t / 0.20f
                        t > 0.65f -> ((1f - t) / 0.35f).coerceIn(0f, 1f)
                        else -> 1f
                    }

                    if (t < 0.72f) {
                        val rippleNorm = t / 0.72f
                        drawCircle(
                            color = waveFrontTop.copy(alpha = (1f - rippleNorm) * 0.36f),
                            radius = sphereRadius * (0.18f + 0.78f * rippleNorm),
                            center = Offset(cx, cy),
                            style = Stroke(width = 1.6.dp.toPx())
                        )
                    }

                    droplets.forEach { drop ->
                        val radialDist = sphereRadius * drop.maxTravelFraction * impactPhase
                        val slideFactor = ((t - 0.35f) / 0.65f).coerceIn(0f, 1f)
                        val dropX = cx + cos(drop.angleRad) * radialDist
                        val dropY = cy + sin(drop.angleRad) * radialDist +
                            (drop.gravityDropDp.dp.toPx() * slideFactor * slideFactor)

                        val dx = dropX - cx
                        val dy = dropY - cy
                        val distFromCenter = kotlin.math.sqrt(dx * dx + dy * dy).coerceAtLeast(0.001f)
                        val clampedDist = minOf(distFromCenter, sphereRadius * 0.90f)
                        val finalX = cx + (dx / distFromCenter) * clampedDist
                        val finalY = cy + (dy / distFromCenter) * clampedDist

                        val dropRadius = drop.baseRadiusDp.dp.toPx() * (1f - 0.18f * slideFactor)
                        val dropBaseColor = if (isTitan) {
                            if (drop.colorMix > 0.45f) Color(0xFF8C9E5E) else Color(0xFFC89B54)
                        } else {
                            if (drop.colorMix > 0.45f) Color(0xFFEF4444) else Color(0xFFBE123C)
                        }

                        if (t < 0.55f) {
                            val tailLen = dropRadius * 2.4f * (1f - impactPhase)
                            val tailX = finalX - cos(drop.angleRad) * tailLen
                            val tailY = finalY - sin(drop.angleRad) * tailLen
                            drawLine(
                                color = dropBaseColor.copy(alpha = fadeAlpha * 0.45f),
                                start = Offset(tailX, tailY),
                                end = Offset(finalX, finalY),
                                strokeWidth = dropRadius * 0.95f,
                                cap = StrokeCap.Round
                            )
                        }

                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    crestHighlight.copy(alpha = fadeAlpha * 0.95f),
                                    dropBaseColor.copy(alpha = fadeAlpha * 0.92f),
                                    waveBackBottom.copy(alpha = fadeAlpha * 0.85f)
                                ),
                                center = Offset(finalX - dropRadius * 0.28f, finalY - dropRadius * 0.28f),
                                radius = dropRadius * 1.25f
                            ),
                            radius = dropRadius,
                            center = Offset(finalX, finalY)
                        )
                    }
                }

                // Glossy wet top curved glass lens reflection
                drawArc(
                    brush = Brush.verticalGradient(
                        colors = listOf(specularTint, Color.Transparent)
                    ),
                    startAngle = 202f,
                    sweepAngle = 118f,
                    useCenter = false,
                    topLeft = Offset(w * 0.09f, h * 0.07f),
                    size = Size(w * 0.82f, h * 0.56f),
                    style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round)
                )

                // Soft wet specular highlight orb top-left
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(specularTint.copy(alpha = 0.54f), Color.Transparent),
                        center = Offset(w * 0.31f, h * 0.24f),
                        radius = w * 0.28f
                    ),
                    radius = w * 0.28f,
                    center = Offset(w * 0.31f, h * 0.24f)
                )

                // Bottom caustic refraction glow arc
                drawArc(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            waveFrontTop.copy(alpha = 0.88f),
                            primaryGlow.copy(alpha = 0.82f),
                            Color.Transparent
                        )
                    ),
                    startAngle = 20f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(w * 0.08f, h * 0.13f),
                    size = Size(w * 0.84f, h * 0.79f),
                    style = Stroke(width = 5.5.dp.toPx(), cap = StrokeCap.Round)
                )

                // Four-pointed luminous AI sparkle
                val rOuter = w * 0.21f
                val rInner = w * 0.056f

                val sparklePath = Path().apply {
                    moveTo(cx, cy - rOuter)
                    quadraticTo(cx + rInner * 0.35f, cy - rInner * 0.35f, cx + rOuter, cy)
                    quadraticTo(cx + rInner * 0.35f, cy + rInner * 0.35f, cx, cy + rOuter)
                    quadraticTo(cx - rInner * 0.35f, cy + rInner * 0.35f, cx - rOuter, cy)
                    quadraticTo(cx - rInner * 0.35f, cy - rInner * 0.35f, cx, cy - rOuter)
                    close()
                }

                rotate(degrees = sparkleRotation, pivot = Offset(cx, cy)) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                specularTint.copy(alpha = 0.72f),
                                primaryGlow.copy(alpha = 0.45f),
                                Color.Transparent
                            ),
                            center = Offset(cx, cy),
                            radius = rOuter * 1.6f
                        ),
                        radius = rOuter * 1.6f,
                        center = Offset(cx, cy)
                    )
                    drawPath(
                        path = sparklePath,
                        brush = Brush.linearGradient(
                            colors = if (isTitan) {
                                listOf(
                                    Color(0xFFFAF4E4),
                                    Color(0xFFEDE2C8),
                                    Color(0xFFA6B874)
                                )
                            } else {
                                listOf(
                                    Color.White,
                                    Color(0xFFFFE4E6),
                                    Color(0xFFFDA4AF)
                                )
                            },
                            start = Offset(cx - rOuter, cy - rOuter),
                            end = Offset(cx + rOuter, cy + rOuter)
                        )
                    )
                }
            }
        }
    }
}
