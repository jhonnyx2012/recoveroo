package com.jhonnyb.recoveroo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.app_name
import com.jhonnyb.recoveroo.generated.resources.splash_slogan
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.stringResource

/**
 * Process-scoped cold-boot gate so the branded splash overlay displays only on a cold start
 * and never replays on warm resume, rotation, or activity recreation.
 */
internal object ColdBootSplashTracker {
    private var hasCompletedInProcess: Boolean = false

    fun shouldShowColdBootSplash(): Boolean = !hasCompletedInProcess

    fun markCompleted() {
        hasCompletedInProcess = true
    }

    internal fun resetForTesting() {
        hasCompletedInProcess = false
    }
}

@Composable
fun ColdBootSplashOverlay(
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.canvas)
            .padding(horizontal = 32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CompanionFigure(
                pose = CompanionPose.Welcome,
                modifier = Modifier.size(132.dp),
            )
            Text(
                text = stringResource(Res.string.app_name),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = palette.primary,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(Res.string.splash_slogan),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                ),
                color = palette.textMuted,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Preview(widthDp = 402, heightDp = 874)
@Composable
private fun ColdBootSplashOverlayPreview() {
    AppTheme {
        ColdBootSplashOverlay()
    }
}
