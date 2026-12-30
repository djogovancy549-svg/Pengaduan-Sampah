package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class LeafParticle(
    val initialProgress: Float,
    val baseY: Float,
    val cycles: Int,
    val sizeDp: Float,
    val swayAmpFraction: Float,
    val swayFreq: Int,
    val flutterFreq: Int,
    val baseRotationDeg: Float,
    val rotationSwingDeg: Float,
    val color: Color,
    val maxAlpha: Float,
    val variant: Int,
    val driftSlope: Float
)

/**
 * Silky-smooth 60fps wind-blown leaves overlay for the login slide screen.
 *
 * - Reads animation phase ONLY inside DrawScope (zero recompositions per frame).
 * - Uses integer cycles & integer harmonic frequencies for mathematically seamless looping.
 * - Pre-builds leaf Paths once via remember() (zero GC allocations during drawing).
 * - Subtle dark border & soft shadow pass keep leaves visible over both light and dark slides.
 */
@Composable
fun WindLeavesOverlay(
    modifier: Modifier = Modifier,
    leafCount: Int = 14,
    alphaScale: Float = 1f,
    durationMillis: Int = 19000
) {
    val palette = remember {
        listOf(
            Color(0xFF4AD66D), // Fresh bright green leaf
            Color(0xFF06D6A0), // Vibrant mint-emerald leaf
            Color(0xFF9EF01A), // Sunlit lime leaf
            Color(0xFFFFD166), // Warm golden autumn-touch leaf
            Color(0xFF2DC653), // Rich botanical green
            Color(0xFF70E000)  // Crisp young leaf
        )
    }

    val particles = remember(leafCount) {
        val seeds = listOf(
            floatArrayOf(0.03f, 0.08f, 1f, 26f, 0.055f, 2f, 3f, -18f, 32f, 0.92f, 0f, 0.52f),
            floatArrayOf(0.15f, 0.24f, 2f, 20f, 0.045f, 3f, 2f, 20f, 42f, 0.85f, 1f, 0.40f),
            floatArrayOf(0.27f, 0.06f, 1f, 30f, 0.065f, 2f, 2f, 10f, 28f, 0.90f, 0f, 0.58f),
            floatArrayOf(0.39f, 0.36f, 2f, 22f, 0.045f, 2f, 3f, -32f, 46f, 0.86f, 1f, 0.45f),
            floatArrayOf(0.51f, 0.14f, 1f, 24f, 0.060f, 3f, 2f, 26f, 38f, 0.92f, 0f, 0.55f),
            floatArrayOf(0.63f, 0.46f, 1f, 19f, 0.050f, 2f, 3f, -14f, 36f, 0.80f, 1f, 0.34f),
            floatArrayOf(0.74f, 0.26f, 2f, 28f, 0.070f, 2f, 2f, 38f, 30f, 0.88f, 0f, 0.48f),
            floatArrayOf(0.86f, 0.12f, 1f, 23f, 0.050f, 3f, 3f, -26f, 40f, 0.86f, 1f, 0.56f),
            floatArrayOf(0.10f, 0.54f, 1f, 25f, 0.055f, 2f, 2f, 12f, 30f, 0.82f, 0f, 0.32f),
            floatArrayOf(0.33f, 0.42f, 2f, 21f, 0.050f, 3f, 2f, -38f, 44f, 0.84f, 1f, 0.42f),
            floatArrayOf(0.47f, 0.03f, 1f, 27f, 0.065f, 2f, 3f, 30f, 34f, 0.94f, 0f, 0.60f),
            floatArrayOf(0.59f, 0.60f, 1f, 20f, 0.045f, 2f, 2f, -10f, 32f, 0.78f, 1f, 0.26f),
            floatArrayOf(0.71f, 0.30f, 2f, 24f, 0.055f, 3f, 2f, 22f, 42f, 0.88f, 0f, 0.50f),
            floatArrayOf(0.83f, 0.19f, 1f, 22f, 0.050f, 2f, 3f, -20f, 34f, 0.84f, 1f, 0.44f)
        )
        List(leafCount.coerceAtMost(seeds.size)) { i ->
            val s = seeds[i]
            LeafParticle(
                initialProgress = s[0],
                baseY = s[1],
                cycles = s[2].toInt(),
                sizeDp = s[3],
                swayAmpFraction = s[4],
                swayFreq = s[5].toInt(),
                flutterFreq = s[6].toInt(),
                baseRotationDeg = s[7],
                rotationSwingDeg = s[8],
                color = palette[i % palette.size],
                maxAlpha = s[9],
                variant = s[10].toInt(),
                driftSlope = s[11]
            )
        }
    }

    val geometry = remember {
        val pathA = Path().apply {
            moveTo(-1.0f, 0.0f)
            cubicTo(-0.55f, -0.78f, 0.45f, -0.72f, 1.0f, 0.0f)
            cubicTo(0.45f, 0.72f, -0.55f, 0.78f, -1.0f, 0.0f)
            close()
        }
        val veinA = Path().apply {
            moveTo(-1.18f, 0.02f)
            quadraticTo(-0.1f, -0.06f, 0.88f, 0.0f)
        }
        val pathB = Path().apply {
            moveTo(-1.15f, 0.0f)
            cubicTo(-0.45f, -0.50f, 0.55f, -0.44f, 1.15f, 0.0f)
            cubicTo(0.55f, 0.44f, -0.45f, 0.50f, -1.15f, 0.0f)
            close()
        }
        val veinB = Path().apply {
            moveTo(-1.28f, 0.0f)
            quadraticTo(0.0f, -0.04f, 0.98f, 0.0f)
        }
        LeafGeometry(pathA, veinA, pathB, veinB)
    }

    val transition = rememberInfiniteTransition(label = "wind_leaves_transition")
    val phase = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wind_leaves_phase"
    )

    Canvas(modifier = modifier.clipToBounds()) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        val globalPhase = phase.value
        val twoPi = (2.0 * PI).toFloat()

        // Soft breeze streaks sweeping diagonally
        for (r in 0..2) {
            val rp = (globalPhase * (r + 1) + r * 0.33f) % 1f
            val ribbonX = -w * 0.35f + rp * (w * 1.7f)
            val ribbonY = h * (0.18f + r * 0.22f) + sin(rp * twoPi) * h * 0.04f
            val fade = sin(rp * PI.toFloat()).coerceIn(0f, 1f) * 0.14f * alphaScale
            if (fade > 0.008f) {
                val p1 = Offset(ribbonX - w * 0.18f, ribbonY - 10f)
                val p2 = Offset(ribbonX, ribbonY + 14f)
                val p3 = Offset(ribbonX + w * 0.18f, ribbonY - 6f)
                drawLine(
                    color = Color.White.copy(alpha = fade),
                    start = p1,
                    end = p2,
                    strokeWidth = 3.0f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color.White.copy(alpha = fade * 0.6f),
                    start = p2,
                    end = p3,
                    strokeWidth = 2.0f,
                    cap = StrokeCap.Round
                )
            }
        }

        particles.forEach { leaf ->
            val t = (leaf.initialProgress + globalPhase * leaf.cycles) % 1f

            val x = -w * 0.14f + t * (w * 1.28f)
            val sway = sin(t * twoPi * leaf.swayFreq) * (h * leaf.swayAmpFraction)
            val secondarySway = cos(t * twoPi * (leaf.swayFreq + 1)) * (h * 0.015f)
            val y = leaf.baseY * h + t * h * leaf.driftSlope + sway + secondarySway

            val edgeFade = when {
                t < 0.08f -> t / 0.08f
                t > 0.90f -> (1f - t) / 0.10f
                else -> 1f
            }.coerceIn(0f, 1f)

            val alpha = (leaf.maxAlpha * edgeFade * alphaScale).coerceIn(0f, 1f)
            if (alpha <= 0.01f) return@forEach

            val flutter = 0.45f + 0.55f * ((cos(t * twoPi * leaf.flutterFreq) + 1f) * 0.5f)
            val rotation = leaf.baseRotationDeg + sin(t * twoPi * leaf.swayFreq) * leaf.rotationSwingDeg
            val radiusPx = leaf.sizeDp.dp.toPx() * 0.66f

            val bodyPath = if (leaf.variant == 0) geometry.pathA else geometry.pathB
            val veinPath = if (leaf.variant == 0) geometry.veinA else geometry.veinB

            // Soft shadow leaf for crisp visibility on light & dark slides
            withTransform({
                translate(left = x + 3f, top = y + 5f)
                rotate(degrees = rotation)
                scale(scaleX = radiusPx, scaleY = radiusPx * flutter, pivot = Offset.Zero)
            }) {
                drawPath(
                    path = bodyPath,
                    color = Color(0xFF06211C).copy(alpha = alpha * 0.25f)
                )
            }

            // Main botanical leaf with delicate dark outline & vein
            withTransform({
                translate(left = x, top = y)
                rotate(degrees = rotation)
                scale(scaleX = radiusPx, scaleY = radiusPx * flutter, pivot = Offset.Zero)
            }) {
                drawPath(
                    path = bodyPath,
                    color = leaf.color.copy(alpha = alpha)
                )
                drawPath(
                    path = bodyPath,
                    color = Color(0xFF0A332A).copy(alpha = alpha * 0.45f),
                    style = Stroke(width = 0.08f, cap = StrokeCap.Round)
                )
                drawPath(
                    path = veinPath,
                    color = Color(0xFF07231E).copy(alpha = alpha * 0.48f),
                    style = Stroke(width = 0.10f, cap = StrokeCap.Round)
                )
            }
        }
    }
}

private data class LeafGeometry(
    val pathA: Path,
    val veinA: Path,
    val pathB: Path,
    val veinB: Path
)
