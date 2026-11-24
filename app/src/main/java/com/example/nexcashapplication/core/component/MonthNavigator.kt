package com.example.nexcashapplication.core.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.nexcashapplication.core.extension.rememberSingleClick
import java.time.YearMonth
import java.time.format.TextStyle


/**
 * Navigasi bulan di TopAppBar: pill putih berisi ‹ label-bulan ›.
 * Label tampil normal (bukan bold) dan menjadi trigger [onOpenPicker];
 * panah kanan dinonaktifkan (redup, tidak bisa diklik) saat berada di
 * bulan berjalan — masa depan tidak punya data.
 */
@Composable
fun MonthNavigator(
    month: YearMonth,
    onMonthSelected: (YearMonth) -> Unit,
    onOpenPicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
//    val canGoNext = month < YearMonth.now()
//    val chevronTint = Color(0xFF9E9E9E)

    Row(
        modifier = modifier
                .clip(RoundedCornerShape(50))
                .border(2.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.background)
                .height(40.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {

        IconCircular(
            iconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            iconToCountainerRatio = 2,
            backgroundColor = MaterialTheme.colorScheme.background,
            onClick = { onMonthSelected(month.minusMonths(1)) },
        )

        val singleOpenPicker = rememberSingleClick(onClick = onOpenPicker)
        Row(
            modifier = Modifier
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .clickable { singleOpenPicker() }
                    .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Outlined.DateRange,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                        .size(20.dp)
                        .padding(end = 4.dp),
            )
            Text(
                text = "${
                    month.month.getDisplayName(
                        TextStyle.SHORT,
                        LocalLocale.current.platformLocale,
                    )
                } ${month.year}",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
            )

        }

        IconCircular(
            iconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            iconToCountainerRatio = 2,
            backgroundColor = MaterialTheme.colorScheme.background,
            onClick = { onMonthSelected(month.plusMonths(1)) },
        )

    }
}
