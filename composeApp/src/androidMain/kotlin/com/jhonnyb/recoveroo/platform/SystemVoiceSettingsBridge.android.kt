package com.jhonnyb.recoveroo.platform

import android.content.Intent
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

private const val ACTION_TTS_SETTINGS = "com.android.settings.TTS_SETTINGS"

@Composable
actual fun rememberOpenSystemVoiceSettings(): () -> Unit {
    val context = LocalContext.current
    return remember(context) {
        {
            val candidateIntents = listOf(
                Intent(ACTION_TTS_SETTINGS),
                Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS),
                Intent(Settings.ACTION_SETTINGS),
            )
            for (intent in candidateIntents) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                val launched = runCatching {
                    context.startActivity(intent)
                    true
                }.getOrDefault(false)
                if (launched) break
            }
        }
    }
}
