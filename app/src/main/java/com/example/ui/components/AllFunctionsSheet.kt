package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AssistantLanguage
import com.example.model.PilotThemeMode

private data class FunctionTileSpec(
    val title: String,
    val voiceHint: String,
    val icon: ImageVector,
    val active: Boolean = false,
    val testTag: String,
    val onClick: () -> Unit
)

@Composable
fun AllFunctionsSheetContent(
    handsFreeEnabled: Boolean,
    autoSpeakEnabled: Boolean,
    isTorchOn: Boolean,
    themeMode: PilotThemeMode,
    selectedLanguage: AssistantLanguage,
    onToggleHandsFree: () -> Unit,
    onToggleAutoSpeak: () -> Unit,
    onToggleTorch: () -> Unit,
    onToggleTheme: () -> Unit,
    onVolumeCommand: (String) -> Unit,
    onMediaCommand: (String) -> Unit,
    onStartTimer: (Int, String) -> Unit,
    onSetAlarm: (String, String) -> Unit,
    onOpenSettings: (String) -> Unit,
    onOpenApp: (String) -> Unit,
    onOpenHistory: () -> Unit,
    onSelectLanguage: (AssistantLanguage) -> Unit,
    onRunPrompt: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDaylight = themeMode == PilotThemeMode.DAYLIGHT

    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Apps,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.all_functions_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.all_functions_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 500.dp)
                .testTag("all_functions_list"),
            contentPadding = PaddingValues(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "voice_section") {
                FunctionSection(
                    title = "VOICE CONTROLLER",
                    tiles = listOf(
                        FunctionTileSpec(
                            title = if (handsFreeEnabled) "Listen Anytime On" else "Listen Anytime Off",
                            voiceHint = "Say \"Listen anytime\"",
                            icon = Icons.Rounded.Hearing,
                            active = handsFreeEnabled,
                            testTag = "hub_hands_free",
                            onClick = {
                                onToggleHandsFree()
                                onDismiss()
                            }
                        ),
                        FunctionTileSpec(
                            title = if (autoSpeakEnabled) "Auto-Speak On" else "Auto-Speak Muted",
                            voiceHint = "Say \"Mute voice\"",
                            icon = if (autoSpeakEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                            active = autoSpeakEnabled,
                            testTag = "hub_auto_speak",
                            onClick = onToggleAutoSpeak
                        ),
                        FunctionTileSpec(
                            title = when (themeMode) {
                                PilotThemeMode.DAYLIGHT -> "Daylight Theme"
                                PilotThemeMode.TITAN -> "Titan Theme"
                                PilotThemeMode.DEEP_LIQUID -> "Deep Liquid Theme"
                            },
                            voiceHint = "Say \"Switch to Titan\"",
                            icon = when (themeMode) {
                                PilotThemeMode.DAYLIGHT -> Icons.Rounded.LightMode
                                PilotThemeMode.TITAN -> Icons.Rounded.Shield
                                PilotThemeMode.DEEP_LIQUID -> Icons.Rounded.DarkMode
                            },
                            active = themeMode != PilotThemeMode.DEEP_LIQUID,
                            testTag = "hub_theme",
                            onClick = onToggleTheme
                        ),
                        FunctionTileSpec(
                            title = "Recent Spotlights",
                            voiceHint = "Say \"Open history\"",
                            icon = Icons.Rounded.History,
                            testTag = "hub_history",
                            onClick = {
                                onDismiss()
                                onOpenHistory()
                            }
                        )
                    )
                )
            }

            item(key = "device_hardware") {
                FunctionSection(
                    title = "HARDWARE, VOLUME & MEDIA",
                    tiles = listOf(
                        FunctionTileSpec(
                            title = if (isTorchOn) "Flashlight On" else "Flashlight Off",
                            voiceHint = "Say \"Turn on flashlight\"",
                            icon = if (isTorchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                            active = isTorchOn,
                            testTag = "hub_flashlight",
                            onClick = onToggleTorch
                        ),
                        FunctionTileSpec(
                            title = "Volume Up",
                            voiceHint = "Say \"Volume up\"",
                            icon = Icons.AutoMirrored.Rounded.VolumeUp,
                            testTag = "hub_vol_up",
                            onClick = { onVolumeCommand("UP") }
                        ),
                        FunctionTileSpec(
                            title = "Volume Down",
                            voiceHint = "Say \"Volume down\"",
                            icon = Icons.AutoMirrored.Rounded.VolumeDown,
                            testTag = "hub_vol_down",
                            onClick = { onVolumeCommand("DOWN") }
                        ),
                        FunctionTileSpec(
                            title = "Play / Pause Media",
                            voiceHint = "Say \"Pause music\"",
                            icon = Icons.Rounded.PlayArrow,
                            testTag = "hub_media_play_pause",
                            onClick = { onMediaCommand("PLAY_PAUSE") }
                        ),
                        FunctionTileSpec(
                            title = "Next Track",
                            voiceHint = "Say \"Next track\"",
                            icon = Icons.Rounded.SkipNext,
                            testTag = "hub_media_next",
                            onClick = { onMediaCommand("NEXT") }
                        ),
                        FunctionTileSpec(
                            title = "Previous Track",
                            voiceHint = "Say \"Previous track\"",
                            icon = Icons.Rounded.SkipPrevious,
                            testTag = "hub_media_prev",
                            onClick = { onMediaCommand("PREVIOUS") }
                        )
                    )
                )
            }

            item(key = "timers_alarms") {
                FunctionSection(
                    title = "TIMERS & ALARMS",
                    tiles = listOf(
                        FunctionTileSpec(
                            title = "1 Minute Timer",
                            voiceHint = "Say \"1 minute timer\"",
                            icon = Icons.Rounded.Timer,
                            testTag = "hub_timer_1m",
                            onClick = {
                                onStartTimer(60, "Quick 1m")
                                onDismiss()
                            }
                        ),
                        FunctionTileSpec(
                            title = "5 Minute Timer",
                            voiceHint = "Say \"5 minute timer\"",
                            icon = Icons.Rounded.Timer,
                            testTag = "hub_timer_5m",
                            onClick = {
                                onStartTimer(300, "Focus 5m")
                                onDismiss()
                            }
                        ),
                        FunctionTileSpec(
                            title = "10 Minute Timer",
                            voiceHint = "Say \"10 minute timer\"",
                            icon = Icons.Rounded.Timer,
                            testTag = "hub_timer_10m",
                            onClick = {
                                onStartTimer(600, "Break 10m")
                                onDismiss()
                            }
                        ),
                        FunctionTileSpec(
                            title = "Set 7:00 AM Alarm",
                            voiceHint = "Say \"Set alarm 7 AM\"",
                            icon = Icons.Rounded.Alarm,
                            testTag = "hub_alarm_7am",
                            onClick = {
                                onSetAlarm("07:00", "Pilot Glass Morning")
                                onDismiss()
                            }
                        )
                    )
                )
            }

            item(key = "apps_settings") {
                FunctionSection(
                    title = "DEVICE APPS & SETTINGS",
                    tiles = listOf(
                        FunctionTileSpec(
                            title = "Wi-Fi Settings",
                            voiceHint = "Say \"Open Wi-Fi settings\"",
                            icon = Icons.Rounded.Wifi,
                            testTag = "hub_wifi",
                            onClick = {
                                onOpenSettings("WIFI")
                                onDismiss()
                            }
                        ),
                        FunctionTileSpec(
                            title = "Bluetooth Settings",
                            voiceHint = "Say \"Bluetooth settings\"",
                            icon = Icons.Rounded.Bluetooth,
                            testTag = "hub_bluetooth",
                            onClick = {
                                onOpenSettings("BLUETOOTH")
                                onDismiss()
                            }
                        ),
                        FunctionTileSpec(
                            title = "System Settings",
                            voiceHint = "Say \"Open settings\"",
                            icon = Icons.Rounded.Settings,
                            testTag = "hub_settings",
                            onClick = {
                                onOpenSettings("MAIN")
                                onDismiss()
                            }
                        ),
                        FunctionTileSpec(
                            title = "Camera",
                            voiceHint = "Say \"Open camera\"",
                            icon = Icons.Rounded.CameraAlt,
                            testTag = "hub_camera",
                            onClick = {
                                onOpenApp("CAMERA")
                                onDismiss()
                            }
                        ),
                        FunctionTileSpec(
                            title = "Calculator",
                            voiceHint = "Say \"Open calculator\"",
                            icon = Icons.Rounded.Calculate,
                            testTag = "hub_calculator",
                            onClick = {
                                onOpenApp("CALCULATOR")
                                onDismiss()
                            }
                        ),
                        FunctionTileSpec(
                            title = "Calendar",
                            voiceHint = "Say \"Open calendar\"",
                            icon = Icons.Rounded.CalendarMonth,
                            testTag = "hub_calendar",
                            onClick = {
                                onOpenApp("CALENDAR")
                                onDismiss()
                            }
                        ),
                        FunctionTileSpec(
                            title = "Maps",
                            voiceHint = "Say \"Open maps\"",
                            icon = Icons.Rounded.Map,
                            testTag = "hub_maps",
                            onClick = {
                                onOpenApp("MAPS")
                                onDismiss()
                            }
                        ),
                        FunctionTileSpec(
                            title = "Web Browser",
                            voiceHint = "Say \"Open browser\"",
                            icon = Icons.Rounded.Public,
                            testTag = "hub_browser",
                            onClick = {
                                onOpenApp("BROWSER")
                                onDismiss()
                            }
                        )
                    )
                )
            }

            item(key = "ai_voice_shortcuts") {
                FunctionSection(
                    title = "AI & WEB VOICE ACTIONS",
                    tiles = listOf(
                        FunctionTileSpec(
                            title = "Web Search",
                            voiceHint = "Say \"Google latest AI\"",
                            icon = Icons.Rounded.Search,
                            testTag = "hub_web_search",
                            onClick = {
                                onDismiss()
                                onRunPrompt("Search the web for today's top science headline")
                            }
                        ),
                        FunctionTileSpec(
                            title = "Quick Navigation",
                            voiceHint = "Say \"Navigate to ...\"",
                            icon = Icons.Rounded.Navigation,
                            testTag = "hub_navigate",
                            onClick = {
                                onDismiss()
                                onRunPrompt("Navigate to nearest coffee shop")
                            }
                        )
                    )
                )
            }

            item(key = "languages_section") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "VOICE LANGUAGES (SAY \"SPEAK IN ...\")",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AssistantLanguage.entries.take(3).forEach { lang ->
                            LanguageQuickPill(
                                language = lang,
                                selected = lang == selectedLanguage,
                                onClick = { onSelectLanguage(lang) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AssistantLanguage.entries.drop(3).forEach { lang ->
                            LanguageQuickPill(
                                language = lang,
                                selected = lang == selectedLanguage,
                                onClick = { onSelectLanguage(lang) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FunctionSection(
    title: String,
    tiles: List<FunctionTileSpec>
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        tiles.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { spec ->
                    FunctionGridTile(
                        spec = spec,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun FunctionGridTile(
    spec: FunctionTileSpec,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val accent = if (spec.active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary

    Row(
        modifier = modifier
            .heightIn(min = 64.dp)
            .liquidGlassSurface(
                shape = shape,
                tintAlpha = if (spec.active) 0.30f else 0.16f,
                accentColor = accent
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = MaterialTheme.colorScheme.primary),
                onClick = spec.onClick
            )
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag(spec.testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(
                    if (spec.active) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                    } else {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = spec.icon,
                contentDescription = null,
                tint = if (spec.active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = spec.title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = spec.voiceHint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun LanguageQuickPill(
    language: AssistantLanguage,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .liquidGlassSurface(
                shape = RoundedCornerShape(999.dp),
                tintAlpha = if (selected) 0.30f else 0.14f,
                accentColor = MaterialTheme.colorScheme.primary
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = MaterialTheme.colorScheme.primary),
                onClick = onClick
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (selected) Icons.Rounded.GraphicEq else Icons.Rounded.Language,
            contentDescription = null,
            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = language.nativeName,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
