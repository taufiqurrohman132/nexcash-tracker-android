package com.example.nexcashapplication.core.extension

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Menerapkan bayangan yang lebar (diffuse) namun sangat halus (smooth/soft),
 * menghindari bayangan keras bawaan Material Card.
 */
@Composable
fun Modifier.smoothShadow(
    elevation: Dp = 8.dp,
    shape: Shape = RoundedCornerShape(16.dp),
    ambientColor: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
    spotColor: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
): Modifier = this.shadow(
    elevation = elevation,
    shape = shape,
    clip = false,
    ambientColor = ambientColor,
    spotColor = spotColor,
)
