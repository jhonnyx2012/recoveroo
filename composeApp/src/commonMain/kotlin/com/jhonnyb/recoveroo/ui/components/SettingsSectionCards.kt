package com.jhonnyb.recoveroo.ui.components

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhonnyb.recoveroo.domain.model.AppLanguage
import com.jhonnyb.recoveroo.domain.model.BackgroundAudioMode
import com.jhonnyb.recoveroo.domain.model.ColorThemePreference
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
import com.jhonnyb.recoveroo.generated.resources.settings_color_theme_coastal
import com.jhonnyb.recoveroo.generated.resources.settings_color_theme_label
import com.jhonnyb.recoveroo.generated.resources.settings_color_theme_lavender
import com.jhonnyb.recoveroo.generated.resources.settings_color_theme_meadow
import com.jhonnyb.recoveroo.generated.resources.settings_color_theme_terracotta
import com.jhonnyb.recoveroo.generated.resources.settings_display_mode_label
import com.jhonnyb.recoveroo.generated.resources.settings_language_english
import com.jhonnyb.recoveroo.generated.resources.settings_language_heading
import com.jhonnyb.recoveroo.generated.resources.settings_language_spanish
import com.jhonnyb.recoveroo.generated.resources.settings_language_subtitle
import com.jhonnyb.recoveroo.generated.resources.settings_theme_dark
import com.jhonnyb.recoveroo.generated.resources.settings_theme_light
import com.jhonnyb.recoveroo.generated.resources.settings_theme_system
import com.jhonnyb.recoveroo.ui.theme.AppColorTheme
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAdaptiveWindowLayout
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.appPaletteFor
import org.jetbrains.compose.resources.stringResource

private val SettingsOptionShape = RoundedCornerShape(18.dp)
private val ThemeSwatchShape = RoundedCornerShape(10.dp)
private val SegmentedControlHeight = 46.dp

@Composable
internal fun SettingsSectionCard(
    heading: String,
    subtitle: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalAppPalette.current
    val adaptiveLayout = LocalAdaptiveWindowLayout.current
    val cornerRadius = if (adaptiveLayout.isCompactHeight) 22.dp else 26.dp
    val horizontalPadding = if (adaptiveLayout.isCompactHeight) 16.dp else 18.dp
    val verticalPadding = if (adaptiveLayout.isCompactHeight) 15.dp else 18.dp
    val sectionSpacing = if (adaptiveLayout.isCompactHeight) 12.dp else 14.dp

    RecoverooSurfaceCard(
        cornerRadius = cornerRadius,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = horizontalPadding, vertical = verticalPadding),
            verticalArrangement = Arrangement.spacedBy(sectionSpacing),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = heading,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 18.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.2).sp,
                    ),
                    color = palette.textPrimary,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = palette.textMuted,
                )
            }
            content()
        }
    }
}

@Composable
internal fun AppearancePreferenceSection(
    selectedTheme: ThemePreference,
    selectedColorTheme: ColorThemePreference,
    onSelectTheme: (ThemePreference) -> Unit,
    onSelectColorTheme: (ColorThemePreference) -> Unit,
) {
    SettingsSectionCard(
        heading = stringResource(Res.string.settings_appearance_heading),
        subtitle = stringResource(Res.string.settings_appearance_subtitle),
    ) {
        AppearanceControlsContent(
            selectedTheme = selectedTheme,
            selectedColorTheme = selectedColorTheme,
            onSelectTheme = onSelectTheme,
            onSelectColorTheme = onSelectColorTheme,
        )
    }
}

@Composable
internal fun AppearanceControlsContent(
    selectedTheme: ThemePreference,
    selectedColorTheme: ColorThemePreference,
    onSelectTheme: (ThemePreference) -> Unit,
    onSelectColorTheme: (ColorThemePreference) -> Unit,
    singleRowSwatches: Boolean = false,
) {
    val palette = LocalAppPalette.current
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

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SettingsSubGroupLabel(text = stringResource(Res.string.settings_display_mode_label))
        AnimatedSegmentedControl(
            options = themeLabels,
            selectedIndex = themeOptions.indexOf(selectedTheme).coerceAtLeast(0),
            onSelect = { index -> onSelectTheme(themeOptions[index]) },
            height = SegmentedControlHeight,
            modifier = Modifier.fillMaxWidth(),
        )
    }

    HorizontalDivider(thickness = 1.dp, color = palette.border)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SettingsSubGroupLabel(text = stringResource(Res.string.settings_color_theme_label))
        ColorThemeSwatchGrid(
            selectedColorTheme = selectedColorTheme,
            onSelectColorTheme = onSelectColorTheme,
            singleRow = singleRowSwatches,
        )
    }
}

@Composable
private fun SettingsSubGroupLabel(text: String) {
    val palette = LocalAppPalette.current
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge.copy(
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
        ),
        color = palette.textPrimary,
    )
}

@Composable
private fun ColorThemeSwatchGrid(
    selectedColorTheme: ColorThemePreference,
    onSelectColorTheme: (ColorThemePreference) -> Unit,
    singleRow: Boolean = false,
) {
    if (singleRow) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ColorThemeSwatchTile(
                theme = ColorThemePreference.MEADOW,
                label = stringResource(Res.string.settings_color_theme_meadow),
                isSelected = selectedColorTheme == ColorThemePreference.MEADOW,
                onClick = { onSelectColorTheme(ColorThemePreference.MEADOW) },
                modifier = Modifier.weight(1f),
            )
            ColorThemeSwatchTile(
                theme = ColorThemePreference.TERRACOTTA,
                label = stringResource(Res.string.settings_color_theme_terracotta),
                isSelected = selectedColorTheme == ColorThemePreference.TERRACOTTA,
                onClick = { onSelectColorTheme(ColorThemePreference.TERRACOTTA) },
                modifier = Modifier.weight(1f),
            )
            ColorThemeSwatchTile(
                theme = ColorThemePreference.COASTAL,
                label = stringResource(Res.string.settings_color_theme_coastal),
                isSelected = selectedColorTheme == ColorThemePreference.COASTAL,
                onClick = { onSelectColorTheme(ColorThemePreference.COASTAL) },
                modifier = Modifier.weight(1f),
            )
            ColorThemeSwatchTile(
                theme = ColorThemePreference.LAVENDER,
                label = stringResource(Res.string.settings_color_theme_lavender),
                isSelected = selectedColorTheme == ColorThemePreference.LAVENDER,
                onClick = { onSelectColorTheme(ColorThemePreference.LAVENDER) },
                modifier = Modifier.weight(1f),
            )
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ColorThemeSwatchTile(
                    theme = ColorThemePreference.MEADOW,
                    label = stringResource(Res.string.settings_color_theme_meadow),
                    isSelected = selectedColorTheme == ColorThemePreference.MEADOW,
                    onClick = { onSelectColorTheme(ColorThemePreference.MEADOW) },
                    modifier = Modifier.weight(1f),
                )
                ColorThemeSwatchTile(
                    theme = ColorThemePreference.TERRACOTTA,
                    label = stringResource(Res.string.settings_color_theme_terracotta),
                    isSelected = selectedColorTheme == ColorThemePreference.TERRACOTTA,
                    onClick = { onSelectColorTheme(ColorThemePreference.TERRACOTTA) },
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ColorThemeSwatchTile(
                    theme = ColorThemePreference.COASTAL,
                    label = stringResource(Res.string.settings_color_theme_coastal),
                    isSelected = selectedColorTheme == ColorThemePreference.COASTAL,
                    onClick = { onSelectColorTheme(ColorThemePreference.COASTAL) },
                    modifier = Modifier.weight(1f),
                )
                ColorThemeSwatchTile(
                    theme = ColorThemePreference.LAVENDER,
                    label = stringResource(Res.string.settings_color_theme_lavender),
                    isSelected = selectedColorTheme == ColorThemePreference.LAVENDER,
                    onClick = { onSelectColorTheme(ColorThemePreference.LAVENDER) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun ColorThemeSwatchTile(
    theme: ColorThemePreference,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val previewPalette = remember(theme, palette.isDark) {
        appPaletteFor(theme = theme.toAppColorTheme(), darkTheme = palette.isDark)
    }
    val containerColor = if (isSelected) palette.primarySoft else palette.surfaceVariant
    val borderColor = if (isSelected) palette.primary else palette.border
    val labelColor = if (isSelected) palette.accentText else palette.textPrimary

    Row(
        modifier = modifier
            .heightIn(min = 54.dp)
            .clip(SettingsOptionShape)
            .background(containerColor)
            .border(1.5.dp, borderColor, SettingsOptionShape)
            .semantics { selected = isSelected }
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ColorThemeMiniSwatch(
            skyColor = previewPalette.primarySoft,
            hillColor = previewPalette.primary,
            dotColor = previewPalette.primaryBright,
            borderColor = previewPalette.border,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 14.5.sp,
                fontWeight = FontWeight.ExtraBold,
            ),
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (isSelected) {
            SettingsCheckBadge(
                containerColor = palette.primary,
                iconColor = palette.onPrimary,
                sizeDp = 20,
            )
        }
    }
}

@Composable
private fun ColorThemeMiniSwatch(
    skyColor: Color,
    hillColor: Color,
    dotColor: Color,
    borderColor: Color,
) {
    val hillPath = remember { Path() }
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(ThemeSwatchShape)
            .background(skyColor)
            .border(1.5.dp, borderColor, ThemeSwatchShape),
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            hillPath.reset()
            hillPath.moveTo(0f, h * 0.60f)
            hillPath.quadraticTo(w * 0.50f, h * 0.40f, w, h * 0.60f)
            hillPath.lineTo(w, h)
            hillPath.lineTo(0f, h)
            hillPath.close()
            drawPath(path = hillPath, color = hillColor, style = Fill)
            drawCircle(
                color = dotColor,
                radius = w * 0.12f,
                center = Offset(w * 0.70f, h * 0.30f),
            )
        }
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
            height = SegmentedControlHeight,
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
    val containerColor = if (isSelected) palette.primarySoft else palette.surfaceVariant
    val borderColor = if (isSelected) palette.primary else palette.border

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .clip(SettingsOptionShape)
            .background(containerColor)
            .border(1.5.dp, borderColor, SettingsOptionShape)
            .semantics { selected = isSelected }
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 13.dp),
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
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = palette.textPrimary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = palette.textMuted,
            )
        }
    }
}

@Composable
private fun SelectionIndicatorDot(isSelected: Boolean) {
    val palette = LocalAppPalette.current

    if (isSelected) {
        SettingsCheckBadge(
            containerColor = palette.primary,
            iconColor = palette.onPrimary,
            sizeDp = 24,
        )
    } else {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(palette.surface)
                .border(1.5.dp, palette.border, CircleShape),
        )
    }
}

@Composable
internal fun SettingsCheckBadge(
    containerColor: Color,
    iconColor: Color,
    sizeDp: Int,
) {
    val checkPath = remember { Path() }
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(containerColor),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size((sizeDp * 0.56f).dp)) {
            checkPath.reset()
            checkPath.moveTo(size.width * 0.16f, size.height * 0.54f)
            checkPath.lineTo(size.width * 0.42f, size.height * 0.78f)
            checkPath.lineTo(size.width * 0.86f, size.height * 0.24f)
            drawPath(
                path = checkPath,
                color = iconColor,
                style = Stroke(
                    width = 2.1.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )
        }
    }
}

private fun ColorThemePreference.toAppColorTheme(): AppColorTheme = when (this) {
    ColorThemePreference.MEADOW -> AppColorTheme.MEADOW
    ColorThemePreference.TERRACOTTA -> AppColorTheme.TERRACOTTA
    ColorThemePreference.COASTAL -> AppColorTheme.COASTAL
    ColorThemePreference.LAVENDER -> AppColorTheme.LAVENDER
}

@Preview(widthDp = 412)
@Composable
private fun AppearancePreferenceSectionPreview() {
    AppTheme {
        Surface(color = LocalAppPalette.current.canvas) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                AppearancePreferenceSection(
                    selectedTheme = ThemePreference.SYSTEM,
                    selectedColorTheme = ColorThemePreference.MEADOW,
                    onSelectTheme = {},
                    onSelectColorTheme = {},
                )
            }
        }
    }
}
