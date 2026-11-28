package com.example.ai

import android.util.Log
import com.example.model.AssistantActionType
import com.example.model.AssistantLanguage
import com.example.model.SpotlightAnswer
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.UUID

private const val TAG = "GeminiAssistantRepo"

class GeminiAssistantRepository {

    private val spotlightSchema = Schema.obj(
        properties = mapOf(
            "categoryTag" to Schema.string(
                description = "Short 1 to 2 word uppercase category badge such as SPOTLIGHT, TIMER, ALARM, DEVICE, VOICE, TRANSLATION, MATH, FACT, SUMMARY, MAPS, SEARCH"
            ),
            "headlineValue" to Schema.string(
                description = "Punchy headline answer (1 to 7 words) suitable for a prominent spotlight display"
            ),
            "detailSummary" to Schema.string(
                description = "Clear, friendly, conversational response in 1 to 3 sentences suitable for reading and speaking aloud"
            ),
            "timerSeconds" to Schema.integer(
                description = "Total countdown duration in seconds if the user requests a countdown timer, otherwise 0"
            ),
            "timerLabel" to Schema.string(
                description = "Short timer label (e.g. 'Tea Brew', 'Focus') when timerSeconds > 0, otherwise empty string"
            ),
            "actionType" to Schema.enumeration(
                values = AssistantActionType.entries.map { it.name },
                description = "Structured app or Android device action to execute immediately, or NONE for pure Q&A."
            ),
            "actionValue" to Schema.string(
                description = "Parameter for actionType: 'DAYLIGHT'|'DEEP_LIQUID'|'TITAN'|'TOGGLE' for SWITCH_THEME; locale tag ('en-US','ta-IN','es-ES','hi-IN','fr-FR','ja-JP') for SWITCH_LANGUAGE; 'ON'|'OFF'|'TOGGLE' for TORCH_CONTROL, TOGGLE_AUTO_SPEAK, TOGGLE_HANDS_FREE; 'UP'|'DOWN'|'MUTE'|'UNMUTE'|'MAX' for VOLUME_CONTROL; 'PLAY_PAUSE'|'NEXT'|'PREVIOUS'|'STOP' for MEDIA_CONTROL; 'HH:mm' 24h time for SET_ALARM; 'WIFI'|'BLUETOOTH'|'DISPLAY'|'SOUND'|'MAIN' for OPEN_SETTINGS; 'CAMERA'|'CALCULATOR'|'CALENDAR'|'CLOCK'|'MAPS'|'BROWSER'|'EMAIL'|'MUSIC' for OPEN_APP; query for WEB_SEARCH; place for NAVIGATE_MAPS; digits for DIAL_NUMBER; 'recipient|subject|body' for SEND_EMAIL; 'title|location' for CREATE_EVENT; otherwise empty string."
            ),
            "actionLabel" to Schema.string(
                description = "Short human-readable label for the action (e.g. 'Alarm 07:30', 'Flashlight On'), or empty string."
            )
        )
    )

    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                temperature = 0.55f
                responseMimeType = "application/json"
                responseSchema = spotlightSchema
            },
            systemInstruction = content {
                text(
                    "You are Pilot Glass, a crisp, futuristic, full-function voice controller and AI assistant inside a liquid-glass Android interface. " +
                        "Always respond in the user's requested target language (unless the user explicitly asks to switch language, in which case confirm in the new language and emit SWITCH_LANGUAGE). " +
                        "Keep headlineValue punchy and scannable, and detailSummary natural for spoken Text-to-Speech without markdown bullets, asterisks, or emojis. " +
                        "You can execute real in-app and Android device actions by setting actionType, actionValue, and actionLabel: " +
                        "- Countdown timers: set timerSeconds (>0), timerLabel, and actionType = SET_TIMER. " +
                        "- Pause/resume/cancel timers: PAUSE_TIMER, RESUME_TIMER, CANCEL_TIMER. " +
                        "- Set alarm: actionType = SET_ALARM, actionValue = 'HH:mm' (24-hour), actionLabel = alarm note. " +
                        "- Theme: SWITCH_THEME with 'DAYLIGHT', 'DEEP_LIQUID', 'TITAN', or 'TOGGLE'. " +
                        "- Language: SWITCH_LANGUAGE with 'en-US', 'ta-IN', 'es-ES', 'hi-IN', 'fr-FR', or 'ja-JP'. " +
                        "- Audio/Hands-free: TOGGLE_AUTO_SPEAK ('ON'/'OFF'/'TOGGLE'), TOGGLE_HANDS_FREE ('ON'/'OFF'/'TOGGLE'), STOP_SPEAKING, STOP_LISTENING. " +
                        "- History/Clipboard/Share: OPEN_HISTORY, CLOSE_HISTORY, CLEAR_HISTORY, COPY_ANSWER, SHARE_ANSWER, REPLAY_ANSWER. " +
                        "- Hardware/Media: TORCH_CONTROL ('ON'/'OFF'/'TOGGLE'), VOLUME_CONTROL ('UP'/'DOWN'/'MUTE'/'UNMUTE'/'MAX'), MEDIA_CONTROL ('PLAY_PAUSE'/'NEXT'/'PREVIOUS'/'STOP'). " +
                        "- System apps & intents: OPEN_SETTINGS ('WIFI'/'BLUETOOTH'/'DISPLAY'/'SOUND'/'MAIN'), OPEN_APP ('CAMERA'/'CALCULATOR'/'CALENDAR'/'CLOCK'/'MAPS'/'BROWSER'/'EMAIL'/'MUSIC'), WEB_SEARCH, NAVIGATE_MAPS, DIAL_NUMBER, SEND_EMAIL, CREATE_EVENT. " +
                        "For normal questions or chat without a device/app command, set actionType = NONE."
                )
            }
        )
    }

    suspend fun askAssistant(
        query: String,
        language: AssistantLanguage,
        recentHistory: List<SpotlightAnswer>
    ): SpotlightAnswer {
        val contextBlock = if (recentHistory.isNotEmpty()) {
            val recent = recentHistory.take(4).reversed().joinToString("\n") { turn ->
                "User: ${turn.userQuery}\nPilot Glass (${turn.categoryTag}): ${turn.headlineValue} — ${turn.detailSummary}"
            }
            "Recent conversation context:\n$recent\n\n"
        } else {
            ""
        }

        val fullPrompt = buildString {
            append(contextBlock)
            append("Target response language: ${language.nativeName} (${language.localeTag}).\n")
            append("User request: $query")
        }

        return try {
            val response = withTimeout(60_000L) {
                model.generateContent(fullPrompt)
            }
            val rawJson = response.text
            if (rawJson.isNullOrBlank()) {
                throw IllegalStateException("Gemini returned an empty response.")
            }

            val json = JSONObject(rawJson)
            val categoryTag = json.optString("categoryTag", "SPOTLIGHT")
                .ifBlank { "SPOTLIGHT" }
                .uppercase()
            val headlineValue = json.optString("headlineValue", "Ready")
                .ifBlank { "Answer" }
            val detailSummary = json.optString("detailSummary", "")
                .ifBlank { headlineValue }
            val timerSeconds = json.optInt("timerSeconds", 0).coerceIn(0, 86_400)
            val timerLabel = json.optString("timerLabel", "")
                .ifBlank { if (timerSeconds > 0) "Timer" else "" }
            val actionTypeRaw = json.optString("actionType", AssistantActionType.NONE.name)
            val parsedActionType = runCatching {
                AssistantActionType.valueOf(actionTypeRaw.uppercase())
            }.getOrDefault(AssistantActionType.NONE)
            val actionType = if (timerSeconds > 0 && parsedActionType == AssistantActionType.NONE) {
                AssistantActionType.SET_TIMER
            } else {
                parsedActionType
            }
            val actionValue = json.optString("actionValue", "").trim()
            val actionLabel = json.optString("actionLabel", "").trim()

            SpotlightAnswer(
                id = UUID.randomUUID().toString(),
                userQuery = query,
                categoryTag = categoryTag,
                headlineValue = headlineValue,
                detailSummary = detailSummary,
                timerSeconds = timerSeconds,
                timerLabel = timerLabel,
                actionType = actionType,
                actionValue = actionValue,
                actionLabel = actionLabel
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini generation timed out", e)
            throw IllegalStateException("Request timed out after 60 seconds. Please try again.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI generation failed", e)
            throw IllegalStateException(e.localizedMessage ?: "Unable to reach Gemini right now.")
        }
    }
}
