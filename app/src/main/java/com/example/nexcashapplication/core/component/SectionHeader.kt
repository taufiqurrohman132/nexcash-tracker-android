package com.example.nexcashapplication.core.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun FormField(
    title: String,
    textStyle: TextStyle = MaterialTheme.typography.titleMedium,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    fontWeight: FontWeight= FontWeight.SemiBold,
    icon: ImageVector? = null,
    actionText: String? = null,
    onActionClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit = {}
) {
    Column() {

        Row(
            modifier = modifier.padding(top = 8.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                icon?.let {
                    Icon(it, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                }

                Text(
                    text = title,
                    style = textStyle,
                    fontWeight = fontWeight,
                    color = textColor
                )
            }

            TextButton(
                onClick = { if (actionText != null) onActionClick() },
                enabled = actionText != null,
                modifier = Modifier.alpha(if (actionText != null) 1f else 0f)
            ) {
                Text(
                    text = actionText ?: "",
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        content()
    }
}

@Preview(showBackground = true)
@Composable
private fun FormFieldPreview() {
    FormField(
        title = "Pemasukan",
        actionText = "Lihat semua"
    )

}