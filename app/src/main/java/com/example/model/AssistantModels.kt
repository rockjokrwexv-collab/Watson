package com.example.model

enum class SuggestionIconType {
    TIMER,
    JOKE,
    TRANSLATE,
    SPARKLE,
    CALCULATE,
    LIGHTBULB
}

data class SuggestionChipItem(
    val label: String,
    val prompt: String,
    val iconType: SuggestionIconType
)

enum class AssistantLanguage(
    val localeTag: String,
    val shortCode: String,
    val nativeName: String,
    val morningGreeting: String,
    val afternoonGreeting: String,
    val eveningGreeting: String,
    val readySubtext: String,
    val listeningSubtext: String,
    val thinkingSubtext: String,
    val speakingSubtext: String,
    val offlineSubtext: String,
    val suggestions: List<SuggestionChipItem>
) {
    ENGLISH(
        localeTag = "en-US",
        shortCode = "EN",
        nativeName = "English",
        morningGreeting = "Good morning, Pilot",
        afternoonGreeting = "Good afternoon, Pilot",
        eveningGreeting = "Good evening, Pilot",
        readySubtext = "Tap the orb or ask anything by voice or text.",
        listeningSubtext = "Listening… talk anytime",
        thinkingSubtext = "Thinking with Gemini…",
        speakingSubtext = "Speaking answer…",
        offlineSubtext = "Offline — voice input paused until online",
        suggestions = listOf(
            SuggestionChipItem(
                label = "Set a 5 minute timer",
                prompt = "Set a 5 minute timer",
                iconType = SuggestionIconType.TIMER
            ),
            SuggestionChipItem(
                label = "Tell me a joke",
                prompt = "Tell me a joke",
                iconType = SuggestionIconType.JOKE
            ),
            SuggestionChipItem(
                label = "Translate to Tamil",
                prompt = "Translate 'Have a wonderful day ahead' into Tamil with pronunciation",
                iconType = SuggestionIconType.TRANSLATE
            ),
            SuggestionChipItem(
                label = "Quick math",
                prompt = "What is an 18% tip on an $84 dinner bill and the total?",
                iconType = SuggestionIconType.CALCULATE
            ),
            SuggestionChipItem(
                label = "Focus tip",
                prompt = "Give me a crisp 3-step method to beat afternoon procrastination",
                iconType = SuggestionIconType.LIGHTBULB
            ),
            SuggestionChipItem(
                label = "Space fact",
                prompt = "Tell me one astonishing fact about neutron stars",
                iconType = SuggestionIconType.SPARKLE
            )
        )
    ),
    TAMIL(
        localeTag = "ta-IN",
        shortCode = "தமிழ்",
        nativeName = "தமிழ்",
        morningGreeting = "காலை வணக்கம், பைலட்",
        afternoonGreeting = "மதிய வணக்கம், பைலட்",
        eveningGreeting = "மாலை வணக்கம், பைலட்",
        readySubtext = "குரல் அல்லது உரை மூலம் எதையும் கேளுங்கள்.",
        listeningSubtext = "கேட்கிறேன்… பேசுங்கள்",
        thinkingSubtext = "பதில் தயாராகிறது…",
        speakingSubtext = "பதில் வாசிக்கப்படுகிறது…",
        offlineSubtext = "இணைப்பில்லை — இணையம் திரும்பும் வரை குரல் உள்ளீடு நிறுத்தப்பட்டது",
        suggestions = listOf(
            SuggestionChipItem(
                label = "5 நிமிட டைமர்",
                prompt = "5 நிமிட டைமர் அமைக்கவும்",
                iconType = SuggestionIconType.TIMER
            ),
            SuggestionChipItem(
                label = "ஒரு நகைச்சுவை சொல்",
                prompt = "ஒரு சுருக்கமான நகைச்சுவை சொல்லுங்கள்",
                iconType = SuggestionIconType.JOKE
            ),
            SuggestionChipItem(
                label = "ஆங்கில மொழிபெயர்ப்பு",
                prompt = "'இன்று ஒரு அழகான நாள்' என்பதை ஆங்கிலத்தில் மொழிபெயர்க்கவும்",
                iconType = SuggestionIconType.TRANSLATE
            ),
            SuggestionChipItem(
                label = "விரைவு கணக்கு",
                prompt = "1250 ரூபாயில் 15 சதவீதம் எவ்வளவு?",
                iconType = SuggestionIconType.CALCULATE
            )
        )
    ),
    SPANISH(
        localeTag = "es-ES",
        shortCode = "ES",
        nativeName = "Español",
        morningGreeting = "Buenos días, Piloto",
        afternoonGreeting = "Buenas tardes, Piloto",
        eveningGreeting = "Buenas noches, Piloto",
        readySubtext = "Toca el orbe o pregunta por voz o texto.",
        listeningSubtext = "Escuchando… habla ahora",
        thinkingSubtext = "Pensando con Gemini…",
        speakingSubtext = "Leyendo respuesta…",
        offlineSubtext = "Sin conexión — entrada de voz en pausa",
        suggestions = listOf(
            SuggestionChipItem(
                label = "Temporizador de 5 min",
                prompt = "Pon un temporizador de 5 minutos",
                iconType = SuggestionIconType.TIMER
            ),
            SuggestionChipItem(
                label = "Cuéntame un chiste",
                prompt = "Cuéntame un chiste corto e ingenioso",
                iconType = SuggestionIconType.JOKE
            ),
            SuggestionChipItem(
                label = "Traducir frase",
                prompt = "Traduce 'El conocimiento es poder' al inglés y japonés",
                iconType = SuggestionIconType.TRANSLATE
            ),
            SuggestionChipItem(
                label = "Cálculo rápido",
                prompt = "¿Cuánto es el 15% de propina sobre 68 euros?",
                iconType = SuggestionIconType.CALCULATE
            )
        )
    ),
    HINDI(
        localeTag = "hi-IN",
        shortCode = "हिन्दी",
        nativeName = "हिन्दी",
        morningGreeting = "सुप्रभात, पायलट",
        afternoonGreeting = "नमस्ते, पायलट",
        eveningGreeting = "शुभ संध्या, पायलट",
        readySubtext = "ऑर्ब टैप करें या आवाज़ व टेक्स्ट से पूछें।",
        listeningSubtext = "सुन रहा हूँ… बोलिए",
        thinkingSubtext = "जवाब तैयार हो रहा है…",
        speakingSubtext = "जवाब सुनाया जा रहा है…",
        offlineSubtext = "ऑफ़लाइन — नेटवर्क आने तक वॉइस इनपुट रुका है",
        suggestions = listOf(
            SuggestionChipItem(
                label = "5 मिनट का टाइमर",
                prompt = "5 मिनट का टाइमर सेट करें",
                iconType = SuggestionIconType.TIMER
            ),
            SuggestionChipItem(
                label = "एक चुटकुला सुनाओ",
                prompt = "एक मज़ेदार और छोटा चुटकुला सुनाओ",
                iconType = SuggestionIconType.JOKE
            ),
            SuggestionChipItem(
                label = "अंग्रेजी अनुवाद",
                prompt = "'आज का दिन बहुत शुभ है' का अंग्रेजी में अनुवाद करें",
                iconType = SuggestionIconType.TRANSLATE
            ),
            SuggestionChipItem(
                label = "तेज़ हिसाब",
                prompt = "1500 रुपये पर 12 प्रतिशत छूट के बाद कीमत क्या होगी?",
                iconType = SuggestionIconType.CALCULATE
            )
        )
    ),
    FRENCH(
        localeTag = "fr-FR",
        shortCode = "FR",
        nativeName = "Français",
        morningGreeting = "Bonjour, Pilote",
        afternoonGreeting = "Bon après-midi, Pilote",
        eveningGreeting = "Bonsoir, Pilote",
        readySubtext = "Touchez l’orbe ou parlez librement.",
        listeningSubtext = "À l’écoute… parlez",
        thinkingSubtext = "Réflexion en cours…",
        speakingSubtext = "Lecture vocale…",
        offlineSubtext = "Hors ligne — saisie vocale en pause",
        suggestions = listOf(
            SuggestionChipItem(
                label = "Minuteur de 5 min",
                prompt = "Lance un minuteur de 5 minutes",
                iconType = SuggestionIconType.TIMER
            ),
            SuggestionChipItem(
                label = "Raconte une blague",
                prompt = "Raconte-moi une courte blague intelligente",
                iconType = SuggestionIconType.JOKE
            ),
            SuggestionChipItem(
                label = "Calcul rapide",
                prompt = "Combien fait 20% de réduction sur 95 euros ?",
                iconType = SuggestionIconType.CALCULATE
            )
        )
    ),
    JAPANESE(
        localeTag = "ja-JP",
        shortCode = "日本語",
        nativeName = "日本語",
        morningGreeting = "おはようございます",
        afternoonGreeting = "こんにちは、パイロット",
        eveningGreeting = "こんばんは、パイロット",
        readySubtext = "オーブをタップするか、声や文字で質問してください。",
        listeningSubtext = "聴き取り中…話してください",
        thinkingSubtext = "回答を作成中…",
        speakingSubtext = "音声で回答中…",
        offlineSubtext = "オフライン — 接続回復まで音声入力を停止中",
        suggestions = listOf(
            SuggestionChipItem(
                label = "5分タイマー",
                prompt = "5分のタイマーをセットして",
                iconType = SuggestionIconType.TIMER
            ),
            SuggestionChipItem(
                label = "ジョークを言って",
                prompt = "面白い短いジョークを1つ教えて",
                iconType = SuggestionIconType.JOKE
            ),
            SuggestionChipItem(
                label = "暗算サポート",
                prompt = "3800円の15%オフはいくらですか？",
                iconType = SuggestionIconType.CALCULATE
            )
        )
    );

    companion object {
        fun fromLocaleTag(tag: String): AssistantLanguage =
            entries.firstOrNull { it.localeTag == tag } ?: ENGLISH
    }
}

enum class AssistantMode {
    IDLE,
    LISTENING,
    THINKING,
    SPEAKING,
    OFFLINE
}

enum class PilotThemeMode {
    DEEP_LIQUID,
    DAYLIGHT,
    TITAN
}

enum class AssistantActionType {
    NONE,
    SET_TIMER,
    PAUSE_TIMER,
    RESUME_TIMER,
    CANCEL_TIMER,
    SET_ALARM,
    SWITCH_THEME,
    SWITCH_LANGUAGE,
    TOGGLE_AUTO_SPEAK,
    TOGGLE_HANDS_FREE,
    OPEN_HISTORY,
    CLOSE_HISTORY,
    CLEAR_HISTORY,
    COPY_ANSWER,
    SHARE_ANSWER,
    REPLAY_ANSWER,
    STOP_SPEAKING,
    STOP_LISTENING,
    TORCH_CONTROL,
    VOLUME_CONTROL,
    MEDIA_CONTROL,
    OPEN_SETTINGS,
    OPEN_APP,
    WEB_SEARCH,
    NAVIGATE_MAPS,
    DIAL_NUMBER,
    SEND_EMAIL,
    CREATE_EVENT
}

data class SpotlightAnswer(
    val id: String,
    val userQuery: String,
    val categoryTag: String,
    val headlineValue: String,
    val detailSummary: String,
    val timerSeconds: Int = 0,
    val timerLabel: String = "",
    val actionType: AssistantActionType = AssistantActionType.NONE,
    val actionValue: String = "",
    val actionLabel: String = "",
    val timestampMillis: Long = System.currentTimeMillis()
)

data class ActiveTimer(
    val id: String,
    val label: String,
    val totalSeconds: Int,
    val remainingSeconds: Int,
    val isRunning: Boolean,
    val isFinished: Boolean = false
) {
    val progress: Float
        get() = if (totalSeconds <= 0) 0f else remainingSeconds.toFloat() / totalSeconds.toFloat()
}

data class PilotGlassUiState(
    val mode: AssistantMode = AssistantMode.IDLE,
    val themeMode: PilotThemeMode = PilotThemeMode.DEEP_LIQUID,
    val selectedLanguage: AssistantLanguage = AssistantLanguage.ENGLISH,
    val autoSpeakEnabled: Boolean = true,
    val handsFreeEnabled: Boolean = true,
    val isTorchOn: Boolean = false,
    val lastExecutedActionBadge: String? = null,
    val liveTranscript: String = "",
    val inputDraft: String = "",
    val currentSpotlight: SpotlightAnswer? = null,
    val isOnline: Boolean = true,
    val isShowingCachedOffline: Boolean = false,
    val activeTimers: List<ActiveTimer> = emptyList(),
    val history: List<SpotlightAnswer> = emptyList(),
    val errorMessage: String? = null,
    val micRmsDb: Float = 0f,
    val speechRecognitionAvailable: Boolean = true,
    val hasAudioPermission: Boolean = false
)
