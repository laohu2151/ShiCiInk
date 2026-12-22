package com.laohu2151.shici.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.math.abs

/**
 * Book-style HorizontalPager with a slow, tactile 3D page-curl transition,
 * paper spine shadow, and curled-edge highlight.
 */
@Composable
fun BookPageCurlPager(
    pagerState: PagerState,
    modifier: Modifier = Modifier,
    pageContent: @Composable (page: Int) -> Unit
) {
    val slowFlingBehavior = PagerDefaults.flingBehavior(
        state = pagerState,
        snapAnimationSpec = tween(
            durationMillis = 760,
            easing = FastOutSlowInEasing
        )
    )

    HorizontalPager(
        state = pagerState,
        modifier = modifier.fillMaxSize(),
        beyondViewportPageCount = 1,
        flingBehavior = slowFlingBehavior
    ) { page ->
        val pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    cameraDistance = 18f * density
                    when {
                        // Current page turning out to the left
                        pageOffset < 0f -> {
                            val progress = (-pageOffset).coerceIn(0f, 1f)
                            transformOrigin = TransformOrigin(0f, 0.5f)
                            rotationY = -progress * 42f
                            translationX = size.width * progress * 0.14f
                            alpha = (1f - progress * 0.45f).coerceIn(0f, 1f)
                        }
                        // Incoming page underneath, gently rising into focus
                        pageOffset > 0f -> {
                            val progress = pageOffset.coerceIn(0f, 1f)
                            val scale = 1f - progress * 0.04f
                            scaleX = scale
                            scaleY = scale
                            alpha = (1f - progress * 0.25f).coerceIn(0f, 1f)
                        }
                    }
                }
        ) {
            pageContent(page)

            // Dynamic paper-curl shadow & edge highlight during drag/turn
            val absOffset = abs(pageOffset).coerceIn(0f, 1f)
            if (absOffset > 0.005f) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    if (pageOffset < 0f) {
                        // Spine shadow along left hinge + curled paper rim on right
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.20f * absOffset),
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.35f * absOffset),
                                    Color.Black.copy(alpha = 0.16f * absOffset)
                                ),
                                startX = 0f,
                                endX = size.width
                            )
                        )
                    } else {
                        // Cast shadow from the turning page above
                        drawRect(
                            color = Color(0xFF1A1B1F).copy(alpha = 0.18f * absOffset)
                        )
                    }
                }
            }
        }
    }
}
