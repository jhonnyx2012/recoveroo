package com.jhonnyb.recoveroo.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.routine_editor_delete_action
import com.jhonnyb.recoveroo.generated.resources.routine_editor_delete_dialog_cancel
import com.jhonnyb.recoveroo.generated.resources.routine_editor_save_action
import com.jhonnyb.recoveroo.generated.resources.routines_edit_action
import com.jhonnyb.recoveroo.generated.resources.today_start_session
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.stringResource

val StandardActionButtonHeight: Dp = 48.dp
val TopBarActionButtonHeight: Dp = 40.dp
private val StandardButtonRadius: Dp = 14.dp
private val CompactButtonRadius: Dp = 12.dp

@Composable
fun RecoverooPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = StandardActionButtonHeight,
) {
    val palette = LocalAppPalette.current

    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(StandardButtonRadius),
        colors = ButtonDefaults.buttonColors(
            containerColor = palette.primary,
            contentColor = palette.onPrimary,
            disabledContainerColor = palette.surfaceVariant,
            disabledContentColor = palette.textMuted,
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
        modifier = modifier.height(height),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun RecoverooSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = StandardActionButtonHeight,
) {
    val palette = LocalAppPalette.current

    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(StandardButtonRadius),
        border = BorderStroke(1.dp, palette.border),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = palette.surfaceVariant,
            contentColor = palette.textPrimary,
            disabledContainerColor = palette.surface,
            disabledContentColor = palette.textMuted,
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
        modifier = modifier.height(height),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun RecoverooDestructiveButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    filled: Boolean = false,
    height: Dp = StandardActionButtonHeight,
) {
    val palette = LocalAppPalette.current

    if (filled) {
        Button(
            onClick = onClick,
            enabled = enabled,
            shape = RoundedCornerShape(StandardButtonRadius),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.secondary,
                contentColor = palette.onPrimary,
                disabledContainerColor = palette.surfaceVariant,
                disabledContentColor = palette.textMuted,
            ),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
            modifier = modifier.height(height),
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            enabled = enabled,
            shape = RoundedCornerShape(StandardButtonRadius),
            border = BorderStroke(1.dp, palette.secondary.copy(alpha = 0.45f)),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = palette.secondarySoft,
                contentColor = palette.secondary,
                disabledContainerColor = palette.surface,
                disabledContentColor = palette.textMuted,
            ),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
            modifier = modifier.height(height),
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun RecoverooTopBarActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val palette = LocalAppPalette.current

    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(CompactButtonRadius),
        colors = ButtonDefaults.buttonColors(
            containerColor = palette.primary,
            contentColor = palette.onPrimary,
            disabledContainerColor = palette.surfaceVariant,
            disabledContentColor = palette.textMuted,
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        modifier = modifier.height(TopBarActionButtonHeight),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
        )
    }
}

@Composable
fun RecoverooGhostButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentColor: Color = LocalAppPalette.current.textMuted,
) {
    TextButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(CompactButtonRadius),
        colors = ButtonDefaults.textButtonColors(
            contentColor = contentColor,
            disabledContentColor = LocalAppPalette.current.textMuted.copy(alpha = 0.5f),
        ),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        modifier = modifier.height(TopBarActionButtonHeight),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp),
            maxLines = 1,
        )
    }
}

@Preview(widthDp = 360, heightDp = 320)
@Composable
private fun RecoverooActionButtonsPreview() {
    AppTheme {
        Surface(color = LocalAppPalette.current.canvas) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                RecoverooPrimaryButton(
                    text = stringResource(Res.string.today_start_session),
                    onClick = {},
                    modifier = Modifier.fillMaxWidth(),
                )
                RecoverooSecondaryButton(
                    text = stringResource(Res.string.routines_edit_action),
                    onClick = {},
                    modifier = Modifier.fillMaxWidth(),
                )
                RecoverooDestructiveButton(
                    text = stringResource(Res.string.routine_editor_delete_action),
                    onClick = {},
                    modifier = Modifier.fillMaxWidth(),
                )
                RecoverooTopBarActionButton(
                    text = stringResource(Res.string.routine_editor_save_action),
                    onClick = {},
                )
                RecoverooGhostButton(
                    text = stringResource(Res.string.routine_editor_delete_dialog_cancel),
                    onClick = {},
                )
            }
        }
    }
}
