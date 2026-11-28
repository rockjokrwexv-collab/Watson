package com.example.ui

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.model.AssistantLanguage
import com.example.model.AssistantMode
import com.example.model.PilotThemeMode
import com.example.ui.components.ActiveTimersCard
import com.example.ui.components.AllFunctionsSheetContent
import com.example.ui.components.BottomVoiceBar
import com.example.ui.components.GeminiLiquidOrb
import com.example.ui.components.HistorySheetContent
import com.example.ui.components.LiquidAuroraBackground
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassDropletButton
import com.example.ui.components.ScoutWingMiniWidget
import com.example.ui.components.SpotlightAnswerCard
import com.example.ui.components.SuggestionChipsRow
import com.example.ui.components.liquidGlassSurface
import com.example.ui.components.modeGlassAccentColor
import com.example.ui.theme.DaylightBg
import com.example.ui.theme.DaylightCrimson
import com.example.ui.theme.DaylightErrorBorder
import com.example.ui.theme.DaylightErrorInk
import com.example.ui.theme.DaylightErrorSurface
import com.example.ui.theme.DaylightInkMuted
import com.example.ui.theme.DaylightInkPrimary
import com.example.ui.theme.DaylightRuby
import com.example.ui.theme.DeepSlateSurface
import com.example.ui.theme.ErrorBorder
import com.example.ui.theme.ErrorInk
import com.example.ui.theme.ErrorSurface
import com.example.ui.theme.LocalThemeMode
import com.example.ui.theme.PilotGlassTheme
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.TitanCardTypography
import com.example.ui.theme.TitanCharcoalBg
import com.example.ui.theme.TitanErrorBorder
import com.example.ui.theme.TitanErrorInk
import com.example.ui.theme.TitanErrorSurface
import com.example.ui.theme.TitanOliveBright
import com.example.ui.theme.TitanOlivePrimary
import com.example.ui.theme.TitanParchmentInk
import com.example.ui.theme.TitanParchmentMuted
import com.example.ui.theme.TitanParchmentTrim
import java.util.Calendar

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PilotGlassRoute(
    viewModel: PilotGlassViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showHistorySheet by remember { mutableStateOf(false) }
    var showAllFunctionsSheet by remember { mutableStateOf(false) }
    var promptedInitialMic by remember { mutableStateOf(false) }
    val isDaylight = uiState.themeMode == PilotThemeMode.DAYLIGHT

    LaunchedEffect(viewModel) {
        viewModel.uiEffects.collect { effect ->
            when (effect) {
                PilotUiEffect.OpenHistory -> showHistorySheet = true
                PilotUiEffect.CloseHistory -> showHistorySheet = false
                PilotUiEffect.OpenAllFunctions -> showAllFunctionsSheet = true
                PilotUiEffect.CloseAllFunctions -> showAllFunctionsSheet = false
            }
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> viewModel.onAppLifecycleChanged(true)
                Lifecycle.Event.ON_PAUSE -> viewModel.onAppLifecycleChanged(false)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = view.context.findActivity()?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = isDaylight
                controller.isAppearanceLightNavigationBars = isDaylight
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.onPermissionResult(granted)
    }

    val requestAudioPermission = remember(permissionLauncher) {
        { permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) }
    }

    LaunchedEffect(uiState.handsFreeEnabled, uiState.hasAudioPermission) {
        viewModel.ensureListeningAnytime {
            if (!promptedInitialMic) {
                promptedInitialMic = true
                requestAudioPermission()
            }
        }
    }

    PilotGlassTheme(
        isTamil = uiState.selectedLanguage == AssistantLanguage.TAMIL,
        themeMode = uiState.themeMode
    ) {
        val glassAccent = modeGlassAccentColor(uiState.mode)
        val swipeThresholdPx = with(LocalDensity.current) { 48.dp.toPx() }
        var swipeUpAccumulated by remember { mutableFloatStateOf(0f) }
        val swipeUpNestedScroll = remember(swipeThresholdPx) {
            object : NestedScrollConnection {
                override fun onPostScroll(
                    consumed: Offset,
                    available: Offset,
                    source: NestedScrollSource
                ): Offset {
                    if (source == NestedScrollSource.UserInput) {
                        if (available.y < 0f) {
                            swipeUpAccumulated += -available.y
                            if (swipeUpAccumulated >= swipeThresholdPx) {
                                swipeUpAccumulated = 0f
                                showHistorySheet = true
                            }
                        } else if (available.y > 0f) {
                            swipeUpAccumulated = 0f
                        }
                    }
                    return Offset.Zero
                }

                override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                    if (available.y < -850f) {
                        swipeUpAccumulated = 0f
                        showHistorySheet = true
                    } else {
                        swipeUpAccumulated = 0f
                    }
                    return Velocity.Zero
                }
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            LiquidAuroraBackground(mode = uiState.mode)

            Scaffold(
                containerColor = Color.Transparent,
                bottomBar = {
                    var barDragUp by remember { mutableFloatStateOf(0f) }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .pointerInput(swipeThresholdPx) {
                                detectVerticalDragGestures(
                                    onDragStart = { barDragUp = 0f },
                                    onDragCancel = { barDragUp = 0f },
                                    onDragEnd = { barDragUp = 0f }
                                ) { _, dragAmount ->
                                    if (dragAmount < 0f) {
                                        barDragUp += -dragAmount
                                        if (barDragUp >= swipeThresholdPx) {
                                            barDragUp = 0f
                                            showHistorySheet = true
                                        }
                                    } else if (dragAmount > 0f) {
                                        barDragUp = 0f
                                    }
                                }
                            },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(bottom = 2.dp)
                                .testTag("swipe_up_history_cue"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowUp,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = stringResource(R.string.swipe_up_history_hint),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
                            )
                        }
                        Box(modifier = Modifier.widthIn(max = 600.dp)) {
                            SuggestionChipsRow(
                                suggestions = uiState.selectedLanguage.suggestions,
                                onChipClick = { chip -> viewModel.submitQuery(chip.prompt) },
                                onOpenAllFunctions = { showAllFunctionsSheet = true },
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                            )
                        }
                        val voiceInputEnabled = uiState.isOnline && uiState.mode != AssistantMode.OFFLINE
                        BottomVoiceBar(
                            inputDraft = uiState.inputDraft,
                            mode = uiState.mode,
                            voiceInputEnabled = voiceInputEnabled,
                            accentColor = glassAccent,
                            onDraftChange = viewModel::updateInputDraft,
                            onSend = viewModel::submitDraft,
                            onMicClick = { viewModel.onOrbClicked(requestAudioPermission) }
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = innerPadding.calculateBottomPadding()),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val hasContentCards = uiState.currentSpotlight != null ||
                        uiState.activeTimers.isNotEmpty() ||
                        uiState.errorMessage != null

                    LazyColumn(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxSize()
                            .statusBarsPadding()
                            .nestedScroll(swipeUpNestedScroll)
                            .testTag("main_ui_scroll_area"),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 10.dp,
                            bottom = 16.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        item(key = "header") {
                            PilotGlassHeader(
                                selectedLanguage = uiState.selectedLanguage,
                                autoSpeakEnabled = uiState.autoSpeakEnabled,
                                themeMode = uiState.themeMode,
                                isOnline = uiState.isOnline,
                                historyCount = uiState.history.size,
                                glassAccent = glassAccent,
                                onOpenHistory = { showHistorySheet = true },
                                onToggleTheme = viewModel::toggleThemeMode,
                                onSelectLanguage = viewModel::selectLanguage,
                                onToggleAutoSpeak = viewModel::toggleAutoSpeak
                            )
                        }

                        item(key = "scout_wing_widget") {
                            ScoutWingMiniWidget(
                                mode = uiState.mode,
                                isOnline = uiState.isOnline,
                                accentColor = glassAccent,
                                onClick = {
                                    if (!uiState.isOnline || uiState.mode == AssistantMode.OFFLINE) {
                                        viewModel.recheckConnectivity()
                                    } else {
                                        viewModel.onOrbClicked(requestAudioPermission)
                                    }
                                }
                            )
                        }

                        if (!hasContentCards) {
                            item(key = "hero_spacer_top") {
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                        }

                        item(key = "hero_orb") {
                            HeroOrbStage(
                                mode = uiState.mode,
                                isOnline = uiState.isOnline,
                                language = uiState.selectedLanguage,
                                liveTranscript = uiState.liveTranscript,
                                micRmsDb = uiState.micRmsDb,
                                handsFreeEnabled = uiState.handsFreeEnabled,
                                isTorchOn = uiState.isTorchOn,
                                compactGreeting = uiState.currentSpotlight != null,
                                glassAccent = glassAccent,
                                onOrbClick = { viewModel.onOrbClicked(requestAudioPermission) },
                                onToggleHandsFree = { viewModel.toggleHandsFree(requestAudioPermission) },
                                onToggleTorch = viewModel::toggleTorch,
                                onOpenAllFunctions = { showAllFunctionsSheet = true }
                            )
                        }

                        if (!uiState.isOnline || uiState.mode == AssistantMode.OFFLINE) {
                            item(key = "offline_mode_card") {
                                OfflineModeGlassCard(
                                    onRecheck = viewModel::recheckConnectivity
                                )
                            }
                        }

                        if (uiState.errorMessage != null) {
                            item(key = "error_banner") {
                                ErrorGlassBanner(
                                    message = uiState.errorMessage!!,
                                    onDismiss = viewModel::dismissError
                                )
                            }
                        }

                        item(key = "spotlight") {
                            val matchingTimer = uiState.currentSpotlight?.let { spotlight ->
                                if (spotlight.timerSeconds > 0) {
                                    uiState.activeTimers.firstOrNull {
                                        it.totalSeconds == spotlight.timerSeconds &&
                                            it.label == spotlight.timerLabel.ifBlank { "Timer" }
                                    } ?: uiState.activeTimers.firstOrNull()
                                } else null
                            }

                            SpotlightAnswerCard(
                                spotlight = uiState.currentSpotlight,
                                isSpeaking = uiState.mode == AssistantMode.SPEAKING,
                                isCachedOffline = uiState.isShowingCachedOffline,
                                matchingTimer = matchingTimer,
                                onReplaySpeech = viewModel::replaySpotlightSpeech,
                                onShareAnswer = viewModel::shareCurrentSpotlight
                            )
                        }

                        if (uiState.activeTimers.isNotEmpty()) {
                            item(key = "active_timers") {
                                ActiveTimersCard(
                                    timers = uiState.activeTimers,
                                    onToggleTimer = viewModel::toggleTimerRunning,
                                    onCancelTimer = viewModel::cancelTimer
                                )
                            }
                        }
                    }
                }
            }

            val sheetContainerColor = when (uiState.themeMode) {
                PilotThemeMode.DAYLIGHT -> DaylightBg
                PilotThemeMode.TITAN -> TitanCharcoalBg
                PilotThemeMode.DEEP_LIQUID -> Color(0xF01C060D)
            }

            if (showHistorySheet) {
                val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                ModalBottomSheet(
                    onDismissRequest = { showHistorySheet = false },
                    sheetState = sheetState,
                    containerColor = sheetContainerColor,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    HistorySheetContent(
                        history = uiState.history,
                        onSelectHistoryItem = { item ->
                            viewModel.replaySpotlightSpeech(item)
                        },
                        onRepeatHistoryCommand = { item ->
                            showHistorySheet = false
                            val commandText = item.userQuery.ifBlank { item.headlineValue }
                            viewModel.submitQuery(commandText)
                        },
                        onClearHistory = {
                            viewModel.clearHistory()
                            showHistorySheet = false
                        }
                    )
                }
            }

            if (showAllFunctionsSheet) {
                val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                ModalBottomSheet(
                    onDismissRequest = { showAllFunctionsSheet = false },
                    sheetState = sheetState,
                    containerColor = sheetContainerColor,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    AllFunctionsSheetContent(
                        handsFreeEnabled = uiState.handsFreeEnabled,
                        autoSpeakEnabled = uiState.autoSpeakEnabled,
                        isTorchOn = uiState.isTorchOn,
                        themeMode = uiState.themeMode,
                        selectedLanguage = uiState.selectedLanguage,
                        onToggleHandsFree = { viewModel.toggleHandsFree(requestAudioPermission) },
                        onToggleAutoSpeak = viewModel::toggleAutoSpeak,
                        onToggleTorch = viewModel::toggleTorch,
                        onToggleTheme = viewModel::toggleThemeMode,
                        onVolumeCommand = viewModel::adjustVolume,
                        onMediaCommand = viewModel::controlMedia,
                        onStartTimer = viewModel::startQuickTimer,
                        onSetAlarm = viewModel::launchQuickAlarm,
                        onOpenSettings = viewModel::openDeviceSettings,
                        onOpenApp = viewModel::openDeviceApp,
                        onOpenHistory = { showHistorySheet = true },
                        onSelectLanguage = viewModel::selectLanguage,
                        onRunPrompt = viewModel::submitQuery,
                        onDismiss = { showAllFunctionsSheet = false }
                    )
                }
            }
        }
    }
}

@Composable
private fun PilotGlassHeader(
    selectedLanguage: AssistantLanguage,
    autoSpeakEnabled: Boolean,
    themeMode: PilotThemeMode,
    isOnline: Boolean,
    historyCount: Int,
    glassAccent: Color,
    onOpenHistory: () -> Unit,
    onToggleTheme: () -> Unit,
    onSelectLanguage: (AssistantLanguage) -> Unit,
    onToggleAutoSpeak: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val isDaylight = themeMode == PilotThemeMode.DAYLIGHT
    val isTitan = themeMode == PilotThemeMode.TITAN
    val headerIconInk = when (themeMode) {
        PilotThemeMode.DAYLIGHT -> DaylightInkPrimary
        PilotThemeMode.TITAN -> TitanParchmentInk
        PilotThemeMode.DEEP_LIQUID -> Color.White
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isCompactWidth = maxWidth < 368.dp

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Brand Liquid Glass Capsule
                Row(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .liquidGlassSurface(
                            shape = RoundedCornerShape(if (isTitan) 12.dp else 999.dp),
                            tintAlpha = 0.20f,
                            accentColor = glassAccent
                        )
                        .padding(start = 6.dp, end = 12.dp, top = 7.dp, bottom = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .border(
                                width = 1.dp,
                                color = when (themeMode) {
                                    PilotThemeMode.DAYLIGHT -> DaylightCrimson.copy(alpha = 0.55f)
                                    PilotThemeMode.TITAN -> TitanParchmentTrim.copy(alpha = 0.85f)
                                    PilotThemeMode.DEEP_LIQUID -> Color(0xCCFFE4E6)
                                },
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.anime_pilot_icon_1795806223505),
                            contentDescription = stringResource(R.string.app_name),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleMedium.copy(
                            brush = Brush.horizontalGradient(
                                colors = when (themeMode) {
                                    PilotThemeMode.DAYLIGHT -> listOf(DaylightInkPrimary, DaylightCrimson, DaylightRuby)
                                    PilotThemeMode.TITAN -> listOf(TitanParchmentInk, TitanOliveBright, TitanParchmentTrim)
                                    PilotThemeMode.DEEP_LIQUID -> listOf(Color(0xFFFFF1F2), Color(0xFFFDA4AF), Color(0xFFFB7185))
                                }
                            )
                        ),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Right Liquid Glass Controls Toolbar
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(if (isCompactWidth) 4.dp else 6.dp)
                ) {
                    // Unified action pill keeps 48dp touch targets compact on narrow phones
                    Row(
                        modifier = Modifier.liquidGlassSurface(
                            shape = RoundedCornerShape(if (isTitan) 14.dp else 999.dp),
                            tintAlpha = 0.20f,
                            accentColor = glassAccent
                        ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val historyInteraction = remember { MutableInteractionSource() }
                        val themeInteraction = remember { MutableInteractionSource() }
                        val speakInteraction = remember { MutableInteractionSource() }

                        Box(contentAlignment = Alignment.TopEnd) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable(
                                        interactionSource = historyInteraction,
                                        indication = ripple(bounded = true, color = glassAccent),
                                        onClick = onOpenHistory
                                    )
                                    .testTag("open_history_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.History,
                                    contentDescription = stringResource(R.string.cd_open_history),
                                    tint = headerIconInk,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            if (historyCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 10.dp, end = 10.dp)
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when (themeMode) {
                                                PilotThemeMode.DAYLIGHT -> DaylightCrimson
                                                PilotThemeMode.TITAN -> TitanOlivePrimary
                                                PilotThemeMode.DEEP_LIQUID -> SkyAccent
                                            }
                                        )
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(
                                    interactionSource = themeInteraction,
                                    indication = ripple(bounded = true, color = glassAccent),
                                    onClick = onToggleTheme
                                )
                                .testTag("toggle_theme_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when (themeMode) {
                                    PilotThemeMode.DAYLIGHT -> Icons.Rounded.LightMode
                                    PilotThemeMode.TITAN -> Icons.Rounded.Shield
                                    PilotThemeMode.DEEP_LIQUID -> Icons.Rounded.DarkMode
                                },
                                contentDescription = stringResource(
                                    when (themeMode) {
                                        PilotThemeMode.DAYLIGHT -> R.string.cd_switch_to_titan
                                        PilotThemeMode.TITAN -> R.string.cd_switch_to_deep_liquid
                                        PilotThemeMode.DEEP_LIQUID -> R.string.cd_switch_to_daylight
                                    }
                                ),
                                tint = when (themeMode) {
                                    PilotThemeMode.DAYLIGHT -> DaylightCrimson
                                    PilotThemeMode.TITAN -> TitanOliveBright
                                    PilotThemeMode.DEEP_LIQUID -> Color(0xFFFDA4AF)
                                },
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(
                                    interactionSource = speakInteraction,
                                    indication = ripple(bounded = true, color = glassAccent),
                                    onClick = onToggleAutoSpeak
                                )
                                .testTag("toggle_autospeak_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (autoSpeakEnabled) {
                                    Icons.AutoMirrored.Rounded.VolumeUp
                                } else {
                                    Icons.AutoMirrored.Rounded.VolumeOff
                                },
                                contentDescription = stringResource(R.string.cd_toggle_speech),
                                tint = if (autoSpeakEnabled) {
                                    headerIconInk
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Box {
                        val pillShape = RoundedCornerShape(if (isTitan) 14.dp else 999.dp)
                        val accent = when (themeMode) {
                            PilotThemeMode.DAYLIGHT -> DaylightCrimson
                            PilotThemeMode.TITAN -> TitanOlivePrimary
                            PilotThemeMode.DEEP_LIQUID -> SkyAccent
                        }
                        Row(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .liquidGlassSurface(
                                    shape = pillShape,
                                    tintAlpha = 0.22f,
                                    accentColor = accent
                                )
                                .clickable { menuExpanded = true }
                                .padding(horizontal = if (isCompactWidth) 9.dp else 11.dp, vertical = 10.dp)
                                .testTag("language_switch_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Language,
                                contentDescription = stringResource(R.string.cd_language_selector),
                                tint = accent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = selectedLanguage.shortCode,
                                style = MaterialTheme.typography.labelLarge,
                                color = headerIconInk
                            )
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = null,
                                tint = when (themeMode) {
                                    PilotThemeMode.DAYLIGHT -> DaylightInkMuted
                                    PilotThemeMode.TITAN -> TitanParchmentMuted
                                    PilotThemeMode.DEEP_LIQUID -> Color(0xCCFFFFFF)
                                },
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            modifier = Modifier.background(
                                when (themeMode) {
                                    PilotThemeMode.DAYLIGHT -> Color.White
                                    PilotThemeMode.TITAN -> TitanCharcoalBg
                                    PilotThemeMode.DEEP_LIQUID -> DeepSlateSurface
                                }
                            )
                        ) {
                            AssistantLanguage.entries.forEach { lang ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = lang.nativeName,
                                            color = if (lang == selectedLanguage) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            },
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    },
                                    trailingIcon = if (lang == selectedLanguage) {
                                        {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    } else null,
                                    onClick = {
                                        onSelectLanguage(lang)
                                        menuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(visible = !isOnline) {
            val offlineSurface = when (themeMode) {
                PilotThemeMode.DAYLIGHT -> DaylightErrorSurface
                PilotThemeMode.TITAN -> TitanErrorSurface
                PilotThemeMode.DEEP_LIQUID -> ErrorSurface
            }
            val offlineBorder = when (themeMode) {
                PilotThemeMode.DAYLIGHT -> DaylightErrorBorder
                PilotThemeMode.TITAN -> TitanErrorBorder
                PilotThemeMode.DEEP_LIQUID -> ErrorBorder
            }
            val offlineInk = when (themeMode) {
                PilotThemeMode.DAYLIGHT -> DaylightErrorInk
                PilotThemeMode.TITAN -> TitanErrorInk
                PilotThemeMode.DEEP_LIQUID -> ErrorInk
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(if (isTitan) 10.dp else 999.dp))
                    .background(offlineSurface)
                    .border(1.dp, offlineBorder, RoundedCornerShape(if (isTitan) 10.dp else 999.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
                    .testTag("offline_header_pill"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CloudOff,
                    contentDescription = null,
                    tint = offlineInk,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = stringResource(R.string.offline_status_badge),
                    style = MaterialTheme.typography.labelSmall,
                    color = offlineInk
                )
            }
        }
    }
}

@Composable
private fun HeroOrbStage(
    mode: AssistantMode,
    isOnline: Boolean,
    language: AssistantLanguage,
    liveTranscript: String,
    micRmsDb: Float,
    handsFreeEnabled: Boolean,
    isTorchOn: Boolean,
    compactGreeting: Boolean,
    glassAccent: Color,
    onOrbClick: () -> Unit,
    onToggleHandsFree: () -> Unit,
    onToggleTorch: () -> Unit,
    onOpenAllFunctions: () -> Unit
) {
    val themeMode = LocalThemeMode.current
    val isDaylight = themeMode == PilotThemeMode.DAYLIGHT
    val isTitan = themeMode == PilotThemeMode.TITAN
    val isOffline = !isOnline || mode == AssistantMode.OFFLINE
    val greeting = remember(language) {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when (hour) {
            in 5..11 -> language.morningGreeting
            in 12..17 -> language.afternoonGreeting
            else -> language.eveningGreeting
        }
    }

    val subtext = when {
        isOffline -> language.offlineSubtext
        mode == AssistantMode.LISTENING -> liveTranscript.ifBlank { language.listeningSubtext }
        mode == AssistantMode.THINKING -> if (liveTranscript.isNotBlank()) "“$liveTranscript”\n${language.thinkingSubtext}" else language.thinkingSubtext
        mode == AssistantMode.SPEAKING -> language.speakingSubtext
        else -> if (liveTranscript.isNotBlank()) "“$liveTranscript”" else language.readySubtext
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GeminiLiquidOrb(
            mode = if (isOffline) AssistantMode.OFFLINE else mode,
            micRmsDb = micRmsDb,
            enabled = !isOffline,
            onClick = onOrbClick
        )

        if (!compactGreeting || mode != AssistantMode.IDLE) {
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = greeting,
                style = MaterialTheme.typography.headlineMedium.copy(
                    brush = Brush.horizontalGradient(
                        colors = when (themeMode) {
                            PilotThemeMode.DAYLIGHT -> listOf(DaylightInkPrimary, DaylightCrimson, DaylightRuby)
                            PilotThemeMode.TITAN -> listOf(TitanParchmentInk, TitanOliveBright, TitanParchmentTrim)
                            PilotThemeMode.DEEP_LIQUID -> listOf(Color(0xFFFFF1F2), Color(0xFFFECDD3), Color(0xFFFB7185))
                        }
                    )
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .liquidGlassSurface(
                        shape = RoundedCornerShape(if (isTitan) 14.dp else 999.dp),
                        tintAlpha = 0.16f,
                        accentColor = glassAccent
                    )
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (isOffline) {
                    Icon(
                        imageVector = Icons.Rounded.MicOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Text(
                    text = subtext,
                    style = MaterialTheme.typography.bodyMedium,
                    color = when (themeMode) {
                        PilotThemeMode.DAYLIGHT -> DaylightInkPrimary
                        PilotThemeMode.TITAN -> TitanParchmentInk
                        PilotThemeMode.DEEP_LIQUID -> Color(0xE6F8FAFC)
                    },
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Voice Controller Action Strip: Listen Anytime + All Functions + Flashlight
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val handsFreeInteraction = remember { MutableInteractionSource() }
            val functionsInteraction = remember { MutableInteractionSource() }
            val torchInteraction = remember { MutableInteractionSource() }
            val voiceToggleActive = handsFreeEnabled && !isOffline

            Row(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .liquidGlassSurface(
                        shape = RoundedCornerShape(if (isTitan) 12.dp else 999.dp),
                        tintAlpha = if (voiceToggleActive) 0.34f else 0.14f,
                        accentColor = if (voiceToggleActive) MaterialTheme.colorScheme.primary else glassAccent
                    )
                    .clickable(
                        enabled = !isOffline,
                        interactionSource = handsFreeInteraction,
                        indication = ripple(color = MaterialTheme.colorScheme.primary),
                        onClick = onToggleHandsFree
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .testTag("hands_free_toggle_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = if (isOffline) Icons.Rounded.MicOff else Icons.Rounded.Hearing,
                    contentDescription = stringResource(
                        if (isOffline) R.string.cd_mic_disabled_offline else R.string.cd_toggle_hands_free
                    ),
                    tint = when {
                        isOffline -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                        voiceToggleActive -> MaterialTheme.colorScheme.primary
                        isDaylight -> DaylightInkMuted
                        isTitan -> TitanParchmentMuted
                        else -> Color(0xCCFFE4E6)
                    },
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = when {
                        isOffline -> "Voice Paused"
                        handsFreeEnabled -> "${stringResource(R.string.hands_free_label)} On"
                        else -> stringResource(R.string.hands_free_label)
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = when {
                        isOffline -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                        voiceToggleActive -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                )
            }

            Row(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .liquidGlassSurface(
                        shape = RoundedCornerShape(999.dp),
                        tintAlpha = 0.20f,
                        accentColor = glassAccent
                    )
                    .clickable(
                        interactionSource = functionsInteraction,
                        indication = ripple(color = MaterialTheme.colorScheme.primary),
                        onClick = onOpenAllFunctions
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .testTag("open_all_functions_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Apps,
                    contentDescription = stringResource(R.string.cd_open_all_functions),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = stringResource(R.string.all_functions_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .liquidGlassSurface(
                        shape = CircleShape,
                        tintAlpha = if (isTorchOn) 0.34f else 0.16f,
                        accentColor = if (isTorchOn) MaterialTheme.colorScheme.primary else glassAccent
                    )
                    .clickable(
                        interactionSource = torchInteraction,
                        indication = ripple(bounded = true, color = MaterialTheme.colorScheme.primary),
                        onClick = onToggleTorch
                    )
                    .testTag("quick_torch_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isTorchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                    contentDescription = stringResource(
                        if (isTorchOn) R.string.flashlight_on_label else R.string.flashlight_off_label
                    ),
                    tint = if (isTorchOn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun OfflineModeGlassCard(
    onRecheck: () -> Unit
) {
    val themeMode = LocalThemeMode.current
    val isDaylight = themeMode == PilotThemeMode.DAYLIGHT
    val isTitan = themeMode == PilotThemeMode.TITAN
    val accent = when (themeMode) {
        PilotThemeMode.DAYLIGHT -> Color(0xFF475569)
        PilotThemeMode.TITAN -> TitanOlivePrimary
        PilotThemeMode.DEEP_LIQUID -> Color(0xFF94A3B8)
    }
    val retryInteraction = remember { MutableInteractionSource() }

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("offline_mode_card"),
        cornerRadius = if (isTitan) 16.dp else 26.dp,
        elevated = true,
        accentBorderColor = if (isTitan) TitanParchmentTrim else accent
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.20f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CloudOff,
                        contentDescription = null,
                        tint = when (themeMode) {
                            PilotThemeMode.DAYLIGHT -> DaylightInkPrimary
                            PilotThemeMode.TITAN -> TitanParchmentInk
                            PilotThemeMode.DEEP_LIQUID -> Color(0xFFE2E8F0)
                        },
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.offline_mode_title),
                        style = if (isTitan) TitanCardTypography.headline else MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.offline_mode_prompt),
                        style = if (isTitan) TitanCardTypography.body else MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .liquidGlassSurface(
                        shape = RoundedCornerShape(if (isTitan) 10.dp else 999.dp),
                        tintAlpha = 0.22f,
                        accentColor = accent
                    )
                    .clickable(
                        interactionSource = retryInteraction,
                        indication = ripple(color = accent),
                        onClick = onRecheck
                    )
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .testTag("retry_connection_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = stringResource(R.string.offline_mode_retry),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun ErrorGlassBanner(
    message: String,
    onDismiss: () -> Unit
) {
    val themeMode = LocalThemeMode.current
    val errorInk = when (themeMode) {
        PilotThemeMode.DAYLIGHT -> DaylightErrorInk
        PilotThemeMode.TITAN -> TitanErrorInk
        PilotThemeMode.DEEP_LIQUID -> ErrorInk
    }
    val errorSurface = when (themeMode) {
        PilotThemeMode.DAYLIGHT -> DaylightErrorSurface
        PilotThemeMode.TITAN -> TitanErrorSurface
        PilotThemeMode.DEEP_LIQUID -> ErrorSurface
    }
    val shape = RoundedCornerShape(if (themeMode == PilotThemeMode.TITAN) 14.dp else 22.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassSurface(
                shape = shape,
                tintAlpha = 0.20f,
                accentColor = errorInk
            )
            .background(errorSurface)
            .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp)
            .testTag("error_banner"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = errorInk,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        LiquidGlassDropletButton(
            onClick = onDismiss,
            size = 48.dp,
            accentColor = errorInk
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Dismiss error",
                tint = errorInk
            )
        }
    }
}
