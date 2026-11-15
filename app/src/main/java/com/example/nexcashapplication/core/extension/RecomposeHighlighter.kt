package com.example.nexcashapplication.core.extension

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color

@SuppressLint("UnnecessaryComposedModifier")
fun Modifier.recomposeHighlighter(): Modifier = composed {
    val randomColor = Color(
        red = (0..255).random(),
        green = (0..255).random(),
        blue = (0..255).random(),
        alpha = 80, // Transparan agar teks tetap terbaca
    )
    this.background(randomColor)
}