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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jhonnyb.recoveroo.domain.model.AppLanguage
import com.jhonnyb.recoveroo.domain.model.BackgroundAudioMode
import com.jhonnyb.recoveroo.domain.model.ThemePreference
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.settings_appearance_heading
import com.jhonnyb.recoveroo.generated.resources.settings_appearance_subtitle
import com.jhonnyb.recoveroo.generated.resources.settings_audio_ambient_subtitle
import com.jhonnyb.recoveroo.generated.resources.settings_audio_ambient_title
import com.jhonnyb.recoveroo.generated.resources.settings_audio_external_subtitle
import com.jhonnyb.recoveroo.generated.resources.settings_audio_external_title
import com.jhonnyb.recoveroo.generated.resources.settings_background_audio_heading
import com.jhonnyb.recoveroo.generated.resources.settings_background_audio_subtitle
import com.jhonnyb.recoveroo.generated.resources.settings_language_english
import com.jhonnyb.recoveroo.generated.resources.settings_language_heading
import com.jhonnyb.recoveroo.generated.resources.settings_language_spanish
import com.jhonnyb.recoveroo.generated.resources.settings_language_subtitle
import com.jhonnyb.recoveroo.generated.resources.settings_selected_indicator
import com.jhonnyb.recoveroo.generated.resources.settings_theme_dark
import com.jhonnyb.recoveroo.generated.resources.settings_theme_light
import com.jhonnyb.recoveroo.generated.resources.settings_theme_system
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SettingsSectionCard(
    heading: String,
    subtitle: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalAppPalette.current

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = heading,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textPrimary,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textMuted,
                )
            }
            content()
        }
    }
}

@Composable
internal fun ThemePreferenceSection(
    selectedTheme: ThemePreference,
    onSelectTheme: (ThemePreference) -> Unit,
) {
    val themeOptions = listOf(
        ThemePreference.SYSTEM,
        ThemePreference.LIGHT,
        ThemePreference.DARK,
    )
    val themeLabels = listOf(
        stringResource(Res.string.settings_theme_system),
        stringResource(Res.string.settings_theme_light),
        stringResource(Res.string.settings_theme_dark),
    )

    SettingsSectionCard(
        heading = stringResource(Res.string.settings_appearance_heading),
        subtitle = stringResource(Res.string.settings_appearance_subtitle),
    ) {
        AnimatedSegmentedControl(
            options = themeLabels,
            selectedIndex = themeOptions.indexOf(selectedTheme).coerceAtLeast(0),
            onSelect = { index -> onSelectTheme(themeOptions[index]) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
internal fun LanguagePreferenceSection(
    selectedLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
) {
    val languageOptions = listOf(
        AppLanguage.ENGLISH,
        AppLanguage.SPANISH,
    )
    val languageLabels = listOf(
        stringResource(Res.string.settings_language_english),
        stringResource(Res.string.settings_language_spanish),
    )

    SettingsSectionCard(
        heading = stringResource(Res.string.settings_language_heading),
        subtitle = stringResource(Res.string.settings_language_subtitle),
    ) {
        AnimatedSegmentedControl(
            options = languageLabels,
            selectedIndex = languageOptions.indexOf(selectedLanguage).coerceAtLeast(0),
            onSelect = { index -> onSelectLanguage(languageOptions[index]) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
internal fun BackgroundAudioSection(
    selectedMode: BackgroundAudioMode,
    onSelectMode: (BackgroundAudioMode) -> Unit,
) {
    SettingsSectionCard(
        heading = stringResource(Res.string.settings_background_audio_heading),
        subtitle = stringResource(Res.string.settings_background_audio_subtitle),
    ) {
        SelectableDescriptionRow(
            title = stringResource(Res.string.settings_audio_external_title),
            subtitle = stringResource(Res.string.settings_audio_external_subtitle),
            isSelected = selectedMode == BackgroundAudioMode.EXTERNAL_OR_SILENCE,
            onClick = { onSelectMode(BackgroundAudioMode.EXTERNAL_OR_SILENCE) },
        )
        SelectableDescriptionRow(
            title = stringResource(Res.string.settings_audio_ambient_title),
            subtitle = stringResource(Res.string.settings_audio_ambient_subtitle),
            isSelected = selectedMode == BackgroundAudioMode.BUILT_IN_CALM_AMBIENT,
            onClick = { onSelectMode(BackgroundAudioMode.BUILT_IN_CALM_AMBIENT) },
        )
    }
}

@Composable
private fun SelectableDescriptionRow(
    title: String,
    subtitle: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalAppPalette.current
    val containerColor = if (isSelected) palette.primarySoft else palette.canvas
    val borderColor = if (isSelected) palette.primary else palette.border

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(containerColor)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .semantics { selected = isSelected }
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SelectionIndicatorDot(isSelected = isSelected)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = palette.textPrimary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textMuted,
            )
        }
    }
}

@Composable
private fun SelectionIndicatorDot(isSelected: Boolean) {
    val palette = LocalAppPalette.current

    Box(
        modifier = Modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(if (isSelected) palette.primary else palette.surfaceVariant)
            .border(
                width = 1.dp,
                color = if (isSelected) palette.primary else palette.border,
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (isSelected) {
            Text(
                text = stringResource(Res.string.settings_selected_indicator),
                style = MaterialTheme.typography.labelSmall,
                color = palette.onPrimary,
            )
        }
    }
}

@Preview(widthDp = 412)
@Composable
private fun LanguagePreferenceSectionPreview() {
    AppTheme {
        Surface(color = LocalAppPalette.current.canvas) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                LanguagePreferenceSection(
                    selectedLanguage = AppLanguage.SPANISH,
                    onSelectLanguage = {},
                )
            }
        }
    }
}
