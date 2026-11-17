package com.example.nexcashapplication.core.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.nexcashapplication.R
import com.example.nexcashapplication.core.domain.model.TransactionItemUiModel
import com.example.nexcashapplication.core.extension.formatCurrency
import com.example.nexcashapplication.core.extension.rememberSingleClick
import com.example.nexcashapplication.core.domain.model.TypeCategory
import com.example.nexcashapplication.feature.common.extentions.toAmountColor

@Composable
fun TransactionItem(
    transaction: TransactionItemUiModel,
    onClick: (id: String?) -> Unit,
) {
    val guardedClick = rememberSingleClick { onClick(transaction.id) }

    ListItem(
        modifier = Modifier
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(),
                    onClick = guardedClick,
                ),
        leadingContent = {
            val iconTint = if (transaction.iconColor == Color.Unspecified) {
                MaterialTheme.colorScheme.primary
            } else {
                transaction.iconColor
            }
            Box(
                modifier = Modifier
                        .background(
                            color = iconTint.copy(alpha = 0.1f),
                            shape = CircleShape,
                        )
                        .size(50.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = transaction.icon,
                    tint = iconTint,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                )
            }
        },
        headlineContent = {
            Text(
                text = transaction.name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
            )
        },
        supportingContent = {
            Text(
                // account null = akun sudah dihapus → teks cadangan dari resource
                text = "${transaction.account ?: stringResource(R.string.common_account_deleted)} - ${transaction.time}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        trailingContent = {
            Column(
                horizontalAlignment = Alignment.End,
            ) {
                Text(
                    text = if (transaction.typeTransaction == TypeCategory.INCOME)
                        "+ ${transaction.amount.formatCurrency()}"
                    else
                        "- ${transaction.amount.formatCurrency()}",
                    color = transaction.typeTransaction.toAmountColor(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Box(
                    modifier = Modifier
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(50.dp),
                            )
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                ) {
                    Text(
                        // category null = kategori sudah dihapus → teks cadangan dari resource
                        text = transaction.category
                                ?: stringResource(R.string.common_no_category),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
    )
}

@Preview(showBackground = true)
@Composable
private fun TransactionItemPreview() {
    TransactionItem(
        TransactionItemUiModel(
            id = "1",
            name = "Transfer Gaji",
            time = "23 okt, 10:45",
            amount = 5_000_000,
            typeTransaction = TypeCategory.INCOME,
            category = "Salary",
            account = "BCA Finance",
            icon = Icons.Default.Category,
            iconColor = Color.Black,
        ),
        onClick = {},
    )
}