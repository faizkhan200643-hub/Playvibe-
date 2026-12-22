package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.RoomTheme
import com.example.data.VipEntranceEvent
import com.example.data.computeCharmTier
import com.example.data.nameColorById
import com.example.data.vipTierForLevel
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.VelvetSurface
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Evolving VIP nickname renderer:
 * - V0–V5: Crisp White (or custom base color)
 * - V6–V10: Radiant Gold gradient
 * - V11–V15: Animated Royal Rose-Gold shimmer
 * - V16–V20: Animated Celestial Cyan-Gold prism shimmer
 * - V21–V25: Animated Imperial Violet-Flame Gold shimmer
 * - V26–V99: Animated Mythic Sovereign Diamond-Gold rainbow shimmer
 * - V100–V999: Animated Supreme Cosmic Creator rainbow prism shimmer
 */
@Composable
fun VipNicknameText(
    text: String,
    vipLevel: Int,
    style: TextStyle = MaterialTheme.typography.titleMedium,
    baseColor: Color = Color.White,
    maxLines: Int = 1,
    nameColorId: String = "",
    modifier: Modifier = Modifier
) {
    val customColor = nameColorById(nameColorId)
    if (customColor == null && vipLevel < 6) {
        Text(
            text = text,
            style = style,
            color = baseColor,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            modifier = modifier
        )
        return
    }

    val colors = if (customColor != null) {
        customColor.colors.map { Color(it) }
    } else when {
        vipLevel >= 10_000 -> listOf(
            Color(0xFFFFFFFF),
            Color(0xFFFDE047),
            Color(0xFFF43F7A),
            Color(0xFF22D3EE),
            Color(0xFF10F5A0),
            Color(0xFFE879F9),
            Color(0xFFFFFFFF)
        )
        vipLevel >= 1_000 -> listOf(
            Color(0xFFFFF7D6),
            Color(0xFFFBBF24),
            Color(0xFF38BDF8),
            Color(0xFFE879F9),
            Color(0xFFF43F7A),
            Color(0xFF10F5A0)
        )
        vipLevel >= 100 -> listOf(
            Color(0xFFFFFFFF),
            Color(0xFFFBBF24),
            Color(0xFF22D3EE),
            Color(0xFFA855F7),
            Color(0xFFF43F7A),
            Color(0xFF10F5A0),
            Color(0xFFFFF7D6)
        )
        vipLevel >= 26 -> listOf(
            Color(0xFFFFF7D6),
            Color(0xFFFBBF24),
            Color(0xFF22D3EE),
            Color(0xFFE879F9),
            Color(0xFFF43F7A),
            Color(0xFFFDE68A)
        )
        vipLevel >= 21 -> listOf(
            Color(0xFFFFE066),
            Color(0xFFA855F7),
            Color(0xFFF43F7A),
            Color(0xFFFBBF24)
        )
        vipLevel >= 16 -> listOf(
            Color(0xFFFFF7D6),
            Color(0xFF22D3EE),
            Color(0xFFFBBF24),
            Color(0xFFFFFFFF)
        )
        vipLevel >= 11 -> listOf(
            Color(0xFFFBBF24),
            Color(0xFFFFF7D6),
            Color(0xFFF43F7A),
            Color(0xFFFBBF24)
        )
        else -> listOf(
            Color(0xFFFFF3B0),
            Color(0xFFFBBF24),
            Color(0xFFD97706)
        )
    }

    val shouldAnimate = (customColor?.animated == true) || vipLevel >= 11
    val shimmerBrush = if (shouldAnimate) {
        val transition = rememberInfiniteTransition(label = "vipNameShimmer")
        val shift by transition.animateFloat(
            initialValue = 0f,
            targetValue = 520f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = if (vipLevel >= 10_000) 1600 else 2100, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "vipShift"
        )
        Brush.linearGradient(
            colors = colors,
            start = Offset(shift - 240f, 0f),
            end = Offset(shift + 140f, 40f)
        )
    } else {
        Brush.linearGradient(colors = colors)
    }

    Text(
        text = text,
        style = style.copy(
            brush = shimmerBrush,
            fontWeight = FontWeight.ExtraBold
        ),
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

/**
 * Custom Canvas-drawn evolving Charm Emblem (Levels 1–50).
 * Progresses far beyond a plain star or crown:
 * Spark → Crow/Raven Wing → Crescent Blade → Twin Star → Imperial Crown →
 * Phoenix Wings → Diamond Lotus → Celestial Halo → Void Dragon → Eternal Cosmos
 */
@Composable
fun CharmCrestIcon(
    emblemKey: String,
    accentColor: Color,
    secondaryColor: Color,
    size: Dp = 24.dp,
    animated: Boolean = false,
    modifier: Modifier = Modifier
) {
    val pulse = if (animated) {
        val transition = rememberInfiniteTransition(label = "crestPulse")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                tween(2800, easing = LinearEasing),
                RepeatMode.Restart
            ),
            label = "crestPhase"
        ).value
    } else 0f

    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val r = this.size.minDimension / 2f

        // Ambient glow disc for high tiers
        drawCircle(
            brush = Brush.radialGradient(
                listOf(accentColor.copy(alpha = 0.36f), Color.Transparent),
                center = Offset(cx, cy),
                radius = r * 1.05f
            ),
            radius = r * 1.05f,
            center = Offset(cx, cy)
        )

        when (emblemKey) {
            "SPARK" -> {
                drawMultiStar(cx, cy, r * 0.78f, r * 0.28f, 4, accentColor, secondaryColor)
            }
            "RAVEN" -> {
                // Iconic Crow / Raven wing spread crest
                drawWings(cx, cy, r, accentColor, secondaryColor, wingStyle = 0)
                drawCircle(color = Color(0xFF0A0614), radius = r * 0.26f, center = Offset(cx, cy))
                drawCircle(color = accentColor, radius = r * 0.14f, center = Offset(cx, cy))
                drawCircle(color = Color.White, radius = r * 0.06f, center = Offset(cx + r * 0.04f, cy - r * 0.04f))
            }
            "CRESCENT" -> {
                drawCircle(color = accentColor, radius = r * 0.65f, center = Offset(cx, cy))
                drawCircle(color = Color(0xFF0B0718), radius = r * 0.54f, center = Offset(cx + r * 0.22f, cy - r * 0.08f))
                drawMultiStar(cx + r * 0.32f, cy - r * 0.26f, r * 0.25f, r * 0.08f, 4, secondaryColor, Color.White)
            }
            "STAR" -> {
                drawCircle(color = secondaryColor.copy(0.55f), radius = r * 0.85f, center = Offset(cx, cy), style = Stroke(width = r * 0.08f))
                drawMultiStar(cx, cy, r * 0.82f, r * 0.34f, 8, accentColor, Color.White)
            }
            "CROWN" -> {
                val crown = Path().apply {
                    moveTo(cx - r * 0.72f, cy + r * 0.45f)
                    lineTo(cx - r * 0.82f, cy - r * 0.32f)
                    lineTo(cx - r * 0.34f, cy + r * 0.02f)
                    lineTo(cx, cy - r * 0.66f)
                    lineTo(cx + r * 0.34f, cy + r * 0.02f)
                    lineTo(cx + r * 0.82f, cy - r * 0.32f)
                    lineTo(cx + r * 0.72f, cy + r * 0.45f)
                    close()
                }
                drawPath(crown, brush = Brush.verticalGradient(listOf(Color(0xFFFFF7D6), accentColor, secondaryColor)))
                drawCircle(color = Color(0xFFF43F7A), radius = r * 0.14f, center = Offset(cx, cy + r * 0.18f))
                drawCircle(color = Color.White, radius = r * 0.09f, center = Offset(cx, cy - r * 0.68f))
            }
            "PHOENIX" -> {
                drawWings(cx, cy, r, accentColor, secondaryColor, wingStyle = 1)
                drawDiamond(cx, cy, r * 0.42f, r * 0.65f, Color(0xFFFFF3B0), accentColor)
            }
            "LOTUS" -> {
                for (i in 0 until 6) {
                    val ang = (i * 60f + pulse * 40f) * PI.toFloat() / 180f
                    val px = cx + cos(ang) * r * 0.44f
                    val py = cy + sin(ang) * r * 0.44f
                    drawCircle(
                        brush = Brush.radialGradient(listOf(Color.White, accentColor.copy(0.8f)), Offset(px, py), r * 0.38f),
                        radius = r * 0.32f,
                        center = Offset(px, py)
                    )
                }
                drawDiamond(cx, cy, r * 0.34f, r * 0.44f, Color.White, secondaryColor)
            }
            "SERAPH" -> {
                val spin = pulse * 360f
                drawCircle(color = accentColor, radius = r * 0.86f, center = Offset(cx, cy), style = Stroke(width = r * 0.1f))
                for (i in 0 until 8) {
                    val ang = ((i * 45f) + spin) * PI.toFloat() / 180f
                    drawLine(
                        color = secondaryColor,
                        start = Offset(cx + cos(ang) * r * 0.56f, cy + sin(ang) * r * 0.56f),
                        end = Offset(cx + cos(ang) * r * 0.96f, cy + sin(ang) * r * 0.96f),
                        strokeWidth = r * 0.09f,
                        cap = StrokeCap.Round
                    )
                }
                drawWings(cx, cy, r * 0.78f, Color.White, accentColor, wingStyle = 1)
                drawMultiStar(cx, cy, r * 0.42f, r * 0.16f, 4, Color(0xFFFFF7D6), secondaryColor)
            }
            "DRAGON" -> {
                // Horned mythic void-dragon shield emblem
                drawWings(cx, cy, r, secondaryColor, accentColor, wingStyle = 2)
                val shield = Path().apply {
                    moveTo(cx, cy - r * 0.72f)
                    lineTo(cx + r * 0.52f, cy - r * 0.25f)
                    lineTo(cx + r * 0.35f, cy + r * 0.55f)
                    lineTo(cx, cy + r * 0.82f)
                    lineTo(cx - r * 0.35f, cy + r * 0.55f)
                    lineTo(cx - r * 0.52f, cy - r * 0.25f)
                    close()
                }
                drawPath(shield, brush = Brush.verticalGradient(listOf(accentColor, Color(0xFF1F0A3D))))
                drawPath(shield, color = RadiantGold, style = Stroke(width = r * 0.08f))
                drawCircle(color = RadiantGold, radius = r * 0.22f, center = Offset(cx, cy))
                drawCircle(color = Color.White, radius = r * 0.1f, center = Offset(cx, cy))
            }
            else -> {
                // "COSMOS" — Ultimate Level 46-50 Sovereign Galaxy Relic
                val spin = pulse * 2f * PI.toFloat()
                drawCircle(
                    brush = Brush.sweepGradient(listOf(accentColor, secondaryColor, RadiantGold, Color(0xFF22D3EE), accentColor)),
                    radius = r * 0.9f,
                    center = Offset(cx, cy),
                    style = Stroke(width = r * 0.12f)
                )
                drawOvalRing(cx, cy, r * 0.95f, r * 0.36f, spin, secondaryColor)
                drawOvalRing(cx, cy, r * 0.86f, r * 0.34f, -spin + 0.9f, RadiantGold)
                drawMultiStar(cx, cy, r * 0.62f, r * 0.24f, 6, Color(0xFFFFF7D6), accentColor)
                drawDiamond(cx, cy, r * 0.28f, r * 0.38f, Color.White, secondaryColor)
            }
        }
    }
}

private fun DrawScope.drawMultiStar(
    cx: Float,
    cy: Float,
    outerR: Float,
    innerR: Float,
    points: Int,
    color1: Color,
    color2: Color
) {
    val path = Path()
    val step = PI.toFloat() / points
    for (i in 0 until points * 2) {
        val rad = if (i % 2 == 0) outerR else innerR
        val ang = i * step - (PI.toFloat() / 2f)
        val x = cx + cos(ang) * rad
        val y = cy + sin(ang) * rad
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, brush = Brush.radialGradient(listOf(color2, color1), Offset(cx, cy), outerR))
}

private fun DrawScope.drawDiamond(
    cx: Float,
    cy: Float,
    halfW: Float,
    halfH: Float,
    topColor: Color,
    bottomColor: Color
) {
    val p = Path().apply {
        moveTo(cx, cy - halfH)
        lineTo(cx + halfW, cy)
        lineTo(cx, cy + halfH)
        lineTo(cx - halfW, cy)
        close()
    }
    drawPath(p, brush = Brush.verticalGradient(listOf(topColor, bottomColor)))
}

private fun DrawScope.drawWings(
    cx: Float,
    cy: Float,
    r: Float,
    primary: Color,
    secondary: Color,
    wingStyle: Int
) {
    val sweep = Brush.linearGradient(listOf(secondary, primary))
    val left = Path().apply {
        moveTo(cx, cy + r * 0.16f)
        lineTo(cx - r * (if (wingStyle == 2) 0.96f else 0.92f), cy - r * (if (wingStyle == 0) 0.42f else 0.56f))
        lineTo(cx - r * 0.62f, cy + r * 0.02f)
        lineTo(cx - r * 0.78f, cy + r * 0.24f)
        lineTo(cx - r * 0.22f, cy + r * 0.42f)
        close()
    }
    val right = Path().apply {
        moveTo(cx, cy + r * 0.16f)
        lineTo(cx + r * (if (wingStyle == 2) 0.96f else 0.92f), cy - r * (if (wingStyle == 0) 0.42f else 0.56f))
        lineTo(cx + r * 0.62f, cy + r * 0.02f)
        lineTo(cx + r * 0.78f, cy + r * 0.24f)
        lineTo(cx + r * 0.22f, cy + r * 0.42f)
        close()
    }
    drawPath(left, brush = sweep)
    drawPath(right, brush = sweep)
}

private fun DrawScope.drawOvalRing(cx: Float, cy: Float, rx: Float, ry: Float, angle: Float, color: Color) {
    val pts = 24
    val path = Path()
    for (i in 0..pts) {
        val t = (i.toFloat() / pts) * 2f * PI.toFloat()
        val lx = cos(t) * rx
        val ly = sin(t) * ry
        val x = cx + lx * cos(angle) - ly * sin(angle)
        val y = cy + lx * sin(angle) + ly * cos(angle)
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    drawPath(path, color = color.copy(0.8f), style = Stroke(width = rx * 0.08f))
}

@Composable
fun CharmBadgePill(
    charm: Long,
    showGroup: Boolean = false,
    modifier: Modifier = Modifier
) {
    val tier = computeCharmTier(charm)
    val accent = Color(tier.accentHex)
    val secondary = Color(tier.secondaryHex)
    Surface(
        color = VelvetSurface.copy(alpha = 0.92f),
        shape = CircleShape,
        modifier = modifier.border(
            width = if (tier.level >= 21) 1.4.dp else 1.dp,
            brush = Brush.horizontalGradient(listOf(accent, secondary)),
            shape = CircleShape
        )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            CharmCrestIcon(
                emblemKey = tier.emblemKey,
                accentColor = accent,
                secondaryColor = secondary,
                size = 16.dp,
                animated = tier.level >= 31
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = if (showGroup) "C.${tier.level} ${tier.groupName}" else "C.${tier.level}",
                style = MaterialTheme.typography.labelSmall,
                color = if (tier.level >= 21) RadiantGold else accent,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
        }
    }
}

/**
 * 3D-perspective animated Room Theme Stage rendered entirely on Canvas.
 * Includes a rolling vanishing-point 3D floor grid, sweeping volumetric spotlights,
 * layered parallax arches/portal/aurora/cityscape silhouettes, reflective horizon glow,
 * and depth-sorted floating particles. Works both full-screen in LiveRoom and miniature in Shop.
 */
@Composable
fun Room3DThemeStage(
    theme: RoomTheme,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "room3dStage")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(if (compact) 7000 else 9500, easing = LinearEasing), RepeatMode.Restart),
        label = "room3dPhase"
    )
    val sway by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(6500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "room3dSway"
    )

    val topColor = Color(theme.topHex)
    val midColor = Color(theme.midHex)
    val bottomColor = Color(theme.bottomHex)
    val accent = Color(theme.accentHex)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val horizonY = h * if (compact) 0.56f else 0.44f
        val vanishX = w * 0.5f + sway * w * 0.045f

        // 1. Deep 3D atmospheric sky gradient
        drawRect(
            brush = Brush.verticalGradient(listOf(topColor, midColor, bottomColor))
        )

        // 2. Central glowing radial aura on the horizon
        drawCircle(
            brush = Brush.radialGradient(
                listOf(accent.copy(alpha = 0.42f), accent.copy(alpha = 0.14f), Color.Transparent),
                center = Offset(vanishX, horizonY),
                radius = w * 0.65f
            ),
            radius = w * 0.65f,
            center = Offset(vanishX, horizonY)
        )

        // 3. Sweeping 3D volumetric spotlight cones from stage ceiling
        if (!compact) {
            listOf(0.18f to 1f, 0.82f to -1f, 0.5f to 0.5f).forEachIndexed { idx, (anchorFrac, dir) ->
                val ax = w * anchorFrac
                val sweepOffset = sin((phase * 2f * PI.toFloat()) + idx * 1.9f) * w * 0.16f * dir
                val cone = Path().apply {
                    moveTo(ax - w * 0.03f, 0f)
                    lineTo(ax + w * 0.03f, 0f)
                    lineTo(vanishX + sweepOffset + w * 0.22f, horizonY + h * 0.18f)
                    lineTo(vanishX + sweepOffset - w * 0.22f, horizonY + h * 0.18f)
                    close()
                }
                drawPath(
                    cone,
                    brush = Brush.verticalGradient(
                        listOf(
                            (if (idx == 1) RadiantGold else accent).copy(alpha = 0.18f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = horizonY + h * 0.18f
                    )
                )
            }
        }

        // 4. Theme-specific 3D parallax architecture / backdrop centerpiece
        when (theme.sceneStyle) {
            "ROYAL_PALACE", "DIAMOND_CATHEDRAL", "EMERALD_TEMPLE" -> {
                // 3D receding glowing cathedral/palace arches
                val archCount = if (compact) 3 else 5
                for (i in 0 until archCount) {
                    val depth = ((i.toFloat() / archCount) + phase * 0.2f) % 1f
                    val scale = 0.28f + depth * 0.82f
                    val archW = w * 0.52f * scale
                    val archH = horizonY * 0.92f * scale
                    val alpha = (1f - depth * 0.45f) * 0.5f
                    drawCircle(
                        color = (if (i % 2 == 0) accent else RadiantGold).copy(alpha = alpha),
                        radius = archW * 0.7f,
                        center = Offset(vanishX, horizonY - archH * 0.22f),
                        style = Stroke(width = (1.5f + depth * 3.5f))
                    )
                }
            }
            "GALAXY_PORTAL", "COSMOS_NEBULA", "OMNI_THRONE" -> {
                // 3D tilted rotating orbital galaxy rings / divine portal
                val spin = phase * 2f * PI.toFloat()
                drawOvalRing(vanishX, horizonY - h * 0.08f, w * 0.46f, h * 0.09f, 0.2f + sin(spin) * 0.12f, accent)
                drawOvalRing(vanishX, horizonY - h * 0.08f, w * 0.36f, h * 0.07f, -0.25f + cos(spin) * 0.12f, RadiantGold)
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color.White.copy(0.65f), accent.copy(0.42f), Color.Transparent),
                        center = Offset(vanishX, horizonY - h * 0.08f),
                        radius = w * 0.22f
                    ),
                    radius = w * 0.22f,
                    center = Offset(vanishX, horizonY - h * 0.08f)
                )
            }
            "BLOOD_ECLIPSE" -> {
                // Dramatic crimson eclipsed moon above 3D stage
                val moonR = (if (compact) h * 0.22f else w * 0.19f)
                val moonC = Offset(vanishX, horizonY - moonR * 0.95f)
                drawCircle(
                    brush = Brush.radialGradient(listOf(accent.copy(0.65f), Color.Transparent), moonC, moonR * 1.9f),
                    radius = moonR * 1.9f,
                    center = moonC
                )
                drawCircle(color = Color(0xFF1A0308), radius = moonR, center = moonC)
                drawCircle(color = accent, radius = moonR, center = moonC, style = Stroke(width = 3.5f))
            }
            "CYBER_TUNNEL" -> {
                // 3D neon skyline towers with perspective parallax
                val bars = if (compact) 7 else 13
                for (i in 0 until bars) {
                    val norm = (i.toFloat() / (bars - 1)) - 0.5f
                    val bx = vanishX + norm * w * 1.05f + sway * norm * 16f
                    val bh = (0.14f + (kotlin.math.abs(norm) * 0.32f) + ((i * 7) % 5) * 0.04f) * horizonY * 1.6f
                    val bw = w / (bars * 1.45f)
                    drawRect(
                        color = accent.copy(alpha = 0.22f),
                        topLeft = Offset(bx - bw / 2f, horizonY - bh),
                        size = androidx.compose.ui.geometry.Size(bw, bh)
                    )
                    drawLine(
                        color = accent.copy(alpha = 0.7f),
                        start = Offset(bx - bw / 2f, horizonY - bh),
                        end = Offset(bx + bw / 2f, horizonY - bh),
                        strokeWidth = 2.5f
                    )
                }
            }
            "AURORA_PEAKS" -> {
                // Flowing glowing 3D aurora ribbons across the upper sky
                for (rIdx in 0..2) {
                    val path = Path()
                    val baseY = horizonY * (0.35f + rIdx * 0.22f)
                    path.moveTo(0f, baseY)
                    val steps = 16
                    for (s in 1..steps) {
                        val t = s.toFloat() / steps
                        val y = baseY + sin(t * 5f + phase * 2f * PI.toFloat() + rIdx) * h * 0.045f
                        path.lineTo(t * w, y)
                    }
                    drawPath(
                        path,
                        color = (if (rIdx == 1) Color(0xFF10F5A0) else accent).copy(alpha = 0.32f),
                        style = Stroke(width = if (compact) 8f else 18f, cap = StrokeCap.Round)
                    )
                }
            }
            "INFERNO_VOLCANO" -> {
                // Glowing molten horizon ring + pulsing volcano aura
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(RadiantGold.copy(0.45f), Color(0xFFF97316).copy(0.32f), Color.Transparent),
                        center = Offset(vanishX, horizonY),
                        radius = w * 0.45f
                    ),
                    radius = w * 0.45f,
                    center = Offset(vanishX, horizonY)
                )
            }
            "SAKURA_GARDEN" -> {
                // Soft drifting moonlight halo + glowing blossom silhouettes
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFFFFD6EC).copy(0.45f), accent.copy(0.18f), Color.Transparent),
                        center = Offset(vanishX, horizonY - h * 0.14f),
                        radius = w * 0.38f
                    ),
                    radius = w * 0.38f,
                    center = Offset(vanishX, horizonY - h * 0.14f)
                )
            }
            else -> {
                // "NEON_GRID" — Synthwave dual glowing rings & floating prism horizon
                drawCircle(
                    brush = Brush.verticalGradient(listOf(accent.copy(0.62f), RadiantGold.copy(0.28f), Color.Transparent)),
                    radius = w * (if (compact) 0.24f else 0.21f),
                    center = Offset(vanishX, horizonY - h * 0.03f)
                )
            }
        }

        // 5. Perspective 3D vanishing-point floor grid (continuous forward camera motion)
        val floorH = h - horizonY
        // Horizontal receding grid lines using quadratic depth projection
        val hLines = if (compact) 5 else 10
        for (i in 0 until hLines) {
            val raw = ((i.toFloat() / hLines) + phase * 1.0f) % 1f
            val proj = raw * raw // accelerates toward viewer = true 3D depth feel!
            val y = horizonY + proj * floorH
            drawLine(
                color = accent.copy(alpha = (0.12f + proj * 0.52f).coerceIn(0f, 0.7f)),
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = (1f + proj * 2.2f)
            )
        }
        // Perspective radial floor spokes converging to vanishing point
        val spokes = if (compact) 8 else 14
        for (i in -spokes / 2..spokes / 2) {
            val bottomX = vanishX + i * (w * 0.24f)
            drawLine(
                brush = Brush.verticalGradient(
                    listOf(accent.copy(alpha = 0.08f), accent.copy(alpha = 0.45f)),
                    startY = horizonY,
                    endY = h
                ),
                start = Offset(vanishX, horizonY),
                end = Offset(bottomX, h),
                strokeWidth = 1.6f
            )
        }

        // 6. Crisp glowing horizon light bar
        drawLine(
            brush = Brush.horizontalGradient(
                listOf(Color.Transparent, accent.copy(0.9f), Color.White.copy(0.95f), accent.copy(0.9f), Color.Transparent)
            ),
            start = Offset(0f, horizonY),
            end = Offset(w, horizonY),
            strokeWidth = if (compact) 2f else 3.5f
        )

        // 7. Depth-layered floating 3D bokeh / embers / petals / stars
        val pCount = if (compact) 10 else 22
        for (i in 0 until pCount) {
            val drift = (phase + i * 0.13f) % 1f
            val depth = 0.4f + (i % 4) * 0.25f
            val px = ((i * 0.37f) % 1f) * w + sin(drift * 2f * PI.toFloat() + i) * 18f * depth
            val py = ((1f - drift) * h + (i * 47f)) % h
            val pAlpha = sin(drift * PI.toFloat()).coerceIn(0f, 1f) * (0.28f + depth * 0.32f)
            val pColor = when (i % 3) {
                0 -> accent
                1 -> RadiantGold
                else -> Color.White
            }
            drawCircle(
                color = pColor.copy(alpha = pAlpha),
                radius = (1.6f + depth * (if (compact) 1.5f else 3.2f)),
                center = Offset(px, py)
            )
        }
    }
}

/**
 * Subtle floating ambient purple & gold particles for live gaming atmosphere.
 */
@Composable
fun AmbientStageParticles(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "ambientParticles")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "pPhase"
    )
    val seeds = remember {
        listOf(
            0.08f to 0.22f, 0.22f to 0.68f, 0.35f to 0.14f, 0.48f to 0.80f,
            0.61f to 0.32f, 0.74f to 0.72f, 0.85f to 0.18f, 0.92f to 0.56f,
            0.15f to 0.45f, 0.55f to 0.50f, 0.79f to 0.40f, 0.30f to 0.88f
        )
    }
    Canvas(modifier = modifier) {
        seeds.forEachIndexed { idx, (fx, fy) ->
            val drift = (phase + idx * 0.11f) % 1f
            val x = (fx * size.width) + sin(drift * 2f * PI.toFloat() + idx) * 18f
            val y = ((fy - drift * 0.35f + 1f) % 1f) * size.height
            val alpha = sin(drift * PI.toFloat()).coerceIn(0f, 1f) * 0.45f
            val color = when (idx % 3) {
                0 -> Color(0xFFA855F7)
                1 -> Color(0xFFFBBF24)
                else -> Color(0xFF22D3EE)
            }
            val radius = (3f + (idx % 3) * 2.2f)
            drawCircle(color = color.copy(alpha = alpha), radius = radius, center = Offset(x, y))
        }
    }
}

/**
 * Dramatic WePlay / Bigo-style animated VIP Room Entrance Banner.
 * Scales visually with VIP level 1–30 (Gold Cruise → Yacht → Jet → Pegasus → Dragon → Cosmic Throne).
 */
@Composable
fun VipEntranceBannerOverlay(
    event: VipEntranceEvent?,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val beamProgress = remember(event?.triggerId) { Animatable(0f) }

    LaunchedEffect(event?.triggerId) {
        if (event != null) {
            beamProgress.snapTo(0f)
            beamProgress.animateTo(1f, animationSpec = tween(2900, easing = FastOutSlowInEasing))
            delay(250L)
            onFinished()
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 14.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        AnimatedVisibility(
            visible = event != null,
            enter = slideInHorizontally(initialOffsetX = { -it }) + fadeIn(tween(260)),
            exit = slideOutHorizontally(targetOffsetX = { it }) + fadeOut(tween(260))
        ) {
            if (event != null) {
                val tier = vipTierForLevel(event.vipLevel.coerceIn(0, 99999))
                val accent = Color(tier.accentHex)
                val p = beamProgress.value
                val highTier = tier.level >= 15
                val godTier = tier.level >= 25
                val omniTier = tier.level >= 1000

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    ObsidianNight.copy(alpha = 0.96f),
                                    accent.copy(alpha = if (godTier) 0.42f else 0.28f),
                                    Color(0xFF1A0738).copy(alpha = 0.96f)
                                )
                            )
                        )
                        .border(
                            width = if (godTier) 2.5.dp else if (highTier) 2.dp else 1.5.dp,
                            brush = Brush.horizontalGradient(
                                if (godTier) listOf(RadiantGold, Color(0xFF22D3EE), Color(0xFFE879F9), RadiantGold)
                                else listOf(accent, RadiantGold, accent)
                            ),
                            shape = RoundedCornerShape(24.dp)
                        )
                        .clickable { onFinished() }
                ) {
                    // Sweeping entrance spotlight beam & flying sparks
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val beamX = -size.width * 0.2f + (size.width * 1.4f * p)
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.22f), accent.copy(0.28f), Color.Transparent),
                                startX = beamX - 90f,
                                endX = beamX + 90f
                            )
                        )
                        val sparkCount = if (omniTier) 28 else if (godTier) 18 else if (highTier) 12 else 6
                        for (i in 0 until sparkCount) {
                            val fx = ((i * 0.17f + p * 1.3f) % 1f) * size.width
                            val fy = ((i * 0.37f + 0.1f) % 0.85f) * size.height + 6f
                            drawCircle(
                                color = (if (i % 2 == 0) RadiantGold else accent).copy(alpha = 0.7f * (1f - p * 0.4f)),
                                radius = (2.5f + (i % 3) * 1.5f),
                                center = Offset(fx, fy)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        PlayerAvatar(
                            avatarStyle = event.avatarStyle,
                            frameStyle = if (tier.level >= 11) 3 else if (tier.level >= 6) 2 else 1,
                            size = 46.dp,
                            speaking = tier.level >= 6
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                VipNicknameText(
                                    text = event.userName,
                                    vipLevel = tier.level,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                VipBadgePill(tier.level)
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "entered via ${tier.entranceName}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.9f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (event.charm > 0L) {
                                    CharmBadgePill(charm = event.charm)
                                }
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.22f))
                                .border(1.5.dp, accent.copy(0.8f), CircleShape)
                        ) {
                            Text(tier.entranceEmoji, fontSize = 26.sp)
                        }
                    }
                }
            }
        }
    }
}
