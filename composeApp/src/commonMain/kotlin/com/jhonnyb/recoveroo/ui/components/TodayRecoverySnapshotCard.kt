package com.jhonnyb.recoveroo.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhonnyb.recoveroo.domain.model.SessionLog
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.progress_pain_decimal
import com.jhonnyb.recoveroo.generated.resources.today_progress_snapshot_cta
import com.jhonnyb.recoveroo.generated.resources.today_progress_snapshot_label
import com.jhonnyb.recoveroo.generated.resources.today_progress_snapshot_sessions_only
import com.jhonnyb.recoveroo.generated.resources.today_progress_snapshot_sessions_pain
import com.jhonnyb.recoveroo.generated.resources.today_progress_snapshot_single_session
import com.jhonnyb.recoveroo.generated.resources.today_progress_snapshot_single_session_pain
import com.jhonnyb.recoveroo.presentation.today.TodayRecoverySnapshot
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.stringResource

@Composable
fun TodayRecoverySnapshotCard(
    snapshot: TodayRecoverySnapshot,
    onOpenProgress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val summaryText = formatRecoverySnapshotSummary(snapshot)

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(role = Role.Button, onClick = onOpenProgress),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = stringResource(Res.string.today_progress_snapshot_label),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                    ),
                    color = palette.textMuted,
                )
                Text(
                    text = summaryText,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = palette.textPrimary,
                )
                Text(
                    text = stringResource(Res.string.today_progress_snapshot_cta),
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                    color = palette.primary,
                )
            }
            if (snapshot.recentPainScores.isNotEmpty()) {
                MiniPainSparkBars(painScores = snapshot.recentPainScores)
            }
        }
    }
}

@Composable
private fun formatRecoverySnapshotSummary(snapshot: TodayRecoverySnapshot): String {
    val averageTenths = snapshot.averagePainScoreTenths
    if (averageTenths != null) {
        val formattedPain = stringResource(
            Res.string.progress_pain_decimal,
            averageTenths / 10,
            averageTenths % 10,
        )
        return if (snapshot.sessionsLastSevenDays == 1) {
            stringResource(Res.string.today_progress_snapshot_single_session_pain, formattedPain)
        } else {
            stringResource(
                Res.string.today_progress_snapshot_sessions_pain,
                snapshot.sessionsLastSevenDays,
                formattedPain,
            )
        }
    }
    return if (snapshot.sessionsLastSevenDays == 1) {
        stringResource(Res.string.today_progress_snapshot_single_session)
    } else {
        stringResource(Res.string.today_progress_snapshot_sessions_only, snapshot.sessionsLastSevenDays)
    }
}

@Composable
private fun MiniPainSparkBars(painScores: List<Int>) {
    val palette = LocalAppPalette.current
    val maxBarHeight = 36.dp

    Row(
        modifier = Modifier.height(maxBarHeight),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        painScores.forEachIndexed { index, score ->
            val clampedFraction = (score.toFloat() / SessionLog.MAXIMUM_PAIN_SCORE.toFloat())
                .coerceIn(0.18f, 1f)
            val isLatest = index == painScores.lastIndex
            Box(
                modifier = Modifier
                    .width(9.dp)
                    .height(maxBarHeight * clampedFraction)
                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                    .background(if (isLatest) palette.primary else palette.primarySoft),
            )
        }
    }
}

@Preview(widthDp = 360, heightDp = 120)
@Composable
private fun TodayRecoverySnapshotCardPreview() {
    AppTheme {
        TodayRecoverySnapshotCard(
            snapshot = TodayRecoverySnapshot(
                sessionsLastSevenDays = 5,
                averagePainScoreTenths = 28,
                recentPainScores = listOf(4, 3, 3, 2, 2),
            ),
            onOpenProgress = {},
            modifier = Modifier.padding(12.dp),
        )
    }
}
