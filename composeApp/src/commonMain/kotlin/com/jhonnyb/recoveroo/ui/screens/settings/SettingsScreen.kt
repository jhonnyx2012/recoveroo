package com.jhonnyb.recoveroo.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.jhonnyb.recoveroo.domain.model.AppLanguage
import com.jhonnyb.recoveroo.domain.model.BackgroundAudioMode
import com.jhonnyb.recoveroo.domain.model.ColorThemePreference
import com.jhonnyb.recoveroo.domain.model.ThemePreference
import com.jhonnyb.recoveroo.domain.model.VoiceOption
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.settings_loading
import com.jhonnyb.recoveroo.generated.resources.settings_local_privacy_note
import com.jhonnyb.recoveroo.generated.resources.settings_safety_heading
import com.jhonnyb.recoveroo.generated.resources.settings_safety_open_action
import com.jhonnyb.recoveroo.generated.resources.settings_safety_subtitle
import com.jhonnyb.recoveroo.generated.resources.settings_safety_title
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
import com.jhonnyb.recoveroo.platform.AppForegroundEffect
import com.jhonnyb.recoveroo.platform.rememberOpenSystemVoiceSettings
import com.jhonnyb.recoveroo.presentation.settings.SettingsIntent
import com.jhonnyb.recoveroo.presentation.settings.SettingsState
import com.jhonnyb.recoveroo.ui.components.AppearancePreferenceSection
import com.jhonnyb.recoveroo.ui.components.BackgroundAudioSection
import com.jhonnyb.recoveroo.ui.components.DefaultScreenMaxContentWidth
import com.jhonnyb.recoveroo.ui.components.LanguagePreferenceSection
import com.jhonnyb.recoveroo.ui.components.LocalBottomBarContentPadding
import com.jhonnyb.recoveroo.ui.components.MainNavigationScaffold
import com.jhonnyb.recoveroo.ui.components.RecoverooSurfaceCard
import com.jhonnyb.recoveroo.ui.components.ResponsiveScrollableColumn
import com.jhonnyb.recoveroo.ui.components.SettingsCollapsingHeader
import com.jhonnyb.recoveroo.ui.components.SettingsSectionCard
import com.jhonnyb.recoveroo.ui.components.rememberSettingsHeaderMetrics
import com.jhonnyb.recoveroo.ui.dialogs.VoicePickerBottomSheet
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.ProvideAdaptiveWindowLayout
import org.jetbrains.compose.resources.stringResource

private val RecessedWellShape = RoundedCornerShape(18.dp)
private val PillShape = RoundedCornerShape(999.dp)
private val CompactTactilePillHeight = 48.dp

@Composable
fun SettingsScreen(
    state: SettingsState,
    onIntent: (SettingsIntent) -> Unit,
    modifier: Modifier = Modifier,
    scrollToTopTrigger: Int = 0,
) {
    val palette = LocalAppPalette.current
    val adaptiveLayout = LocalAdaptiveWindowLayout.current
    val bottomDockPadding = LocalBottomBarContentPadding.current
    val headerMetrics = rememberSettingsHeaderMetrics()
    val previewSampleText = stringResource(Res.string.settings_voice_preview_sample)
    val openSystemVoiceSettings = rememberOpenSystemVoiceSettings()
    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    val collapseRangePx = with(density) { headerMetrics.collapseRange.toPx().coerceAtLeast(1f) }
    val collapseProgressProvider: () -> Float = remember(scrollState, collapseRangePx) {
        { (scrollState.value / collapseRangePx).coerceIn(0f, 1f) }
    }

    AppForegroundEffect {
        onIntent(SettingsIntent.RefreshVoices)
    }

    DisposableEffect(Unit) {
        onDispose {
            onIntent(SettingsIntent.StopVoicePreview)
        }
    }

    LaunchedEffect(scrollToTopTrigger) {
        if (scrollToTopTrigger > 0) {
            scrollState.animateScrollTo(0)
        }
    }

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
            onOpenSystemVoiceSettings = openSystemVoiceSettings,
            onDismiss = { onIntent(SettingsIntent.DismissVoicePicker) },
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.canvas),
    ) {
        ResponsiveScrollableColumn(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
            scrollState = scrollState,
            maxContentWidth = DefaultScreenMaxContentWidth,
            contentPadding = PaddingValues(
                start = adaptiveLayout.horizontalScreenPadding,
                end = adaptiveLayout.horizontalScreenPadding,
                top = headerMetrics.expandedHeight + 6.dp,
                bottom = bottomDockPadding + adaptiveLayout.verticalScreenPadding,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (!state.isLoaded) {
                SettingsLoadingCard()
            } else {
                AppearancePreferenceSection(
                    selectedTheme = state.themePreference,
                    selectedColorTheme = state.colorThemePreference,
                    onSelectTheme = { theme -> onIntent(SettingsIntent.SelectTheme(theme)) },
                    onSelectColorTheme = { colorTheme -> onIntent(SettingsIntent.SelectColorTheme(colorTheme)) },
                )

                LanguagePreferenceSection(
                    selectedLanguage = state.appLanguage,
                    onSelectLanguage = { language -> onIntent(SettingsIntent.SelectAppLanguage(language)) },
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

        SettingsCollapsingHeader(
            metrics = headerMetrics,
            collapseProgressProvider = collapseProgressProvider,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .zIndex(2f),
        )
    }
}

@Composable
private fun SettingsLoadingCard() {
    val palette = LocalAppPalette.current
    val adaptiveLayout = LocalAdaptiveWindowLayout.current

    RecoverooSurfaceCard(
        cornerRadius = if (adaptiveLayout.isCompactHeight) 22.dp else 26.dp,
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
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = palette.textMuted,
            )
        }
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
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RecessedWellShape)
                .background(palette.surfaceVariant)
                .border(1.5.dp, palette.border, RecessedWellShape)
                .clickable(role = Role.Button, onClick = onOpenVoicePicker)
                .padding(14.dp),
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
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SettingsTonalPillButton(
                    text = stringResource(Res.string.settings_voice_preview_action),
                    onClick = onPreviewSelectedVoice,
                    modifier = Modifier.weight(1f),
                )
                SettingsPrimaryPillButton(
                    text = stringResource(Res.string.settings_voice_change_action),
                    onClick = onOpenVoicePicker,
                    modifier = Modifier.weight(1f),
                )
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
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = displayTitle,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = palette.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (displaySubtitle != null || isEnhancedQuality) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (displaySubtitle != null) {
                        Text(
                            text = displaySubtitle,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = palette.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (isEnhancedQuality) {
                        Box(
                            modifier = Modifier
                                .clip(PillShape)
                                .background(palette.primarySoft)
                                .border(1.dp, palette.secondaryPillBorder, PillShape)
                                .padding(horizontal = 10.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = stringResource(Res.string.settings_voice_enhanced_badge),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                ),
                                color = palette.accentText,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsPrimaryPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val faceGradient = remember(palette.primaryBright, palette.primary) {
        Brush.verticalGradient(listOf(palette.primaryBright, palette.primary))
    }

    Box(
        modifier = modifier
            .height(CompactTactilePillHeight)
            .clip(PillShape)
            .background(palette.primaryDeep)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(bottom = 3.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(PillShape)
                .background(faceGradient)
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = palette.onPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SettingsTonalPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current

    Box(
        modifier = modifier
            .height(CompactTactilePillHeight)
            .clip(PillShape)
            .background(palette.secondaryPillLip)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(bottom = 3.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(PillShape)
                .background(palette.primarySoft)
                .border(1.5.dp, palette.secondaryPillBorder, PillShape)
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = palette.accentText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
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
                .heightIn(min = 58.dp)
                .clip(RecessedWellShape)
                .background(palette.surfaceVariant)
                .border(1.5.dp, palette.border, RecessedWellShape)
                .clickable(role = Role.Button, onClick = onOpenSafetyNotice)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.settings_safety_title),
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = palette.textPrimary,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
            )
            Box(
                modifier = Modifier
                    .clip(PillShape)
                    .background(palette.primarySoft)
                    .border(1.5.dp, palette.secondaryPillBorder, PillShape)
                    .padding(horizontal = 14.dp, vertical = 6.dp),
            ) {
                Text(
                    text = stringResource(Res.string.settings_safety_open_action),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = palette.accentText,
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
        style = MaterialTheme.typography.bodyMedium.copy(
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
        ),
        color = palette.textMuted,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
    )
}

@Preview(widthDp = 412, heightDp = 915)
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
                        colorThemePreference = ColorThemePreference.MEADOW,
                        appLanguage = AppLanguage.ENGLISH,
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
