package com.example.nexcashapplication.core.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.nexcashapplication.R
import com.example.nexcashapplication.core.extension.rememberSingleClick
import com.example.nexcashapplication.ui.theme.NexCashApplicationTheme

/**
 * Tombol navigasi kembali (back button) standar untuk navigationIcon pada TopAppBar.
 *
 * Standar & Konsistensi:
 * - Menggunakan icon resmi Android Material 3: [Icons.AutoMirrored.Filled.ArrowBack] (mendukung RTL mirroring).
 * - Dilindungi [rememberSingleClick] untuk mencegah double-pop pada backstack.
 * - Memenuhi target sentuh minimum aksesibilitas (48dp x 48dp).
 * - Menggunakan content description terlokalisasi ("Kembali" / "Back").
 */
@Composable
fun AppBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDescription: String? = stringResource(R.string.common_back),
    tint: Color = LocalContentColor.current,
) {
    val singleClick = rememberSingleClick(onClick = onClick)
    IconButton(
        onClick = singleClick,
        modifier = modifier,
        enabled = enabled,
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = contentDescription,
            tint = tint,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AppBackButtonPreview() {
    NexCashApplicationTheme {
        AppBackButton(onClick = {})
    }
}
