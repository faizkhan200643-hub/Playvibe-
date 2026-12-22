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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import com.example.data.COIN_TOP_UP_PACKS
import com.example.data.CoinTopUpPack
import com.example.data.LOGIN_REWARDS_7DAY
import com.example.data.LoginRewardDay
import com.example.data.UserProfile
import com.example.data.WalletTxn
import com.example.data.computeNextVipTier
import com.example.data.computeVipTier
import com.example.data.rewardForStreakDay
import com.example.ui.components.SectionHeader
import com.example.ui.components.VipBadgePill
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun WalletScreen(
    profile: UserProfile,
    txns: List<WalletTxn>,
    onBack: () -> Unit,
    onClaimDaily: () -> Unit,
    onClaimRewardPack: (String, Long, Long) -> Unit,
    onTopUp: (CoinTopUpPack) -> Unit
) {
    BackHandler { onBack() }

    val vipTier = computeVipTier(profile.vipPoints)
    val nextVip = computeNextVipTier(profile.vipPoints)
    val vipProgress = if (nextVip == null) 1f else {
        val span = (nextVip.minPoints - vipTier.minPoints).coerceAtLeast(1L)
        ((profile.vipPoints - vipTier.minPoints).toFloat() / span.toFloat()).coerceIn(0f, 1f)
    }
    val dateFmt = remember { SimpleDateFormat("MMM d, HH:mm", Locale.US) }
    val todayUtc = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date())
    }
    val claimedToday = profile.lastClaimDay == todayUtc
    val nextDayNumber = if (claimedToday) {
        ((profile.dailyStreak - 1L).coerceAtLeast(0L) % 7L).toInt() + 1
    } else {
        (profile.dailyStreak % 7L).toInt() + 1
    }
    val nextReward = rewardForStreakDay(if (claimedToday) profile.dailyStreak.coerceAtLeast(1L) else profile.dailyStreak + 1L)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF1F0C42), ObsidianNight, Color(0xFF040308))))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("wallet_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White)
            }
            Text("M Coins & Top-Up", style = MaterialTheme.typography.titleLarge, color = Color.White, modifier = Modifier.weight(1f))
            VipBadgePill(vipTier.level, modifier = Modifier.padding(end = 12.dp))
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Luxury Metallic Wallet Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF3B1278), Color(0xFF190A36), Color(0xFF4C123F))
                            )
                        )
                        .border(
                            1.5.dp,
                            Brush.linearGradient(listOf(RadiantGold, ElectricViolet, ElectricCoral)),
                            RoundedCornerShape(28.dp)
                        )
                        .padding(22.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.MonetizationOn, null, tint = RadiantGold, modifier = Modifier.size(28.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("M COINS WALLET", style = MaterialTheme.typography.labelLarge, color = RadiantGold)
                            Spacer(Modifier.weight(1f))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Diamond, null, tint = VioletGlow, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("${formatCompactNumber(profile.gems)} Gems", style = MaterialTheme.typography.labelLarge, color = VioletGlow)
                            }
                        }

                        Text(
                            text = "${formatCompactNumber(profile.coins)} M",
                            style = MaterialTheme.typography.displayLarge,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(vipTier.title, style = MaterialTheme.typography.labelMedium, color = Color(vipTier.accentHex))
                                Text(
                                    if (nextVip != null) "${formatCompactNumber(profile.vipPoints)}/${formatCompactNumber(nextVip.minPoints)} VIP Pts" else "MAX VIP 99,999",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            LinearProgressIndicator(
                                progress = { vipProgress },
                                color = Color(vipTier.accentHex),
                                trackColor = ObsidianNight.copy(0.6f),
                                modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape)
                            )
                        }
                    }
                }
            }

            // 7-Day Login Rewards Calendar
            item {
                SectionHeader(
                    title = "7-Day Login Rewards",
                    subtitle = if (claimedToday) "Day ${profile.dailyStreak} claimed! Come back tomorrow." else "Claim ${nextReward.label} bonus (+${nextReward.coins} M)"
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LOGIN_REWARDS_7DAY.forEach { day ->
                        val isClaimed = if (claimedToday) day.day <= nextDayNumber else day.day < nextDayNumber
                        val isToday = day.day == nextDayNumber && !claimedToday
                        LoginDayTile(
                            reward = day,
                            isClaimed = isClaimed,
                            isToday = isToday,
                            onClick = { if (isToday) onClaimDaily() },
                            modifier = Modifier.testTag("login_day_${day.day}")
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = onClaimDaily,
                    enabled = !claimedToday,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RadiantGold,
                        contentColor = ObsidianNight,
                        disabledContainerColor = RaisedCard,
                        disabledContentColor = LiveEmerald
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(50.dp)
                        .testTag("wallet_daily_bonus_button")
                ) {
                    Icon(
                        imageVector = if (claimedToday) Icons.Rounded.CheckCircle else Icons.Rounded.CardGiftcard,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (claimedToday) "Today's Reward Claimed" else "Claim ${nextReward.label}: +${nextReward.coins} M & +${nextReward.vipPoints} VIP",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // M Coins Top-Up Store (Virtual Demo Packages — honest, no real charge)
            item {
                SectionHeader(
                    title = "M Coins Top-Up (₹10 to ₹50L)",
                    subtitle = "Virtual demo packs • Instant M Coins & VIP 1–99,999 XP (No real charge)"
                )
                Spacer(Modifier.height(10.dp))
                val regularPacks = COIN_TOP_UP_PACKS.dropLast(1)
                val omniPack = COIN_TOP_UP_PACKS.last()
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    regularPacks.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            pair.forEach { pack ->
                                TopUpPackCard(
                                    pack = pack,
                                    onClick = { onTopUp(pack) },
                                    modifier = Modifier.weight(1f).testTag("topup_pack_${pack.id}")
                                )
                            }
                            repeat(2 - pair.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                    GrandFiftyLakhBanner(
                        pack = omniPack,
                        onClick = { onTopUp(omniPack) },
                        modifier = Modifier.testTag("topup_pack_${omniPack.id}")
                    )
                }
            }

            // Free Bonus Chests
            item {
                SectionHeader(title = "Bonus Chests", subtitle = "Extra rewards for party players")
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MiniRewardCard("Starter Chest", 250L, 25L, ElectricViolet, {
                        onClaimRewardPack("Starter Chest Bonus", 250L, 25L)
                    }, Modifier.weight(1f).testTag("wallet_chest_250"))
                    MiniRewardCard("VIP Lucky Drop", 500L, 60L, ElectricCoral, {
                        onClaimRewardPack("VIP Lucky Drop", 500L, 60L)
                    }, Modifier.weight(1f).testTag("wallet_chest_500"))
                }
            }

            // Transaction Ledger
            item {
                SectionHeader(title = "Wallet Activity", subtitle = "Real-time M Coins ledger")
            }

            if (txns.isEmpty()) {
                item {
                    Surface(
                        color = VelvetSurface,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                    ) {
                        Text(
                            "No transactions yet. Claim a login reward or top-up pack!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            } else {
                items(txns, key = { it.id }) { txn ->
                    val credit = txn.amount >= 0L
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
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background((if (credit) LiveEmerald else DangerRed).copy(0.16f))
                            ) {
                                Icon(
                                    imageVector = if (credit) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                                    contentDescription = null,
                                    tint = if (credit) LiveEmerald else DangerRed,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(txn.title, style = MaterialTheme.typography.titleMedium, color = Color.White, maxLines = 1)
                                Text(
                                    text = txn.createdAt?.toDate()?.let { dateFmt.format(it) } ?: "Just now",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (credit) "+${formatCompactNumber(txn.amount)} M" else "${txn.amount} M",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (credit) LiveEmerald else ElectricCoral
                                )
                                Text(
                                    text = "Bal ${formatCompactNumber(txn.balanceAfter)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LoginDayTile(
    reward: LoginRewardDay,
    isClaimed: Boolean,
    isToday: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isMega = reward.day == 7
    val borderColor = when {
        isToday -> RadiantGold
        isClaimed -> LiveEmerald.copy(0.65f)
        isMega -> ElectricCoral.copy(0.75f)
        else -> GlassBorder
    }
    Surface(
        color = if (isToday) Color(0xFF2E1659) else VelvetSurface,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .width(if (isMega) 108.dp else 88.dp)
            .border(if (isToday) 2.dp else 1.dp, borderColor, RoundedCornerShape(18.dp))
            .clickable(enabled = isToday, onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = if (isMega) "DAY 7 MEGA" else "DAY ${reward.day}",
                style = MaterialTheme.typography.labelSmall,
                color = if (isToday) RadiantGold else if (isClaimed) LiveEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
            Text(
                text = if (isClaimed) "✅" else if (isMega) "🎁" else "🪙",
                fontSize = 24.sp
            )
            Text(
                text = "+${reward.coins} M",
                style = MaterialTheme.typography.labelMedium,
                color = if (isClaimed) LiveEmerald else Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "+${reward.vipPoints} VIP",
                style = MaterialTheme.typography.labelSmall,
                color = VioletGlow,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
private fun TopUpPackCard(
    pack: CoinTopUpPack,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(pack.accentHex)
    Surface(
        color = VelvetSurface,
        shape = RoundedCornerShape(22.dp),
        modifier = modifier
            .border(1.5.dp, accent.copy(0.6f), RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(color = accent.copy(0.22f), shape = CircleShape) {
                    Text(
                        pack.tag,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
                Icon(Icons.Rounded.ShoppingBag, null, tint = RadiantGold, modifier = Modifier.size(16.dp))
            }
            Text(
                text = "${formatCompactNumber(pack.coins)} M",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "+${formatCompactNumber(pack.bonusCoins)} Bonus • +${pack.gems} Gems",
                style = MaterialTheme.typography.labelSmall,
                color = LiveEmerald,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Text(
                text = "+${formatCompactNumber(pack.vipPoints)} VIP Pts",
                style = MaterialTheme.typography.labelSmall,
                color = VioletGlow
            )
            Surface(
                color = Color.Transparent,
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(Brush.horizontalGradient(listOf(RoyalPurple, accent)))
            ) {
                Text(
                    text = pack.displayPrice,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun MiniRewardCard(
    title: String,
    amount: Long,
    vipBonus: Long,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = VelvetSurface,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
            .border(1.dp, accent.copy(0.5f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(Icons.Rounded.WorkspacePremium, null, tint = accent, modifier = Modifier.size(28.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = Color.White, maxLines = 1)
            Surface(color = accent.copy(0.2f), shape = CircleShape) {
                Text("+$amount M", style = MaterialTheme.typography.labelLarge, color = RadiantGold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
            }
            Text("+$vipBonus VIP Pts", style = MaterialTheme.typography.labelSmall, color = NeonAqua)
        }
    }
}
