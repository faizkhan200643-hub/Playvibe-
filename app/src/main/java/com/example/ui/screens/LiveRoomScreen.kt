package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.GIFT_CATEGORIES
import com.example.data.GIFT_COMBO_QTYS
import com.example.data.GameType
import com.example.data.GiftBurstEvent
import com.example.data.GiftItem
import com.example.data.PARTY_GIFTS
import com.example.data.PartyRoom
import com.example.data.ROOM_THEMES
import com.example.data.RoomCategory
import com.example.data.RoomMessage
import com.example.data.RoomSeat
import com.example.data.UserProfile
import com.example.data.VipEntranceEvent
import com.example.data.computeVipTier
import com.example.data.roomThemeById
import kotlinx.coroutines.delay
import com.example.ui.components.AmbientStageParticles
import com.example.ui.components.CoinChip
import com.example.ui.components.EqualizerBars
import com.example.ui.components.GiftBurstOverlay
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.ProfileTagPill
import com.example.ui.components.Room3DThemeStage
import com.example.ui.components.VipBadgePill
import com.example.ui.components.VipEntranceBannerOverlay
import com.example.ui.components.VipNicknameText
import com.example.ui.components.formatCompactNumber
import com.example.ui.components.micSpeakingLevelFlow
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
import kotlinx.coroutines.flow.distinctUntilChanged

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveRoomScreen(
    room: PartyRoom,
    seats: List<RoomSeat>,
    messages: List<RoomMessage>,
    profile: UserProfile,
    giftBurst: GiftBurstEvent?,
    onGiftBurstDone: () -> Unit,
    onBack: () -> Unit,
    onToggleSeat: (Int, RoomSeat?) -> Unit,
    onUpdateMicState: (Int, Boolean, Boolean) -> Unit,
    onSendMessage: (String) -> Unit,
    onSendGift: (GiftItem, Int) -> Unit,
    onChangeTheme: (String) -> Unit = {},
    onChangeMode: (RoomCategory) -> Unit = {},
    onCloseRoom: () -> Unit,
    onLaunchGame: (GameType) -> Unit,
    onOpenWallet: () -> Unit,
    vipEntrance: VipEntranceEvent? = null,
    onVipEntranceDone: () -> Unit = {},
    onPreviewEntrance: (Int) -> Unit = {},
    onOpenShop: (Int) -> Unit = {}
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    var draft by remember { mutableStateOf("") }
    var showGiftSheet by remember { mutableStateOf(false) }
    var showThemeSheet by remember { mutableStateOf(false) }
    var showModeSheet by remember { mutableStateOf(false) }
    var comboGift by remember { mutableStateOf<GiftItem?>(null) }
    var comboQty by remember { mutableIntStateOf(1) }
    var comboStreak by remember { mutableIntStateOf(0) }
    var comboTriggerMs by remember { mutableLongStateOf(0L) }
    var showComboFab by remember { mutableStateOf(false) }

    LaunchedEffect(comboTriggerMs) {
        if (comboTriggerMs > 0L && comboGift != null) {
            showComboFab = true
            delay(5500L)
            showComboFab = false
            comboStreak = 0
        }
    }
    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val mySeat = remember(seats, profile.userId) {
        seats.firstOrNull { it.occupantId == profile.userId }
    }
    val mySeatIndex = mySeat?.seatIndex?.toInt()
    val myMicUnmuted = mySeat != null && !mySeat.muted

    val micLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
        if (granted && mySeatIndex != null) {
            onUpdateMicState(mySeatIndex, false, false)
        }
    }

    // Drive real AudioRecord RMS speaking pulse only when seated, unmuted, and permitted
    LaunchedEffect(mySeatIndex, myMicUnmuted, hasMicPermission, room.id) {
        if (mySeatIndex != null && myMicUnmuted && hasMicPermission) {
            micSpeakingLevelFlow()
                .distinctUntilChanged()
                .collect { speaking ->
                    onUpdateMicState(mySeatIndex, false, speaking)
                }
        }
    }

    val listState = rememberLazyListState()
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    val seatMap = remember(seats) { seats.associateBy { it.seatIndex.toInt() } }
    val isHost = room.hostId == profile.userId
    val quickEmojis = listOf("🔥", "😂", "👏", "💜", "🎉", "👑")
    val myVipLevel = computeVipTier(profile.vipPoints).level
    val activeTheme = roomThemeById(room.themeId)
    val themeAccent = Color(activeTheme.accentHex)
    val activeMode = RoomCategory.fromRaw(room.category)
    val modeAccent = Color(activeMode.accentHex)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(activeTheme.bottomHex))
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Room3DThemeStage(theme = activeTheme, compact = false, modifier = Modifier.fillMaxSize())
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("room_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Leave room view", tint = Color.White)
                }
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
                        text = "${room.hostName}'s stage • ${formatCompactNumber(room.giftTotal)} gifts",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                IconButton(
                    onClick = { showThemeSheet = true },
                    modifier = Modifier.testTag("room_theme_button")
                ) {
                    Icon(Icons.Rounded.Palette, "Room theme", tint = themeAccent)
                }
                if (isHost) {
                    IconButton(
                        onClick = onCloseRoom,
                        modifier = Modifier.testTag("close_room_button")
                    ) {
                        Icon(Icons.Rounded.Close, "End party room", tint = DangerRed)
                    }
                }
                Surface(
                    color = RoyalPurple.copy(alpha = 0.28f),
                    shape = CircleShape,
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .border(1.dp, ElectricViolet.copy(0.75f), CircleShape)
                        .clickable {
                            val game = when (RoomCategory.fromRaw(room.category)) {
                                RoomCategory.SPY -> GameType.WHO_IS_SPY
                                RoomCategory.DRAW -> GameType.DRAW_GUESS
                                RoomCategory.DICE -> GameType.DICE_CLASH
                                RoomCategory.TRIVIA -> GameType.TRIVIA_BLITZ
                                else -> GameType.WHO_IS_SPY
                            }
                            onLaunchGame(game)
                        }
                        .testTag("room_launch_game_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Rounded.SportsEsports, null, tint = RadiantGold, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Play", style = MaterialTheme.typography.labelLarge, color = Color.White)
                    }
                }
            }

            // Stage Topic + Live Room Mode Switcher + My VIP pill
            Surface(
                color = VelvetSurface.copy(alpha = 0.80f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .border(1.dp, modeAccent.copy(0.75f), RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = modeAccent.copy(alpha = 0.22f),
                        shape = CircleShape,
                        modifier = Modifier
                            .border(1.dp, modeAccent, CircleShape)
                            .clickable { showModeSheet = true }
                            .testTag("room_mode_button")
                    ) {
                        Text(
                            text = "${activeMode.emoji} ${activeMode.label} ▾",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                        )
                    }
                    Text(
                        text = room.activeTopic.ifBlank { activeMode.bannerHint },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(0.92f),
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        color = RadiantGold.copy(alpha = 0.16f),
                        shape = CircleShape,
                        modifier = Modifier
                            .border(1.dp, RadiantGold.copy(0.6f), CircleShape)
                            .clickable { onPreviewEntrance(myVipLevel) }
                            .testTag("room_replay_entry_fx")
                    ) {
                        Text(
                            text = "FX",
                            style = MaterialTheme.typography.labelSmall,
                            color = RadiantGold,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    VipBadgePill(myVipLevel)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 8 Circular Voice Seats (2 rows of 4)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                for (rowIdx in 0..1) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        for (colIdx in 0..3) {
                            val seatIdx = rowIdx * 4 + colIdx
                            val seat = seatMap[seatIdx]
                            VoiceSeatTile(
                                seatIndex = seatIdx,
                                seat = seat,
                                isMe = seat?.occupantId == profile.userId,
                                isHostSeat = seatIdx == 0,
                                onClick = { onToggleSeat(seatIdx, seat) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("voice_seat_$seatIdx")
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Live Chat Stream
            Surface(
                color = ObsidianNight.copy(alpha = 0.65f),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .border(1.dp, GlassBorder.copy(alpha = 0.6f), RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (messages.isEmpty()) {
                        item {
                            Text(
                                text = "Say hi or drop a 4K gift to ignite the stage!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp)
                            )
                        }
                    } else {
                        items(messages, key = { it.id }) { msg ->
                            ChatBubble(msg = msg)
                        }
                    }
                }
            }

            // Quick emoji bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(VelvetSurface)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickEmojis.forEach { emoji ->
                    Surface(
                        color = RaisedCard,
                        shape = CircleShape,
                        modifier = Modifier.clickable { onSendMessage(emoji) }
                    ) {
                        Text(
                            text = emoji,
                            fontSize = 18.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Bottom composer + Mic + 4K Gift button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(VelvetSurface)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(
                    onClick = {
                        if (mySeatIndex == null) {
                            val freeIdx = (0..7).firstOrNull { seatMap[it]?.occupantId.isNullOrBlank() } ?: 1
                            onToggleSeat(freeIdx, seatMap[freeIdx])
                        } else if (myMicUnmuted) {
                            onUpdateMicState(mySeatIndex, true, false)
                        } else if (hasMicPermission) {
                            onUpdateMicState(mySeatIndex, false, false)
                        } else {
                            micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (myMicUnmuted) LiveEmerald.copy(alpha = 0.22f) else RaisedCard)
                        .testTag("room_mic_toggle_button")
                ) {
                    Icon(
                        imageVector = if (myMicUnmuted) Icons.Rounded.Mic else Icons.Rounded.MicOff,
                        contentDescription = if (myMicUnmuted) "Mute mic" else "Unmute mic",
                        tint = if (myMicUnmuted) LiveEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                OutlinedTextField(
                    value = draft,
                    onValueChange = { if (it.length <= 240) draft = it },
                    placeholder = { Text("Say something...", style = MaterialTheme.typography.bodyMedium) },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricViolet,
                        unfocusedBorderColor = GlassBorder,
                        focusedContainerColor = RaisedCard,
                        unfocusedContainerColor = RaisedCard
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("room_chat_input")
                )

                IconButton(
                    onClick = {
                        if (draft.trim().isNotEmpty()) {
                            onSendMessage(draft)
                            draft = ""
                        }
                    },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(RoyalPurple)
                        .testTag("room_send_chat_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, "Send chat", tint = Color.White)
                }

                IconButton(
                    onClick = { showGiftSheet = true },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(ElectricViolet, ElectricCoral, RadiantGold)))
                        .testTag("room_open_gifts_button")
                ) {
                    Icon(Icons.Rounded.CardGiftcard, "Send 4K gift", tint = ObsidianNight)
                }
            }
        }

        // Live Floating Combo SEND Button
        val liveComboGift = comboGift
        if (showComboFab && liveComboGift != null) {
            val comboTotalCost = liveComboGift.costCoins.toLong() * comboQty.toLong()
            val canChain = profile.coins >= comboTotalCost
            Surface(
                color = Color.Transparent,
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 122.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            if (canChain) listOf(ElectricCoral, RadiantGold, ElectricViolet)
                            else listOf(RaisedCard, VelvetSurface)
                        )
                    )
                    .border(2.dp, Color.White.copy(0.85f), CircleShape)
                    .clickable {
                        if (canChain) {
                            comboStreak++
                            comboTriggerMs = System.currentTimeMillis()
                            onSendGift(liveComboGift, comboQty)
                        } else {
                            showComboFab = false
                            onOpenWallet()
                        }
                    }
                    .testTag("room_floating_combo_send")
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
                ) {
                    Text(liveComboGift.emoji, fontSize = 22.sp)
                    Text(
                        text = "SEND x$comboStreak",
                        style = MaterialTheme.typography.labelMedium,
                        color = ObsidianNight,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Qty $comboQty",
                        style = MaterialTheme.typography.labelSmall,
                        color = ObsidianNight.copy(0.85f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        VipEntranceBannerOverlay(
            event = vipEntrance,
            onFinished = onVipEntranceDone,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 60.dp)
        )
        GiftBurstOverlay(event = giftBurst, onFinished = onGiftBurstDone)
    }

    if (showGiftSheet) {
        var selectedGiftCat by remember { mutableStateOf("All") }
        var selectedGift by remember { mutableStateOf(PARTY_GIFTS.first()) }
        var selectedQty by remember { mutableIntStateOf(1) }
        val filteredGifts = remember(selectedGiftCat) {
            if (selectedGiftCat == "All") PARTY_GIFTS
            else PARTY_GIFTS.filter { it.category == selectedGiftCat }
        }
        val totalCost = selectedGift.costCoins.toLong() * selectedQty.toLong()
        val canAffordTotal = profile.coins >= totalCost

        ModalBottomSheet(
            onDismissRequest = { showGiftSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = VelvetSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 26.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "4K/8K Gifts (${PARTY_GIFTS.size})",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Select gift & combo qty • Return 15–100% M + 125% Charm!",
                            style = MaterialTheme.typography.labelSmall,
                            color = LiveEmerald
                        )
                    }
                    CoinChip(
                        coins = profile.coins,
                        onClick = {
                            showGiftSheet = false
                            onOpenWallet()
                        },
                        modifier = Modifier.testTag("gift_sheet_wallet_chip")
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GIFT_CATEGORIES.forEach { cat ->
                        val active = selectedGiftCat == cat
                        Surface(
                            color = if (active) RoyalPurple else RaisedCard,
                            shape = CircleShape,
                            modifier = Modifier
                                .border(
                                    1.dp,
                                    if (active) ElectricViolet else GlassBorder,
                                    CircleShape
                                )
                                .clickable { selectedGiftCat = cat }
                                .testTag("gift_cat_${cat.lowercase()}")
                        ) {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                ) {
                    gridItems(filteredGifts, key = { it.id }) { gift ->
                        val isSelected = selectedGift.id == gift.id
                        val primary = Color(gift.accentHex)
                        val secondary = Color(gift.secondaryHex)
                        Surface(
                            color = if (isSelected) Color(0xFF2D1259) else RaisedCard,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .border(
                                    width = if (isSelected) 2.2.dp else 1.dp,
                                    brush = Brush.linearGradient(
                                        if (isSelected) listOf(RadiantGold, primary, ElectricCoral)
                                        else listOf(primary.copy(alpha = 0.55f), secondary.copy(alpha = 0.45f))
                                    ),
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .clickable { selectedGift = gift }
                                .testTag("select_gift_${gift.id}")
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp)
                            ) {
                                Surface(
                                    color = primary.copy(alpha = 0.22f),
                                    shape = CircleShape,
                                    modifier = Modifier.border(0.8.dp, primary.copy(0.6f), CircleShape)
                                ) {
                                    Text(
                                        text = gift.tierLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = RadiantGold,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 9.sp,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(gift.emoji, fontSize = 30.sp)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    gift.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                                Text(
                                    "${formatCompactNumber(gift.costCoins.toLong())} M",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RadiantGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                // Combo quantity chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Combo:", style = MaterialTheme.typography.labelMedium, color = PartyLavender)
                    GIFT_COMBO_QTYS.forEach { q ->
                        val active = selectedQty == q
                        Surface(
                            color = if (active) RadiantGold else RaisedCard,
                            shape = CircleShape,
                            modifier = Modifier
                                .border(1.dp, if (active) Color.White else GlassBorder, CircleShape)
                                .clickable { selectedQty = q }
                                .testTag("gift_qty_$q")
                        ) {
                            Text(
                                text = "x$q",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) ObsidianNight else Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                // Selected gift summary + dedicated SEND button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${selectedGift.emoji} ${selectedGift.name} x$selectedQty",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            maxLines = 1
                        )
                        Text(
                            text = "Total: ${formatCompactNumber(totalCost)} M",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (canAffordTotal) RadiantGold else ElectricCoral,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        color = Color.Transparent,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .height(50.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.horizontalGradient(
                                    if (canAffordTotal) listOf(RoyalPurple, ElectricCoral, RadiantGold)
                                    else listOf(ElectricCoral, DangerRed)
                                )
                            )
                            .clickable {
                                if (canAffordTotal) {
                                    val nextStreak = if (comboGift?.id == selectedGift.id && showComboFab) comboStreak + 1 else 1
                                    comboGift = selectedGift
                                    comboQty = selectedQty
                                    comboStreak = nextStreak
                                    comboTriggerMs = System.currentTimeMillis()
                                    onSendGift(selectedGift, selectedQty)
                                    showGiftSheet = false
                                } else {
                                    showGiftSheet = false
                                    onOpenWallet()
                                }
                            }
                            .testTag("gift_send_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        ) {
                            Icon(
                                imageVector = if (canAffordTotal) Icons.AutoMirrored.Rounded.Send else Icons.Rounded.CardGiftcard,
                                contentDescription = null,
                                tint = ObsidianNight,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (canAffordTotal) "SEND" else "TOP-UP",
                                style = MaterialTheme.typography.titleMedium,
                                color = ObsidianNight,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }

    if (showThemeSheet) {
        ModalBottomSheet(
            onDismissRequest = { showThemeSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = VelvetSurface
        ) {
            val ownedSet = remember(profile.ownedItems) { profile.ownedItems.toSet() }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Stage Room Themes (${ROOM_THEMES.size})",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Tap unlocked themes to apply live • Buy luxury themes in Shop",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        color = RadiantGold.copy(0.2f),
                        shape = CircleShape,
                        modifier = Modifier
                            .border(1.dp, RadiantGold, CircleShape)
                            .clickable {
                                showThemeSheet = false
                                onOpenShop(0)
                            }
                            .testTag("theme_sheet_open_shop")
                    ) {
                        Text(
                            "Shop",
                            style = MaterialTheme.typography.labelLarge,
                            color = RadiantGold,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
                ROOM_THEMES.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { t ->
                            val selected = t.id == activeTheme.id
                            val owned = !t.isShopItem || ownedSet.contains("theme_${t.id}")
                            val acc = Color(t.accentHex)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(92.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .border(
                                        width = if (selected) 2.2.dp else 1.dp,
                                        color = if (selected) RadiantGold else if (owned) acc.copy(0.7f) else GlassBorder,
                                        shape = RoundedCornerShape(18.dp)
                                    )
                                    .clickable {
                                        if (owned) {
                                            onChangeTheme(t.id)
                                            showThemeSheet = false
                                        } else {
                                            showThemeSheet = false
                                            onOpenShop(0)
                                        }
                                    }
                                    .testTag("select_theme_${t.id.lowercase()}")
                            ) {
                                Room3DThemeStage(theme = t, compact = true, modifier = Modifier.fillMaxSize())
                                Column(
                                    verticalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxSize().padding(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(t.emoji, fontSize = 20.sp)
                                        Surface(color = ObsidianNight.copy(0.75f), shape = CircleShape) {
                                            Text(
                                                if (!owned) "🔒 ${formatCompactNumber(t.priceCoins)}" else "3D",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (!owned) RadiantGold else NeonAqua,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(t.name, style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                                        if (selected) {
                                            Text("ON", style = MaterialTheme.typography.labelSmall, color = RadiantGold, fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                }
                            }
                        }
                        repeat(2 - pair.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }

    if (showModeSheet) {
        ModalBottomSheet(
            onDismissRequest = { showModeSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = VelvetSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Room Modes (${RoomCategory.entries.size})",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Switch the live room vibe instantly — PK, Karaoke, DJ Night, Blind Date & more!",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                RoomCategory.entries.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { mode ->
                            val selected = mode == activeMode
                            val mColor = Color(mode.accentHex)
                            Surface(
                                color = if (selected) mColor.copy(0.24f) else RaisedCard,
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .border(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) mColor else GlassBorder,
                                        shape = RoundedCornerShape(18.dp)
                                    )
                                    .clickable {
                                        onChangeMode(mode)
                                        showModeSheet = false
                                    }
                                    .testTag("select_mode_${mode.name.lowercase()}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(mode.emoji, fontSize = 24.sp)
                                        if (selected) {
                                            Text("LIVE", style = MaterialTheme.typography.labelSmall, color = RadiantGold, fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                    Text(mode.label, style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
                                    Text(
                                        mode.bannerHint,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 10.sp,
                                        maxLines = 2
                                    )
                                }
                            }
                        }
                        repeat(2 - pair.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun VoiceSeatTile(
    seatIndex: Int,
    seat: RoomSeat?,
    isMe: Boolean,
    isHostSeat: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val occupied = seat != null && seat.occupantId.isNotBlank()
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
    ) {
        Box(contentAlignment = Alignment.BottomEnd) {
            if (occupied && seat != null) {
                PlayerAvatar(
                    avatarStyle = seat.avatarStyle.toInt(),
                    frameStyle = if (isHostSeat) 3 else if (isMe) 2 else 1,
                    size = 56.dp,
                    speaking = !seat.muted && seat.speaking
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(if (seat.muted) RaisedCard else LiveEmerald)
                        .border(1.5.dp, ObsidianNight, CircleShape)
                ) {
                    Icon(
                        imageVector = if (seat.muted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                        contentDescription = null,
                        tint = if (seat.muted) DangerRed else ObsidianNight,
                        modifier = Modifier.size(11.dp)
                    )
                }
            } else {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(VelvetSurface.copy(alpha = 0.85f))
                        .border(1.5.dp, RoyalPurple.copy(0.5f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Take seat ${seatIndex + 1}",
                        tint = PartyLavender,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        if (occupied && seat != null) {
            VipNicknameText(
                text = if (isMe) "You" else seat.occupantName,
                vipLevel = seat.vipLevel.toInt(),
                style = MaterialTheme.typography.labelSmall,
                baseColor = if (isMe) VioletGlow else MaterialTheme.colorScheme.onSurfaceVariant,
                nameColorId = seat.activeNameColor,
                maxLines = 1
            )
        } else {
            Text(
                text = if (isHostSeat) "Host" else "Mic ${seatIndex + 1}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ChatBubble(msg: RoomMessage) {
    when (msg.msgType) {
        "SYSTEM" -> {
            Surface(
                color = RoyalPurple.copy(alpha = 0.2f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = msg.text,
                    style = MaterialTheme.typography.labelMedium,
                    color = PartyLavender,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
        "GIFT" -> {
            Surface(
                color = RadiantGold.copy(alpha = 0.14f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.border(
                    1.dp,
                    Brush.horizontalGradient(listOf(ElectricViolet, RadiantGold)),
                    RoundedCornerShape(14.dp)
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    VipNicknameText(
                        text = "${msg.senderName} ",
                        vipLevel = msg.vipLevel.toInt(),
                        style = MaterialTheme.typography.labelLarge,
                        baseColor = RadiantGold
                    )
                    Text(
                        text = msg.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                }
            }
        }
        else -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                PlayerAvatar(avatarStyle = msg.avatarStyle.toInt(), size = 28.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = VelvetSurface,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.border(
                        width = if (msg.vipLevel >= 6L) 1.dp else 0.8.dp,
                        color = if (msg.vipLevel >= 6L) RadiantGold.copy(0.55f) else GlassBorder.copy(0.45f),
                        shape = RoundedCornerShape(14.dp)
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        if (msg.activeTag.isNotBlank()) {
                            ProfileTagPill(msg.activeTag, modifier = Modifier.padding(end = 5.dp))
                        }
                        if (msg.vipLevel >= 1L) {
                            Text(
                                text = "V${msg.vipLevel} ",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (msg.vipLevel >= 6L) RadiantGold else VioletGlow,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        VipNicknameText(
                            text = "${msg.senderName}: ",
                            vipLevel = msg.vipLevel.toInt(),
                            style = MaterialTheme.typography.labelLarge,
                            baseColor = VioletGlow,
                            nameColorId = msg.activeNameColor
                        )
                        Text(
                            text = msg.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
