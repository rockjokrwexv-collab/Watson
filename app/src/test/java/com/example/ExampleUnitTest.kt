package com.example

import com.example.model.AssistantActionType
import com.example.model.AssistantLanguage
import com.example.voice.LocalVoiceCommandParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun parseListenAnytimeCommands() {
        val enableCmd = LocalVoiceCommandParser.parse("listen anytime", hasActiveTimers = false)
        assertNotNull(enableCmd)
        assertEquals(AssistantActionType.TOGGLE_HANDS_FREE, enableCmd?.actionType)
        assertEquals("ON", enableCmd?.actionValue)

        val disableCmd = LocalVoiceCommandParser.parse("turn off listen anytime", hasActiveTimers = false)
        assertNotNull(disableCmd)
        assertEquals(AssistantActionType.TOGGLE_HANDS_FREE, disableCmd?.actionType)
        assertEquals("OFF", disableCmd?.actionValue)
    }

    @Test
    fun parseDeviceAndAppVoiceCommands() {
        val torchCmd = LocalVoiceCommandParser.parse("turn on flashlight", hasActiveTimers = false)
        assertEquals(AssistantActionType.TORCH_CONTROL, torchCmd?.actionType)
        assertEquals("ON", torchCmd?.actionValue)

        val volumeCmd = LocalVoiceCommandParser.parse("volume up", hasActiveTimers = false)
        assertEquals(AssistantActionType.VOLUME_CONTROL, volumeCmd?.actionType)
        assertEquals("UP", volumeCmd?.actionValue)

        val themeCmd = LocalVoiceCommandParser.parse("switch to daylight", hasActiveTimers = false)
        assertEquals(AssistantActionType.SWITCH_THEME, themeCmd?.actionType)
        assertEquals("DAYLIGHT", themeCmd?.actionValue)

        val titanThemeCmd = LocalVoiceCommandParser.parse("switch to titan", hasActiveTimers = false)
        assertEquals(AssistantActionType.SWITCH_THEME, titanThemeCmd?.actionType)
        assertEquals("TITAN", titanThemeCmd?.actionValue)

        val langCmd = LocalVoiceCommandParser.parse("speak in tamil", hasActiveTimers = false)
        assertEquals(AssistantActionType.SWITCH_LANGUAGE, langCmd?.actionType)
        assertEquals(AssistantLanguage.TAMIL.localeTag, langCmd?.actionValue)

        val aiPrompt = LocalVoiceCommandParser.parse("Explain quantum entanglement simply", hasActiveTimers = false)
        assertNull(aiPrompt)
    }

    @Test
    fun spotlightHistoryCodecRoundTripsInteractions() {
        val sample = listOf(
            com.example.model.SpotlightAnswer(
                id = "1",
                userQuery = "What is the weather",
                categoryTag = "SPOTLIGHT",
                headlineValue = "Clear Skies",
                detailSummary = "It is sunny and 72 degrees.",
                actionType = AssistantActionType.NONE,
                timestampMillis = 1700000000000L
            ),
            com.example.model.SpotlightAnswer(
                id = "2",
                userQuery = "Switch to titan",
                categoryTag = "THEME",
                headlineValue = "Titan Theme",
                detailSummary = "Switched to Titan theme.",
                actionType = AssistantActionType.SWITCH_THEME,
                actionValue = "TITAN",
                timestampMillis = 1700000001000L
            )
        )
        val encoded = com.example.data.SpotlightHistoryCodec.encodeList(sample)
        val decoded = com.example.data.SpotlightHistoryCodec.decodeList(encoded)
        assertEquals(2, decoded.size)
        assertEquals("What is the weather", decoded[0].userQuery)
        assertEquals("Clear Skies", decoded[0].headlineValue)
        assertEquals(AssistantActionType.SWITCH_THEME, decoded[1].actionType)
        assertEquals("TITAN", decoded[1].actionValue)
    }
}
