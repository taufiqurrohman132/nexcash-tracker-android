package com.monic.app.feature.settings.presentation.main.component

import androidx.annotation.StringRes
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.ModeNight
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.monic.app.R
import com.monic.app.core.component.FormField
import com.monic.app.core.component.IconCircular
import com.monic.app.feature.settings.domain.model.AppThemeMode
import com.monic.app.ui.theme.AccentAmber
import com.monic.app.ui.theme.AccentEmerald
import com.monic.app.ui.theme.AccentIndigo
import com.monic.app.ui.theme.AccentRose
import com.monic.app.ui.theme.AccentSunsetCoral
import com.monic.app.ui.theme.AccentTeal
import com.monic.app.ui.theme.AccentViolet
import com.monic.app.ui.theme.NexCashApplicationTheme
import com.monic.app.ui.theme.PrimaryBlue

/**
 * Bottom sheet pilih tema & warna aksen.
 *
 * Keduanya memanggil callback **tanpa menutup sheet** — pengguna bebas membandingkan
 * beberapa warna, dan penutupan sepenuhnya milik layar pemanggil lewat
 * `SettingsEvent.OnThemeSheetDismiss`.
 */

private class ThemeOption(
    val mode: AppThemeMode,
    val icon: ImageVector,
    @StringRes val labelRes: Int,
)

private val ThemeOptions = listOf(
    ThemeOption(AppThemeMode.LIGHT, Icons.Outlined.LightMode, R.string.settings_theme_light),
    ThemeOption(AppThemeMode.DARK, Icons.Outlined.ModeNight, R.string.settings_theme_dark),
    ThemeOption(AppThemeMode.SYSTEM, Icons.Outlined.Smartphone, R.string.settings_theme_system),
)

private class ColorOption(val color: Color, @StringRes val labelRes: Int)

/**
 * Pilihan warna aksen terkurasi untuk Light & Dark Mode yang sesuai untuk
 * target pengguna anak muda, profesional, dan keluarga.
 * [PrimaryBlue] didahulukan karena merupakan warna bawaan aplikasi.
 */
private val ColorOptions = listOf(
    ColorOption(PrimaryBlue, R.string.settings_color_primary),
    ColorOption(AccentEmerald, R.string.settings_color_emerald),
    ColorOption(AccentViolet, R.string.settings_color_violet),
    ColorOption(AccentSunsetCoral, R.string.settings_color_coral),
    ColorOption(AccentTeal, R.string.settings_color_teal),
    ColorOption(AccentAmber, R.string.settings_color_amber),
    ColorOption(AccentRose, R.string.settings_color_rose),
    ColorOption(AccentIndigo, R.string.settings_color_indigo),
)

@Composable
fun ThemeColorSheet(
    onThemeClick: (AppThemeMode) -> Unit,
    onColorClick: (Color) -> Unit,
    themeMode: AppThemeMode,
    initialColorSelected: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 16.dp)
    ) {
        FormField(
            title = stringResource(R.string.settings_theme_choose_title),
            icon = Icons.Outlined.LightMode,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                ThemeOptions.forEach { option ->
                    ThemeCardOption(
                        modifier = Modifier.weight(1f),
                        icon = option.icon,
                        title = stringResource(option.labelRes),
                        // Dulu ketiganya hardcoded: Terang selalu `true`, Gelap & Sistem
                        // selalu `false`, dan labelnya sama-sama "Bawaan".
                        isSelected = themeMode == option.mode,
                        onClick = { onThemeClick(option.mode) },
                    )
                }
            }
        }
        FormField(
            title = stringResource(R.string.settings_theme_choose_color),
            icon = Icons.Outlined.Palette,
        ) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState())
                        .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                ColorOptions.forEach { option ->
                    ColorOptionItem(
                        color = option.color,
                        name = stringResource(option.labelRes),
                        isSelected = initialColorSelected == option.color,
                        onSelect = onColorClick,
                    )
                }
            }
        }
    }
}

@Composable
fun ThemeCardOption(
    icon: ImageVector,
    title: String,
    isSelected: Boolean = false,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    // Ikuti warna aksen yang sedang dipilih, bukan PrimaryBlue tetap — kalau tidak,
    // kartu yang terpilih selalu menyala biru walau warna app sudah diganti.
    val accent = MaterialTheme.colorScheme.primary

    Column(
        modifier = modifier
                .clip(RoundedCornerShape(16.dp))
                .border(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) accent else MaterialTheme.colorScheme.outline,
                    shape = RoundedCornerShape(16.dp),
                )
                .clickable {
                    onClick()
                }
                .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = if (isSelected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = if (isSelected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun ColorOptionItem(
    color: Color,
    name: String,
    isSelected: Boolean = false,
    onSelect: (Color) -> Unit,
    modifier: Modifier = Modifier,
) {

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconCircular(
            icon = if (isSelected) Icons.Outlined.CheckCircle else null,
            backgroundColor = color,
            iconSize = 48.dp,
            iconToCountainerRatio = 2,
            // Teks centang harus kontras dengan warna yang dipilih: putih di atas
            // Hitam/Gelap, hitam di atas Kuning/Abu Muda.
            iconColor = if (color.luminance() > 0.5f) Color.Black else Color.White,
            onClick = {
                onSelect(color)
            },
        )

        Text(
            text = name,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ThemeColorSheetPreview() {
    NexCashApplicationTheme {
        ThemeColorSheet(
            onThemeClick = {},
            onColorClick = {},
            themeMode = AppThemeMode.SYSTEM,
            initialColorSelected = PrimaryBlue,
        )
    }
}
