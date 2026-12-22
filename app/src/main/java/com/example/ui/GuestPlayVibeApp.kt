package com.example.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.auth.onGoogleSignInClicked
import com.example.data.CoinTopUpPack
import com.example.data.CpRingDef
import com.example.data.GIFT_CATEGORIES
import com.example.data.GameType
import com.example.data.GiftBurstEvent
import com.example.data.GuestSessionStore
import com.example.data.NameColorDef
import com.example.data.PARTY_GIFTS
import com.example.data.ProfileTagDef
import com.example.data.RoomTheme
import com.example.data.VipEntranceEvent
import com.example.data.GIFT_COMBO_QTYS
import com.example.data.MilestoneReward
import com.example.data.computeCharmTier
import com.example.data.computeCpLevel
import com.example.data.computeVipTier
import com.example.data.rewardForStreakDay
import com.example.ui.components.GiftBurstOverlay
import com.example.ui.components.VipEntranceBannerOverlay
import com.example.ui.components.formatCompactNumber
import com.example.ui.games.DiceClashScreen
import com.example.ui.games.DrawGameScreen
import com.example.ui.games.SpyGameScreen
import com.example.ui.games.TriviaBlitzScreen
import com.example.ui.screens.PlayHubScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.ElectricCoral
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MidnightPlum
import com.example.ui.theme.NeonAqua
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.RaisedCard
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.VelvetSurface
import com.example.ui.theme.VioletGlow
import kotlinx.coroutines.launch
import kotlin.random.Random

private data class GuestNavTab(val label: String, val icon: ImageVector, val testTag: String)

private val GUEST_TABS = listOf(
    GuestNavTab("Play", Icons.Rounded.SportsEsports, "nav_play"),
    GuestNavTab("Rooms", Icons.Rounded.Mic, "nav_rooms"),
    GuestNavTab("Club", Icons.Rounded.Groups, "nav_club"),
    GuestNavTab("Chat", Icons.Rounded.ChatBubbleOutline, "nav_chat"),
    GuestNavTab("Profile", Icons.Rounded.Person, "nav_profile")
)

@Composable
fun GuestPlayVibeApp(
    guestStore: GuestSessionStore,
    preferredNickname: String,
    onExitGuest: () -> Unit,
    onLinkedGoogle: (preferredName: String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    var profile by remember { mutableStateOf(guestStore.getOrCreateProfile(preferredNickname)) }
    var walletTxns by remember { mutableStateOf(guestStore.loadWalletTxns()) }
    var history by remember { mutableStateOf(guestStore.loadMatchHistory()) }

    var selectedTab by remember { mutableIntStateOf(0) }
    var showWallet by remember { mutableStateOf(false) }
    var showShop by remember { mutableStateOf(false) }
    var shopInitialTab by remember { mutableIntStateOf(0) }
    var activeGame by remember { mutableStateOf<GameType?>(null) }
    var isLinkingGoogle by remember { mutableStateOf(false) }

    var giftBurst by remember { mutableStateOf<GiftBurstEvent?>(null) }
    var vipEntrance by remember { mutableStateOf<VipEntranceEvent?>(null) }
    var lastGiftId by remember { mutableStateOf<String?>(null) }
    var lastGiftAtMs by remember { mutableStateOf(0L) }
    var comboCount by remember { mutableIntStateOf(0) }

    fun showToast(msg: String) {
        scope.launch { snackbarHostState.showSnackbar(msg) }
    }

    fun triggerLinkGoogle() {
        isLinkingGoogle = true
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                isLinkingGoogle = false
                guestStore.setGuestActive(false)
                onLinkedGoogle(profile.displayName)
            },
            onAuthError = { err ->
                isLinkingGoogle = false
                showToast(err)
            },
            scope = scope,
            onAuthCancelled = { isLinkingGoogle = false }
        )
    }

    fun withVipBadge(existing: List<String>, vipPoints: Long): List<String> {
        val lvl = computeVipTier(vipPoints).level
        var list = existing
        if (lvl >= 2 && !list.contains("VIP_ELITE")) list = list + "VIP_ELITE"
        if (lvl >= 10 && !list.contains("VIP_ROYAL")) list = list + "VIP_ROYAL"
        if (lvl >= 20 && !list.contains("VIP_EMPEROR")) list = list + "VIP_EMPEROR"
        if (lvl >= 30 && !list.contains("VIP_GOD")) list = list + "VIP_GOD"
        return list.distinct().take(20)
    }

    fun triggerEntrancePreview(lvl: Int) {
        vipEntrance = VipEntranceEvent(
            userName = profile.displayName,
            avatarStyle = profile.avatarStyle.toInt(),
            vipLevel = lvl.coerceIn(0, 99999),
            charm = profile.charm,
            triggerId = System.currentTimeMillis()
        )
    }

    fun claimDaily() {
        val today = guestStore.todayUtcKey()
        if (profile.lastClaimDay == today) {
            showToast("Daily bonus already claimed today")
            return
        }
        val newStreak = (profile.dailyStreak + 1L).coerceAtMost(3650L)
        val dayReward = rewardForStreakDay(newStreak)
        val bonus = dayReward.coins
        val newCoins = profile.coins + bonus
        val newVip = profile.vipPoints + dayReward.vipPoints
        val updated = profile.copy(
            coins = newCoins,
            gems = profile.gems + dayReward.gems,
            vipPoints = newVip,
            badges = withVipBadge(profile.badges, newVip),
            dailyStreak = newStreak,
            lastClaimDay = today
        )
        guestStore.saveProfile(updated)
        profile = updated
        walletTxns = guestStore.addWalletTxn("BONUS", "${dayReward.label} Login Reward", bonus, newCoins)
        showToast("+${formatCompactNumber(bonus)} M Coins & +${dayReward.vipPoints} VIP Pts!")
    }

    fun topUpGuest(pack: CoinTopUpPack) {
        val total = pack.totalCoins
        val newCoins = profile.coins + total
        val newVip = profile.vipPoints + pack.vipPoints
        val baseBadges = if (!profile.badges.contains("TOP_UP_PRO")) profile.badges + "TOP_UP_PRO" else profile.badges
        val updated = profile.copy(
            coins = newCoins,
            gems = profile.gems + pack.gems,
            vipPoints = newVip,
            badges = withVipBadge(baseBadges, newVip)
        )
        guestStore.saveProfile(updated)
        profile = updated
        walletTxns = guestStore.addWalletTxn("TOP_UP", "${pack.title} (Demo Top-Up)", total, newCoins)
        showToast("+${formatCompactNumber(total)} M Coins & +${formatCompactNumber(pack.vipPoints)} VIP Pts!")
    }

    fun claimMission(title: String, amount: Long, vipBonus: Long) {
        val newCoins = profile.coins + amount
        val newVip = profile.vipPoints + vipBonus
        val updated = profile.copy(
            coins = newCoins,
            vipPoints = newVip,
            badges = withVipBadge(profile.badges, newVip)
        )
        guestStore.saveProfile(updated)
        profile = updated
        walletTxns = guestStore.addWalletTxn("REWARD", title, amount, newCoins)
        showToast("+$amount M Coins added to Guest Wallet!")
    }

    fun appendOwned(existing: List<String>, itemKey: String): List<String> =
        if (existing.contains(itemKey)) existing else (existing + itemKey).take(120)

    fun buyGuestTheme(theme: RoomTheme) {
        val key = "theme_${theme.id}"
        if (!theme.isShopItem || profile.ownedItems.contains(key)) {
            showToast("${theme.name} is already unlocked!")
            return
        }
        val price = theme.priceCoins
        if (profile.coins < price) {
            showToast("Need ${formatCompactNumber(price)} M Coins — try Top-Up up to ₹50L Demo!")
            return
        }
        val newCoins = profile.coins - price
        val newVip = (profile.vipPoints + (price / 5L)).coerceAtMost(100_000_000_000_000L)
        val updated = profile.copy(
            coins = newCoins,
            vipPoints = newVip,
            ownedItems = appendOwned(profile.ownedItems, key),
            badges = withVipBadge(profile.badges, newVip)
        )
        guestStore.saveProfile(updated)
        profile = updated
        walletTxns = guestStore.addWalletTxn("SHOP", "Room Theme: ${theme.name}", -price, newCoins)
        showToast("🎨 Unlocked ${theme.name}!")
    }

    fun buyOrEquipGuestTag(tag: ProfileTagDef) {
        val key = "tag_${tag.id}"
        if (tag.priceCoins <= 0L || profile.ownedItems.contains(key)) {
            val updated = profile.copy(activeTag = tag.id)
            guestStore.saveProfile(updated)
            profile = updated
            showToast("🏷️ Equipped tag: ${tag.emoji} ${tag.label}")
            return
        }
        val price = tag.priceCoins
        if (profile.coins < price) {
            showToast("Need ${formatCompactNumber(price)} M Coins — try Top-Up!")
            return
        }
        val newCoins = profile.coins - price
        val newVip = (profile.vipPoints + (price / 5L)).coerceAtMost(100_000_000_000_000L)
        val updated = profile.copy(
            coins = newCoins,
            vipPoints = newVip,
            activeTag = tag.id,
            ownedItems = appendOwned(profile.ownedItems, key),
            badges = withVipBadge(profile.badges, newVip)
        )
        guestStore.saveProfile(updated)
        profile = updated
        walletTxns = guestStore.addWalletTxn("SHOP", "Profile Tag: ${tag.label}", -price, newCoins)
        showToast("🏷️ Unlocked & equipped ${tag.emoji} ${tag.label}!")
    }

    fun buyOrEquipGuestNameColor(colorDef: NameColorDef) {
        val key = "color_${colorDef.id}"
        if (colorDef.priceCoins <= 0L || profile.ownedItems.contains(key)) {
            val nextId = if (profile.activeNameColor == colorDef.id) "" else colorDef.id
            val updated = profile.copy(activeNameColor = nextId)
            guestStore.saveProfile(updated)
            profile = updated
            showToast(if (nextId.isBlank()) "Name color reset to VIP default" else "${colorDef.emoji} Equipped ${colorDef.label}!")
            return
        }
        val price = colorDef.priceCoins
        if (profile.coins < price) {
            showToast("Need ${formatCompactNumber(price)} M Coins — try Top-Up!")
            return
        }
        val newCoins = profile.coins - price
        val newVip = (profile.vipPoints + (price / 5L)).coerceAtMost(900_000_000_000_000L)
        val updated = profile.copy(
            coins = newCoins,
            vipPoints = newVip,
            activeNameColor = colorDef.id,
            ownedItems = appendOwned(profile.ownedItems, key),
            badges = withVipBadge(profile.badges, newVip)
        )
        guestStore.saveProfile(updated)
        profile = updated
        walletTxns = guestStore.addWalletTxn("SHOP", "Name Color: ${colorDef.label}", -price, newCoins)
        showToast("${colorDef.emoji} Unlocked & equipped ${colorDef.label}!")
    }

    fun giftGuestRing(ring: CpRingDef) {
        val price = ring.priceCoins
        if (profile.coins < price) {
            showToast("Need ${formatCompactNumber(price)} M Coins — try Top-Up!")
            return
        }
        val key = "ring_${ring.id}"
        val newCoins = profile.coins - price
        val newCp = (profile.cpPoints + ring.cpPointsBonus).coerceAtMost(100_000_000_000_000L)
        val newCharm = (profile.charm + ring.cpPointsBonus).coerceAtMost(100_000_000_000_000L)
        val newVip = (profile.vipPoints + (price / 4L)).coerceAtMost(100_000_000_000_000L)
        val updated = profile.copy(
            coins = newCoins,
            cpPoints = newCp,
            charm = newCharm,
            vipPoints = newVip,
            activeRingId = ring.id,
            ownedItems = appendOwned(profile.ownedItems, key),
            badges = withVipBadge(profile.badges, newVip)
        )
        guestStore.saveProfile(updated)
        profile = updated
        walletTxns = guestStore.addWalletTxn("CP_RING", "CP Ring: ${ring.name}", -price, newCoins)
        val cpLvl = computeCpLevel(newCp)
        showToast("${ring.emoji} ${ring.name} equipped! CP Lv.$cpLvl (+${formatCompactNumber(ring.cpPointsBonus)} CP)")
    }

    fun equipGuestRing(ring: CpRingDef) {
        if (!profile.ownedItems.contains("ring_${ring.id}")) {
            showToast("Unlock ${ring.name} first!")
            return
        }
        val updated = profile.copy(activeRingId = ring.id)
        guestStore.saveProfile(updated)
        profile = updated
        showToast("${ring.emoji} Equipped ${ring.name}!")
    }

    fun setGuestCpPartner(partnerUid: String, partnerName: String, partnerAvatar: Long) {
        val cleanName = partnerName.trim().take(40)
        if (cleanName.isBlank()) {
            showToast("Enter a partner nickname first")
            return
        }
        val updated = profile.copy(
            cpPartnerUid = partnerUid.trim().ifBlank { "cp_${System.currentTimeMillis()}" }.take(128),
            cpPartnerName = cleanName,
            cpPartnerAvatar = partnerAvatar.coerceIn(0L, 5L),
            cpPoints = if (profile.cpPoints < 100L) 100L else profile.cpPoints
        )
        guestStore.saveProfile(updated)
        profile = updated
        showToast("💞 CP Partner bonded with $cleanName!")
    }

    fun recordMatch(gameType: GameType, outcome: String, score: Long, coinsEarned: Long, xpEarned: Long) {
        val isWin = outcome == "WIN"
        val newXp = profile.xp + xpEarned
        val newCoins = profile.coins + coinsEarned
        val newVip = profile.vipPoints + if (isWin) 25L else 10L
        val baseBadges = if (isWin && !profile.badges.contains("FIRST_WIN")) profile.badges + "FIRST_WIN" else profile.badges
        val updated = profile.copy(
            coins = newCoins,
            xp = newXp,
            level = (1L + newXp / 200L).coerceIn(1L, 1_000_000_000L),
            wins = profile.wins + if (isWin) 1L else 0L,
            gamesPlayed = profile.gamesPlayed + 1L,
            vipPoints = newVip,
            badges = withVipBadge(baseBadges, newVip)
        )
        guestStore.saveProfile(updated)
        profile = updated
        history = guestStore.addMatchRecord(gameType, outcome, score, coinsEarned, xpEarned)
        walletTxns = guestStore.addWalletTxn("GAME_WIN", "${gameType.label} ($outcome)", coinsEarned, newCoins)
        showToast("+$coinsEarned M Coins • +$xpEarned XP!")
    }

    // Full-screen mini-games (100% playable as Guest!)
    val currentGame = activeGame
    if (currentGame != null) {
        when (currentGame) {
            GameType.WHO_IS_SPY -> SpyGameScreen(
                playerName = profile.displayName,
                onBack = { activeGame = null },
                onComplete = { o, s, c, x -> recordMatch(GameType.WHO_IS_SPY, o, s, c, x) }
            )
            GameType.DRAW_GUESS -> DrawGameScreen(
                onBack = { activeGame = null },
                onComplete = { o, s, c, x -> recordMatch(GameType.DRAW_GUESS, o, s, c, x) }
            )
            GameType.DICE_CLASH -> DiceClashScreen(
                playerName = profile.displayName,
                onBack = { activeGame = null },
                onComplete = { o, s, c, x -> recordMatch(GameType.DICE_CLASH, o, s, c, x) }
            )
            GameType.TRIVIA_BLITZ -> TriviaBlitzScreen(
                onBack = { activeGame = null },
                onComplete = { o, s, c, x -> recordMatch(GameType.TRIVIA_BLITZ, o, s, c, x) }
            )
        }
        return
    }

    if (showWallet) {
        WalletScreen(
            profile = profile,
            txns = walletTxns,
            onBack = { showWallet = false },
            onClaimDaily = { claimDaily() },
            onClaimRewardPack = { title, amt, vip -> claimMission(title, amt, vip) },
            onTopUp = { pack -> topUpGuest(pack) }
        )
        return
    }

    if (showShop) {
        ShopScreen(
            profile = profile,
            initialTab = shopInitialTab,
            onBack = { showShop = false },
            onBuyTheme = { buyGuestTheme(it) },
            onBuyOrEquipTag = { buyOrEquipGuestTag(it) },
            onBuyOrEquipNameColor = { buyOrEquipGuestNameColor(it) },
            onGiftRing = { giftGuestRing(it) },
            onEquipRing = { equipGuestRing(it) },
            onSetCpPartner = { uid, name, avatar -> setGuestCpPartner(uid, name, avatar) },
            onTopUp = { topUpGuest(it) }
        )
        return
    }

    Box(modifier = Modifier.fillMaxSize().background(ObsidianNight)) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = ObsidianNight,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets.navigationBars,
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(containerColor = MidnightPlum, tonalElevation = 0.dp) {
                            GUEST_TABS.forEachIndexed { idx, tab ->
                                val selected = selectedTab == idx
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { selectedTab = idx },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = { Text(tab.label, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                                    alwaysShowLabel = true,
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color.White,
                                        selectedTextColor = VioletGlow,
                                        indicatorColor = RoyalPurple,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(containerColor = VelvetSurface) {
                            GUEST_TABS.forEachIndexed { idx, tab ->
                                NavigationRailItem(
                                    selected = selectedTab == idx,
                                    onClick = { selectedTab = idx },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = { Text(tab.label, maxLines = 1) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = Color.White,
                                        indicatorColor = RoyalPurple,
                                        selectedTextColor = VioletGlow
                                    ),
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                        // Slim Guest ID status pill strip
                        Surface(
                            color = Color(0xFF1F0C42),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !isLinkingGoogle) { triggerLinkGoogle() }
                                .testTag("guest_banner_link_google")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = RadiantGold.copy(0.2f),
                                    shape = CircleShape
                                ) {
                                    Text(
                                        profile.userId,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = RadiantGold,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "Local Mode • Tap to Link Google",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1
                                )
                                if (isLinkingGoogle) {
                                    CircularProgressIndicator(
                                        color = RadiantGold,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(16.dp)
                                    )
                                } else {
                                    Icon(
                                        Icons.Rounded.AutoAwesome,
                                        contentDescription = "Link Google Account",
                                        tint = RadiantGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                            Crossfade(targetState = selectedTab, label = "guestTabSwitch") { tab ->
                                when (tab) {
                                    0 -> PlayHubScreen(
                                        profile = profile,
                                        liveRooms = emptyList(),
                                        onClaimDaily = { claimDaily() },
                                        onLaunchGame = { activeGame = it },
                                        onOpenRooms = { selectedTab = 1 },
                                        onJoinRoom = { selectedTab = 1 },
                                        onOpenProfile = { selectedTab = 4 },
                                        onOpenWallet = { showWallet = true },
                                        onOpenShop = {
                                            shopInitialTab = 0
                                            showShop = true
                                        },
                                        onOpenFamily = { selectedTab = 2 },
                                        onOpenChat = { selectedTab = 3 }
                                    )
                                    1 -> GuestOnlineGateScreen(
                                        icon = Icons.Rounded.Mic,
                                        title = "Live Voice Rooms",
                                        subtitle = "You're playing with ${profile.userId} (local mode). Link a Google account to host & join real-time voice rooms, or test the 4K Gift FX stage below!",
                                        isLoading = isLinkingGoogle,
                                        showGiftPreview = true,
                                        onLinkGoogle = { triggerLinkGoogle() },
                                        onTriggerGift = { gift, qty ->
                                            val safeQty = qty.coerceIn(1, 1314)
                                            val now = System.currentTimeMillis()
                                            if (lastGiftId == gift.id && now - lastGiftAtMs < 5500L) comboCount++ else comboCount = 1
                                            lastGiftId = gift.id
                                            lastGiftAtMs = now
                                            val roll = Random.nextInt(100)
                                            val returnPct = when {
                                                roll < 5 -> 100
                                                roll < 15 -> 50
                                                roll < 40 -> 30
                                                else -> 15
                                            }
                                            val totalCost = gift.costCoins * safeQty.toLong()
                                            val coinsReturn = (totalCost * returnPct) / 100L
                                            val charmReturn = totalCost + (totalCost / 4L)
                                            val newCharm = (profile.charm + charmReturn).coerceAtMost(900_000_000_000_000L)
                                            val newBadges = if (computeCharmTier(newCharm).level >= 25 && !profile.badges.contains("CHARM_KING")) {
                                                (profile.badges + "CHARM_KING").distinct().take(20)
                                            } else profile.badges
                                            val updated = profile.copy(
                                                charm = newCharm,
                                                badges = newBadges
                                            )
                                            guestStore.saveProfile(updated)
                                            profile = updated
                                            val vipLvl = computeVipTier(profile.vipPoints).level
                                            giftBurst = GiftBurstEvent(
                                                gift = gift,
                                                senderName = profile.displayName,
                                                comboCount = comboCount,
                                                quantity = safeQty,
                                                triggerId = now,
                                                coinsReturn = coinsReturn,
                                                charmReturn = charmReturn,
                                                returnPct = returnPct,
                                                senderVipLevel = vipLvl
                                            )
                                            showToast("🍀 Preview Return +${formatCompactNumber(coinsReturn)} M ($returnPct%) • 💖 +${formatCompactNumber(charmReturn)} Charm!")
                                        }
                                    )
                                    2 -> GuestOnlineGateScreen(
                                        icon = Icons.Rounded.Groups,
                                        title = "Club, Families & Ranks",
                                        subtitle = "Link a Google account to post Club moments, create or join a Family, donate M Coins for Glory, and compete on the global leaderboard.",
                                        isLoading = isLinkingGoogle,
                                        showGiftPreview = false,
                                        onLinkGoogle = { triggerLinkGoogle() },
                                        onTriggerGift = { _, _ -> }
                                    )
                                    3 -> GuestOnlineGateScreen(
                                        icon = Icons.Rounded.ChatBubbleOutline,
                                        title = "Friends & Private Chat",
                                        subtitle = "Link a Google account to discover players, add friends, and send private 1:1 messages safely.",
                                        isLoading = isLinkingGoogle,
                                        showGiftPreview = false,
                                        onLinkGoogle = { triggerLinkGoogle() },
                                        onTriggerGift = { _, _ -> }
                                    )
                                    4 -> ProfileScreen(
                                        profile = profile,
                                        history = history,
                                        onOpenWallet = { showWallet = true },
                                        onOpenShop = { tab ->
                                            shopInitialTab = tab
                                            showShop = true
                                        },
                                        onOpenFamily = { selectedTab = 2 },
                                        onUpdateProfile = { name, bio, avatar, frame, onDone ->
                                            val updated = profile.copy(
                                                displayName = name.trim().take(40).ifBlank { profile.displayName },
                                                bio = bio.trim().take(160),
                                                avatarStyle = avatar.coerceIn(0L, 5L),
                                                frameStyle = frame.coerceIn(0L, 3L)
                                            )
                                            guestStore.saveProfile(updated)
                                            profile = updated
                                            onDone()
                                            showToast("Guest profile saved on this device!")
                                        },
                                        onSignOut = {
                                            guestStore.setGuestActive(false)
                                            onExitGuest()
                                        },
                                        onPreviewEntrance = { lvl -> triggerEntrancePreview(lvl) },
                                        onClaimMilestone = { reward: MilestoneReward, isVip: Boolean ->
                                            if (profile.claimedRewards.contains(reward.id)) {
                                                showToast("Already claimed!")
                                            } else {
                                                val curLvl = if (isVip) computeVipTier(profile.vipPoints).level else computeCharmTier(profile.charm).level
                                                if (curLvl < reward.targetLevel) {
                                                    showToast("Reach ${if (isVip) "VIP" else "Charm"} ${reward.targetLevel} first!")
                                                } else {
                                                    val newCoins = profile.coins + reward.coins
                                                    val newGems = profile.gems + reward.gems
                                                    val newVip = profile.vipPoints + if (isVip) 0L else reward.bonusStat
                                                    val newCharm = profile.charm + if (isVip) reward.bonusStat else 0L
                                                    val updated = profile.copy(
                                                        coins = newCoins,
                                                        gems = newGems,
                                                        vipPoints = newVip,
                                                        charm = newCharm,
                                                        claimedRewards = (profile.claimedRewards + reward.id).take(80)
                                                    )
                                                    guestStore.saveProfile(updated)
                                                    profile = updated
                                                    walletTxns = guestStore.addWalletTxn(
                                                        if (isVip) "VIP_REWARD" else "CHARM_REWARD",
                                                        "${reward.title} Reward",
                                                        reward.coins,
                                                        newCoins
                                                    )
                                                    showToast("🎉 Claimed ${reward.title}: +${formatCompactNumber(reward.coins)} M!")
                                                }
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        VipEntranceBannerOverlay(
            event = vipEntrance,
            onFinished = { vipEntrance = null },
            modifier = Modifier.statusBarsPadding().padding(top = 8.dp)
        )
        GiftBurstOverlay(event = giftBurst, onFinished = { giftBurst = null })
    }
}

@Composable
private fun GuestOnlineGateScreen(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isLoading: Boolean,
    showGiftPreview: Boolean,
    onLinkGoogle: () -> Unit,
    onTriggerGift: (com.example.data.GiftItem, Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF1A0B3B), ObsidianNight, Color(0xFF040308))))
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Surface(
            color = VelvetSurface,
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, Brush.linearGradient(listOf(RoyalPurple, ElectricCoral)), RoundedCornerShape(26.dp))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(RoyalPurple.copy(alpha = 0.25f))
                        .border(1.5.dp, ElectricViolet, CircleShape)
                ) {
                    Icon(icon, null, tint = VioletGlow, modifier = Modifier.size(34.dp))
                }
                Surface(
                    color = RadiantGold.copy(0.16f),
                    shape = CircleShape,
                    modifier = Modifier.border(1.dp, RadiantGold.copy(0.6f), CircleShape)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Rounded.Lock, null, tint = RadiantGold, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "ONLINE FEATURE",
                            style = MaterialTheme.typography.labelSmall,
                            color = RadiantGold,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
                Text(title, style = MaterialTheme.typography.headlineMedium, color = Color.White, textAlign = TextAlign.Center)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = onLinkGoogle,
                    enabled = !isLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.horizontalGradient(listOf(RoyalPurple, ElectricCoral)))
                        .testTag("guest_gate_google_button")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, null, tint = RadiantGold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Sign In with Google", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (showGiftPreview) {
            var selectedCat by remember { mutableStateOf("All") }
            var previewQty by remember { mutableIntStateOf(1) }
            val filtered = remember(selectedCat) {
                if (selectedCat == "All") PARTY_GIFTS else PARTY_GIFTS.filter { it.category == selectedCat }
            }
            Surface(
                color = VelvetSurface,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, GlassBorder, RoundedCornerShape(22.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("All ${PARTY_GIFTS.size} Gifts (4K/8K Preview)", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Text(
                        "Pick combo qty & tap any gift to fire its FX burst!",
                        style = MaterialTheme.typography.labelMedium,
                        color = VioletGlow
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        GIFT_COMBO_QTYS.forEach { q ->
                            val active = previewQty == q
                            Surface(
                                color = if (active) RadiantGold else RaisedCard,
                                shape = CircleShape,
                                modifier = Modifier
                                    .border(1.dp, if (active) Color.White else GlassBorder, CircleShape)
                                    .clickable { previewQty = q }
                            ) {
                                Text(
                                    "x$q",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) ObsidianNight else Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GIFT_CATEGORIES.forEach { cat ->
                            val active = selectedCat == cat
                            Surface(
                                color = if (active) RoyalPurple else RaisedCard,
                                shape = CircleShape,
                                modifier = Modifier
                                    .border(1.dp, if (active) ElectricViolet else GlassBorder, CircleShape)
                                    .clickable { selectedCat = cat }
                            ) {
                                Text(
                                    cat,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        filtered.chunked(3).forEach { rowGifts ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowGifts.forEach { gift ->
                                    val primary = Color(gift.accentHex)
                                    Surface(
                                        color = RaisedCard,
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .border(1.dp, primary.copy(0.6f), RoundedCornerShape(16.dp))
                                            .clickable { onTriggerGift(gift, previewQty) }
                                            .testTag("guest_preview_gift_${gift.id}")
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.padding(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Text(gift.tierLabel, style = MaterialTheme.typography.labelSmall, color = RadiantGold, fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                            Text(gift.emoji, fontSize = 26.sp)
                                            Text(gift.name, style = MaterialTheme.typography.labelSmall, color = Color.White, maxLines = 1)
                                            Text("${formatCompactNumber(gift.costCoins)} M", style = MaterialTheme.typography.labelSmall, color = RadiantGold, fontSize = 10.sp)
                                        }
                                    }
                                }
                                repeat(3 - rowGifts.size) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
