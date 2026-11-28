package com.example.ui

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import android.media.AudioManager
import android.media.ToneGenerator
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.GeminiAssistantRepository
import com.example.data.AssistantPreferences
import com.example.data.NetworkMonitor
import com.example.model.ActiveTimer
import com.example.model.AssistantActionType
import com.example.model.AssistantLanguage
import com.example.model.AssistantMode
import com.example.model.PilotGlassUiState
import com.example.model.PilotThemeMode
import com.example.model.SpotlightAnswer
import com.example.voice.DeviceCommandExecutor
import com.example.voice.LocalVoiceCommandParser
import com.example.voice.VoiceController
import com.example.widget.PilotWingWidgetProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "PilotGlassViewModel"

sealed interface PilotUiEffect {
    data object OpenHistory : PilotUiEffect
    data object CloseHistory : PilotUiEffect
    data object OpenAllFunctions : PilotUiEffect
    data object CloseAllFunctions : PilotUiEffect
}

class PilotGlassViewModel(application: Application) : AndroidViewModel(application) {

    private val preferences = AssistantPreferences(application)
    private val networkMonitor = NetworkMonitor(application)
    private val aiRepository = GeminiAssistantRepository()

    private val _uiState = MutableStateFlow(
        PilotGlassUiState(
            isOnline = networkMonitor.isOnline.value,
            mode = if (networkMonitor.isOnline.value) AssistantMode.IDLE else AssistantMode.OFFLINE
        )
    )
    val uiState: StateFlow<PilotGlassUiState> = _uiState.asStateFlow()

    private val _uiEffects = MutableSharedFlow<PilotUiEffect>(extraBufferCapacity = 8)
    val uiEffects: SharedFlow<PilotUiEffect> = _uiEffects.asSharedFlow()

    private var cachedSpotlight: SpotlightAnswer? = null
    private var activeQueryJob: Job? = null
    private var tickerJob: Job? = null
    private var handsFreeRelistenJob: Job? = null
    private var suppressNextAutoListen = false
    private var isAppInForeground = true
    private var userPausedListening = false

    private val deviceExecutor = DeviceCommandExecutor(
        context = application,
        onTorchStateChanged = { enabled ->
            _uiState.update { it.copy(isTorchOn = enabled) }
        }
    )

    private val voiceController = VoiceController(
        context = application,
        mainScope = viewModelScope,
        onPartialTranscript = { partial ->
            _uiState.update { it.copy(liveTranscript = partial) }
        },
        onFinalTranscript = { finalText ->
            _uiState.update { it.copy(liveTranscript = finalText, micRmsDb = 0f) }
            submitQuery(finalText)
        },
        onRmsChanged = { rms ->
            val ambientScaled = (((rms + 2f) / 12f) * 9.6f + 0.4f).coerceIn(0.4f, 10f)
            _uiState.update { it.copy(micRmsDb = ambientScaled) }
        },
        onListeningStopped = {
            _uiState.update { state ->
                val nextMode = when {
                    !state.isOnline -> AssistantMode.OFFLINE
                    state.mode == AssistantMode.LISTENING -> AssistantMode.IDLE
                    else -> state.mode
                }
                state.copy(mode = nextMode, micRmsDb = 0f)
            }
        },
        onSpeechError = { errorMsg, isSilenceTimeout ->
            val current = _uiState.value
            val shouldKeepListening = current.isOnline &&
                isSilenceTimeout &&
                current.handsFreeEnabled &&
                !userPausedListening &&
                isAppInForeground
            _uiState.update { state ->
                val message = when {
                    !state.isOnline -> null
                    shouldKeepListening || (isSilenceTimeout && state.handsFreeEnabled) -> null
                    else -> errorMsg
                }
                state.copy(
                    errorMessage = message,
                    mode = if (state.isOnline) AssistantMode.IDLE else AssistantMode.OFFLINE,
                    micRmsDb = 0f
                )
            }
            if (shouldKeepListening) {
                scheduleHandsFreeRelisten(delayMs = 450L)
            }
        },
        onSpeakingStateChanged = { isSpeaking ->
            _uiState.update { state ->
                val nextMode = when {
                    isSpeaking -> AssistantMode.SPEAKING
                    !state.isOnline -> AssistantMode.OFFLINE
                    state.mode == AssistantMode.SPEAKING -> AssistantMode.IDLE
                    else -> state.mode
                }
                state.copy(mode = nextMode)
            }
        },
        onSpeechCompletedNaturally = {
            scheduleHandsFreeRelisten(delayMs = 650L)
        }
    )

    init {
        refreshPermissionAndSpeechStatus()
        observePreferences()
        observeConnectivity()
    }

    fun refreshPermissionAndSpeechStatus() {
        val granted = ContextCompat.checkSelfPermission(
            getApplication(),
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        _uiState.update {
            it.copy(
                hasAudioPermission = granted,
                speechRecognitionAvailable = voiceController.isSpeechRecognitionAvailable
            )
        }
    }

    private fun observePreferences() {
        viewModelScope.launch {
            preferences.selectedLanguage.collect { language ->
                voiceController.setLanguage(language)
                _uiState.update { it.copy(selectedLanguage = language) }
            }
        }
        viewModelScope.launch {
            preferences.autoSpeakEnabled.collect { autoSpeak ->
                _uiState.update { it.copy(autoSpeakEnabled = autoSpeak) }
            }
        }
        viewModelScope.launch {
            preferences.handsFreeEnabled.collect { handsFree ->
                _uiState.update { it.copy(handsFreeEnabled = handsFree) }
                if (!handsFree) {
                    handsFreeRelistenJob?.cancel()
                }
            }
        }
        viewModelScope.launch {
            preferences.themeMode.collect { mode ->
                _uiState.update { it.copy(themeMode = mode) }
            }
        }
        viewModelScope.launch {
            preferences.hasNetwork.collect { hasNetwork ->
                applyNetworkStateFromDataStore(hasNetwork)
            }
        }
        viewModelScope.launch {
            preferences.cachedLastSpotlight.collect { cached ->
                cachedSpotlight = cached
                if (!_uiState.value.isOnline && _uiState.value.currentSpotlight == null && cached != null) {
                    _uiState.update { state ->
                        state.copy(
                            currentSpotlight = cached,
                            isShowingCachedOffline = true
                        )
                    }
                }
            }
        }
        viewModelScope.launch {
            preferences.recentInteractions.collect { storedHistory ->
                _uiState.update { state ->
                    state.copy(history = storedHistory)
                }
            }
        }
    }

    private fun observeConnectivity() {
        viewModelScope.launch {
            networkMonitor.isOnline.collect { online ->
                preferences.setHasNetwork(online)
            }
        }
    }

    private fun applyNetworkStateFromDataStore(online: Boolean) {
        val wasOffline = !_uiState.value.isOnline || _uiState.value.mode == AssistantMode.OFFLINE
        PilotWingWidgetProvider.updateAllWidgets(getApplication(), online)
        if (!online) {
            handsFreeRelistenJob?.cancel()
            activeQueryJob?.cancel()
            if (_uiState.value.mode == AssistantMode.LISTENING) {
                suppressNextAutoListen = true
                voiceController.stopListening()
            }
            _uiState.update { state ->
                val shouldDisplayCached = state.currentSpotlight == null && cachedSpotlight != null
                state.copy(
                    isOnline = false,
                    mode = AssistantMode.OFFLINE,
                    micRmsDb = 0f,
                    liveTranscript = "",
                    errorMessage = null,
                    currentSpotlight = if (shouldDisplayCached) cachedSpotlight else state.currentSpotlight,
                    isShowingCachedOffline = if (shouldDisplayCached) true else state.isShowingCachedOffline
                )
            }
        } else {
            _uiState.update { state ->
                state.copy(
                    isOnline = true,
                    mode = if (state.mode == AssistantMode.OFFLINE) AssistantMode.IDLE else state.mode,
                    errorMessage = null
                )
            }
            if (wasOffline) {
                val latest = _uiState.value
                if (latest.handsFreeEnabled &&
                    !userPausedListening &&
                    isAppInForeground &&
                    latest.hasAudioPermission &&
                    latest.speechRecognitionAvailable &&
                    latest.mode == AssistantMode.IDLE
                ) {
                    suppressNextAutoListen = false
                    scheduleHandsFreeRelisten(delayMs = 450L)
                }
            }
        }
    }

    fun recheckConnectivity() {
        val onlineNow = networkMonitor.checkCurrentlyOnline()
        viewModelScope.launch {
            preferences.setHasNetwork(onlineNow)
        }
        applyNetworkStateFromDataStore(onlineNow)
    }

    fun onPermissionResult(granted: Boolean) {
        _uiState.update { it.copy(hasAudioPermission = granted) }
        if (granted) {
            userPausedListening = false
            if (isAppInForeground && _uiState.value.isOnline && _uiState.value.mode != AssistantMode.OFFLINE) {
                startVoiceListening()
            }
        } else {
            viewModelScope.launch { preferences.setHandsFreeEnabled(false) }
            _uiState.update {
                it.copy(errorMessage = "Microphone permission denied. You can still type prompts or use touch controls.")
            }
        }
    }

    fun onAppLifecycleChanged(inForeground: Boolean) {
        isAppInForeground = inForeground
        if (!inForeground) {
            handsFreeRelistenJob?.cancel()
            if (_uiState.value.mode == AssistantMode.LISTENING) {
                suppressNextAutoListen = true
                voiceController.stopListening()
            }
        } else {
            refreshPermissionAndSpeechStatus()
            val onlineNow = networkMonitor.checkCurrentlyOnline()
            viewModelScope.launch { preferences.setHasNetwork(onlineNow) }
            val latest = _uiState.value
            if (onlineNow &&
                latest.isOnline &&
                latest.handsFreeEnabled &&
                !userPausedListening &&
                latest.hasAudioPermission &&
                latest.speechRecognitionAvailable &&
                latest.mode == AssistantMode.IDLE
            ) {
                suppressNextAutoListen = false
                scheduleHandsFreeRelisten(delayMs = 350L)
            }
        }
    }

    fun ensureListeningAnytime(requestPermission: () -> Unit) {
        refreshPermissionAndSpeechStatus()
        val latest = _uiState.value
        if (!latest.isOnline || latest.mode == AssistantMode.OFFLINE) return
        if (!latest.handsFreeEnabled || userPausedListening || !isAppInForeground) return
        if (!latest.hasAudioPermission) {
            requestPermission()
        } else if (latest.speechRecognitionAvailable && latest.mode == AssistantMode.IDLE) {
            startVoiceListening()
        }
    }

    fun onOrbClicked(requestPermission: () -> Unit) {
        if (!_uiState.value.isOnline || _uiState.value.mode == AssistantMode.OFFLINE) {
            return
        }
        handsFreeRelistenJob?.cancel()
        when (_uiState.value.mode) {
            AssistantMode.LISTENING -> {
                userPausedListening = true
                suppressNextAutoListen = true
                voiceController.stopListening()
            }
            AssistantMode.SPEAKING -> {
                suppressNextAutoListen = true
                voiceController.stopSpeaking()
            }
            AssistantMode.THINKING -> {
                suppressNextAutoListen = true
                activeQueryJob?.cancel()
                _uiState.update { it.copy(mode = AssistantMode.IDLE) }
            }
            AssistantMode.IDLE -> {
                userPausedListening = false
                suppressNextAutoListen = false
                refreshPermissionAndSpeechStatus()
                if (!_uiState.value.hasAudioPermission) {
                    requestPermission()
                } else {
                    startVoiceListening()
                }
            }
            AssistantMode.OFFLINE -> Unit
        }
    }

    private fun startVoiceListening() {
        val current = _uiState.value
        if (!current.isOnline || current.mode == AssistantMode.OFFLINE) return
        handsFreeRelistenJob?.cancel()
        suppressNextAutoListen = false
        _uiState.update {
            it.copy(
                mode = AssistantMode.LISTENING,
                liveTranscript = "",
                errorMessage = null
            )
        }
        voiceController.startListening(_uiState.value.selectedLanguage)
    }

    private fun scheduleHandsFreeRelisten(delayMs: Long) {
        if (suppressNextAutoListen) {
            suppressNextAutoListen = false
            return
        }
        val state = _uiState.value
        if (!state.isOnline ||
            state.mode == AssistantMode.OFFLINE ||
            !state.handsFreeEnabled ||
            userPausedListening ||
            !isAppInForeground ||
            !state.hasAudioPermission ||
            !state.speechRecognitionAvailable
        ) {
            return
        }
        handsFreeRelistenJob?.cancel()
        handsFreeRelistenJob = viewModelScope.launch {
            delay(delayMs)
            val latest = _uiState.value
            if (latest.isOnline &&
                latest.handsFreeEnabled &&
                !userPausedListening &&
                isAppInForeground &&
                latest.mode == AssistantMode.IDLE &&
                latest.hasAudioPermission
            ) {
                startVoiceListening()
            }
        }
    }

    fun updateInputDraft(text: String) {
        _uiState.update { it.copy(inputDraft = text) }
    }

    fun submitDraft() {
        val prompt = _uiState.value.inputDraft.trim()
        if (prompt.isBlank()) return
        _uiState.update { it.copy(inputDraft = "") }
        submitQuery(prompt)
    }

    fun submitQuery(rawQuery: String) {
        val query = rawQuery.trim()
        if (query.isBlank()) return

        handsFreeRelistenJob?.cancel()
        userPausedListening = false
        suppressNextAutoListen = false
        if (_uiState.value.mode == AssistantMode.LISTENING) {
            voiceController.stopListening()
        }
        voiceController.stopSpeaking()
        activeQueryJob?.cancel()

        // Fast-path: instant on-device voice controller commands (works both online & offline)
        val localCmd = LocalVoiceCommandParser.parse(
            rawQuery = query,
            hasActiveTimers = _uiState.value.activeTimers.isNotEmpty()
        )
        if (localCmd != null) {
            val answer = SpotlightAnswer(
                id = UUID.randomUUID().toString(),
                userQuery = query,
                categoryTag = localCmd.categoryTag,
                headlineValue = localCmd.headlineValue,
                detailSummary = localCmd.detailSummary,
                actionType = localCmd.actionType,
                actionValue = localCmd.actionValue,
                actionLabel = localCmd.actionLabel
            )
            applyAnswerAndExecuteAction(answer, persistToCache = false)
            return
        }

        val onlineNow = networkMonitor.checkCurrentlyOnline()
        if (!onlineNow) {
            viewModelScope.launch { preferences.setHasNetwork(false) }
            PilotWingWidgetProvider.updateAllWidgets(getApplication(), false)
            val cached = cachedSpotlight
            _uiState.update { state ->
                state.copy(
                    mode = AssistantMode.OFFLINE,
                    isOnline = false,
                    currentSpotlight = cached ?: state.currentSpotlight,
                    isShowingCachedOffline = cached != null,
                    errorMessage = if (cached != null) {
                        "No internet connection — showing your last cached response (local device commands still work)."
                    } else {
                        "No internet connection. Local commands (flashlight, volume, timers, theme, settings) still work offline."
                    }
                )
            }
            return
        }

        activeQueryJob = viewModelScope.launch {
            val language = _uiState.value.selectedLanguage
            val historySnapshot = _uiState.value.history

            _uiState.update {
                it.copy(
                    mode = AssistantMode.THINKING,
                    isOnline = true,
                    liveTranscript = query,
                    errorMessage = null
                )
            }

            try {
                val answer = aiRepository.askAssistant(
                    query = query,
                    language = language,
                    recentHistory = historySnapshot
                )
                applyAnswerAndExecuteAction(answer, persistToCache = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Assistant query failed", e)
                val isStillOnline = networkMonitor.checkCurrentlyOnline()
                if (!isStillOnline) {
                    viewModelScope.launch { preferences.setHasNetwork(false) }
                    PilotWingWidgetProvider.updateAllWidgets(getApplication(), false)
                }
                val cached = cachedSpotlight
                if (!isStillOnline && cached != null) {
                    _uiState.update {
                        it.copy(
                            mode = AssistantMode.OFFLINE,
                            isOnline = false,
                            currentSpotlight = cached,
                            isShowingCachedOffline = true,
                            errorMessage = "Connection lost — showing your last cached response."
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            mode = if (isStillOnline) AssistantMode.IDLE else AssistantMode.OFFLINE,
                            isOnline = isStillOnline,
                            errorMessage = e.localizedMessage ?: "Failed to get response from Gemini."
                        )
                    }
                }
            }
        }
    }

    private fun applyAnswerAndExecuteAction(answer: SpotlightAnswer, persistToCache: Boolean) {
        if (persistToCache) {
            cachedSpotlight = answer
            viewModelScope.launch {
                preferences.saveLastSpotlight(answer)
            }
        }

        val newTimers = if (answer.timerSeconds > 0) {
            val timer = ActiveTimer(
                id = UUID.randomUUID().toString(),
                label = answer.timerLabel.ifBlank { "Timer" },
                totalSeconds = answer.timerSeconds,
                remainingSeconds = answer.timerSeconds,
                isRunning = true
            )
            listOf(timer) + _uiState.value.activeTimers
        } else {
            _uiState.value.activeTimers
        }

        if (answer.timerSeconds > 0) {
            ensureTickerRunning()
        }

        val actionFeedback = executeStructuredAction(
            type = answer.actionType,
            value = answer.actionValue,
            label = answer.actionLabel
        )

        val finalAnswer = if (!actionFeedback.feedbackMessage.isNullOrBlank() && answer.actionType != AssistantActionType.NONE) {
            if (persistToCache) answer else answer.copy(detailSummary = actionFeedback.feedbackMessage)
        } else {
            answer
        }

        val stopAllSpeech = answer.actionType == AssistantActionType.STOP_SPEAKING ||
            answer.actionType == AssistantActionType.STOP_LISTENING

        val updatedHistory = if (answer.actionType == AssistantActionType.CLEAR_HISTORY) {
            emptyList()
        } else {
            (listOf(finalAnswer) + _uiState.value.history).take(20)
        }
        viewModelScope.launch {
            if (answer.actionType == AssistantActionType.CLEAR_HISTORY) {
                preferences.clearRecentInteractions()
            } else {
                preferences.saveRecentInteractions(updatedHistory)
            }
        }

        _uiState.update { state ->
            state.copy(
                mode = if (state.isOnline) AssistantMode.IDLE else AssistantMode.OFFLINE,
                currentSpotlight = finalAnswer,
                isShowingCachedOffline = false,
                lastExecutedActionBadge = actionFeedback.badgeLabel,
                activeTimers = if (answer.actionType == AssistantActionType.CLEAR_HISTORY ||
                    answer.actionType == AssistantActionType.PAUSE_TIMER ||
                    answer.actionType == AssistantActionType.RESUME_TIMER ||
                    answer.actionType == AssistantActionType.CANCEL_TIMER
                ) {
                    state.activeTimers
                } else {
                    newTimers
                },
                history = updatedHistory,
                errorMessage = if (actionFeedback.isError) actionFeedback.feedbackMessage else null
            )
        }

        val spokeSuccessfully = if (!stopAllSpeech && _uiState.value.autoSpeakEnabled) {
            voiceController.speak(finalAnswer.detailSummary)
        } else {
            false
        }
        if (!stopAllSpeech && !spokeSuccessfully && _uiState.value.handsFreeEnabled && _uiState.value.isOnline) {
            scheduleHandsFreeRelisten(delayMs = 1_000L)
        }
    }

    private data class ActionExecutionFeedback(
        val badgeLabel: String? = null,
        val feedbackMessage: String? = null,
        val isError: Boolean = false
    )

    private fun executeStructuredAction(
        type: AssistantActionType,
        value: String,
        label: String
    ): ActionExecutionFeedback {
        return when (type) {
            AssistantActionType.NONE -> ActionExecutionFeedback()
            AssistantActionType.SET_TIMER -> ActionExecutionFeedback(
                badgeLabel = "Timer Set"
            )
            AssistantActionType.PAUSE_TIMER -> {
                _uiState.update { state ->
                    state.copy(
                        activeTimers = state.activeTimers.map {
                            if (!it.isFinished) it.copy(isRunning = false) else it
                        }
                    )
                }
                ActionExecutionFeedback(badgeLabel = "Timer Paused", feedbackMessage = "Paused active timer.")
            }
            AssistantActionType.RESUME_TIMER -> {
                _uiState.update { state ->
                    state.copy(
                        activeTimers = state.activeTimers.map {
                            if (!it.isFinished) it.copy(isRunning = true) else it
                        }
                    )
                }
                ensureTickerRunning()
                ActionExecutionFeedback(badgeLabel = "Timer Resumed", feedbackMessage = "Resumed active timer.")
            }
            AssistantActionType.CANCEL_TIMER -> {
                _uiState.update { it.copy(activeTimers = emptyList()) }
                ActionExecutionFeedback(badgeLabel = "Timers Cancelled", feedbackMessage = "Cancelled active timers.")
            }
            AssistantActionType.SWITCH_THEME -> {
                val target = when (value.uppercase()) {
                    "DAYLIGHT" -> PilotThemeMode.DAYLIGHT
                    "TITAN" -> PilotThemeMode.TITAN
                    "DEEP_LIQUID" -> PilotThemeMode.DEEP_LIQUID
                    else -> when (_uiState.value.themeMode) {
                        PilotThemeMode.DEEP_LIQUID -> PilotThemeMode.DAYLIGHT
                        PilotThemeMode.DAYLIGHT -> PilotThemeMode.TITAN
                        PilotThemeMode.TITAN -> PilotThemeMode.DEEP_LIQUID
                    }
                }
                _uiState.update { it.copy(themeMode = target) }
                viewModelScope.launch { preferences.setThemeMode(target) }
                val badge = when (target) {
                    PilotThemeMode.DAYLIGHT -> "Daylight Theme"
                    PilotThemeMode.TITAN -> "Titan Theme"
                    PilotThemeMode.DEEP_LIQUID -> "Deep Liquid"
                }
                ActionExecutionFeedback(badgeLabel = badge)
            }
            AssistantActionType.SWITCH_LANGUAGE -> {
                val lang = AssistantLanguage.fromLocaleTag(value)
                selectLanguage(lang)
                ActionExecutionFeedback(badgeLabel = lang.nativeName)
            }
            AssistantActionType.TOGGLE_AUTO_SPEAK -> {
                val target = when (value.uppercase()) {
                    "ON" -> true
                    "OFF" -> false
                    else -> !_uiState.value.autoSpeakEnabled
                }
                if (!target) voiceController.stopSpeaking()
                viewModelScope.launch { preferences.setAutoSpeak(target) }
                ActionExecutionFeedback(badgeLabel = if (target) "Voice On" else "Voice Muted")
            }
            AssistantActionType.TOGGLE_HANDS_FREE -> {
                val target = when (value.uppercase()) {
                    "ON" -> true
                    "OFF" -> false
                    else -> !_uiState.value.handsFreeEnabled
                }
                if (target) {
                    userPausedListening = false
                    suppressNextAutoListen = false
                } else {
                    userPausedListening = true
                    suppressNextAutoListen = true
                    handsFreeRelistenJob?.cancel()
                }
                viewModelScope.launch { preferences.setHandsFreeEnabled(target) }
                ActionExecutionFeedback(badgeLabel = if (target) "Listen Anytime" else "Listen Off")
            }
            AssistantActionType.OPEN_HISTORY -> {
                _uiEffects.tryEmit(PilotUiEffect.OpenHistory)
                ActionExecutionFeedback(badgeLabel = "History Opened")
            }
            AssistantActionType.CLOSE_HISTORY -> {
                _uiEffects.tryEmit(PilotUiEffect.CloseHistory)
                ActionExecutionFeedback(badgeLabel = "History Closed")
            }
            AssistantActionType.CLEAR_HISTORY -> {
                clearHistory()
                ActionExecutionFeedback(badgeLabel = "History Cleared")
            }
            AssistantActionType.COPY_ANSWER -> {
                val current = _uiState.value.currentSpotlight
                if (current != null) {
                    val res = deviceExecutor.copyText(current.headlineValue, "${current.headlineValue}\n${current.detailSummary}")
                    ActionExecutionFeedback(res.badgeLabel, res.feedbackMessage, res.isError)
                } else {
                    ActionExecutionFeedback(feedbackMessage = "No answer available to copy.", isError = true)
                }
            }
            AssistantActionType.SHARE_ANSWER -> {
                val current = _uiState.value.currentSpotlight
                if (current != null) {
                    val res = deviceExecutor.shareText(current.headlineValue, "${current.headlineValue}\n\n${current.detailSummary}")
                    ActionExecutionFeedback(res.badgeLabel, res.feedbackMessage, res.isError)
                } else {
                    ActionExecutionFeedback(feedbackMessage = "No answer available to share.", isError = true)
                }
            }
            AssistantActionType.REPLAY_ANSWER -> {
                val current = _uiState.value.currentSpotlight
                if (current != null) {
                    voiceController.speak(current.detailSummary)
                    ActionExecutionFeedback(badgeLabel = "Replaying")
                } else {
                    ActionExecutionFeedback(feedbackMessage = "No previous answer to replay.", isError = true)
                }
            }
            AssistantActionType.STOP_SPEAKING -> {
                suppressNextAutoListen = true
                voiceController.stopSpeaking()
                ActionExecutionFeedback(badgeLabel = "Muted")
            }
            AssistantActionType.STOP_LISTENING -> {
                userPausedListening = true
                suppressNextAutoListen = true
                handsFreeRelistenJob?.cancel()
                voiceController.stopListening()
                viewModelScope.launch { preferences.setHandsFreeEnabled(false) }
                ActionExecutionFeedback(badgeLabel = "Standby")
            }
            else -> {
                val res = deviceExecutor.executeAction(type, value, label)
                ActionExecutionFeedback(
                    badgeLabel = res.badgeLabel,
                    feedbackMessage = res.feedbackMessage,
                    isError = res.isError
                )
            }
        }
    }

    // Direct function controls for the All Functions Hub
    fun toggleHandsFree(requestPermission: () -> Unit) {
        val next = !_uiState.value.handsFreeEnabled
        if (next) {
            userPausedListening = false
            suppressNextAutoListen = false
            refreshPermissionAndSpeechStatus()
            if (!_uiState.value.hasAudioPermission) {
                requestPermission()
                return
            }
            viewModelScope.launch { preferences.setHandsFreeEnabled(true) }
            if (_uiState.value.isOnline && _uiState.value.mode == AssistantMode.IDLE) {
                startVoiceListening()
            }
        } else {
            userPausedListening = true
            suppressNextAutoListen = true
            handsFreeRelistenJob?.cancel()
            if (_uiState.value.mode == AssistantMode.LISTENING) {
                voiceController.stopListening()
            }
            viewModelScope.launch { preferences.setHandsFreeEnabled(false) }
        }
    }

    fun toggleTorch() {
        val res = deviceExecutor.setTorch("TOGGLE")
        _uiState.update {
            it.copy(
                lastExecutedActionBadge = res.badgeLabel ?: it.lastExecutedActionBadge,
                errorMessage = if (res.isError) res.feedbackMessage else null
            )
        }
    }

    fun adjustVolume(command: String) {
        val res = deviceExecutor.controlVolume(command)
        _uiState.update {
            it.copy(
                lastExecutedActionBadge = res.badgeLabel ?: it.lastExecutedActionBadge,
                errorMessage = if (res.isError) res.feedbackMessage else null
            )
        }
    }

    fun controlMedia(command: String) {
        val res = deviceExecutor.controlMedia(command)
        _uiState.update {
            it.copy(
                lastExecutedActionBadge = res.badgeLabel ?: it.lastExecutedActionBadge,
                errorMessage = if (res.isError) res.feedbackMessage else null
            )
        }
    }

    fun openDeviceSettings(target: String) {
        val res = deviceExecutor.openSettings(target)
        _uiState.update {
            it.copy(
                lastExecutedActionBadge = res.badgeLabel ?: it.lastExecutedActionBadge,
                errorMessage = if (res.isError) res.feedbackMessage else null
            )
        }
    }

    fun openDeviceApp(target: String) {
        val res = deviceExecutor.openApp(target)
        _uiState.update {
            it.copy(
                lastExecutedActionBadge = res.badgeLabel ?: it.lastExecutedActionBadge,
                errorMessage = if (res.isError) res.feedbackMessage else null
            )
        }
    }

    fun startQuickTimer(seconds: Int, label: String) {
        val timer = ActiveTimer(
            id = UUID.randomUUID().toString(),
            label = label,
            totalSeconds = seconds,
            remainingSeconds = seconds,
            isRunning = true
        )
        _uiState.update { state ->
            state.copy(
                activeTimers = listOf(timer) + state.activeTimers,
                lastExecutedActionBadge = "$label Timer"
            )
        }
        ensureTickerRunning()
    }

    fun launchQuickAlarm(time24: String, label: String) {
        val res = deviceExecutor.setSystemAlarm(time24, label)
        _uiState.update {
            it.copy(
                lastExecutedActionBadge = res.badgeLabel ?: it.lastExecutedActionBadge,
                errorMessage = if (res.isError) res.feedbackMessage else null
            )
        }
    }

    fun shareCurrentSpotlight() {
        val current = _uiState.value.currentSpotlight ?: return
        val res = deviceExecutor.shareText(
            current.headlineValue,
            "${current.headlineValue}\n\n${current.detailSummary}"
        )
        if (res.isError) {
            _uiState.update { it.copy(errorMessage = res.feedbackMessage) }
        }
    }

    fun replaySpotlightSpeech(answer: SpotlightAnswer) {
        if (_uiState.value.mode == AssistantMode.SPEAKING) {
            suppressNextAutoListen = true
            voiceController.stopSpeaking()
        } else {
            handsFreeRelistenJob?.cancel()
            if (_uiState.value.mode == AssistantMode.LISTENING) {
                voiceController.stopListening()
            }
            suppressNextAutoListen = !_uiState.value.handsFreeEnabled || userPausedListening
            val started = voiceController.speak(answer.detailSummary)
            if (!started && _uiState.value.handsFreeEnabled && !userPausedListening) {
                scheduleHandsFreeRelisten(delayMs = 700L)
            }
        }
    }

    fun selectLanguage(language: AssistantLanguage) {
        viewModelScope.launch {
            preferences.setLanguage(language)
        }
    }

    fun toggleAutoSpeak() {
        val next = !_uiState.value.autoSpeakEnabled
        if (!next) {
            suppressNextAutoListen = true
            voiceController.stopSpeaking()
        }
        viewModelScope.launch {
            preferences.setAutoSpeak(next)
        }
    }

    fun toggleThemeMode() {
        val next = when (_uiState.value.themeMode) {
            PilotThemeMode.DEEP_LIQUID -> PilotThemeMode.DAYLIGHT
            PilotThemeMode.DAYLIGHT -> PilotThemeMode.TITAN
            PilotThemeMode.TITAN -> PilotThemeMode.DEEP_LIQUID
        }
        _uiState.update { it.copy(themeMode = next) }
        viewModelScope.launch {
            preferences.setThemeMode(next)
        }
    }

    fun toggleTimerRunning(timerId: String) {
        _uiState.update { state ->
            val updated = state.activeTimers.map { timer ->
                if (timer.id == timerId && !timer.isFinished) {
                    timer.copy(isRunning = !timer.isRunning)
                } else {
                    timer
                }
            }
            state.copy(activeTimers = updated)
        }
        ensureTickerRunning()
    }

    fun cancelTimer(timerId: String) {
        _uiState.update { state ->
            state.copy(activeTimers = state.activeTimers.filterNot { it.id == timerId })
        }
    }

    private fun ensureTickerRunning() {
        if (tickerJob?.isActive == true) return
        tickerJob = viewModelScope.launch {
            while (isActive) {
                delay(1_000L)
                val current = _uiState.value.activeTimers
                if (current.none { it.isRunning && !it.isFinished }) {
                    break
                }
                var finishedLabel: String? = null
                val updated = current.map { timer ->
                    if (timer.isRunning && !timer.isFinished) {
                        val nextRemaining = (timer.remainingSeconds - 1).coerceAtLeast(0)
                        if (nextRemaining == 0) {
                            finishedLabel = timer.label
                            timer.copy(remainingSeconds = 0, isRunning = false, isFinished = true)
                        } else {
                            timer.copy(remainingSeconds = nextRemaining)
                        }
                    } else {
                        timer
                    }
                }
                _uiState.update { it.copy(activeTimers = updated) }
                finishedLabel?.let { label ->
                    playTimerCompletionAlert(label)
                }
            }
        }
    }

    private fun playTimerCompletionAlert(label: String) {
        try {
            val toneGen = ToneGenerator(AudioManager.STREAM_ALARM, 80)
            toneGen.startTone(ToneGenerator.TONE_PROP_BEEP2, 450)
            viewModelScope.launch {
                delay(600L)
                runCatching { toneGen.release() }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Unable to play timer tone", e)
        }
        if (_uiState.value.autoSpeakEnabled) {
            if (_uiState.value.mode == AssistantMode.LISTENING) {
                voiceController.stopListening()
            }
            suppressNextAutoListen = !_uiState.value.handsFreeEnabled || userPausedListening
            val started = voiceController.speak("$label timer finished.")
            if (!started && _uiState.value.handsFreeEnabled && !userPausedListening) {
                scheduleHandsFreeRelisten(delayMs = 700L)
            }
        }
    }

    fun clearHistory() {
        cachedSpotlight = null
        viewModelScope.launch {
            preferences.clearCachedSpotlight()
            preferences.clearRecentInteractions()
        }
        _uiState.update {
            it.copy(
                history = emptyList(),
                currentSpotlight = null,
                isShowingCachedOffline = false
            )
        }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    override fun onCleared() {
        super.onCleared()
        activeQueryJob?.cancel()
        tickerJob?.cancel()
        handsFreeRelistenJob?.cancel()
        networkMonitor.release()
        deviceExecutor.release()
        voiceController.release()
    }
}
