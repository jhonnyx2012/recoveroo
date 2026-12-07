package com.jhonnyb.recoveroo.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.app_name
import com.jhonnyb.recoveroo.platform.useReleaseGatedBottomSheetDrag
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

private val SheetCornerRadius = 18.dp
private val DragHandleWidth = 40.dp
private val DragHandleHeight = 4.dp
private val MinimumDismissDragDistance = 112.dp
private val MinimumFlingDragDistance = 36.dp
private val DismissFlingVelocityThreshold = 1200.dp
private val CancelUpwardFlingVelocityThreshold = 600.dp
private const val SHEET_HEIGHT_DISMISS_FRACTION = 0.28f

/**
 * Pure dismissal policy evaluated strictly on gesture release (never mid-drag).
 */
internal fun shouldDismissBottomSheetOnRelease(
    dragOffsetPx: Float,
    sheetHeightPx: Float,
    minDismissDistancePx: Float,
    minFlingDistancePx: Float,
    flingVelocityPxPerSec: Float,
    dismissVelocityThresholdPxPerSec: Float,
    cancelUpwardVelocityThresholdPxPerSec: Float,
): Boolean {
    if (dragOffsetPx <= 0f) return false
    if (flingVelocityPxPerSec <= -cancelUpwardVelocityThresholdPxPerSec) return false

    val proportionalThreshold = if (sheetHeightPx > 0f) {
        sheetHeightPx * SHEET_HEIGHT_DISMISS_FRACTION
    } else {
        minDismissDistancePx
    }
    val distanceThresholdPx = maxOf(minDismissDistancePx, proportionalThreshold)

    if (dragOffsetPx >= distanceThresholdPx) return true
    return dragOffsetPx >= minFlingDistancePx &&
        flingVelocityPxPerSec >= dismissVelocityThresholdPxPerSec
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecoverooModalBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    scrimColor: Color = BottomSheetDefaults.ScrimColor,
    sheetMaxWidth: Dp = BottomSheetDefaults.SheetMaxWidth,
    sheetHeightFraction: Float? = null,
    content: @Composable ColumnScope.(dismissAnimated: (afterDismiss: () -> Unit) -> Unit) -> Unit,
) {
    if (useReleaseGatedBottomSheetDrag) {
        ReleaseGatedModalBottomSheet(
            onDismissRequest = onDismissRequest,
            modifier = modifier,
            scrimColor = scrimColor,
            sheetMaxWidth = sheetMaxWidth,
            sheetHeightFraction = sheetHeightFraction,
            content = content,
        )
    } else {
        StandardModalBottomSheet(
            onDismissRequest = onDismissRequest,
            modifier = modifier,
            scrimColor = scrimColor,
            sheetMaxWidth = sheetMaxWidth,
            sheetHeightFraction = sheetHeightFraction,
            content = content,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StandardModalBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    scrimColor: Color = BottomSheetDefaults.ScrimColor,
    sheetMaxWidth: Dp = BottomSheetDefaults.SheetMaxWidth,
    sheetHeightFraction: Float? = null,
    content: @Composable ColumnScope.(dismissAnimated: (afterDismiss: () -> Unit) -> Unit) -> Unit,
) {
    val palette = LocalAppPalette.current
    val coroutineScope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var isDismissing by remember { mutableStateOf(false) }

    val dismissAnimated: (() -> Unit) -> Unit = { afterDismiss ->
        if (!isDismissing) {
            isDismissing = true
            coroutineScope.launch {
                try {
                    sheetState.hide()
                } finally {
                    afterDismiss()
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = {
            if (!isDismissing) {
                isDismissing = true
                onDismissRequest()
            }
        },
        sheetState = sheetState,
        sheetMaxWidth = sheetMaxWidth,
        shape = RoundedCornerShape(topStart = SheetCornerRadius, topEnd = SheetCornerRadius),
        containerColor = palette.canvas,
        scrimColor = scrimColor,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        dragHandle = { SheetDragHandlePill() },
        modifier = modifier,
    ) {
        if (sheetHeightFraction != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(sheetHeightFraction),
            ) {
                content(dismissAnimated)
            }
        } else {
            content(dismissAnimated)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReleaseGatedModalBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    scrimColor: Color = BottomSheetDefaults.ScrimColor,
    sheetMaxWidth: Dp = BottomSheetDefaults.SheetMaxWidth,
    sheetHeightFraction: Float? = null,
    content: @Composable ColumnScope.(dismissAnimated: (afterDismiss: () -> Unit) -> Unit) -> Unit,
) {
    val palette = LocalAppPalette.current
    val density = LocalDensity.current
    val coroutineScope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val dragOffsetPx = remember { Animatable(0f) }
    var sheetHeightPx by remember { mutableFloatStateOf(0f) }
    var isDismissing by remember { mutableStateOf(false) }

    val minDismissDistancePx = with(density) { MinimumDismissDragDistance.toPx() }
    val minFlingDistancePx = with(density) { MinimumFlingDragDistance.toPx() }
    val dismissVelocityThresholdPx = with(density) { DismissFlingVelocityThreshold.toPx() }
    val cancelUpwardVelocityThresholdPx = with(density) { CancelUpwardFlingVelocityThreshold.toPx() }

    val dismissAnimated: (() -> Unit) -> Unit = { afterDismiss ->
        if (!isDismissing) {
            isDismissing = true
            coroutineScope.launch {
                try {
                    sheetState.hide()
                } finally {
                    afterDismiss()
                }
            }
        }
    }

    val settleAfterRelease: (Float) -> Unit = { velocityY ->
        val shouldDismiss = shouldDismissBottomSheetOnRelease(
            dragOffsetPx = dragOffsetPx.value,
            sheetHeightPx = sheetHeightPx,
            minDismissDistancePx = minDismissDistancePx,
            minFlingDistancePx = minFlingDistancePx,
            flingVelocityPxPerSec = velocityY,
            dismissVelocityThresholdPxPerSec = dismissVelocityThresholdPx,
            cancelUpwardVelocityThresholdPxPerSec = cancelUpwardVelocityThresholdPx,
        )
        if (shouldDismiss) {
            dismissAnimated(onDismissRequest)
        } else {
            coroutineScope.launch {
                dragOffsetPx.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                )
            }
        }
    }

    val sheetNestedScrollConnection = remember(
        minDismissDistancePx,
        minFlingDistancePx,
        dismissVelocityThresholdPx,
        cancelUpwardVelocityThresholdPx,
    ) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source != NestedScrollSource.UserInput || isDismissing) return Offset.Zero
                val currentOffset = dragOffsetPx.value
                if (available.y < 0f && currentOffset > 0f) {
                    val newOffset = (currentOffset + available.y).coerceAtLeast(0f)
                    val consumedY = newOffset - currentOffset
                    coroutineScope.launch { dragOffsetPx.snapTo(newOffset) }
                    return Offset(x = 0f, y = consumedY)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (source != NestedScrollSource.UserInput || isDismissing) return Offset.Zero
                if (available.y > 0f) {
                    val newOffset = (dragOffsetPx.value + available.y).coerceAtLeast(0f)
                    coroutineScope.launch { dragOffsetPx.snapTo(newOffset) }
                    return Offset(x = 0f, y = available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (isDismissing) return available
                if (dragOffsetPx.value > 0f) {
                    settleAfterRelease(available.y)
                    return available
                }
                return Velocity.Zero
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = {
            if (!isDismissing) {
                isDismissing = true
                onDismissRequest()
            }
        },
        sheetState = sheetState,
        sheetMaxWidth = sheetMaxWidth,
        sheetGesturesEnabled = false,
        shape = RoundedCornerShape(topStart = SheetCornerRadius, topEnd = SheetCornerRadius),
        containerColor = palette.canvas,
        scrimColor = scrimColor,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        dragHandle = null,
        modifier = modifier.graphicsLayer {
            translationY = dragOffsetPx.value.coerceAtLeast(0f)
        },
    ) {
        val heightModifier = if (sheetHeightFraction != null) {
            Modifier.fillMaxHeight(sheetHeightFraction)
        } else {
            Modifier
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(heightModifier)
                .onSizeChanged { size -> sheetHeightPx = size.height.toFloat() }
                .nestedScroll(sheetNestedScrollConnection),
        ) {
            SheetDragHandleBar(
                onDragDelta = { deltaY ->
                    if (!isDismissing) {
                        val nextOffset = (dragOffsetPx.value + deltaY).coerceAtLeast(0f)
                        coroutineScope.launch { dragOffsetPx.snapTo(nextOffset) }
                    }
                },
                onDragEnd = settleAfterRelease,
            )
            content(dismissAnimated)
        }
    }
}

@Composable
private fun SheetDragHandlePill() {
    val palette = LocalAppPalette.current
    Box(
        modifier = Modifier
            .padding(top = 12.dp, bottom = 6.dp)
            .size(width = DragHandleWidth, height = DragHandleHeight)
            .clip(RoundedCornerShape(2.dp))
            .background(palette.border),
    )
}

@Composable
private fun SheetDragHandleBar(
    onDragDelta: (Float) -> Unit,
    onDragEnd: (Float) -> Unit,
) {
    val velocityTracker = remember { VelocityTracker() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { velocityTracker.resetTracking() },
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        velocityTracker.addPosition(change.uptimeMillis, change.position)
                        onDragDelta(dragAmount)
                    },
                    onDragEnd = {
                        val velocityY = velocityTracker.calculateVelocity().y
                        velocityTracker.resetTracking()
                        onDragEnd(velocityY)
                    },
                    onDragCancel = {
                        velocityTracker.resetTracking()
                        onDragEnd(0f)
                    },
                )
            }
            .padding(bottom = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        SheetDragHandlePill()
    }
}

@Preview(widthDp = 402, heightDp = 160)
@Composable
private fun RecoverooModalBottomSheetPreview() {
    AppTheme {
        Surface(
            shape = RoundedCornerShape(topStart = SheetCornerRadius, topEnd = SheetCornerRadius),
            color = LocalAppPalette.current.canvas,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                SheetDragHandleBar(onDragDelta = {}, onDragEnd = {})
                Text(
                    text = stringResource(Res.string.app_name),
                    color = LocalAppPalette.current.textPrimary,
                    modifier = Modifier.padding(20.dp),
                )
            }
        }
    }
}
