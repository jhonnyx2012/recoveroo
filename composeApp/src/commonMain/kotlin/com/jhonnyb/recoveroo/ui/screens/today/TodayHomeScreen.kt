package com.jhonnyb.recoveroo.ui.screens.today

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.jhonnyb.recoveroo.domain.model.RoutineOverview
import com.jhonnyb.recoveroo.domain.model.WeekDayStatus
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.loading_today_routines
import com.jhonnyb.recoveroo.generated.resources.today_all_done_banner_title
import com.jhonnyb.recoveroo.generated.resources.today_companion_all_done_subtitle
import com.jhonnyb.recoveroo.generated.resources.today_practitioner_reminder_body
import com.jhonnyb.recoveroo.generated.resources.today_practitioner_reminder_title
import com.jhonnyb.recoveroo.navigation.TopLevelDestination
import com.jhonnyb.recoveroo.presentation.today.DailyPainSlot
import com.jhonnyb.recoveroo.presentation.today.TimeOfDayGreeting
import com.jhonnyb.recoveroo.presentation.today.TodayIntent
import com.jhonnyb.recoveroo.presentation.today.TodayRecoverySnapshot
import com.jhonnyb.recoveroo.presentation.today.TodayScreenPhase
import com.jhonnyb.recoveroo.presentation.today.TodayState
import com.jhonnyb.recoveroo.ui.components.CalmLoadingPlaceholder
import com.jhonnyb.recoveroo.ui.components.LocalBottomBarContentPadding
import com.jhonnyb.recoveroo.ui.components.MainNavigationScaffold
import com.jhonnyb.recoveroo.ui.components.RecoverooSurfaceCard
import com.jhonnyb.recoveroo.ui.components.RoutineSummaryCard
import com.jhonnyb.recoveroo.ui.components.TodayDioramaHeader
import com.jhonnyb.recoveroo.ui.components.TodayDioramaHeaderData
import com.jhonnyb.recoveroo.ui.components.TodayDioramaMetrics
import com.jhonnyb.recoveroo.ui.components.TodayEmptyStateCard
import com.jhonnyb.recoveroo.ui.components.TodayRecoverySnapshotCard
import com.jhonnyb.recoveroo.ui.components.WeeklyActivityRow
import com.jhonnyb.recoveroo.ui.components.rememberTodayDioramaMetrics
import com.jhonnyb.recoveroo.ui.theme.AdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.ProvideAdaptiveWindowLayout
import org.jetbrains.compose.resources.stringResource

private val SingleColumnCardMaxWidth: Dp = 480.dp
private val TwoColumnGridMaxWidth: Dp = 980.dp
private val EmptyCardMaxWidth: Dp = 460.dp

@Composable
fun TodayHomeScreen(
    state: TodayState,
    onIntent: (TodayIntent) -> Unit,
    modifier: Modifier = Modifier,
    scrollToTopTrigger: Int = 0,
) {
    val palette = LocalAppPalette.current
    val adaptiveLayout = LocalAdaptiveWindowLayout.current
    val bottomDockPadding = LocalBottomBarContentPadding.current
    val hasWeeklyStrip = state.phase == TodayScreenPhase.ACTIVE_ROUTINES ||
        state.phase == TodayScreenPhase.ALL_DONE_TODAY
    val headerMetrics = rememberTodayDioramaMetrics(hasWeeklyStrip = hasWeeklyStrip)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.canvas),
    ) {
        when (state.phase) {
            TodayScreenPhase.LOADING -> TodayLoadingStage(
                greeting = state.greeting,
                headerMetrics = headerMetrics,
                bottomDockPadding = bottomDockPadding,
                onOpenSafetyNotice = { onIntent(TodayIntent.OpenSafetyNotice) },
            )

            TodayScreenPhase.EMPTY_DAY_ONE -> TodayEmptyStage(
                greeting = state.greeting,
                headerMetrics = headerMetrics,
                adaptiveLayout = adaptiveLayout,
                bottomDockPadding = bottomDockPadding,
                scrollToTopTrigger = scrollToTopTrigger,
                onIntent = onIntent,
            )

            TodayScreenPhase.ACTIVE_ROUTINES,
            TodayScreenPhase.ALL_DONE_TODAY,
            -> TodayPopulatedStage(
                state = state,
                headerMetrics = headerMetrics,
                adaptiveLayout = adaptiveLayout,
                bottomDockPadding = bottomDockPadding,
                scrollToTopTrigger = scrollToTopTrigger,
                onIntent = onIntent,
            )
        }
    }
}

@Composable
private fun TodayPopulatedStage(
    state: TodayState,
    headerMetrics: TodayDioramaMetrics,
    adaptiveLayout: AdaptiveWindowLayout,
    bottomDockPadding: Dp,
    scrollToTopTrigger: Int,
    onIntent: (TodayIntent) -> Unit,
) {
    val listState = rememberLazyListState()
    val density = LocalDensity.current
    val collapseRangePx = with(density) { headerMetrics.collapseRange.toPx().coerceAtLeast(1f) }
    val collapseProgressProvider: () -> Float = remember(listState, collapseRangePx) {
        {
            if (listState.firstVisibleItemIndex > 0) {
                1f
            } else {
                (listState.firstVisibleItemScrollOffset / collapseRangePx).coerceIn(0f, 1f)
            }
        }
    }
    val useTwoColumns = adaptiveLayout.contentPaneSupportsTwoColumns &&
        (state.routines.size >= 2 || (state.routines.size == 1 && state.recoverySnapshot != null))
    val pairSnapshotWithOddRoutine = useTwoColumns &&
        state.routines.size % 2 == 1 &&
        state.recoverySnapshot != null
    val maxContentWidth = if (useTwoColumns) TwoColumnGridMaxWidth else SingleColumnCardMaxWidth
    val routineRows = remember(state.routines, useTwoColumns) {
        if (useTwoColumns) state.routines.chunked(2) else state.routines.map { listOf(it) }
    }

    LaunchedEffect(scrollToTopTrigger) {
        if (scrollToTopTrigger > 0) {
            listState.animateScrollToItem(0)
        }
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
                top = headerMetrics.expandedTotalHeight + 14.dp,
                bottom = bottomDockPadding + 20.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (state.phase == TodayScreenPhase.ALL_DONE_TODAY) {
                item(key = "today-all-done-banner", contentType = "banner") {
                    TodayAllDoneBanner(
                        modifier = Modifier
                            .widthIn(max = maxContentWidth)
                            .fillMaxWidth(),
                    )
                }
            }

            items(
                items = routineRows,
                key = { row -> row.joinToString(separator = "|") { it.identifier } },
                contentType = { "routine-row" },
            ) { rowRoutines ->
                val trailingSnapshot = if (pairSnapshotWithOddRoutine && rowRoutines.size == 1) {
                    state.recoverySnapshot
                } else {
                    null
                }
                RoutineRowItem(
                    rowRoutines = rowRoutines,
                    trailingSnapshot = trailingSnapshot,
                    useTwoColumns = useTwoColumns,
                    maxContentWidth = maxContentWidth,
                    onIntent = onIntent,
                )
            }

            if (!pairSnapshotWithOddRoutine) {
                state.recoverySnapshot?.let { snapshot ->
                    item(key = "today-recovery-snapshot", contentType = "snapshot") {
                        TodayRecoverySnapshotCard(
                            snapshot = snapshot,
                            onOpenProgress = { onIntent(TodayIntent.OpenProgress) },
                            modifier = Modifier
                                .widthIn(max = maxContentWidth)
                                .fillMaxWidth(),
                        )
                    }
                }
            }

            item(key = "today-practitioner-reminder", contentType = "reminder") {
                TodayPractitionerReminderFooter(
                    modifier = Modifier
                        .widthIn(max = maxContentWidth)
                        .fillMaxWidth(),
                )
            }
        }

        TodayDioramaHeader(
            data = TodayDioramaHeaderData(
                greeting = state.greeting,
                streakDayCount = state.streakDayCount,
                hasWeeklyStrip = true,
            ),
            collapseProgressProvider = collapseProgressProvider,
            onOpenSafetyNotice = { onIntent(TodayIntent.OpenSafetyNotice) },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .zIndex(2f),
            weeklyStripContent = { archContainerWidthPx ->
                WeeklyActivityRow(
                    statuses = state.weekDayStatuses,
                    arcDepth = headerMetrics.maxArchDepth,
                    archContainerWidthPx = archContainerWidthPx,
                    collapseProgressProvider = collapseProgressProvider,
                    compact = headerMetrics.isCompactLandscape,
                )
            },
        )
    }
}

@Composable
private fun RoutineRowItem(
    rowRoutines: List<RoutineOverview>,
    trailingSnapshot: TodayRecoverySnapshot?,
    useTwoColumns: Boolean,
    maxContentWidth: Dp,
    onIntent: (TodayIntent) -> Unit,
) {
    if (!useTwoColumns) {
        RoutineSummaryCard(
            routine = rowRoutines.first(),
            onStartSession = { routineId -> onIntent(TodayIntent.StartSession(routineId)) },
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
                onStartSession = { routineId -> onIntent(TodayIntent.StartSession(routineId)) },
                modifier = Modifier.weight(1f),
            )
        }
        if (trailingSnapshot != null) {
            TodayRecoverySnapshotCard(
                snapshot = trailingSnapshot,
                onOpenProgress = { onIntent(TodayIntent.OpenProgress) },
                modifier = Modifier.weight(1f),
            )
        } else if (rowRoutines.size == 1) {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun TodayEmptyStage(
    greeting: TimeOfDayGreeting,
    headerMetrics: TodayDioramaMetrics,
    adaptiveLayout: AdaptiveWindowLayout,
    bottomDockPadding: Dp,
    scrollToTopTrigger: Int,
    onIntent: (TodayIntent) -> Unit,
) {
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
        val topPadding = headerMetrics.expandedTotalHeight + 12.dp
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
                TodayEmptyStateCard(
                    onCreateFirstRoutine = { onIntent(TodayIntent.CreateFirstRoutine) },
                    modifier = Modifier
                        .widthIn(max = EmptyCardMaxWidth)
                        .fillMaxWidth(),
                )
            }
        }

        TodayDioramaHeader(
            data = TodayDioramaHeaderData(
                greeting = greeting,
                streakDayCount = 0,
                hasWeeklyStrip = false,
            ),
            collapseProgressProvider = collapseProgressProvider,
            onOpenSafetyNotice = { onIntent(TodayIntent.OpenSafetyNotice) },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .zIndex(2f),
        )
    }
}

@Composable
private fun TodayLoadingStage(
    greeting: TimeOfDayGreeting,
    headerMetrics: TodayDioramaMetrics,
    bottomDockPadding: Dp,
    onOpenSafetyNotice: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = headerMetrics.expandedTotalHeight + 24.dp,
                    bottom = bottomDockPadding + 20.dp,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CalmLoadingPlaceholder(
                label = stringResource(Res.string.loading_today_routines),
                modifier = Modifier
                    .widthIn(max = SingleColumnCardMaxWidth)
                    .fillMaxWidth(),
            )
        }

        TodayDioramaHeader(
            data = TodayDioramaHeaderData(
                greeting = greeting,
                streakDayCount = 0,
                hasWeeklyStrip = false,
            ),
            collapseProgressProvider = { 0f },
            onOpenSafetyNotice = onOpenSafetyNotice,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .zIndex(2f),
        )
    }
}

@Composable
private fun TodayAllDoneBanner(modifier: Modifier = Modifier) {
    val palette = LocalAppPalette.current

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(palette.primarySoft)
            .padding(horizontal = 16.dp, vertical = 13.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = stringResource(Res.string.today_all_done_banner_title),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = palette.accentText,
            )
            Text(
                text = stringResource(Res.string.today_companion_all_done_subtitle),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 14.sp),
                color = palette.textMuted,
            )
        }
    }
}

@Composable
private fun TodayPractitionerReminderFooter(modifier: Modifier = Modifier) {
    val palette = LocalAppPalette.current

    RecoverooSurfaceCard(
        modifier = modifier,
        cornerRadius = 20.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = stringResource(Res.string.today_practitioner_reminder_title),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = palette.textPrimary,
            )
            Text(
                text = stringResource(Res.string.today_practitioner_reminder_body),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 14.sp),
                color = palette.textMuted,
            )
        }
    }
}

@Preview(widthDp = 412, heightDp = 915)
@Composable
private fun TodayHomeScreenPreview() {
    AppTheme {
        ProvideAdaptiveWindowLayout {
            MainNavigationScaffold(
                selectedDestination = TopLevelDestination.TODAY,
                onSelectDestination = {},
            ) {
                TodayHomeScreen(
                    state = TodayState(
                        phase = TodayScreenPhase.ACTIVE_ROUTINES,
                        greeting = TimeOfDayGreeting.AFTERNOON,
                        streakDayCount = 4,
                        remainingSessionsToday = 1,
                        weekDayStatuses = listOf(
                            WeekDayStatus.COMPLETED,
                            WeekDayStatus.MISSED,
                            WeekDayStatus.COMPLETED,
                            WeekDayStatus.COMPLETED,
                            WeekDayStatus.TODAY_READY,
                            WeekDayStatus.UPCOMING,
                            WeekDayStatus.UPCOMING,
                        ),
                        routines = listOf(RoutineOverview.sampleLowerBackRecovery()),
                        recoverySnapshot = TodayRecoverySnapshot(
                            sessionsLastSevenDays = 5,
                            averagePainScoreTenths = 24,
                            recentPainScores = listOf(4, 3, 3, 2, 2),
                            dailyPainSlots = listOf(
                                DailyPainSlot(5, false, 40),
                                DailyPainSlot(6, false, null),
                                DailyPainSlot(0, false, 30),
                                DailyPainSlot(1, false, 25),
                                DailyPainSlot(2, false, null),
                                DailyPainSlot(3, false, 20),
                                DailyPainSlot(4, true, 15),
                            ),
                        ),
                    ),
                    onIntent = {},
                )
            }
        }
    }
}
