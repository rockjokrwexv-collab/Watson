package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AssistantMode
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun ScoutWingMiniWidget(
    mode: AssistantMode,
    isOnline: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isOffline = !isOnline || mode == AssistantMode.OFFLINE
    val interactionSource = remember { MutableInteractionSource() }
    val pulseTransition = rememberInfiniteTransition(label = "scout_wing_pulse")
    val flareAlpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scout_flare_alpha"
    )

    val statusText = when {
        isOffline -> stringResource(R.string.scout_wing_tag_offline)
        mode == AssistantMode.LISTENING -> stringResource(R.string.scout_wing_tag_listening)
        mode == AssistantMode.THINKING -> stringResource(R.string.scout_wing_tag_thinking)
        mode == AssistantMode.SPEAKING -> stringResource(R.string.scout_wing_tag_speaking)
        else -> stringResource(R.string.scout_wing_tag_online)
    }

    val isTitan = com.example.ui.theme.LocalThemeMode.current == com.example.model.PilotThemeMode.TITAN

    val flareColor = when {
        isOffline -> Color(0xFF94A3B8)
        mode == AssistantMode.LISTENING -> if (isTitan) com.example.ui.theme.TitanOliveBright else Color(0xFF4ADE80)
        mode == AssistantMode.THINKING -> if (isTitan) com.example.ui.theme.TitanBrassAccent else Color(0xFFFBBF24)
        mode == AssistantMode.SPEAKING -> if (isTitan) com.example.ui.theme.TitanParchmentInk else Color(0xFFFB7185)
        else -> MaterialTheme.colorScheme.primary
    }

    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .liquidGlassSurface(
                shape = RoundedCornerShape(if (isTitan) 12.dp else 999.dp),
                tintAlpha = if (isOffline) 0.14f else 0.22f,
                accentColor = accentColor
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = accentColor),
                onClick = onClick
            )
            .padding(start = 10.dp, end = 14.dp, top = 7.dp, bottom = 7.dp)
            .testTag("scout_wing_mini_widget"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_scout_wings_crest),
            contentDescription = stringResource(R.string.widget_crest_cd),
            modifier = Modifier
                .size(26.dp)
                .alpha(if (isOffline) 0.55f else 1f)
        )

        Text(
            text = statusText,
            fontFamily = if (isTitan) com.example.ui.theme.IbmPlexMonoFontFamily else JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            letterSpacing = if (isTitan) 1.0.sp else 0.8.sp,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(
                    flareColor.copy(
                        alpha = if (mode == AssistantMode.LISTENING || mode == AssistantMode.THINKING) flareAlpha else 0.85f
                    )
                )
        )
    }
}
