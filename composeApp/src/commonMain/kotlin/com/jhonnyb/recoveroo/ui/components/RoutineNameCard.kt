package com.jhonnyb.recoveroo.ui.components

import androidx.compose.foundation.BorderStroke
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
import com.jhonnyb.recoveroo.generated.resources.routine_editor_name_counter
import com.jhonnyb.recoveroo.generated.resources.routine_editor_name_label
import com.jhonnyb.recoveroo.generated.resources.routine_editor_name_placeholder
import com.jhonnyb.recoveroo.presentation.editor.RoutineEditorState
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.stringResource

private const val NEAR_NAME_LIMIT_THRESHOLD = 32

@Composable
fun RoutineNameCard(
    name: String,
    onNameChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    var textFieldValue by remember {
        mutableStateOf(TextFieldValue(text = name, selection = TextRange(name.length)))
    }
    if (textFieldValue.text != name) {
        val clampedCursor = textFieldValue.selection.end.coerceIn(0, name.length)
        textFieldValue = textFieldValue.copy(text = name, selection = TextRange(clampedCursor))
    }
    val isNearLimit = textFieldValue.text.length >= NEAR_NAME_LIMIT_THRESHOLD

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.routine_editor_name_label),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = palette.textPrimary,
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
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontFeatureSettings = "tnum",
                    ),
                    color = if (isNearLimit) palette.secondary else palette.textMuted,
                    maxLines = 1,
                    softWrap = false,
                )
            }
            Box(modifier = Modifier.fillMaxWidth()) {
                if (textFieldValue.text.isEmpty()) {
                    Text(
                        text = stringResource(Res.string.routine_editor_name_placeholder),
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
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
                        fontSize = 18.sp,
                        color = palette.textPrimary,
                    ),
                    cursorBrush = SolidColor(palette.primary),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Preview(widthDp = 360, heightDp = 100)
@Composable
private fun RoutineNameCardPreview() {
    AppTheme {
        RoutineNameCard(
            name = "Lower Back Recovery",
            onNameChange = {},
            modifier = Modifier.padding(12.dp),
        )
    }
}
