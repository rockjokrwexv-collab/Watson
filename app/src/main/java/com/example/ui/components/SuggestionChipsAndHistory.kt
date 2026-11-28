package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.SentimentVerySatisfied
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.PilotThemeMode
import com.example.model.SpotlightAnswer
import com.example.model.SuggestionChipItem
import com.example.model.SuggestionIconType
import com.example.ui.theme.DaylightBg
import com.example.ui.theme.DeepSlateSurface
import com.example.ui.theme.GeminiBlue
import com.example.ui.theme.GeminiCoral
import com.example.ui.theme.GeminiCyan
import com.example.ui.theme.GeminiViolet
import com.example.ui.theme.LocalThemeMode
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.TitanCardTypography
import com.example.ui.theme.TitanCharcoalBg
import kotlinx.coroutines.delay

@Composable
fun SuggestionChipsRow(
    suggestions: List<SuggestionChipItem>,
    onChipClick: (SuggestionChipItem) -> Unit,
    onOpenAllFunctions: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Bolt,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = stringResource(R.string.quick_actions_title).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("quick_actions_row"),
            contentPadding = PaddingValues(horizontal = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "all_functions_chip") {
                val shape = RoundedCornerShape(999.dp)
                val interactionSource = remember { MutableInteractionSource() }
                Row(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .liquidGlassSurface(
                            shape = shape,
                            tintAlpha = 0.28f,
                            accentColor = MaterialTheme.colorScheme.primary
                        )
                        .clickable(
                            interactionSource = interactionSource,
                            indication = ripple(color = MaterialTheme.colorScheme.primary),
                            onClick = onOpenAllFunctions
                        )
                        .padding(start = 10.dp, end = 16.dp, top = 8.dp, bottom = 8.dp)
                        .testTag("quick_action_all_functions"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Apps,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = stringResource(R.string.all_functions_title),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            items(suggestions, key = { it.label }) { item ->
                val shape = RoundedCornerShape(999.dp)
                val interactionSource = remember { MutableInteractionSource() }
                val themeMode = com.example.ui.theme.LocalThemeMode.current
                val isDaylight = themeMode == com.example.model.PilotThemeMode.DAYLIGHT
                val isTitan = themeMode == com.example.model.PilotThemeMode.TITAN
                val accentColor = if (isTitan) {
                    when (item.iconType) {
                        SuggestionIconType.TIMER -> com.example.ui.theme.TitanOlivePrimary
                        SuggestionIconType.JOKE -> com.example.ui.theme.TitanParchmentTrim
                        SuggestionIconType.TRANSLATE -> com.example.ui.theme.TitanOliveBright
                        SuggestionIconType.SPARKLE -> com.example.ui.theme.TitanBrassAccent
                        SuggestionIconType.CALCULATE -> com.example.ui.theme.TitanParchmentCard
                        SuggestionIconType.LIGHTBULB -> com.example.ui.theme.TitanOlivePrimary
                    }
                } else {
                    when (item.iconType) {
                        SuggestionIconType.TIMER -> GeminiCyan
                        SuggestionIconType.JOKE -> GeminiCoral
                        SuggestionIconType.TRANSLATE -> GeminiViolet
                        SuggestionIconType.SPARKLE -> GeminiBlue
                        SuggestionIconType.CALCULATE -> SkyAccent
                        SuggestionIconType.LIGHTBULB -> GeminiCoral
                    }
                }

                Row(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .liquidGlassSurface(
                            shape = shape,
                            tintAlpha = 0.20f,
                            accentColor = if (isDaylight) MaterialTheme.colorScheme.primary else accentColor
                        )
                        .clickable(
                            interactionSource = interactionSource,
                            indication = ripple(color = MaterialTheme.colorScheme.primary),
                            onClick = { onChipClick(item) }
                        )
                        .padding(start = 10.dp, end = 16.dp, top = 8.dp, bottom = 8.dp)
                        .testTag("quick_action_${item.iconType.name.lowercase()}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isDaylight -> MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                    isTitan -> accentColor.copy(alpha = 0.24f)
                                    else -> accentColor.copy(alpha = 0.30f)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when (item.iconType) {
                                SuggestionIconType.TIMER -> Icons.Rounded.Timer
                                SuggestionIconType.JOKE -> Icons.Rounded.SentimentVerySatisfied
                                SuggestionIconType.TRANSLATE -> Icons.Rounded.Translate
                                SuggestionIconType.SPARKLE -> Icons.Rounded.AutoAwesome
                                SuggestionIconType.CALCULATE -> Icons.Rounded.Calculate
                                SuggestionIconType.LIGHTBULB -> Icons.Rounded.Lightbulb
                            },
                            contentDescription = null,
                            tint = when {
                                isDaylight -> MaterialTheme.colorScheme.primary
                                isTitan -> com.example.ui.theme.TitanParchmentInk
                                else -> Color.White
                            },
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HistorySheetContent(
    history: List<SpotlightAnswer>,
    onSelectHistoryItem: (SpotlightAnswer) -> Unit,
    onRepeatHistoryCommand: (SpotlightAnswer) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboardManager = LocalClipboardManager.current
    val hapticFeedback = LocalHapticFeedback.current
    val themeMode = LocalThemeMode.current
    val isTitan = themeMode == PilotThemeMode.TITAN
    var actionTargetItem by remember { mutableStateOf<SpotlightAnswer?>(null) }
    var copiedConfirmationVisible by remember { mutableStateOf(false) }

    LaunchedEffect(copiedConfirmationVisible) {
        if (copiedConfirmationVisible) {
            delay(2200L)
            copiedConfirmationVisible = false
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp)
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
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = stringResource(R.string.recent_spotlight_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            if (history.isNotEmpty()) {
                TextButton(
                    onClick = onClearHistory,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("clear_history_button")
                ) {
                    Text(
                        text = stringResource(R.string.clear_history),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        if (history.isNotEmpty()) {
            Text(
                text = stringResource(R.string.history_long_press_hint),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }

        AnimatedVisibility(
            visible = copiedConfirmationVisible,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .liquidGlassSurface(
                        shape = RoundedCornerShape(if (isTitan) 10.dp else 999.dp),
                        tintAlpha = 0.24f,
                        accentColor = MaterialTheme.colorScheme.primary
                    )
                    .padding(horizontal = 14.dp, vertical = 8.dp)
                    .testTag("history_copied_banner"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = stringResource(R.string.response_copied_feedback),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        if (history.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "No spotlights yet",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Ask Pilot Glass anything to build your voice history.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp)
                    .testTag("recent_interactions_list"),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(history, key = { it.id }) { item ->
                    val interactionSource = remember { MutableInteractionSource() }
                    val itemShape = RoundedCornerShape(if (isTitan) 14.dp else 22.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .liquidGlassSurface(
                                shape = itemShape,
                                tintAlpha = 0.16f,
                                accentColor = MaterialTheme.colorScheme.primary
                            )
                            .clip(itemShape)
                            .combinedClickable(
                                interactionSource = interactionSource,
                                indication = ripple(color = MaterialTheme.colorScheme.primary),
                                onClickLabel = stringResource(R.string.cd_replay_answer),
                                onLongClickLabel = stringResource(R.string.cd_history_item_options),
                                onClick = { onSelectHistoryItem(item) },
                                onLongClick = {
                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                    actionTargetItem = item
                                }
                            )
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .testTag("history_item_${item.id}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isTitan) "> ${item.userQuery.uppercase()}" else item.userQuery,
                                style = if (isTitan) TitanCardTypography.queryPrompt else MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = item.headlineValue,
                                style = if (isTitan) TitanCardTypography.headline else MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = item.detailSummary,
                                style = if (isTitan) TitanCardTypography.body else MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        LiquidGlassDropletButton(
                            onClick = { onSelectHistoryItem(item) },
                            size = 48.dp,
                            accentColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("history_replay_${item.id}")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = stringResource(R.string.cd_replay_answer),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    actionTargetItem?.let { target ->
        val dialogContainer = when (themeMode) {
            PilotThemeMode.DAYLIGHT -> DaylightBg
            PilotThemeMode.TITAN -> TitanCharcoalBg
            PilotThemeMode.DEEP_LIQUID -> DeepSlateSurface
        }
        val responseCopyText = buildString {
            if (target.headlineValue.isNotBlank()) {
                append(target.headlineValue.trim())
            }
            if (target.detailSummary.isNotBlank()) {
                if (isNotEmpty()) append('\n')
                append(target.detailSummary.trim())
            }
        }
        val commandLabel = target.userQuery.ifBlank { target.headlineValue }

        AlertDialog(
            onDismissRequest = { actionTargetItem = null },
            containerColor = dialogContainer,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            shape = RoundedCornerShape(if (isTitan) 16.dp else 26.dp),
            title = {
                Text(
                    text = if (isTitan) "> ${commandLabel.uppercase()}" else commandLabel,
                    style = if (isTitan) TitanCardTypography.headline else MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = responseCopyText.ifBlank { stringResource(R.string.history_item_options_title) },
                        style = if (isTitan) TitanCardTypography.body else MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    val optionShape = RoundedCornerShape(if (isTitan) 12.dp else 18.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                            .liquidGlassSurface(
                                shape = optionShape,
                                tintAlpha = 0.22f,
                                accentColor = MaterialTheme.colorScheme.primary
                            )
                            .clip(optionShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = MaterialTheme.colorScheme.primary),
                                onClick = {
                                    if (responseCopyText.isNotBlank()) {
                                        clipboardManager.setText(AnnotatedString(responseCopyText))
                                        copiedConfirmationVisible = true
                                    }
                                    actionTargetItem = null
                                }
                            )
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .testTag("history_action_copy"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = stringResource(R.string.copy_response_action),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                            .liquidGlassSurface(
                                shape = optionShape,
                                tintAlpha = 0.22f,
                                accentColor = MaterialTheme.colorScheme.secondary
                            )
                            .clip(optionShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = MaterialTheme.colorScheme.secondary),
                                onClick = {
                                    val itemToRepeat = target
                                    actionTargetItem = null
                                    onRepeatHistoryCommand(itemToRepeat)
                                }
                            )
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .testTag("history_action_repeat"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Replay,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = stringResource(R.string.repeat_command_action),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(
                    onClick = { actionTargetItem = null },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("history_action_cancel")
                ) {
                    Text(
                        text = stringResource(R.string.cancel_action),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        )
    }
}
