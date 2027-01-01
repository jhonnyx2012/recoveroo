package com.jhonnyb.recoveroo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.routine_editor_break_label
import com.jhonnyb.recoveroo.generated.resources.routine_editor_break_pill
import com.jhonnyb.recoveroo.generated.resources.routine_editor_daily_goal_label
import com.jhonnyb.recoveroo.generated.resources.routine_editor_daily_goal_pill
import com.jhonnyb.recoveroo.generated.resources.routine_editor_name_counter
import com.jhonnyb.recoveroo.generated.resources.routine_editor_name_label
import com.jhonnyb.recoveroo.generated.resources.routine_editor_name_placeholder
import com.jhonnyb.recoveroo.presentation.editor.RoutineEditorState
import com.jhonnyb.recoveroo.ui.theme.AdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.ProvideAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.WindowWidthTier
import org.jetbrains.compose.resources.stringResource

private const val NEAR_NAME_LIMIT_THRESHOLD = 32
private val InputWellShape = RoundedCornerShape(14.dp)

@Composable
fun RoutineSetupCard(
    routineName: String,
    dailyTargetCount: Int,
    breakDurationSeconds: Int,
    adaptiveLayout: AdaptiveWindowLayout,
    onNameChange: (String) -> Unit,
    onSelectDailyGoal: (Int) -> Unit,
    onSelectBreakDuration: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isCompactWidth = adaptiveLayout.widthTier == WindowWidthTier.COMPACT
    val isCompactHeight = adaptiveLayout.isCompactHeight
    val cardPadding = if (isCompactHeight) 14.dp else 16.dp
    val cardCornerRadius = if (isCompactHeight) 22.dp else 26.dp

    RecoverooSurfaceCard(
        cornerRadius = cardCornerRadius,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(cardPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when {
                adaptiveLayout.isExpandedWidth && !isCompactHeight -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        RoutineNameField(
                            name = routineName,
                            onNameChange = onNameChange,
                            modifier = Modifier.weight(1.45f),
                        )
                        DailyGoalField(
                            dailyTargetCount = dailyTargetCount,
                            onSelectDailyGoal = onSelectDailyGoal,
                            modifier = Modifier.weight(1f),
                        )
                        BreakDurationField(
                            breakDurationSeconds = breakDurationSeconds,
                            onSelectBreakDuration = onSelectBreakDuration,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                !isCompactWidth -> {
                    RoutineNameField(
                        name = routineName,
                        onNameChange = onNameChange,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        DailyGoalField(
                            dailyTargetCount = dailyTargetCount,
                            onSelectDailyGoal = onSelectDailyGoal,
                            modifier = Modifier.weight(1f),
                        )
                        BreakDurationField(
                            breakDurationSeconds = breakDurationSeconds,
                            onSelectBreakDuration = onSelectBreakDuration,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                else -> {
                    RoutineNameField(
                        name = routineName,
                        onNameChange = onNameChange,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    DailyGoalField(
                        dailyTargetCount = dailyTargetCount,
                        onSelectDailyGoal = onSelectDailyGoal,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    BreakDurationField(
                        breakDurationSeconds = breakDurationSeconds,
                        onSelectBreakDuration = onSelectBreakDuration,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
fun RoutineNameField(
    name: String,
    onNameChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    var isFocused by remember { mutableStateOf(false) }
    var textFieldValue by remember {
        mutableStateOf(TextFieldValue(text = name, selection = TextRange(name.length)))
    }
    if (textFieldValue.text != name) {
        val clampedCursor = textFieldValue.selection.end.coerceIn(0, name.length)
        textFieldValue = textFieldValue.copy(text = name, selection = TextRange(clampedCursor))
    }
    val isNearLimit = textFieldValue.text.length >= NEAR_NAME_LIMIT_THRESHOLD
    val borderColor = if (isFocused) palette.primary else palette.border

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.routine_editor_name_label),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = palette.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(
                    Res.string.routine_editor_name_counter,
                    textFieldValue.text.length,
                    RoutineEditorState.MAX_ROUTINE_NAME_LENGTH,
                ),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                ),
                color = if (isNearLimit) palette.secondary else palette.textHint,
                maxLines = 1,
                softWrap = false,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(InputWellShape)
                .background(palette.surfaceVariant)
                .border(1.5.dp, borderColor, InputWellShape)
                .padding(horizontal = 14.dp, vertical = 11.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (textFieldValue.text.isEmpty()) {
                Text(
                    text = stringResource(Res.string.routine_editor_name_placeholder),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = palette.textHint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            BasicTextField(
                value = textFieldValue,
                onValueChange = { updated ->
                    val clampedText = updated.text.take(RoutineEditorState.MAX_ROUTINE_NAME_LENGTH)
                    val clampedSelection = TextRange(
                        start = updated.selection.start.coerceIn(0, clampedText.length),
                        end = updated.selection.end.coerceIn(0, clampedText.length),
                    )
                    textFieldValue = updated.copy(text = clampedText, selection = clampedSelection)
                    onNameChange(clampedText)
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.None,
                    imeAction = ImeAction.Done,
                ),
                textStyle = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary,
                ),
                cursorBrush = SolidColor(palette.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { focusState -> isFocused = focusState.isFocused },
            )
        }
    }
}

@Composable
private fun DailyGoalField(
    dailyTargetCount: Int,
    onSelectDailyGoal: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = stringResource(Res.string.routine_editor_daily_goal_label),
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
            ),
            color = palette.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        val options = RoutineEditorState.DAILY_GOAL_OPTIONS.map { option ->
            stringResource(Res.string.routine_editor_daily_goal_pill, option)
        }
        AnimatedSegmentedControl(
            options = options,
            selectedIndex = RoutineEditorState.DAILY_GOAL_OPTIONS.indexOf(dailyTargetCount).coerceAtLeast(0),
            onSelect = { index -> onSelectDailyGoal(RoutineEditorState.DAILY_GOAL_OPTIONS[index]) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun BreakDurationField(
    breakDurationSeconds: Int,
    onSelectBreakDuration: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = stringResource(Res.string.routine_editor_break_label),
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
            ),
            color = palette.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        val options = RoutineEditorState.BREAK_DURATION_OPTIONS.map { option ->
            stringResource(Res.string.routine_editor_break_pill, option)
        }
        AnimatedSegmentedControl(
            options = options,
            selectedIndex = RoutineEditorState.BREAK_DURATION_OPTIONS.indexOf(breakDurationSeconds).coerceAtLeast(0),
            onSelect = { index -> onSelectBreakDuration(RoutineEditorState.BREAK_DURATION_OPTIONS[index]) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Preview(widthDp = 960, heightDp = 150)
@Composable
private fun RoutineSetupCardPreview() {
    AppTheme {
        Surface(color = LocalAppPalette.current.canvas) {
            ProvideAdaptiveWindowLayout {
                RoutineSetupCard(
                    routineName = "Lower Back Recovery",
                    dailyTargetCount = 2,
                    breakDurationSeconds = 8,
                    adaptiveLayout = LocalAdaptiveWindowLayout.current,
                    onNameChange = {},
                    onSelectDailyGoal = {},
                    onSelectBreakDuration = {},
                    modifier = Modifier.padding(14.dp),
                )
            }
        }
    }
}
