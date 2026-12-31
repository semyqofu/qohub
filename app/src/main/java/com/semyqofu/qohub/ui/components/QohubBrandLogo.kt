package com.semyqofu.qohub.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Expressive qohub brand emblem: 9-sided M3E Cookie container with the 2x2 hub tiles
 * and 'o' ring echoing the launcher icon.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun QohubBrandLogo(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val onPrimary = MaterialTheme.colorScheme.onPrimary

    Surface(
        modifier = modifier.size(size),
        shape = MaterialShapes.Cookie9Sided.toShape(),
        color = primary,
        tonalElevation = 2.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(size * 0.54f)) {
                val gap = this.size.minDimension * 0.12f
                val cell = (this.size.minDimension - gap) / 2f
                val radius = CornerRadius(cell * 0.30f, cell * 0.30f)

                // Top-left tile
                drawRoundRect(
                    color = onPrimary,
                    topLeft = Offset(0f, 0f),
                    size = Size(cell, cell),
                    cornerRadius = radius
                )
                // Top-right tile (accented)
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(onPrimary, Color.White.copy(alpha = 0.78f))),
                    topLeft = Offset(cell + gap, 0f),
                    size = Size(cell, cell),
                    cornerRadius = radius
                )
                // Bottom-left tile
                drawRoundRect(
                    color = onPrimary.copy(alpha = 0.82f),
                    topLeft = Offset(0f, cell + gap),
                    size = Size(cell, cell),
                    cornerRadius = radius
                )
                // Bottom-right hub ring ('o')
                val center = Offset(cell + gap + cell / 2f, cell + gap + cell / 2f)
                val strokeW = cell * 0.28f
                drawCircle(
                    color = tertiary.takeIf { it != primary }?.copy(alpha = 0.95f) ?: onPrimary,
                    radius = (cell - strokeW) / 2f,
                    center = center,
                    style = Stroke(width = strokeW)
                )
                drawCircle(
                    color = onPrimary,
                    radius = (cell - strokeW) / 2f,
                    center = center,
                    style = Stroke(width = strokeW * 0.45f)
                )
            }
        }
    }
}
