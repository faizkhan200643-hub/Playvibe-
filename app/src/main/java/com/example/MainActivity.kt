package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SportsEsports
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.signOutUser
import com.example.data.GameType
import com.example.data.GuestSessionStore
import com.example.data.PlayVibeRepository
import com.example.data.UserProfile
import com.example.ui.GuestPlayVibeApp
import com.example.ui.PlayVibeViewModel
import com.example.ui.UiState
import com.example.ui.games.DiceClashScreen
import com.example.ui.games.DrawGameScreen
import com.example.ui.games.SpyGameScreen
import com.example.ui.games.TriviaBlitzScreen
import com.example.ui.screens.ClubScreen
import com.example.ui.screens.DirectChatScreen
import com.example.ui.screens.LiveRoomScreen
import com.example.ui.screens.PlayHubScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RoomsScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.SocialScreen
import com.example.ui.components.VipEntranceBannerOverlay
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.MidnightPlum
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.PlayVibeTheme
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.VelvetSurface
import com.example.ui.theme.VioletGlow
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private data class NavTab(val label: String, val icon: ImageVector, val testTag: String)

private val MAIN_TABS = listOf(
    NavTab("Play", Icons.Rounded.SportsEsports, "nav_play"),
    NavTab("Rooms", Icons.Rounded.Mic, "nav_rooms"),
    NavTab("Club", Icons.Rounded.Groups, "nav_club"),
    NavTab("Chat", Icons.Rounded.ChatBubbleOutline, "nav_chat"),
    NavTab("Profile", Icons.Rounded.Person, "nav_profile")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PlayVibeTheme {
                AppContent()
            }
        }
    }
}

@Composable
private fun AppContent() {
    val context = LocalContext.current
    val guestStore = remember(context) { GuestSessionStore(context) }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var isGuestMode by remember { mutableStateOf(guestStore.isGuestActive() && currentUser == null) }
    var pendingNickname by remember { mutableStateOf("") }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
            if (auth.currentUser != null) {
                isGuestMode = false
                guestStore.setGuestActive(false)
            }
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    when {
        user != null -> {
            key(user.uid) {
                PlayVibeApp(
                    currentUserId = user.uid,
                    initialDisplayName = pendingNickname.ifBlank { user.displayName ?: "Player" }
                )
            }
        }
        isGuestMode -> {
            GuestPlayVibeApp(
                guestStore = guestStore,
                preferredNickname = pendingNickname,
                onExitGuest = { isGuestMode = false },
                onLinkedGoogle = { guestName ->
                    if (guestName.isNotBlank()) pendingNickname = guestName
                    isGuestMode = false
                    currentUser = Firebase.auth.currentUser
                }
            )
        }
        else -> {
            AuthScreen(
                onAuthSuccess = { preferredNickname ->
                    if (preferredNickname.isNotBlank()) {
                        pendingNickname = preferredNickname
                    }
                    isGuestMode = false
                    guestStore.setGuestActive(false)
                    currentUser = Firebase.auth.currentUser
                },
                onGuestContinue = { preferredNickname ->
                    if (preferredNickname.isNotBlank()) {
                        pendingNickname = preferredNickname
                    }
                    guestStore.setGuestActive(true)
                    isGuestMode = true
                }
            )
        }
    }
}

@Composable
private fun PlayVibeApp(
    currentUserId: String,
    initialDisplayName: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: PlayVibeViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                PlayVibeViewModel(
                    repository = PlayVibeRepository(db),
                    currentUserId = currentUserId,
                    initialDisplayName = initialDisplayName
                )
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val historyState by viewModel.matchHistoryState.collectAsStateWithLifecycle()
    val walletTxnsState by viewModel.walletTxnsState.collectAsStateWithLifecycle()
    val friendsState by viewModel.friendsState.collectAsStateWithLifecycle()
    val familiesState by viewModel.familiesState.collectAsStateWithLifecycle()
    val leaderboardState by viewModel.leaderboardState.collectAsStateWithLifecycle()
    val roomsState by viewModel.roomsState.collectAsStateWithLifecycle()
    val momentsState by viewModel.momentsState.collectAsStateWithLifecycle()
    val dmThreadsState by viewModel.dmThreadsState.collectAsStateWithLifecycle()
    val activeDmMessagesState by viewModel.activeDmMessagesState.collectAsStateWithLifecycle()
    val activeDmThreadId by viewModel.activeDmThreadId.collectAsStateWithLifecycle()
    val activeRoomState by viewModel.activeRoomState.collectAsStateWithLifecycle()
    val activeSeatsState by viewModel.activeSeatsState.collectAsStateWithLifecycle()
    val activeMessagesState by viewModel.activeMessagesState.collectAsStateWithLifecycle()
    val activeRoomId by viewModel.activeRoomId.collectAsStateWithLifecycle()
    val giftBurst by viewModel.giftBurst.collectAsStateWithLifecycle()
    val vipEntrance by viewModel.vipEntrance.collectAsStateWithLifecycle()
    val rewardResults by viewModel.rewardResults.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var clubTargetTab by remember { mutableIntStateOf(0) }
    var clubTabNonce by remember { mutableIntStateOf(0) }
    var showWallet by remember { mutableStateOf(false) }
    var showShop by remember { mutableStateOf(false) }
    var shopInitialTab by remember { mutableIntStateOf(0) }
    var activeGame by remember { mutableStateOf<GameType?>(null) }

    val profile = (profileState as? UiState.Success)?.data
        ?: UserProfile(userId = currentUserId, displayName = initialDisplayName)
    val rooms = (roomsState as? UiState.Success)?.data.orEmpty()
    val moments = (momentsState as? UiState.Success)?.data.orEmpty()
    val families = (familiesState as? UiState.Success)?.data.orEmpty()
    val leaderboard = (leaderboardState as? UiState.Success)?.data.orEmpty()
    val friends = (friendsState as? UiState.Success)?.data.orEmpty()
    val dmThreads = (dmThreadsState as? UiState.Success)?.data.orEmpty()
    val walletTxns = (walletTxnsState as? UiState.Success)?.data.orEmpty()
    val history = (historyState as? UiState.Success)?.data.orEmpty()

    if (profileState is UiState.Loading) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianNight)
        ) {
            CircularProgressIndicator(color = RoyalPurple)
        }
        return
    }

    // Full-screen mini-game overlay
    val currentGame = activeGame
    if (currentGame != null) {
        when (currentGame) {
            GameType.WHO_IS_SPY -> SpyGameScreen(
                playerName = profile.displayName,
                onBack = { activeGame = null },
                onComplete = { outcome, score, coins, xp ->
                    viewModel.recordMatchResult(GameType.WHO_IS_SPY, outcome, score, coins, xp)
                }
            )
            GameType.DRAW_GUESS -> DrawGameScreen(
                onBack = { activeGame = null },
                onComplete = { outcome, score, coins, xp ->
                    viewModel.recordMatchResult(GameType.DRAW_GUESS, outcome, score, coins, xp)
                }
            )
            GameType.DICE_CLASH -> DiceClashScreen(
                playerName = profile.displayName,
                onBack = { activeGame = null },
                onComplete = { outcome, score, coins, xp ->
                    viewModel.recordMatchResult(GameType.DICE_CLASH, outcome, score, coins, xp)
                }
            )
            GameType.TRIVIA_BLITZ -> TriviaBlitzScreen(
                onBack = { activeGame = null },
                onComplete = { outcome, score, coins, xp ->
                    viewModel.recordMatchResult(GameType.TRIVIA_BLITZ, outcome, score, coins, xp)
                }
            )
        }
        return
    }

    // Full-screen M Coins Wallet overlay
    if (showWallet) {
        WalletScreen(
            profile = profile,
            txns = walletTxns,
            onBack = { showWallet = false },
            onClaimDaily = { viewModel.claimDailyBonus() },
            onClaimRewardPack = { title, amount, vipBonus ->
                viewModel.claimWalletMission(title, amount, vipBonus)
            },
            onTopUp = { pack -> viewModel.topUpCoins(pack) }
        )
        return
    }

    // Full-screen Luxury Shop (Themes, Tags, CP & Rings, Top-Up up to ₹50L Demo)
    if (showShop) {
        ShopScreen(
            profile = profile,
            friends = friends,
            players = leaderboard,
            initialTab = shopInitialTab,
            onBack = { showShop = false },
            onBuyTheme = { theme -> viewModel.buyTheme(theme) },
            onBuyOrEquipTag = { tag -> viewModel.buyOrEquipTag(tag) },
            onBuyOrEquipNameColor = { nc -> viewModel.buyOrEquipNameColor(nc) },
            onGiftRing = { ring -> viewModel.giftOrEquipRing(ring) },
            onEquipRing = { ring -> viewModel.equipOwnedRing(ring) },
            onSetCpPartner = { uid, name, avatar -> viewModel.setCpPartner(uid, name, avatar) },
            onTopUp = { pack -> viewModel.topUpCoins(pack) }
        )
        return
    }

    // Full-screen live voice party room overlay
    val activeRoom = (activeRoomState as? UiState.Success)?.data
    if (!activeRoomId.isNullOrBlank() && activeRoom != null) {
        LiveRoomScreen(
            room = activeRoom,
            seats = (activeSeatsState as? UiState.Success)?.data.orEmpty(),
            messages = (activeMessagesState as? UiState.Success)?.data.orEmpty(),
            profile = profile,
            giftBurst = giftBurst,
            onGiftBurstDone = { viewModel.clearGiftBurst() },
            onBack = { viewModel.leaveRoomView() },
            onToggleSeat = { idx, seat -> viewModel.toggleSeat(activeRoom.id, idx, seat) },
            onUpdateMicState = { idx, muted, speaking -> viewModel.updateMicState(activeRoom.id, idx, muted, speaking) },
            onSendMessage = { text -> viewModel.sendRoomMessage(activeRoom.id, text) },
            onSendGift = { gift, qty -> viewModel.sendGift(activeRoom, gift, qty) },
            onChangeTheme = { themeId -> viewModel.updateRoomTheme(activeRoom.id, themeId) },
            onChangeMode = { mode -> viewModel.updateRoomCategory(activeRoom.id, mode) },
            onCloseRoom = { viewModel.closeRoom(activeRoom.id) {} },
            onLaunchGame = { game -> activeGame = game },
            onOpenWallet = { showWallet = true },
            onOpenShop = { tab ->
                shopInitialTab = tab
                showShop = true
            },
            vipEntrance = vipEntrance,
            onVipEntranceDone = { viewModel.clearVipEntrance() },
            onPreviewEntrance = { lvl -> viewModel.triggerVipEntrance(lvl) }
        )
        return
    }

    // Full-screen private 1:1 DM overlay
    val activeDmThread = remember(dmThreads, activeDmThreadId) {
        dmThreads.firstOrNull { it.id == activeDmThreadId }
    }
    if (!activeDmThreadId.isNullOrBlank() && activeDmThread != null) {
        DirectChatScreen(
            thread = activeDmThread,
            messages = (activeDmMessagesState as? UiState.Success)?.data.orEmpty(),
            currentUserId = currentUserId,
            onBack = { viewModel.closeDmThread() },
            onSend = { text -> viewModel.sendDmMessage(activeDmThread, text) }
        )
        return
    }

    val openFamilyTab = {
        clubTargetTab = 1
        clubTabNonce++
        selectedTab = 2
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
                    NavigationBar(
                        containerColor = MidnightPlum,
                        tonalElevation = 0.dp
                    ) {
                        MAIN_TABS.forEachIndexed { idx, tab ->
                            val selected = selectedTab == idx
                            NavigationBarItem(
                                selected = selected,
                                onClick = { selectedTab = idx },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = {
                                    Text(
                                        tab.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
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
                        MAIN_TABS.forEachIndexed { idx, tab ->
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

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    Crossfade(targetState = selectedTab, label = "tabSwitch") { tab ->
                        when (tab) {
                            0 -> PlayHubScreen(
                                profile = profile,
                                liveRooms = rooms,
                                onClaimDaily = { viewModel.claimDailyBonus() },
                                onLaunchGame = { activeGame = it },
                                onOpenRooms = { selectedTab = 1 },
                                onJoinRoom = { roomId -> viewModel.openRoom(roomId) },
                                onOpenProfile = { selectedTab = 4 },
                                onOpenWallet = { showWallet = true },
                                onOpenShop = {
                                    shopInitialTab = 0
                                    showShop = true
                                },
                                onOpenFamily = openFamilyTab,
                                onOpenChat = { selectedTab = 3 }
                            )
                            1 -> RoomsScreen(
                                rooms = rooms,
                                onJoinRoom = { roomId -> viewModel.openRoom(roomId) },
                                onCreateRoom = { title, cat, topic ->
                                    viewModel.createPartyRoom(title, cat, topic) {}
                                }
                            )
                            2 -> ClubScreen(
                                currentUserId = currentUserId,
                                profile = profile,
                                moments = moments,
                                families = families,
                                leaderboard = leaderboard,
                                initialTab = clubTargetTab,
                                initialTabNonce = clubTabNonce,
                                onPostMoment = { content, tag, onDone ->
                                    viewModel.postMoment(content, tag, onDone)
                                },
                                onToggleLike = { viewModel.toggleMomentLike(it) },
                                onDeleteMoment = { viewModel.deleteMoment(it) },
                                onCreateFamily = { name, motto, emblem, onDone ->
                                    viewModel.createFamily(name, motto, emblem, onDone)
                                },
                                onJoinFamily = { viewModel.joinFamily(it) },
                                onLeaveFamily = { viewModel.leaveFamily(it) },
                                onDonateFamily = { family, amount ->
                                    viewModel.donateToFamily(family, amount)
                                },
                                onPlayGacha = { family, count ->
                                    viewModel.playFamilyGacha(family, count)
                                },
                                onClaimFamilyTask = { family, task ->
                                    viewModel.claimFamilyTask(family, task)
                                },
                                onOpenChest = { family, chest ->
                                    viewModel.openRareChest(family, chest)
                                },
                                rewardResults = rewardResults,
                                onDismissRewards = { viewModel.clearRewardResults() }
                            )
                            3 -> SocialScreen(
                                currentUserId = currentUserId,
                                threads = dmThreads,
                                friends = friends,
                                players = leaderboard,
                                onOpenThread = { viewModel.openDmThread(it) },
                                onStartChat = { uid, name, avatar ->
                                    viewModel.startChatWith(uid, name, avatar)
                                },
                                onAddFriend = { viewModel.addFriend(it) },
                                onRemoveFriend = { viewModel.removeFriend(it) }
                            )
                            4 -> ProfileScreen(
                                profile = profile,
                                history = history,
                                onOpenWallet = { showWallet = true },
                                onOpenShop = { tab ->
                                    shopInitialTab = tab
                                    showShop = true
                                },
                                onOpenFamily = openFamilyTab,
                                onUpdateProfile = { name, bio, avatar, frame, onDone ->
                                    viewModel.updateProfile(name, bio, avatar, frame, onDone)
                                },
                                onSignOut = {
                                    signOutUser(credentialManager, scope)
                                },
                                onPreviewEntrance = { lvl -> viewModel.triggerVipEntrance(lvl) },
                                onClaimMilestone = { reward, isVip -> viewModel.claimMilestoneReward(reward, isVip) }
                            )
                        }
                    }
                }
            }
        }
    }
    VipEntranceBannerOverlay(
        event = vipEntrance,
        onFinished = { viewModel.clearVipEntrance() },
        modifier = Modifier.statusBarsPadding().padding(top = 8.dp)
    )
    }
}
