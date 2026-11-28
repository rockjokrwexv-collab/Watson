package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.AssistantMode
import com.example.model.PilotThemeMode
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.DaylightCrimson
import com.example.ui.theme.DaylightRuby
import com.example.ui.theme.LocalThemeMode
import com.example.ui.theme.PearlRose
import com.example.ui.theme.RubyAccent
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.TitanBrassAccent
import com.example.ui.theme.TitanCharcoalBg
import com.example.ui.theme.TitanCharcoalElevated
import com.example.ui.theme.TitanCharcoalSurface
import com.example.ui.theme.TitanOliveBright
import com.example.ui.theme.TitanOliveDeep
import com.example.ui.theme.TitanOlivePrimary
import com.example.ui.theme.TitanParchmentCard
import com.example.ui.theme.TitanParchmentInk
import com.example.ui.theme.TitanParchmentTrim

@Composable
fun modeGlassAccentColor(mode: AssistantMode): Color {
    val themeMode = LocalThemeMode.current
    val target = when (themeMode) {
        PilotThemeMode.DAYLIGHT -> when (mode) {
            AssistantMode.IDLE -> DaylightCrimson
            AssistantMode.LISTENING -> Color(0xFFDC2626)
            AssistantMode.THINKING -> DaylightRuby
            AssistantMode.SPEAKING -> Color(0xFFE11D48)
            AssistantMode.OFFLINE -> Color(0xFF64748B)
        }
        PilotThemeMode.TITAN -> when (mode) {
            AssistantMode.IDLE -> TitanOlivePrimary
            AssistantMode.LISTENING -> TitanOliveBright
            AssistantMode.THINKING -> TitanBrassAccent
            AssistantMode.SPEAKING -> TitanParchmentTrim
            AssistantMode.OFFLINE -> Color(0xFF7B8074)
        }
        PilotThemeMode.DEEP_LIQUID -> when (mode) {
            AssistantMode.IDLE -> SkyAccent
            AssistantMode.LISTENING -> CrimsonAccent
            AssistantMode.THINKING -> RubyAccent
            AssistantMode.SPEAKING -> PearlRose
            AssistantMode.OFFLINE -> Color(0xFF94A3B8)
        }
    }
    val animated by animateColorAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "mode_glass_accent"
    )
    return animated
}

@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 28.dp,
    elevated: Boolean = false,
    accentBorderColor: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val themeMode = LocalThemeMode.current
    val isDaylight = themeMode == PilotThemeMode.DAYLIGHT
    val isTitan = themeMode == PilotThemeMode.TITAN
    val resolvedRadius = if (isTitan) cornerRadius.coerceAtMost(18.dp) else cornerRadius
    val shape = RoundedCornerShape(resolvedRadius)
    val tintAccent = accentBorderColor ?: when (themeMode) {
        PilotThemeMode.DAYLIGHT -> DaylightCrimson
        PilotThemeMode.TITAN -> TitanOlivePrimary
        PilotThemeMode.DEEP_LIQUID -> SkyAccent
    }

    val baseBrush = when (themeMode) {
        PilotThemeMode.DAYLIGHT -> Brush.linearGradient(
            colors = if (elevated) {
                listOf(Color(0xEBFFFFFF), Color(0xCCFDF2F4), Color(0xD9FFE4E6))
            } else {
                listOf(Color(0xD9FFFFFF), Color(0xB8FFF5F6), Color(0xC8FFE4E6))
            },
            start = Offset.Zero,
            end = Offset(900f, 900f)
        )
        PilotThemeMode.TITAN -> Brush.linearGradient(
            colors = if (elevated) {
                listOf(
                    TitanCharcoalElevated.copy(alpha = 0.94f),
                    TitanOliveDeep.copy(alpha = 0.42f),
                    TitanParchmentCard.copy(alpha = 0.14f)
                )
            } else {
                listOf(
                    TitanCharcoalSurface.copy(alpha = 0.92f),
                    TitanOliveDeep.copy(alpha = 0.32f),
                    TitanParchmentTrim.copy(alpha = 0.10f)
                )
            },
            start = Offset.Zero,
            end = Offset(900f, 900f)
        )
        PilotThemeMode.DEEP_LIQUID -> Brush.linearGradient(
            colors = if (elevated) {
                listOf(Color(0x3DFFE4E6), Color(0x1AE11D48), tintAccent.copy(alpha = 0.20f))
            } else {
                listOf(Color(0x2BFFE4E6), Color(0x149F1239), tintAccent.copy(alpha = 0.14f))
            },
            start = Offset.Zero,
            end = Offset(900f, 900f)
        )
    }

    val outerRimBrush = when (themeMode) {
        PilotThemeMode.DAYLIGHT -> Brush.linearGradient(
            colors = listOf(Color.White, tintAccent.copy(alpha = 0.48f), tintAccent.copy(alpha = 0.62f)),
            start = Offset.Zero,
            end = Offset(800f, 800f)
        )
        PilotThemeMode.TITAN -> Brush.linearGradient(
            colors = listOf(
                TitanParchmentTrim.copy(alpha = 0.78f),
                TitanOlivePrimary.copy(alpha = 0.65f),
                TitanParchmentInk.copy(alpha = 0.45f)
            ),
            start = Offset.Zero,
            end = Offset(800f, 800f)
        )
        PilotThemeMode.DEEP_LIQUID -> Brush.linearGradient(
            colors = listOf(Color(0xD9FFE4E6), tintAccent.copy(alpha = 0.55f), Color(0x88FECDD3)),
            start = Offset.Zero,
            end = Offset(800f, 800f)
        )
    }

    val backdropColor = when (themeMode) {
        PilotThemeMode.DAYLIGHT -> Color(0x88FFFFFF)
        PilotThemeMode.TITAN -> TitanCharcoalBg.copy(alpha = 0.86f)
        PilotThemeMode.DEEP_LIQUID -> Color(0x331C040A)
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = if (elevated) 20.dp else 12.dp,
                shape = shape,
                ambientColor = tintAccent.copy(alpha = if (isDaylight) 0.24f else 0.36f),
                spotColor = if (isDaylight) Color(0x40881337) else if (isTitan) Color(0xCC0D0E0B) else Color(0xCC180206)
            )
            .clip(shape)
            .background(backdropColor)
            .background(baseBrush)
            .drawBehind {
                val radiusPx = resolvedRadius.toPx()
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = when (themeMode) {
                            PilotThemeMode.DAYLIGHT -> listOf(
                                Color(0xE6FFFFFF),
                                Color(0x33FFFFFF),
                                Color.Transparent
                            )
                            PilotThemeMode.TITAN -> listOf(
                                TitanParchmentCard.copy(alpha = 0.14f),
                                TitanOlivePrimary.copy(alpha = 0.08f),
                                Color.Transparent
                            )
                            PilotThemeMode.DEEP_LIQUID -> listOf(
                                Color(0x4DFFE4E6),
                                Color(0x14FB7185),
                                Color.Transparent
                            )
                        },
                        startY = 0f,
                        endY = size.height * 0.42f
                    ),
                    cornerRadius = CornerRadius(radiusPx, radiusPx),
                    size = Size(size.width, size.height * 0.44f)
                )
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            when (themeMode) {
                                PilotThemeMode.DAYLIGHT -> Color.White
                                PilotThemeMode.TITAN -> TitanParchmentTrim.copy(alpha = 0.42f)
                                PilotThemeMode.DEEP_LIQUID -> Color(0x55FFE4E6)
                            },
                            Color.Transparent,
                            tintAccent.copy(alpha = if (isDaylight) 0.22f else 0.34f)
                        )
                    ),
                    cornerRadius = CornerRadius(radiusPx, radiusPx),
                    style = Stroke(width = 2.dp.toPx())
                )
            }
            .border(width = if (isTitan) 1.3.dp else 1.2.dp, brush = outerRimBrush, shape = shape),
        content = content
    )
}

@Composable
fun Modifier.liquidGlassSurface(
    shape: Shape = RoundedCornerShape(999.dp),
    tintAlpha: Float = 0.20f,
    accentColor: Color = SkyAccent
): Modifier {
    val themeMode = LocalThemeMode.current
    return when (themeMode) {
        PilotThemeMode.DAYLIGHT -> this
            .shadow(
                elevation = 10.dp,
                shape = shape,
                ambientColor = accentColor.copy(alpha = 0.22f),
                spotColor = Color(0x33881337)
            )
            .clip(shape)
            .background(Color(0xCCFDF4F5))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xF5FFFFFF),
                        Color(0xD9FFF5F6),
                        accentColor.copy(alpha = 0.14f)
                    ),
                    start = Offset.Zero,
                    end = Offset(420f, 240f)
                )
            )
            .border(
                width = 1.15.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White,
                        accentColor.copy(alpha = 0.35f),
                        accentColor.copy(alpha = 0.65f)
                    ),
                    start = Offset.Zero,
                    end = Offset(420f, 240f)
                ),
                shape = shape
            )
        PilotThemeMode.TITAN -> this
            .shadow(
                elevation = 10.dp,
                shape = shape,
                ambientColor = TitanOlivePrimary.copy(alpha = 0.28f),
                spotColor = Color(0xAA0C0D0A)
            )
            .clip(shape)
            .background(TitanCharcoalSurface.copy(alpha = 0.88f))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        TitanParchmentCard.copy(alpha = (tintAlpha * 0.45f).coerceAtMost(0.18f)),
                        TitanOliveDeep.copy(alpha = tintAlpha + 0.16f),
                        accentColor.copy(alpha = tintAlpha * 0.65f)
                    ),
                    start = Offset.Zero,
                    end = Offset(420f, 240f)
                )
            )
            .border(
                width = 1.15.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        TitanParchmentTrim.copy(alpha = 0.72f),
                        TitanOlivePrimary.copy(alpha = 0.48f),
                        accentColor.copy(alpha = 0.74f)
                    ),
                    start = Offset.Zero,
                    end = Offset(420f, 240f)
                ),
                shape = shape
            )
        PilotThemeMode.DEEP_LIQUID -> this
            .shadow(
                elevation = 10.dp,
                shape = shape,
                ambientColor = accentColor.copy(alpha = 0.36f),
                spotColor = Color(0x99180206)
            )
            .clip(shape)
            .background(Color(0x301B040A))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFFFE4E6).copy(alpha = tintAlpha + 0.14f),
                        Color(0xFFFB7185).copy(alpha = tintAlpha * 0.42f),
                        accentColor.copy(alpha = tintAlpha * 0.90f)
                    ),
                    start = Offset.Zero,
                    end = Offset(420f, 240f)
                )
            )
            .border(
                width = 1.05.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xD9FFE4E6),
                        Color(0x38FB7185),
                        accentColor.copy(alpha = 0.68f)
                    ),
                    start = Offset.Zero,
                    end = Offset(420f, 240f)
                ),
                shape = shape
            )
    }
}

@Composable
fun LiquidGlassDropletButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    active: Boolean = false,
    enabled: Boolean = true,
    accentColor: Color = SkyAccent,
    content: @Composable BoxScope.() -> Unit
) {
    val themeMode = LocalThemeMode.current
    val isDaylight = themeMode == PilotThemeMode.DAYLIGHT
    val isTitan = themeMode == PilotThemeMode.TITAN
    val interactionSource = remember { MutableInteractionSource() }

    val fillBrush = when (themeMode) {
        PilotThemeMode.DAYLIGHT -> if (active) {
            Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFB7185).copy(alpha = 0.35f),
                    accentColor.copy(alpha = 0.24f),
                    Color(0xE6FFFFFF)
                ),
                center = Offset(32f, 26f),
                radius = 120f
            )
        } else {
            Brush.radialGradient(
                colors = listOf(Color.White, Color(0xF0FFF5F6), Color(0xD9FFE4E6)),
                center = Offset(32f, 26f),
                radius = 120f
            )
        }
        PilotThemeMode.TITAN -> if (active) {
            Brush.radialGradient(
                colors = listOf(
                    TitanParchmentCard.copy(alpha = 0.32f),
                    TitanOlivePrimary.copy(alpha = 0.48f),
                    TitanCharcoalBg.copy(alpha = 0.92f)
                ),
                center = Offset(32f, 26f),
                radius = 120f
            )
        } else {
            Brush.radialGradient(
                colors = listOf(
                    TitanParchmentTrim.copy(alpha = 0.16f),
                    TitanOliveDeep.copy(alpha = 0.42f),
                    TitanCharcoalSurface.copy(alpha = 0.92f)
                ),
                center = Offset(32f, 26f),
                radius = 120f
            )
        }
        PilotThemeMode.DEEP_LIQUID -> if (active) {
            Brush.radialGradient(
                colors = listOf(
                    Color(0x55FFE4E6),
                    accentColor.copy(alpha = 0.48f),
                    Color(0x557F1D1D)
                ),
                center = Offset(32f, 26f),
                radius = 120f
            )
        } else {
            Brush.radialGradient(
                colors = listOf(Color(0x45FFE4E6), Color(0x18FB7185), Color(0x364C0519)),
                center = Offset(32f, 26f),
                radius = 120f
            )
        }
    }

    val baseBg = when (themeMode) {
        PilotThemeMode.DAYLIGHT -> Color(0xCCFFFFFF)
        PilotThemeMode.TITAN -> TitanCharcoalSurface
        PilotThemeMode.DEEP_LIQUID -> Color(0x2E1A040A)
    }

    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = if (!enabled) 2.dp else if (active) 12.dp else 8.dp,
                shape = CircleShape,
                ambientColor = accentColor.copy(alpha = if (!enabled) 0.10f else if (isDaylight) 0.24f else 0.40f),
                spotColor = if (isDaylight) Color(0x33881337) else if (isTitan) Color(0xAA0C0D0A) else Color(0xAA180206)
            )
            .clip(CircleShape)
            .background(baseBg)
            .background(fillBrush)
            .border(
                width = 1.15.dp,
                brush = Brush.linearGradient(
                    colors = when (themeMode) {
                        PilotThemeMode.DAYLIGHT -> listOf(
                            Color.White.copy(alpha = if (enabled) 1f else 0.55f),
                            accentColor.copy(alpha = if (enabled) 0.35f else 0.20f),
                            if (active) accentColor.copy(alpha = 0.85f) else accentColor.copy(alpha = if (enabled) 0.55f else 0.25f)
                        )
                        PilotThemeMode.TITAN -> listOf(
                            TitanParchmentTrim.copy(alpha = if (enabled) 0.82f else 0.30f),
                            TitanOlivePrimary.copy(alpha = if (enabled) 0.42f else 0.18f),
                            if (active) TitanOliveBright.copy(alpha = 0.95f) else accentColor.copy(alpha = if (enabled) 0.58f else 0.24f)
                        )
                        PilotThemeMode.DEEP_LIQUID -> listOf(
                            Color(0xE0FFE4E6).copy(alpha = if (enabled) 0.88f else 0.32f),
                            Color(0x38FB7185).copy(alpha = if (enabled) 0.22f else 0.10f),
                            if (active) accentColor.copy(alpha = 0.88f) else accentColor.copy(alpha = if (enabled) 0.48f else 0.20f)
                        )
                    }
                ),
                shape = CircleShape
            )
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = accentColor),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center,
        content = content
    )
}
