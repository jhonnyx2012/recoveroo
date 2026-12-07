package com.jhonnyb.recoveroo.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jhonnyb.recoveroo.domain.model.BackgroundAudioMode
import com.jhonnyb.recoveroo.domain.model.ThemePreference
import com.jhonnyb.recoveroo.domain.model.VoiceOption
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.settings_appearance_heading
import com.jhonnyb.recoveroo.generated.resources.settings_appearance_subtitle
import com.jhonnyb.recoveroo.generated.resources.settings_audio_ambient_subtitle
import com.jhonnyb.recoveroo.generated.resources.settings_audio_ambient_title
import com.jhonnyb.recoveroo.generated.resources.settings_audio_external_subtitle
import com.jhonnyb.recoveroo.generated.resources.settings_audio_external_title
import com.jhonnyb.recoveroo.generated.resources.settings_background_audio_heading
import com.jhonnyb.recoveroo.generated.resources.settings_background_audio_subtitle
import com.jhonnyb.recoveroo.generated.resources.settings_loading
import com.jhonnyb.recoveroo.generated.resources.settings_local_privacy_note
import com.jhonnyb.recoveroo.generated.resources.settings_safety_heading
import com.jhonnyb.recoveroo.generated.resources.settings_safety_open_action
import com.jhonnyb.recoveroo.generated.resources.settings_safety_subtitle
import com.jhonnyb.recoveroo.generated.resources.settings_safety_title
import com.jhonnyb.recoveroo.generated.resources.settings_selected_indicator
import com.jhonnyb.recoveroo.generated.resources.settings_subtitle
import com.jhonnyb.recoveroo.generated.resources.settings_theme_dark
import com.jhonnyb.recoveroo.generated.resources.settings_theme_light
import com.jhonnyb.recoveroo.generated.resources.settings_theme_system
import com.jhonnyb.recoveroo.generated.resources.settings_title
import com.jhonnyb.recoveroo.generated.resources.settings_voice_change_action
import com.jhonnyb.recoveroo.generated.resources.settings_voice_enhanced_badge
import com.jhonnyb.recoveroo.generated.resources.settings_voice_heading
import com.jhonnyb.recoveroo.generated.resources.settings_voice_loading
import com.jhonnyb.recoveroo.generated.resources.settings_voice_preview_action
import com.jhonnyb.recoveroo.generated.resources.settings_voice_preview_sample
import com.jhonnyb.recoveroo.generated.resources.settings_voice_subtitle
import com.jhonnyb.recoveroo.generated.resources.settings_voice_system_default_subtitle
import com.jhonnyb.recoveroo.generated.resources.settings_voice_system_default_title
import com.jhonnyb.recoveroo.navigation.TopLevelDestination
import com.jhonnyb.recoveroo.presentation.settings.SettingsIntent
import com.jhonnyb.recoveroo.presentation.settings.SettingsState
import com.jhonnyb.recoveroo.ui.components.AnimatedSegmentedControl
import com.jhonnyb.recoveroo.ui.components.MainNavigationScaffold
import com.jhonnyb.recoveroo.ui.components.RecoverooPrimaryButton
import com.jhonnyb.recoveroo.ui.components.RecoverooScreenHeader
import com.jhonnyb.recoveroo.ui.components.RecoverooSecondaryButton
import com.jhonnyb.recoveroo.ui.components.ResponsiveScrollableColumn
import com.jhonnyb.recoveroo.ui.dialogs.VoicePickerBottomSheet
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.ProvideAdaptiveWindowLayout
import org.jetbrains.compose.resources.stringResource

@Composable
fun SettingsScreen(
    state: SettingsState,
    onIntent: (SettingsIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val adaptiveLayout = LocalAdaptiveWindowLayout.current
    val previewSampleText = stringResource(Res.string.settings_voice_preview_sample)

    if (state.isVoicePickerVisible) {
        VoicePickerBottomSheet(
            selectedVoiceId = state.selectedVoiceId,
            availableVoices = state.availableVoices,
            isLoadingVoices = state.isLoadingVoices,
            onSelectVoice = { voiceId -> onIntent(SettingsIntent.SelectVoice(voiceId)) },
            onPreviewVoice = { voiceId ->
                onIntent(
                    SettingsIntent.PreviewVoice(
                        voiceId = voiceId,
                        sampleText = previewSampleText,
                    ),
                )
            },
            onDismiss = { onIntent(SettingsIntent.DismissVoicePicker) },
        )
    }

    ResponsiveScrollableColumn(
        modifier = modifier.fillMaxSize(),
        maxContentWidth = adaptiveLayout.contentMaxWidth,
        contentPadding = PaddingValues(
            horizontal = adaptiveLayout.horizontalScreenPadding,
            vertical = adaptiveLayout.verticalScreenPadding,
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        SettingsHeader()

        if (!state.isLoaded) {
            SettingsLoadingCard()
        } else if (adaptiveLayout.isMultiColumnSupported) {
            SettingsTwoColumnSections(
                state = state,
                previewSampleText = previewSampleText,
                onIntent = onIntent,
            )
            SettingsPrivacyFooter()
        } else {
            ThemePreferenceSection(
                selectedTheme = state.themePreference,
                onSelectTheme = { theme -> onIntent(SettingsIntent.SelectTheme(theme)) },
            )

            BackgroundAudioSection(
                selectedMode = state.backgroundAudioMode,
                onSelectMode = { mode -> onIntent(SettingsIntent.SelectBackgroundAudioMode(mode)) },
            )

            VoiceGuidanceSummarySection(
                selectedVoiceId = state.selectedVoiceId,
                selectedVoiceOption = state.selectedVoiceOption,
                isLoadingVoices = state.isLoadingVoices,
                onOpenVoicePicker = { onIntent(SettingsIntent.OpenVoicePicker) },
                onPreviewSelectedVoice = {
                    onIntent(
                        SettingsIntent.PreviewVoice(
                            voiceId = state.selectedVoiceId,
                            sampleText = previewSampleText,
                        ),
                    )
                },
            )

            SafetyAndAboutSection(
                onOpenSafetyNotice = { onIntent(SettingsIntent.OpenSafetyNotice) },
            )

            SettingsPrivacyFooter()
        }
    }
}

@Composable
private fun SettingsTwoColumnSections(
    state: SettingsState,
    previewSampleText: String,
    onIntent: (SettingsIntent) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ThemePreferenceSection(
                selectedTheme = state.themePreference,
                onSelectTheme = { theme -> onIntent(SettingsIntent.SelectTheme(theme)) },
            )
            SafetyAndAboutSection(
                onOpenSafetyNotice = { onIntent(SettingsIntent.OpenSafetyNotice) },
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            BackgroundAudioSection(
                selectedMode = state.backgroundAudioMode,
                onSelectMode = { mode -> onIntent(SettingsIntent.SelectBackgroundAudioMode(mode)) },
            )
            VoiceGuidanceSummarySection(
                selectedVoiceId = state.selectedVoiceId,
                selectedVoiceOption = state.selectedVoiceOption,
                isLoadingVoices = state.isLoadingVoices,
                onOpenVoicePicker = { onIntent(SettingsIntent.OpenVoicePicker) },
                onPreviewSelectedVoice = {
                    onIntent(
                        SettingsIntent.PreviewVoice(
                            voiceId = state.selectedVoiceId,
                            sampleText = previewSampleText,
                        ),
                    )
                },
            )
        }
    }
}

@Composable
private fun SettingsHeader() {
    RecoverooScreenHeader(
        title = stringResource(Res.string.settings_title),
        subtitle = stringResource(Res.string.settings_subtitle),
    )
}

@Composable
private fun SettingsLoadingCard() {
    val palette = LocalAppPalette.current

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 40.dp, horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CircularProgressIndicator(
                color = palette.primary,
                strokeWidth = 3.dp,
                modifier = Modifier.size(28.dp),
            )
            Text(
                text = stringResource(Res.string.settings_loading),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textMuted,
            )
        }
    }
}

@Composable
private fun SettingsSectionCard(
    heading: String,
    subtitle: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalAppPalette.current

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = heading,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textMuted,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textMuted,
                )
            }
            content()
        }
    }
}

@Composable
private fun ThemePreferenceSection(
    selectedTheme: ThemePreference,
    onSelectTheme: (ThemePreference) -> Unit,
) {
    val themeOptions = listOf(
        ThemePreference.SYSTEM,
        ThemePreference.LIGHT,
        ThemePreference.DARK,
    )
    val themeLabels = listOf(
        stringResource(Res.string.settings_theme_system),
        stringResource(Res.string.settings_theme_light),
        stringResource(Res.string.settings_theme_dark),
    )

    SettingsSectionCard(
        heading = stringResource(Res.string.settings_appearance_heading),
        subtitle = stringResource(Res.string.settings_appearance_subtitle),
    ) {
        AnimatedSegmentedControl(
            options = themeLabels,
            selectedIndex = themeOptions.indexOf(selectedTheme).coerceAtLeast(0),
            onSelect = { index -> onSelectTheme(themeOptions[index]) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun BackgroundAudioSection(
    selectedMode: BackgroundAudioMode,
    onSelectMode: (BackgroundAudioMode) -> Unit,
) {
    SettingsSectionCard(
        heading = stringResource(Res.string.settings_background_audio_heading),
        subtitle = stringResource(Res.string.settings_background_audio_subtitle),
    ) {
        SelectableDescriptionRow(
            title = stringResource(Res.string.settings_audio_external_title),
            subtitle = stringResource(Res.string.settings_audio_external_subtitle),
            isSelected = selectedMode == BackgroundAudioMode.EXTERNAL_OR_SILENCE,
            onClick = { onSelectMode(BackgroundAudioMode.EXTERNAL_OR_SILENCE) },
        )
        SelectableDescriptionRow(
            title = stringResource(Res.string.settings_audio_ambient_title),
            subtitle = stringResource(Res.string.settings_audio_ambient_subtitle),
            isSelected = selectedMode == BackgroundAudioMode.BUILT_IN_CALM_AMBIENT,
            onClick = { onSelectMode(BackgroundAudioMode.BUILT_IN_CALM_AMBIENT) },
        )
    }
}

@Composable
private fun VoiceGuidanceSummarySection(
    selectedVoiceId: String?,
    selectedVoiceOption: VoiceOption?,
    isLoadingVoices: Boolean,
    onOpenVoicePicker: () -> Unit,
    onPreviewSelectedVoice: () -> Unit,
) {
    val adaptiveLayout = LocalAdaptiveWindowLayout.current
    val palette = LocalAppPalette.current
    val isResolvingSelectedVoice = selectedVoiceId != null && selectedVoiceOption == null && isLoadingVoices
    val displayTitle = when {
        selectedVoiceOption != null -> selectedVoiceOption.displayName
        isResolvingSelectedVoice -> stringResource(Res.string.settings_voice_loading)
        else -> stringResource(Res.string.settings_voice_system_default_title)
    }
    val displaySubtitle = when {
        selectedVoiceOption != null -> selectedVoiceOption.localeTag
        isResolvingSelectedVoice -> null
        else -> stringResource(Res.string.settings_voice_system_default_subtitle)
    }

    SettingsSectionCard(
        heading = stringResource(Res.string.settings_voice_heading),
        subtitle = stringResource(Res.string.settings_voice_subtitle),
    ) {
        val cardModifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(palette.canvas)
            .border(1.dp, palette.border, RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onOpenVoicePicker)
            .padding(horizontal = 14.dp, vertical = 12.dp)

        if (adaptiveLayout.isMultiColumnSupported) {
            Row(
                modifier = cardModifier.heightIn(min = 60.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                VoiceSummaryInfoBlock(
                    displayTitle = displayTitle,
                    displaySubtitle = displaySubtitle,
                    isEnhancedQuality = selectedVoiceOption?.isEnhancedQuality == true,
                    isResolving = isResolvingSelectedVoice,
                    modifier = Modifier.weight(1f),
                )
                RecoverooSecondaryButton(
                    text = stringResource(Res.string.settings_voice_preview_action),
                    onClick = onPreviewSelectedVoice,
                    height = 38.dp,
                )
                RecoverooPrimaryButton(
                    text = stringResource(Res.string.settings_voice_change_action),
                    onClick = onOpenVoicePicker,
                    height = 38.dp,
                )
            }
        } else {
            Column(
                modifier = cardModifier,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                VoiceSummaryInfoBlock(
                    displayTitle = displayTitle,
                    displaySubtitle = displaySubtitle,
                    isEnhancedQuality = selectedVoiceOption?.isEnhancedQuality == true,
                    isResolving = isResolvingSelectedVoice,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    RecoverooSecondaryButton(
                        text = stringResource(Res.string.settings_voice_preview_action),
                        onClick = onPreviewSelectedVoice,
                        height = 38.dp,
                        modifier = Modifier.weight(1f),
                    )
                    RecoverooPrimaryButton(
                        text = stringResource(Res.string.settings_voice_change_action),
                        onClick = onOpenVoicePicker,
                        height = 38.dp,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun VoiceSummaryInfoBlock(
    displayTitle: String,
    displaySubtitle: String?,
    isEnhancedQuality: Boolean,
    isResolving: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isResolving) {
            CircularProgressIndicator(
                color = palette.primary,
                strokeWidth = 2.dp,
                modifier = Modifier.size(18.dp),
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = displayTitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (isEnhancedQuality) {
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
            }
            if (displaySubtitle != null) {
                Text(
                    text = displaySubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun SafetyAndAboutSection(
    onOpenSafetyNotice: () -> Unit,
) {
    val palette = LocalAppPalette.current

    SettingsSectionCard(
        heading = stringResource(Res.string.settings_safety_heading),
        subtitle = stringResource(Res.string.settings_safety_subtitle),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(palette.canvas)
                .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                .clickable(role = Role.Button, onClick = onOpenSafetyNotice)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.settings_safety_title),
                style = MaterialTheme.typography.bodyLarge,
                color = palette.textPrimary,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(9.dp))
                    .background(palette.surfaceVariant)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Text(
                    text = stringResource(Res.string.settings_safety_open_action),
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.primary,
                )
            }
        }
    }
}

@Composable
private fun SettingsPrivacyFooter() {
    val palette = LocalAppPalette.current

    Text(
        text = stringResource(Res.string.settings_local_privacy_note),
        style = MaterialTheme.typography.bodyMedium,
        color = palette.textMuted,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
    )
}

@Composable
private fun SelectableDescriptionRow(
    title: String,
    subtitle: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalAppPalette.current
    val containerColor = if (isSelected) palette.primarySoft else palette.canvas
    val borderColor = if (isSelected) palette.primary else palette.border

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(containerColor)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .semantics { selected = isSelected }
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SelectionIndicatorDot(isSelected = isSelected)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = palette.textPrimary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textMuted,
            )
        }
    }
}

@Composable
private fun SelectionIndicatorDot(isSelected: Boolean) {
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

@Preview(widthDp = 1194, heightDp = 834)
@Composable
private fun SettingsScreenPreview() {
    AppTheme {
        ProvideAdaptiveWindowLayout {
            MainNavigationScaffold(
                selectedDestination = TopLevelDestination.SETTINGS,
                onSelectDestination = {},
            ) {
                SettingsScreen(
                    state = SettingsState(
                        isLoaded = true,
                        themePreference = ThemePreference.SYSTEM,
                        backgroundAudioMode = BackgroundAudioMode.BUILT_IN_CALM_AMBIENT,
                        selectedVoiceId = "en-us-calm",
                        availableVoices = listOf(
                            VoiceOption(
                                id = "en-us-calm",
                                displayName = "Samantha",
                                localeTag = "en-US",
                                isEnhancedQuality = true,
                            ),
                        ),
                        isLoadingVoices = false,
                    ),
                    onIntent = {},
                )
            }
        }
    }
}
