package com.jhonnyb.recoveroo.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.edit_exercise_close_action
import com.jhonnyb.recoveroo.generated.resources.routines_empty_subtitle
import com.jhonnyb.recoveroo.generated.resources.routines_empty_title
import com.jhonnyb.recoveroo.generated.resources.routines_new_action
import com.jhonnyb.recoveroo.generated.resources.routines_subtitle
import com.jhonnyb.recoveroo.generated.resources.routines_title
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.stringResource

/**
 * Standardized top-level tab screen container used across Today, Routines, Progress, and Settings.
 * Keeps the header anchored to the far-left edge on both phones and tablets while allowing
 * each screen's body content to center within its own readable max width.
 */
@Composable
fun RecoverooTabScreenScaffold(
    header: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val adaptiveLayout = LocalAdaptiveWindowLayout.current
    val bottomBarPadding = LocalBottomBarContentPadding.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Top + WindowInsetsSides.Horizontal,
                ),
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = adaptiveLayout.horizontalScreenPadding,
                    end = adaptiveLayout.horizontalScreenPadding,
                    top = adaptiveLayout.verticalScreenPadding,
                    bottom = 12.dp,
                ),
        ) {
            header()
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(bottom = bottomBarPadding),
            content = content,
        )
    }
}

/**
 * Standardized left-aligned header for all top-level screens (Today, Routines, Progress, Settings).
 */
@Composable
fun RecoverooScreenHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    trailingAction: (@Composable () -> Unit)? = null,
) {
    val palette = LocalAppPalette.current

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = if (trailingAction != null) 12.dp else 0.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                color = palette.textPrimary,
                modifier = Modifier.semantics { heading() },
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textMuted,
                )
            }
        }
        trailingAction?.invoke()
    }
}

/**
 * Standardized left-aligned header for all modal bottom sheets.
 * Never displays a Back button — dismissal is handled by swipe-down or optional close/action button.
 */
@Composable
fun RecoverooSheetHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    subtitleContent: (@Composable () -> Unit)? = null,
    trailingAction: (@Composable () -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
) {
    val palette = LocalAppPalette.current

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = palette.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() },
            )
            when {
                subtitleContent != null -> subtitleContent()
                !subtitle.isNullOrBlank() -> Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        when {
            trailingAction != null -> trailingAction()
            onDismiss != null -> RecoverooSheetCloseButton(onClick = onDismiss)
        }
    }
}

/**
 * Shared circular close (×) control for modal sheets with a full 48.dp touch target.
 */
@Composable
fun RecoverooSheetCloseButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    val palette = LocalAppPalette.current

    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .then(
                if (contentDescription != null) {
                    Modifier.semantics { this.contentDescription = contentDescription }
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(palette.surfaceVariant)
                .border(1.5.dp, palette.border, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(Res.string.edit_exercise_close_action),
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary,
            )
        }
    }
}

/**
 * Standardized centered empty-state card used consistently across main screens and sheets.
 */
@Composable
fun RecoverooEmptyStateCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    visual: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
) {
    val palette = LocalAppPalette.current

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            visual?.invoke()
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = palette.textPrimary,
                textAlign = TextAlign.Center,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textMuted,
                textAlign = TextAlign.Center,
            )
            action?.invoke()
        }
    }
}

@Preview(widthDp = 380, heightDp = 340)
@Composable
private fun RecoverooStandardLayoutPreview() {
    AppTheme {
        Surface(color = LocalAppPalette.current.canvas) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                RecoverooScreenHeader(
                    title = stringResource(Res.string.routines_title),
                    subtitle = stringResource(Res.string.routines_subtitle),
                    trailingAction = {
                        RecoverooTopBarActionButton(
                            text = stringResource(Res.string.routines_new_action),
                            onClick = {},
                        )
                    },
                )
                RecoverooEmptyStateCard(
                    title = stringResource(Res.string.routines_empty_title),
                    subtitle = stringResource(Res.string.routines_empty_subtitle),
                )
            }
        }
    }
}
