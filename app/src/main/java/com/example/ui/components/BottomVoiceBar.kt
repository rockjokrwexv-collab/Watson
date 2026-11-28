package com.example.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AssistantMode
import com.example.ui.theme.GeminiCyan
import com.example.ui.theme.SkyAccent

@Composable
fun BottomVoiceBar(
    inputDraft: String,
    mode: AssistantMode,
    voiceInputEnabled: Boolean = true,
    accentColor: Color = SkyAccent,
    onDraftChange: (String) -> Unit,
    onSend: () -> Unit,
    onMicClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isTitan = com.example.ui.theme.LocalThemeMode.current == com.example.model.PilotThemeMode.TITAN
    val barShape = RoundedCornerShape(if (isTitan) 16.dp else 999.dp)
    val isListening = mode == AssistantMode.LISTENING && voiceInputEnabled

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 18.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .liquidGlassSurface(
                    shape = barShape,
                    tintAlpha = if (voiceInputEnabled) 0.24f else 0.16f,
                    accentColor = accentColor
                )
                .padding(start = 20.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (inputDraft.isEmpty()) {
                    Text(
                        text = stringResource(
                            if (voiceInputEnabled) R.string.input_placeholder else R.string.offline_input_placeholder
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
                    )
                }
                BasicTextField(
                    value = inputDraft,
                    onValueChange = onDraftChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { onSend() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("prompt_text_field")
                )
            }

            if (inputDraft.isNotBlank()) {
                LiquidGlassDropletButton(
                    onClick = onSend,
                    size = 48.dp,
                    active = true,
                    accentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("send_prompt_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = stringResource(R.string.cd_send_prompt),
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
            }

            LiquidGlassDropletButton(
                onClick = onMicClick,
                size = 48.dp,
                active = isListening,
                enabled = voiceInputEnabled,
                accentColor = if (isListening) {
                    if (isTitan) com.example.ui.theme.TitanOliveBright else GeminiCyan
                } else {
                    accentColor
                },
                modifier = Modifier.testTag("bottom_mic_button")
            ) {
                Icon(
                    imageVector = when {
                        !voiceInputEnabled -> Icons.Rounded.MicOff
                        isListening -> Icons.Rounded.GraphicEq
                        else -> Icons.Rounded.Mic
                    },
                    contentDescription = stringResource(
                        if (voiceInputEnabled) R.string.cd_mic_button else R.string.cd_mic_disabled_offline
                    ),
                    tint = if (voiceInputEnabled) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                    },
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
