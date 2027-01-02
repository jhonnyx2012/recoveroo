package com.jhonnyb.recoveroo.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhonnyb.recoveroo.domain.model.BodyArea
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_clear_search
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_filter_all
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_filter_selected
import com.jhonnyb.recoveroo.generated.resources.exercise_picker_search_placeholder
import com.jhonnyb.recoveroo.ui.theme.AdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.ProvideAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.WindowWidthTier
import com.jhonnyb.recoveroo.ui.theme.labelResource
import org.jetbrains.compose.resources.stringResource

private val SearchBoxShape = RoundedCornerShape(15.dp)
private val FilterChipShape = RoundedCornerShape(999.dp)

@Composable
fun ExercisePickerUtilityBar(
    searchQuery: String,
    selectedBodyArea: BodyArea?,
    showSelectedOnly: Boolean,
    selectedCount: Int,
    adaptiveLayout: AdaptiveWindowLayout,
    contentMaxWidth: Dp,
    onSearchQueryChange: (String) -> Unit,
    onSelectBodyArea: (BodyArea?) -> Unit,
    onToggleSelectedOnly: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val isCompactWidth = adaptiveLayout.widthTier == WindowWidthTier.COMPACT
    val isCompactHeight = adaptiveLayout.isCompactHeight
    val horizontalPadding = if (isCompactWidth) 14.dp else 22.dp
    val verticalPadding = if (isCompactHeight) 7.dp else 10.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.canvas)
            .padding(horizontal = horizontalPadding, vertical = verticalPadding),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = contentMaxWidth)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 7.dp else 9.dp),
        ) {
            ExerciseSearchField(
                query = searchQuery,
                isCompactHeight = isCompactHeight,
                onQueryChange = onSearchQueryChange,
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth(),
            )
            BodyAreaFilterRow(
                selectedBodyArea = selectedBodyArea,
                showSelectedOnly = showSelectedOnly,
                selectedCount = selectedCount,
                onSelectBodyArea = onSelectBodyArea,
                onToggleSelectedOnly = onToggleSelectedOnly,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
fun SearchMagnifierIcon(
    color: Color,
    iconSize: Int = 18,
) {
    Canvas(modifier = Modifier.size(iconSize.dp)) {
        val stroke = 2.dp.toPx()
        val circleRadius = size.minDimension * 0.31f
        val circleCenter = Offset(size.width * 0.44f, size.height * 0.44f)
        drawCircle(
            color = color,
            radius = circleRadius,
            center = circleCenter,
            style = Stroke(width = stroke),
        )
        drawLine(
            color = color,
            start = Offset(size.width * 0.68f, size.height * 0.68f),
            end = Offset(size.width * 0.88f, size.height * 0.88f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
private fun ExerciseSearchField(
    query: String,
    isCompactHeight: Boolean,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current

    Surface(
        shape = SearchBoxShape,
        color = palette.surface,
        border = BorderStroke(1.5.dp, palette.border),
        modifier = modifier.height(if (isCompactHeight) 42.dp else 46.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 14.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SearchMagnifierIcon(color = palette.textHint)
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = stringResource(Res.string.exercise_picker_search_placeholder),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = palette.textHint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary,
                    ),
                    cursorBrush = SolidColor(palette.primary),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (query.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(palette.surfaceVariant)
                        .clickable(role = Role.Button) { onQueryChange("") },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(Res.string.exercise_picker_clear_search),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        color = palette.textPrimary,
                    )
                }
            }
        }
    }
}

@Composable
private fun BodyAreaFilterRow(
    selectedBodyArea: BodyArea?,
    showSelectedOnly: Boolean,
    selectedCount: Int,
    onSelectBodyArea: (BodyArea?) -> Unit,
    onToggleSelectedOnly: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(key = "filter-all") {
            PickerFilterChip(
                label = stringResource(Res.string.exercise_picker_filter_all),
                isSelected = selectedBodyArea == null && !showSelectedOnly,
                onClick = { onSelectBodyArea(null) },
            )
        }
        if (selectedCount > 0) {
            item(key = "filter-selected") {
                PickerFilterChip(
                    label = stringResource(Res.string.exercise_picker_filter_selected, selectedCount),
                    isSelected = showSelectedOnly,
                    isTonalAccent = true,
                    onClick = onToggleSelectedOnly,
                )
            }
        }
        items(
            items = BodyArea.entries,
            key = { it.name },
        ) { bodyArea ->
            PickerFilterChip(
                label = stringResource(bodyArea.labelResource()),
                isSelected = selectedBodyArea == bodyArea && !showSelectedOnly,
                onClick = { onSelectBodyArea(bodyArea) },
            )
        }
    }
}

@Composable
private fun PickerFilterChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    isTonalAccent: Boolean = false,
) {
    val palette = LocalAppPalette.current
    val backgroundColor = when {
        isSelected -> palette.primary
        isTonalAccent -> palette.primarySoft
        else -> palette.surface
    }
    val borderColor = when {
        isSelected -> palette.primaryDeep
        isTonalAccent -> palette.secondaryPillBorder
        else -> palette.border
    }
    val textColor = when {
        isSelected -> palette.onPrimary
        isTonalAccent -> palette.accentText
        else -> palette.textMuted
    }

    Box(
        modifier = Modifier
            .clip(FilterChipShape)
            .background(backgroundColor)
            .border(1.5.dp, borderColor, FilterChipShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFeatureSettings = "tnum",
            ),
            color = textColor,
            maxLines = 1,
        )
    }
}

@Preview(widthDp = 420, heightDp = 120)
@Composable
private fun ExercisePickerUtilityBarPreview() {
    AppTheme {
        Surface(color = LocalAppPalette.current.canvas) {
            ProvideAdaptiveWindowLayout {
                ExercisePickerUtilityBar(
                    searchQuery = "",
                    selectedBodyArea = null,
                    showSelectedOnly = false,
                    selectedCount = 3,
                    adaptiveLayout = LocalAdaptiveWindowLayout.current,
                    contentMaxWidth = 1240.dp,
                    onSearchQueryChange = {},
                    onSelectBodyArea = {},
                    onToggleSelectedOnly = {},
                )
            }
        }
    }
}
