package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BADGE_CATALOG
import com.example.data.BadgeDef
import com.example.data.CHARM_MILESTONE_REWARDS
import com.example.data.CHARM_TIERS
import com.example.data.GameType
import com.example.data.MatchRecord
import com.example.data.MilestoneReward
import com.example.data.UserProfile
import com.example.data.VIP_MILESTONE_REWARDS
import com.example.data.VIP_TIERS
import com.example.data.charmTierForLevel
import com.example.data.computeCharmTier
import com.example.data.computeCpLevel
import com.example.data.computeNextCharmTier
import com.example.data.computeNextVipTier
import com.example.data.computeVipTier
import com.example.data.cpPointsForLevel
import com.example.data.cpRingById
import com.example.data.vipTierForLevel
import com.example.ui.components.AVATAR_PRESETS
import com.example.ui.components.AmbientStageParticles
import com.example.ui.components.CharmBadgePill
import com.example.ui.components.CharmCrestIcon
import com.example.ui.components.CoinChip
import com.example.ui.components.CpRingEmblem
import com.example.ui.components.FRAME_LABELS
import com.example.ui.components.GemChip
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.ProfileTagPill
import com.example.ui.components.SectionHeader
import com.example.ui.components.VipBadgePill
import com.example.ui.components.VipNicknameText
import com.example.ui.components.formatCompactNumber
import com.example.ui.theme.DangerRed
import com.example.ui.theme.ElectricCoral
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.LiveEmerald
import com.example.ui.theme.NeonAqua
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.RaisedCard
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.VelvetSurface
import com.example.ui.theme.VioletGlow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    profile: UserProfile,
    history: List<MatchRecord>,
    onOpenWallet: () -> Unit,
    onOpenFamily: () -> Unit,
    onUpdateProfile: (String, String, Long, Long, () -> Unit) -> Unit,
    onSignOut: () -> Unit,
    onPreviewEntrance: (Int) -> Unit = {},
    onClaimMilestone: (MilestoneReward, Boolean) -> Unit = { _, _ -> },
    onOpenShop: (Int) -> Unit = {}
) {
    var showEditSheet by remember { mutableStateOf(false) }
    var showVipRoadmap by remember { mutableStateOf(false) }
    var showCharmRoadmap by remember { mutableStateOf(false) }
    val claimedSet = remember(profile.claimedRewards) { profile.claimedRewards.toSet() }
    val winRate = if (profile.gamesPlayed > 0) {
        ((profile.wins * 100) / profile.gamesPlayed).toInt()
    } else 0
    val xpProgress = (profile.xp % 200L).toFloat() / 200f
    val vipTier = computeVipTier(profile.vipPoints)
    val nextVip = computeNextVipTier(profile.vipPoints)
    val vipProgress = if (nextVip == null) 1f else {
        val span = (nextVip.minPoints - vipTier.minPoints).coerceAtLeast(1L)
        ((profile.vipPoints - vipTier.minPoints).toFloat() / span.toFloat()).coerceIn(0f, 1f)
    }
    val charmTier = computeCharmTier(profile.charm)
    val nextCharm = computeNextCharmTier(profile.charm)
    val charmProgress = if (nextCharm == null) 1f else {
        val span = (nextCharm.minCharm - charmTier.minCharm).coerceAtLeast(1L)
        ((profile.charm - charmTier.minCharm).toFloat() / span.toFloat()).coerceIn(0f, 1f)
    }
    val unlockedSet = remember(profile.badges) { profile.badges.toSet() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1A0B3B), ObsidianNight, Color(0xFF040308))
                )
            ),
        contentPadding = PaddingValues(top = 14.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Player Hero Card
        item {
            Surface(
                color = Color.Transparent,
                shape = RoundedCornerShape(26.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF2B1059), VelvetSurface)
                        )
                    )
                    .border(
                        1.5.dp,
                        Brush.linearGradient(listOf(RoyalPurple, RadiantGold, ElectricCoral)),
                        RoundedCornerShape(26.dp)
                    )
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    AmbientStageParticles(modifier = Modifier.matchParentSize())
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CoinChip(
                                coins = profile.coins,
                                onClick = onOpenWallet,
                                modifier = Modifier.testTag("profile_wallet_chip")
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onOpenShop(0) },
                                    modifier = Modifier.testTag("profile_open_shop_button")
                                ) {
                                    Icon(Icons.Rounded.Storefront, "Open Shop", tint = RadiantGold)
                                }
                                IconButton(
                                    onClick = { showEditSheet = true },
                                    modifier = Modifier.testTag("edit_profile_button")
                                ) {
                                    Icon(Icons.Rounded.Edit, "Edit profile", tint = VioletGlow)
                                }
                            }
                        }

                        PlayerAvatar(
                            avatarStyle = profile.avatarStyle.toInt(),
                            frameStyle = if (vipTier.level >= 11) 3 else profile.frameStyle.toInt(),
                            size = 86.dp,
                            speaking = vipTier.level >= 6
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            VipNicknameText(
                                text = profile.displayName,
                                vipLevel = vipTier.level,
                                style = MaterialTheme.typography.headlineMedium,
                                nameColorId = profile.activeNameColor
                            )
                            VipBadgePill(vipTier.level)
                            if (profile.activeTag.isNotBlank()) {
                                ProfileTagPill(profile.activeTag)
                            }
                        }
                        Text(
                            text = profile.bio.ifBlank { "Ready to party!" },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(color = RadiantGold.copy(0.18f), shape = CircleShape) {
                                Text(
                                    "ID LV.${if (profile.level >= 100_000L) formatCompactNumber(profile.level) else profile.level.toString()}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = RadiantGold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Surface(
                                color = RoyalPurple.copy(0.28f),
                                shape = CircleShape,
                                modifier = Modifier
                                    .border(1.dp, ElectricViolet.copy(0.6f), CircleShape)
                                    .clickable { onOpenFamily() }
                                    .testTag("profile_family_pill")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Rounded.Shield, null, tint = VioletGlow, modifier = Modifier.size(13.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        profile.familyName.ifBlank { "Join Family" },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = VioletGlow
                                    )
                                }
                            }
                            GemChip(profile.gems)
                            CharmBadgePill(profile.charm, showGroup = true)
                        }
                    Spacer(Modifier.height(14.dp))
                    LinearProgressIndicator(
                        progress = { xpProgress },
                        color = ElectricViolet,
                        trackColor = ObsidianNight.copy(0.6f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                    )
                    Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${profile.xp % 200L} / 200 XP to Level ${profile.level + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Stats Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatTile("Matches", "${profile.gamesPlayed}", VioletGlow, Modifier.weight(1f))
                StatTile("Wins", "${profile.wins}", RadiantGold, Modifier.weight(1f))
                StatTile("Win %", "$winRate%", LiveEmerald, Modifier.weight(1f))
                StatTile("Charm", formatCompactNumber(profile.charm), ElectricCoral, Modifier.weight(1f))
            }
        }

        // CP Partner & Luxury Ring Showcase Card
        item {
            val activeRing = cpRingById(profile.activeRingId)
            val cpLevel = computeCpLevel(profile.cpPoints)
            val curCpMin = cpPointsForLevel(cpLevel)
            val nextCpMin = cpPointsForLevel((cpLevel + 1).coerceAtMost(999))
            val cpProgress = if (cpLevel >= 999) 1f else {
                ((profile.cpPoints - curCpMin).toFloat() / (nextCpMin - curCpMin).coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
            }
            Surface(
                color = Color.Transparent,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF390F47), VelvetSurface, Color(0xFF471035))))
                    .border(1.5.dp, Brush.linearGradient(listOf(ElectricCoral, RadiantGold, ElectricViolet)), RoundedCornerShape(22.dp))
                    .clickable { onOpenShop(2) }
                    .testTag("profile_cp_card")
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Favorite, null, tint = ElectricCoral, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "CP & Rings • LV.$cpLevel",
                            style = MaterialTheme.typography.titleMedium,
                            color = RadiantGold,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(color = ElectricCoral.copy(0.22f), shape = CircleShape) {
                            Text(
                                text = "Open Shop",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            PlayerAvatar(avatarStyle = profile.avatarStyle.toInt(), frameStyle = 3, size = 46.dp)
                            Spacer(Modifier.height(3.dp))
                            Text(profile.displayName, style = MaterialTheme.typography.labelSmall, color = Color.White, maxLines = 1)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CpRingEmblem(ring = activeRing, size = 46.dp, animated = true)
                            Text(
                                text = activeRing?.name ?: "No Ring",
                                style = MaterialTheme.typography.labelSmall,
                                color = RadiantGold,
                                fontSize = 9.sp,
                                maxLines = 1
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            PlayerAvatar(
                                avatarStyle = profile.cpPartnerAvatar.toInt(),
                                frameStyle = if (profile.cpPartnerName.isNotBlank()) 2 else 0,
                                size = 46.dp
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = profile.cpPartnerName.ifBlank { "Pair CP" },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (profile.cpPartnerName.isNotBlank()) ElectricCoral else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                    LinearProgressIndicator(
                        progress = { cpProgress },
                        color = ElectricCoral,
                        trackColor = ObsidianNight.copy(0.6f),
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape)
                    )
                }
            }
        }

        // VIP Level & Perks Card
        item {
            Surface(
                color = VelvetSurface,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .border(1.dp, Color(vipTier.accentHex).copy(0.55f), RoundedCornerShape(22.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color(vipTier.accentHex).copy(0.2f))
                        ) {
                            Icon(Icons.Rounded.WorkspacePremium, null, tint = Color(vipTier.accentHex), modifier = Modifier.size(24.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(vipTier.title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                            Text(vipTier.perk, style = MaterialTheme.typography.labelMedium, color = Color(vipTier.accentHex))
                        }
                        Button(
                            onClick = onOpenWallet,
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(48.dp).testTag("profile_open_wallet_button")
                        ) {
                            Icon(Icons.Rounded.AccountBalanceWallet, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Boost")
                        }
                    }
                    LinearProgressIndicator(
                        progress = { vipProgress },
                        color = Color(vipTier.accentHex),
                        trackColor = RaisedCard,
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape)
                    )
                    Text(
                        text = if (nextVip != null) {
                            "${formatCompactNumber(profile.vipPoints)} / ${formatCompactNumber(nextVip.minPoints)} VIP Pts • Entry: ${vipTier.entranceEmoji} ${vipTier.entranceName}"
                        } else {
                            "MAX VIP 99,999 Supreme God • ${vipTier.entranceEmoji} ${vipTier.entranceName}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    // Preview VIP Entry FX chips
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Preview VIP Entrance Effects (1–99,999):",
                            style = MaterialTheme.typography.labelSmall,
                            color = RadiantGold,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                vipTier.level to "My VIP",
                                6 to "V6 Gold",
                                11 to "V11 Rose",
                                30 to "V30 God",
                                100 to "V100 Titan",
                                999 to "V999 Myth",
                                5000 to "V5K Star",
                                10000 to "V10K Prism",
                                50000 to "V50K Aeon",
                                99999 to "V99.9K Omni"
                            ).forEach { (lvl, lbl) ->
                                val t = vipTierForLevel(lvl)
                                Surface(
                                    color = Color(t.accentHex).copy(alpha = 0.16f),
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .border(1.dp, Color(t.accentHex).copy(0.65f), CircleShape)
                                        .clickable { onPreviewEntrance(lvl) }
                                        .testTag("preview_vip_entry_$lvl")
                                ) {
                                    Text(
                                        text = "${t.entranceEmoji} $lbl",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(RaisedCard)
                            .clickable { showVipRoadmap = !showVipRoadmap }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("toggle_vip_roadmap"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (showVipRoadmap) "Hide VIP 1–99,999 Roadmap" else "View VIP Levels (1 to 99,999)",
                            style = MaterialTheme.typography.labelLarge,
                            color = VioletGlow
                        )
                        Icon(
                            imageVector = if (showVipRoadmap) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = "Toggle VIP roadmap",
                            tint = VioletGlow
                        )
                    }
                    if (showVipRoadmap) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            val roadmapTiers = remember {
                                (VIP_TIERS.drop(1) + listOf(50, 100, 200, 500, 999, 5000, 10000, 50000, 99999).map { vipTierForLevel(it) })
                            }
                            roadmapTiers.forEach { tier ->
                                val reached = profile.vipPoints >= tier.minPoints
                                val isCurrent = tier.level == vipTier.level
                                val accent = Color(tier.accentHex)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isCurrent) accent.copy(0.2f) else ObsidianNight.copy(0.55f))
                                        .border(
                                            1.dp,
                                            if (isCurrent) accent else if (reached) accent.copy(0.45f) else GlassBorder,
                                            RoundedCornerShape(12.dp)
                                        )
                                        .clickable { onPreviewEntrance(tier.level) }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    VipBadgePill(tier.level)
                                    Spacer(Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        VipNicknameText(
                                            text = tier.title,
                                            vipLevel = tier.level,
                                            style = MaterialTheme.typography.labelMedium,
                                            baseColor = if (reached) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            "${tier.entranceEmoji} ${tier.entranceName} • ${tier.perk}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (reached) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 10.sp
                                        )
                                    }
                                    Text(
                                        text = if (reached) "✓" else "${formatCompactNumber(tier.minPoints)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (reached) LiveEmerald else RadiantGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Separate VIP Rewards Card
        item {
            MilestoneRewardsCard(
                title = "VIP Rewards (1–99,999)",
                subtitle = "Exclusive Coins, Gems & Charm boosts as your VIP rises",
                emoji = "👑",
                rewards = VIP_MILESTONE_REWARDS,
                currentLevel = vipTier.level,
                claimedSet = claimedSet,
                bonusLabel = "Charm",
                accent = RadiantGold,
                onClaim = { reward -> onClaimMilestone(reward, true) },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Charm Levels 1–50 Prestige Card
        item {
            val cAccent = Color(charmTier.accentHex)
            val cSecondary = Color(charmTier.secondaryHex)
            Surface(
                color = VelvetSurface,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .border(
                        1.5.dp,
                        Brush.linearGradient(listOf(cAccent, cSecondary, RadiantGold)),
                        RoundedCornerShape(22.dp)
                    )
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(ObsidianNight.copy(0.75f))
                                .border(1.dp, cAccent.copy(0.6f), RoundedCornerShape(16.dp))
                        ) {
                            CharmCrestIcon(
                                emblemKey = charmTier.emblemKey,
                                accentColor = cAccent,
                                secondaryColor = cSecondary,
                                size = 40.dp,
                                animated = true
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "CHARM LV.${charmTier.level} • ${charmTier.groupName}",
                                style = MaterialTheme.typography.titleMedium,
                                color = RadiantGold,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = charmTier.perk,
                                style = MaterialTheme.typography.labelMedium,
                                color = cAccent
                            )
                        }
                        CharmBadgePill(profile.charm)
                    }
                    LinearProgressIndicator(
                        progress = { charmProgress },
                        color = cAccent,
                        trackColor = RaisedCard,
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape)
                    )
                    Text(
                        text = if (nextCharm != null) {
                            "${formatCompactNumber(profile.charm)} / ${formatCompactNumber(nextCharm.minCharm)} Charm • Next: Lv.${nextCharm.level} (${nextCharm.groupName})"
                        } else {
                            "MAX CHARM LV.99,999 Infinite God achieved!"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    // Milestone crest showcase strip (Spark → Crow → Crescent → Star → Crown → Phoenix → Lotus → Seraph → Dragon → Cosmos)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(1, 6, 11, 16, 21, 26, 31, 36, 41, 46).forEach { lvl ->
                            val t = CHARM_TIERS.first { it.level == lvl }
                            val unlocked = charmTier.level >= lvl
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(66.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (unlocked) Color(t.accentHex).copy(0.16f) else ObsidianNight.copy(0.55f))
                                    .border(1.dp, if (unlocked) Color(t.accentHex) else GlassBorder, RoundedCornerShape(14.dp))
                                    .padding(vertical = 8.dp, horizontal = 4.dp)
                            ) {
                                CharmCrestIcon(
                                    emblemKey = t.emblemKey,
                                    accentColor = Color(t.accentHex),
                                    secondaryColor = Color(t.secondaryHex),
                                    size = 28.dp,
                                    animated = lvl >= 31
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Lv.$lvl+",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (unlocked) RadiantGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    t.groupName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (unlocked) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 8.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(RaisedCard)
                            .clickable { showCharmRoadmap = !showCharmRoadmap }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("toggle_charm_roadmap"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (showCharmRoadmap) "Hide Charm 1–99,999 Levels" else "View Charm Levels (1 to 99,999)",
                            style = MaterialTheme.typography.labelLarge,
                            color = ElectricCoral
                        )
                        Icon(
                            imageVector = if (showCharmRoadmap) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = "Toggle Charm roadmap",
                            tint = ElectricCoral
                        )
                    }
                    if (showCharmRoadmap) {
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            val charmRoadmap = remember {
                                (CHARM_TIERS.drop(1) + listOf(100, 500, 999, 5000, 10000, 50000, 99999).map { charmTierForLevel(it) })
                                    .distinctBy { it.level }
                            }
                            charmRoadmap.forEach { tier ->
                                val reached = profile.charm >= tier.minCharm
                                val accent = Color(tier.accentHex)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (tier.level == charmTier.level) accent.copy(0.22f) else ObsidianNight.copy(0.5f))
                                        .border(1.dp, if (reached) accent.copy(0.5f) else GlassBorder, RoundedCornerShape(12.dp))
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CharmCrestIcon(
                                        emblemKey = tier.emblemKey,
                                        accentColor = accent,
                                        secondaryColor = Color(tier.secondaryHex),
                                        size = 24.dp
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "Charm Lv.${tier.level} • ${tier.groupName}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (reached) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            tier.perk,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (reached) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 10.sp
                                        )
                                    }
                                    Text(
                                        text = if (reached) "✓" else formatCompactNumber(tier.minCharm),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (reached) LiveEmerald else RadiantGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Separate Charm Rewards Card
        item {
            MilestoneRewardsCard(
                title = "Charm Rewards (1–99,999)",
                subtitle = "Exclusive Coins, Gems & VIP Pts as your Charm crest evolves",
                emoji = "💖",
                rewards = CHARM_MILESTONE_REWARDS,
                currentLevel = charmTier.level,
                claimedSet = claimedSet,
                bonusLabel = "VIP",
                accent = ElectricCoral,
                onClaim = { reward -> onClaimMilestone(reward, false) },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Achievement Badges Showcase Grid
        item {
            SectionHeader(
                title = "Badges Showcase",
                subtitle = "${unlockedSet.size} / ${BADGE_CATALOG.size} unlocked"
            )
            Spacer(Modifier.height(10.dp))
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BADGE_CATALOG.chunked(3).forEach { rowBadges ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        rowBadges.forEach { badge ->
                            BadgeTile(
                                badge = badge,
                                unlocked = unlockedSet.contains(badge.id),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Quick Avatar Locker
        item {
            SectionHeader(title = "Avatar Style", subtitle = "Tap to customize your stage look")
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AVATAR_PRESETS.forEachIndexed { idx, preset ->
                    val selected = profile.avatarStyle.toInt() == idx
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                onUpdateProfile(profile.displayName, profile.bio, idx.toLong(), profile.frameStyle) {}
                            }
                            .padding(4.dp)
                            .testTag("select_avatar_$idx")
                    ) {
                        PlayerAvatar(
                            avatarStyle = idx,
                            frameStyle = if (selected) 3 else 0,
                            size = 56.dp
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            preset.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) RadiantGold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Recent Match History
        item {
            SectionHeader(title = "Recent Matches", subtitle = "Synced to your account")
        }

        if (history.isEmpty()) {
            item {
                Surface(
                    color = VelvetSurface,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.SportsEsports, null, tint = NeonAqua)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "Finish any mini-game to start logging victories!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(history, key = { it.id }) { match ->
                val isWin = match.outcome == "WIN"
                Surface(
                    color = VelvetSurface,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .border(1.dp, GlassBorder, RoundedCornerShape(18.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isWin) Icons.Rounded.EmojiEvents else Icons.Rounded.SportsEsports,
                            contentDescription = match.outcome,
                            tint = if (isWin) RadiantGold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                match.title.ifBlank { GameType.fromRaw(match.gameType).label },
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Text(
                                "Score ${match.score} • +${match.xpEarned} XP",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            color = if (isWin) LiveEmerald.copy(0.16f) else RaisedCard,
                            shape = CircleShape
                        ) {
                            Text(
                                text = "+${match.coinsEarned} M",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isWin) LiveEmerald else RadiantGold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }

        // Sign Out button
        item {
            OutlinedButton(
                onClick = onSignOut,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(52.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, null, tint = DangerRed, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Sign Out", color = DangerRed, fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showEditSheet) {
        var name by remember { mutableStateOf(profile.displayName) }
        var bio by remember { mutableStateOf(profile.bio) }
        var avatar by remember { mutableLongStateOf(profile.avatarStyle) }
        var frame by remember { mutableLongStateOf(profile.frameStyle) }

        ModalBottomSheet(
            onDismissRequest = { showEditSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = VelvetSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Customize Profile", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 40) name = it },
                    label = { Text("Nickname") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricViolet,
                        unfocusedBorderColor = GlassBorder,
                        focusedContainerColor = RaisedCard,
                        unfocusedContainerColor = RaisedCard
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("edit_name_input")
                )
                OutlinedTextField(
                    value = bio,
                    onValueChange = { if (it.length <= 160) bio = it },
                    label = { Text("Bio") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricViolet,
                        unfocusedBorderColor = GlassBorder,
                        focusedContainerColor = RaisedCard,
                        unfocusedContainerColor = RaisedCard
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("edit_bio_input")
                )
                Text("Avatar Frame", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FRAME_LABELS.forEachIndexed { idx, label ->
                        val selected = frame.toInt() == idx
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { frame = idx.toLong() }
                                .padding(4.dp)
                        ) {
                            PlayerAvatar(avatarStyle = avatar.toInt(), frameStyle = idx, size = 48.dp)
                            Text(
                                label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) RadiantGold else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Button(
                    onClick = {
                        onUpdateProfile(name, bio, avatar, frame) { showEditSheet = false }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.horizontalGradient(listOf(RoyalPurple, ElectricCoral)))
                        .testTag("save_profile_button")
                ) {
                    Text("Save Changes", style = MaterialTheme.typography.titleMedium, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun BadgeTile(badge: BadgeDef, unlocked: Boolean, modifier: Modifier = Modifier) {
    val accent = Color(badge.colorHex)
    Surface(
        color = VelvetSurface,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .alpha(if (unlocked) 1f else 0.45f)
            .border(
                width = if (unlocked) 1.5.dp else 1.dp,
                color = if (unlocked) accent.copy(0.75f) else GlassBorder,
                shape = RoundedCornerShape(18.dp)
            )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(badge.emoji, fontSize = 26.sp)
            Text(
                badge.label,
                style = MaterialTheme.typography.labelSmall,
                color = if (unlocked) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Text(
                if (unlocked) "Unlocked" else "Locked",
                style = MaterialTheme.typography.labelSmall,
                color = if (unlocked) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        color = VelvetSurface,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier.border(1.dp, accent.copy(0.4f), RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.headlineMedium, color = accent)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun MilestoneRewardsCard(
    title: String,
    subtitle: String,
    emoji: String,
    rewards: List<MilestoneReward>,
    currentLevel: Int,
    claimedSet: Set<String>,
    bonusLabel: String,
    accent: Color,
    onClaim: (MilestoneReward) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = VelvetSurface,
        shape = RoundedCornerShape(22.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.2.dp, accent.copy(0.55f), RoundedCornerShape(22.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(emoji, fontSize = 22.sp)
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.ExtraBold)
                    Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rewards.forEach { reward ->
                    val claimed = claimedSet.contains(reward.id)
                    val unlocked = currentLevel >= reward.targetLevel
                    val rAccent = Color(reward.accentHex)
                    Surface(
                        color = ObsidianNight.copy(0.75f),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .width(156.dp)
                            .border(
                                width = if (unlocked && !claimed) 1.6.dp else 1.dp,
                                color = if (claimed) LiveEmerald.copy(0.55f) else if (unlocked) rAccent else GlassBorder,
                                shape = RoundedCornerShape(18.dp)
                            )
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(color = rAccent.copy(0.2f), shape = CircleShape) {
                                Text(
                                    text = reward.perkBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = rAccent,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = reward.title,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Text(
                                text = "+${formatCompactNumber(reward.coins)} M • +${formatCompactNumber(reward.gems)}💎",
                                style = MaterialTheme.typography.labelSmall,
                                color = RadiantGold,
                                fontSize = 10.sp,
                                maxLines = 1
                            )
                            Text(
                                text = "+${formatCompactNumber(reward.bonusStat)} $bonusLabel",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                fontSize = 10.sp,
                                maxLines = 1
                            )
                            Button(
                                onClick = { onClaim(reward) },
                                enabled = unlocked && !claimed,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = rAccent,
                                    contentColor = ObsidianNight,
                                    disabledContainerColor = RaisedCard,
                                    disabledContentColor = if (claimed) LiveEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                shape = CircleShape,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("claim_milestone_${reward.id}")
                            ) {
                                Text(
                                    text = when {
                                        claimed -> "Claimed ✓"
                                        unlocked -> "Claim"
                                        else -> "Lv.${reward.targetLevel}"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

