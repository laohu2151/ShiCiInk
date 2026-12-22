package com.laohu2151.shici.ui.components

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Apple iOS 27 "Liquid Glass" frosted container.
 * Renders a blurred backdrop layer (real-time blur on Android 12+, translucent frost on older OS),
 * luminous top-edge specular rim, and soft ambient elevation.
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(30.dp),
    glassAlpha: Float = 0.66f,
    blurRadius: Dp = 26.dp,
    backdrop: (@Composable BoxScope.() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val borderBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.85f),
            Color.White.copy(alpha = 0.25f),
            Color.White.copy(alpha = 0.45f)
        )
    )

    val glassFill = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFFDFBF7).copy(alpha = glassAlpha + 0.08f),
            Color(0xFFF6F2EA).copy(alpha = glassAlpha)
        )
    )

    Box(
        modifier = modifier
            .shadow(
                elevation = 22.dp,
                shape = shape,
                ambientColor = Color(0xFF1A1B1F).copy(alpha = 0.12f),
                spotColor = Color(0xFF1A1B1F).copy(alpha = 0.14f)
            )
            .clip(shape)
    ) {
        if (backdrop != null) {
            val blurMod = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Modifier.matchParentSize().blur(blurRadius)
            } else {
                Modifier.matchParentSize()
            }
            Box(modifier = blurMod, content = backdrop)
        }

        Box(
            modifier = Modifier
                .matchParentSize()
                .background(glassFill)
                .border(width = 1.dp, brush = borderBrush, shape = shape)
        )

        content()
    }
}
