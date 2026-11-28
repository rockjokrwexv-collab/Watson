package com.example.data

import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AssistantActionType
import com.example.model.AssistantLanguage
import com.example.model.PilotThemeMode
import com.example.model.SpotlightAnswer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private const val TAG = "AssistantPreferences"
private val Context.pilotGlassDataStore by preferencesDataStore(name = "pilot_glass_prefs")

object SpotlightHistoryCodec {

    fun encodeSpotlight(answer: SpotlightAnswer): String {
        return buildString {
            append('{')
            appendJsonStringField("id", answer.id, first = true)
            appendJsonStringField("userQuery", answer.userQuery)
            appendJsonStringField("categoryTag", answer.categoryTag)
            appendJsonStringField("headlineValue", answer.headlineValue)
            appendJsonStringField("detailSummary", answer.detailSummary)
            appendJsonNumberField("timerSeconds", answer.timerSeconds)
            appendJsonStringField("timerLabel", answer.timerLabel)
            appendJsonStringField("actionType", answer.actionType.name)
            appendJsonStringField("actionValue", answer.actionValue)
            appendJsonStringField("actionLabel", answer.actionLabel)
            appendJsonNumberField("timestampMillis", answer.timestampMillis)
            append('}')
        }
    }

    fun decodeSpotlight(raw: String): SpotlightAnswer? {
        if (raw.isBlank()) return null
        return try {
            val reader = JsonReader(raw)
            reader.skipWhitespace()
            val obj = reader.readObject() ?: return null
            mapToSpotlight(obj)
        } catch (_: Exception) {
            null
        }
    }

    fun encodeList(items: List<SpotlightAnswer>): String {
        return buildString {
            append('[')
            items.take(20).forEachIndexed { index, answer ->
                if (index > 0) append(',')
                append(encodeSpotlight(answer))
            }
            append(']')
        }
    }

    fun decodeList(raw: String): List<SpotlightAnswer> {
        if (raw.isBlank()) return emptyList()
        return try {
            val reader = JsonReader(raw)
            reader.skipWhitespace()
            if (reader.peek() != '[') return emptyList()
            reader.consume('[')
            buildList {
                reader.skipWhitespace()
                if (reader.peek() == ']') {
                    reader.consume(']')
                    return@buildList
                }
                while (reader.hasMore()) {
                    reader.skipWhitespace()
                    if (reader.peek() == '{') {
                        reader.readObject()?.let { obj ->
                            mapToSpotlight(obj)?.let(::add)
                        }
                    } else {
                        reader.skipValue()
                    }
                    reader.skipWhitespace()
                    when (reader.peek()) {
                        ',' -> reader.consume(',')
                        ']' -> {
                            reader.consume(']')
                            break
                        }
                        else -> break
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun mapToSpotlight(fields: Map<String, String?>): SpotlightAnswer? {
        val headline = fields["headlineValue"].orEmpty()
        val detail = fields["detailSummary"].orEmpty()
        if (headline.isBlank() && detail.isBlank()) return null
        val actionTypeName = fields["actionType"] ?: AssistantActionType.NONE.name
        val actionType = runCatching {
            AssistantActionType.valueOf(actionTypeName)
        }.getOrDefault(AssistantActionType.NONE)
        return SpotlightAnswer(
            id = fields["id"]?.ifBlank { "cached" } ?: "cached",
            userQuery = fields["userQuery"].orEmpty(),
            categoryTag = fields["categoryTag"]?.ifBlank { "SPOTLIGHT" } ?: "SPOTLIGHT",
            headlineValue = headline,
            detailSummary = detail,
            timerSeconds = fields["timerSeconds"]?.toIntOrNull() ?: 0,
            timerLabel = fields["timerLabel"].orEmpty(),
            actionType = actionType,
            actionValue = fields["actionValue"].orEmpty(),
            actionLabel = fields["actionLabel"].orEmpty(),
            timestampMillis = fields["timestampMillis"]?.toLongOrNull() ?: System.currentTimeMillis()
        )
    }

    private fun StringBuilder.appendJsonStringField(
        key: String,
        value: String,
        first: Boolean = false
    ) {
        if (!first) append(',')
        appendQuoted(key)
        append(':')
        appendQuoted(value)
    }

    private fun StringBuilder.appendJsonNumberField(
        key: String,
        value: Number,
        first: Boolean = false
    ) {
        if (!first) append(',')
        appendQuoted(key)
        append(':')
        append(value)
    }

    private fun StringBuilder.appendQuoted(text: String) {
        append('"')
        for (ch in text) {
            when (ch) {
                '"' -> append("\\\"")
                '\\' -> append("\\\\")
                '\b' -> append("\\b")
                '\u000C' -> append("\\f")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> {
                    if (ch.code < 0x20) {
                        append("\\u")
                        append(ch.code.toString(16).padStart(4, '0'))
                    } else {
                        append(ch)
                    }
                }
            }
        }
        append('"')
    }

    private class JsonReader(private val input: String) {
        private var index = 0

        fun hasMore(): Boolean = index < input.length

        fun peek(): Char? = if (index < input.length) input[index] else null

        fun skipWhitespace() {
            while (index < input.length && input[index].isWhitespace()) {
                index++
            }
        }

        fun consume(expected: Char): Boolean {
            skipWhitespace()
            if (peek() == expected) {
                index++
                return true
            }
            return false
        }

        fun readObject(): Map<String, String?>? {
            if (!consume('{')) return null
            val result = LinkedHashMap<String, String?>()
            skipWhitespace()
            if (peek() == '}') {
                index++
                return result
            }
            while (hasMore()) {
                skipWhitespace()
                if (peek() != '"') break
                val key = readString() ?: break
                if (!consume(':')) break
                skipWhitespace()
                val value = when (peek()) {
                    '"' -> readString()
                    '{', '[' -> {
                        skipValue()
                        null
                    }
                    else -> readPrimitive()
                }
                result[key] = value
                skipWhitespace()
                when (peek()) {
                    ',' -> index++
                    '}' -> {
                        index++
                        break
                    }
                    else -> break
                }
            }
            return result
        }

        fun readString(): String? {
            if (peek() != '"') return null
            index++ // opening quote
            val sb = StringBuilder()
            while (index < input.length) {
                val ch = input[index++]
                when (ch) {
                    '"' -> return sb.toString()
                    '\\' -> {
                        if (index >= input.length) return null
                        when (val esc = input[index++]) {
                            '"' -> sb.append('"')
                            '\\' -> sb.append('\\')
                            '/' -> sb.append('/')
                            'b' -> sb.append('\b')
                            'f' -> sb.append('\u000C')
                            'n' -> sb.append('\n')
                            'r' -> sb.append('\r')
                            't' -> sb.append('\t')
                            'u' -> {
                                if (index + 4 <= input.length) {
                                    val hex = input.substring(index, index + 4)
                                    val code = hex.toIntOrNull(16)
                                    if (code != null) {
                                        sb.append(code.toChar())
                                    }
                                    index += 4
                                }
                            }
                            else -> sb.append(esc)
                        }
                    }
                    else -> sb.append(ch)
                }
            }
            return null
        }

        fun readPrimitive(): String? {
            val start = index
            while (index < input.length) {
                val ch = input[index]
                if (ch == ',' || ch == '}' || ch == ']' || ch.isWhitespace()) break
                index++
            }
            if (start == index) return null
            val token = input.substring(start, index)
            return if (token == "null") null else token
        }

        fun skipValue() {
            skipWhitespace()
            when (peek()) {
                '"' -> readString()
                '{' -> {
                    index++
                    var depth = 1
                    while (index < input.length && depth > 0) {
                        when (input[index]) {
                            '"' -> readString()
                            '{' -> {
                                depth++
                                index++
                            }
                            '}' -> {
                                depth--
                                index++
                            }
                            else -> index++
                        }
                    }
                }
                '[' -> {
                    index++
                    var depth = 1
                    while (index < input.length && depth > 0) {
                        when (input[index]) {
                            '"' -> readString()
                            '[' -> {
                                depth++
                                index++
                            }
                            ']' -> {
                                depth--
                                index++
                            }
                            else -> index++
                        }
                    }
                }
                else -> readPrimitive()
            }
        }
    }
}

class AssistantPreferences(private val context: Context) {

    private object Keys {
        val LANGUAGE_TAG = stringPreferencesKey("language_tag")
        val AUTO_SPEAK = booleanPreferencesKey("auto_speak")
        val HANDS_FREE_ENABLED = booleanPreferencesKey("hands_free_enabled")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val HAS_NETWORK = booleanPreferencesKey("has_network")
        val CACHED_SPOTLIGHT_JSON = stringPreferencesKey("cached_last_spotlight_json")
        val RECENT_INTERACTIONS_JSON = stringPreferencesKey("recent_interactions_json")
    }

    private val safeData: Flow<Preferences> = context.pilotGlassDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                Log.w(TAG, "Error reading DataStore preferences, falling back to defaults", exception)
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }

    val selectedLanguage: Flow<AssistantLanguage> = safeData
        .map { prefs ->
            AssistantLanguage.fromLocaleTag(prefs[Keys.LANGUAGE_TAG] ?: AssistantLanguage.ENGLISH.localeTag)
        }

    val autoSpeakEnabled: Flow<Boolean> = safeData
        .map { prefs -> prefs[Keys.AUTO_SPEAK] ?: true }

    val handsFreeEnabled: Flow<Boolean> = safeData
        .map { prefs -> prefs[Keys.HANDS_FREE_ENABLED] ?: true }

    val themeMode: Flow<PilotThemeMode> = safeData
        .map { prefs ->
            when (prefs[Keys.THEME_MODE]) {
                PilotThemeMode.DAYLIGHT.name -> PilotThemeMode.DAYLIGHT
                PilotThemeMode.TITAN.name -> PilotThemeMode.TITAN
                PilotThemeMode.DEEP_LIQUID.name -> PilotThemeMode.DEEP_LIQUID
                else -> PilotThemeMode.DEEP_LIQUID
            }
        }

    val hasNetwork: Flow<Boolean> = safeData
        .map { prefs -> prefs[Keys.HAS_NETWORK] ?: true }

    val cachedLastSpotlight: Flow<SpotlightAnswer?> = safeData
        .map { prefs ->
            val raw = prefs[Keys.CACHED_SPOTLIGHT_JSON] ?: return@map null
            decodeSpotlight(raw)
        }

    val recentInteractions: Flow<List<SpotlightAnswer>> = safeData
        .map { prefs ->
            val raw = prefs[Keys.RECENT_INTERACTIONS_JSON] ?: return@map emptyList()
            SpotlightHistoryCodec.decodeList(raw)
        }

    suspend fun setLanguage(language: AssistantLanguage) {
        context.pilotGlassDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE_TAG] = language.localeTag
        }
    }

    suspend fun setAutoSpeak(enabled: Boolean) {
        context.pilotGlassDataStore.edit { prefs ->
            prefs[Keys.AUTO_SPEAK] = enabled
        }
    }

    suspend fun setHandsFreeEnabled(enabled: Boolean) {
        context.pilotGlassDataStore.edit { prefs ->
            prefs[Keys.HANDS_FREE_ENABLED] = enabled
        }
    }

    suspend fun setThemeMode(mode: PilotThemeMode) {
        context.pilotGlassDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun setHasNetwork(online: Boolean) {
        context.pilotGlassDataStore.edit { prefs ->
            prefs[Keys.HAS_NETWORK] = online
        }
    }

    suspend fun saveLastSpotlight(answer: SpotlightAnswer) {
        val json = SpotlightHistoryCodec.encodeSpotlight(answer)
        context.pilotGlassDataStore.edit { prefs ->
            prefs[Keys.CACHED_SPOTLIGHT_JSON] = json
        }
    }

    suspend fun clearCachedSpotlight() {
        context.pilotGlassDataStore.edit { prefs ->
            prefs.remove(Keys.CACHED_SPOTLIGHT_JSON)
        }
    }

    suspend fun saveRecentInteractions(history: List<SpotlightAnswer>) {
        val encoded = SpotlightHistoryCodec.encodeList(history)
        context.pilotGlassDataStore.edit { prefs ->
            prefs[Keys.RECENT_INTERACTIONS_JSON] = encoded
        }
    }

    suspend fun clearRecentInteractions() {
        context.pilotGlassDataStore.edit { prefs ->
            prefs.remove(Keys.RECENT_INTERACTIONS_JSON)
        }
    }

    private fun decodeSpotlight(raw: String): SpotlightAnswer? {
        return SpotlightHistoryCodec.decodeSpotlight(raw)
    }
}
