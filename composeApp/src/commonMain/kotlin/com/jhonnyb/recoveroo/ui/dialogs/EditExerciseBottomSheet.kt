package com.jhonnyb.recoveroo.ui.dialogs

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhonnyb.recoveroo.domain.model.BodyArea
import com.jhonnyb.recoveroo.domain.model.ExerciseEquipment
import com.jhonnyb.recoveroo.domain.model.ExerciseExecutionMode
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_add_short_action
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_close_content_description
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_how_to_title
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_movement_label
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_note_optional_badge
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_note_placeholder
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_note_title
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_remove_action
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_remove_short_action
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_save_short_action
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_starting_position_label
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_subtitle_bilateral
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_subtitle_unilateral
import com.jhonnyb.recoveroo.generated.resources.exercise_preview_breathing_label
import com.jhonnyb.recoveroo.presentation.editor.ExerciseEditDraft
import com.jhonnyb.recoveroo.presentation.editor.ExerciseVariantOptionUiModel
import com.jhonnyb.recoveroo.ui.animation.ExerciseCopyCatalog
import com.jhonnyb.recoveroo.ui.animation.ExerciseMediaKeys
import com.jhonnyb.recoveroo.ui.animation.localizedExerciseTitle
import com.jhonnyb.recoveroo.ui.components.EditExerciseDosageCard
import com.jhonnyb.recoveroo.ui.components.EditExercisePreviewCard
import com.jhonnyb.recoveroo.ui.components.LocalSheetTopBarDragModifier
import com.jhonnyb.recoveroo.ui.components.RecoverooModalBottomSheet
import com.jhonnyb.recoveroo.ui.components.RecoverooSheetCloseButton
import com.jhonnyb.recoveroo.ui.components.RecoverooSurfaceCard
import com.jhonnyb.recoveroo.ui.components.RecoverooTopBarPrimaryPill
import com.jhonnyb.recoveroo.ui.components.RecoverooTrashIcon
import com.jhonnyb.recoveroo.ui.theme.AdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.ProvideAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.WindowWidthTier
import com.jhonnyb.recoveroo.ui.theme.labelResource
import org.jetbrains.compose.resources.stringResource

private val SheetContentMaxWidth = 1140.dp
private val SingleColumnMaxWidth = 560.dp
private val PillShape = RoundedCornerShape(999.dp)
private val RecessedWellShape = RoundedCornerShape(16.dp)
private const val REMOVE_BORDER_ALPHA = 0.35f

@Composable
fun EditExerciseBottomSheet(
    draft: ExerciseEditDraft,
    isAlreadyInRoutine: Boolean,
    isVoiceGuideAvailable: Boolean = false,
    onSpeakVoiceCue: (String) -> Unit = {},
    onStopVoiceCue: () -> Unit = {},
    onSelectVariant: (String) -> Unit = {},
    onAdjustRepetitions: (Int) -> Unit,
    onAdjustSets: (Int) -> Unit,
    onAdjustHoldSeconds: (Int) -> Unit,
    onAdjustRepetitionPaceSeconds: (Int) -> Unit,
    onUpdatePractitionerNote: (String) -> Unit,
    onSave: () -> Unit,
    onRemove: () -> Unit,
    onDismiss: () -> Unit,
) {
    val adaptiveLayout = LocalAdaptiveWindowLayout.current

    RecoverooModalBottomSheet(
        onDismissRequest = {
            onStopVoiceCue()
            onDismiss()
        },
        sheetMaxWidth = adaptiveLayout.modalSheetMaxWidth,
        sheetHeightFraction = adaptiveLayout.modalSheetHeightFraction,
        allowContentScrollDismiss = false,
    ) { dismissAnimated ->
        EditExerciseSheetContent(
            draft = draft,
            isAlreadyInRoutine = isAlreadyInRoutine,
            isVoiceGuideAvailable = isVoiceGuideAvailable,
            onSpeakVoiceCue = onSpeakVoiceCue,
            onStopVoiceCue = onStopVoiceCue,
            onSelectVariant = onSelectVariant,
            onAdjustRepetitions = onAdjustRepetitions,
            onAdjustSets = onAdjustSets,
            onAdjustHoldSeconds = onAdjustHoldSeconds,
            onAdjustRepetitionPaceSeconds = onAdjustRepetitionPaceSeconds,
            onUpdatePractitionerNote = onUpdatePractitionerNote,
            onDismiss = {
                onStopVoiceCue()
                dismissAnimated(onDismiss)
            },
            onSave = {
                onStopVoiceCue()
                dismissAnimated(onSave)
            },
            onRemove = {
                onStopVoiceCue()
                dismissAnimated(onRemove)
            },
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
internal fun EditExerciseSheetContent(
    draft: ExerciseEditDraft,
    isAlreadyInRoutine: Boolean = true,
    isVoiceGuideAvailable: Boolean = false,
    onSpeakVoiceCue: (String) -> Unit = {},
    onStopVoiceCue: () -> Unit = {},
    onSelectVariant: (String) -> Unit = {},
    onAdjustRepetitions: (Int) -> Unit = {},
    onAdjustSets: (Int) -> Unit = {},
    onAdjustHoldSeconds: (Int) -> Unit = {},
    onAdjustRepetitionPaceSeconds: (Int) -> Unit = {},
    onUpdatePractitionerNote: (String) -> Unit = {},
    onDismiss: () -> Unit = {},
    onSave: () -> Unit = {},
    onRemove: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val adaptiveLayout = LocalAdaptiveWindowLayout.current
    val palette = LocalAppPalette.current
    val copy = remember(draft.mediaKey) { ExerciseCopyCatalog.resolveOrNull(draft.mediaKey) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
    ) {
        EditExercisePinnedTopBar(
            draft = draft,
            isAlreadyInRoutine = isAlreadyInRoutine,
            adaptiveLayout = adaptiveLayout,
            onClose = onDismiss,
            onRemove = onRemove,
            onSave = onSave,
        )
        HorizontalDivider(thickness = 1.5.dp, color = palette.border)
        EditExerciseScrollBody(
            draft = draft,
            copy = copy,
            adaptiveLayout = adaptiveLayout,
            isVoiceGuideAvailable = isVoiceGuideAvailable,
            onSpeakVoiceCue = onSpeakVoiceCue,
            onStopVoiceCue = onStopVoiceCue,
            onSelectVariant = onSelectVariant,
            onAdjustRepetitions = onAdjustRepetitions,
            onAdjustSets = onAdjustSets,
            onAdjustHoldSeconds = onAdjustHoldSeconds,
            onAdjustRepetitionPaceSeconds = onAdjustRepetitionPaceSeconds,
            onUpdatePractitionerNote = onUpdatePractitionerNote,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        )
    }
}

@Composable
private fun EditExercisePinnedTopBar(
    draft: ExerciseEditDraft,
    isAlreadyInRoutine: Boolean,
    adaptiveLayout: AdaptiveWindowLayout,
    onClose: () -> Unit,
    onRemove: () -> Unit,
    onSave: () -> Unit,
) {
    val palette = LocalAppPalette.current
    val isCompactWidth = adaptiveLayout.widthTier == WindowWidthTier.COMPACT
    val isCompactHeight = adaptiveLayout.isCompactHeight
    val horizontalPadding = if (isCompactWidth) 14.dp else 22.dp
    val verticalPadding = if (isCompactHeight) 6.dp else 8.dp
    val areaLabel = stringResource(draft.bodyArea.labelResource())
    val subtitleText = stringResource(
        if (draft.isBilateral) {
            Res.string.edit_exercise_subtitle_bilateral
        } else {
            Res.string.edit_exercise_subtitle_unilateral
        },
        areaLabel,
    )
    val topBarDragModifier = LocalSheetTopBarDragModifier.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(topBarDragModifier)
            .background(palette.canvas)
            .padding(horizontal = horizontalPadding, vertical = verticalPadding),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RecoverooSheetCloseButton(
            onClick = onClose,
            contentDescription = stringResource(Res.string.edit_exercise_close_content_description),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = localizedExerciseTitle(
                    mediaKey = draft.mediaKey,
                    fallbackName = draft.name,
                ),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = if (isCompactHeight) 17.sp else if (isCompactWidth) 19.sp else 21.sp,
                    fontWeight = FontWeight.Black,
                    lineHeight = if (isCompactHeight) 20.sp else 23.sp,
                ),
                color = palette.textPrimary,
                maxLines = if (isCompactHeight) 1 else 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = subtitleText,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = if (isCompactHeight) 13.sp else 14.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = palette.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isAlreadyInRoutine) {
                QuietRemoveButton(
                    showLabel = !isCompactWidth,
                    onClick = onRemove,
                )
            }
            RecoverooTopBarPrimaryPill(
                text = stringResource(
                    if (isAlreadyInRoutine) {
                        Res.string.edit_exercise_save_short_action
                    } else {
                        Res.string.edit_exercise_add_short_action
                    },
                ),
                onClick = onSave,
            )
        }
    }
}

@Composable
private fun QuietRemoveButton(
    showLabel: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalAppPalette.current
    val removeDescription = stringResource(Res.string.edit_exercise_remove_action)

    Box(
        modifier = Modifier
            .height(48.dp)
            .clip(PillShape)
            .semantics { contentDescription = removeDescription }
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .height(40.dp)
                .clip(PillShape)
                .background(palette.secondarySoft)
                .border(1.5.dp, palette.secondary.copy(alpha = REMOVE_BORDER_ALPHA), PillShape)
                .padding(horizontal = if (showLabel) 14.dp else 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RecoverooTrashIcon(color = palette.secondary)
            if (showLabel) {
                Text(
                    text = stringResource(Res.string.edit_exercise_remove_short_action),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = palette.secondary,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun EditExerciseScrollBody(
    draft: ExerciseEditDraft,
    copy: com.jhonnyb.recoveroo.ui.animation.ExerciseCopyResources?,
    adaptiveLayout: AdaptiveWindowLayout,
    isVoiceGuideAvailable: Boolean,
    onSpeakVoiceCue: (String) -> Unit,
    onStopVoiceCue: () -> Unit,
    onSelectVariant: (String) -> Unit,
    onAdjustRepetitions: (Int) -> Unit,
    onAdjustSets: (Int) -> Unit,
    onAdjustHoldSeconds: (Int) -> Unit,
    onAdjustRepetitionPaceSeconds: (Int) -> Unit,
    onUpdatePractitionerNote: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isCompactWidth = adaptiveLayout.widthTier == WindowWidthTier.COMPACT
    val isCompactHeight = adaptiveLayout.isCompactHeight
    val useTwoColumns = adaptiveLayout.useTwoPaneLayout && !isCompactHeight
    val horizontalPadding = if (isCompactWidth) 14.dp else 22.dp
    val verticalPadding = if (isCompactHeight) 10.dp else 14.dp
    val cardSpacing = if (isCompactHeight) 12.dp else 14.dp
    val stageHeight = when {
        isCompactHeight -> 150.dp
        useTwoColumns -> 224.dp
        else -> 192.dp
    }

    Box(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = horizontalPadding, vertical = verticalPadding),
        contentAlignment = Alignment.TopCenter,
    ) {
        if (useTwoColumns) {
            Row(
                modifier = Modifier
                    .widthIn(max = SheetContentMaxWidth)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    modifier = Modifier.weight(1.05f),
                    verticalArrangement = Arrangement.spacedBy(cardSpacing),
                ) {
                    EditExercisePreviewCard(
                        draft = draft,
                        copy = copy,
                        stageHeight = stageHeight,
                        isCompactHeight = false,
                        isVoiceGuideAvailable = isVoiceGuideAvailable,
                        onSpeakVoiceCue = onSpeakVoiceCue,
                        onStopVoiceCue = onStopVoiceCue,
                        onSelectVariant = onSelectVariant,
                    )
                    if (copy != null) {
                        ExerciseHowToCard(
                            setupText = stringResource(copy.setupInstruction),
                            movementText = stringResource(copy.steadyFormCue),
                            breathingText = stringResource(copy.breathingCue),
                            isCompactHeight = false,
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(0.95f),
                    verticalArrangement = Arrangement.spacedBy(cardSpacing),
                ) {
                    EditExerciseDosageCard(
                        draft = draft,
                        isCompactHeight = false,
                        onAdjustRepetitions = onAdjustRepetitions,
                        onAdjustSets = onAdjustSets,
                        onAdjustHoldSeconds = onAdjustHoldSeconds,
                        onAdjustRepetitionPaceSeconds = onAdjustRepetitionPaceSeconds,
                    )
                    PractitionerNoteCard(
                        note = draft.practitionerNote,
                        isCompactHeight = false,
                        onNoteChange = onUpdatePractitionerNote,
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .widthIn(max = SingleColumnMaxWidth)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(cardSpacing),
            ) {
                EditExercisePreviewCard(
                    draft = draft,
                    copy = copy,
                    stageHeight = stageHeight,
                    isCompactHeight = isCompactHeight,
                    isVoiceGuideAvailable = isVoiceGuideAvailable,
                    onSpeakVoiceCue = onSpeakVoiceCue,
                    onStopVoiceCue = onStopVoiceCue,
                    onSelectVariant = onSelectVariant,
                )
                EditExerciseDosageCard(
                    draft = draft,
                    isCompactHeight = isCompactHeight,
                    onAdjustRepetitions = onAdjustRepetitions,
                    onAdjustSets = onAdjustSets,
                    onAdjustHoldSeconds = onAdjustHoldSeconds,
                    onAdjustRepetitionPaceSeconds = onAdjustRepetitionPaceSeconds,
                )
                PractitionerNoteCard(
                    note = draft.practitionerNote,
                    isCompactHeight = isCompactHeight,
                    onNoteChange = onUpdatePractitionerNote,
                )
                if (copy != null) {
                    ExerciseHowToCard(
                        setupText = stringResource(copy.setupInstruction),
                        movementText = stringResource(copy.steadyFormCue),
                        breathingText = stringResource(copy.breathingCue),
                        isCompactHeight = isCompactHeight,
                    )
                }
            }
        }
    }
}

@Composable
private fun PractitionerNoteCard(
    note: String,
    isCompactHeight: Boolean,
    onNoteChange: (String) -> Unit,
) {
    val palette = LocalAppPalette.current

    RecoverooSurfaceCard(
        cornerRadius = if (isCompactHeight) 20.dp else 24.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (isCompactHeight) 12.dp else 15.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.edit_exercise_note_title),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = palette.textPrimary,
                )
                Text(
                    text = stringResource(Res.string.edit_exercise_note_optional_badge),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = palette.textMuted,
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RecessedWellShape)
                    .background(palette.surfaceVariant)
                    .border(1.5.dp, palette.border, RecessedWellShape)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
            ) {
                if (note.isEmpty()) {
                    Text(
                        text = stringResource(Res.string.edit_exercise_note_placeholder),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = palette.textHint,
                    )
                }
                BasicTextField(
                    value = note,
                    onValueChange = onNoteChange,
                    minLines = 2,
                    maxLines = 4,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textPrimary,
                    ),
                    cursorBrush = SolidColor(palette.primary),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun ExerciseHowToCard(
    setupText: String,
    movementText: String,
    breathingText: String,
    isCompactHeight: Boolean,
) {
    val palette = LocalAppPalette.current

    RecoverooSurfaceCard(
        cornerRadius = if (isCompactHeight) 20.dp else 24.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (isCompactHeight) 12.dp else 15.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(Res.string.edit_exercise_how_to_title),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = palette.textPrimary,
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RecessedWellShape)
                    .background(palette.surfaceVariant)
                    .border(1.dp, palette.border, RecessedWellShape)
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp),
            ) {
                GuidanceRow(
                    label = stringResource(Res.string.edit_exercise_starting_position_label),
                    body = setupText,
                    accent = true,
                )
                HorizontalDivider(thickness = 1.dp, color = palette.border)
                GuidanceRow(
                    label = stringResource(Res.string.edit_exercise_movement_label),
                    body = movementText,
                    accent = true,
                )
                HorizontalDivider(thickness = 1.dp, color = palette.border)
                GuidanceRow(
                    label = stringResource(Res.string.exercise_preview_breathing_label),
                    body = breathingText,
                    accent = false,
                )
            }
        }
    }
}

@Composable
private fun GuidanceRow(
    label: String,
    body: String,
    accent: Boolean,
) {
    val palette = LocalAppPalette.current

    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (accent) palette.primary else palette.textHint),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = if (accent) palette.accentText else palette.textMuted,
            )
        }
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 14.5.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 20.sp,
            ),
            color = if (accent) palette.textPrimary else palette.textMuted,
        )
    }
}

@Preview(widthDp = 412, heightDp = 860)
@Composable
private fun EditExerciseBottomSheetPreview() {
    AppTheme {
        Surface(
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            color = LocalAppPalette.current.canvas,
        ) {
            ProvideAdaptiveWindowLayout {
                EditExerciseSheetContent(
                    draft = ExerciseEditDraft(
                        itemId = "preview-1",
                        exerciseId = "ex-glute-bridge",
                        name = "Glute Bridge",
                        bodyArea = BodyArea.HIPS_GLUTES,
                        isBilateral = false,
                        mode = ExerciseExecutionMode.REPETITIONS,
                        targetRepetitions = 10,
                        sets = 2,
                        holdSeconds = 3,
                        repetitionPaceSeconds = 5,
                        practitionerNote = "Press gently through heels.",
                        mediaKey = ExerciseMediaKeys.GLUTE_BRIDGE,
                        familyId = "fam-glute-bridge",
                        requiredEquipment = listOf(ExerciseEquipment.FLOOR_MAT),
                        availableVariants = listOf(
                            ExerciseVariantOptionUiModel(
                                exerciseId = "ex-glute-bridge",
                                mediaKey = ExerciseMediaKeys.GLUTE_BRIDGE,
                                fallbackName = "Glute Bridge",
                                variantLabel = "Standard",
                            ),
                            ExerciseVariantOptionUiModel(
                                exerciseId = "ex-hamstring-bridge",
                                mediaKey = ExerciseMediaKeys.HAMSTRING_BRIDGE,
                                fallbackName = "Hamstring Bridge",
                                variantLabel = "Hamstring",
                            ),
                        ),
                    ),
                    isAlreadyInRoutine = true,
                    isVoiceGuideAvailable = true,
                )
            }
        }
    }
}
