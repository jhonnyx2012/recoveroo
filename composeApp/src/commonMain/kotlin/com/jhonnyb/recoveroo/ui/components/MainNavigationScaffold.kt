package com.jhonnyb.recoveroo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.jhonnyb.recoveroo.navigation.TopLevelDestination
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.ProvideAdaptiveWindowLayout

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
                        WindowInsetsSides.Top + WindowInsetsSides.End + WindowInsetsSides.Bottom,
                    ),
                ),
        ) {
            ProvideAdaptiveWindowLayout {
                content()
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

    Scaffold(
        containerColor = palette.canvas,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            AppBottomNavigationBar(
                selectedDestination = selectedDestination,
                onSelectDestination = onSelectDestination,
                pageOffsetProvider = pageOffsetProvider,
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            content()
        }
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
