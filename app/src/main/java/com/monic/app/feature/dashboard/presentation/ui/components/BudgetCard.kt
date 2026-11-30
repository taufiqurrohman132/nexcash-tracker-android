package com.monic.app.feature.dashboard.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.monic.app.R
import com.monic.app.core.currency.AppCurrencyHolder
import com.monic.app.core.extension.formatCurrency
import com.monic.app.core.extension.rememberSingleClick
import com.monic.app.core.extension.smoothShadow
import com.monic.app.ui.theme.warning
import java.time.YearMonth
import java.time.format.TextStyle

@Composable
fun BudgetCard(
    remainingBudget: Long,
    progress: Float,
    onDetailClick: () -> Unit = {},
) {

    Column {
        // Header
        Row(
            modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.dash_remaining_budget),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            val singleDetailClick = rememberSingleClick { onDetailClick() }
            TextButton(onClick = singleDetailClick) {
                Text(
                    text = stringResource(R.string.dash_see_detail),
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }

        Column(
            modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .smoothShadow(
                        shape = RoundedCornerShape(20.dp),
                        ambientColor = MaterialTheme.colorScheme.primary,
                        spotColor = MaterialTheme.colorScheme.primary
                    )

                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                    .padding(16.dp),
        ) {
            // Periode bulan/tahun berjalan, terlokalisasi (bukan placeholder
            // hardcoded "Oktober 2023")
            val now = YearMonth.now()
            val period = stringResource(
                R.string.dash_budget_period,
                now.month.getDisplayName(
                    TextStyle.SHORT_STANDALONE,
                    LocalLocale.current.platformLocale,
                ),
                now.year,
            )
            Text(
                text = period,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(2.dp))

            // Remaining budget — format nilai sekali, bukan tiap recomposition;
            // + AppCurrencyHolder.value supaya cache ikut invalid saat ganti mata uang
            val formattedRemaining = remember(remainingBudget, AppCurrencyHolder.value) {
                remainingBudget.formatCurrency()
            }
            val remainingSuffix = stringResource(R.string.dash_remaining_suffix)
            Text(
                text = buildAnnotatedString {
                    withStyle(
                        SpanStyle(
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            fontSize = MaterialTheme.typography.headlineSmall.fontSize,
                        ),
                    ) {
                        append("$formattedRemaining ")
                    }
                    withStyle(
                        SpanStyle(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Normal,
                            fontSize = MaterialTheme.typography.bodySmall.fontSize,
                        ),
                    ) {
                        append(remainingSuffix)
                    }
                },
            )
            val progressColor = when {
                progress > 1f -> MaterialTheme.colorScheme.error
                progress >= 0.8f -> MaterialTheme.colorScheme.warning
                else -> MaterialTheme.colorScheme.primary
            }

            Box(
                modifier = Modifier
                        .background(
                            color = progressColor.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(50.dp),
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .align(Alignment.End),
            ) {
                Text(
                    text = stringResource(
                        R.string.dash_budget_used_format,
                        (progress * 100).toInt(),
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = progressColor,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Progress bar
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50)),
                color = progressColor,
                trackColor = progressColor.copy(alpha = 0.15f),
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Tip / Warning row
            val (icon, tipColor, tipText) = when {
                progress > 1f -> Triple(
                    Icons.Default.Warning,
                    MaterialTheme.colorScheme.error,
                    stringResource(R.string.dash_budget_tip_over),
                )
                progress >= 0.8f -> Triple(
                    Icons.Default.Warning,
                    MaterialTheme.colorScheme.warning,
                    stringResource(
                        R.string.dash_budget_tip_warning,
                        (progress * 100).toInt(),
                    ),
                )
                progress > 0f -> Triple(
                    Icons.Outlined.Lightbulb,
                    MaterialTheme.colorScheme.onSurfaceVariant,
                    stringResource(R.string.dash_budget_tip_safe),
                )
                else -> Triple(
                    Icons.Outlined.Lightbulb,
                    MaterialTheme.colorScheme.onSurfaceVariant,
                    stringResource(R.string.dash_budget_tip_empty),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = tipColor,
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = tipText,
                    style = MaterialTheme.typography.bodySmall,
                    color = tipColor,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }

}

@Preview(showBackground = true)
@Composable
private fun BudgetCardPreview() {
    com.monic.app.ui.theme.NexCashApplicationTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            BudgetCard(
                remainingBudget = 2674000L,
                progress = 0.55f,
            )
            BudgetCard(
                remainingBudget = 400000L,
                progress = 0.85f,
            )
            BudgetCard(
                remainingBudget = 0L,
                progress = 1.15f,
            )
        }
    }
}