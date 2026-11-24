package com.example.nexcashapplication.feature.transaction.presentation.addnew.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.nexcashapplication.R
import com.example.nexcashapplication.core.component.AppEmptyState
import com.example.nexcashapplication.core.extension.formatCurrency
import com.example.nexcashapplication.core.extension.toShortLabel
import com.example.nexcashapplication.feature.account.presentation.main.model.AccountUiModel


@Composable
fun AccountBottomSheetContent(
    accounts: List<AccountUiModel>,
    selectedAccountId: String? = null,
    onAccountSelected: (AccountUiModel) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Text(
                text = stringResource(R.string.tx_select_account),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
        if (accounts.isEmpty()) {
            item {
                AppEmptyState(
                    icon = Icons.Default.AccountBalanceWallet,
                    title = stringResource(R.string.acct_bottom_sheet_empty),
                    description = stringResource(R.string.acct_bottom_sheet_empty_desc),
                    isCompact = true,
                )
            }
        } else {
            items(accounts) { account ->
                AccountItem(
                    account = account,
                    isSelected = account.id == selectedAccountId,
                    onClick = { onAccountSelected(account) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    }
}

@Composable
private fun AccountItem(
    account: AccountUiModel,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
            // selectable, bukan clickable: screen reader mengumumkan "terpilih"
            .selectable(
                selected = isSelected,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        val providerColor = account.provider?.color
        val bgColor = providerColor ?: MaterialTheme.colorScheme.surfaceVariant
        val iconTint = if (providerColor != null) {
            if (providerColor.luminance() > 0.5f) Color.Black else Color.White
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        }

        val colorProvider = (account.provider?.color
            ?: Color.Gray)
        Box(
            modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                colorProvider,
                                colorProvider.copy(alpha = 0.4f),
                                colorProvider,
                            ),
                            start = Offset(0f, 0f),                          // kiri atas
                            end = Offset(
                                Float.POSITIVE_INFINITY,
                                Float.POSITIVE_INFINITY,
                            ), // kanan bawah
                        ),
                    ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                account.provider?.shortLabel ?: account.name.toShortLabel(),
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
            )
        }


        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = account.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            account.provider?.name?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Text(
            text = account.balance.formatCurrency(),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}
