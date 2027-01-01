package com.jhonnyb.recoveroo.ui.dialogs

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.routine_editor_delete_dialog_body
import com.jhonnyb.recoveroo.generated.resources.routine_editor_delete_dialog_cancel
import com.jhonnyb.recoveroo.generated.resources.routine_editor_delete_dialog_confirm
import com.jhonnyb.recoveroo.generated.resources.routine_editor_delete_dialog_title
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

@Composable
fun DeleteRoutineConfirmationDialog(
    routineName: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    RecoverooConfirmationDialog(
        title = stringResource(Res.string.routine_editor_delete_dialog_title),
        body = stringResource(Res.string.routine_editor_delete_dialog_body, routineName),
        confirmLabel = stringResource(Res.string.routine_editor_delete_dialog_confirm),
        dismissLabel = stringResource(Res.string.routine_editor_delete_dialog_cancel),
        onConfirm = onConfirm,
        onDismiss = onDismiss,
    )
}

@Preview
@Composable
private fun DeleteRoutineConfirmationDialogPreview() {
    AppTheme {
        DeleteRoutineConfirmationDialog(
            routineName = "Lower Back Recovery",
            onDismiss = {},
            onConfirm = {},
        )
    }
}
