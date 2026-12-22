package com.example.ui.components

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.Dialog
import com.example.data.CpRingDef
import com.example.data.GiftBurstEvent
import com.example.data.RewardOpenResult
import com.example.data.profileTagById
import com.example.data.vipTierForLevel
import com.example.ui.theme.ElectricCoral
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.LiveEmerald
import com.example.ui.theme.NeonAqua
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.PartyLavender
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.VelvetSurface
import com.example.ui.theme.VioletGlow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class AvatarPreset(
    val label: String,
    val icon: ImageVector,
    val startColor: Color,
    val endColor: Color
)

val AVATAR_PRESETS = listOf(
    AvatarPreset("Shadow", Icons.Rounded.SportsEsports, Color(0xFF8B5CF6), Color(0xFFEC4899)),
    AvatarPreset("Neon DJ", Icons.Rounded.Headphones, Color(0xFF06B6D4), Color(0xFF8B5CF6)),
    AvatarPreset("Nova", Icons.Rounded.RocketLaunch, Color(0xFF6366F1), Color(0xFFC084FC)),
    AvatarPreset("Inferno", Icons.Rounded.LocalFireDepartment, Color(0xFFF43F7A), Color(0xFFFBBF24)),
    AvatarPreset("Kitsune", Icons.Rounded.Pets, Color(0xFFD946EF), Color(0xFFFB7185)),
    AvatarPreset("Astral", Icons.Rounded.AutoAwesome, Color(0xFF22D3EE), Color(0xFFA855F7))
)

val FAMILY_EMBLEMS = listOf(
    AvatarPreset("Crown", Icons.Rounded.WorkspacePremium, Color(0xFFFBBF24), Color(0xFFF43F7A)),
    AvatarPreset("Shield", Icons.Rounded.Shield, Color(0xFF8B5CF6), Color(0xFF22D3EE)),
    AvatarPreset("Phoenix", Icons.Rounded.Whatshot, Color(0xFFF43F7A), Color(0xFFF59E0B)),
    AvatarPreset("Astral", Icons.Rounded.Star, Color(0xFFA855F7), Color(0xFFEC4899)),
    AvatarPreset("Rocket", Icons.Rounded.RocketLaunch, Color(0xFF6366F1), Color(0xFF22D3EE)),
    AvatarPreset("Diamond", Icons.Rounded.Diamond, Color(0xFF22D3EE), Color(0xFFC084FC))
)

val FRAME_LABELS = listOf("Obsidian", "Neon Cyan", "Royal Purple", "Sovereign Gold")

@Composable
fun frameBrush(frameStyle: Int): Brush = when (frameStyle.coerceIn(0, 3)) {
    1 -> Brush.linearGradient(listOf(NeonAqua, RoyalPurple))
    2 -> Brush.linearGradient(listOf(ElectricViolet, ElectricCoral, VioletGlow))
    3 -> Brush.linearGradient(listOf(RadiantGold, ElectricCoral, ElectricViolet))
    else -> Brush.linearGradient(listOf(GlassBorder, RoyalPurple.copy(alpha = 0.6f)))
}

@Composable
fun PlayerAvatar(
    avatarStyle: Int,
    frameStyle: Int = 0,
    size: Dp = 48.dp,
    speaking: Boolean = false,
    modifier: Modifier = Modifier
) {
    val preset = AVATAR_PRESETS[avatarStyle.coerceIn(0, AVATAR_PRESETS.lastIndex)]
    val pulse = rememberInfiniteTransition(label = "speakPulse")
    val ringScale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = if (speaking) 1.24f else 1f,
        animationSpec = infiniteRepeatable(tween(600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "ringScale"
    )
    val ringAlpha by pulse.animateFloat(
        initialValue = if (speaking) 0.85f else 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "ringAlpha"
    )

    Box(contentAlignment = Alignment.Center, modifier = modifier.size(size)) {
        if (speaking) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .scale(ringScale)
                    .clip(CircleShape)
                    .border(2.5.dp, LiveEmerald.copy(alpha = ringAlpha), CircleShape)
            )
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .border(
                    width = if (speaking || frameStyle > 0) 2.5.dp else 1.5.dp,
                    brush = if (speaking) Brush.linearGradient(listOf(LiveEmerald, ElectricViolet)) else frameBrush(frameStyle),
                    shape = CircleShape
                )
                .padding(3.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(preset.startColor, preset.endColor)))
        ) {
            Icon(
                imageVector = preset.icon,
                contentDescription = "${preset.label} avatar",
                tint = Color.White,
                modifier = Modifier.size(size * 0.52f)
            )
        }
    }
}

@Composable
fun FamilyEmblem(emblemStyle: Int, size: Dp = 52.dp, modifier: Modifier = Modifier) {
    val preset = FAMILY_EMBLEMS[emblemStyle.coerceIn(0, FAMILY_EMBLEMS.lastIndex)]
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.3f))
            .background(Brush.linearGradient(listOf(preset.startColor, preset.endColor)))
            .border(1.5.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(size * 0.3f))
    ) {
        Icon(
            imageVector = preset.icon,
            contentDescription = "${preset.label} family emblem",
            tint = Color.White,
            modifier = Modifier.size(size * 0.55f)
        )
    }
}

@Composable
fun VipBadgePill(vipLevel: Int, modifier: Modifier = Modifier) {
    val safeLevel = vipLevel.coerceIn(0, 99999)
    val tier = vipTierForLevel(safeLevel)
    val accent = Color(tier.accentHex)
    val borderBrush = when {
        safeLevel >= 10_000 -> Brush.horizontalGradient(listOf(Color.White, RadiantGold, ElectricCoral, NeonAqua, LiveEmerald, ElectricViolet, RadiantGold))
        safeLevel >= 1_000 -> Brush.horizontalGradient(listOf(RadiantGold, NeonAqua, ElectricCoral, ElectricViolet, RadiantGold))
        safeLevel >= 100 -> Brush.horizontalGradient(listOf(RadiantGold, NeonAqua, ElectricCoral, LiveEmerald, RadiantGold))
        safeLevel >= 26 -> Brush.horizontalGradient(listOf(RadiantGold, NeonAqua, ElectricCoral, RadiantGold))
        safeLevel >= 16 -> Brush.horizontalGradient(listOf(RadiantGold, NeonAqua, accent))
        safeLevel >= 6 -> Brush.horizontalGradient(listOf(RadiantGold, accent, RadiantGold))
        else -> Brush.horizontalGradient(listOf(accent.copy(0.65f), accent.copy(0.45f)))
    }
    val icon = when {
        safeLevel >= 21 -> Icons.Rounded.AutoAwesome
        safeLevel >= 11 -> Icons.Rounded.Diamond
        safeLevel >= 6 -> Icons.Rounded.WorkspacePremium
        else -> Icons.Rounded.Shield
    }
    val labelText = when {
        safeLevel <= 0 -> "V0"
        safeLevel >= 10_000 -> "VIP ${safeLevel / 1000}K"
        else -> "VIP $safeLevel"
    }
    Surface(
        color = if (safeLevel >= 6) ObsidianNight.copy(alpha = 0.88f) else accent.copy(alpha = 0.18f),
        shape = CircleShape,
        modifier = modifier.border(if (safeLevel >= 1000) 1.7.dp else if (safeLevel >= 11) 1.4.dp else 1.dp, borderBrush, CircleShape)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Icon(icon, null, tint = if (safeLevel >= 6) RadiantGold else accent, modifier = Modifier.size(12.dp))
            Spacer(Modifier.width(3.dp))
            Text(
                text = labelText,
                style = MaterialTheme.typography.labelSmall,
                color = if (safeLevel >= 6) RadiantGold else accent,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
        }
    }
}

@Composable
fun ProfileTagPill(tagId: String, modifier: Modifier = Modifier) {
    val tag = profileTagById(tagId) ?: return
    val c1 = Color(tag.accentHex)
    val c2 = Color(tag.secondaryHex)
    Surface(
        color = ObsidianNight.copy(alpha = 0.88f),
        shape = CircleShape,
        modifier = modifier.border(
            width = 1.dp,
            brush = Brush.horizontalGradient(listOf(c1, c2)),
            shape = CircleShape
        )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
        ) {
            Text(tag.emoji, fontSize = 10.sp)
            Spacer(Modifier.width(3.dp))
            Text(
                text = tag.label,
                style = MaterialTheme.typography.labelSmall,
                color = c1,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 10.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
fun CpRingEmblem(
    ring: CpRingDef?,
    size: Dp = 44.dp,
    animated: Boolean = true,
    modifier: Modifier = Modifier
) {
    val primary = if (ring != null) Color(ring.accentHex) else VioletGlow.copy(alpha = 0.7f)
    val secondary = if (ring != null) Color(ring.secondaryHex) else ElectricCoral.copy(alpha = 0.6f)
    val design = ring?.designKey ?: "BAND"
    val transition = rememberInfiniteTransition(label = "cpRingPulse")
    val spin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "cpSpin"
    )
    val glowAlpha by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "cpGlowAlpha"
    )
    Box(contentAlignment = Alignment.Center, modifier = modifier.size(size)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val r = this.size.minDimension / 2f
            val cx = w / 2f
            val cy = h / 2f + r * 0.08f
            val bandR = r * 0.56f

            // 1. Soft atmospheric radial aura halo
            if (animated && ring != null) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(primary.copy(alpha = 0.45f * glowAlpha), secondary.copy(alpha = 0.2f * glowAlpha), Color.Transparent),
                        center = Offset(cx, h / 2f),
                        radius = r * 1.04f
                    ),
                    radius = r * 1.04f,
                    center = Offset(cx, h / 2f)
                )
            }

            // 2. Luxury orbital rings for high-tier designs (GALAXY, OMNI, INFINITY, GENESIS, SOLAR, AURORA)
            if (design in listOf("GALAXY", "OMNI", "INFINITY", "GENESIS", "SOLAR", "AURORA", "DRAGON")) {
                val rot = if (animated) spin * 2f * PI.toFloat() else 0.4f
                val orbColor = if (design == "SOLAR" || design == "OMNI") RadiantGold else secondary
                drawCircle(
                    brush = Brush.sweepGradient(listOf(primary.copy(0.2f), orbColor.copy(0.95f), Color.White, orbColor.copy(0.2f))),
                    radius = r * 0.88f,
                    center = Offset(cx, h / 2f),
                    style = Stroke(width = (r * 0.06f).coerceAtLeast(1.5f))
                )
                // Orbiting sparkle moon
                val mx = cx + cos(rot) * r * 0.88f
                val my = (h / 2f) + sin(rot) * r * 0.88f
                drawCircle(color = Color.White, radius = (r * 0.08f).coerceAtLeast(2f), center = Offset(mx, my))
                if (design in listOf("GENESIS", "OMNI", "INFINITY")) {
                    val mx2 = cx + cos(rot + PI.toFloat()) * r * 0.88f
                    val my2 = (h / 2f) + sin(rot + PI.toFloat()) * r * 0.88f
                    drawCircle(color = RadiantGold, radius = (r * 0.07f).coerceAtLeast(1.8f), center = Offset(mx2, my2))
                }
            }

            // 3. Royal side wings for PHOENIX, DRAGON, DEITY, CROWN
            if (design in listOf("PHOENIX", "DRAGON", "DEITY")) {
                val wingL = Path().apply {
                    moveTo(cx - bandR * 0.8f, cy)
                    lineTo(cx - r * 0.98f, cy - r * 0.44f)
                    lineTo(cx - r * 0.72f, cy + r * 0.06f)
                    lineTo(cx - r * 0.82f, cy + r * 0.28f)
                    lineTo(cx - bandR * 0.6f, cy + r * 0.22f)
                    close()
                }
                val wingR = Path().apply {
                    moveTo(cx + bandR * 0.8f, cy)
                    lineTo(cx + r * 0.98f, cy - r * 0.44f)
                    lineTo(cx + r * 0.72f, cy + r * 0.06f)
                    lineTo(cx + r * 0.82f, cy + r * 0.28f)
                    lineTo(cx + bandR * 0.6f, cy + r * 0.22f)
                    close()
                }
                val wingBrush = Brush.linearGradient(listOf(primary, secondary, RadiantGold))
                drawPath(wingL, brush = wingBrush)
                drawPath(wingR, brush = wingBrush)
            }

            // 4. Outer metallic ring bevel & dark inner shadow (true 3D jeweler band)
            drawCircle(
                color = ObsidianNight.copy(alpha = 0.8f),
                radius = bandR + r * 0.09f,
                center = Offset(cx, cy),
                style = Stroke(width = (r * 0.16f).coerceAtLeast(4f))
            )
            drawCircle(
                brush = Brush.sweepGradient(
                    listOf(primary, Color.White, secondary, RadiantGold, primary),
                    center = Offset(cx, cy)
                ),
                radius = bandR,
                center = Offset(cx, cy),
                style = Stroke(width = (r * 0.19f).coerceAtLeast(4.5f))
            )
            // Specular inner rim highlight
            drawCircle(
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(0.85f), Color.Transparent, primary.copy(0.55f)),
                    startY = cy - bandR,
                    endY = cy + bandR
                ),
                radius = bandR - r * 0.055f,
                center = Offset(cx, cy),
                style = Stroke(width = (r * 0.045f).coerceAtLeast(1.2f))
            )

            // 5. Mounted faceted gemstone / crown solitaire at the top of the ring
            val gemY = cy - bandR - r * 0.09f
            val gemR = r * (if (design in listOf("OMNI", "GENESIS", "SOLAR", "DIAMOND")) 0.34f else 0.26f)
            // Gold prong claw cradle
            drawLine(RadiantGold, Offset(cx - gemR * 0.72f, gemY + gemR * 0.65f), Offset(cx - gemR * 0.92f, gemY), strokeWidth = 2.4f, cap = StrokeCap.Round)
            drawLine(RadiantGold, Offset(cx + gemR * 0.72f, gemY + gemR * 0.65f), Offset(cx + gemR * 0.92f, gemY), strokeWidth = 2.4f, cap = StrokeCap.Round)
            // Diamond / facet jewel polygon
            val jewel = Path().apply {
                moveTo(cx, gemY - gemR * 1.15f)
                lineTo(cx + gemR, gemY - gemR * 0.15f)
                lineTo(cx, gemY + gemR * 0.85f)
                lineTo(cx - gemR, gemY - gemR * 0.15f)
                close()
            }
            drawPath(
                jewel,
                brush = Brush.linearGradient(
                    listOf(Color.White, primary, secondary),
                    start = Offset(cx - gemR, gemY - gemR),
                    end = Offset(cx + gemR, gemY + gemR)
                )
            )
            // Crisp jewel internal facet highlight lines
            drawPath(jewel, color = Color.White.copy(0.85f), style = Stroke(width = 1.4f))
            drawLine(Color.White.copy(0.9f), Offset(cx - gemR * 0.55f, gemY - gemR * 0.15f), Offset(cx + gemR * 0.55f, gemY - gemR * 0.15f), strokeWidth = 1.2f)
            drawLine(Color.White.copy(0.8f), Offset(cx, gemY - gemR * 1.0f), Offset(cx, gemY + gemR * 0.65f), strokeWidth = 1.1f)

            // 6. Animated diamond star glint flashing on the crown gem
            if (animated) {
                val glint = ((sin(spin * 4f * PI.toFloat()) + 1f) / 2f)
                val gR = gemR * (0.4f + glint * 0.55f)
                val gx = cx + gemR * 0.45f
                val gy = gemY - gemR * 0.55f
                drawLine(Color.White.copy(alpha = glint), Offset(gx - gR, gy), Offset(gx + gR, gy), strokeWidth = 2f, cap = StrokeCap.Round)
                drawLine(Color.White.copy(alpha = glint), Offset(gx, gy - gR), Offset(gx, gy + gR), strokeWidth = 2f, cap = StrokeCap.Round)
            }
        }
    }
}

@Composable
fun EqualizerBars(color: Color = LiveEmerald, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "eq")
    val b1 by transition.animateFloat(0.25f, 1f, infiniteRepeatable(tween(420), RepeatMode.Reverse), label = "b1")
    val b2 by transition.animateFloat(0.95f, 0.3f, infiniteRepeatable(tween(360), RepeatMode.Reverse), label = "b2")
    val b3 by transition.animateFloat(0.4f, 0.9f, infiniteRepeatable(tween(500), RepeatMode.Reverse), label = "b3")
    Row(
        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
        verticalAlignment = Alignment.Bottom,
        modifier = modifier.height(14.dp)
    ) {
        listOf(b1, b2, b3).forEach { frac ->
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height((14f * frac).dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color)
            )
        }
    }
}

@Composable
fun CoinChip(
    coins: Long,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        color = VelvetSurface,
        shape = CircleShape,
        modifier = modifier
            .border(1.dp, RadiantGold.copy(alpha = 0.55f), CircleShape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Icon(Icons.Rounded.MonetizationOn, "M Coins", tint = RadiantGold, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "${formatCompactNumber(coins)} M",
                style = MaterialTheme.typography.labelLarge,
                color = RadiantGold
            )
        }
    }
}

@Composable
fun GemChip(gems: Long, modifier: Modifier = Modifier) {
    Surface(
        color = VelvetSurface,
        shape = CircleShape,
        modifier = modifier.border(1.dp, VioletGlow.copy(alpha = 0.5f), CircleShape)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Icon(Icons.Rounded.Diamond, "Gems", tint = VioletGlow, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = formatCompactNumber(gems),
                style = MaterialTheme.typography.labelLarge,
                color = VioletGlow
            )
        }
    }
}

/**
 * VIP 6+ players get a prestigious radiant Gold display name across PlayVibe.
 */
fun vipNameColor(vipLevel: Int): Color = if (vipLevel >= 6) RadiantGold else Color.White

@Composable
fun CharmChip(charm: Long, modifier: Modifier = Modifier) {
    Surface(
        color = VelvetSurface,
        shape = CircleShape,
        modifier = modifier.border(1.dp, ElectricCoral.copy(alpha = 0.6f), CircleShape)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Icon(Icons.Rounded.Favorite, "Charm", tint = ElectricCoral, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "${formatCompactNumber(charm)} Charm",
                style = MaterialTheme.typography.labelMedium,
                color = ElectricCoral,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * Cinematic 4K/8K/16K Gift Animation Stage Overlay:
 * - Opening lens flare flash + deep stage spotlight dim
 * - Soft feathered volumetric rotating god-rays
 * - 3D-perspective elliptical expanding floor shockwaves
 * - Category-realistic physics particles:
 *     PETALS -> swirling fluttering rose petals
 *     HEART  -> rising glowing layered hearts & sparkles
 *     ROCKET -> meteor comet trail arcing up into fireworks bursts
 *     PHOENIX -> rising spiral fire vortex embers
 *     DRAGON -> electric lightning arcs & orbiting cosmos spheres
 *     CROWN  -> glittering cascading gold coin & diamond star shower
 * - Bouncing gift icon + diagonal sweeping metallic sheen on card
 */
@Composable
fun GiftBurstOverlay(
    event: GiftBurstEvent?,
    onFinished: () -> Unit
) {
    val progress = remember(event?.triggerId) { Animatable(0f) }

    LaunchedEffect(event?.triggerId) {
        if (event != null) {
            progress.snapTo(0f)
            progress.animateTo(1f, animationSpec = tween(2900, easing = LinearEasing))
            delay(260L)
            onFinished()
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        if (event != null) {
            val primary = Color(event.gift.accentHex)
            val secondary = Color(event.gift.secondaryHex)
            val fx = event.gift.fxStyle
            val isGodlike = event.gift.costCoins >= 1_000_000L
            val p = progress.value
            val fade = if (p < 0.76f) 1f else ((1f - p) / 0.24f).coerceIn(0f, 1f)
            val flashAlpha = if (p < 0.14f) (1f - p / 0.14f) * (if (isGodlike) 0.55f else 0.35f) else 0f

            // Cinematic full-stage Canvas FX
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val center = Offset(w / 2f, h * 0.43f)
                val maxR = size.minDimension * 0.64f

                // 1. Deep atmospheric radial spotlight dim
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            primary.copy(alpha = (if (isGodlike) 0.40f else 0.28f) * fade),
                            secondary.copy(alpha = 0.20f * fade),
                            ObsidianNight.copy(alpha = 0.62f * fade)
                        ),
                        center = center,
                        radius = maxR * 1.55f
                    )
                )

                // 2. Soft feathered rotating god-rays
                val rayCount = if (isGodlike) 16 else 12
                val spinAngle = p * (if (isGodlike) 3.0f else 2.2f) * PI.toFloat()
                for (i in 0 until rayCount) {
                    val angle = spinAngle + (i * (2f * PI.toFloat() / rayCount))
                    val halfSpread = 0.08f
                    val rEnd = maxR * (0.7f + 0.65f * p)
                    val rayPath = Path().apply {
                        moveTo(center.x, center.y)
                        lineTo(center.x + cos(angle - halfSpread) * rEnd, center.y + sin(angle - halfSpread) * rEnd)
                        lineTo(center.x + cos(angle + halfSpread) * rEnd, center.y + sin(angle + halfSpread) * rEnd)
                        close()
                    }
                    drawPath(
                        rayPath,
                        brush = Brush.radialGradient(
                            colors = listOf(
                                (if (i % 2 == 0) primary else secondary).copy(alpha = 0.26f * fade),
                                Color.Transparent
                            ),
                            center = center,
                            radius = rEnd
                        )
                    )
                }

                // 3. 3D perspective elliptical floor shockwaves under the stage
                listOf(0f, 0.20f, 0.40f, 0.60f).forEachIndexed { idx, offset ->
                    val rp = ((p - offset) / 0.58f).coerceIn(0f, 1f)
                    if (rp > 0f && rp < 1f) {
                        val rx = 50f + rp * maxR * 1.35f
                        val ry = rx * 0.26f
                        val ringColor = when (idx % 3) {
                            0 -> primary
                            1 -> secondary
                            else -> RadiantGold
                        }
                        drawOval(
                            color = ringColor.copy(alpha = (1f - rp) * 0.78f),
                            topLeft = Offset(center.x - rx, center.y + maxR * 0.28f - ry),
                            size = Size(rx * 2f, ry * 2f),
                            style = Stroke(width = (8f * (1f - rp)).coerceAtLeast(1.5f))
                        )
                    }
                }

                // 4. Category-specific realistic physics particle choreography
                when (fx) {
                    "PETALS" -> {
                        for (i in 0 until 36) {
                            val t = (p * 1.25f + i * 0.04f) % 1.2f
                            val px = ((i * 0.29f) % 1f) * w + sin(t * 7f + i) * 48f
                            val py = (t * h * 0.95f) - h * 0.08f
                            val petalColor = if (i % 3 == 0) RadiantGold else if (i % 2 == 0) primary else secondary
                            drawOval(
                                color = petalColor.copy(alpha = fade * 0.85f),
                                topLeft = Offset(px, py),
                                size = Size(16f + (i % 3) * 5f, 8f + (i % 2) * 3f)
                            )
                        }
                    }
                    "HEART" -> {
                        for (i in 0 until 28) {
                            val t = ((p * 1.15f) + (i % 7) * 0.09f).coerceIn(0f, 1f)
                            val px = center.x + sin(t * 5f + i * 1.3f) * (w * 0.42f)
                            val py = h * 0.85f - t * (h * 0.78f)
                            val sz = (10f + (i % 4) * 5f) * (1f - t * 0.35f)
                            val c = if (i % 2 == 0) primary else secondary
                            drawCircle(color = c.copy(alpha = (1f - t) * 0.85f), radius = sz, center = Offset(px - sz * 0.45f, py))
                            drawCircle(color = c.copy(alpha = (1f - t) * 0.85f), radius = sz, center = Offset(px + sz * 0.45f, py))
                            val tri = Path().apply {
                                moveTo(px - sz * 1.3f, py + sz * 0.2f)
                                lineTo(px + sz * 1.3f, py + sz * 0.2f)
                                lineTo(px, py + sz * 1.9f)
                                close()
                            }
                            drawPath(tri, color = c.copy(alpha = (1f - t) * 0.85f))
                        }
                    }
                    "ROCKET" -> {
                        // Ascending comet trail + twin fireworks bursts
                        val launchT = (p / 0.45f).coerceIn(0f, 1f)
                        val cometY = h * 0.92f - launchT * (h * 0.56f)
                        val cometX = center.x + sin(launchT * 8f) * 28f
                        if (p < 0.52f) {
                            for (t in 0..10) {
                                val tf = t / 10f
                                drawCircle(
                                    color = (if (t % 2 == 0) RadiantGold else primary).copy(alpha = (1f - tf) * 0.85f),
                                    radius = (18f * (1f - tf)).coerceAtLeast(3f),
                                    center = Offset(cometX - sin(launchT * 8f) * tf * 18f, cometY + tf * 160f)
                                )
                            }
                        }
                        if (p > 0.28f) {
                            val bp = ((p - 0.28f) / 0.72f).coerceIn(0f, 1f)
                            listOf(center, Offset(w * 0.25f, h * 0.28f), Offset(w * 0.75f, h * 0.30f)).forEachIndexed { bIdx, bc ->
                                for (i in 0 until 20) {
                                    val ang = i * (2f * PI.toFloat() / 20f)
                                    val dist = bp * maxR * (0.45f + (bIdx % 2) * 0.28f)
                                    val ex = bc.x + cos(ang) * dist
                                    val ey = bc.y + sin(ang) * dist + bp * bp * 75f // realistic gravity drop!
                                    val col = when (i % 3) { 0 -> RadiantGold; 1 -> primary; else -> secondary }
                                    drawLine(
                                        color = col.copy(alpha = (1f - bp) * 0.95f),
                                        start = Offset(bc.x + cos(ang) * (dist * 0.72f), bc.y + sin(ang) * (dist * 0.72f) + bp * bp * 50f),
                                        end = Offset(ex, ey),
                                        strokeWidth = (5.5f * (1f - bp)).coerceAtLeast(1.5f),
                                        cap = StrokeCap.Round
                                    )
                                }
                            }
                        }
                    }
                    "DRAGON" -> {
                        // Orbiting cosmic spheres + dramatic jagged lightning bolts
                        val orbT = p * 5f * PI.toFloat()
                        for (k in 0 until 3) {
                            val ang = orbT + k * (2f * PI.toFloat() / 3f)
                            val ox = center.x + cos(ang) * (maxR * 0.62f)
                            val oy = center.y + sin(ang) * (maxR * 0.28f)
                            drawCircle(color = RadiantGold.copy(alpha = fade), radius = 14f, center = Offset(ox, oy))
                            drawCircle(color = primary.copy(alpha = fade * 0.55f), radius = 26f, center = Offset(ox, oy))
                        }
                        // Lightning arcs radiating from center
                        val boltCount = if (isGodlike) 8 else 5
                        for (b in 0 until boltCount) {
                            val baseAng = (b * (2f * PI.toFloat() / boltCount)) + p * 1.4f
                            val bolt = Path().apply {
                                moveTo(center.x, center.y)
                                for (seg in 1..5) {
                                    val dist = seg * (maxR * 0.19f)
                                    val jitter = sin(p * 30f + b * 7f + seg * 3f) * 26f
                                    lineTo(
                                        center.x + cos(baseAng) * dist + sin(baseAng) * jitter,
                                        center.y + sin(baseAng) * dist - cos(baseAng) * jitter
                                    )
                                }
                            }
                            drawPath(
                                bolt,
                                color = (if (b % 2 == 0) NeonAqua else RadiantGold).copy(alpha = fade * (0.45f + 0.55f * sin(p * 24f + b).coerceAtLeast(0f))),
                                style = Stroke(width = 4f, cap = StrokeCap.Round)
                            )
                        }
                    }
                    "PHOENIX" -> {
                        // Rising spiral fire ember vortex
                        for (i in 0 until 44) {
                            val t = ((p * 1.3f) + i * 0.025f) % 1f
                            val spiralAng = t * 10f + i * 0.6f
                            val rad = maxR * 0.15f + (1f - t) * maxR * 0.72f
                            val fxX = center.x + cos(spiralAng) * rad
                            val fxY = h * 0.85f - t * (h * 0.76f)
                            val col = when (i % 3) { 0 -> RadiantGold; 1 -> Color(0xFFF97316); else -> primary }
                            drawCircle(
                                color = col.copy(alpha = sin(t * PI.toFloat()) * 0.92f),
                                radius = (4f + (i % 4) * 3f),
                                center = Offset(fxX, fxY)
                            )
                        }
                    }
                    else -> {
                        // "CROWN" — glittering gold coin & diamond star cascade
                        for (i in 0 until 40) {
                            val t = (p * 1.35f + (i % 9) * 0.07f) % 1f
                            val angle = i * (2f * PI.toFloat() / 40f) + p * 0.8f
                            val dist = (0.25f + t * 0.95f) * maxR
                            val cx = center.x + cos(angle) * dist
                            val cy = center.y + sin(angle) * dist + t * t * 90f
                            val col = when (i % 3) { 0 -> RadiantGold; 1 -> Color.White; else -> primary }
                            if (i % 2 == 0) {
                                drawCircle(color = col.copy(alpha = fade * 0.9f), radius = (5f + (i % 3) * 3f), center = Offset(cx, cy))
                            } else {
                                drawLine(col.copy(alpha = fade), Offset(cx - 8f, cy), Offset(cx + 8f, cy), strokeWidth = 3f, cap = StrokeCap.Round)
                                drawLine(col.copy(alpha = fade), Offset(cx, cy - 8f), Offset(cx, cy + 8f), strokeWidth = 3f, cap = StrokeCap.Round)
                            }
                        }
                    }
                }

                // 5. Opening cinematic lens flare flash
                if (flashAlpha > 0f) {
                    drawRect(color = Color.White.copy(alpha = flashAlpha))
                }
            }
        }

        AnimatedVisibility(
            visible = event != null,
            enter = scaleIn(spring(dampingRatio = 0.48f)) + fadeIn(),
            exit = scaleOut(tween(260)) + fadeOut()
        ) {
            if (event != null) {
                val primary = Color(event.gift.accentHex)
                val secondary = Color(event.gift.secondaryHex)
                val bounceScale = 1f + sin(progress.value * 14f) * 0.09f * (1f - progress.value * 0.6f)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(32.dp))
                            .background(ObsidianNight.copy(alpha = 0.93f))
                            .border(
                                width = 2.8.dp,
                                brush = Brush.linearGradient(listOf(primary, RadiantGold, secondary, NeonAqua)),
                                shape = RoundedCornerShape(32.dp)
                            )
                    ) {
                        // Diagonal glossy sheen sweep across the gift card
                        Canvas(modifier = Modifier.matchParentSize()) {
                            val sheenX = -size.width * 0.4f + progress.value * size.width * 1.9f
                            drawRect(
                                brush = Brush.linearGradient(
                                    colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.22f), Color.Transparent),
                                    start = Offset(sheenX - 80f, 0f),
                                    end = Offset(sheenX + 80f, size.height)
                                )
                            )
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 36.dp, vertical = 22.dp)
                        ) {
                            Surface(
                                color = primary.copy(alpha = 0.26f),
                                shape = CircleShape,
                                modifier = Modifier.border(1.2.dp, RadiantGold, CircleShape)
                            ) {
                                Text(
                                    text = "✦ ${event.gift.tierLabel} FX ✦",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RadiantGold,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = event.gift.emoji,
                                fontSize = 74.sp,
                                modifier = Modifier.scale(bounceScale)
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (event.quantity > 1) "${event.gift.name} x${event.quantity}" else event.gift.name,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(text = "from ", style = MaterialTheme.typography.labelLarge, color = primary)
                                VipNicknameText(
                                    text = event.senderName,
                                    vipLevel = event.senderVipLevel,
                                    style = MaterialTheme.typography.labelLarge
                                )
                                if (event.senderVipLevel >= 6) {
                                    VipBadgePill(event.senderVipLevel)
                                }
                                Text(
                                    text = "• ${formatCompactNumber(event.gift.costCoins * event.quantity.coerceAtLeast(1))} M",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = RadiantGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (event.coinsReturn > 0L || event.charmReturn > 0L) {
                                Spacer(Modifier.height(10.dp))
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    if (event.coinsReturn > 0L) {
                                        Surface(
                                            color = LiveEmerald.copy(alpha = 0.2f),
                                            shape = CircleShape,
                                            modifier = Modifier.border(1.dp, LiveEmerald.copy(0.75f), CircleShape)
                                        ) {
                                            Text(
                                                text = "🍀 Return +${formatCompactNumber(event.coinsReturn)} M (${event.returnPct}%)",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = LiveEmerald,
                                                fontWeight = FontWeight.ExtraBold,
                                                maxLines = 1,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    if (event.charmReturn > 0L) {
                                        Surface(
                                            color = ElectricCoral.copy(alpha = 0.2f),
                                            shape = CircleShape,
                                            modifier = Modifier.border(1.dp, ElectricCoral.copy(0.75f), CircleShape)
                                        ) {
                                            Text(
                                                text = "💖 +${formatCompactNumber(event.charmReturn)} Charm",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ElectricCoral,
                                                fontWeight = FontWeight.ExtraBold,
                                                maxLines = 1,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (event.comboCount >= 2) {
                        Spacer(Modifier.height(12.dp))
                        Surface(
                            color = ElectricCoral,
                            shape = CircleShape,
                            modifier = Modifier.border(2.dp, RadiantGold, CircleShape)
                        ) {
                            Text(
                                text = "🔥 COMBO x${event.comboCount}!",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 22.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier.padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        trailing?.invoke()
    }
}

fun formatCompactNumber(value: Long): String = when {
    value >= 1_000_000_000_000L -> String.format("%.2fT", value / 1_000_000_000_000.0)
    value >= 1_000_000_000L -> String.format("%.2fB", value / 1_000_000_000.0)
    value >= 1_000_000L -> String.format("%.1fM", value / 1_000_000.0)
    value >= 10_000L -> String.format("%.1fK", value / 1_000.0)
    else -> value.toString()
}

@Composable
fun RewardRevealDialog(
    results: List<RewardOpenResult>,
    onDismiss: () -> Unit
) {
    if (results.isEmpty()) return
    val topResult = remember(results) {
        val order = listOf("COMMON", "RARE", "EPIC", "LEGENDARY", "MYTHIC")
        results.maxByOrNull { order.indexOf(it.rarity) } ?: results.first()
    }
    val topAccent = Color(topResult.accentHex)
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = ObsidianNight,
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 380.dp)
                .border(
                    width = 2.dp,
                    brush = Brush.linearGradient(listOf(topAccent, RadiantGold, ElectricViolet)),
                    shape = RoundedCornerShape(28.dp)
                )
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = topAccent.copy(alpha = 0.2f),
                    shape = CircleShape,
                    modifier = Modifier.border(1.dp, topAccent, CircleShape)
                ) {
                    Text(
                        text = if (results.size > 1) "MEGA ${results.size}x REWARDS" else "${topResult.rarity} DROP!",
                        style = MaterialTheme.typography.labelMedium,
                        color = RadiantGold,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }
                Text(topResult.emoji, fontSize = 54.sp)
                Text(
                    text = if (results.size == 1) topResult.title else "Jackpot Loot Received!",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    results.forEach { res ->
                        val c = Color(res.accentHex)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(VelvetSurface)
                                .border(1.dp, c.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp, vertical = 9.dp)
                        ) {
                            Text(res.emoji, fontSize = 24.sp)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(res.title, style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
                                Text(
                                    text = buildList {
                                        if (res.coinsWon > 0) add("+${formatCompactNumber(res.coinsWon)} M")
                                        if (res.gemsWon > 0) add("+${formatCompactNumber(res.gemsWon)} Gems")
                                        if (res.charmWon > 0) add("+${formatCompactNumber(res.charmWon)} Charm")
                                        if (res.vipPointsWon > 0) add("+${formatCompactNumber(res.vipPointsWon)} VIP")
                                        if (res.gloryWon > 0) add("+${formatCompactNumber(res.gloryWon)} Glory")
                                    }.joinToString(" • "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LiveEmerald
                                )
                            }
                            Surface(color = c.copy(0.2f), shape = CircleShape) {
                                Text(
                                    res.rarity,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.horizontalGradient(listOf(RoyalPurple, ElectricCoral)))
                ) {
                    Text("Awesome!", color = Color.White, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@SuppressLint("MissingPermission")
fun micSpeakingLevelFlow(): Flow<Boolean> = flow {
    val sampleRate = 16000
    val minBuffer = AudioRecord.getMinBufferSize(
        sampleRate,
        AudioFormat.CHANNEL_IN_MONO,
        AudioFormat.ENCODING_PCM_16BIT
    ).coerceAtLeast(2048)

    var recorder: AudioRecord? = null
    try {
        recorder = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            minBuffer
        )
        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            emit(false)
            return@flow
        }
        recorder.startRecording()
        val buffer = ShortArray(1024)
        while (kotlin.coroutines.coroutineContext.isActive) {
            val read = recorder.read(buffer, 0, buffer.size)
            if (read > 0) {
                var sumSq = 0.0
                for (i in 0 until read) {
                    val s = buffer[i].toDouble()
                    sumSq += s * s
                }
                emit(sqrt(sumSq / read) > 750.0)
            }
            delay(220L)
        }
    } catch (_: Exception) {
        emit(false)
    } finally {
        try { recorder?.stop() } catch (_: Exception) {}
        try { recorder?.release() } catch (_: Exception) {}
    }
}.flowOn(Dispatchers.IO)
