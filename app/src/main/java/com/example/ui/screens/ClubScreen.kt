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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.data.ClubMoment
import com.example.data.FAMILY_DAILY_TASKS
import com.example.data.Family
import com.example.data.FamilyTaskDef
import com.example.data.MomentTag
import com.example.data.PublicProfile
import com.example.data.RARE_CHESTS
import com.example.data.RareChestDef
import com.example.data.RewardOpenResult
import com.example.data.UserProfile
import com.example.ui.components.CharmBadgePill
import com.example.ui.components.FAMILY_EMBLEMS
import com.example.ui.components.FamilyEmblem
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.ProfileTagPill
import com.example.ui.components.RewardRevealDialog
import com.example.ui.components.SectionHeader
import com.example.ui.components.VipBadgePill
import com.example.ui.components.VipNicknameText
import com.example.ui.components.formatCompactNumber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import com.example.ui.theme.DangerRed
import com.example.ui.theme.ElectricCoral
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.LiveEmerald
import com.example.ui.theme.NeonAqua
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.PartyLavender
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.RaisedCard
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.VelvetSurface
import com.example.ui.theme.VioletGlow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClubScreen(
    currentUserId: String,
    profile: UserProfile,
    moments: List<ClubMoment>,
    families: List<Family>,
    leaderboard: List<PublicProfile>,
    initialTab: Int = 0,
    initialTabNonce: Int = 0,
    onPostMoment: (String, MomentTag, () -> Unit) -> Unit,
    onToggleLike: (ClubMoment) -> Unit,
    onDeleteMoment: (String) -> Unit,
    onCreateFamily: (String, String, Long, () -> Unit) -> Unit,
    onJoinFamily: (Family) -> Unit,
    onLeaveFamily: (Family) -> Unit,
    onDonateFamily: (Family, Long) -> Unit,
    onPlayGacha: (Family?, Int) -> Unit = { _, _ -> },
    onClaimFamilyTask: (Family?, FamilyTaskDef) -> Unit = { _, _ -> },
    onOpenChest: (Family?, RareChestDef) -> Unit = { _, _ -> },
    rewardResults: List<RewardOpenResult> = emptyList(),
    onDismissRewards: () -> Unit = {}
) {
    var tab by remember { mutableIntStateOf(initialTab) } // 0 = Moments, 1 = Families, 2 = Ranks
    var showCompose by remember { mutableStateOf(false) }
    var showCreateFamily by remember { mutableStateOf(false) }
    val todayUtc = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date())
    }

    LaunchedEffect(initialTabNonce) {
        if (initialTabNonce > 0) tab = initialTab
    }

    val myFamily = remember(families, profile.familyId) {
        families.firstOrNull { it.id == profile.familyId && profile.familyId.isNotBlank() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1A0B3B), ObsidianNight, Color(0xFF040308))
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 14.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = "Club & Rankings",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White
                    )
                    Text(
                        text = "Moments, Family battles & global legends",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(VelvetSurface)
                            .padding(4.dp)
                    ) {
                        SegmentPill(
                            label = "Moments",
                            selected = tab == 0,
                            onClick = { tab = 0 },
                            modifier = Modifier.weight(1f).testTag("club_tab_moments")
                        )
                        SegmentPill(
                            label = "Families",
                            selected = tab == 1,
                            onClick = { tab = 1 },
                            modifier = Modifier.weight(1f).testTag("club_tab_families")
                        )
                        SegmentPill(
                            label = "Ranks",
                            selected = tab == 2,
                            onClick = { tab = 2 },
                            modifier = Modifier.weight(1f).testTag("club_tab_leaderboard")
                        )
                    }
                }
            }

            when (tab) {
                0 -> {
                    if (moments.isEmpty()) {
                        item {
                            Surface(
                                color = VelvetSurface,
                                shape = RoundedCornerShape(22.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                                    .border(1.dp, GlassBorder, RoundedCornerShape(22.dp))
                            ) {
                                Column(
                                    modifier = Modifier.padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("✨", fontSize = 36.sp)
                                    Spacer(Modifier.height(8.dp))
                                    Text("No moments yet", style = MaterialTheme.typography.titleLarge, color = Color.White)
                                    Text(
                                        "Drop your first vibe or celebrate a 4K gift!",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else {
                        items(moments, key = { it.id }) { moment ->
                            MomentCard(
                                moment = moment,
                                currentUserId = currentUserId,
                                onLike = { onToggleLike(moment) },
                                onDelete = { onDeleteMoment(moment.id) },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }

                1 -> {
                    if (myFamily != null) {
                        item {
                            MyFamilyCard(
                                family = myFamily,
                                canAfford50 = profile.coins >= 50L,
                                canAfford200 = profile.coins >= 200L,
                                onDonate50 = { onDonateFamily(myFamily, 50L) },
                                onDonate200 = { onDonateFamily(myFamily, 200L) },
                                onLeave = { onLeaveFamily(myFamily) },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    } else {
                        item {
                            Surface(
                                color = VelvetSurface,
                                shape = RoundedCornerShape(24.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .border(
                                        1.dp,
                                        Brush.linearGradient(listOf(RoyalPurple, ElectricCoral)),
                                        RoundedCornerShape(24.dp)
                                    )
                            ) {
                                Row(
                                    modifier = Modifier.padding(18.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(RoyalPurple.copy(0.25f))
                                    ) {
                                        Icon(Icons.Rounded.Shield, null, tint = VioletGlow, modifier = Modifier.size(28.dp))
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Join or Lead a Family", style = MaterialTheme.typography.titleMedium, color = Color.White)
                                        Text(
                                            "Earn Glory Points together & unlock Clan Warrior badge.",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Button(
                                        onClick = { showCreateFamily = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.height(48.dp).testTag("open_create_family_button")
                                    ) {
                                        Text("Create")
                                    }
                                }
                            }
                        }
                    }

                    item {
                        FamilyGachaCard(
                            coins = profile.coins,
                            onPull1 = { onPlayGacha(myFamily, 1) },
                            onPull5 = { onPlayGacha(myFamily, 5) },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }

                    item {
                        FamilyTasksCard(
                            claimedRewards = profile.claimedRewards,
                            todayUtc = todayUtc,
                            onClaimTask = { task -> onClaimFamilyTask(myFamily, task) },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }

                    item {
                        RareChestsCard(
                            coins = profile.coins,
                            onOpenChest = { chest -> onOpenChest(myFamily, chest) },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }

                    item {
                        SectionHeader(title = "Family Rankings", subtitle = "Top clans by Glory Points")
                    }

                    if (families.isEmpty()) {
                        item {
                            Surface(
                                color = VelvetSurface,
                                shape = RoundedCornerShape(22.dp),
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(Icons.Rounded.Groups, null, tint = VioletGlow, modifier = Modifier.size(40.dp))
                                    Spacer(Modifier.height(8.dp))
                                    Text("No Families yet", style = MaterialTheme.typography.titleLarge, color = Color.White)
                                    Text(
                                        "Be the first founder and claim #1!",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        item {
                            FamilyPodiumBanner(
                                topThree = families.take(3),
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                        itemsIndexed(families, key = { _, f -> f.id }) { idx, family ->
                            FamilyRankRow(
                                rank = idx + 1,
                                family = family,
                                isMyFamily = family.id == profile.familyId,
                                canJoin = profile.familyId.isBlank(),
                                onJoin = { onJoinFamily(family) },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }

                else -> {
                    if (leaderboard.isEmpty()) {
                        item {
                            Surface(
                                color = VelvetSurface,
                                shape = RoundedCornerShape(22.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(Icons.Rounded.EmojiEvents, null, tint = RadiantGold, modifier = Modifier.size(40.dp))
                                    Spacer(Modifier.height(8.dp))
                                    Text("Play a game to claim #1!", style = MaterialTheme.typography.titleLarge, color = Color.White)
                                }
                            }
                        }
                    } else {
                        item {
                            PodiumBanner(
                                topThree = leaderboard.take(3),
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                        itemsIndexed(leaderboard, key = { _, p -> p.userId }) { idx, player ->
                            LeaderboardRow(
                                rank = idx + 1,
                                player = player,
                                isMe = player.userId == currentUserId,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }
            }
        }

        if (tab == 0) {
            ExtendedFloatingActionButton(
                onClick = { showCompose = true },
                containerColor = RoyalPurple,
                contentColor = Color.White,
                icon = { Icon(Icons.Rounded.Add, "Post Moment") },
                text = { Text("Post", fontWeight = FontWeight.Bold) },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 18.dp, bottom = 96.dp)
                    .testTag("post_moment_fab")
            )
        } else if (tab == 1 && myFamily == null) {
            ExtendedFloatingActionButton(
                onClick = { showCreateFamily = true },
                containerColor = ElectricCoral,
                contentColor = Color.White,
                icon = { Icon(Icons.Rounded.Shield, "Create Family") },
                text = { Text("New Family", fontWeight = FontWeight.Bold) },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 18.dp, bottom = 96.dp)
                    .testTag("create_family_fab")
            )
        }
    }

    if (showCompose) {
        var content by remember { mutableStateOf("") }
        var tag by remember { mutableStateOf(MomentTag.VIBE) }
        ModalBottomSheet(
            onDismissRequest = { showCompose = false },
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
                Text("Share a Moment", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                OutlinedTextField(
                    value = content,
                    onValueChange = { if (it.length <= 280) content = it },
                    label = { Text("What's your vibe?") },
                    placeholder = { Text("Just dropped a Void Dragon in Voice Room!") },
                    minLines = 3,
                    maxLines = 5,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricViolet,
                        unfocusedBorderColor = GlassBorder,
                        focusedContainerColor = RaisedCard,
                        unfocusedContainerColor = RaisedCard
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("moment_content_input")
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MomentTag.entries.forEach { t ->
                        FilterChip(
                            selected = tag == t,
                            onClick = { tag = t },
                            label = { Text(t.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalPurple,
                                selectedLabelColor = Color.White,
                                containerColor = RaisedCard
                            )
                        )
                    }
                }
                Button(
                    onClick = {
                        if (content.trim().isNotEmpty()) {
                            onPostMoment(content, tag) { showCompose = false }
                        }
                    },
                    enabled = content.trim().isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.horizontalGradient(listOf(RoyalPurple, ElectricCoral)))
                        .testTag("submit_moment_button")
                ) {
                    Text("Post to Club", style = MaterialTheme.typography.titleMedium, color = Color.White)
                }
            }
        }
    }

    if (showCreateFamily) {
        var famName by remember { mutableStateOf("") }
        var famMotto by remember { mutableStateOf("Rise together, dominate the stage!") }
        var emblem by remember { mutableLongStateOf(0L) }
        ModalBottomSheet(
            onDismissRequest = { showCreateFamily = false },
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
                Text("Create Your Family", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                OutlinedTextField(
                    value = famName,
                    onValueChange = { if (it.length <= 36) famName = it },
                    label = { Text("Family Name") },
                    placeholder = { Text("Purple Legends") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricViolet,
                        unfocusedBorderColor = GlassBorder,
                        focusedContainerColor = RaisedCard,
                        unfocusedContainerColor = RaisedCard
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("family_name_input")
                )
                OutlinedTextField(
                    value = famMotto,
                    onValueChange = { if (it.length <= 100) famMotto = it },
                    label = { Text("Motto") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricViolet,
                        unfocusedBorderColor = GlassBorder,
                        focusedContainerColor = RaisedCard,
                        unfocusedContainerColor = RaisedCard
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("family_motto_input")
                )
                Text("Family Emblem", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FAMILY_EMBLEMS.forEachIndexed { idx, preset ->
                        val selected = emblem.toInt() == idx
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .border(
                                    width = if (selected) 2.dp else 0.dp,
                                    color = if (selected) RadiantGold else Color.Transparent,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { emblem = idx.toLong() }
                                .padding(6.dp)
                                .testTag("select_emblem_$idx")
                        ) {
                            FamilyEmblem(emblemStyle = idx, size = 48.dp)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                preset.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) RadiantGold else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Button(
                    onClick = {
                        if (famName.trim().length >= 2) {
                            onCreateFamily(famName.trim(), famMotto.trim(), emblem) { showCreateFamily = false }
                        }
                    },
                    enabled = famName.trim().length >= 2,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.horizontalGradient(listOf(RoyalPurple, ElectricCoral)))
                        .testTag("submit_create_family_button")
                ) {
                    Text("Launch Family", style = MaterialTheme.typography.titleMedium, color = Color.White)
                }
            }
        }
    }

    if (rewardResults.isNotEmpty()) {
        RewardRevealDialog(
            results = rewardResults,
            onDismiss = onDismissRewards
        )
    }
}

@Composable
private fun FamilyGachaCard(
    coins: Long,
    onPull1: () -> Unit,
    onPull5: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.Transparent,
        shape = RoundedCornerShape(24.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF2B0E57), Color(0xFF140729), Color(0xFF42104F))
                )
            )
            .border(
                1.5.dp,
                Brush.linearGradient(listOf(ElectricViolet, RadiantGold, ElectricCoral)),
                RoundedCornerShape(24.dp)
            )
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(RadiantGold.copy(0.2f))
                        .border(1.dp, RadiantGold.copy(0.7f), RoundedCornerShape(14.dp))
                ) {
                    Text("🎰", fontSize = 24.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("FAMILY GACHA", style = MaterialTheme.typography.titleMedium, color = RadiantGold, fontWeight = FontWeight.ExtraBold)
                    Text(
                        "Win Cosmos Jackpot (25K M + 30K Charm + 5K Glory!)",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(0.85f)
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onPull1,
                    enabled = coins >= 100L,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("family_gacha_1x")
                ) {
                    Text("1x Pull • 100 M", fontWeight = FontWeight.Bold, maxLines = 1)
                }
                Button(
                    onClick = onPull5,
                    enabled = coins >= 450L,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.horizontalGradient(
                                if (coins >= 450L) listOf(ElectricCoral, RadiantGold) else listOf(RaisedCard, RaisedCard)
                            )
                        )
                        .testTag("family_gacha_5x")
                ) {
                    Text(
                        "5x • 450 M",
                        color = if (coins >= 450L) ObsidianNight else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun FamilyTasksCard(
    claimedRewards: List<String>,
    todayUtc: String,
    onClaimTask: (FamilyTaskDef) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = VelvetSurface,
        shape = RoundedCornerShape(22.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, ElectricViolet.copy(0.5f), RoundedCornerShape(22.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("📋", fontSize = 20.sp)
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Daily Family Tasks", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.ExtraBold)
                    Text("Claim daily coins, VIP, Charm & Glory boosts", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            FAMILY_DAILY_TASKS.forEach { task ->
                val done = claimedRewards.contains("${task.id}_$todayUtc")
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(ObsidianNight.copy(0.55f))
                        .border(1.dp, if (done) LiveEmerald.copy(0.45f) else GlassBorder, RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Text(task.emoji, fontSize = 22.sp)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(task.title, style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
                        Text(
                            "+${task.coins} M • +${task.charm} Charm • +${task.glory} Glory",
                            style = MaterialTheme.typography.labelSmall,
                            color = RadiantGold,
                            fontSize = 10.sp
                        )
                    }
                    Button(
                        onClick = { onClaimTask(task) },
                        enabled = !done,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LiveEmerald,
                            contentColor = ObsidianNight,
                            disabledContainerColor = RaisedCard,
                            disabledContentColor = LiveEmerald
                        ),
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.height(48.dp).testTag("claim_task_${task.id}")
                    ) {
                        Text(if (done) "Done" else "Claim", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun RareChestsCard(
    coins: Long,
    onOpenChest: (RareChestDef) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = VelvetSurface,
        shape = RoundedCornerShape(22.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, RadiantGold.copy(0.5f), RoundedCornerShape(22.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🧰", fontSize = 20.sp)
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Rare Treasure Chests", style = MaterialTheme.typography.titleMedium, color = RadiantGold, fontWeight = FontWeight.ExtraBold)
                    Text("Burst coins, Gems, VIP Pts, Charm & Family Glory", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            RARE_CHESTS.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    pair.forEach { chest ->
                        val acc = Color(chest.accentHex)
                        val canAfford = coins >= chest.costCoins
                        Surface(
                            color = ObsidianNight.copy(0.65f),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .border(1.2.dp, acc.copy(if (canAfford) 0.8f else 0.35f), RoundedCornerShape(16.dp))
                                .clickable(enabled = canAfford) { onOpenChest(chest) }
                                .testTag("open_chest_${chest.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Surface(color = acc.copy(0.2f), shape = CircleShape) {
                                    Text(
                                        chest.rarity,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = acc,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                                Text(chest.emoji, fontSize = 28.sp)
                                Text(chest.name, style = MaterialTheme.typography.labelLarge, color = Color.White, maxLines = 1)
                                Text(
                                    "Up to ${formatCompactNumber(chest.maxCoins)} M",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LiveEmerald,
                                    fontSize = 10.sp
                                )
                                Surface(
                                    color = if (canAfford) acc.copy(0.26f) else RaisedCard,
                                    shape = CircleShape,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "${formatCompactNumber(chest.costCoins)} M",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (canAfford) RadiantGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.ExtraBold,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MyFamilyCard(
    family: Family,
    canAfford50: Boolean,
    canAfford200: Boolean,
    onDonate50: () -> Unit,
    onDonate200: () -> Unit,
    onLeave: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.Transparent,
        shape = RoundedCornerShape(26.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF3B1278), Color(0xFF190A36), Color(0xFF4C123F))
                )
            )
            .border(
                1.5.dp,
                Brush.linearGradient(listOf(RadiantGold, ElectricViolet, ElectricCoral)),
                RoundedCornerShape(26.dp)
            )
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                FamilyEmblem(emblemStyle = family.emblemStyle.toInt(), size = 56.dp)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("MY FAMILY", style = MaterialTheme.typography.labelSmall, color = RadiantGold, fontWeight = FontWeight.ExtraBold)
                    Text(family.name, style = MaterialTheme.typography.titleLarge, color = Color.White, maxLines = 1)
                    Text(
                        family.motto.ifBlank { "PlayVibe Clan" },
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(0.75f),
                        maxLines = 1
                    )
                }
                IconButton(onClick = onLeave, modifier = Modifier.testTag("leave_family_button")) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, "Leave family", tint = DangerRed)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(color = ObsidianNight.copy(0.6f), shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${family.gloryPoints}", style = MaterialTheme.typography.titleLarge, color = RadiantGold)
                        Text("Glory Points", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Surface(color = ObsidianNight.copy(0.6f), shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${family.memberCount}", style = MaterialTheme.typography.titleLarge, color = VioletGlow)
                        Text("Members", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onDonate50,
                    enabled = canAfford50,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("donate_family_50")
                ) {
                    Icon(Icons.Rounded.VolunteerActivism, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Donate 50 M")
                }
                OutlinedButton(
                    onClick = onDonate200,
                    enabled = canAfford200,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("donate_family_200")
                ) {
                    Text("Donate 200 M", color = if (canAfford200) RadiantGold else MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun FamilyPodiumBanner(topThree: List<Family>, modifier: Modifier = Modifier) {
    Surface(
        color = VelvetSurface,
        shape = RoundedCornerShape(24.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, RadiantGold.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp, horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            topThree.getOrNull(1)?.let { FamilyPodiumSpot(it, 2, Color(0xFFC0C7D6), 48.dp) }
            topThree.getOrNull(0)?.let { FamilyPodiumSpot(it, 1, RadiantGold, 60.dp) }
            topThree.getOrNull(2)?.let { FamilyPodiumSpot(it, 3, Color(0xFFCD7F32), 44.dp) }
        }
    }
}

@Composable
private fun FamilyPodiumSpot(family: Family, rank: Int, color: Color, sizeDp: androidx.compose.ui.unit.Dp) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(98.dp)) {
        Text(when (rank) { 1 -> "👑"; 2 -> "🥈"; else -> "🥉" }, fontSize = 20.sp)
        FamilyEmblem(emblemStyle = family.emblemStyle.toInt(), size = sizeDp)
        Spacer(Modifier.height(6.dp))
        Text(family.name, style = MaterialTheme.typography.labelLarge, color = Color.White, maxLines = 1)
        Text("${family.gloryPoints} Glory", style = MaterialTheme.typography.labelSmall, color = color)
    }
}

@Composable
private fun FamilyRankRow(
    rank: Int,
    family: Family,
    isMyFamily: Boolean,
    canJoin: Boolean,
    onJoin: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (isMyFamily) RoyalPurple.copy(alpha = 0.22f) else VelvetSurface,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, if (isMyFamily) ElectricViolet else GlassBorder, RoundedCornerShape(18.dp))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Text(
                text = "#$rank",
                style = MaterialTheme.typography.titleMedium,
                color = if (rank <= 3) RadiantGold else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(34.dp)
            )
            FamilyEmblem(emblemStyle = family.emblemStyle.toInt(), size = 44.dp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(family.name, style = MaterialTheme.typography.titleMedium, color = Color.White, maxLines = 1)
                Text(
                    "${family.memberCount} members • ${family.gloryPoints} Glory",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (isMyFamily) {
                Surface(color = LiveEmerald.copy(0.2f), shape = CircleShape) {
                    Text(
                        "Joined",
                        style = MaterialTheme.typography.labelSmall,
                        color = LiveEmerald,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            } else if (canJoin) {
                Button(
                    onClick = onJoin,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier.height(48.dp).testTag("join_family_${family.id}")
                ) {
                    Text("Join")
                }
            }
        }
    }
}

@Composable
private fun SegmentPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (selected) Brush.horizontalGradient(listOf(RoyalPurple, ElectricCoral))
                else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
            )
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun MomentCard(
    moment: ClubMoment,
    currentUserId: String,
    onLike: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val liked = moment.likedByUids.contains(currentUserId)
    val isMine = moment.authorId == currentUserId
    val tagColor = when (MomentTag.fromRaw(moment.tag)) {
        MomentTag.PARTY -> ElectricCoral
        MomentTag.WIN -> RadiantGold
        MomentTag.LFG -> NeonAqua
        MomentTag.VIBE -> VioletGlow
    }
    Surface(
        color = VelvetSurface,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PlayerAvatar(avatarStyle = moment.avatarStyle.toInt(), size = 40.dp)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(moment.authorName, style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Surface(
                        color = tagColor.copy(alpha = 0.16f),
                        shape = CircleShape
                    ) {
                        Text(
                            MomentTag.fromRaw(moment.tag).label,
                            style = MaterialTheme.typography.labelSmall,
                            color = tagColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                if (isMine) {
                    IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_moment_${moment.id}")) {
                        Icon(Icons.Rounded.Delete, "Delete moment", tint = DangerRed, modifier = Modifier.size(18.dp))
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = moment.content,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onLike)
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                        .testTag("like_moment_${moment.id}")
                ) {
                    Icon(
                        imageVector = if (liked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Like moment",
                        tint = if (liked) ElectricCoral else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "${moment.likesCount}",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (liked) ElectricCoral else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun PodiumBanner(topThree: List<PublicProfile>, modifier: Modifier = Modifier) {
    Surface(
        color = VelvetSurface,
        shape = RoundedCornerShape(24.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, RadiantGold.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp, horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            topThree.getOrNull(1)?.let { PodiumSpot(it, 2, Color(0xFFC0C7D6), 54.dp) }
            topThree.getOrNull(0)?.let { PodiumSpot(it, 1, RadiantGold, 68.dp) }
            topThree.getOrNull(2)?.let { PodiumSpot(it, 3, Color(0xFFCD7F32), 50.dp) }
        }
    }
}

@Composable
private fun PodiumSpot(player: PublicProfile, rank: Int, color: Color, sizeDp: androidx.compose.ui.unit.Dp) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(96.dp)) {
        Text(
            text = when (rank) { 1 -> "👑"; 2 -> "🥈"; else -> "🥉" },
            fontSize = 20.sp
        )
        PlayerAvatar(
            avatarStyle = player.avatarStyle.toInt(),
            frameStyle = if (rank == 1) 3 else 2,
            size = sizeDp
        )
        Spacer(Modifier.height(6.dp))
        VipNicknameText(
            text = player.displayName,
            vipLevel = player.vipLevel.toInt(),
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1
        )
        Spacer(Modifier.height(3.dp))
        CharmBadgePill(charm = player.charm)
        Text("${player.xp} XP", style = MaterialTheme.typography.labelSmall, color = color)
    }
}

@Composable
private fun LeaderboardRow(rank: Int, player: PublicProfile, isMe: Boolean, modifier: Modifier = Modifier) {
    Surface(
        color = if (isMe) RoyalPurple.copy(alpha = 0.22f) else VelvetSurface,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, if (isMe) ElectricViolet else GlassBorder, RoundedCornerShape(18.dp))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Text(
                text = "#$rank",
                style = MaterialTheme.typography.titleMedium,
                color = if (rank <= 3) RadiantGold else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(34.dp)
            )
            PlayerAvatar(
                avatarStyle = player.avatarStyle.toInt(),
                frameStyle = player.frameStyle.toInt(),
                size = 42.dp
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    VipNicknameText(
                        text = if (isMe) "${player.displayName} (You)" else player.displayName,
                        vipLevel = player.vipLevel.toInt(),
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    VipBadgePill(player.vipLevel.toInt())
                    if (player.activeTag.isNotBlank()) {
                        ProfileTagPill(player.activeTag)
                    }
                }
                Spacer(Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CharmBadgePill(charm = player.charm)
                    Text(
                        text = "LV.${if (player.level >= 100_000L) formatCompactNumber(player.level) else player.level.toString()} • ${player.wins} wins" +
                            (if (player.familyName.isNotBlank()) " • ${player.familyName}" else ""),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
            Text(
                text = "${player.xp} XP",
                style = MaterialTheme.typography.labelLarge,
                color = RadiantGold
            )
        }
    }
}
