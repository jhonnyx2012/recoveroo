package com.jhonnyb.recoveroo.ui.screens.progress

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.jhonnyb.recoveroo.domain.model.FeelingTag
import com.jhonnyb.recoveroo.domain.model.ProgressSession
import com.jhonnyb.recoveroo.domain.model.SessionProgress
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.progress_date_with_year
import com.jhonnyb.recoveroo.generated.resources.progress_load_more_sessions
import com.jhonnyb.recoveroo.generated.resources.progress_loading
import com.jhonnyb.recoveroo.generated.resources.progress_logged_all_count
import com.jhonnyb.recoveroo.generated.resources.progress_logged_partial_count
import com.jhonnyb.recoveroo.generated.resources.progress_month_apr
import com.jhonnyb.recoveroo.generated.resources.progress_month_aug
import com.jhonnyb.recoveroo.generated.resources.progress_month_dec
import com.jhonnyb.recoveroo.generated.resources.progress_month_feb
import com.jhonnyb.recoveroo.generated.resources.progress_month_jan
import com.jhonnyb.recoveroo.generated.resources.progress_month_jul
import com.jhonnyb.recoveroo.generated.resources.progress_month_jun
import com.jhonnyb.recoveroo.generated.resources.progress_month_mar
import com.jhonnyb.recoveroo.generated.resources.progress_month_may
import com.jhonnyb.recoveroo.generated.resources.progress_month_nov
import com.jhonnyb.recoveroo.generated.resources.progress_month_oct
import com.jhonnyb.recoveroo.generated.resources.progress_month_sep
import com.jhonnyb.recoveroo.generated.resources.progress_read_error
import com.jhonnyb.recoveroo.generated.resources.progress_recent_sessions
import com.jhonnyb.recoveroo.generated.resources.progress_retry
import com.jhonnyb.recoveroo.generated.resources.progress_short_date
import com.jhonnyb.recoveroo.generated.resources.progress_show_less_sessions
import com.jhonnyb.recoveroo.navigation.TopLevelDestination
import com.jhonnyb.recoveroo.presentation.progress.BodyFeelingSummary
import com.jhonnyb.recoveroo.presentation.progress.ProgressIntent
import com.jhonnyb.recoveroo.presentation.progress.ProgressState
import com.jhonnyb.recoveroo.ui.components.CalmLoadingPlaceholder
import com.jhonnyb.recoveroo.ui.components.LocalBottomBarContentPadding
import com.jhonnyb.recoveroo.ui.components.MainNavigationScaffold
import com.jhonnyb.recoveroo.ui.components.ProgressConsistencyCard
import com.jhonnyb.recoveroo.ui.components.ProgressCourtyardHeader
import com.jhonnyb.recoveroo.ui.components.ProgressEmptyCard
import com.jhonnyb.recoveroo.ui.components.ProgressHeaderMetrics
import com.jhonnyb.recoveroo.ui.components.ProgressPainAndFeelCard
import com.jhonnyb.recoveroo.ui.components.ProgressSessionCard
import com.jhonnyb.recoveroo.ui.components.ProgressTintedBadge
import com.jhonnyb.recoveroo.ui.components.RecoverooPrimaryButton
import com.jhonnyb.recoveroo.ui.components.RecoverooSurfaceCard
import com.jhonnyb.recoveroo.ui.components.rememberProgressHeaderMetrics
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.ProvideAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.WindowWidthTier
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource
import kotlin.math.min
import kotlin.time.Instant

private val SingleColumnMaxWidth: Dp = 480.dp
private val FoldableMaxWidth: Dp = 540.dp
private val TwoColumnGridMaxWidth: Dp = 980.dp
private val EmptyCardMaxWidth: Dp = 456.dp
private val PagingButtonShape = RoundedCornerShape(999.dp)

private val MonthLabels = listOf(
    Res.string.progress_month_jan, Res.string.progress_month_feb, Res.string.progress_month_mar,
    Res.string.progress_month_apr, Res.string.progress_month_may, Res.string.progress_month_jun,
    Res.string.progress_month_jul, Res.string.progress_month_aug, Res.string.progress_month_sep,
    Res.string.progress_month_oct, Res.string.progress_month_nov, Res.string.progress_month_dec,
)

@Composable
fun ProgressScreen(
    state: ProgressState,
    onIntent: (ProgressIntent) -> Unit,
    modifier: Modifier = Modifier,
    scrollToTopTrigger: Int = 0,
) {
    val palette = LocalAppPalette.current
    val headerMetrics = rememberProgressHeaderMetrics()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.canvas),
    ) {
        when (state) {
            ProgressState.Loading -> ProgressLoadingStage(headerMetrics = headerMetrics)
            ProgressState.Empty -> ProgressEmptyStage(
                headerMetrics = headerMetrics,
                scrollToTopTrigger = scrollToTopTrigger,
                onGoToToday = { onIntent(ProgressIntent.GoToToday) },
            )

            ProgressState.ReadError -> ProgressErrorStage(
                headerMetrics = headerMetrics,
                onRetry = { onIntent(ProgressIntent.Refresh) },
            )

            is ProgressState.Ready -> ProgressReadyStage(
                state = state,
                headerMetrics = headerMetrics,
                scrollToTopTrigger = scrollToTopTrigger,
                onIntent = onIntent,
            )
        }
    }
}

@Composable
private fun ProgressReadyStage(
    state: ProgressState.Ready,
    headerMetrics: ProgressHeaderMetrics,
    scrollToTopTrigger: Int,
    onIntent: (ProgressIntent) -> Unit,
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
    val useTwoColumns = adaptiveLayout.contentPaneSupportsTwoColumns
    val maxContentWidth = when {
        useTwoColumns -> TwoColumnGridMaxWidth
        adaptiveLayout.widthTier == WindowWidthTier.MEDIUM -> FoldableMaxWidth
        else -> SingleColumnMaxWidth
    }
    val sessionRows = remember(state.progress.recentSessions, useTwoColumns) {
        if (useTwoColumns) state.progress.recentSessions.chunked(2) else state.progress.recentSessions.map { listOf(it) }
    }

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
                top = headerMetrics.expandedHeight + headerMetrics.curveClearance,
                bottom = bottomDockPadding + 22.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item(key = "progress-overview", contentType = "overview") {
                ProgressOverviewSection(
                    state = state,
                    useTwoColumns = useTwoColumns,
                    modifier = Modifier.widthIn(max = maxContentWidth).fillMaxWidth(),
                )
            }

            item(key = "progress-sessions-header", contentType = "section-header") {
                ProgressRecentSessionsHeader(
                    shownCount = state.progress.recentSessions.size,
                    totalCount = state.totalSessionCount,
                    modifier = Modifier
                        .widthIn(max = maxContentWidth)
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                )
            }

            items(
                items = sessionRows,
                key = { row -> row.joinToString(separator = "|") { it.id } },
                contentType = { "session-row" },
            ) { rowSessions ->
                ProgressSessionRowItem(
                    rowSessions = rowSessions,
                    timeZone = state.timeZone,
                    useTwoColumns = useTwoColumns,
                    modifier = Modifier.widthIn(max = maxContentWidth).fillMaxWidth(),
                )
            }

            if (state.remainingSessionCount > 0 || state.canShowFewerSessions) {
                item(key = "progress-sessions-paging", contentType = "paging-controls") {
                    ProgressSessionPagingControls(
                        remainingCount = state.remainingSessionCount,
                        canShowFewer = state.canShowFewerSessions,
                        onLoadMore = { onIntent(ProgressIntent.LoadMoreSessions) },
                        onShowFewer = { onIntent(ProgressIntent.ShowFewerSessions) },
                        modifier = Modifier
                            .widthIn(max = maxContentWidth)
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                    )
                }
            }
        }

        ProgressCourtyardHeader(
            collapseProgressProvider = collapseProgressProvider,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .zIndex(2f),
        )
    }
}

@Composable
private fun ProgressOverviewSection(
    state: ProgressState.Ready,
    useTwoColumns: Boolean,
    modifier: Modifier = Modifier,
) {
    val shortDateFormatter: @Composable (LocalDate) -> String = { date -> progressDateLabel(date, includeYear = false) }
    if (useTwoColumns) {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalAlignment = Alignment.Top,
        ) {
            ProgressConsistencyCard(
                progress = state.progress,
                formatShortDate = shortDateFormatter,
                modifier = Modifier.weight(1f),
            )
            ProgressPainAndFeelCard(
                days = state.progress.painTrend,
                bodyFeelingSummary = state.bodyFeelingSummary,
                formatShortDate = shortDateFormatter,
                modifier = Modifier.weight(1f),
            )
        }
    } else {
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ProgressConsistencyCard(
                progress = state.progress,
                formatShortDate = shortDateFormatter,
            )
            ProgressPainAndFeelCard(
                days = state.progress.painTrend,
                bodyFeelingSummary = state.bodyFeelingSummary,
                formatShortDate = shortDateFormatter,
            )
        }
    }
}

@Composable
private fun ProgressRecentSessionsHeader(
    shownCount: Int,
    totalCount: Int,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val badgeText = if (shownCount < totalCount) {
        stringResource(Res.string.progress_logged_partial_count, shownCount, totalCount)
    } else {
        stringResource(Res.string.progress_logged_all_count, totalCount)
    }

    Row(
        modifier = modifier.padding(horizontal = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.progress_recent_sessions),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp, fontWeight = FontWeight.ExtraBold),
            color = palette.textPrimary,
        )
        ProgressTintedBadge(
            text = badgeText,
            containerColor = palette.surfaceVariant,
            contentColor = palette.textMuted,
            borderColor = palette.border,
        )
    }
}

@Composable
private fun ProgressSessionRowItem(
    rowSessions: List<ProgressSession>,
    timeZone: TimeZone,
    useTwoColumns: Boolean,
    modifier: Modifier = Modifier,
) {
    val fullDateFormatter: @Composable (LocalDate) -> String = { date -> progressDateLabel(date, includeYear = true) }
    if (!useTwoColumns) {
        ProgressSessionCard(
            session = rowSessions.first(),
            timeZone = timeZone,
            formatFullDate = fullDateFormatter,
            modifier = modifier,
        )
        return
    }
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.Top,
    ) {
        rowSessions.forEach { session ->
            ProgressSessionCard(
                session = session,
                timeZone = timeZone,
                formatFullDate = fullDateFormatter,
                modifier = Modifier.weight(1f),
            )
        }
        if (rowSessions.size == 1) {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProgressSessionPagingControls(
    remainingCount: Int,
    canShowFewer: Boolean,
    onLoadMore: () -> Unit,
    onShowFewer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val chevronPath = remember { Path() }
    val nextBatchSize = min(ProgressState.SESSION_PAGE_SIZE, remainingCount)

    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (remainingCount > 0) {
            Box(
                modifier = Modifier
                    .height(48.dp)
                    .widthIn(min = 188.dp)
                    .clip(PagingButtonShape)
                    .background(palette.secondaryPillLip)
                    .clickable(role = Role.Button, onClick = onLoadMore)
                    .padding(bottom = 3.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(PagingButtonShape)
                        .background(palette.primarySoft)
                        .border(1.5.dp, palette.secondaryPillBorder, PagingButtonShape)
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                ) {
                    Text(
                        text = stringResource(Res.string.progress_load_more_sessions, nextBatchSize),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = palette.accentText,
                        maxLines = 1,
                    )
                    Canvas(modifier = Modifier.size(14.dp)) {
                        chevronPath.reset()
                        chevronPath.moveTo(size.width * 0.2f, size.height * 0.35f)
                        chevronPath.lineTo(size.width * 0.5f, size.height * 0.68f)
                        chevronPath.lineTo(size.width * 0.8f, size.height * 0.35f)
                        drawPath(
                            path = chevronPath,
                            color = palette.accentText,
                            style = Stroke(width = 2.1.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                        )
                    }
                }
            }
        }

        if (canShowFewer) {
            Box(
                modifier = Modifier
                    .height(48.dp)
                    .clip(PagingButtonShape)
                    .background(palette.surface)
                    .border(1.5.dp, palette.border, PagingButtonShape)
                    .clickable(role = Role.Button, onClick = onShowFewer)
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(Res.string.progress_show_less_sessions),
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.5.sp, fontWeight = FontWeight.ExtraBold),
                    color = palette.textMuted,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun ProgressEmptyStage(
    headerMetrics: ProgressHeaderMetrics,
    scrollToTopTrigger: Int,
    onGoToToday: () -> Unit,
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
        if (scrollToTopTrigger > 0) scrollState.animateScrollTo(0)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val topPadding = headerMetrics.expandedHeight + headerMetrics.curveClearance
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
                ProgressEmptyCard(
                    onGoToToday = onGoToToday,
                    modifier = Modifier.widthIn(max = EmptyCardMaxWidth).fillMaxWidth(),
                )
            }
        }

        ProgressCourtyardHeader(
            collapseProgressProvider = collapseProgressProvider,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .zIndex(2f),
        )
    }
}

@Composable
private fun ProgressLoadingStage(headerMetrics: ProgressHeaderMetrics) {
    val bottomDockPadding = LocalBottomBarContentPadding.current
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = headerMetrics.expandedHeight + headerMetrics.curveClearance,
                    bottom = bottomDockPadding + 20.dp,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CalmLoadingPlaceholder(
                label = stringResource(Res.string.progress_loading),
                modifier = Modifier.widthIn(max = SingleColumnMaxWidth).fillMaxWidth(),
            )
        }

        ProgressCourtyardHeader(
            collapseProgressProvider = { 0f },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .zIndex(2f),
        )
    }
}

@Composable
private fun ProgressErrorStage(
    headerMetrics: ProgressHeaderMetrics,
    onRetry: () -> Unit,
) {
    val palette = LocalAppPalette.current
    val adaptiveLayout = LocalAdaptiveWindowLayout.current
    val bottomDockPadding = LocalBottomBarContentPadding.current
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                .verticalScroll(rememberScrollState())
                .padding(
                    start = adaptiveLayout.horizontalScreenPadding,
                    end = adaptiveLayout.horizontalScreenPadding,
                    top = headerMetrics.expandedHeight + headerMetrics.curveClearance,
                    bottom = bottomDockPadding + 20.dp,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            RecoverooSurfaceCard(modifier = Modifier.widthIn(max = SingleColumnMaxWidth).fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.progress_read_error),
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                        color = palette.textPrimary,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    RecoverooPrimaryButton(
                        text = stringResource(Res.string.progress_retry),
                        onClick = onRetry,
                    )
                }
            }
        }

        ProgressCourtyardHeader(
            collapseProgressProvider = { 0f },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .zIndex(2f),
        )
    }
}

@Composable
private fun progressDateLabel(date: LocalDate, includeYear: Boolean): String {
    val month = stringResource(MonthLabels[date.month.ordinal])
    return if (includeYear) {
        stringResource(Res.string.progress_date_with_year, month, date.day, date.year)
    } else {
        stringResource(Res.string.progress_short_date, month, date.day)
    }
}

@Preview(widthDp = 412, heightDp = 915)
@Composable
private fun ProgressScreenPreview() {
    AppTheme {
        ProvideAdaptiveWindowLayout {
            MainNavigationScaffold(
                selectedDestination = TopLevelDestination.PROGRESS,
                onSelectDestination = {},
            ) {
                val sessions = listOf(
                    ProgressSession("today", "Lower Back Recovery", 1_775_503_800_000L, 2, FeelingTag.GOOD),
                    ProgressSession("yesterday", "Shoulder Mobility", 1_775_417_400_000L, 2, FeelingTag.MANAGEABLE),
                    ProgressSession("prior", "Lower Back Recovery", 1_775_331_000_000L, 3, FeelingTag.STIFF),
                )
                val zone = TimeZone.UTC
                val today = Instant.fromEpochMilliseconds(sessions.first().completedAtEpochMilliseconds)
                    .toLocalDateTime(zone).date
                val snapshot = SessionProgress.fromHistory(sessions, today, zone, recentSessionLimit = 3)
                ProgressScreen(
                    state = ProgressState.Ready(
                        progress = snapshot,
                        timeZone = zone,
                        totalSessionCount = 12,
                        bodyFeelingSummary = BodyFeelingSummary(goodCount = 3, manageableCount = 2, stiffCount = 1),
                    ),
                    onIntent = {},
                )
            }
        }
    }
}
