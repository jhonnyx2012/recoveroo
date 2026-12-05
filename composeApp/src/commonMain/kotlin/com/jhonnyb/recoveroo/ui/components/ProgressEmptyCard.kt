package com.jhonnyb.recoveroo.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.progress_empty_body
import com.jhonnyb.recoveroo.generated.resources.progress_empty_title
import com.jhonnyb.recoveroo.generated.resources.progress_go_to_today
import com.jhonnyb.recoveroo.navigation.TopLevelDestination
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.WindowHeightTier
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ProgressEmptyCard(onGoToToday: () -> Unit, modifier: Modifier = Modifier) {
    val palette = LocalAppPalette.current
    val window = LocalAdaptiveWindowLayout.current
    val inlineIcon = window.isMultiColumnSupported && window.heightTier == WindowHeightTier.COMPACT
    Surface(
        modifier = modifier,
        color = palette.surface,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, palette.border),
    ) {
        Box(modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp), contentAlignment = Alignment.Center) {
            if (inlineIcon) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    EmptyProgressIcon()
                    EmptyProgressMessage(onGoToToday, centered = false, modifier = Modifier.widthIn(max = 380.dp))
                }
            } else {
                Column(
                    modifier = Modifier.widthIn(max = 340.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    EmptyProgressIcon()
                    EmptyProgressMessage(onGoToToday, centered = true)
                }
            }
        }
    }
}

@Composable
private fun EmptyProgressMessage(
    onGoToToday: () -> Unit,
    centered: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val textAlignment = if (centered) TextAlign.Center else TextAlign.Start
    Column(
        modifier = modifier,
        horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(Res.string.progress_empty_title),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
            color = palette.textPrimary,
            textAlign = textAlignment,
        )
        Text(
            text = stringResource(Res.string.progress_empty_body),
            style = MaterialTheme.typography.bodyLarge,
            color = palette.textMuted,
            textAlign = textAlignment,
        )
        Button(
            onClick = onGoToToday,
            modifier = Modifier.padding(top = 4.dp).widthIn(min = 168.dp).heightIn(min = 56.dp),
            shape = MaterialTheme.shapes.medium,
        ) {
            Text(stringResource(Res.string.progress_go_to_today), style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun EmptyProgressIcon() {
    val palette = LocalAppPalette.current
    Box(
        modifier = Modifier.size(60.dp).background(palette.primarySoft, MaterialTheme.shapes.medium),
        contentAlignment = Alignment.Center,
    ) {
        DestinationVectorIcon(TopLevelDestination.PROGRESS, tint = palette.primary, modifier = Modifier.size(32.dp))
    }
}

@Preview(widthDp = 360)
@Composable
private fun ProgressEmptyCardPreview() {
    AppTheme {
        ProgressEmptyCard(onGoToToday = {})
    }
}
