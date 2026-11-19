package com.example.nexcashapplication.feature.common.extentions

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.nexcashapplication.core.domain.model.TypeCategory
import com.example.nexcashapplication.ui.theme.income

@Composable
fun TypeCategory.toAmountColor(): Color = when (this) {
    TypeCategory.INCOME -> Color(0xFF42D500)
    TypeCategory.EXPENSE -> Color.Red
}