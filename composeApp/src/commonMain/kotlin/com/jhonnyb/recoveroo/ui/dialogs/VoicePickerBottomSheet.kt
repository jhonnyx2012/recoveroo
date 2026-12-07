package com.jhonnyb.recoveroo.ui.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jhonnyb.recoveroo.domain.model.VoiceOption
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.settings_selected_indicator
import com.jhonnyb.recoveroo.generated.resources.settings_voice_download_disclaimer_link
import com.jhonnyb.recoveroo.generated.resources.settings_voice_download_disclaimer_prefix
import com.jhonnyb.recoveroo.generated.resources.settings_voice_download_disclaimer_suffix
import com.jhonnyb.recoveroo.generated.resources.settings_voice_enhanced_badge
import com.jhonnyb.recoveroo.generated.resources.settings_voice_loading
import com.jhonnyb.recoveroo.generated.resources.settings_voice_preview_action
import com.jhonnyb.recoveroo.generated.resources.settings_voice_sheet_subtitle
import com.jhonnyb.recoveroo.generated.resources.settings_voice_sheet_title
import com.jhonnyb.recoveroo.generated.resources.settings_voice_system_default_subtitle
import com.jhonnyb.recoveroo.generated.resources.settings_voice_system_default_title
import com.jhonnyb.recoveroo.ui.components.CompactFormMaxContentWidth
import com.jhonnyb.recoveroo.ui.components.RecoverooModalBottomSheet
import com.jhonnyb.recoveroo.ui.components.RecoverooSheetHeader
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.stringResource

private const val SYSTEM_DEFAULT_VOICE_KEY = "voice-system-default"
private const val SYSTEM_SETTINGS_LINK_TAG = "system-voice-settings"

@Composable
fun VoicePickerBottomSheet(
    selectedVoiceId: String?,
    availableVoices: List<VoiceOption>,
    isLoadingVoices: Boolean,
    onSelectVoice: (String?) -> Unit,
    onPreviewVoice: (String?) -> Unit,
    onOpenSystemVoiceSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    RecoverooModalBottomSheet(
        onDismissRequest = onDismiss,
    ) { dismissAnimated ->
        VoicePickerSheetContent(
            selectedVoiceId = selectedVoiceId,
            availableVoices = availableVoices,
            isLoadingVoices = isLoadingVoices,
            onSelectVoice = onSelectVoice,
            onPreviewVoice = onPreviewVoice,
            onOpenSystemVoiceSettings = onOpenSystemVoiceSettings,
            onDismiss = { dismissAnimated(onDismiss) },
        )
    }
}

@Composable
internal fun VoicePickerSheetContent(
    selectedVoiceId: String?,
    availableVoices: List<VoiceOption>,
    isLoadingVoices: Boolean,
    onSelectVoice: (String?) -> Unit,
    onPreviewVoice: (String?) -> Unit,
    onOpenSystemVoiceSettings: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = CompactFormMaxContentWidth)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            RecoverooSheetHeader(
                title = stringResource(Res.string.settings_voice_sheet_title),
                subtitleContent = {
                    VoicePickerHeaderSubtitle(
                        onOpenSystemVoiceSettings = onOpenSystemVoiceSettings,
                    )
                },
                onDismiss = onDismiss,
            )

            if (isLoadingVoices) {
                VoicePickerLoadingState()
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 8.dp),
                ) {
                    item(key = SYSTEM_DEFAULT_VOICE_KEY, contentType = "voice-option") {
                        VoicePickerOptionRow(
                            title = stringResource(Res.string.settings_voice_system_default_title),
                            subtitle = stringResource(Res.string.settings_voice_system_default_subtitle),
                            isEnhanced = false,
                            isSelected = selectedVoiceId == null,
                            onSelect = { onSelectVoice(null) },
                            onPreview = { onPreviewVoice(null) },
                        )
                    }

                    items(
                        items = availableVoices,
                        key = { it.id },
                        contentType = { "voice-option" },
                    ) { voice ->
                        VoicePickerOptionRow(
                            title = voice.displayName,
                            subtitle = voice.localeTag,
                            isEnhanced = voice.isEnhancedQuality,
                            isSelected = selectedVoiceId == voice.id,
                            onSelect = { onSelectVoice(voice.id) },
                            onPreview = { onPreviewVoice(voice.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VoicePickerHeaderSubtitle(
    onOpenSystemVoiceSettings: () -> Unit,
) {
    val palette = LocalAppPalette.current
    val baseSubtitle = stringResource(Res.string.settings_voice_sheet_subtitle)
    val prefix = stringResource(Res.string.settings_voice_download_disclaimer_prefix)
    val linkLabel = stringResource(Res.string.settings_voice_download_disclaimer_link)
    val suffix = stringResource(Res.string.settings_voice_download_disclaimer_suffix)

    val combinedSubtitle = buildAnnotatedString {
        append(baseSubtitle)
        append(' ')
        append(prefix)
        withLink(
            LinkAnnotation.Clickable(
                tag = SYSTEM_SETTINGS_LINK_TAG,
                styles = TextLinkStyles(
                    style = SpanStyle(
                        color = palette.primary,
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = TextDecoration.Underline,
                    ),
                ),
                linkInteractionListener = { onOpenSystemVoiceSettings() },
            ),
        ) {
            append(linkLabel)
        }
        append(suffix)
    }

    Text(
        text = combinedSubtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = palette.textMuted,
    )
}

@Composable
private fun VoicePickerLoadingState() {
    val palette = LocalAppPalette.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CircularProgressIndicator(
            color = palette.primary,
            strokeWidth = 3.dp,
            modifier = Modifier.size(28.dp),
        )
        Text(
            text = stringResource(Res.string.settings_voice_loading),
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textMuted,
        )
    }
}

@Composable
private fun VoicePickerOptionRow(
    title: String,
    subtitle: String,
    isEnhanced: Boolean,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onPreview: () -> Unit,
) {
    val palette = LocalAppPalette.current
    val containerColor = if (isSelected) palette.primarySoft else palette.surface
    val borderColor = if (isSelected) palette.primary else palette.border

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(containerColor)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .semantics { selected = isSelected }
            .clickable(role = Role.RadioButton, onClick = onSelect)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        VoiceSelectionDot(isSelected = isSelected)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (isEnhanced) {
                    VoiceEnhancedBadge()
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        VoicePreviewPillButton(onClick = onPreview)
    }
}

@Composable
private fun VoiceSelectionDot(isSelected: Boolean) {
    val palette = LocalAppPalette.current

    Box(
        modifier = Modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(if (isSelected) palette.primary else palette.surfaceVariant)
            .border(
                width = 1.dp,
                color = if (isSelected) palette.primary else palette.border,
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (isSelected) {
            Text(
                text = stringResource(Res.string.settings_selected_indicator),
                style = MaterialTheme.typography.labelSmall,
                color = palette.onPrimary,
            )
        }
    }
}

@Composable
private fun VoiceEnhancedBadge() {
    val palette = LocalAppPalette.current

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .background(palette.secondarySoft)
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(
            text = stringResource(Res.string.settings_voice_enhanced_badge),
            style = MaterialTheme.typography.labelSmall,
            color = palette.secondary,
        )
    }
}

@Composable
private fun VoicePreviewPillButton(onClick: () -> Unit) {
    val palette = LocalAppPalette.current

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .background(palette.surfaceVariant)
            .border(1.dp, palette.border, RoundedCornerShape(9.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(Res.string.settings_voice_preview_action),
            style = MaterialTheme.typography.labelMedium,
            color = palette.primary,
        )
    }
}

@Preview(widthDp = 412, heightDp = 520)
@Composable
private fun VoicePickerBottomSheetPreview() {
    AppTheme {
        Surface(color = LocalAppPalette.current.canvas) {
            VoicePickerSheetContent(
                selectedVoiceId = "en-us-calm",
                availableVoices = listOf(
                    VoiceOption(
                        id = "en-us-calm",
                        displayName = "Samantha",
                        localeTag = "en-US",
                        isEnhancedQuality = true,
                    ),
                    VoiceOption(
                        id = "en-gb-warm",
                        displayName = "Daniel",
                        localeTag = "en-GB",
                        isEnhancedQuality = true,
                    ),
                ),
                isLoadingVoices = false,
                onSelectVoice = {},
                onPreviewVoice = {},
                onOpenSystemVoiceSettings = {},
                onDismiss = {},
            )
        }
    }
}
