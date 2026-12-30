package com.jhonnyb.recoveroo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jhonnyb.recoveroo.navigation.TopLevelDestination
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.ProvideAdaptiveWindowLayout

/**
 * Extra bottom clearance reserved by the floating capsule dock in compact portrait layouts so
 * tab screens can scroll cleanly behind the dock without losing their last item or CTA.
 */
val LocalBottomBarContentPadding = compositionLocalOf { 0.dp }

private val FloatingBottomDockClearance = 96.dp

@Composable
fun MainNavigationScaffold(
    selectedDestination: TopLevelDestination,
    onSelectDestination: (TopLevelDestination) -> Unit,
    pageOffsetProvider: (() -> Float)? = null,
    content: @Composable () -> Unit,
) {
    val adaptiveLayout = LocalAdaptiveWindowLayout.current

    if (adaptiveLayout.useNavigationRail) {
        NavigationRailScaffold(
            selectedDestination = selectedDestination,
            onSelectDestination = onSelectDestination,
            railWidth = adaptiveLayout.navigationRailWidth,
            pageOffsetProvider = pageOffsetProvider,
            content = content,
        )
    } else {
        BottomBarNavigationScaffold(
            selectedDestination = selectedDestination,
            onSelectDestination = onSelectDestination,
            pageOffsetProvider = pageOffsetProvider,
            content = content,
        )
    }
}

@Composable
private fun NavigationRailScaffold(
    selectedDestination: TopLevelDestination,
    onSelectDestination: (TopLevelDestination) -> Unit,
    railWidth: Dp,
    pageOffsetProvider: (() -> Float)?,
    content: @Composable () -> Unit,
) {
    val palette = LocalAppPalette.current

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas),
    ) {
        AppNavigationRail(
            selectedDestination = selectedDestination,
            onSelectDestination = onSelectDestination,
            railWidth = railWidth,
            pageOffsetProvider = pageOffsetProvider,
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(
                        WindowInsetsSides.End + WindowInsetsSides.Bottom,
                    ),
                ),
        ) {
            CompositionLocalProvider(LocalBottomBarContentPadding provides 0.dp) {
                ProvideAdaptiveWindowLayout {
                    content()
                }
            }
        }
    }
}

@Composable
private fun BottomBarNavigationScaffold(
    selectedDestination: TopLevelDestination,
    onSelectDestination: (TopLevelDestination) -> Unit,
    pageOffsetProvider: (() -> Float)?,
    content: @Composable () -> Unit,
) {
    val palette = LocalAppPalette.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas),
    ) {
        CompositionLocalProvider(LocalBottomBarContentPadding provides FloatingBottomDockClearance) {
            content()
        }
        AppBottomNavigationBar(
            selectedDestination = selectedDestination,
            onSelectDestination = onSelectDestination,
            pageOffsetProvider = pageOffsetProvider,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Preview(widthDp = 1024, heightDp = 768)
@Composable
private fun MainNavigationScaffoldPreview() {
    AppTheme {
        ProvideAdaptiveWindowLayout {
            MainNavigationScaffold(
                selectedDestination = TopLevelDestination.TODAY,
                onSelectDestination = {},
                content = {},
            )
        }
    }
}
