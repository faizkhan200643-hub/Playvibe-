package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GameType
import com.example.data.PartyRoom
import com.example.data.UserProfile
import com.example.data.computeVipTier
import com.example.ui.components.AmbientStageParticles
import com.example.ui.components.CharmBadgePill
import com.example.ui.components.CoinChip
import com.example.ui.components.EqualizerBars
import com.example.ui.components.GemChip
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.ProfileTagPill
import com.example.ui.components.SectionHeader
import com.example.ui.components.VipBadgePill
import com.example.ui.components.VipNicknameText
import com.example.ui.theme.ElectricCoral
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.LiveEmerald
import com.example.ui.theme.MidnightPlum
import com.example.ui.theme.NeonAqua
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.PartyLavender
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
fun PlayHubScreen(
    profile: UserProfile,
    liveRooms: List<PartyRoom>,
    onClaimDaily: () -> Unit,
    onLaunchGame: (GameType) -> Unit,
    onOpenRooms: () -> Unit,
    onJoinRoom: (String) -> Unit,
    onOpenProfile: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenFamily: () -> Unit,
    onOpenChat: () -> Unit,
    onOpenShop: () -> Unit = {}
) {
    val todayUtc = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date())
    }
    val claimedToday = profile.lastClaimDay == todayUtc
    val xpInLevel = (profile.xp % 200L).toFloat() / 200f
    val vipTier = computeVipTier(profile.vipPoints)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1A0B3B), ObsidianNight, Color(0xFF040308))
                )
            ),
        contentPadding = PaddingValues(top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header bar with avatar, VIP badge, XP bar, and clickable M Coins wallet chip
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onOpenProfile() }
                        .padding(end = 8.dp, top = 4.dp, bottom = 4.dp)
                        .testTag("hub_profile_button")
                ) {
                    PlayerAvatar(
                        avatarStyle = profile.avatarStyle.toInt(),
                        frameStyle = profile.frameStyle.toInt(),
                        size = 46.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            VipNicknameText(
                                text = profile.displayName,
                                vipLevel = vipTier.level,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            VipBadgePill(vipTier.level)
                            if (profile.activeTag.isNotBlank()) {
                                ProfileTagPill(profile.activeTag)
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "LV.${profile.level}",
                                style = MaterialTheme.typography.labelSmall,
                                color = RadiantGold,
                                fontWeight = FontWeight.Bold
                            )
                            LinearProgressIndicator(
                                progress = { xpInLevel },
                                color = ElectricViolet,
                                trackColor = RaisedCard,
                                modifier = Modifier
                                    .width(46.dp)
                                    .height(5.dp)
                                    .clip(CircleShape)
                            )
                            CharmBadgePill(profile.charm)
                        }
                    }
                }
                CoinChip(
                    coins = profile.coins,
                    onClick = onOpenWallet,
                    modifier = Modifier.testTag("hub_wallet_chip")
                )
                Spacer(modifier = Modifier.width(6.dp))
                GemChip(profile.gems)
            }
        }

        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(178.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .border(
                        1.5.dp,
                        Brush.linearGradient(listOf(RoyalPurple, ElectricCoral, RadiantGold.copy(0.75f))),
                        RoundedCornerShape(26.dp)
                    )
                    .clickable { onLaunchGame(GameType.WHO_IS_SPY) }
                    .testTag("hero_party_banner")
            ) {
                Image(
                    painter = painterResource(R.drawable.img_hero_party),
                    contentDescription = "Featured party night banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(ObsidianNight.copy(alpha = 0.92f), Color(0xFF280D56).copy(alpha = 0.45f))
                            )
                        )
                )
                AmbientStageParticles(modifier = Modifier.fillMaxSize())
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(20.dp)
                        .fillMaxWidth(0.78f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = RoyalPurple.copy(alpha = 0.35f),
                        shape = CircleShape,
                        modifier = Modifier.border(1.dp, VioletGlow.copy(0.75f), CircleShape)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, null, tint = RadiantGold, modifier = Modifier.size(13.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "VIP 1–99,999 • CHARM 1–99,999",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    Text(
                        text = "PlayVibe Arena",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Voice stages, Family battles & M Coins rewards.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }

        // Quick Shortcut Row (Shop • Top-Up • Family • Friends)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickActionCard(
                    icon = Icons.Rounded.Storefront,
                    title = "Shop",
                    subtitle = "CP • Tags",
                    accent = ElectricCoral,
                    onClick = onOpenShop,
                    modifier = Modifier.weight(1f).testTag("hub_quick_shop")
                )
                QuickActionCard(
                    icon = Icons.Rounded.AccountBalanceWallet,
                    title = "Top-Up",
                    subtitle = "₹50L Demo",
                    accent = RadiantGold,
                    onClick = onOpenWallet,
                    modifier = Modifier.weight(1f).testTag("hub_quick_wallet")
                )
                QuickActionCard(
                    icon = Icons.Rounded.Groups,
                    title = "Family",
                    subtitle = if (profile.familyName.isNotBlank()) profile.familyName else "Gacha",
                    accent = ElectricViolet,
                    onClick = onOpenFamily,
                    modifier = Modifier.weight(1f).testTag("hub_quick_family")
                )
                QuickActionCard(
                    icon = Icons.Rounded.ChatBubbleOutline,
                    title = "Friends",
                    subtitle = "DM Chat",
                    accent = NeonAqua,
                    onClick = onOpenChat,
                    modifier = Modifier.weight(1f).testTag("hub_quick_chat")
                )
            }
        }

        // Daily Bonus Strip
        item {
            Surface(
                color = VelvetSurface,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .border(
                        1.dp,
                        if (claimedToday) GlassBorder else RadiantGold.copy(alpha = 0.6f),
                        RoundedCornerShape(22.dp)
                    )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(RadiantGold.copy(alpha = 0.16f))
                    ) {
                        Icon(
                            imageVector = if (claimedToday) Icons.Rounded.CheckCircle else Icons.Rounded.CardGiftcard,
                            contentDescription = "Daily Bonus",
                            tint = if (claimedToday) LiveEmerald else RadiantGold,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (claimedToday) "Login Streak Day ${profile.dailyStreak}" else "7-Day Login Rewards",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Text(
                            text = if (claimedToday) "Up to +3,000 M Coins on Day 7 MEGA!" else "+200 M to +3,000 M & VIP 1–99,999 Pts",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = onClaimDaily,
                        enabled = !claimedToday,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RadiantGold,
                            contentColor = ObsidianNight,
                            disabledContainerColor = RaisedCard,
                            disabledContentColor = LiveEmerald
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("claim_daily_bonus_button")
                    ) {
                        Text(
                            text = if (claimedToday) "Claimed" else "Claim",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // Featured Live Party Rooms Strip
        item {
            SectionHeader(
                title = "Live Voice Rooms",
                subtitle = if (liveRooms.isEmpty()) "Start the first purple stage!" else "${liveRooms.size} active right now",
                trailing = {
                    Surface(
                        color = RoyalPurple.copy(alpha = 0.25f),
                        shape = CircleShape,
                        modifier = Modifier
                            .border(1.dp, ElectricViolet.copy(0.55f), CircleShape)
                            .clickable { onOpenRooms() }
                            .testTag("hub_see_all_rooms_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Rounded.Mic, null, tint = VioletGlow, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (liveRooms.isEmpty()) "Host" else "See All",
                                style = MaterialTheme.typography.labelLarge,
                                color = VioletGlow
                            )
                        }
                    }
                }
            )
            Spacer(modifier = Modifier.height(10.dp))
            if (liveRooms.isNotEmpty()) {
                val room = liveRooms.first()
                Surface(
                    color = VelvetSurface,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .border(1.dp, LiveEmerald.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                        .clickable { onJoinRoom(room.id) }
                        .testTag("hub_featured_room_card")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PlayerAvatar(avatarStyle = 1, frameStyle = 2, size = 44.dp, speaking = true)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                EqualizerBars(LiveEmerald)
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = room.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                            Text(
                                text = "Host: ${room.hostName} • ${room.activeTopic}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                        Surface(
                            color = Color.Transparent,
                            shape = CircleShape,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Brush.horizontalGradient(listOf(RoyalPurple, ElectricCoral)))
                        ) {
                            Text(
                                "Join",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        // Party Mini-Games Grid
        item {
            SectionHeader(
                title = "Mini Party Games",
                subtitle = "Play instantly, earn M Coins & VIP points"
            )
            Spacer(modifier = Modifier.height(12.dp))
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GameArtCard(
                        gameType = GameType.WHO_IS_SPY,
                        imageRes = R.drawable.img_game_spy,
                        accent = ElectricViolet,
                        badge = "HOT",
                        onClick = { onLaunchGame(GameType.WHO_IS_SPY) },
                        modifier = Modifier.weight(1f).testTag("game_card_spy")
                    )
                    GameArtCard(
                        gameType = GameType.DRAW_GUESS,
                        imageRes = R.drawable.img_game_draw,
                        accent = ElectricCoral,
                        badge = "SKETCH",
                        onClick = { onLaunchGame(GameType.DRAW_GUESS) },
                        modifier = Modifier.weight(1f).testTag("game_card_draw")
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GameArtCard(
                        gameType = GameType.DICE_CLASH,
                        imageRes = R.drawable.img_game_dice,
                        accent = RadiantGold,
                        badge = "2X",
                        onClick = { onLaunchGame(GameType.DICE_CLASH) },
                        modifier = Modifier.weight(1f).testTag("game_card_dice")
                    )
                    TriviaGameCard(
                        onClick = { onLaunchGame(GameType.TRIVIA_BLITZ) },
                        modifier = Modifier.weight(1f).testTag("game_card_trivia")
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = VelvetSurface,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f))
            ) {
                Icon(icon, title, tint = accent, modifier = Modifier.size(20.dp))
            }
            Text(title, style = MaterialTheme.typography.labelLarge, color = Color.White, maxLines = 1)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = accent, maxLines = 1)
        }
    }
}

@Composable
private fun GameArtCard(
    gameType: GameType,
    imageRes: Int,
    accent: Color,
    badge: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = VelvetSurface,
        shape = RoundedCornerShape(22.dp),
        modifier = modifier
            .height(216.dp)
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(122.dp)
            ) {
                Image(
                    painter = painterResource(imageRes),
                    contentDescription = gameType.label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, MidnightPlum.copy(0.55f))))
                )
                Surface(
                    color = ObsidianNight.copy(alpha = 0.85f),
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .border(1.dp, accent.copy(0.75f), CircleShape)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = gameType.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 1
                    )
                    Text(
                        text = "+${gameType.rewardCoins} M Coins",
                        style = MaterialTheme.typography.labelMedium,
                        color = RadiantGold
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(RoyalPurple, accent)))
                    ) {
                        Icon(Icons.Rounded.PlayArrow, "Play ${gameType.label}", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun TriviaGameCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = VelvetSurface,
        shape = RoundedCornerShape(22.dp),
        modifier = modifier
            .height(216.dp)
            .border(1.dp, VioletGlow.copy(alpha = 0.5f), RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
    ) {
        Column {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(122.dp)
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF2B1059), Color(0xFF6B21A8), ElectricCoral)
                        )
                    )
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                ) {
                    Icon(Icons.Rounded.Bolt, null, tint = RadiantGold, modifier = Modifier.size(40.dp))
                }
                Surface(
                    color = ObsidianNight.copy(alpha = 0.85f),
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .border(1.dp, PartyLavender.copy(0.75f), CircleShape)
                ) {
                    Text(
                        text = "QUIZ",
                        style = MaterialTheme.typography.labelSmall,
                        color = PartyLavender,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = GameType.TRIVIA_BLITZ.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 1
                    )
                    Text(
                        text = "+${GameType.TRIVIA_BLITZ.rewardCoins} M Coins",
                        style = MaterialTheme.typography.labelMedium,
                        color = RadiantGold
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(RoyalPurple, ElectricCoral)))
                    ) {
                        Icon(Icons.Rounded.PlayArrow, "Play Trivia Blitz", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}
