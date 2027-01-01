package com.jhonnyb.recoveroo.ui.screens.welcome

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jhonnyb.recoveroo.domain.model.ColorThemePreference
import com.jhonnyb.recoveroo.domain.model.ThemePreference
import com.jhonnyb.recoveroo.domain.model.VoiceOption
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.settings_voice_preview_sample
import com.jhonnyb.recoveroo.generated.resources.welcome_accept_button
import com.jhonnyb.recoveroo.generated.resources.welcome_cta_get_started
import com.jhonnyb.recoveroo.generated.resources.welcome_cta_next
import com.jhonnyb.recoveroo.generated.resources.welcome_step_indicator_cd
import com.jhonnyb.recoveroo.generated.resources.welcome_theme_subtitle
import com.jhonnyb.recoveroo.generated.resources.welcome_theme_title
import com.jhonnyb.recoveroo.generated.resources.welcome_voice_subtitle
import com.jhonnyb.recoveroo.generated.resources.welcome_voice_title
import com.jhonnyb.recoveroo.platform.AppForegroundEffect
import com.jhonnyb.recoveroo.platform.rememberOpenSystemVoiceSettings
import com.jhonnyb.recoveroo.presentation.settings.SettingsIntent
import com.jhonnyb.recoveroo.presentation.settings.SettingsState
import com.jhonnyb.recoveroo.ui.components.ActionPillIcon
import com.jhonnyb.recoveroo.ui.components.AppearanceControlsContent
import com.jhonnyb.recoveroo.ui.components.RecoverooActionPillButton
import com.jhonnyb.recoveroo.ui.components.RecoverooSurfaceCard
import com.jhonnyb.recoveroo.ui.components.VoiceSelectionCard
import com.jhonnyb.recoveroo.ui.components.WelcomeDioramaHeader
import com.jhonnyb.recoveroo.ui.components.WelcomeIntroSlide
import com.jhonnyb.recoveroo.ui.components.WelcomeSafetySlide
import com.jhonnyb.recoveroo.ui.components.WelcomeSlideHeading
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.ProvideAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.SkyTimeOfDay
import com.jhonnyb.recoveroo.ui.theme.WindowWidthTier
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

private const val WELCOME_PAGE_COUNT = 4
private const val WELCOME_LAST_PAGE_INDEX = WELCOME_PAGE_COUNT - 1
private const val CTA_ANIMATION_DURATION_MS = 220
private val StepDotShape = RoundedCornerShape(999.dp)

@Composable
fun WelcomeDisclaimerScreen(
    settingsState: SettingsState,
    onSettingsIntent: (SettingsIntent) -> Unit,
    onAccept: () -> Unit,
    timeOfDay: SkyTimeOfDay = SkyTimeOfDay.MORNING,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { WELCOME_PAGE_COUNT })
    val coroutineScope = rememberCoroutineScope()
    val previewSampleText = stringResource(Res.string.settings_voice_preview_sample)
    val openSystemVoiceSettings = rememberOpenSystemVoiceSettings()

    AppForegroundEffect {
        onSettingsIntent(SettingsIntent.RefreshVoices)
    }

    DisposableEffect(Unit) {
        onDispose {
            onSettingsIntent(SettingsIntent.StopVoicePreview)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.canvas),
    ) {
        WelcomeDioramaHeader(timeOfDay = timeOfDay)

        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 1,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
        ) { pageIndex ->
            WelcomeSlidePageContainer {
                when (pageIndex) {
                    0 -> WelcomeIntroSlide()
                    1 -> WelcomeAppearanceSlide(
                        selectedTheme = settingsState.themePreference,
                        selectedColorTheme = settingsState.colorThemePreference,
                        onSelectTheme = { theme -> onSettingsIntent(SettingsIntent.SelectTheme(theme)) },
                        onSelectColorTheme = { colorTheme ->
                            onSettingsIntent(SettingsIntent.SelectColorTheme(colorTheme))
                        },
                    )
                    2 -> WelcomeVoiceSlide(
                        selectedVoiceId = settingsState.selectedVoiceId,
                        availableVoices = settingsState.availableVoices,
                        isLoadingVoices = settingsState.isLoadingVoices,
                        onSelectAndPreviewVoice = { voiceId ->
                            onSettingsIntent(
                                SettingsIntent.SelectAndPreviewVoice(
                                    voiceId = voiceId,
                                    sampleText = previewSampleText,
                                ),
                            )
                        },
                        onOpenSystemVoiceSettings = openSystemVoiceSettings,
                    )
                    else -> WelcomeSafetySlide()
                }
            }
        }

        WelcomePagerFooter(
            currentPage = pagerState.currentPage,
            onSelectPage = { targetPage ->
                coroutineScope.launch { pagerState.animateScrollToPage(targetPage) }
            },
            onPrimaryAction = {
                if (pagerState.currentPage < WELCOME_LAST_PAGE_INDEX) {
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                    }
                } else {
                    onSettingsIntent(SettingsIntent.StopVoicePreview)
                    onAccept()
                }
            },
        )
    }
}

@Composable
private fun WelcomeSlidePageContainer(
    content: @Composable () -> Unit,
) {
    val adaptiveLayout = LocalAdaptiveWindowLayout.current
    val maxWidth = if (adaptiveLayout.widthTier == WindowWidthTier.COMPACT && !adaptiveLayout.isCompactHeight) {
        460.dp
    } else {
        660.dp
    }
    val verticalPadding = if (adaptiveLayout.isCompactHeight) 8.dp else 18.dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = adaptiveLayout.horizontalScreenPadding,
                vertical = verticalPadding,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = maxWidth)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(if (adaptiveLayout.isCompactHeight) 8.dp else 14.dp),
        ) {
            content()
        }
    }
}

@Composable
private fun WelcomeAppearanceSlide(
    selectedTheme: ThemePreference,
    selectedColorTheme: ColorThemePreference,
    onSelectTheme: (ThemePreference) -> Unit,
    onSelectColorTheme: (ColorThemePreference) -> Unit,
) {
    val isCompactHeight = LocalAdaptiveWindowLayout.current.isCompactHeight

    WelcomeSlideHeading(
        title = stringResource(Res.string.welcome_theme_title),
        subtitle = stringResource(Res.string.welcome_theme_subtitle),
    )

    RecoverooSurfaceCard(
        cornerRadius = if (isCompactHeight) 20.dp else 26.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(if (isCompactHeight) 13.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp),
        ) {
            AppearanceControlsContent(
                selectedTheme = selectedTheme,
                selectedColorTheme = selectedColorTheme,
                onSelectTheme = onSelectTheme,
                onSelectColorTheme = onSelectColorTheme,
                singleRowSwatches = isCompactHeight,
            )
        }
    }
}

@Composable
private fun WelcomeVoiceSlide(
    selectedVoiceId: String?,
    availableVoices: List<VoiceOption>,
    isLoadingVoices: Boolean,
    onSelectAndPreviewVoice: (String?) -> Unit,
    onOpenSystemVoiceSettings: () -> Unit,
) {
    WelcomeSlideHeading(
        title = stringResource(Res.string.welcome_voice_title),
        subtitle = stringResource(Res.string.welcome_voice_subtitle),
    )

    VoiceSelectionCard(
        selectedVoiceId = selectedVoiceId,
        availableVoices = availableVoices,
        isLoadingVoices = isLoadingVoices,
        onSelectAndPreviewVoice = onSelectAndPreviewVoice,
        onOpenSystemVoiceSettings = onOpenSystemVoiceSettings,
    )
}

@Composable
private fun WelcomePagerFooter(
    currentPage: Int,
    onSelectPage: (Int) -> Unit,
    onPrimaryAction: () -> Unit,
) {
    val palette = LocalAppPalette.current
    val adaptiveLayout = LocalAdaptiveWindowLayout.current
    val isCompactHeight = adaptiveLayout.isCompactHeight
    val maxFooterWidth = if (isCompactHeight) 660.dp else 460.dp

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.canvas),
    ) {
        HorizontalDivider(thickness = 1.dp, color = palette.border)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal),
                )
                .padding(
                    horizontal = adaptiveLayout.horizontalScreenPadding,
                    vertical = if (isCompactHeight) 8.dp else 12.dp,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (isCompactHeight) {
                Row(
                    modifier = Modifier
                        .widthIn(max = maxFooterWidth)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    WelcomeStepDots(
                        currentPage = currentPage,
                        onSelectPage = onSelectPage,
                    )
                    WelcomeAnimatedCtaButton(
                        currentPage = currentPage,
                        onClick = onPrimaryAction,
                        modifier = Modifier.widthIn(min = 210.dp, max = 280.dp),
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .widthIn(max = maxFooterWidth)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(11.dp),
                ) {
                    WelcomeStepDots(
                        currentPage = currentPage,
                        onSelectPage = onSelectPage,
                    )
                    WelcomeAnimatedCtaButton(
                        currentPage = currentPage,
                        onClick = onPrimaryAction,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun WelcomeStepDots(
    currentPage: Int,
    onSelectPage: (Int) -> Unit,
) {
    val palette = LocalAppPalette.current
    Row(
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (index in 0 until WELCOME_PAGE_COUNT) {
            val isActive = index == currentPage
            val isDone = index < currentPage
            val dotWidth by animateDpAsState(
                targetValue = if (isActive) 28.dp else 8.dp,
                animationSpec = tween(durationMillis = CTA_ANIMATION_DURATION_MS),
                label = "welcome-dot-width",
            )
            val dotColor = when {
                isActive -> palette.primary
                isDone -> palette.primary.copy(alpha = 0.45f)
                else -> palette.border
            }
            val dotCd = stringResource(Res.string.welcome_step_indicator_cd, index + 1, WELCOME_PAGE_COUNT)
            Box(
                modifier = Modifier
                    .height(24.dp)
                    .semantics { contentDescription = dotCd }
                    .clickable(role = Role.Tab, onClick = { onSelectPage(index) }),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .width(dotWidth)
                        .height(8.dp)
                        .clip(StepDotShape)
                        .background(dotColor),
                )
            }
        }
    }
}

@Composable
private fun WelcomeAnimatedCtaButton(
    currentPage: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ctaStage = when (currentPage) {
        0 -> 0
        WELCOME_LAST_PAGE_INDEX -> 2
        else -> 1
    }
    AnimatedContent(
        targetState = ctaStage,
        transitionSpec = {
            val direction = if (targetState >= initialState) 1 else -1
            (fadeIn(tween(CTA_ANIMATION_DURATION_MS)) +
                slideInVertically(tween(CTA_ANIMATION_DURATION_MS)) { it / 4 * direction }) togetherWith
                (fadeOut(tween(CTA_ANIMATION_DURATION_MS)) +
                    slideOutVertically(tween(CTA_ANIMATION_DURATION_MS)) { -it / 4 * direction })
        },
        modifier = modifier,
        label = "welcome-cta-transition",
    ) { stage ->
        val labelRes = when (stage) {
            0 -> Res.string.welcome_cta_get_started
            2 -> Res.string.welcome_accept_button
            else -> Res.string.welcome_cta_next
        }
        val icon = if (stage == 2) ActionPillIcon.CHECK else ActionPillIcon.ARROW_FORWARD
        RecoverooActionPillButton(
            text = stringResource(labelRes),
            onClick = onClick,
            icon = icon,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Preview(widthDp = 412, heightDp = 820)
@Composable
private fun WelcomeDisclaimerScreenPreview() {
    AppTheme {
        Surface(color = LocalAppPalette.current.canvas) {
            ProvideAdaptiveWindowLayout {
                WelcomeDisclaimerScreen(
                    settingsState = SettingsState(
                        isLoaded = true,
                        isLoadingVoices = false,
                        availableVoices = listOf(
                            VoiceOption(
                                id = "en-us-samantha",
                                displayName = "Samantha",
                                localeTag = "en-US",
                                isEnhancedQuality = true,
                            ),
                        ),
                    ),
                    onSettingsIntent = {},
                    onAccept = {},
                )
            }
        }
    }
}
