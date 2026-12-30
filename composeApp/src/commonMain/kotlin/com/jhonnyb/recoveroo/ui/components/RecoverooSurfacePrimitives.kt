package com.jhonnyb.recoveroo.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.today_header_subtitle
import com.jhonnyb.recoveroo.generated.resources.today_practitioner_reminder_title
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.stringResource

private val DefaultSurfaceCardRadius: Dp = 26.dp
private const val INFO_RING_RADIUS_FRACTION = 0.46f
private const val INFO_DOT_Y_FRACTION = 0.31f
private const val INFO_STEM_START_Y_FRACTION = 0.46f
private const val INFO_STEM_END_Y_FRACTION = 0.72f
private const val DARK_SURFACE_ALPHA = 0.90f
private const val LIGHT_SURFACE_ALPHA = 0.94f

@Composable
fun RecoverooSurfaceCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = DefaultSurfaceCardRadius,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalAppPalette.current
    val shape = RoundedCornerShape(cornerRadius)
    val clickableModifier = if (onClick != null) {
        Modifier
            .clip(shape)
            .clickable(role = Role.Button, onClick = onClick)
    } else {
        Modifier
    }

    Surface(
        shape = shape,
        color = palette.surface,
        border = BorderStroke(1.5.dp, palette.border),
        shadowElevation = 0.dp,
        modifier = modifier.then(clickableModifier),
    ) {
        Column(content = content)
    }
}

@Composable
fun RecoverooSafetyInfoButton(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val tint = palette.accentText
    val surfaceAlpha = if (palette.isDark) DARK_SURFACE_ALPHA else LIGHT_SURFACE_ALPHA

    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .semantics {
                this.contentDescription = contentDescription
                this.role = Role.Button
            }
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(palette.surface.copy(alpha = surfaceAlpha))
                .border(1.5.dp, palette.border, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(16.dp)) {
                val stroke = 1.7.dp.toPx()
                val centerX = size.width * 0.5f
                drawCircle(
                    color = tint,
                    radius = size.minDimension * INFO_RING_RADIUS_FRACTION,
                    style = Stroke(width = stroke),
                )
                drawCircle(
                    color = tint,
                    radius = 1.05.dp.toPx(),
                    center = Offset(centerX, size.height * INFO_DOT_Y_FRACTION),
                )
                drawLine(
                    color = tint,
                    start = Offset(centerX, size.height * INFO_STEM_START_Y_FRACTION),
                    end = Offset(centerX, size.height * INFO_STEM_END_Y_FRACTION),
                    strokeWidth = stroke,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round,
                )
            }
        }
    }
}

@Preview(widthDp = 340, heightDp = 110)
@Composable
private fun RecoverooSurfacePrimitivesPreview() {
    AppTheme {
        Surface(color = LocalAppPalette.current.canvas) {
            RecoverooSurfaceCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(Res.string.today_header_subtitle),
                        style = MaterialTheme.typography.titleMedium,
                        color = LocalAppPalette.current.textPrimary,
                    )
                    RecoverooSafetyInfoButton(
                        onClick = {},
                        contentDescription = stringResource(Res.string.today_practitioner_reminder_title),
                    )
                }
            }
        }
    }
}
