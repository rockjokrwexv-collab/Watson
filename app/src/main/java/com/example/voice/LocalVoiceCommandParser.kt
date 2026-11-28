package com.example.voice

import com.example.model.AssistantActionType
import com.example.model.AssistantLanguage

data class LocalVoiceCommand(
    val actionType: AssistantActionType,
    val actionValue: String = "",
    val actionLabel: String = "",
    val categoryTag: String,
    val headlineValue: String,
    val detailSummary: String
)

object LocalVoiceCommandParser {

    fun parse(rawQuery: String, hasActiveTimers: Boolean): LocalVoiceCommand? {
        val q = rawQuery.trim().lowercase().replace(Regex("[^a-z0-9\\s:+-]"), " ").replace(Regex("\\s+"), " ").trim()
        if (q.isBlank()) return null

        // 1. Voice controller sleep / stop commands
        if (q in setOf(
                "stop listening", "stop voice", "cancel voice", "go to sleep",
                "sleep", "goodbye", "bye", "standby", "exit voice"
            )
        ) {
            return LocalVoiceCommand(
                actionType = AssistantActionType.STOP_LISTENING,
                categoryTag = "VOICE",
                headlineValue = "Voice Standby",
                detailSummary = "Standing by. Tap the orb whenever you need me."
            )
        }

        if (q in setOf("stop speaking", "be quiet", "quiet", "silence", "stop talking")) {
            return LocalVoiceCommand(
                actionType = AssistantActionType.STOP_SPEAKING,
                categoryTag = "VOICE",
                headlineValue = "Speech Stopped",
                detailSummary = "Audio output paused."
            )
        }

        // 2. Listen Anytime / Hands-Free mode control
        if (q.contains("hands free") ||
            q.contains("handsfree") ||
            q.contains("continuous listening") ||
            q.contains("listen anytime") ||
            q.contains("talk anytime") ||
            q.contains("always listen")
        ) {
            val turnOff = q.contains("off") || q.contains("disable") || q.contains("stop")
            return LocalVoiceCommand(
                actionType = AssistantActionType.TOGGLE_HANDS_FREE,
                actionValue = if (turnOff) "OFF" else "ON",
                categoryTag = "VOICE",
                headlineValue = if (turnOff) "Listen Anytime Off" else "Listen Anytime Active",
                detailSummary = if (turnOff) {
                    "Always-on listening is now paused. Tap the orb whenever you want to speak."
                } else {
                    "Listen Anytime enabled. Talk whenever you want."
                }
            )
        }

        // 3. Auto-speak toggle
        if (q in setOf("mute assistant", "turn off auto speak", "disable auto speak", "mute voice", "silent mode")) {
            return LocalVoiceCommand(
                actionType = AssistantActionType.TOGGLE_AUTO_SPEAK,
                actionValue = "OFF",
                categoryTag = "AUDIO",
                headlineValue = "Auto-Speak Off",
                detailSummary = "Spoken responses muted."
            )
        }
        if (q in setOf("unmute assistant", "turn on auto speak", "enable auto speak", "unmute voice", "speak answers")) {
            return LocalVoiceCommand(
                actionType = AssistantActionType.TOGGLE_AUTO_SPEAK,
                actionValue = "ON",
                categoryTag = "AUDIO",
                headlineValue = "Auto-Speak On",
                detailSummary = "Spoken responses are now enabled."
            )
        }

        // 4. Theme switching
        if (q.contains("titan") || q.contains("survey corps") || q.contains("scout regiment")) {
            return LocalVoiceCommand(
                actionType = AssistantActionType.SWITCH_THEME,
                actionValue = "TITAN",
                categoryTag = "THEME",
                headlineValue = "Titan Theme",
                detailSummary = "Switched to the Titan olive, charcoal, and aged parchment theme."
            )
        }
        if (q.contains("daylight") || q == "light mode" || q == "light theme" || q.contains("switch to light")) {
            return LocalVoiceCommand(
                actionType = AssistantActionType.SWITCH_THEME,
                actionValue = "DAYLIGHT",
                categoryTag = "THEME",
                headlineValue = "Daylight Theme",
                detailSummary = "Switched to the high-contrast Daylight liquid theme."
            )
        }
        if (q.contains("deep liquid") || q == "dark mode" || q == "dark theme" || q.contains("switch to dark")) {
            return LocalVoiceCommand(
                actionType = AssistantActionType.SWITCH_THEME,
                actionValue = "DEEP_LIQUID",
                categoryTag = "THEME",
                headlineValue = "Deep Liquid Theme",
                detailSummary = "Switched back to the Deep Liquid blood glass theme."
            )
        }
        if (q == "toggle theme" || q == "change theme" || q == "switch theme") {
            return LocalVoiceCommand(
                actionType = AssistantActionType.SWITCH_THEME,
                actionValue = "TOGGLE",
                categoryTag = "THEME",
                headlineValue = "Theme Switched",
                detailSummary = "Switched display theme."
            )
        }

        // 5. Language switching (short direct commands)
        val langMatch = matchDirectLanguage(q)
        if (langMatch != null) {
            return LocalVoiceCommand(
                actionType = AssistantActionType.SWITCH_LANGUAGE,
                actionValue = langMatch.localeTag,
                categoryTag = "LANGUAGE",
                headlineValue = langMatch.nativeName,
                detailSummary = "Switched assistant voice and responses to ${langMatch.nativeName}."
            )
        }

        // 6. Flashlight / Torch
        if (q.contains("flashlight") || q.contains("torch")) {
            val mode = when {
                q.contains("off") || q.contains("disable") -> "OFF"
                q.contains("on") || q.contains("enable") -> "ON"
                else -> "TOGGLE"
            }
            return LocalVoiceCommand(
                actionType = AssistantActionType.TORCH_CONTROL,
                actionValue = mode,
                categoryTag = "DEVICE",
                headlineValue = if (mode == "OFF") "Flashlight Off" else "Flashlight",
                detailSummary = "Updating device flashlight."
            )
        }

        // 7. Volume controls
        when {
            q in setOf("volume up", "turn up volume", "turn up the volume", "raise volume", "louder", "increase volume") ->
                return LocalVoiceCommand(
                    actionType = AssistantActionType.VOLUME_CONTROL,
                    actionValue = "UP",
                    categoryTag = "AUDIO",
                    headlineValue = "Volume Up",
                    detailSummary = "Increased media volume."
                )
            q in setOf("volume down", "turn down volume", "turn down the volume", "lower volume", "quieter", "decrease volume") ->
                return LocalVoiceCommand(
                    actionType = AssistantActionType.VOLUME_CONTROL,
                    actionValue = "DOWN",
                    categoryTag = "AUDIO",
                    headlineValue = "Volume Down",
                    detailSummary = "Lowered media volume."
                )
            q in setOf("max volume", "full volume", "maximum volume") ->
                return LocalVoiceCommand(
                    actionType = AssistantActionType.VOLUME_CONTROL,
                    actionValue = "MAX",
                    categoryTag = "AUDIO",
                    headlineValue = "Max Volume",
                    detailSummary = "Set media volume to maximum."
                )
            q in setOf("mute volume", "mute media", "mute audio") ->
                return LocalVoiceCommand(
                    actionType = AssistantActionType.VOLUME_CONTROL,
                    actionValue = "MUTE",
                    categoryTag = "AUDIO",
                    headlineValue = "Audio Muted",
                    detailSummary = "Muted media volume."
                )
        }

        // 8. Media playback controls
        when {
            q in setOf("pause music", "play music", "resume music", "pause media", "play media", "toggle music") ->
                return LocalVoiceCommand(
                    actionType = AssistantActionType.MEDIA_CONTROL,
                    actionValue = "PLAY_PAUSE",
                    categoryTag = "MEDIA",
                    headlineValue = "Media Toggled",
                    detailSummary = "Toggled media playback."
                )
            q in setOf("next song", "next track", "skip song", "skip track") ->
                return LocalVoiceCommand(
                    actionType = AssistantActionType.MEDIA_CONTROL,
                    actionValue = "NEXT",
                    categoryTag = "MEDIA",
                    headlineValue = "Next Track",
                    detailSummary = "Skipped to the next track."
                )
            q in setOf("previous song", "previous track", "last song", "go back track") ->
                return LocalVoiceCommand(
                    actionType = AssistantActionType.MEDIA_CONTROL,
                    actionValue = "PREVIOUS",
                    categoryTag = "MEDIA",
                    headlineValue = "Previous Track",
                    detailSummary = "Returned to the previous track."
                )
        }

        // 9. Active timer controls
        if (hasActiveTimers) {
            if (q in setOf("pause timer", "pause the timer", "stop timer")) {
                return LocalVoiceCommand(
                    actionType = AssistantActionType.PAUSE_TIMER,
                    categoryTag = "TIMER",
                    headlineValue = "Timer Paused",
                    detailSummary = "Paused active timer."
                )
            }
            if (q in setOf("resume timer", "resume the timer", "continue timer", "start timer")) {
                return LocalVoiceCommand(
                    actionType = AssistantActionType.RESUME_TIMER,
                    categoryTag = "TIMER",
                    headlineValue = "Timer Resumed",
                    detailSummary = "Resumed active timer."
                )
            }
            if (q in setOf("cancel timer", "cancel the timer", "clear timer", "delete timer", "cancel all timers")) {
                return LocalVoiceCommand(
                    actionType = AssistantActionType.CANCEL_TIMER,
                    categoryTag = "TIMER",
                    headlineValue = "Timer Cancelled",
                    detailSummary = "Cancelled active timer."
                )
            }
        }

        // 10. History, copy, share, replay
        when {
            q in setOf("open history", "show history", "recent spotlights", "show recent answers") ->
                return LocalVoiceCommand(
                    actionType = AssistantActionType.OPEN_HISTORY,
                    categoryTag = "HISTORY",
                    headlineValue = "History Opened",
                    detailSummary = "Opened your recent spotlight history."
                )
            q in setOf("close history", "hide history") ->
                return LocalVoiceCommand(
                    actionType = AssistantActionType.CLOSE_HISTORY,
                    categoryTag = "HISTORY",
                    headlineValue = "History Closed",
                    detailSummary = "Closed spotlight history."
                )
            q in setOf("clear history", "delete history") ->
                return LocalVoiceCommand(
                    actionType = AssistantActionType.CLEAR_HISTORY,
                    categoryTag = "HISTORY",
                    headlineValue = "History Cleared",
                    detailSummary = "Cleared all saved spotlight history."
                )
            q in setOf("copy answer", "copy response", "copy that", "copy last answer") ->
                return LocalVoiceCommand(
                    actionType = AssistantActionType.COPY_ANSWER,
                    categoryTag = "CLIPBOARD",
                    headlineValue = "Copied Answer",
                    detailSummary = "Copied the spotlight answer to your clipboard."
                )
            q in setOf("share answer", "share response", "share that") ->
                return LocalVoiceCommand(
                    actionType = AssistantActionType.SHARE_ANSWER,
                    categoryTag = "SHARE",
                    headlineValue = "Share Answer",
                    detailSummary = "Opening share options for the current answer."
                )
            q in setOf("repeat that", "say that again", "read again", "replay answer") ->
                return LocalVoiceCommand(
                    actionType = AssistantActionType.REPLAY_ANSWER,
                    categoryTag = "VOICE",
                    headlineValue = "Replaying Answer",
                    detailSummary = "Reading the last answer aloud."
                )
        }

        // 11. Settings & System apps
        when {
            q in setOf("open wifi settings", "open wi fi settings", "wifi settings", "wi fi settings") ->
                return LocalVoiceCommand(
                    actionType = AssistantActionType.OPEN_SETTINGS,
                    actionValue = "WIFI",
                    categoryTag = "SETTINGS",
                    headlineValue = "Wi-Fi Settings",
                    detailSummary = "Opening Wi-Fi settings."
                )
            q in setOf("open bluetooth settings", "bluetooth settings") ->
                return LocalVoiceCommand(
                    actionType = AssistantActionType.OPEN_SETTINGS,
                    actionValue = "BLUETOOTH",
                    categoryTag = "SETTINGS",
                    headlineValue = "Bluetooth Settings",
                    detailSummary = "Opening Bluetooth settings."
                )
            q in setOf("open display settings", "display settings") ->
                return LocalVoiceCommand(
                    actionType = AssistantActionType.OPEN_SETTINGS,
                    actionValue = "DISPLAY",
                    categoryTag = "SETTINGS",
                    headlineValue = "Display Settings",
                    detailSummary = "Opening display settings."
                )
            q in setOf("open sound settings", "sound settings") ->
                return LocalVoiceCommand(
                    actionType = AssistantActionType.OPEN_SETTINGS,
                    actionValue = "SOUND",
                    categoryTag = "SETTINGS",
                    headlineValue = "Sound Settings",
                    detailSummary = "Opening sound settings."
                )
            q in setOf("open settings", "device settings", "system settings") ->
                return LocalVoiceCommand(
                    actionType = AssistantActionType.OPEN_SETTINGS,
                    actionValue = "MAIN",
                    categoryTag = "SETTINGS",
                    headlineValue = "System Settings",
                    detailSummary = "Opening device settings."
                )
            q in setOf("open camera", "launch camera", "take a photo") ->
                return LocalVoiceCommand(
                    actionType = AssistantActionType.OPEN_APP,
                    actionValue = "CAMERA",
                    categoryTag = "APP",
                    headlineValue = "Opening Camera",
                    detailSummary = "Launching the camera."
                )
            q in setOf("open calculator", "launch calculator") ->
                return LocalVoiceCommand(
                    actionType = AssistantActionType.OPEN_APP,
                    actionValue = "CALCULATOR",
                    categoryTag = "APP",
                    headlineValue = "Opening Calculator",
                    detailSummary = "Launching calculator."
                )
            q in setOf("open calendar", "launch calendar") ->
                return LocalVoiceCommand(
                    actionType = AssistantActionType.OPEN_APP,
                    actionValue = "CALENDAR",
                    categoryTag = "APP",
                    headlineValue = "Opening Calendar",
                    detailSummary = "Launching calendar."
                )
            q in setOf("open clock", "open alarms", "show alarms") ->
                return LocalVoiceCommand(
                    actionType = AssistantActionType.OPEN_APP,
                    actionValue = "CLOCK",
                    categoryTag = "APP",
                    headlineValue = "Opening Clock",
                    detailSummary = "Opening alarms and clock."
                )
            q in setOf("open maps", "launch maps") ->
                return LocalVoiceCommand(
                    actionType = AssistantActionType.OPEN_APP,
                    actionValue = "MAPS",
                    categoryTag = "APP",
                    headlineValue = "Opening Maps",
                    detailSummary = "Launching maps."
                )
            q in setOf("open browser", "open chrome") ->
                return LocalVoiceCommand(
                    actionType = AssistantActionType.OPEN_APP,
                    actionValue = "BROWSER",
                    categoryTag = "APP",
                    headlineValue = "Opening Browser",
                    detailSummary = "Launching web browser."
                )
        }

        // 12. Web search prefix
        if (q.startsWith("search the web for ") || q.startsWith("google ")) {
            val term = rawQuery.trim()
                .removePrefix("search the web for ")
                .removePrefix("Search the web for ")
                .removePrefix("google ")
                .removePrefix("Google ")
                .trim()
            if (term.isNotBlank()) {
                return LocalVoiceCommand(
                    actionType = AssistantActionType.WEB_SEARCH,
                    actionValue = term,
                    categoryTag = "SEARCH",
                    headlineValue = term,
                    detailSummary = "Opening web search for $term."
                )
            }
        }

        // 13. Navigate prefix
        if (q.startsWith("navigate to ") || q.startsWith("directions to ")) {
            val dest = rawQuery.trim()
                .replace(Regex("^(navigate to|directions to)\\s+", RegexOption.IGNORE_CASE), "")
                .trim()
            if (dest.isNotBlank()) {
                return LocalVoiceCommand(
                    actionType = AssistantActionType.NAVIGATE_MAPS,
                    actionValue = dest,
                    categoryTag = "MAPS",
                    headlineValue = dest,
                    detailSummary = "Opening maps navigation to $dest."
                )
            }
        }

        return null
    }

    private fun matchDirectLanguage(q: String): AssistantLanguage? {
        val isSwitchCmd = q.startsWith("switch to ") ||
            q.startsWith("switch language to ") ||
            q.startsWith("speak in ") ||
            q.startsWith("change language to ")
        if (!isSwitchCmd) return null

        return when {
            q.endsWith("english") -> AssistantLanguage.ENGLISH
            q.endsWith("tamil") -> AssistantLanguage.TAMIL
            q.endsWith("spanish") -> AssistantLanguage.SPANISH
            q.endsWith("hindi") -> AssistantLanguage.HINDI
            q.endsWith("french") -> AssistantLanguage.FRENCH
            q.endsWith("japanese") -> AssistantLanguage.JAPANESE
            else -> null
        }
    }
}
