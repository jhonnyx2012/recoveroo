package com.jhonnyb.recoveroo.ui.screens.routines

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.jhonnyb.recoveroo.domain.model.RoutineOverview
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.loading_routines
import com.jhonnyb.recoveroo.navigation.TopLevelDestination
import com.jhonnyb.recoveroo.presentation.routines.RoutinesIntent
import com.jhonnyb.recoveroo.presentation.routines.RoutinesState
import com.jhonnyb.recoveroo.ui.components.CalmLoadingPlaceholder
import com.jhonnyb.recoveroo.ui.components.LocalBottomBarContentPadding
import com.jhonnyb.recoveroo.ui.components.MainNavigationScaffold
import com.jhonnyb.recoveroo.ui.components.RoutineSummaryCard
import com.jhonnyb.recoveroo.ui.components.RoutinesEmptyStateCard
import com.jhonnyb.recoveroo.ui.components.RoutinesPracticeHeader
import com.jhonnyb.recoveroo.ui.components.RoutinesPracticeHeaderMetrics
import com.jhonnyb.recoveroo.ui.components.rememberRoutinesPracticeHeaderMetrics
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.ProvideAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.SkyTimeOfDay
import org.jetbrains.compose.resources.stringResource

private val SingleColumnCardMaxWidth: Dp = 480.dp
private val TwoColumnGridMaxWidth: Dp = 980.dp
private val EmptyCardMaxWidth: Dp = 456.dp

@Composable
fun RoutinesScreen(
    state: RoutinesState,
    onIntent: (RoutinesIntent) -> Unit,
    modifier: Modifier = Modifier,
    timeOfDay: SkyTimeOfDay = SkyTimeOfDay.AFTERNOON,
    scrollToTopTrigger: Int = 0,
) {
    val palette = LocalAppPalette.current
    val headerMetrics = rememberRoutinesPracticeHeaderMetrics()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.canvas),
    ) {
        when {
            state.isLoading -> RoutinesLoadingStage(
                headerMetrics = headerMetrics,
                timeOfDay = timeOfDay,
                onCreateRoutine = { onIntent(RoutinesIntent.CreateNewRoutine) },
            )

            state.routines.isEmpty() -> RoutinesEmptyStage(
                headerMetrics = headerMetrics,
                timeOfDay = timeOfDay,
                scrollToTopTrigger = scrollToTopTrigger,
                onIntent = onIntent,
            )

            else -> RoutinesPopulatedStage(
                routines = state.routines,
                headerMetrics = headerMetrics,
                timeOfDay = timeOfDay,
                scrollToTopTrigger = scrollToTopTrigger,
                onIntent = onIntent,
            )
        }
    }
}

@Composable
private fun RoutinesPopulatedStage(
    routines: List<RoutineOverview>,
    headerMetrics: RoutinesPracticeHeaderMetrics,
    timeOfDay: SkyTimeOfDay,
    scrollToTopTrigger: Int,
    onIntent: (RoutinesIntent) -> Unit,
) {
    val adaptiveLayout = LocalAdaptiveWindowLayout.current
    val bottomDockPadding = LocalBottomBarContentPadding.current
    val listState = rememberLazyListState()
    val density = LocalDensity.current
    val collapseRangePx = with(density) { headerMetrics.collapseRange.toPx().coerceAtLeast(1f) }
    val collapseProgressProvider: () -> Float = remember(listState, collapseRangePx) {
        {
            if (listState.firstVisibleItemIndex > 0) 1f
            else (listState.firstVisibleItemScrollOffset / collapseRangePx).coerceIn(0f, 1f)
        }
    }
    val useTwoColumns = adaptiveLayout.contentPaneSupportsTwoColumns && routines.size >= 2
    val maxContentWidth = if (useTwoColumns) TwoColumnGridMaxWidth else SingleColumnCardMaxWidth
    val routineRows = remember(routines, useTwoColumns) {
        if (useTwoColumns) routines.chunked(2) else routines.map { listOf(it) }
    }
    val curveClearance = if (headerMetrics.isCompactLandscape) 22.dp else 28.dp

    LaunchedEffect(scrollToTopTrigger) {
        if (scrollToTopTrigger > 0) listState.animateScrollToItem(0)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
            contentPadding = PaddingValues(
                start = adaptiveLayout.horizontalScreenPadding,
                end = adaptiveLayout.horizontalScreenPadding,
                top = headerMetrics.expandedTotalHeight + curveClearance,
                bottom = bottomDockPadding + 20.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            items(
                items = routineRows,
                key = { row -> row.joinToString(separator = "|") { it.identifier } },
                contentType = { "routine-row" },
            ) { rowRoutines ->
                RoutinesRowItem(
                    rowRoutines = rowRoutines,
                    useTwoColumns = useTwoColumns,
                    maxContentWidth = maxContentWidth,
                    onIntent = onIntent,
                )
            }
        }

        RoutinesPracticeHeader(
            showCreateAction = true,
            timeOfDay = timeOfDay,
            collapseProgressProvider = collapseProgressProvider,
            onCreateRoutine = { onIntent(RoutinesIntent.CreateNewRoutine) },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .zIndex(2f),
        )
    }
}

@Composable
private fun RoutinesRowItem(
    rowRoutines: List<RoutineOverview>,
    useTwoColumns: Boolean,
    maxContentWidth: Dp,
    onIntent: (RoutinesIntent) -> Unit,
) {
    if (!useTwoColumns) {
        val singleRoutine = rowRoutines.first()
        RoutineSummaryCard(
            routine = singleRoutine,
            onStartSession = { routineId -> onIntent(RoutinesIntent.StartSession(routineId)) },
            onEditRoutine = { routineId -> onIntent(RoutinesIntent.EditRoutine(routineId)) },
            modifier = Modifier
                .widthIn(max = maxContentWidth)
                .fillMaxWidth(),
        )
        return
    }
    Row(
        modifier = Modifier
            .widthIn(max = maxContentWidth)
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalAlignment = Alignment.Top,
    ) {
        rowRoutines.forEach { routine ->
            RoutineSummaryCard(
                routine = routine,
                onStartSession = { routineId -> onIntent(RoutinesIntent.StartSession(routineId)) },
                onEditRoutine = { routineId -> onIntent(RoutinesIntent.EditRoutine(routineId)) },
                modifier = Modifier.weight(1f),
            )
        }
        if (rowRoutines.size == 1) {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun RoutinesEmptyStage(
    headerMetrics: RoutinesPracticeHeaderMetrics,
    timeOfDay: SkyTimeOfDay,
    scrollToTopTrigger: Int,
    onIntent: (RoutinesIntent) -> Unit,
) {
    val adaptiveLayout = LocalAdaptiveWindowLayout.current
    val bottomDockPadding = LocalBottomBarContentPadding.current
    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    val collapseRangePx = with(density) { headerMetrics.collapseRange.toPx().coerceAtLeast(1f) }
    val collapseProgressProvider: () -> Float = remember(scrollState, collapseRangePx) {
        { (scrollState.value / collapseRangePx).coerceIn(0f, 1f) }
    }

    LaunchedEffect(scrollToTopTrigger) {
        if (scrollToTopTrigger > 0) {
            scrollState.animateScrollTo(0)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val curveClearance = if (headerMetrics.isCompactLandscape) 18.dp else 22.dp
        val topPadding = headerMetrics.expandedTotalHeight + curveClearance
        val bottomPadding = bottomDockPadding + 20.dp
        val availableBlankHeight = (maxHeight - topPadding - bottomPadding).coerceAtLeast(0.dp)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                .verticalScroll(scrollState)
                .padding(
                    start = adaptiveLayout.horizontalScreenPadding,
                    end = adaptiveLayout.horizontalScreenPadding,
                    top = topPadding,
                    bottom = bottomPadding,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = availableBlankHeight),
                contentAlignment = Alignment.Center,
            ) {
                RoutinesEmptyStateCard(
                    onCreateRoutine = { onIntent(RoutinesIntent.CreateNewRoutine) },
                    modifier = Modifier
                        .widthIn(max = EmptyCardMaxWidth)
                        .fillMaxWidth(),
                )
            }
        }

        RoutinesPracticeHeader(
            showCreateAction = false,
            timeOfDay = timeOfDay,
            collapseProgressProvider = collapseProgressProvider,
            onCreateRoutine = { onIntent(RoutinesIntent.CreateNewRoutine) },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .zIndex(2f),
        )
    }
}

@Composable
private fun RoutinesLoadingStage(
    headerMetrics: RoutinesPracticeHeaderMetrics,
    timeOfDay: SkyTimeOfDay,
    onCreateRoutine: () -> Unit,
) {
    val bottomDockPadding = LocalBottomBarContentPadding.current
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = headerMetrics.expandedTotalHeight + 28.dp,
                    bottom = bottomDockPadding + 20.dp,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CalmLoadingPlaceholder(
                label = stringResource(Res.string.loading_routines),
                modifier = Modifier
                    .widthIn(max = SingleColumnCardMaxWidth)
                    .fillMaxWidth(),
            )
        }

        RoutinesPracticeHeader(
            showCreateAction = false,
            timeOfDay = timeOfDay,
            collapseProgressProvider = { 0f },
            onCreateRoutine = onCreateRoutine,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .zIndex(2f),
        )
    }
}

@Preview(widthDp = 412, heightDp = 915)
@Composable
private fun RoutinesScreenPreview() {
    AppTheme {
        ProvideAdaptiveWindowLayout {
            MainNavigationScaffold(
                selectedDestination = TopLevelDestination.ROUTINES,
                onSelectDestination = {},
            ) {
                RoutinesScreen(
                    state = RoutinesState(
                        isLoading = false,
                        routines = listOf(RoutineOverview.sampleLowerBackRecovery()),
                    ),
                    onIntent = {},
                )
            }
        }
    }
}
