package com.jhonnyb.recoveroo.ui.screens.today

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhonnyb.recoveroo.domain.model.RoutineOverview
import com.jhonnyb.recoveroo.domain.model.WeekDayStatus
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.app_name
import com.jhonnyb.recoveroo.generated.resources.loading_today_routines
import com.jhonnyb.recoveroo.generated.resources.today_greeting
import com.jhonnyb.recoveroo.generated.resources.today_greeting_afternoon
import com.jhonnyb.recoveroo.generated.resources.today_greeting_evening
import com.jhonnyb.recoveroo.generated.resources.today_practitioner_reminder_body
import com.jhonnyb.recoveroo.generated.resources.today_practitioner_reminder_title
import com.jhonnyb.recoveroo.generated.resources.today_empty_build_action
import com.jhonnyb.recoveroo.generated.resources.today_empty_subtitle
import com.jhonnyb.recoveroo.generated.resources.today_empty_title
import com.jhonnyb.recoveroo.generated.resources.today_greeting
import com.jhonnyb.recoveroo.generated.resources.today_safety_button_label
import com.jhonnyb.recoveroo.generated.resources.today_streak_badge
import com.jhonnyb.recoveroo.navigation.TopLevelDestination
import com.jhonnyb.recoveroo.presentation.today.TimeOfDayGreeting
import com.jhonnyb.recoveroo.presentation.today.TodayIntent
import com.jhonnyb.recoveroo.presentation.today.TodayScreenPhase
import com.jhonnyb.recoveroo.presentation.today.TodayState
import com.jhonnyb.recoveroo.ui.components.CalmLoadingPlaceholder
import com.jhonnyb.recoveroo.ui.components.CompanionFigure
import com.jhonnyb.recoveroo.ui.components.CompanionPose
import com.jhonnyb.recoveroo.ui.components.CompanionStreakCard
import com.jhonnyb.recoveroo.ui.components.DefaultScreenMaxContentWidth
import com.jhonnyb.recoveroo.ui.components.MainNavigationScaffold
import com.jhonnyb.recoveroo.ui.components.RecoverooTabScreenScaffold
import com.jhonnyb.recoveroo.ui.components.RoutineSummaryCard
import com.jhonnyb.recoveroo.ui.components.TodayRecoverySnapshotCard
import com.jhonnyb.recoveroo.ui.theme.AdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.ProvideAdaptiveWindowLayout
import org.jetbrains.compose.resources.stringResource

private const val TODAY_HEADER_KEY = "today-header"
private const val TODAY_COMPANION_KEY = "today-companion"
private const val TODAY_EMPTY_KEY = "today-empty"

@Composable
fun TodayHomeScreen(
    state: TodayState,
    onIntent: (TodayIntent) -> Unit,
    modifier: Modifier = Modifier,
    scrollToTopTrigger: Int = 0,
) {
    val adaptiveLayout = LocalAdaptiveWindowLayout.current
    val useExpandedDashboard = adaptiveLayout.useTwoPaneLayout &&
        (state.phase == TodayScreenPhase.ACTIVE_ROUTINES || state.phase == TodayScreenPhase.ALL_DONE_TODAY)

    RecoverooTabScreenScaffold(
        header = {
            TodayHeaderRow(
                greeting = state.greeting,
                streakDayCount = state.streakDayCount,
                onOpenSafetyNotice = { onIntent(TodayIntent.OpenSafetyNotice) },
                modifier = Modifier.fillMaxWidth(),
            )
        },
        modifier = modifier,
    ) {
        if (state.phase == TodayScreenPhase.EMPTY_DAY_ONE) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(
                        start = adaptiveLayout.horizontalScreenPadding,
                        end = adaptiveLayout.horizontalScreenPadding,
                        bottom = adaptiveLayout.verticalScreenPadding,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                TodayEmptyStateCard(
                    onCreateFirstRoutine = { onIntent(TodayIntent.CreateFirstRoutine) },
                    modifier = Modifier
                        .widthIn(max = DefaultScreenMaxContentWidth)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                )
            }
        } else if (useExpandedDashboard) {
            TodayExpandedTwoPaneLayout(
                state = state,
                adaptiveLayout = adaptiveLayout,
                onIntent = onIntent,
                scrollToTopTrigger = scrollToTopTrigger,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            TodayStackedAdaptiveLayout(
                state = state,
                adaptiveLayout = adaptiveLayout,
                onIntent = onIntent,
                scrollToTopTrigger = scrollToTopTrigger,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun TodayExpandedTwoPaneLayout(
    state: TodayState,
    adaptiveLayout: AdaptiveWindowLayout,
    onIntent: (TodayIntent) -> Unit,
    scrollToTopTrigger: Int,
    modifier: Modifier = Modifier,
) {
    val leftScrollState = rememberScrollState()
    val rightListState = rememberLazyListState()

    LaunchedEffect(scrollToTopTrigger) {
        if (scrollToTopTrigger > 0) {
            leftScrollState.animateScrollTo(0)
            rightListState.animateScrollToItem(0)
        }
    }
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = adaptiveLayout.contentMaxWidth)
                .fillMaxSize()
                .padding(
                    start = adaptiveLayout.horizontalScreenPadding,
                    end = adaptiveLayout.horizontalScreenPadding,
                    top = 4.dp,
                    bottom = adaptiveLayout.verticalScreenPadding,
                ),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.38f)
                        .fillMaxHeight()
                        .verticalScroll(leftScrollState),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    CompanionStreakCard(
                        remainingSessionsToday = state.remainingSessionsToday,
                        isAllDoneToday = state.phase == TodayScreenPhase.ALL_DONE_TODAY,
                        weekDayStatuses = state.weekDayStatuses,
                        isExpandedSidePanel = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    state.recoverySnapshot?.let { snapshot ->
                        TodayRecoverySnapshotCard(
                            snapshot = snapshot,
                            onOpenProgress = { onIntent(TodayIntent.OpenProgress) },
                        )
                    }
                }
                LazyColumn(
                    state = rightListState,
                    modifier = Modifier
                        .weight(0.62f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 16.dp),
                ) {
                    items(
                        items = state.routines,
                        key = { it.identifier },
                        contentType = { "routine-summary" },
                    ) { routine ->
                        RoutineSummaryCard(
                            routine = routine,
                            onStartSession = { routineId ->
                                onIntent(TodayIntent.StartSession(routineId))
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    item(key = "today-practitioner-reminder", contentType = "reminder") {
                        TodayPractitionerReminderFooter(modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}

@Composable
private fun TodayStackedAdaptiveLayout(
    state: TodayState,
    adaptiveLayout: AdaptiveWindowLayout,
    onIntent: (TodayIntent) -> Unit,
    scrollToTopTrigger: Int,
    modifier: Modifier = Modifier,
) {
    val gridColumns = if (adaptiveLayout.isMultiColumnSupported && state.routines.size >= 2) 2 else 1
    val gridState = rememberLazyGridState()

    LaunchedEffect(scrollToTopTrigger) {
        if (scrollToTopTrigger > 0) {
            gridState.animateScrollToItem(0)
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(gridColumns),
            state = gridState,
            modifier = Modifier
                .widthIn(max = adaptiveLayout.contentMaxWidth)
                .fillMaxSize(),
            contentPadding = PaddingValues(
                start = adaptiveLayout.horizontalScreenPadding,
                end = adaptiveLayout.horizontalScreenPadding,
                top = 4.dp,
                bottom = adaptiveLayout.verticalScreenPadding,
            ),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            when (state.phase) {
                TodayScreenPhase.LOADING -> {
                    item(
                        key = "today-loading",
                        span = { GridItemSpan(maxLineSpan) },
                        contentType = "loading",
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            CalmLoadingPlaceholder(
                                label = stringResource(Res.string.loading_today_routines),
                                modifier = Modifier
                                    .widthIn(max = DefaultScreenMaxContentWidth)
                                    .fillMaxWidth(),
                            )
                        }
                    }
                }

                TodayScreenPhase.EMPTY_DAY_ONE -> {
                    item(
                        key = TODAY_EMPTY_KEY,
                        span = { GridItemSpan(maxLineSpan) },
                        contentType = "empty",
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            TodayEmptyStateCard(
                                onCreateFirstRoutine = { onIntent(TodayIntent.CreateFirstRoutine) },
                                modifier = Modifier
                                    .widthIn(max = DefaultScreenMaxContentWidth)
                                    .fillMaxWidth(),
                            )
                        }
                    }
                }

                TodayScreenPhase.ACTIVE_ROUTINES,
                TodayScreenPhase.ALL_DONE_TODAY,
                -> {
                    item(
                        key = TODAY_COMPANION_KEY,
                        span = { GridItemSpan(maxLineSpan) },
                        contentType = "companion",
                    ) {
                        CompanionStreakCard(
                            remainingSessionsToday = state.remainingSessionsToday,
                            isAllDoneToday = state.phase == TodayScreenPhase.ALL_DONE_TODAY,
                            weekDayStatuses = state.weekDayStatuses,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    items(
                        items = state.routines,
                        key = { it.identifier },
                        contentType = { "routine-summary" },
                    ) { routine ->
                        RoutineSummaryCard(
                            routine = routine,
                            onStartSession = { routineId ->
                                onIntent(TodayIntent.StartSession(routineId))
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    state.recoverySnapshot?.let { snapshot ->
                        item(
                            key = "today-recovery-snapshot",
                            span = { GridItemSpan(maxLineSpan) },
                            contentType = "snapshot",
                        ) {
                            TodayRecoverySnapshotCard(
                                snapshot = snapshot,
                                onOpenProgress = { onIntent(TodayIntent.OpenProgress) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }

                    item(
                        key = "today-practitioner-reminder",
                        span = { GridItemSpan(maxLineSpan) },
                        contentType = "reminder",
                    ) {
                        TodayPractitionerReminderFooter(modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}

@Composable
private fun TodayPractitionerReminderFooter(modifier: Modifier = Modifier) {
    val palette = LocalAppPalette.current

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = stringResource(Res.string.today_practitioner_reminder_title),
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                color = palette.textPrimary,
            )
            Text(
                text = stringResource(Res.string.today_practitioner_reminder_body),
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                color = palette.textMuted,
            )
        }
    }
}

@Composable
private fun TodayHeaderRow(
    greeting: TimeOfDayGreeting,
    streakDayCount: Int,
    onOpenSafetyNotice: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TodayGreetingTitleBlock(greeting = greeting)
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (streakDayCount > 0) {
                StreakBadge(streakDayCount = streakDayCount)
            }
            SafetyInformationButton(onClick = onOpenSafetyNotice)
        }
    }
}

@Composable
private fun TodayGreetingTitleBlock(greeting: TimeOfDayGreeting) {
    val palette = LocalAppPalette.current
    val greetingResource = when (greeting) {
        TimeOfDayGreeting.MORNING -> Res.string.today_greeting
        TimeOfDayGreeting.AFTERNOON -> Res.string.today_greeting_afternoon
        TimeOfDayGreeting.EVENING -> Res.string.today_greeting_evening
    }

    Column {
        Text(
            text = stringResource(Res.string.app_name),
            style = MaterialTheme.typography.headlineLarge,
            color = palette.textPrimary,
        )
        Text(
            text = stringResource(greetingResource),
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textMuted,
        )
    }
}

@Composable
private fun StreakBadge(streakDayCount: Int) {
    val palette = LocalAppPalette.current

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .background(palette.secondarySoft)
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Text(
            text = stringResource(Res.string.today_streak_badge, streakDayCount),
            style = MaterialTheme.typography.labelMedium,
            color = palette.secondary,
        )
    }
}

@Composable
private fun SafetyInformationButton(onClick: () -> Unit) {
    val palette = LocalAppPalette.current
    val description = stringResource(Res.string.today_safety_button_label)

    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(palette.surface)
            .border(1.dp, palette.border, CircleShape)
            .semantics { contentDescription = description }
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(18.dp)) {
            val strokePx = 1.8.dp.toPx()
            val radius = (size.minDimension - strokePx) * 0.5f
            val center = Offset(size.width * 0.5f, size.height * 0.5f)
            drawCircle(
                color = palette.primary,
                radius = radius,
                center = center,
                style = Stroke(width = strokePx),
            )
            drawCircle(
                color = palette.primary,
                radius = 1.15.dp.toPx(),
                center = Offset(center.x, size.height * 0.30f),
            )
            drawLine(
                color = palette.primary,
                start = Offset(center.x, size.height * 0.46f),
                end = Offset(center.x, size.height * 0.72f),
                strokeWidth = strokePx,
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
private fun TodayEmptyStateCard(
    onCreateFirstRoutine: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 44.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            CompanionFigure(
                pose = CompanionPose.Empty,
                modifier = Modifier.size(width = 172.dp, height = 138.dp),
            )
            Text(
                text = stringResource(Res.string.today_empty_title),
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp),
                color = palette.textPrimary,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(Res.string.today_empty_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textMuted,
                textAlign = TextAlign.Center,
            )
            Button(
                onClick = onCreateFirstRoutine,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.primary,
                    contentColor = palette.onPrimary,
                ),
                modifier = Modifier
                    .padding(top = 8.dp)
                    .fillMaxWidth()
                    .height(56.dp),
            ) {
                Text(
                    text = stringResource(Res.string.today_empty_build_action),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Preview(widthDp = 1194, heightDp = 834)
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
                        streakDayCount = 5,
                        remainingSessionsToday = 1,
                        weekDayStatuses = listOf(
                            WeekDayStatus.COMPLETED,
                            WeekDayStatus.COMPLETED,
                            WeekDayStatus.COMPLETED,
                            WeekDayStatus.COMPLETED,
                            WeekDayStatus.TODAY,
                            WeekDayStatus.INCOMPLETE,
                            WeekDayStatus.INCOMPLETE,
                        ),
                        routines = listOf(RoutineOverview.sampleLowerBackRecovery()),
                    ),
                    onIntent = {},
                )
            }
        }
    }
}
