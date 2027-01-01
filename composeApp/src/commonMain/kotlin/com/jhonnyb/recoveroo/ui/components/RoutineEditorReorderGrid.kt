package com.jhonnyb.recoveroo.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector2D
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.zIndex
import com.jhonnyb.recoveroo.domain.model.BodyArea
import com.jhonnyb.recoveroo.domain.model.ExerciseExecutionMode
import com.jhonnyb.recoveroo.presentation.editor.EditableRoutineExerciseUiModel
import com.jhonnyb.recoveroo.ui.animation.ExerciseMediaKeys
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.hypot

private val FourColumnBreakpoint = 920.dp
private val ThreeColumnBreakpoint = 680.dp
private val TwoColumnBreakpoint = 460.dp
private val GridSpacing = 12.dp
private val AutoScrollEdgeZone = 88.dp
private val MaxAutoScrollSpeedPerSecond = 820.dp
private const val MIN_AUTO_SCROLL_SPEED_FACTOR = 0.25f
private const val DRAGGING_CARD_SCALE = 1.04f
private const val DRAGGING_CARD_Z_INDEX = 24f
private const val MAX_FRAME_DELTA_MS = 48L
private const val POSITION_CHANGE_EPSILON_PX = 1f

private val PlacementSpringSpec = spring<Offset>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMediumLow,
)

internal fun resolveRoutineEditorGridColumns(availableWidth: Dp): Int = when {
    availableWidth >= FourColumnBreakpoint -> 4
    availableWidth >= ThreeColumnBreakpoint -> 3
    availableWidth >= TwoColumnBreakpoint -> 2
    else -> 1
}

@Composable
fun RoutineEditorReorderGrid(
    exercises: List<EditableRoutineExerciseUiModel>,
    playingPreviewItemId: String?,
    onTogglePreview: (String) -> Unit,
    onEditExercise: (String) -> Unit,
    onRemoveExercise: (String) -> Unit,
    onReorder: (fromIndex: Int, toIndex: Int) -> Unit,
    modifier: Modifier = Modifier,
    scrollState: ScrollState? = null,
    viewportBoundsProvider: (() -> Rect?)? = null,
) {
    val density = LocalDensity.current
    val coroutineScope = rememberCoroutineScope()
    val itemBoundsInGridById = remember { mutableMapOf<String, Rect>() }
    val placementAnimsById = remember { mutableMapOf<String, Animatable<Offset, AnimationVector2D>>() }
    val pendingOldTopLeftById = remember { mutableMapOf<String, Offset>() }
    val pendingDropOffsetsById = remember { mutableMapOf<String, Offset>() }

    val currentExercises by rememberUpdatedState(exercises)
    val currentOnReorder by rememberUpdatedState(onReorder)
    val currentViewportProvider by rememberUpdatedState(viewportBoundsProvider)

    var gridCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var draggingItemId by remember { mutableStateOf<String?>(null) }
    var settlingItemId by remember { mutableStateOf<String?>(null) }
    var dragOriginIndex by remember { mutableStateOf<Int?>(null) }
    var dropTargetIndex by remember { mutableStateOf<Int?>(null) }
    var draggedPointerInRoot by remember { mutableStateOf<Offset?>(null) }
    var draggedVisualCenterInGrid by remember { mutableStateOf<Offset?>(null) }
    var dragTranslationX by remember { mutableFloatStateOf(0f) }
    var dragTranslationY by remember { mutableFloatStateOf(0f) }

    val edgeZonePx = with(density) { AutoScrollEdgeZone.toPx() }
    val maxSpeedPxPerSec = with(density) { MaxAutoScrollSpeedPerSecond.toPx() }

    LaunchedEffect(draggingItemId, scrollState) {
        if (draggingItemId == null || scrollState == null) return@LaunchedEffect
        var lastFrameMs = withFrameMillis { it }
        while (draggingItemId != null) {
            val frameMs = withFrameMillis { it }
            val dtSec = ((frameMs - lastFrameMs).coerceIn(0L, MAX_FRAME_DELTA_MS)) / 1_000f
            lastFrameMs = frameMs

            val viewport = currentViewportProvider?.invoke()
            val pointerInRoot = draggedPointerInRoot
            if (viewport != null && pointerInRoot != null && dtSec > 0f) {
                val topThreshold = viewport.top + edgeZonePx
                val bottomThreshold = viewport.bottom - edgeZonePx
                val scrollStep = when {
                    pointerInRoot.y < topThreshold && scrollState.value > 0 -> {
                        val proximity = ((topThreshold - pointerInRoot.y) / edgeZonePx).coerceIn(0f, 1f)
                        val speed = maxSpeedPxPerSec *
                            (MIN_AUTO_SCROLL_SPEED_FACTOR + (1f - MIN_AUTO_SCROLL_SPEED_FACTOR) * proximity)
                        -speed * dtSec
                    }

                    pointerInRoot.y > bottomThreshold && scrollState.value < scrollState.maxValue -> {
                        val proximity = ((pointerInRoot.y - bottomThreshold) / edgeZonePx).coerceIn(0f, 1f)
                        val speed = maxSpeedPxPerSec *
                            (MIN_AUTO_SCROLL_SPEED_FACTOR + (1f - MIN_AUTO_SCROLL_SPEED_FACTOR) * proximity)
                        speed * dtSec
                    }

                    else -> 0f
                }

                if (scrollStep != 0f) {
                    val consumed = scrollState.scrollBy(scrollStep)
                    if (consumed != 0f) {
                        dragTranslationY += consumed
                        val nextCenterInGrid = draggedVisualCenterInGrid?.let { center ->
                            Offset(center.x, center.y + consumed)
                        }
                        if (nextCenterInGrid != null) {
                            draggedVisualCenterInGrid = nextCenterInGrid
                            dropTargetIndex = findDropTargetIndex(
                                draggedCenterInGrid = nextCenterInGrid,
                                exercises = currentExercises,
                                itemBoundsInGridById = itemBoundsInGridById,
                            ) ?: dropTargetIndex
                        }
                    }
                }
            }
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .onGloballyPositioned { coordinates ->
                gridCoordinates = coordinates
            },
    ) {
        val columnCount = resolveRoutineEditorGridColumns(maxWidth)
        val rows = remember(exercises, columnCount) {
            exercises.chunked(columnCount)
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(GridSpacing),
        ) {
            rows.forEachIndexed { rowIndex, rowItems ->
                val rowContainsElevated = (draggingItemId != null && rowItems.any { it.id == draggingItemId }) ||
                    (settlingItemId != null && rowItems.any { it.id == settlingItemId })

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .zIndex(if (rowContainsElevated) DRAGGING_CARD_Z_INDEX else 0f),
                    horizontalArrangement = Arrangement.spacedBy(GridSpacing),
                ) {
                    rowItems.forEachIndexed { columnIndex, exercise ->
                        val flatIndex = rowIndex * columnCount + columnIndex
                        val isDragging = draggingItemId == exercise.id
                        val isDropTarget = dropTargetIndex == flatIndex &&
                            draggingItemId != null &&
                            !isDragging

                        key(exercise.id) {
                            val placementAnim = remember(exercise.id) {
                                placementAnimsById.getOrPut(exercise.id) {
                                    Animatable(Offset.Zero, Offset.VectorConverter)
                                }
                            }

                            val dragHandleModifier = if (exercises.size > 1) {
                                Modifier.pointerInput(exercise.id) {
                                    detectDragGestures(
                                        onDragStart = {
                                            val startIndex = currentExercises.indexOfFirst { it.id == exercise.id }
                                            if (startIndex >= 0) {
                                                val boundsInGrid = itemBoundsInGridById[exercise.id]
                                                val gridOrigin = gridCoordinates?.takeIf { it.isAttached }?.positionInRoot()
                                                draggingItemId = exercise.id
                                                dragOriginIndex = startIndex
                                                dropTargetIndex = startIndex
                                                dragTranslationX = 0f
                                                dragTranslationY = 0f
                                                draggedVisualCenterInGrid = boundsInGrid?.center
                                                draggedPointerInRoot = if (boundsInGrid != null && gridOrigin != null) {
                                                    gridOrigin + boundsInGrid.center
                                                } else {
                                                    null
                                                }
                                            }
                                        },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            dragTranslationX += dragAmount.x
                                            dragTranslationY += dragAmount.y
                                            draggedPointerInRoot = draggedPointerInRoot?.plus(dragAmount)
                                            val nextCenter = draggedVisualCenterInGrid?.plus(dragAmount)
                                            draggedVisualCenterInGrid = nextCenter
                                            if (nextCenter != null) {
                                                dropTargetIndex = findDropTargetIndex(
                                                    draggedCenterInGrid = nextCenter,
                                                    exercises = currentExercises,
                                                    itemBoundsInGridById = itemBoundsInGridById,
                                                ) ?: dropTargetIndex
                                            }
                                        },
                                        onDragEnd = {
                                            val from = dragOriginIndex
                                            val to = dropTargetIndex
                                            val releaseOffset = Offset(dragTranslationX, dragTranslationY)
                                            draggingItemId = null
                                            dragOriginIndex = null
                                            dropTargetIndex = null
                                            draggedPointerInRoot = null
                                            draggedVisualCenterInGrid = null
                                            dragTranslationX = 0f
                                            dragTranslationY = 0f
                                            if (from != null && to != null && from != to) {
                                                pendingOldTopLeftById.clear()
                                                itemBoundsInGridById.forEach { (id, rect) ->
                                                    pendingOldTopLeftById[id] = rect.topLeft
                                                }
                                                pendingDropOffsetsById[exercise.id] = releaseOffset
                                                settlingItemId = exercise.id
                                                currentOnReorder(from, to)
                                            } else {
                                                settlingItemId = exercise.id
                                                coroutineScope.launch(start = CoroutineStart.UNDISPATCHED) {
                                                    placementAnim.snapTo(releaseOffset)
                                                    placementAnim.animateTo(Offset.Zero, PlacementSpringSpec)
                                                    if (settlingItemId == exercise.id) settlingItemId = null
                                                }
                                            }
                                        },
                                        onDragCancel = {
                                            val releaseOffset = Offset(dragTranslationX, dragTranslationY)
                                            draggingItemId = null
                                            dragOriginIndex = null
                                            dropTargetIndex = null
                                            draggedPointerInRoot = null
                                            draggedVisualCenterInGrid = null
                                            dragTranslationX = 0f
                                            dragTranslationY = 0f
                                            settlingItemId = exercise.id
                                            coroutineScope.launch(start = CoroutineStart.UNDISPATCHED) {
                                                placementAnim.snapTo(releaseOffset)
                                                placementAnim.animateTo(Offset.Zero, PlacementSpringSpec)
                                                if (settlingItemId == exercise.id) settlingItemId = null
                                            }
                                        },
                                    )
                                }
                            } else {
                                Modifier
                            }

                            RoutineEditorExerciseCard(
                                orderNumber = flatIndex + 1,
                                exercise = exercise,
                                isPlaying = playingPreviewItemId == exercise.id,
                                onTogglePreview = { onTogglePreview(exercise.id) },
                                onEdit = { onEditExercise(exercise.id) },
                                onRemove = {
                                    pendingOldTopLeftById.clear()
                                    itemBoundsInGridById.forEach { (id, rect) ->
                                        pendingOldTopLeftById[id] = rect.topLeft
                                    }
                                    onRemoveExercise(exercise.id)
                                },
                                dragHandleModifier = dragHandleModifier,
                                isDragging = isDragging,
                                isDropTarget = isDropTarget,
                                modifier = Modifier
                                    .weight(1f)
                                    .zIndex(
                                        if (isDragging || settlingItemId == exercise.id) {
                                            DRAGGING_CARD_Z_INDEX
                                        } else {
                                            0f
                                        },
                                    )
                                    .onGloballyPositioned { coordinates ->
                                        val parentCoords = gridCoordinates
                                        if (parentCoords != null && parentCoords.isAttached && coordinates.isAttached) {
                                            val topLeftInGrid = parentCoords.localPositionOf(coordinates, Offset.Zero)
                                            itemBoundsInGridById[exercise.id] = Rect(
                                                offset = topLeftInGrid,
                                                size = coordinates.size.toSize(),
                                            )
                                            val oldTopLeft = pendingOldTopLeftById.remove(exercise.id)
                                            if (oldTopLeft != null && !isDragging) {
                                                val dropOffset = pendingDropOffsetsById.remove(exercise.id) ?: Offset.Zero
                                                val delta = (oldTopLeft + dropOffset) - topLeftInGrid
                                                if (abs(delta.x) > POSITION_CHANGE_EPSILON_PX ||
                                                    abs(delta.y) > POSITION_CHANGE_EPSILON_PX
                                                ) {
                                                    coroutineScope.launch(start = CoroutineStart.UNDISPATCHED) {
                                                        placementAnim.snapTo(delta)
                                                        placementAnim.animateTo(Offset.Zero, PlacementSpringSpec)
                                                        if (settlingItemId == exercise.id) settlingItemId = null
                                                    }
                                                } else if (settlingItemId == exercise.id) {
                                                    settlingItemId = null
                                                }
                                            }
                                        }
                                    }
                                    .graphicsLayer {
                                        if (isDragging) {
                                            translationX = dragTranslationX
                                            translationY = dragTranslationY
                                            scaleX = DRAGGING_CARD_SCALE
                                            scaleY = DRAGGING_CARD_SCALE
                                        } else {
                                            val animOffset = placementAnim.value
                                            translationX = animOffset.x
                                            translationY = animOffset.y
                                        }
                                    },
                            )
                        }
                    }
                    repeat(columnCount - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

private fun findDropTargetIndex(
    draggedCenterInGrid: Offset,
    exercises: List<EditableRoutineExerciseUiModel>,
    itemBoundsInGridById: Map<String, Rect>,
): Int? {
    exercises.forEachIndexed { index, item ->
        val bounds = itemBoundsInGridById[item.id]
        if (bounds != null && bounds.contains(draggedCenterInGrid)) {
            return index
        }
    }
    var closestIndex: Int? = null
    var closestDistance = Float.MAX_VALUE
    exercises.forEachIndexed { index, item ->
        val bounds = itemBoundsInGridById[item.id] ?: return@forEachIndexed
        val distance = hypot(
            (draggedCenterInGrid.x - bounds.center.x).toDouble(),
            (draggedCenterInGrid.y - bounds.center.y).toDouble(),
        ).toFloat()
        if (distance < closestDistance) {
            closestDistance = distance
            closestIndex = index
        }
    }
    return closestIndex
}

@Preview(widthDp = 1040, heightDp = 300)
@Composable
private fun RoutineEditorReorderGridPreview() {
    AppTheme {
        Surface(color = LocalAppPalette.current.surface) {
            RoutineEditorReorderGrid(
                exercises = listOf(
                    EditableRoutineExerciseUiModel(
                        id = "p-1",
                        exerciseId = "ex-cat-cow",
                        name = "Cat-Cow",
                        bodyArea = BodyArea.LOWER_BACK,
                        isBilateral = false,
                        mode = ExerciseExecutionMode.REPETITIONS,
                        targetRepetitions = 8,
                        sets = 2,
                        holdSeconds = 3,
                        repetitionPaceSeconds = 5,
                        mediaKey = ExerciseMediaKeys.CAT_COW,
                    ),
                    EditableRoutineExerciseUiModel(
                        id = "p-2",
                        exerciseId = "ex-bird-dog",
                        name = "Bird Dog",
                        bodyArea = BodyArea.CORE,
                        isBilateral = true,
                        mode = ExerciseExecutionMode.REPETITIONS,
                        targetRepetitions = 8,
                        sets = 2,
                        holdSeconds = 3,
                        repetitionPaceSeconds = 5,
                        mediaKey = ExerciseMediaKeys.BIRD_DOG,
                    ),
                    EditableRoutineExerciseUiModel(
                        id = "p-3",
                        exerciseId = "ex-glute-bridge",
                        name = "Glute Bridge",
                        bodyArea = BodyArea.HIPS_GLUTES,
                        isBilateral = false,
                        mode = ExerciseExecutionMode.REPETITIONS,
                        targetRepetitions = 10,
                        sets = 2,
                        holdSeconds = 3,
                        repetitionPaceSeconds = 5,
                        mediaKey = ExerciseMediaKeys.GLUTE_BRIDGE,
                    ),
                    EditableRoutineExerciseUiModel(
                        id = "p-4",
                        exerciseId = "ex-childs-pose",
                        name = "Child's Pose",
                        bodyArea = BodyArea.LOWER_BACK,
                        isBilateral = false,
                        mode = ExerciseExecutionMode.TIMED_HOLD,
                        targetRepetitions = 1,
                        sets = 1,
                        holdSeconds = 45,
                        repetitionPaceSeconds = 30,
                        mediaKey = ExerciseMediaKeys.CHILDS_POSE,
                    ),
                ),
                playingPreviewItemId = "p-1",
                onTogglePreview = {},
                onEditExercise = {},
                onRemoveExercise = {},
                onReorder = { _, _ -> },
                modifier = Modifier.padding(14.dp),
            )
        }
    }
}
