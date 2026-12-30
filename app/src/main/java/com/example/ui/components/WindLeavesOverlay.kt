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
    val sizeDp: Float,
    val swayAmpFraction: Float,
    val swayFreq: Int,
    val flutterFreq: Int,
    val baseRotationDeg: Float,
    val rotationSwingDeg: Float,
    val color: Color,
    val veinColor: Color,
    val maxAlpha: Float,
    val variant: Int,
    val driftSlope: Float
)

/**
 * Calm, slow, silky-smooth wind-blown leaves overlay for the login slide screen.
 *
 * Features a balanced mix of fresh green leaves and warm dry leaves gliding lazily
 * on a gentle breeze with zero recomposition overhead and seamless infinite looping.
 */
@Composable
fun WindLeavesOverlay(
    modifier: Modifier = Modifier,
    leafCount: Int = 6,
    alphaScale: Float = 1f,
    durationMillis: Int = 46000
) {
    val particles = remember(leafCount) {
        // Balanced mix: 3 fresh green leaves + 3 warm dry leaves (daun kering)
        val specs = listOf(
            // Fresh sage green leaf
            LeafParticle(
                initialProgress = 0.06f, baseY = 0.14f, sizeDp = 24f,
                swayAmpFraction = 0.042f, swayFreq = 2, flutterFreq = 2,
                baseRotationDeg = -18f, rotationSwingDeg = 22f,
                color = Color(0xFF52B788), veinColor = Color(0xFF1B4332),
                maxAlpha = 0.88f, variant = 0, driftSlope = 0.42f
            ),
            // Dry toasted amber leaf (daun kering)
            LeafParticle(
                initialProgress = 0.24f, baseY = 0.30f, sizeDp = 22f,
                swayAmpFraction = 0.036f, swayFreq = 2, flutterFreq = 2,
                baseRotationDeg = 24f, rotationSwingDeg = 26f,
                color = Color(0xFFC98A4B), veinColor = Color(0xFF5C3415),
                maxAlpha = 0.90f, variant = 1, driftSlope = 0.36f
            ),
            // Fresh mint-lime leaf
            LeafParticle(
                initialProgress = 0.42f, baseY = 0.08f, sizeDp = 26f,
                swayAmpFraction = 0.048f, swayFreq = 2, flutterFreq = 2,
                baseRotationDeg = 12f, rotationSwingDeg = 20f,
                color = Color(0xFF74C69D), veinColor = Color(0xFF1D4E3B),
                maxAlpha = 0.84f, variant = 0, driftSlope = 0.48f
            ),
            // Dry golden-straw leaf (daun kering)
            LeafParticle(
                initialProgress = 0.60f, baseY = 0.42f, sizeDp = 20f,
                swayAmpFraction = 0.034f, swayFreq = 2, flutterFreq = 2,
                baseRotationDeg = -28f, rotationSwingDeg = 24f,
                color = Color(0xFFE2B46D), veinColor = Color(0xFF6B441C),
                maxAlpha = 0.86f, variant = 1, driftSlope = 0.30f
            ),
            // Dry warm brown leaf (daun kering)
            LeafParticle(
                initialProgress = 0.77f, baseY = 0.22f, sizeDp = 25f,
                swayAmpFraction = 0.040f, swayFreq = 2, flutterFreq = 2,
                baseRotationDeg = 16f, rotationSwingDeg = 22f,
                color = Color(0xFFB07D4F), veinColor = Color(0xFF4E2E14),
                maxAlpha = 0.90f, variant = 0, driftSlope = 0.40f
            ),
            // Fresh olive-green leaf
            LeafParticle(
                initialProgress = 0.91f, baseY = 0.34f, sizeDp = 19f,
                swayAmpFraction = 0.035f, swayFreq = 2, flutterFreq = 2,
                baseRotationDeg = -14f, rotationSwingDeg = 20f,
                color = Color(0xFF95C15E), veinColor = Color(0xFF2F4A17),
                maxAlpha = 0.82f, variant = 1, driftSlope = 0.34f
            )
        )
        specs.take(leafCount.coerceIn(1, specs.size))
    }

    val geometry = remember {
        val pathA = Path().apply {
            // Fuller botanical leaf
            moveTo(-1.0f, 0.0f)
            cubicTo(-0.55f, -0.76f, 0.45f, -0.70f, 1.0f, 0.0f)
            cubicTo(0.45f, 0.70f, -0.55f, 0.76f, -1.0f, 0.0f)
            close()
        }
        val veinA = Path().apply {
            moveTo(-1.18f, 0.02f)
            quadraticTo(-0.1f, -0.05f, 0.88f, 0.0f)
        }
        val pathB = Path().apply {
            // Slender slightly curled dry/breeze leaf
            moveTo(-1.15f, 0.04f)
            cubicTo(-0.45f, -0.52f, 0.50f, -0.40f, 1.15f, -0.04f)
            cubicTo(0.55f, 0.44f, -0.40f, 0.50f, -1.15f, 0.04f)
            close()
        }
        val veinB = Path().apply {
            moveTo(-1.26f, 0.05f)
            quadraticTo(0.0f, -0.05f, 0.96f, -0.03f)
        }
        LeafGeometry(pathA, veinA, pathB, veinB)
    }

    val transition = rememberInfiniteTransition(label = "gentle_wind_leaves")
    val phase = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "gentle_wind_phase"
    )

    Canvas(modifier = modifier.clipToBounds()) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        val globalPhase = phase.value
        val twoPi = (2.0 * PI).toFloat()

        // One ultra-soft gentle breeze line drifting lazily
        val rp = (globalPhase + 0.25f) % 1f
        val ribbonX = -w * 0.3f + rp * (w * 1.6f)
        val ribbonY = h * 0.28f + sin(rp * twoPi) * h * 0.03f
        val ribbonFade = sin(rp * PI.toFloat()).coerceIn(0f, 1f) * 0.08f * alphaScale
        if (ribbonFade > 0.008f) {
            val p1 = Offset(ribbonX - w * 0.20f, ribbonY - 6f)
            val p2 = Offset(ribbonX, ribbonY + 10f)
            val p3 = Offset(ribbonX + w * 0.18f, ribbonY - 4f)
            drawLine(
                color = Color.White.copy(alpha = ribbonFade),
                start = p1,
                end = p2,
                strokeWidth = 2.2f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White.copy(alpha = ribbonFade * 0.55f),
                start = p2,
                end = p3,
                strokeWidth = 1.5f,
                cap = StrokeCap.Round
            )
        }

        // Single-cycle smooth glide for every leaf (zero sudden jumps!)
        particles.forEach { leaf ->
            val t = (leaf.initialProgress + globalPhase) % 1f

            val x = -w * 0.14f + t * (w * 1.28f)
            val sway = sin(t * twoPi * leaf.swayFreq) * (h * leaf.swayAmpFraction)
            val gentleBob = cos(t * twoPi) * (h * 0.012f)
            val y = leaf.baseY * h + t * h * leaf.driftSlope + sway + gentleBob

            val edgeFade = when {
                t < 0.12f -> t / 0.12f
                t > 0.86f -> (1f - t) / 0.14f
                else -> 1f
            }.coerceIn(0f, 1f)

            val alpha = (leaf.maxAlpha * edgeFade * alphaScale).coerceIn(0f, 1f)
            if (alpha <= 0.01f) return@forEach

            // Very soft slow tumble
            val flutter = 0.58f + 0.42f * ((cos(t * twoPi * leaf.flutterFreq) + 1f) * 0.5f)
            val rotation = leaf.baseRotationDeg + sin(t * twoPi * leaf.swayFreq) * leaf.rotationSwingDeg
            val radiusPx = leaf.sizeDp.dp.toPx() * 0.62f

            val bodyPath = if (leaf.variant == 0) geometry.pathA else geometry.pathB
            val veinPath = if (leaf.variant == 0) geometry.veinA else geometry.veinB

            // Soft shadow pass
            withTransform({
                translate(left = x + 3f, top = y + 5f)
                rotate(degrees = rotation)
                scale(scaleX = radiusPx, scaleY = radiusPx * flutter, pivot = Offset.Zero)
            }) {
                drawPath(
                    path = bodyPath,
                    color = Color(0xFF06211C).copy(alpha = alpha * 0.22f)
                )
            }

            // Leaf fill, gentle outline, and central vein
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
                    color = leaf.veinColor.copy(alpha = alpha * 0.40f),
                    style = Stroke(width = 0.07f, cap = StrokeCap.Round)
                )
                drawPath(
                    path = veinPath,
                    color = leaf.veinColor.copy(alpha = alpha * 0.52f),
                    style = Stroke(width = 0.09f, cap = StrokeCap.Round)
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
