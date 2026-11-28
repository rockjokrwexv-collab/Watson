package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ActiveTimer
import com.example.model.AssistantActionType
import com.example.model.PilotThemeMode
import com.example.model.SpotlightAnswer
import com.example.ui.theme.GeminiCyan
import com.example.ui.theme.IbmPlexMonoFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LavenderAccent
import com.example.ui.theme.LocalThemeMode
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.TitanCardTypography
import com.example.ui.theme.TitanCharcoalBg
import com.example.ui.theme.TitanOliveBright
import com.example.ui.theme.TitanOliveDeep
import com.example.ui.theme.TitanOlivePrimary
import com.example.ui.theme.TitanParchmentCard
import com.example.ui.theme.TitanParchmentInk
import com.example.ui.theme.TitanParchmentTrim

@Composable
fun SpotlightAnswerCard(
    spotlight: SpotlightAnswer?,
    isSpeaking: Boolean,
    isCachedOffline: Boolean,
    matchingTimer: ActiveTimer?,
    onReplaySpeech: (SpotlightAnswer) -> Unit,
    onShareAnswer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboardManager = LocalClipboardManager.current
    val isTitan = LocalThemeMode.current == PilotThemeMode.TITAN

    AnimatedVisibility(
        visible = spotlight != null,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
        modifier = modifier
    ) {
        if (spotlight != null) {
            val cardBorderAccent = when {
                isTitan && isCachedOffline -> TitanOlivePrimary
                isTitan -> TitanParchmentTrim
                isCachedOffline -> LavenderAccent
                else -> SkyAccent
            }

            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("spotlight_answer_card"),
                cornerRadius = if (isTitan) 16.dp else 28.dp,
                elevated = true,
                accentBorderColor = cardBorderAccent
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 16.dp, top = 16.dp, bottom = 20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (isTitan) {
                                // Aged-parchment industrial dossier tag
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(TitanParchmentCard)
                                        .border(1.dp, TitanOliveDeep, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = spotlight.categoryTag,
                                        style = TitanCardTypography.categoryBadge,
                                        color = TitanCharcoalBg
                                    )
                                }
                            } else {
                                Row(
                                    modifier = Modifier
                                        .liquidGlassSurface(
                                            shape = RoundedCornerShape(999.dp),
                                            tintAlpha = 0.20f,
                                            accentColor = MaterialTheme.colorScheme.primary
                                        )
                                        .padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = spotlight.categoryTag,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            if (spotlight.actionType != AssistantActionType.NONE && spotlight.actionLabel.isNotBlank()) {
                                Row(
                                    modifier = Modifier
                                        .liquidGlassSurface(
                                            shape = RoundedCornerShape(if (isTitan) 6.dp else 999.dp),
                                            tintAlpha = 0.22f,
                                            accentColor = MaterialTheme.colorScheme.secondary
                                        )
                                        .padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = spotlight.actionLabel,
                                        style = if (isTitan) TitanCardTypography.categoryBadge else MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            if (isCachedOffline) {
                                Row(
                                    modifier = Modifier
                                        .liquidGlassSurface(
                                            shape = RoundedCornerShape(if (isTitan) 6.dp else 999.dp),
                                            tintAlpha = 0.22f,
                                            accentColor = MaterialTheme.colorScheme.secondary
                                        )
                                        .padding(horizontal = 9.dp, vertical = 5.dp)
                                        .testTag("offline_cached_badge"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CloudOff,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.offline_cached_badge),
                                        fontFamily = if (isTitan) IbmPlexMonoFontFamily else JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            LiquidGlassDropletButton(
                                onClick = onShareAnswer,
                                size = 48.dp,
                                accentColor = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.testTag("spotlight_share_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = "Share answer",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            LiquidGlassDropletButton(
                                onClick = {
                                    clipboardManager.setText(
                                        AnnotatedString("${spotlight.headlineValue}\n${spotlight.detailSummary}")
                                    )
                                },
                                size = 48.dp,
                                accentColor = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.testTag("spotlight_copy_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = stringResource(R.string.cd_copy_answer),
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            LiquidGlassDropletButton(
                                onClick = { onReplaySpeech(spotlight) },
                                size = 48.dp,
                                active = isSpeaking,
                                accentColor = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.testTag("spotlight_speak_button")
                            ) {
                                Icon(
                                    imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = stringResource(R.string.cd_replay_answer),
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    if (spotlight.userQuery.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (isTitan) "> ${spotlight.userQuery.uppercase()}" else "“${spotlight.userQuery}”",
                            style = if (isTitan) TitanCardTypography.queryPrompt else MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = spotlight.headlineValue,
                        style = if (isTitan) TitanCardTypography.headline else MaterialTheme.typography.headlineSmall,
                        color = if (isTitan) TitanParchmentInk else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(end = 6.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = spotlight.detailSummary,
                        style = if (isTitan) TitanCardTypography.body else MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.90f),
                        modifier = Modifier.padding(end = 6.dp)
                    )

                    if (matchingTimer != null) {
                        Spacer(modifier = Modifier.height(14.dp))
                        TimerPill(timer = matchingTimer)
                    }
                }
            }
        }
    }
}

@Composable
fun TimerPill(
    timer: ActiveTimer,
    modifier: Modifier = Modifier
) {
    val isTitan = LocalThemeMode.current == PilotThemeMode.TITAN
    Row(
        modifier = modifier
            .liquidGlassSurface(
                shape = RoundedCornerShape(if (isTitan) 10.dp else 999.dp),
                tintAlpha = 0.24f,
                accentColor = MaterialTheme.colorScheme.primary
            )
            .padding(horizontal = 16.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Timer,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = if (timer.isFinished) {
                "${timer.label} • Done"
            } else {
                "${timer.label} • ${formatCountdown(timer.remainingSeconds)}"
            },
            fontFamily = if (isTitan) IbmPlexMonoFontFamily else JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun ActiveTimersCard(
    timers: List<ActiveTimer>,
    onToggleTimer: (String) -> Unit,
    onCancelTimer: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isTitan = LocalThemeMode.current == PilotThemeMode.TITAN
    AnimatedVisibility(
        visible = timers.isNotEmpty(),
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
        modifier = modifier
    ) {
        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("active_timers_card"),
            cornerRadius = if (isTitan) 16.dp else 26.dp,
            accentBorderColor = if (isTitan) TitanParchmentTrim else null
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.active_timers_title).uppercase(),
                    style = if (isTitan) TitanCardTypography.categoryBadge else MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                timers.forEach { timer ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlassSurface(
                                shape = RoundedCornerShape(if (isTitan) 12.dp else 20.dp),
                                tintAlpha = 0.14f,
                                accentColor = MaterialTheme.colorScheme.primary
                            )
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = timer.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (timer.isFinished) "Completed" else formatCountdown(timer.remainingSeconds),
                                    style = if (isTitan) {
                                        TitanCardTypography.timerReadout
                                    } else {
                                        MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp
                                        )
                                    },
                                    color = if (timer.isFinished) {
                                        if (isTitan) TitanOliveBright else Color(0xFF15803D)
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            }
                            if (!timer.isFinished) {
                                LiquidGlassDropletButton(
                                    onClick = { onToggleTimer(timer.id) },
                                    size = 48.dp,
                                    accentColor = MaterialTheme.colorScheme.primary
                                ) {
                                    Icon(
                                        imageVector = if (timer.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = stringResource(
                                            if (timer.isRunning) R.string.cd_pause_timer else R.string.cd_resume_timer
                                        ),
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            LiquidGlassDropletButton(
                                onClick = { onCancelTimer(timer.id) },
                                size = 48.dp,
                                accentColor = MaterialTheme.colorScheme.primary
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.cd_cancel_timer),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { timer.progress.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(999.dp)),
                            color = if (isTitan) TitanOliveBright else GeminiCyan,
                            trackColor = if (isTitan) TitanParchmentTrim.copy(alpha = 0.22f) else Color(0x30FFFFFF),
                            strokeCap = StrokeCap.Round
                        )
                    }
                }
            }
        }
    }
}

fun formatCountdown(totalSeconds: Int): String {
    val hrs = totalSeconds / 3600
    val mins = (totalSeconds % 3600) / 60
    val secs = totalSeconds % 60
    return if (hrs > 0) {
        "%d:%02d:%02d".format(hrs, mins, secs)
    } else {
        "%02d:%02d".format(mins, secs)
    }
}
