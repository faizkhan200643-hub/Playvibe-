package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ClubMoment
import com.example.data.CoinTopUpPack
import com.example.data.CpRingDef
import com.example.data.DmMessage
import com.example.data.DmThread
import com.example.data.Family
import com.example.data.FamilyTaskDef
import com.example.data.FriendEntry
import com.example.data.GameType
import com.example.data.GiftBurstEvent
import com.example.data.GiftItem
import com.example.data.MatchRecord
import com.example.data.MilestoneReward
import com.example.data.MomentTag
import com.example.data.NameColorDef
import com.example.data.PartyRoom
import com.example.data.PlayVibeRepository
import com.example.data.ProfileTagDef
import com.example.data.PublicProfile
import com.example.data.RareChestDef
import com.example.data.RewardOpenResult
import com.example.data.RoomCategory
import com.example.data.RoomMessage
import com.example.data.RoomSeat
import com.example.data.RoomTheme
import com.example.data.UserProfile
import com.example.data.VipEntranceEvent
import com.example.data.WalletTxn
import com.example.data.computeVipTier
import com.example.ui.components.formatCompactNumber
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@OptIn(ExperimentalCoroutinesApi::class)
class PlayVibeViewModel(
    private val repository: PlayVibeRepository,
    val currentUserId: String,
    initialDisplayName: String
) : ViewModel() {

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 10)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    private val _activeRoomId = MutableStateFlow<String?>(null)
    val activeRoomId: StateFlow<String?> = _activeRoomId.asStateFlow()

    private val _activeDmThreadId = MutableStateFlow<String?>(null)
    val activeDmThreadId: StateFlow<String?> = _activeDmThreadId.asStateFlow()

    private val _giftBurst = MutableStateFlow<GiftBurstEvent?>(null)
    val giftBurst: StateFlow<GiftBurstEvent?> = _giftBurst.asStateFlow()

    private val _vipEntrance = MutableStateFlow<VipEntranceEvent?>(null)
    val vipEntrance: StateFlow<VipEntranceEvent?> = _vipEntrance.asStateFlow()

    private val _rewardResults = MutableStateFlow<List<RewardOpenResult>>(emptyList())
    val rewardResults: StateFlow<List<RewardOpenResult>> = _rewardResults.asStateFlow()

    private var lastGiftId: String? = null
    private var lastGiftAtMs: Long = 0L
    private var currentCombo: Int = 0

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(initialDisplayName)
                .onFailure { _toastEvents.tryEmit(it.message ?: "Could not load player profile") }
        }
    }

    private fun <T> Flow<T>.toUiState(label: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                val root = fsError ?: error
                Log.w(TAG, "Error observing $label", root)
                emit(UiState.Error(root.message ?: "Failed to load $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeProfile(currentUserId).toUiState("profile")

    val matchHistoryState: StateFlow<UiState<List<MatchRecord>>> =
        repository.observeMatchHistory(currentUserId).toUiState("match history")

    val walletTxnsState: StateFlow<UiState<List<WalletTxn>>> =
        repository.observeWalletTxns(currentUserId).toUiState("wallet transactions")

    val friendsState: StateFlow<UiState<List<FriendEntry>>> =
        repository.observeFriends(currentUserId).toUiState("friends")

    val familiesState: StateFlow<UiState<List<Family>>> =
        repository.observeFamilies(currentUserId).toUiState("families")

    val leaderboardState: StateFlow<UiState<List<PublicProfile>>> =
        repository.observeLeaderboard(currentUserId).toUiState("leaderboard")

    val roomsState: StateFlow<UiState<List<PartyRoom>>> =
        repository.observeRooms(currentUserId).toUiState("party rooms")

    val momentsState: StateFlow<UiState<List<ClubMoment>>> =
        repository.observeMoments(currentUserId).toUiState("moments")

    val dmThreadsState: StateFlow<UiState<List<DmThread>>> =
        repository.observeDmThreads(currentUserId).toUiState("dm threads")

    val activeDmMessagesState: StateFlow<UiState<List<DmMessage>>> =
        _activeDmThreadId.flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(emptyList()) else repository.observeDmMessages(id, currentUserId)
        }.toUiState("dm messages")

    val activeRoomState: StateFlow<UiState<PartyRoom?>> =
        _activeRoomId.flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(null) else repository.observeRoom(id, currentUserId)
        }.toUiState("active room")

    val activeSeatsState: StateFlow<UiState<List<RoomSeat>>> =
        _activeRoomId.flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(emptyList()) else repository.observeSeats(id, currentUserId)
        }.toUiState("room seats")

    val activeMessagesState: StateFlow<UiState<List<RoomMessage>>> =
        _activeRoomId.flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(emptyList()) else repository.observeMessages(id, currentUserId)
        }.toUiState("room messages")

    fun currentProfileOrNull(): UserProfile? =
        (profileState.value as? UiState.Success)?.data

    fun openRoom(roomId: String) {
        _activeRoomId.value = roomId
        val p = currentProfileOrNull()
        if (p != null) {
            triggerVipEntrance(computeVipTier(p.vipPoints).level)
        }
    }

    fun leaveRoomView() {
        _activeRoomId.value = null
        _vipEntrance.value = null
    }

    fun triggerVipEntrance(overrideVipLevel: Int? = null) {
        val p = currentProfileOrNull() ?: return
        val lvl = (overrideVipLevel ?: computeVipTier(p.vipPoints).level).coerceIn(0, 99999)
        _vipEntrance.value = VipEntranceEvent(
            userName = p.displayName,
            avatarStyle = p.avatarStyle.toInt(),
            vipLevel = lvl,
            charm = p.charm,
            triggerId = System.currentTimeMillis()
        )
    }

    fun clearVipEntrance() {
        _vipEntrance.value = null
    }

    fun clearRewardResults() {
        _rewardResults.value = emptyList()
    }

    fun openDmThread(threadId: String) {
        _activeDmThreadId.value = threadId
    }

    fun closeDmThread() {
        _activeDmThreadId.value = null
    }

    fun clearGiftBurst() {
        _giftBurst.value = null
    }

    fun claimDailyBonus() {
        val profile = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.claimDailyBonus(profile)
                .onSuccess { bonus -> _toastEvents.tryEmit("+$bonus M Coins & +30 VIP Pts!") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Already claimed today") }
        }
    }

    fun claimWalletMission(title: String, amount: Long, vipBonus: Long) {
        val profile = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.claimWalletReward(profile, title, amount, vipBonus)
                .onSuccess { _toastEvents.tryEmit("+$it M Coins added to wallet!") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Reward failed") }
        }
    }

    fun topUpCoins(pack: CoinTopUpPack) {
        val profile = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.topUpCoins(profile, pack)
                .onSuccess { total ->
                    _toastEvents.tryEmit("+$total M Coins & +${pack.vipPoints} VIP Pts added!")
                }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Top-up failed") }
        }
    }

    fun recordMatchResult(
        gameType: GameType,
        outcome: String,
        score: Long,
        coinsEarned: Long,
        xpEarned: Long
    ) {
        val profile = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.recordMatchResult(profile, gameType, outcome, score, coinsEarned, xpEarned)
                .onSuccess { _toastEvents.tryEmit("+$coinsEarned M Coins • +$xpEarned XP!") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Could not save reward") }
        }
    }

    // --- Family ---

    fun createFamily(name: String, motto: String, emblemStyle: Long, onDone: () -> Unit) {
        val profile = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.createFamily(profile, name, motto, emblemStyle)
                .onSuccess {
                    onDone()
                    _toastEvents.tryEmit("Family created! Lead the rankings!")
                }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Could not create family") }
        }
    }

    fun joinFamily(family: Family) {
        val profile = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.joinFamily(profile, family)
                .onSuccess { _toastEvents.tryEmit("Welcome to ${family.name}!") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Could not join family") }
        }
    }

    fun leaveFamily(family: Family) {
        val profile = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.leaveFamily(profile, family)
                .onSuccess { _toastEvents.tryEmit("Left ${family.name}") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Could not leave family") }
        }
    }

    fun donateToFamily(family: Family, amount: Long) {
        val profile = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.donateToFamily(profile, family, amount)
                .onSuccess { _toastEvents.tryEmit("Donated ${formatCompactNumber(amount)} M • +${formatCompactNumber(amount * 2)} Glory!") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Donation failed") }
        }
    }

    fun playFamilyGacha(family: Family?, pullCount: Int) {
        val profile = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.playFamilyGacha(profile, family, pullCount)
                .onSuccess { results ->
                    _rewardResults.value = results
                }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Gacha pull failed") }
        }
    }

    fun claimFamilyTask(family: Family?, task: FamilyTaskDef) {
        val profile = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.claimFamilyTask(profile, family, task)
                .onSuccess {
                    _toastEvents.tryEmit("${task.emoji} +${formatCompactNumber(task.coins)} M • +${formatCompactNumber(task.charm)} Charm!")
                }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Could not claim task") }
        }
    }

    fun openRareChest(family: Family?, chest: RareChestDef) {
        val profile = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.openRareChest(profile, family, chest)
                .onSuccess { result ->
                    _rewardResults.value = listOf(result)
                }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Could not open chest") }
        }
    }

    fun claimMilestoneReward(reward: MilestoneReward, isVip: Boolean) {
        val profile = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.claimMilestoneReward(profile, reward, isVip)
                .onSuccess {
                    val bonusLabel = if (isVip) "Charm" else "VIP Pts"
                    _toastEvents.tryEmit(
                        "🎉 ${reward.title}: +${formatCompactNumber(reward.coins)} M • +${formatCompactNumber(reward.gems)} Gems • +${formatCompactNumber(reward.bonusStat)} $bonusLabel!"
                    )
                }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Could not claim reward") }
        }
    }

    // --- Friends & DM ---

    fun addFriend(target: PublicProfile) {
        val profile = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.addFriend(profile, target)
                .onSuccess { _toastEvents.tryEmit("${target.displayName} added to friends!") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Could not add friend") }
        }
    }

    fun removeFriend(friendUid: String) {
        viewModelScope.launch {
            repository.removeFriend(friendUid)
                .onSuccess { _toastEvents.tryEmit("Friend removed") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Could not remove friend") }
        }
    }

    fun startChatWith(otherUid: String, otherName: String, otherAvatar: Long) {
        val profile = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.openOrCreateDmThread(profile, otherUid, otherName, otherAvatar)
                .onSuccess { threadId -> _activeDmThreadId.value = threadId }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Could not open chat") }
        }
    }

    fun sendDmMessage(thread: DmThread, text: String) {
        val profile = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.sendDmMessage(thread, profile, text)
                .onFailure { _toastEvents.tryEmit(it.message ?: "Message failed") }
        }
    }

    // --- Rooms & 4K Gift Combo ---

    fun createPartyRoom(title: String, category: RoomCategory, topic: String, onCreated: (String) -> Unit) {
        val profile = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.createPartyRoom(profile, title, category, topic)
                .onSuccess { roomId ->
                    _activeRoomId.value = roomId
                    triggerVipEntrance(computeVipTier(profile.vipPoints).level)
                    onCreated(roomId)
                    _toastEvents.tryEmit("Room is live!")
                }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Could not create room") }
        }
    }

    fun toggleSeat(roomId: String, seatIndex: Int, seat: RoomSeat?) {
        val profile = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.toggleSeat(roomId, seatIndex, seat, profile)
                .onFailure { _toastEvents.tryEmit(it.message ?: "Seat unavailable") }
        }
    }

    fun updateMicState(roomId: String, seatIndex: Int, muted: Boolean, speaking: Boolean) {
        viewModelScope.launch {
            repository.updateSeatMicState(roomId, seatIndex, muted, speaking)
        }
    }

    fun sendRoomMessage(roomId: String, text: String) {
        val profile = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.sendRoomMessage(roomId, profile, text)
                .onFailure { _toastEvents.tryEmit(it.message ?: "Message failed") }
        }
    }

    fun updateRoomTheme(roomId: String, themeId: String) {
        viewModelScope.launch {
            repository.updateRoomTheme(roomId, themeId)
                .onSuccess { _toastEvents.tryEmit("Stage theme updated!") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Could not update theme") }
        }
    }

    fun updateRoomCategory(roomId: String, category: RoomCategory) {
        viewModelScope.launch {
            repository.updateRoomCategory(roomId, category)
                .onSuccess { _toastEvents.tryEmit("${category.emoji} Room mode: ${category.label}") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Could not switch room mode") }
        }
    }

    fun sendGift(room: PartyRoom, gift: GiftItem, quantity: Int = 1) {
        val profile = currentProfileOrNull() ?: return
        val safeQty = quantity.coerceIn(1, 1314)
        viewModelScope.launch {
            repository.sendGift(room, profile, gift, safeQty)
                .onSuccess { res ->
                    val now = System.currentTimeMillis()
                    if (lastGiftId == gift.id && now - lastGiftAtMs < 5500L) {
                        currentCombo++
                    } else {
                        currentCombo = 1
                    }
                    lastGiftId = gift.id
                    lastGiftAtMs = now
                    _giftBurst.value = GiftBurstEvent(
                        gift = gift,
                        senderName = profile.displayName,
                        comboCount = currentCombo,
                        quantity = res.quantity,
                        triggerId = now,
                        coinsReturn = res.coinsReturn,
                        charmReturn = res.charmReturn,
                        returnPct = res.returnPct,
                        senderVipLevel = res.senderVipLevel
                    )
                    _toastEvents.tryEmit(
                        "🍀 Return +${formatCompactNumber(res.coinsReturn)} M (${res.returnPct}%) • 💖 +${formatCompactNumber(res.charmReturn)} Charm!"
                    )
                }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Could not send gift") }
        }
    }

    fun closeRoom(roomId: String, onClosed: () -> Unit) {
        viewModelScope.launch {
            repository.closeRoom(roomId)
                .onSuccess {
                    _activeRoomId.value = null
                    onClosed()
                    _toastEvents.tryEmit("Room closed")
                }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Could not close room") }
        }
    }

    // --- Club Moments ---

    fun postMoment(content: String, tag: MomentTag, onSuccess: () -> Unit) {
        val profile = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.postMoment(profile, content, tag)
                .onSuccess {
                    onSuccess()
                    _toastEvents.tryEmit("Moment shared!")
                }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Could not post moment") }
        }
    }

    fun toggleMomentLike(moment: ClubMoment) {
        viewModelScope.launch {
            repository.toggleMomentLike(moment)
                .onFailure { _toastEvents.tryEmit(it.message ?: "Could not update like") }
        }
    }

    fun deleteMoment(momentId: String) {
        viewModelScope.launch {
            repository.deleteMoment(momentId)
                .onSuccess { _toastEvents.tryEmit("Moment deleted") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Could not delete moment") }
        }
    }

    fun updateProfile(displayName: String, bio: String, avatarStyle: Long, frameStyle: Long, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.updateProfileCustomization(displayName, bio, avatarStyle, frameStyle)
                .onSuccess {
                    onDone()
                    _toastEvents.tryEmit("Profile updated!")
                }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Could not update profile") }
        }
    }

    // --- Shop, Tags, CP Partner & Rings ---

    fun buyTheme(theme: RoomTheme) {
        val profile = currentProfileOrNull() ?: return
        val key = "theme_${theme.id}"
        if (profile.ownedItems.contains(key) || !theme.isShopItem) {
            _toastEvents.tryEmit("${theme.emoji} ${theme.name} already unlocked! Equip it inside any Live Room.")
            return
        }
        viewModelScope.launch {
            repository.buyShopItem(profile, key, "${theme.emoji} ${theme.name} Theme", theme.priceCoins)
                .onSuccess {
                    _toastEvents.tryEmit("Unlocked ${theme.emoji} ${theme.name} Theme!")
                }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Purchase failed") }
        }
    }

    fun buyOrEquipTag(tag: ProfileTagDef) {
        val profile = currentProfileOrNull() ?: return
        val key = "tag_${tag.id}"
        val owned = profile.ownedItems.contains(key) || tag.priceCoins == 0L
        viewModelScope.launch {
            if (owned) {
                val nextId = if (profile.activeTag == tag.id) "" else tag.id
                repository.equipTag(profile, nextId)
                    .onSuccess {
                        _toastEvents.tryEmit(
                            if (nextId.isBlank()) "Tag unequipped" else "Equipped ${tag.emoji} ${tag.label}!"
                        )
                    }
                    .onFailure { _toastEvents.tryEmit(it.message ?: "Could not equip tag") }
            } else {
                repository.buyShopItem(profile, key, "${tag.emoji} ${tag.label} Tag", tag.priceCoins, activateTagId = tag.id)
                    .onSuccess {
                        _toastEvents.tryEmit("Bought & equipped ${tag.emoji} ${tag.label}!")
                    }
                    .onFailure { _toastEvents.tryEmit(it.message ?: "Purchase failed") }
            }
        }
    }

    fun buyOrEquipNameColor(colorDef: NameColorDef) {
        val profile = currentProfileOrNull() ?: return
        val key = "color_${colorDef.id}"
        val owned = profile.ownedItems.contains(key) || colorDef.priceCoins == 0L
        viewModelScope.launch {
            if (owned) {
                val nextId = if (profile.activeNameColor == colorDef.id) "" else colorDef.id
                repository.equipNameColor(profile, nextId)
                    .onSuccess {
                        _toastEvents.tryEmit(
                            if (nextId.isBlank()) "Name color reset to VIP default" else "Equipped ${colorDef.emoji} ${colorDef.label}!"
                        )
                    }
                    .onFailure { _toastEvents.tryEmit(it.message ?: "Could not equip name color") }
            } else {
                repository.buyShopItem(
                    profile = profile,
                    itemKey = key,
                    title = "${colorDef.emoji} ${colorDef.label} Color",
                    costCoins = colorDef.priceCoins,
                    activateNameColorId = colorDef.id
                )
                    .onSuccess {
                        _toastEvents.tryEmit("Unlocked & equipped ${colorDef.emoji} ${colorDef.label}!")
                    }
                    .onFailure { _toastEvents.tryEmit(it.message ?: "Purchase failed") }
            }
        }
    }

    fun giftOrEquipRing(ring: CpRingDef) {
        val profile = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.giftCpRing(profile, ring)
                .onSuccess {
                    _toastEvents.tryEmit(
                        "${ring.emoji} ${ring.name}! +${formatCompactNumber(ring.cpPointsBonus)} CP • +${formatCompactNumber(ring.charmBonus)} Charm!"
                    )
                }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Could not send ring") }
        }
    }

    fun equipOwnedRing(ring: CpRingDef) {
        val profile = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.equipRing(profile, ring.id)
                .onSuccess { _toastEvents.tryEmit("Equipped ${ring.emoji} ${ring.name}!") }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Could not equip ring") }
        }
    }

    fun setCpPartner(partnerUid: String, partnerName: String, partnerAvatar: Long) {
        viewModelScope.launch {
            repository.setCpPartner(partnerUid, partnerName, partnerAvatar)
                .onSuccess {
                    _toastEvents.tryEmit(
                        if (partnerName.isBlank()) "CP partner cleared" else "💖 Paired with $partnerName as CP!"
                    )
                }
                .onFailure { _toastEvents.tryEmit(it.message ?: "Could not update CP partner") }
        }
    }

    companion object {
        private const val TAG = "PlayVibeVM"
        private const val STOP_TIMEOUT_MS = 5000L
    }
}
