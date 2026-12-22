package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.COIN_TOP_UP_PACKS
import com.example.data.CP_RINGS
import com.example.data.CoinTopUpPack
import com.example.data.CpRingDef
import com.example.data.FriendEntry
import com.example.data.NAME_COLORS
import com.example.data.NameColorDef
import com.example.data.PROFILE_TAGS
import com.example.data.ProfileTagDef
import com.example.data.PublicProfile
import com.example.data.ROOM_THEMES
import com.example.data.RoomTheme
import com.example.data.UserProfile
import com.example.data.computeCpLevel
import com.example.data.cpPointsForLevel
import com.example.data.cpRingById
import com.example.ui.components.AVATAR_PRESETS
import com.example.ui.components.CoinChip
import com.example.ui.components.CpRingEmblem
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.ProfileTagPill
import com.example.ui.components.Room3DThemeStage
import com.example.ui.components.SectionHeader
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

@Composable
fun ShopScreen(
    profile: UserProfile,
    friends: List<FriendEntry> = emptyList(),
    players: List<PublicProfile> = emptyList(),
    initialTab: Int = 0, // 0=Themes, 1=Tags, 2=CP & Rings, 3=Top-Up 50L, 4=Colors
    onBack: () -> Unit,
    onBuyTheme: (RoomTheme) -> Unit,
    onBuyOrEquipTag: (ProfileTagDef) -> Unit,
    onBuyOrEquipNameColor: (NameColorDef) -> Unit = {},
    onGiftRing: (CpRingDef) -> Unit,
    onEquipRing: (CpRingDef) -> Unit,
    onSetCpPartner: (String, String, Long) -> Unit,
    onTopUp: (CoinTopUpPack) -> Unit
) {
    BackHandler { onBack() }

    var selectedTab by remember { mutableIntStateOf(initialTab.coerceIn(0, 4)) }
    var showPartnerDialog by remember { mutableStateOf(false) }

    val ownedSet = remember(profile.ownedItems) { profile.ownedItems.toSet() }
    val activeRing = cpRingById(profile.activeRingId)
    val cpLevel = computeCpLevel(profile.cpPoints)
    val curCpMin = cpPointsForLevel(cpLevel)
    val nextCpMin = cpPointsForLevel((cpLevel + 1).coerceAtMost(999))
    val cpProgress = if (cpLevel >= 999) 1f else {
        val span = (nextCpMin - curCpMin).coerceAtLeast(1L)
        ((profile.cpPoints - curCpMin).toFloat() / span.toFloat()).coerceIn(0f, 1f)
    }

    val tabs = listOf("3D Themes", "Tags", "CP & Rings", "Top-Up 50L", "Colors")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF230B4D), ObsidianNight, Color(0xFF040308))))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("shop_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White)
            }
            Icon(Icons.Rounded.Storefront, null, tint = RadiantGold, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Luxury Shop",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f)
            )
            CoinChip(
                coins = profile.coins,
                onClick = { selectedTab = 3 },
                modifier = Modifier.padding(end = 8.dp).testTag("shop_wallet_chip")
            )
        }

        // Category Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tabs.forEachIndexed { idx, label ->
                val active = selectedTab == idx
                Surface(
                    color = Color.Transparent,
                    shape = CircleShape,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (active) Brush.horizontalGradient(listOf(RoyalPurple, ElectricCoral))
                            else Brush.horizontalGradient(listOf(VelvetSurface, VelvetSurface))
                        )
                        .border(1.dp, if (active) RadiantGold else GlassBorder, CircleShape)
                        .clickable { selectedTab = idx }
                        .testTag("shop_tab_$idx")
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 6.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (selectedTab) {
                // --- 0: Room Themes ---
                0 -> {
                    item {
                        SectionHeader(
                            title = "Stage Room Themes (${ROOM_THEMES.size})",
                            subtitle = "Buy once, use forever in any Live Voice Room!"
                        )
                    }
                    item {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ROOM_THEMES.chunked(2).forEach { pair ->
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    pair.forEach { theme ->
                                        val isOwned = !theme.isShopItem || ownedSet.contains("theme_${theme.id}")
                                        val canAfford = profile.coins >= theme.priceCoins
                                        ShopThemeCard(
                                            theme = theme,
                                            isOwned = isOwned,
                                            canAfford = canAfford,
                                            onClick = { onBuyTheme(theme) },
                                            modifier = Modifier.weight(1f).testTag("shop_theme_${theme.id.lowercase()}")
                                        )
                                    }
                                    repeat(2 - pair.size) { Spacer(Modifier.weight(1f)) }
                                }
                            }
                        }
                    }
                }

                // --- 1: Luxury Tags ---
                1 -> {
                    item {
                        SectionHeader(
                            title = "Luxury Profile Tags (${PROFILE_TAGS.size})",
                            subtitle = "Glow next to your nickname across Rooms, Ranks & Profile"
                        )
                    }
                    if (profile.activeTag.isNotBlank()) {
                        item {
                            Surface(
                                color = VelvetSurface,
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .border(1.dp, RadiantGold.copy(0.55f), RoundedCornerShape(18.dp))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                                ) {
                                    Text("Active Tag:", style = MaterialTheme.typography.labelLarge, color = Color.White)
                                    Spacer(Modifier.width(10.dp))
                                    ProfileTagPill(profile.activeTag)
                                    Spacer(Modifier.weight(1f))
                                    Text(
                                        text = profile.displayName,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = VioletGlow,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                    item {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PROFILE_TAGS.chunked(2).forEach { pair ->
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    pair.forEach { tag ->
                                        val isOwned = tag.priceCoins == 0L || ownedSet.contains("tag_${tag.id}")
                                        val isEquipped = profile.activeTag == tag.id
                                        ShopTagCard(
                                            tag = tag,
                                            isOwned = isOwned,
                                            isEquipped = isEquipped,
                                            canAfford = profile.coins >= tag.priceCoins,
                                            onClick = { onBuyOrEquipTag(tag) },
                                            modifier = Modifier.weight(1f).testTag("shop_tag_${tag.id}")
                                        )
                                    }
                                    repeat(2 - pair.size) { Spacer(Modifier.weight(1f)) }
                                }
                            }
                        }
                    }
                }

                // --- 2: CP & Luxury Rings ---
                2 -> {
                    item {
                        CpPartnerShowcaseCard(
                            profile = profile,
                            activeRing = activeRing,
                            cpLevel = cpLevel,
                            cpProgress = cpProgress,
                            nextCpMin = nextCpMin,
                            onPickPartner = { showPartnerDialog = true },
                            onClearPartner = { onSetCpPartner("", "", 0L) },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                    item {
                        SectionHeader(
                            title = "CP Luxury Rings (${CP_RINGS.size})",
                            subtitle = "Boost CP Level (1–999), Charm & VIP Pts together!"
                        )
                    }
                    item {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CP_RINGS.chunked(2).forEach { pair ->
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    pair.forEach { ring ->
                                        val isOwned = ownedSet.contains("ring_${ring.id}")
                                        val isEquipped = profile.activeRingId == ring.id
                                        ShopRingCard(
                                            ring = ring,
                                            isOwned = isOwned,
                                            isEquipped = isEquipped,
                                            canAfford = profile.coins >= ring.priceCoins,
                                            onSend = { onGiftRing(ring) },
                                            onEquip = { onEquipRing(ring) },
                                            modifier = Modifier.weight(1f).testTag("shop_ring_${ring.id}")
                                        )
                                    }
                                    repeat(2 - pair.size) { Spacer(Modifier.weight(1f)) }
                                }
                            }
                        }
                    }
                }

                // --- 3: Top-Up up to ₹50 Lakh Demo ---
                3 -> {
                    item {
                        SectionHeader(
                            title = "Mega Top-Up (₹10 to ₹50 Lakh)",
                            subtitle = "Virtual Demo packs • Instant M Coins & VIP XP (No real charge)"
                        )
                    }
                    val regularPacks = COIN_TOP_UP_PACKS.dropLast(1)
                    val omniPack = COIN_TOP_UP_PACKS.last()
                    item {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            regularPacks.chunked(2).forEach { pair ->
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    pair.forEach { pack ->
                                        ShopTopUpCard(
                                            pack = pack,
                                            onClick = { onTopUp(pack) },
                                            modifier = Modifier.weight(1f).testTag("shop_topup_${pack.id}")
                                        )
                                    }
                                    repeat(2 - pair.size) { Spacer(Modifier.weight(1f)) }
                                }
                            }
                            GrandFiftyLakhBanner(
                                pack = omniPack,
                                onClick = { onTopUp(omniPack) },
                                modifier = Modifier.testTag("shop_topup_${omniPack.id}")
                            )
                        }
                    }
                }

                // --- 4: Animated Name Colors ---
                else -> {
                    item {
                        SectionHeader(
                            title = "Animated Name Colors (${NAME_COLORS.size})",
                            subtitle = "Live rainbow, aurora, diamond & god-tier shimmer names!"
                        )
                    }
                    item {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            NAME_COLORS.chunked(2).forEach { pair ->
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    pair.forEach { nc ->
                                        val isOwned = nc.priceCoins == 0L || ownedSet.contains("color_${nc.id}")
                                        val isEquipped = profile.activeNameColor == nc.id
                                        ShopNameColorCard(
                                            colorDef = nc,
                                            previewName = profile.displayName.ifBlank { "PlayVibe" },
                                            isOwned = isOwned,
                                            isEquipped = isEquipped,
                                            canAfford = profile.coins >= nc.priceCoins,
                                            onClick = { onBuyOrEquipNameColor(nc) },
                                            modifier = Modifier.weight(1f).testTag("shop_color_${nc.id}")
                                        )
                                    }
                                    repeat(2 - pair.size) { Spacer(Modifier.weight(1f)) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPartnerDialog) {
        CpPartnerPickerDialog(
            currentUserId = profile.userId,
            friends = friends,
            players = players,
            onDismiss = { showPartnerDialog = false },
            onSelectPartner = { uid, name, avatar ->
                onSetCpPartner(uid, name, avatar)
                showPartnerDialog = false
            }
        )
    }
}

@Composable
private fun ShopThemeCard(
    theme: RoomTheme,
    isOwned: Boolean,
    canAfford: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(theme.accentHex)
    Box(
        modifier = modifier
            .height(152.dp)
            .clip(RoundedCornerShape(20.dp))
            .border(1.5.dp, if (isOwned) LiveEmerald else accent.copy(0.75f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Room3DThemeStage(theme = theme, compact = true, modifier = Modifier.fillMaxSize())
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(theme.emoji, fontSize = 24.sp)
                Surface(
                    color = if (isOwned) LiveEmerald.copy(0.28f) else ObsidianNight.copy(0.78f),
                    shape = CircleShape
                ) {
                    Text(
                        text = if (!theme.isShopItem) "FREE 3D" else if (isOwned) "OWNED 3D" else "3D STAGE",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isOwned) LiveEmerald else NeonAqua,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(theme.name, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                Surface(
                    color = if (isOwned) LiveEmerald.copy(0.26f) else if (canAfford) accent else RaisedCard,
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isOwned) "Unlocked ✓" else "Buy ${formatCompactNumber(theme.priceCoins)} M",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isOwned) LiveEmerald else if (canAfford) ObsidianNight else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 7.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ShopNameColorCard(
    colorDef: NameColorDef,
    previewName: String,
    isOwned: Boolean,
    isEquipped: Boolean,
    canAfford: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c1 = Color(colorDef.colors.first())
    val c2 = Color(colorDef.colors.last())
    Surface(
        color = VelvetSurface,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .border(
                width = if (isEquipped) 2.dp else 1.dp,
                brush = Brush.linearGradient(if (isEquipped) listOf(RadiantGold, c1, c2) else listOf(c1.copy(0.6f), c2.copy(0.5f))),
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("${colorDef.emoji} ${colorDef.label}", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
            VipNicknameText(
                text = previewName.take(12),
                vipLevel = 26,
                nameColorId = colorDef.id,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1
            )
            Surface(
                color = when {
                    isEquipped -> RadiantGold.copy(0.24f)
                    isOwned -> LiveEmerald.copy(0.2f)
                    canAfford -> c1.copy(0.22f)
                    else -> RaisedCard
                },
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = when {
                        isEquipped -> "Equipped ✓"
                        isOwned -> "Equip"
                        else -> "${formatCompactNumber(colorDef.priceCoins)} M"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                        isEquipped -> RadiantGold
                        isOwned -> LiveEmerald
                        canAfford -> Color.White
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun ShopTagCard(
    tag: ProfileTagDef,
    isOwned: Boolean,
    isEquipped: Boolean,
    canAfford: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c1 = Color(tag.accentHex)
    val c2 = Color(tag.secondaryHex)
    Surface(
        color = VelvetSurface,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .border(
                width = if (isEquipped) 2.dp else 1.dp,
                brush = Brush.linearGradient(if (isEquipped) listOf(RadiantGold, c1) else listOf(c1.copy(0.6f), c2.copy(0.5f))),
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ProfileTagPill(tag.id)
            Surface(
                color = when {
                    isEquipped -> RadiantGold.copy(0.22f)
                    isOwned -> LiveEmerald.copy(0.2f)
                    canAfford -> c1.copy(0.2f)
                    else -> RaisedCard
                },
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = when {
                        isEquipped -> "Equipped ✓"
                        isOwned -> "Equip"
                        else -> "${formatCompactNumber(tag.priceCoins)} M"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                        isEquipped -> RadiantGold
                        isOwned -> LiveEmerald
                        canAfford -> Color.White
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun CpPartnerShowcaseCard(
    profile: UserProfile,
    activeRing: CpRingDef?,
    cpLevel: Int,
    cpProgress: Float,
    nextCpMin: Long,
    onPickPartner: () -> Unit,
    onClearPartner: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasPartner = profile.cpPartnerName.isNotBlank()
    Surface(
        color = Color.Transparent,
        shape = RoundedCornerShape(26.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF3F0F4E), Color(0xFF1A092E), Color(0xFF4C113A))
                )
            )
            .border(1.5.dp, Brush.linearGradient(listOf(ElectricCoral, RadiantGold, ElectricViolet)), RoundedCornerShape(26.dp))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(color = ElectricCoral.copy(0.22f), shape = CircleShape) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Rounded.Favorite, null, tint = ElectricCoral, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("CP LV.$cpLevel", style = MaterialTheme.typography.labelSmall, color = RadiantGold, fontWeight = FontWeight.ExtraBold)
                    }
                }
                if (hasPartner) {
                    IconButton(onClick = onClearPartner, modifier = Modifier.testTag("cp_clear_partner_button")) {
                        Icon(Icons.Rounded.Close, "Unpair CP", tint = DangerRed, modifier = Modifier.size(18.dp))
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    PlayerAvatar(avatarStyle = profile.avatarStyle.toInt(), frameStyle = 3, size = 60.dp)
                    Spacer(Modifier.height(4.dp))
                    Text(profile.displayName, style = MaterialTheme.typography.labelLarge, color = Color.White, maxLines = 1)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CpRingEmblem(ring = activeRing, size = 56.dp, animated = true)
                    Text(
                        text = activeRing?.name ?: "No Ring",
                        style = MaterialTheme.typography.labelSmall,
                        color = RadiantGold,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onPickPartner() }
                        .padding(vertical = 4.dp)
                        .testTag("cp_pick_partner_button")
                ) {
                    if (hasPartner) {
                        PlayerAvatar(avatarStyle = profile.cpPartnerAvatar.toInt(), frameStyle = 2, size = 60.dp)
                        Spacer(Modifier.height(4.dp))
                        Text(profile.cpPartnerName, style = MaterialTheme.typography.labelLarge, color = ElectricCoral, maxLines = 1)
                    } else {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(VelvetSurface)
                                .border(1.5.dp, ElectricCoral.copy(0.75f), CircleShape)
                        ) {
                            Icon(Icons.Rounded.PersonAdd, "Pick CP Partner", tint = ElectricCoral, modifier = Modifier.size(26.dp))
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("Pair CP", style = MaterialTheme.typography.labelLarge, color = ElectricCoral)
                    }
                }
            }

            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                LinearProgressIndicator(
                    progress = { cpProgress },
                    color = ElectricCoral,
                    trackColor = ObsidianNight.copy(0.6f),
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape)
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        text = "${formatCompactNumber(profile.cpPoints)} / ${formatCompactNumber(nextCpMin)} CP Pts",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(0.85f)
                    )
                    Text(
                        text = "MAX Lv.999",
                        style = MaterialTheme.typography.labelSmall,
                        color = RadiantGold
                    )
                }
            }
        }
    }
}

@Composable
private fun ShopRingCard(
    ring: CpRingDef,
    isOwned: Boolean,
    isEquipped: Boolean,
    canAfford: Boolean,
    onSend: () -> Unit,
    onEquip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(ring.accentHex)
    Surface(
        color = VelvetSurface,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier.border(
            width = if (isEquipped) 2.dp else 1.2.dp,
            color = if (isEquipped) RadiantGold else accent.copy(0.65f),
            shape = RoundedCornerShape(20.dp)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(color = accent.copy(0.2f), shape = CircleShape) {
                Text(
                    text = ring.rarity,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
            CpRingEmblem(ring = ring, size = 66.dp, animated = true)
            Text(ring.name, style = MaterialTheme.typography.labelLarge, color = Color.White, maxLines = 1)
            Text(
                text = "+${formatCompactNumber(ring.cpPointsBonus)} CP • +${formatCompactNumber(ring.charmBonus)} Charm",
                style = MaterialTheme.typography.labelSmall,
                color = LiveEmerald,
                fontSize = 9.sp,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            if (isOwned && !isEquipped) {
                Button(
                    onClick = onEquip,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                    shape = CircleShape,
                    contentPadding = PaddingValues(vertical = 4.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Equip", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            } else {
                Button(
                    onClick = onSend,
                    enabled = canAfford,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isEquipped) RadiantGold else accent,
                        contentColor = ObsidianNight,
                        disabledContainerColor = RaisedCard
                    ),
                    shape = CircleShape,
                    contentPadding = PaddingValues(vertical = 4.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(
                        text = if (isEquipped) "Gift Again" else formatCompactNumber(ring.priceCoins) + " M",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun ShopTopUpCard(
    pack: CoinTopUpPack,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(pack.accentHex)
    Surface(
        color = VelvetSurface,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
            .border(1.4.dp, accent.copy(0.65f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(color = accent.copy(0.2f), shape = CircleShape) {
                    Text(pack.tag, style = MaterialTheme.typography.labelSmall, color = accent, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                }
                Icon(Icons.Rounded.ShoppingBag, null, tint = RadiantGold, modifier = Modifier.size(14.dp))
            }
            Text("${formatCompactNumber(pack.coins)} M", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.ExtraBold)
            Text("+${formatCompactNumber(pack.bonusCoins)} Bonus", style = MaterialTheme.typography.labelSmall, color = LiveEmerald, maxLines = 1)
            Text("+${formatCompactNumber(pack.vipPoints)} VIP", style = MaterialTheme.typography.labelSmall, color = VioletGlow, maxLines = 1)
            Surface(
                color = Color.Transparent,
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth().clip(CircleShape).background(Brush.horizontalGradient(listOf(RoyalPurple, accent)))
            ) {
                Text(pack.displayPrice, style = MaterialTheme.typography.labelMedium, color = Color.White, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 8.dp))
            }
        }
    }
}

@Composable
fun GrandFiftyLakhBanner(
    pack: CoinTopUpPack,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.Transparent,
        shape = RoundedCornerShape(24.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF4A2703), Color(0xFF320E5E), Color(0xFF5C103C))))
            .border(2.dp, Brush.linearGradient(listOf(RadiantGold, ElectricCoral, NeonAqua)), RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("👑", fontSize = 40.sp)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("OMNI GOD ₹50 LAKH PACK", style = MaterialTheme.typography.labelSmall, color = RadiantGold, fontWeight = FontWeight.ExtraBold)
                Text(
                    "${formatCompactNumber(pack.coins)} M + ${formatCompactNumber(pack.bonusCoins)} Bonus",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    "+${formatCompactNumber(pack.gems)} Gems • +${formatCompactNumber(pack.vipPoints)} VIP Pts (Demo)",
                    style = MaterialTheme.typography.labelSmall,
                    color = LiveEmerald
                )
            }
            Surface(
                color = RadiantGold,
                shape = CircleShape
            ) {
                Text(
                    pack.displayPrice,
                    style = MaterialTheme.typography.labelLarge,
                    color = ObsidianNight,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun CpPartnerPickerDialog(
    currentUserId: String,
    friends: List<FriendEntry>,
    players: List<PublicProfile>,
    onDismiss: () -> Unit,
    onSelectPartner: (String, String, Long) -> Unit
) {
    var customName by remember { mutableStateOf("") }
    var customAvatar by remember { mutableLongStateOf(4L) }

    val candidates = remember(friends, players, currentUserId) {
        val fromFriends = friends.map { Triple(it.friendUid, it.displayName, it.avatarStyle) }
        val fromBoard = players.filter { it.userId != currentUserId }.map { Triple(it.userId, it.displayName, it.avatarStyle) }
        (fromFriends + fromBoard).distinctBy { it.first }.take(12)
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = ObsidianNight,
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, Brush.linearGradient(listOf(ElectricCoral, RadiantGold)), RoundedCornerShape(26.dp))
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Pair Your CP Partner 💖", style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.ExtraBold)
                OutlinedTextField(
                    value = customName,
                    onValueChange = { if (it.length <= 40) customName = it },
                    label = { Text("Partner Nickname") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricCoral,
                        unfocusedBorderColor = GlassBorder,
                        focusedContainerColor = RaisedCard,
                        unfocusedContainerColor = RaisedCard
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("cp_custom_name_input")
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AVATAR_PRESETS.forEachIndexed { idx, _ ->
                        val selected = customAvatar.toInt() == idx
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .border(if (selected) 2.dp else 0.dp, if (selected) RadiantGold else Color.Transparent, CircleShape)
                                .clickable { customAvatar = idx.toLong() }
                                .padding(2.dp)
                        ) {
                            PlayerAvatar(avatarStyle = idx, size = 38.dp)
                        }
                    }
                }
                Button(
                    onClick = {
                        val safe = customName.trim().ifBlank { "My CP" }
                        onSelectPartner("cp_custom", safe, customAvatar)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCoral),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("cp_confirm_custom_button")
                ) {
                    Icon(Icons.Rounded.CheckCircle, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Pair with Nickname", fontWeight = FontWeight.Bold)
                }

                if (candidates.isNotEmpty()) {
                    Text("Or pick from Friends / Ranks:", style = MaterialTheme.typography.labelMedium, color = VioletGlow)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        candidates.take(4).forEach { (uid, name, avatar) ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(VelvetSurface)
                                    .clickable { onSelectPartner(uid, name, avatar) }
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                PlayerAvatar(avatarStyle = avatar.toInt(), size = 32.dp)
                                Spacer(Modifier.width(10.dp))
                                Text(name, style = MaterialTheme.typography.labelLarge, color = Color.White, modifier = Modifier.weight(1f))
                                Text("Pair", style = MaterialTheme.typography.labelSmall, color = ElectricCoral, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }
        }
    }
}
