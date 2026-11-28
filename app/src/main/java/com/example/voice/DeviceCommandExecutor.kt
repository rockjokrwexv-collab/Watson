package com.example.voice

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.AlarmClock
import android.provider.CalendarContract
import android.provider.MediaStore
import android.provider.Settings
import android.util.Log
import android.view.KeyEvent
import com.example.model.AssistantActionType
import java.net.URLEncoder

private const val TAG = "DeviceCommandExecutor"

data class DeviceActionResult(
    val executed: Boolean,
    val badgeLabel: String? = null,
    val feedbackMessage: String? = null,
    val isError: Boolean = false
)

class DeviceCommandExecutor(
    private val context: Context,
    private val onTorchStateChanged: (Boolean) -> Unit
) {
    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val cameraManager = appContext.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
    private val clipboardManager = appContext.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    private var currentTorchOn = false

    private val torchCallback = object : CameraManager.TorchCallback() {
        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
            currentTorchOn = enabled
            onTorchStateChanged(enabled)
        }
    }

    init {
        try {
            cameraManager?.registerTorchCallback(torchCallback, Handler(Looper.getMainLooper()))
        } catch (e: Exception) {
            Log.w(TAG, "Unable to register torch callback", e)
        }
    }

    fun setTorch(mode: String): DeviceActionResult {
        val manager = cameraManager ?: return DeviceActionResult(
            executed = false,
            feedbackMessage = "Camera flashlight service is unavailable.",
            isError = true
        )
        val cameraId = findFlashCameraId(manager) ?: return DeviceActionResult(
            executed = false,
            feedbackMessage = "No camera flashlight found on this device.",
            isError = true
        )
        val targetState = when (mode.uppercase()) {
            "ON", "TRUE", "ENABLE" -> true
            "OFF", "FALSE", "DISABLE" -> false
            else -> !currentTorchOn
        }
        return try {
            manager.setTorchMode(cameraId, targetState)
            currentTorchOn = targetState
            onTorchStateChanged(targetState)
            val label = if (targetState) "Flashlight On" else "Flashlight Off"
            DeviceActionResult(
                executed = true,
                badgeLabel = label,
                feedbackMessage = if (targetState) "Flashlight turned on." else "Flashlight turned off."
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to toggle torch", e)
            DeviceActionResult(
                executed = false,
                feedbackMessage = "Unable to toggle flashlight: ${e.localizedMessage ?: "hardware error"}",
                isError = true
            )
        }
    }

    private fun findFlashCameraId(manager: CameraManager): String? {
        return try {
            val ids = manager.cameraIdList
            ids.firstOrNull { id ->
                val chars = manager.getCameraCharacteristics(id)
                val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val facing = chars.get(CameraCharacteristics.LENS_FACING)
                hasFlash && facing == CameraCharacteristics.LENS_FACING_BACK
            } ?: ids.firstOrNull { id ->
                manager.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        } catch (e: Exception) {
            Log.w(TAG, "Error querying camera flash", e)
            null
        }
    }

    fun controlVolume(command: String): DeviceActionResult {
        val manager = audioManager ?: return DeviceActionResult(
            executed = false,
            feedbackMessage = "Audio service unavailable.",
            isError = true
        )
        val flags = AudioManager.FLAG_SHOW_UI
        return try {
            when (command.uppercase()) {
                "UP" -> {
                    manager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, flags)
                    DeviceActionResult(true, "Volume Up", "Media volume raised.")
                }
                "DOWN" -> {
                    manager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_LOWER, flags)
                    DeviceActionResult(true, "Volume Down", "Media volume lowered.")
                }
                "MUTE" -> {
                    manager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_MUTE, flags)
                    DeviceActionResult(true, "Muted", "Media volume muted.")
                }
                "UNMUTE" -> {
                    manager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_UNMUTE, flags)
                    DeviceActionResult(true, "Unmuted", "Media volume unmuted.")
                }
                "MAX" -> {
                    val max = manager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                    manager.setStreamVolume(AudioManager.STREAM_MUSIC, max, flags)
                    DeviceActionResult(true, "Max Volume", "Media volume set to maximum.")
                }
                else -> DeviceActionResult(false)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Volume control failed", e)
            DeviceActionResult(false, "Unable to adjust volume.", isError = true)
        }
    }

    fun controlMedia(command: String): DeviceActionResult {
        val manager = audioManager ?: return DeviceActionResult(
            executed = false,
            feedbackMessage = "Audio service unavailable.",
            isError = true
        )
        val keyCode = when (command.uppercase()) {
            "PLAY_PAUSE", "PLAY", "PAUSE" -> KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE
            "NEXT" -> KeyEvent.KEYCODE_MEDIA_NEXT
            "PREVIOUS" -> KeyEvent.KEYCODE_MEDIA_PREVIOUS
            "STOP" -> KeyEvent.KEYCODE_MEDIA_STOP
            else -> return DeviceActionResult(false)
        }
        return try {
            manager.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
            manager.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
            val label = when (keyCode) {
                KeyEvent.KEYCODE_MEDIA_NEXT -> "Next Track"
                KeyEvent.KEYCODE_MEDIA_PREVIOUS -> "Previous Track"
                KeyEvent.KEYCODE_MEDIA_STOP -> "Media Stopped"
                else -> "Media Toggled"
            }
            DeviceActionResult(true, label, "$label command sent.")
        } catch (e: Exception) {
            Log.e(TAG, "Media key dispatch failed", e)
            DeviceActionResult(false, "Unable to control media playback.", isError = true)
        }
    }

    fun setSystemAlarm(time24: String, label: String): DeviceActionResult {
        val parts = time24.trim().split(":")
        val hour = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 7
        val minute = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0
        val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
            putExtra(AlarmClock.EXTRA_HOUR, hour)
            putExtra(AlarmClock.EXTRA_MINUTES, minute)
            if (label.isNotBlank()) {
                putExtra(AlarmClock.EXTRA_MESSAGE, label)
            }
            putExtra(AlarmClock.EXTRA_SKIP_UI, false)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val formatted = "%02d:%02d".format(hour, minute)
        return launchIntent(
            intent = intent,
            badge = "Alarm $formatted",
            successMsg = "Opening Clock to set alarm for $formatted.",
            missingAppMsg = "No Clock/Alarm app found on this device."
        )
    }

    fun openSettings(target: String): DeviceActionResult {
        val action = when (target.uppercase()) {
            "WIFI", "WI-FI" -> Settings.ACTION_WIFI_SETTINGS
            "BLUETOOTH" -> Settings.ACTION_BLUETOOTH_SETTINGS
            "DISPLAY" -> Settings.ACTION_DISPLAY_SETTINGS
            "SOUND" -> Settings.ACTION_SOUND_SETTINGS
            else -> Settings.ACTION_SETTINGS
        }
        val label = when (target.uppercase()) {
            "WIFI", "WI-FI" -> "Wi-Fi Settings"
            "BLUETOOTH" -> "Bluetooth Settings"
            "DISPLAY" -> "Display Settings"
            "SOUND" -> "Sound Settings"
            else -> "System Settings"
        }
        return launchIntent(
            intent = Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            badge = label,
            successMsg = "Opened $label.",
            missingAppMsg = "Could not open $label."
        )
    }

    fun openApp(target: String): DeviceActionResult {
        val upper = target.uppercase()
        val intent = when (upper) {
            "CAMERA" -> Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
            "CLOCK", "ALARMS" -> Intent(AlarmClock.ACTION_SHOW_ALARMS)
            "CALCULATOR" -> Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_CALCULATOR)
            "CALENDAR" -> Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_CALENDAR)
            "MAPS" -> Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MAPS)
            "BROWSER" -> Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_BROWSER)
            "EMAIL" -> Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_EMAIL)
            "MUSIC" -> Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MUSIC)
            else -> Intent(Settings.ACTION_SETTINGS)
        }.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        val label = upper.lowercase().replaceFirstChar { it.uppercase() }
        return launchIntent(
            intent = intent,
            badge = "Open $label",
            successMsg = "Opening $label.",
            missingAppMsg = "$label app is not available on this device."
        )
    }

    fun searchWeb(query: String): DeviceActionResult {
        val clean = query.trim()
        if (clean.isBlank()) return DeviceActionResult(false)
        val encoded = URLEncoder.encode(clean, "UTF-8")
        val browserIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://www.google.com/search?q=$encoded")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return launchIntent(
            intent = browserIntent,
            badge = "Web Search",
            successMsg = "Searching the web for $clean.",
            missingAppMsg = "No browser found to open web search."
        )
    }

    fun navigateMaps(destination: String): DeviceActionResult {
        val clean = destination.trim()
        if (clean.isBlank()) return DeviceActionResult(false)
        val encoded = Uri.encode(clean)
        val mapIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("geo:0,0?q=$encoded")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return launchIntent(
            intent = mapIntent,
            badge = "Navigate",
            successMsg = "Opening maps for $clean.",
            missingAppMsg = "No Maps app found on this device."
        )
    }

    fun dialNumber(numberOrName: String): DeviceActionResult {
        val digits = numberOrName.filter { it.isDigit() || it == '+' || it == '*' || it == '#' }
        val uri = if (digits.isNotBlank()) Uri.parse("tel:$digits") else Uri.parse("tel:")
        val intent = Intent(Intent.ACTION_DIAL, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return launchIntent(
            intent = intent,
            badge = if (digits.isNotBlank()) "Dial $digits" else "Phone Dialer",
            successMsg = "Opening dialer.",
            missingAppMsg = "No Phone dialer app available on this device."
        )
    }

    fun composeEmail(spec: String): DeviceActionResult {
        val parts = spec.split("|")
        val recipient = parts.getOrNull(0)?.trim().orEmpty()
        val subject = parts.getOrNull(1)?.trim().orEmpty()
        val body = parts.getOrNull(2)?.trim().orEmpty()
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:${Uri.encode(recipient)}")
            if (subject.isNotBlank()) putExtra(Intent.EXTRA_SUBJECT, subject)
            if (body.isNotBlank()) putExtra(Intent.EXTRA_TEXT, body)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return launchIntent(
            intent = intent,
            badge = "Compose Email",
            successMsg = "Opening email composer.",
            missingAppMsg = "No email app found on this device."
        )
    }

    fun createCalendarEvent(spec: String): DeviceActionResult {
        val parts = spec.split("|")
        val title = parts.getOrNull(0)?.trim().orEmpty().ifBlank { "Pilot Glass Event" }
        val location = parts.getOrNull(1)?.trim().orEmpty()
        val intent = Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            putExtra(CalendarContract.Events.TITLE, title)
            if (location.isNotBlank()) {
                putExtra(CalendarContract.Events.EVENT_LOCATION, location)
            }
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return launchIntent(
            intent = intent,
            badge = "New Event",
            successMsg = "Opening calendar to create \"$title\".",
            missingAppMsg = "No calendar app found on this device."
        )
    }

    fun copyText(label: String, text: String): DeviceActionResult {
        return try {
            clipboardManager?.setPrimaryClip(ClipData.newPlainText(label, text))
            DeviceActionResult(true, "Copied", "Answer copied to clipboard.")
        } catch (e: Exception) {
            DeviceActionResult(false, "Unable to copy to clipboard.", isError = true)
        }
    }

    fun shareText(title: String, text: String): DeviceActionResult {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(sendIntent, "Share via Pilot Glass").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return launchIntent(
            intent = chooser,
            badge = "Shared",
            successMsg = "Opening share sheet.",
            missingAppMsg = "No app available to share this text."
        )
    }

    fun executeAction(
        type: AssistantActionType,
        value: String,
        label: String
    ): DeviceActionResult {
        return when (type) {
            AssistantActionType.TORCH_CONTROL -> setTorch(value)
            AssistantActionType.VOLUME_CONTROL -> controlVolume(value)
            AssistantActionType.MEDIA_CONTROL -> controlMedia(value)
            AssistantActionType.SET_ALARM -> setSystemAlarm(value, label)
            AssistantActionType.OPEN_SETTINGS -> openSettings(value)
            AssistantActionType.OPEN_APP -> openApp(value)
            AssistantActionType.WEB_SEARCH -> searchWeb(value)
            AssistantActionType.NAVIGATE_MAPS -> navigateMaps(value)
            AssistantActionType.DIAL_NUMBER -> dialNumber(value)
            AssistantActionType.SEND_EMAIL -> composeEmail(value)
            AssistantActionType.CREATE_EVENT -> createCalendarEvent(value)
            else -> DeviceActionResult(false)
        }
    }

    private fun launchIntent(
        intent: Intent,
        badge: String,
        successMsg: String,
        missingAppMsg: String
    ): DeviceActionResult {
        return try {
            appContext.startActivity(intent)
            DeviceActionResult(
                executed = true,
                badgeLabel = badge,
                feedbackMessage = successMsg
            )
        } catch (_: ActivityNotFoundException) {
            DeviceActionResult(
                executed = false,
                feedbackMessage = missingAppMsg,
                isError = true
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to launch intent", e)
            DeviceActionResult(
                executed = false,
                feedbackMessage = e.localizedMessage ?: missingAppMsg,
                isError = true
            )
        }
    }

    fun release() {
        try {
            cameraManager?.unregisterTorchCallback(torchCallback)
        } catch (e: Exception) {
            Log.w(TAG, "Unable to unregister torch callback", e)
        }
    }
}
