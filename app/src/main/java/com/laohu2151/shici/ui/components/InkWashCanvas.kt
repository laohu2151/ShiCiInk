package com.laohu2151.shici.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Procedural Chinese Ink-Wash (中国水墨) artwork matched to each poem's imagery & story.
 * Uses deterministic per-poem [seed] so every page has a unique composition while honoring [theme].
 */
@Composable
fun InkWashArtwork(
    theme: String,
    seed: Int,
    modifier: Modifier = Modifier,
    animate: Boolean = true
) {
    val transition = rememberInfiniteTransition(label = "ink_ambient")
    val driftPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "drift"
    )
    val phase = if (animate) driftPhase else 0.25f

    Canvas(modifier = modifier.fillMaxSize()) {
        val rng = Random(seed * 7919 + theme.hashCode())
        val w = size.width
        val h = size.height

        // 1. Xuan-paper (宣纸) base & subtle tonal wash
        val skyTint = when (theme) {
            "moon_night", "wine_lantern" -> Color(0xFFE7E4DC)
            "frontier_snow" -> Color(0xFFECEAE6)
            "peach_spring", "lotus_pond" -> Color(0xFFF6EFE6)
            "rain_autumn", "willow_farewell" -> Color(0xFFEAE8E1)
            else -> Color(0xFFF5F0E6)
        }
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    skyTint,
                    Color(0xFFF7F3EA),
                    Color(0xFFEBE3D3)
                )
            )
        )

        // Subtle ink-wash sky halo
        val haloCenter = Offset(w * (0.28f + rng.nextFloat() * 0.44f), h * 0.22f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF2B2D33).copy(alpha = 0.06f),
                    Color.Transparent
                ),
                center = haloCenter,
                radius = w * 0.72f
            ),
            radius = w * 0.72f,
            center = haloCenter
        )

        // 2. Layered distant & mid ink mountains (远山含黛)
        drawInkMountainLayer(
            w = w,
            h = h,
            baseY = h * 0.44f,
            amplitude = h * 0.11f,
            inkAlpha = 0.13f,
            rng = rng,
            peaks = 3 + rng.nextInt(2)
        )
        drawInkMountainLayer(
            w = w,
            h = h,
            baseY = h * 0.56f,
            amplitude = h * 0.09f,
            inkAlpha = 0.22f,
            rng = rng,
            peaks = 4
        )

        // 3. Drifting ink mist band (留白云烟)
        val mistShift = sin(phase * 2f * PI.toFloat()) * w * 0.03f
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color(0xFFF7F3EA).copy(alpha = 0.75f),
                    Color.Transparent
                ),
                startY = h * 0.48f,
                endY = h * 0.66f
            ),
            topLeft = Offset(mistShift, h * 0.48f),
            size = Size(w, h * 0.18f)
        )

        // 4. Story-matched focal motif
        when (theme) {
            "moon_night" -> drawMoonNight(w, h, rng, phase)
            "frontier_snow" -> drawFrontierSnow(w, h, rng, phase)
            "lotus_pond" -> drawLotusPond(w, h, rng)
            "plum_blossom" -> drawPlumBlossom(w, h, rng, phase)
            "peach_spring" -> drawPeachSpring(w, h, rng, phase)
            "willow_farewell" -> drawWillowFarewell(w, h, rng, phase)
            "bamboo_pine" -> drawBambooGrove(w, h, rng)
            "rain_autumn" -> drawAutumnRain(w, h, rng, phase)
            "boat_mist" -> drawBoatMist(w, h, rng, phase)
            "mountain_waterfall" -> drawWaterfall(w, h, rng, phase)
            "wine_lantern" -> drawWineLantern(w, h, rng, phase)
            "wild_goose" -> drawWildGeese(w, h, rng, phase)
            "pastoral_village" -> drawPastoralVillage(w, h, rng, phase)
            "boudoir_mirror" -> drawBoudoirWindow(w, h, rng)
            "hero_sword" -> drawHeroPeaks(w, h, rng)
            else -> drawBoatMist(w, h, rng, phase)
        }

        // 5. Foreground soft ink wash & Xuan paper seal stamp (朱印)
        drawInkMountainLayer(
            w = w,
            h = h,
            baseY = h * 0.86f,
            amplitude = h * 0.05f,
            inkAlpha = 0.16f,
            rng = rng,
            peaks = 3
        )

        drawSealStamp(
            x = w * 0.84f,
            y = h * 0.15f,
            sizePx = w * 0.055f
        )
    }
}

private fun DrawScope.drawInkMountainLayer(
    w: Float,
    h: Float,
    baseY: Float,
    amplitude: Float,
    inkAlpha: Float,
    rng: Random,
    peaks: Int
) {
    val path = Path().apply {
        moveTo(0f, h)
        lineTo(0f, baseY + rng.nextFloat() * amplitude * 0.4f)
        val step = w / (peaks * 2)
        var x = 0f
        for (i in 0 until peaks * 2) {
            val nextX = x + step
            val isPeak = i % 2 == 0
            val targetY = if (isPeak) {
                baseY - amplitude * (0.45f + rng.nextFloat() * 0.65f)
            } else {
                baseY + amplitude * (0.1f + rng.nextFloat() * 0.35f)
            }
            val ctrlX = (x + nextX) / 2f
            val ctrlY = if (isPeak) targetY - amplitude * 0.15f else targetY + amplitude * 0.1f
            quadraticTo(ctrlX, ctrlY, nextX, targetY)
            x = nextX
        }
        lineTo(w, h)
        close()
    }

    drawPath(
        path = path,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF1F2126).copy(alpha = inkAlpha),
                Color(0xFF1F2126).copy(alpha = inkAlpha * 0.25f),
                Color.Transparent
            ),
            startY = baseY - amplitude,
            endY = baseY + amplitude * 2.4f
        )
    )
}

private fun DrawScope.drawMoonNight(w: Float, h: Float, rng: Random, phase: Float) {
    val moonX = w * (0.25f + rng.nextFloat() * 0.5f)
    val moonY = h * (0.19f + rng.nextFloat() * 0.08f)
    val r = w * 0.075f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFFCF2).copy(alpha = 0.95f),
                Color(0xFFFFF8E1).copy(alpha = 0.35f),
                Color.Transparent
            ),
            center = Offset(moonX, moonY),
            radius = r * 2.8f
        ),
        radius = r * 2.8f,
        center = Offset(moonX, moonY)
    )
    drawCircle(
        color = Color(0xFFFFFDF7),
        radius = r,
        center = Offset(moonX, moonY)
    )
    // Subtle pine branch silhouette
    drawPineBranch(w, h, fromLeft = rng.nextBoolean())
    // Gentle fireflies / stars
    for (i in 0 until 8) {
        val sx = w * (0.1f + rng.nextFloat() * 0.8f)
        val sy = h * (0.12f + rng.nextFloat() * 0.22f)
        val alpha = 0.25f + 0.2f * sin((phase * 2 * PI + i).toFloat())
        drawCircle(Color(0xFF2B2D33).copy(alpha = alpha), radius = 2.2f, center = Offset(sx, sy))
    }
}

private fun DrawScope.drawFrontierSnow(w: Float, h: Float, rng: Random, phase: Float) {
    // Watchtower silhouette on ridge
    val tx = w * 0.72f
    val ty = h * 0.42f
    val tower = Path().apply {
        moveTo(tx - 18f, ty + 36f)
        lineTo(tx - 12f, ty)
        lineTo(tx + 12f, ty)
        lineTo(tx + 18f, ty + 36f)
        close()
    }
    drawPath(tower, Color(0xFF1F2126).copy(alpha = 0.42f))
    // Drifting snow
    for (i in 0 until 26) {
        val baseX = rng.nextFloat() * w
        val baseY = rng.nextFloat() * h * 0.85f
        val x = (baseX + sin((phase * 2 * PI + i).toFloat()) * 18f + w) % w
        val y = (baseY + phase * h * 0.35f) % (h * 0.85f)
        val radius = 2f + rng.nextFloat() * 3.5f
        drawCircle(Color.White.copy(alpha = 0.75f), radius = radius, center = Offset(x, y))
    }
}

private fun DrawScope.drawLotusPond(w: Float, h: Float, rng: Random) {
    val pondY = h * 0.68f
    for (i in 0 until 5) {
        val lx = w * (0.15f + i * 0.17f + rng.nextFloat() * 0.05f)
        val ly = pondY + rng.nextFloat() * h * 0.12f
        val rx = w * (0.08f + rng.nextFloat() * 0.04f)
        drawOval(
            color = Color(0xFF3A4F41).copy(alpha = 0.28f),
            topLeft = Offset(lx - rx, ly - rx * 0.3f),
            size = Size(rx * 2f, rx * 0.6f)
        )
        // Lotus stem & bud
        if (i % 2 == 0) {
            drawLine(
                color = Color(0xFF2B3830).copy(alpha = 0.35f),
                start = Offset(lx, ly),
                end = Offset(lx + 6f, ly - h * 0.09f),
                strokeWidth = 2.5f
            )
            drawCircle(
                color = Color(0xFFC96868).copy(alpha = 0.52f),
                radius = 12f,
                center = Offset(lx + 6f, ly - h * 0.095f)
            )
        }
    }
}

private fun DrawScope.drawPlumBlossom(w: Float, h: Float, rng: Random, phase: Float) {
    val branch = Path().apply {
        moveTo(0f, h * 0.30f)
        cubicTo(w * 0.25f, h * 0.24f, w * 0.45f, h * 0.34f, w * 0.72f, h * 0.22f)
    }
    drawPath(
        path = branch,
        color = Color(0xFF1F2126).copy(alpha = 0.65f),
        style = Stroke(width = 7f, cap = StrokeCap.Round)
    )
    // Blossoms
    for (i in 0 until 14) {
        val t = i / 13f
        val bx = w * (0.12f + t * 0.60f) + (rng.nextFloat() - 0.5f) * 36f
        val by = h * (0.25f + sin(t * PI.toFloat()) * 0.05f) + (rng.nextFloat() - 0.5f) * 40f
        drawCircle(
            color = Color(0xFFB53B2E).copy(alpha = 0.58f),
            radius = 6f + rng.nextFloat() * 5f,
            center = Offset(bx, by)
        )
    }
    // Gentle falling petals
    for (i in 0 until 10) {
        val px = (rng.nextFloat() * w + phase * 60f) % w
        val py = (rng.nextFloat() * h * 0.8f + phase * h * 0.25f) % (h * 0.85f)
        drawCircle(Color(0xFFB53B2E).copy(alpha = 0.35f), radius = 3.5f, center = Offset(px, py))
    }
}

private fun DrawScope.drawPeachSpring(w: Float, h: Float, rng: Random, phase: Float) {
    val branch = Path().apply {
        moveTo(w, h * 0.26f)
        cubicTo(w * 0.72f, h * 0.22f, w * 0.52f, h * 0.32f, w * 0.28f, h * 0.25f)
    }
    drawPath(
        path = branch,
        color = Color(0xFF2B2825).copy(alpha = 0.55f),
        style = Stroke(width = 6f, cap = StrokeCap.Round)
    )
    for (i in 0 until 16) {
        val px = w * (0.26f + rng.nextFloat() * 0.68f)
        val py = h * (0.18f + rng.nextFloat() * 0.18f)
        drawCircle(
            color = Color(0xFFD97C7C).copy(alpha = 0.45f),
            radius = 7f + rng.nextFloat() * 6f,
            center = Offset(px, py)
        )
    }
    // Floating petals
    for (i in 0 until 12) {
        val px = (rng.nextFloat() * w - phase * 90f + w) % w
        val py = (rng.nextFloat() * h * 0.8f + phase * h * 0.22f) % (h * 0.85f)
        drawCircle(Color(0xFFE08C8C).copy(alpha = 0.4f), radius = 3.8f, center = Offset(px, py))
    }
}

private fun DrawScope.drawWillowFarewell(w: Float, h: Float, rng: Random, phase: Float) {
    val sway = sin(phase * 2f * PI.toFloat()) * 14f
    for (i in 0 until 10) {
        val sx = w * (0.08f + i * 0.045f)
        val strand = Path().apply {
            moveTo(sx, h * 0.08f)
            quadraticTo(sx + sway * 0.5f, h * 0.28f, sx + sway + (rng.nextFloat() - 0.5f) * 18f, h * (0.42f + rng.nextFloat() * 0.14f))
        }
        drawPath(
            path = strand,
            color = Color(0xFF475C4E).copy(alpha = 0.32f),
            style = Stroke(width = 2.6f, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawBambooGrove(w: Float, h: Float, rng: Random) {
    for (i in 0 until 5) {
        val bx = w * (0.10f + i * 0.07f + rng.nextFloat() * 0.02f)
        val tilt = (rng.nextFloat() - 0.5f) * 35f
        drawLine(
            color = Color(0xFF1F2622).copy(alpha = 0.38f - i * 0.04f),
            start = Offset(bx, h * 0.88f),
            end = Offset(bx + tilt, h * 0.10f),
            strokeWidth = 6f - i * 0.6f,
            cap = StrokeCap.Round
        )
        // Bamboo leaves
        for (j in 0 until 4) {
            val ly = h * (0.18f + j * 0.14f)
            val lx = bx + tilt * (1f - ly / h)
            drawLine(
                color = Color(0xFF28362D).copy(alpha = 0.42f),
                start = Offset(lx, ly),
                end = Offset(lx + 28f, ly + 14f),
                strokeWidth = 3f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFF28362D).copy(alpha = 0.35f),
                start = Offset(lx, ly),
                end = Offset(lx - 24f, ly + 18f),
                strokeWidth = 2.5f,
                cap = StrokeCap.Round
            )
        }
    }
}

private fun DrawScope.drawAutumnRain(w: Float, h: Float, rng: Random, phase: Float) {
    for (i in 0 until 28) {
        val rx = rng.nextFloat() * w
        val ry = (rng.nextFloat() * h + phase * h * 0.6f) % h
        drawLine(
            color = Color(0xFF3A3C42).copy(alpha = 0.16f),
            start = Offset(rx, ry),
            end = Offset(rx - 10f, ry + 34f),
            strokeWidth = 1.4f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawBoatMist(w: Float, h: Float, rng: Random, phase: Float) {
    val bx = w * (0.28f + rng.nextFloat() * 0.44f) + sin(phase * 2 * PI.toFloat()) * 10f
    val by = h * 0.68f
    // Sampan hull
    val boat = Path().apply {
        moveTo(bx - 42f, by)
        quadraticTo(bx, by + 16f, bx + 48f, by - 4f)
        lineTo(bx + 30f, by + 10f)
        lineTo(bx - 30f, by + 10f)
        close()
    }
    drawPath(boat, Color(0xFF1F2126).copy(alpha = 0.55f))
    // Fisherman silhouette
    drawCircle(Color(0xFF1F2126).copy(alpha = 0.55f), radius = 6f, center = Offset(bx - 8f, by - 12f))
    // Bamboo hat
    drawLine(
        color = Color(0xFF1F2126).copy(alpha = 0.65f),
        start = Offset(bx - 20f, by - 15f),
        end = Offset(bx + 4f, by - 15f),
        strokeWidth = 3f,
        cap = StrokeCap.Round
    )
    // Water ripples
    for (i in 1..3) {
        drawLine(
            color = Color(0xFF1F2126).copy(alpha = 0.14f),
            start = Offset(bx - 38f - i * 12f, by + 14f + i * 9f),
            end = Offset(bx + 42f + i * 12f, by + 14f + i * 9f),
            strokeWidth = 1.6f
        )
    }
}

private fun DrawScope.drawWaterfall(w: Float, h: Float, rng: Random, phase: Float) {
    val wx = w * (0.38f + rng.nextFloat() * 0.24f)
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.72f),
                Color.White.copy(alpha = 0.35f),
                Color.Transparent
            ),
            startY = h * 0.25f,
            endY = h * 0.62f
        ),
        topLeft = Offset(wx - 12f, h * 0.25f),
        size = Size(24f, h * 0.37f)
    )
}

private fun DrawScope.drawWineLantern(w: Float, h: Float, rng: Random, phase: Float) {
    val lx = w * 0.24f
    val ly = h * 0.22f + sin(phase * 2 * PI.toFloat()) * 4f
    drawLine(
        color = Color(0xFF1F2126).copy(alpha = 0.45f),
        start = Offset(lx, 0f),
        end = Offset(lx, ly - 18f),
        strokeWidth = 2f
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFE39B4B).copy(alpha = 0.48f),
                Color.Transparent
            ),
            center = Offset(lx, ly),
            radius = 70f
        ),
        radius = 70f,
        center = Offset(lx, ly)
    )
    drawOval(
        color = Color(0xFFC95B3C).copy(alpha = 0.75f),
        topLeft = Offset(lx - 14f, ly - 18f),
        size = Size(28f, 36f)
    )
}

private fun DrawScope.drawWildGeese(w: Float, h: Float, rng: Random, phase: Float) {
    val drift = phase * 30f
    for (i in 0 until 5) {
        val gx = w * (0.22f + i * 0.11f) + drift
        val gy = h * (0.20f + (i % 2) * 0.04f + i * 0.015f)
        val goose = Path().apply {
            moveTo(gx - 12f, gy + 4f)
            quadraticTo(gx - 5f, gy - 4f, gx, gy + 1f)
            quadraticTo(gx + 5f, gy - 4f, gx + 12f, gy + 4f)
        }
        drawPath(
            path = goose,
            color = Color(0xFF1F2126).copy(alpha = 0.55f),
            style = Stroke(width = 2.4f, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawPastoralVillage(w: Float, h: Float, rng: Random, phase: Float) {
    val hx = w * 0.28f
    val hy = h * 0.66f
    val roof = Path().apply {
        moveTo(hx - 38f, hy)
        lineTo(hx, hy - 22f)
        lineTo(hx + 38f, hy)
        close()
    }
    drawPath(roof, Color(0xFF1F2126).copy(alpha = 0.45f))
    // Curling chimney smoke
    val smoke = Path().apply {
        moveTo(hx + 18f, hy - 14f)
        cubicTo(
            hx + 24f + sin(phase * 2 * PI.toFloat()) * 8f, hy - 42f,
            hx + 10f, hy - 68f,
            hx + 26f, hy - 96f
        )
    }
    drawPath(
        path = smoke,
        color = Color(0xFF4A4C52).copy(alpha = 0.22f),
        style = Stroke(width = 4f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawBoudoirWindow(w: Float, h: Float, rng: Random) {
    val cx = w * 0.5f
    val cy = h * 0.25f
    drawCircle(
        color = Color(0xFF1F2126).copy(alpha = 0.16f),
        radius = w * 0.18f,
        center = Offset(cx, cy),
        style = Stroke(width = 3f)
    )
    drawPlumBlossom(w, h, rng, 0.2f)
}

private fun DrawScope.drawHeroPeaks(w: Float, h: Float, rng: Random) {
    drawInkMountainLayer(
        w = w,
        h = h,
        baseY = h * 0.34f,
        amplitude = h * 0.15f,
        inkAlpha = 0.28f,
        rng = rng,
        peaks = 2
    )
    drawWildGeese(w, h, rng, 0.1f)
}

private fun DrawScope.drawPineBranch(w: Float, h: Float, fromLeft: Boolean) {
    val startX = if (fromLeft) 0f else w
    val endX = if (fromLeft) w * 0.36f else w * 0.64f
    drawLine(
        color = Color(0xFF1F2126).copy(alpha = 0.52f),
        start = Offset(startX, h * 0.26f),
        end = Offset(endX, h * 0.20f),
        strokeWidth = 5f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawSealStamp(x: Float, y: Float, sizePx: Float) {
    drawRoundRect(
        color = Color(0xFFB53B2E).copy(alpha = 0.82f),
        topLeft = Offset(x, y),
        size = Size(sizePx, sizePx),
        cornerRadius = CornerRadius(4f, 4f),
        style = Stroke(width = 2.4f)
    )
    drawLine(
        color = Color(0xFFB53B2E).copy(alpha = 0.72f),
        start = Offset(x + sizePx * 0.32f, y + sizePx * 0.24f),
        end = Offset(x + sizePx * 0.32f, y + sizePx * 0.76f),
        strokeWidth = 2f
    )
    drawLine(
        color = Color(0xFFB53B2E).copy(alpha = 0.72f),
        start = Offset(x + sizePx * 0.68f, y + sizePx * 0.24f),
        end = Offset(x + sizePx * 0.68f, y + sizePx * 0.76f),
        strokeWidth = 2f
    )
    drawLine(
        color = Color(0xFFB53B2E).copy(alpha = 0.72f),
        start = Offset(x + sizePx * 0.26f, y + sizePx * 0.5f),
        end = Offset(x + sizePx * 0.74f, y + sizePx * 0.5f),
        strokeWidth = 2f
    )
}
