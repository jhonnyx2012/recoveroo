package com.jhonnyb.recoveroo.ui.dialogs

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.routine_editor_discard_dialog_body
import com.jhonnyb.recoveroo.generated.resources.routine_editor_discard_dialog_confirm
import com.jhonnyb.recoveroo.generated.resources.routine_editor_discard_dialog_keep
import com.jhonnyb.recoveroo.generated.resources.routine_editor_discard_dialog_title
import com.jhonnyb.recoveroo.ui.components.RecoverooDestructiveButton
import com.jhonnyb.recoveroo.ui.components.RecoverooGhostButton
import com.jhonnyb.recoveroo.ui.components.TopBarActionButtonHeight
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.stringResource

/**
 * Shared destructive confirmation dialog (delete routine, discard unsaved changes, etc.).
 */
@Composable
fun RecoverooConfirmationDialog(
    title: String,
    body: String,
    confirmLabel: String,
    dismissLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalAppPalette.current

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(22.dp),
        containerColor = palette.surface,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = palette.textPrimary,
            )
        },
        text = {
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textMuted,
            )
        },
        dismissButton = {
            RecoverooGhostButton(
                text = dismissLabel,
                onClick = onDismiss,
            )
        },
        confirmButton = {
            RecoverooDestructiveButton(
                text = confirmLabel,
                onClick = onConfirm,
                filled = true,
                height = TopBarActionButtonHeight,
            )
        },
    )
}

@Preview
@Composable
private fun RecoverooConfirmationDialogPreview() {
    AppTheme {
        RecoverooConfirmationDialog(
            title = stringResource(Res.string.routine_editor_discard_dialog_title),
            body = stringResource(Res.string.routine_editor_discard_dialog_body),
            confirmLabel = stringResource(Res.string.routine_editor_discard_dialog_confirm),
            dismissLabel = stringResource(Res.string.routine_editor_discard_dialog_keep),
            onConfirm = {},
            onDismiss = {},
        )
    }
}
