package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class PlayVibeRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google before continuing.")

    private fun todayUtcKey(): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        fmt.timeZone = TimeZone.getTimeZone("UTC")
        return fmt.format(Date())
    }

    private fun computeLevel(xp: Long): Long = (1L + xp / 200L).coerceIn(1L, 1_000_000_000L)

    private fun withBadge(existing: List<String>, badgeId: String): List<String> =
        if (existing.contains(badgeId)) existing.take(20) else (existing + badgeId).take(20)

    private fun withVipBadge(existing: List<String>, vipPoints: Long): List<String> {
        val lvl = computeVipTier(vipPoints).level
        var list = existing
        if (lvl >= 2) list = withBadge(list, "VIP_ELITE")
        if (lvl >= 10) list = withBadge(list, "VIP_ROYAL")
        if (lvl >= 20) list = withBadge(list, "VIP_EMPEROR")
        if (lvl >= 30) list = withBadge(list, "VIP_GOD")
        return list.take(20)
    }

    private fun appendClaimedReward(existing: List<String>, rewardId: String): List<String> {
        if (existing.contains(rewardId)) return existing.take(80)
        // Preserve permanent milestone IDs (VR_/CR_) when trimming daily task IDs
        val updated = (existing + rewardId)
        if (updated.size <= 80) return updated
        val permanent = updated.filter { it.startsWith("VR_") || it.startsWith("CR_") }
        val transient = updated.filterNot { it.startsWith("VR_") || it.startsWith("CR_") }
        val keepTransient = (80 - permanent.size).coerceAtLeast(0)
        return (permanent + transient.takeLast(keepTransient)).take(80)
    }

    private fun compactShort(v: Long): String = when {
        v >= 1_000_000_000_000L -> String.format("%.2fT", v / 1_000_000_000_000.0)
        v >= 1_000_000_000L -> String.format("%.1fB", v / 1_000_000_000.0)
        v >= 1_000_000L -> String.format("%.1fM", v / 1_000_000.0)
        v >= 10_000L -> String.format("%.1fK", v / 1_000.0)
        else -> v.toString()
    }

    private fun appendOwnedItem(existing: List<String>, itemId: String): List<String> =
        if (existing.contains(itemId)) existing.take(120) else (existing + itemId).take(120)

    private fun dmThreadId(uidA: String, uidB: String): String =
        listOf(uidA, uidB).sorted().joinToString("_").take(128)

    private fun <T> Flow<T>.logFirestoreErrors(op: OperationType, path: String, expectedUid: String): Flow<T> =
        catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            val toLog = fsError ?: (error as? Exception)
            if (toLog != null && auth.currentUser?.uid == expectedUid) {
                handleFirestoreError(toLog, op, path)
            }
            throw error
        }

    // --- Profile & Bootstrap ---

    suspend fun ensureUserProfile(defaultName: String): Result<UserProfile> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val userRef = db.collection("users").document(uid)
        val publicRef = db.collection("public_profiles").document(uid)
        return try {
            val snap = userRef.get().await()
            if (snap.exists()) {
                val profile = snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: UserProfile(userId = uid, displayName = defaultName)
                val pubSnap = publicRef.get().await()
                if (!pubSnap.exists()) {
                    publicRef.set(
                        mapOf(
                            "userId" to uid,
                            "displayName" to profile.displayName.take(40).ifBlank { "Player" },
                            "avatarStyle" to profile.avatarStyle.coerceIn(0L, 5L),
                            "frameStyle" to profile.frameStyle.coerceIn(0L, 3L),
                            "level" to profile.level.coerceIn(1L, 1_000_000_000L),
                            "xp" to profile.xp.coerceIn(0L, 100_000_000_000_000L),
                            "wins" to profile.wins.coerceIn(0L, 100_000_000L),
                            "vipLevel" to computeVipTier(profile.vipPoints).level.toLong().coerceIn(0L, 99999L),
                            "familyName" to profile.familyName.take(40),
                            "activeNameColor" to profile.activeNameColor.take(24),
                            "discoverable" to true,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
                Result.success(profile)
            } else {
                val safeName = defaultName.trim().take(40).ifBlank { "Player" }
                val avatar = (kotlin.math.abs(uid.hashCode()) % 6).toLong()
                val batch = db.batch()
                batch.set(
                    userRef,
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "bio" to "Ready to dominate the stage!",
                        "avatarStyle" to avatar,
                        "frameStyle" to 1L,
                        "level" to 1L,
                        "xp" to 0L,
                        "coins" to 1000L,
                        "gems" to 50L,
                        "wins" to 0L,
                        "gamesPlayed" to 0L,
                        "vipPoints" to 40L,
                        "familyId" to "",
                        "familyName" to "",
                        "badges" to listOf("FIRST_JOIN"),
                        "claimedRewards" to emptyList<String>(),
                        "dailyStreak" to 0L,
                        "lastClaimDay" to "",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    publicRef,
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "avatarStyle" to avatar,
                        "frameStyle" to 1L,
                        "level" to 1L,
                        "xp" to 0L,
                        "wins" to 0L,
                        "vipLevel" to 0L,
                        "familyName" to "",
                        "discoverable" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    userRef.collection("wallet_txns").document(),
                    mapOf(
                        "txnType" to "BONUS",
                        "title" to "Welcome M Coins Bonus",
                        "amount" to 1000L,
                        "balanceAfter" to 1000L,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.commit().await()
                val created = userRef.get().await()
                    .toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: UserProfile(userId = uid, displayName = safeName)
                Result.success(created)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid")
            Result.failure(e)
        }
    }

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { it.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(OperationType.GET, "users/$userId", userId)
        )
    }

    fun observeMatchHistory(userId: String): Flow<List<MatchRecord>> = flow {
        val path = "users/$userId/match_history"
        emitAll(
            db.collection("users").document(userId).collection("match_history")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(20)
                .snapshots()
                .map { snap -> snap.toObjects(MatchRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    fun observeWalletTxns(userId: String): Flow<List<WalletTxn>> = flow {
        val path = "users/$userId/wallet_txns"
        emitAll(
            db.collection("users").document(userId).collection("wallet_txns")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(30)
                .snapshots()
                .map { snap -> snap.toObjects(WalletTxn::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    fun observeFriends(userId: String): Flow<List<FriendEntry>> = flow {
        val path = "users/$userId/friends"
        emitAll(
            db.collection("users").document(userId).collection("friends")
                .snapshots()
                .map { snap -> snap.toObjects(FriendEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    fun observeLeaderboard(userId: String): Flow<List<PublicProfile>> = flow {
        emitAll(
            db.collection("public_profiles")
                .whereEqualTo("discoverable", true)
                .limit(50)
                .snapshots()
                .map { snap ->
                    snap.toObjects(PublicProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareByDescending<PublicProfile> { it.xp }.thenByDescending { it.wins })
                }
                .logFirestoreErrors(OperationType.LIST, "public_profiles", userId)
        )
    }

    suspend fun updateProfileCustomization(
        displayName: String,
        bio: String,
        avatarStyle: Long,
        frameStyle: Long
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val safeName = displayName.trim().take(40).ifBlank {
            return Result.failure(IllegalArgumentException("Name cannot be empty"))
        }
        val safeBio = bio.trim().take(160)
        val safeAvatar = avatarStyle.coerceIn(0L, 5L)
        val safeFrame = frameStyle.coerceIn(0L, 3L)
        return try {
            val batch = db.batch()
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "displayName" to safeName,
                    "bio" to safeBio,
                    "avatarStyle" to safeAvatar,
                    "frameStyle" to safeFrame,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("public_profiles").document(uid),
                mapOf(
                    "displayName" to safeName,
                    "avatarStyle" to safeAvatar,
                    "frameStyle" to safeFrame,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    // --- M Coins Wallet ---

    suspend fun claimDailyBonus(profile: UserProfile): Result<Long> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val today = todayUtcKey()
        if (profile.lastClaimDay == today) {
            return Result.failure(IllegalStateException("Daily bonus already claimed today"))
        }
        val newStreak = (profile.dailyStreak + 1L).coerceAtMost(3650L)
        val dayReward = rewardForStreakDay(newStreak)
        val bonusCoins = dayReward.coins
        val newCoins = (profile.coins + bonusCoins).coerceAtMost(100_000_000_000_000L)
        val newGems = (profile.gems + dayReward.gems).coerceAtMost(10_000_000_000_000L)
        val newVip = (profile.vipPoints + dayReward.vipPoints).coerceAtMost(100_000_000_000_000L)
        val userRef = db.collection("users").document(uid)
        return try {
            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "coins" to newCoins,
                    "gems" to newGems,
                    "vipPoints" to newVip,
                    "badges" to withVipBadge(profile.badges, newVip),
                    "dailyStreak" to newStreak,
                    "lastClaimDay" to today,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("public_profiles").document(uid),
                mapOf(
                    "vipLevel" to computeVipTier(newVip).level.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                userRef.collection("wallet_txns").document(),
                mapOf(
                    "txnType" to "BONUS",
                    "title" to "${dayReward.label} Login Reward",
                    "amount" to bonusCoins,
                    "balanceAfter" to newCoins,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(bonusCoins)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun topUpCoins(profile: UserProfile, pack: CoinTopUpPack): Result<Long> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val total = pack.totalCoins.coerceIn(1L, 100_000_000_000L)
        val newCoins = (profile.coins + total).coerceAtMost(100_000_000_000_000L)
        val newGems = (profile.gems + pack.gems).coerceAtMost(10_000_000_000_000L)
        val newVip = (profile.vipPoints + pack.vipPoints).coerceAtMost(100_000_000_000_000L)
        val badges = withVipBadge(withBadge(profile.badges, "TOP_UP_PRO"), newVip)
        val userRef = db.collection("users").document(uid)
        return try {
            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "coins" to newCoins,
                    "gems" to newGems,
                    "vipPoints" to newVip,
                    "badges" to badges,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("public_profiles").document(uid),
                mapOf(
                    "vipLevel" to computeVipTier(newVip).level.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                userRef.collection("wallet_txns").document(),
                mapOf(
                    "txnType" to "TOP_UP",
                    "title" to "${pack.title} (Demo Top-Up)".take(80),
                    "amount" to total,
                    "balanceAfter" to newCoins,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(total)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid/wallet_txns")
            Result.failure(e)
        }
    }

    suspend fun claimWalletReward(profile: UserProfile, title: String, amount: Long, vipBonus: Long): Result<Long> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val safeAmount = amount.coerceIn(1L, 50_000L)
        val newCoins = (profile.coins + safeAmount).coerceAtMost(100_000_000_000_000L)
        val newVip = (profile.vipPoints + vipBonus.coerceAtLeast(0L)).coerceAtMost(100_000_000_000_000L)
        val userRef = db.collection("users").document(uid)
        return try {
            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "coins" to newCoins,
                    "vipPoints" to newVip,
                    "badges" to withVipBadge(profile.badges, newVip),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("public_profiles").document(uid),
                mapOf(
                    "vipLevel" to computeVipTier(newVip).level.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                userRef.collection("wallet_txns").document(),
                mapOf(
                    "txnType" to "REWARD",
                    "title" to title.take(80),
                    "amount" to safeAmount,
                    "balanceAfter" to newCoins,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(safeAmount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid/wallet_txns")
            Result.failure(e)
        }
    }

    suspend fun recordMatchResult(
        profile: UserProfile,
        gameType: GameType,
        outcome: String,
        score: Long,
        coinsEarned: Long,
        xpEarned: Long
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val isWin = outcome == "WIN"
        val safeCoins = coinsEarned.coerceIn(0L, 10_000L)
        val safeXp = xpEarned.coerceIn(0L, 10_000L)
        val safeScore = score.coerceIn(0L, 100_000L)
        val newXp = (profile.xp + safeXp).coerceAtMost(100_000_000_000_000L)
        val newLevel = computeLevel(newXp)
        val newWins = (profile.wins + if (isWin) 1L else 0L).coerceAtMost(100_000_000L)
        val newPlayed = (profile.gamesPlayed + 1L).coerceAtMost(100_000_000L)
        val newTotalCoins = (profile.coins + safeCoins).coerceAtMost(100_000_000_000_000L)
        val newVip = (profile.vipPoints + if (isWin) 25L else 10L).coerceAtMost(100_000_000_000_000L)
        val badges = withVipBadge(
            if (isWin) withBadge(profile.badges, "FIRST_WIN") else profile.badges,
            newVip
        )

        return try {
            val userRef = db.collection("users").document(uid)
            val batch = db.batch()
            batch.set(
                userRef.collection("match_history").document(),
                mapOf(
                    "gameType" to gameType.name,
                    "title" to gameType.label.take(80),
                    "outcome" to outcome,
                    "score" to safeScore,
                    "coinsEarned" to safeCoins,
                    "xpEarned" to safeXp,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                userRef.collection("wallet_txns").document(),
                mapOf(
                    "txnType" to "GAME_WIN",
                    "title" to "${gameType.label} ($outcome)",
                    "amount" to safeCoins,
                    "balanceAfter" to newTotalCoins,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                userRef,
                mapOf(
                    "coins" to newTotalCoins,
                    "xp" to newXp,
                    "level" to newLevel,
                    "wins" to newWins,
                    "gamesPlayed" to newPlayed,
                    "vipPoints" to newVip,
                    "badges" to badges,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("public_profiles").document(uid),
                mapOf(
                    "xp" to newXp,
                    "level" to newLevel,
                    "wins" to newWins,
                    "vipLevel" to computeVipTier(newVip).level.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid/match_history")
            Result.failure(e)
        }
    }

    // --- Families & Ranking ---

    fun observeFamilies(userId: String): Flow<List<Family>> = flow {
        emitAll(
            db.collection("families")
                .whereEqualTo("visibility", "PUBLIC")
                .limit(40)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Family::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.gloryPoints }
                }
                .logFirestoreErrors(OperationType.LIST, "families", userId)
        )
    }

    suspend fun createFamily(
        profile: UserProfile,
        name: String,
        motto: String,
        emblemStyle: Long
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val safeName = name.trim().take(36)
        if (safeName.length < 2) return Result.failure(IllegalArgumentException("Family name must be at least 2 characters"))
        val safeMotto = motto.trim().take(120).ifBlank { "Together we rule PlayVibe!" }
        val famRef = db.collection("families").document()
        val badges = withBadge(profile.badges, "FAMILY_STAR")
        return try {
            val batch = db.batch()
            batch.set(
                famRef,
                mapOf(
                    "leaderId" to uid,
                    "leaderName" to profile.displayName.trim().take(40).ifBlank { "Leader" },
                    "name" to safeName,
                    "motto" to safeMotto,
                    "emblemStyle" to emblemStyle.coerceIn(0L, 5L),
                    "gloryPoints" to 100L,
                    "memberCount" to 1L,
                    "memberUids" to listOf(uid),
                    "visibility" to "PUBLIC",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "familyId" to famRef.id,
                    "familyName" to safeName,
                    "badges" to badges,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("public_profiles").document(uid),
                mapOf(
                    "familyName" to safeName,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(famRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "families")
            Result.failure(e)
        }
    }

    suspend fun joinFamily(profile: UserProfile, family: Family): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val members = family.memberUids.toMutableList()
        if (!members.contains(uid)) {
            if (members.size >= 50) return Result.failure(IllegalStateException("Family is full (50/50)"))
            members.add(uid)
        }
        val badges = withBadge(profile.badges, "FAMILY_STAR")
        return try {
            val batch = db.batch()
            batch.update(
                db.collection("families").document(family.id),
                mapOf(
                    "memberUids" to members,
                    "memberCount" to members.size.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "familyId" to family.id,
                    "familyName" to family.name.take(40),
                    "badges" to badges,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("public_profiles").document(uid),
                mapOf(
                    "familyName" to family.name.take(40),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "families/${family.id}")
            Result.failure(e)
        }
    }

    suspend fun leaveFamily(profile: UserProfile, family: Family): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val members = family.memberUids.filter { it != uid }
        return try {
            val batch = db.batch()
            batch.update(
                db.collection("families").document(family.id),
                mapOf(
                    "memberUids" to members,
                    "memberCount" to members.size.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "familyId" to "",
                    "familyName" to "",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("public_profiles").document(uid),
                mapOf(
                    "familyName" to "",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "families/${family.id}")
            Result.failure(e)
        }
    }

    suspend fun donateToFamily(profile: UserProfile, family: Family, amount: Long): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val safeAmt = amount.coerceIn(10L, 1_000_000L)
        if (profile.coins < safeAmt) {
            return Result.failure(IllegalStateException("Not enough M Coins!"))
        }
        val newCoins = (profile.coins - safeAmt).coerceAtLeast(0L)
        val newVip = (profile.vipPoints + safeAmt).coerceAtMost(100_000_000_000_000L)
        val newGlory = (family.gloryPoints + safeAmt * 2L).coerceAtMost(100_000_000_000_000L)
        val userRef = db.collection("users").document(uid)
        return try {
            val batch = db.batch()
            batch.update(
                db.collection("families").document(family.id),
                mapOf(
                    "gloryPoints" to newGlory,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                userRef,
                mapOf(
                    "coins" to newCoins,
                    "vipPoints" to newVip,
                    "badges" to withVipBadge(profile.badges, newVip),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("public_profiles").document(uid),
                mapOf(
                    "vipLevel" to computeVipTier(newVip).level.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                userRef.collection("wallet_txns").document(),
                mapOf(
                    "txnType" to "FAMILY_DONATE",
                    "title" to "Donated to ${family.name.take(40)}",
                    "amount" to -safeAmt,
                    "balanceAfter" to newCoins,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "families/${family.id}")
            Result.failure(e)
        }
    }

    suspend fun playFamilyGacha(
        profile: UserProfile,
        family: Family?,
        pullCount: Int
    ): Result<List<RewardOpenResult>> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val safePulls = if (pullCount >= 5) 5 else 1
        val cost = if (safePulls == 5) 450L else 100L
        if (profile.coins < cost) {
            return Result.failure(IllegalStateException("Need $cost M Coins for ${safePulls}x Gacha!"))
        }
        val totalWeight = GACHA_PRIZES.sumOf { it.weight }
        val results = mutableListOf<RewardOpenResult>()
        repeat(safePulls) {
            var r = kotlin.random.Random.nextInt(totalWeight)
            var picked = GACHA_PRIZES.first()
            for (p in GACHA_PRIZES) {
                if (r < p.weight) {
                    picked = p
                    break
                }
                r -= p.weight
            }
            results.add(
                RewardOpenResult(
                    title = picked.label,
                    rarity = picked.rarity,
                    emoji = picked.emoji,
                    coinsWon = picked.coins,
                    gemsWon = picked.gems,
                    vipPointsWon = picked.vipPoints,
                    charmWon = picked.charm,
                    gloryWon = picked.glory,
                    accentHex = picked.accentHex
                )
            )
        }
        val totalCoinsWon = results.sumOf { it.coinsWon }
        val totalGemsWon = results.sumOf { it.gemsWon }
        val totalVipWon = results.sumOf { it.vipPointsWon }
        val totalCharmWon = results.sumOf { it.charmWon }
        val totalGloryWon = results.sumOf { it.gloryWon }
        val afterSpend = (profile.coins - cost).coerceAtLeast(0L)
        val finalCoins = (afterSpend + totalCoinsWon).coerceAtMost(100_000_000_000_000L)
        val newGems = (profile.gems + totalGemsWon).coerceAtMost(10_000_000_000_000L)
        val newVip = (profile.vipPoints + totalVipWon).coerceAtMost(100_000_000_000_000L)
        val newCharm = (profile.charm + totalCharmWon).coerceAtMost(100_000_000_000_000L)
        val newVipLvl = computeVipTier(newVip).level.toLong().coerceIn(0L, 99999L)
        val badges = withVipBadge(profile.badges, newVip).let {
            if (computeCharmTier(newCharm).level >= 25) withBadge(it, "CHARM_KING") else it
        }
        val userRef = db.collection("users").document(uid)
        return try {
            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "coins" to finalCoins,
                    "gems" to newGems,
                    "vipPoints" to newVip,
                    "charm" to newCharm,
                    "badges" to badges,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("public_profiles").document(uid),
                mapOf(
                    "vipLevel" to newVipLvl,
                    "charm" to newCharm,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (family != null) {
                batch.update(
                    db.collection("families").document(family.id),
                    mapOf(
                        "gloryPoints" to (family.gloryPoints + totalGloryWon).coerceAtMost(100_000_000_000_000L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.set(
                userRef.collection("wallet_txns").document(),
                mapOf(
                    "txnType" to "GACHA",
                    "title" to "Family Gacha ${safePulls}x (Won +${compactShort(totalCoinsWon)} M)".take(80),
                    "amount" to (totalCoinsWon - cost),
                    "balanceAfter" to finalCoins,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(results)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid/wallet_txns")
            Result.failure(e)
        }
    }

    suspend fun claimFamilyTask(
        profile: UserProfile,
        family: Family?,
        task: FamilyTaskDef
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val claimKey = "${task.id}_${todayUtcKey()}"
        if (profile.claimedRewards.contains(claimKey)) {
            return Result.failure(IllegalStateException("Task already claimed today!"))
        }
        val newCoins = (profile.coins + task.coins).coerceAtMost(100_000_000_000_000L)
        val newVip = (profile.vipPoints + task.vipPoints).coerceAtMost(100_000_000_000_000L)
        val newCharm = (profile.charm + task.charm).coerceAtMost(100_000_000_000_000L)
        val newClaimed = appendClaimedReward(profile.claimedRewards, claimKey)
        val badges = withVipBadge(profile.badges, newVip).let {
            if (computeCharmTier(newCharm).level >= 25) withBadge(it, "CHARM_KING") else it
        }
        val userRef = db.collection("users").document(uid)
        return try {
            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "coins" to newCoins,
                    "vipPoints" to newVip,
                    "charm" to newCharm,
                    "badges" to badges,
                    "claimedRewards" to newClaimed,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("public_profiles").document(uid),
                mapOf(
                    "vipLevel" to computeVipTier(newVip).level.toLong().coerceIn(0L, 99999L),
                    "charm" to newCharm,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (family != null) {
                batch.update(
                    db.collection("families").document(family.id),
                    mapOf(
                        "gloryPoints" to (family.gloryPoints + task.glory).coerceAtMost(100_000_000_000_000L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.set(
                userRef.collection("wallet_txns").document(),
                mapOf(
                    "txnType" to "REWARD",
                    "title" to "${task.emoji} ${task.title} Task".take(80),
                    "amount" to task.coins,
                    "balanceAfter" to newCoins,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun openRareChest(
        profile: UserProfile,
        family: Family?,
        chest: RareChestDef
    ): Result<RewardOpenResult> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        if (profile.coins < chest.costCoins) {
            return Result.failure(IllegalStateException("Need ${compactShort(chest.costCoins)} M Coins for ${chest.name}!"))
        }
        val rollCoins = if (chest.maxCoins > chest.minCoins) {
            kotlin.random.Random.nextLong(chest.minCoins, chest.maxCoins + 1L)
        } else chest.minCoins
        val afterSpend = (profile.coins - chest.costCoins).coerceAtLeast(0L)
        val finalCoins = (afterSpend + rollCoins).coerceAtMost(100_000_000_000_000L)
        val newGems = (profile.gems + chest.gems).coerceAtMost(10_000_000_000_000L)
        val newVip = (profile.vipPoints + chest.vipPoints).coerceAtMost(100_000_000_000_000L)
        val newCharm = (profile.charm + chest.charm).coerceAtMost(100_000_000_000_000L)
        val badges = withVipBadge(profile.badges, newVip).let {
            if (computeCharmTier(newCharm).level >= 25) withBadge(it, "CHARM_KING") else it
        }
        val userRef = db.collection("users").document(uid)
        val result = RewardOpenResult(
            title = chest.name,
            rarity = chest.rarity,
            emoji = chest.emoji,
            coinsWon = rollCoins,
            gemsWon = chest.gems,
            vipPointsWon = chest.vipPoints,
            charmWon = chest.charm,
            gloryWon = chest.glory,
            accentHex = chest.accentHex
        )
        return try {
            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "coins" to finalCoins,
                    "gems" to newGems,
                    "vipPoints" to newVip,
                    "charm" to newCharm,
                    "badges" to badges,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("public_profiles").document(uid),
                mapOf(
                    "vipLevel" to computeVipTier(newVip).level.toLong().coerceIn(0L, 99999L),
                    "charm" to newCharm,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (family != null) {
                batch.update(
                    db.collection("families").document(family.id),
                    mapOf(
                        "gloryPoints" to (family.gloryPoints + chest.glory).coerceAtMost(100_000_000_000_000L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.set(
                userRef.collection("wallet_txns").document(),
                mapOf(
                    "txnType" to "CHEST",
                    "title" to "${chest.emoji} ${chest.name} (+${compactShort(rollCoins)} M)".take(80),
                    "amount" to (rollCoins - chest.costCoins),
                    "balanceAfter" to finalCoins,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(result)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid/wallet_txns")
            Result.failure(e)
        }
    }

    suspend fun claimMilestoneReward(
        profile: UserProfile,
        reward: MilestoneReward,
        isVip: Boolean
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        if (profile.claimedRewards.contains(reward.id)) {
            return Result.failure(IllegalStateException("Reward already claimed!"))
        }
        val currentLevel = if (isVip) computeVipTier(profile.vipPoints).level else computeCharmTier(profile.charm).level
        if (currentLevel < reward.targetLevel) {
            val label = if (isVip) "VIP" else "Charm"
            return Result.failure(IllegalStateException("Reach $label ${reward.targetLevel} to unlock!"))
        }
        val newCoins = (profile.coins + reward.coins).coerceAtMost(100_000_000_000_000L)
        val newGems = (profile.gems + reward.gems).coerceAtMost(10_000_000_000_000L)
        val newVip = (profile.vipPoints + if (isVip) 0L else reward.bonusStat).coerceAtMost(100_000_000_000_000L)
        val newCharm = (profile.charm + if (isVip) reward.bonusStat else 0L).coerceAtMost(100_000_000_000_000L)
        val newClaimed = appendClaimedReward(profile.claimedRewards, reward.id)
        val badges = withVipBadge(profile.badges, newVip).let {
            if (computeCharmTier(newCharm).level >= 25) withBadge(it, "CHARM_KING") else it
        }
        val userRef = db.collection("users").document(uid)
        return try {
            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "coins" to newCoins,
                    "gems" to newGems,
                    "vipPoints" to newVip,
                    "charm" to newCharm,
                    "badges" to badges,
                    "claimedRewards" to newClaimed,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("public_profiles").document(uid),
                mapOf(
                    "vipLevel" to computeVipTier(newVip).level.toLong().coerceIn(0L, 99999L),
                    "charm" to newCharm,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                userRef.collection("wallet_txns").document(),
                mapOf(
                    "txnType" to if (isVip) "VIP_REWARD" else "CHARM_REWARD",
                    "title" to "${reward.title} Reward".take(80),
                    "amount" to reward.coins,
                    "balanceAfter" to newCoins,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid")
            Result.failure(e)
        }
    }

    // --- Friends & 1:1 Direct Chat ---

    suspend fun addFriend(profile: UserProfile, target: PublicProfile): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        if (target.userId == uid) return Result.failure(IllegalArgumentException("Cannot add yourself"))
        val userRef = db.collection("users").document(uid)
        return try {
            val batch = db.batch()
            batch.set(
                userRef.collection("friends").document(target.userId),
                mapOf(
                    "friendUid" to target.userId,
                    "displayName" to target.displayName.take(40).ifBlank { "Player" },
                    "avatarStyle" to target.avatarStyle.coerceIn(0L, 5L),
                    "vipLevel" to target.vipLevel.coerceIn(0L, 99999L),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                userRef,
                mapOf(
                    "badges" to withBadge(profile.badges, "SOCIAL_PRO"),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "users/$uid/friends/${target.userId}")
            Result.failure(e)
        }
    }

    suspend fun removeFriend(friendUid: String): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        return try {
            db.collection("users").document(uid).collection("friends").document(friendUid).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/$uid/friends/$friendUid")
            Result.failure(e)
        }
    }

    fun observeDmThreads(userId: String): Flow<List<DmThread>> = flow {
        emitAll(
            db.collection("dm_threads")
                .whereArrayContains("memberUids", userId)
                .limit(30)
                .snapshots()
                .map { snap ->
                    snap.toObjects(DmThread::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(OperationType.LIST, "dm_threads", userId)
        )
    }

    fun observeDmMessages(threadId: String, userId: String): Flow<List<DmMessage>> = flow {
        val path = "dm_threads/$threadId/messages"
        emitAll(
            db.collection("dm_threads").document(threadId).collection("messages")
                .whereArrayContains("memberUids", userId)
                .limit(80)
                .snapshots()
                .map { snap ->
                    snap.toObjects(DmMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    suspend fun openOrCreateDmThread(
        profile: UserProfile,
        otherUid: String,
        otherName: String,
        otherAvatar: Long
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val threadId = dmThreadId(uid, otherUid)
        val threadRef = db.collection("dm_threads").document(threadId)
        return try {
            val snap = threadRef.get().await()
            if (!snap.exists()) {
                val sorted = listOf(uid, otherUid).sorted()
                threadRef.set(
                    mapOf(
                        "memberUids" to sorted,
                        "memberNames" to mapOf(
                            uid to profile.displayName.take(40).ifBlank { "Player" },
                            otherUid to otherName.take(40).ifBlank { "Player" }
                        ),
                        "memberAvatars" to mapOf(
                            uid to profile.avatarStyle.coerceIn(0L, 5L),
                            otherUid to otherAvatar.coerceIn(0L, 5L)
                        ),
                        "lastMessage" to "Started a chat!",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(threadId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, threadRef.path)
            Result.failure(e)
        }
    }

    suspend fun sendDmMessage(
        thread: DmThread,
        profile: UserProfile,
        text: String
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val safeText = text.trim().take(280)
        if (safeText.isEmpty()) return Result.failure(IllegalArgumentException("Message cannot be empty"))
        val threadRef = db.collection("dm_threads").document(thread.id)
        return try {
            val batch = db.batch()
            batch.set(
                threadRef.collection("messages").document(),
                mapOf(
                    "senderId" to uid,
                    "senderName" to profile.displayName.take(40).ifBlank { "Player" },
                    "text" to safeText,
                    "memberUids" to thread.memberUids,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                threadRef,
                mapOf(
                    "lastMessage" to safeText.take(240),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, threadRef.path)
            Result.failure(e)
        }
    }

    // --- Live Party Rooms ---

    fun observeRooms(userId: String): Flow<List<PartyRoom>> = flow {
        emitAll(
            db.collection("party_rooms")
                .whereEqualTo("visibility", "PUBLIC")
                .limit(40)
                .snapshots()
                .map { snap ->
                    snap.toObjects(PartyRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { it.roomStatus == "LIVE" }
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(OperationType.LIST, "party_rooms", userId)
        )
    }

    fun observeRoom(roomId: String, userId: String): Flow<PartyRoom?> = flow {
        emitAll(
            db.collection("party_rooms").document(roomId)
                .snapshots()
                .map { it.toObject(PartyRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(OperationType.GET, "party_rooms/$roomId", userId)
        )
    }

    fun observeSeats(roomId: String, userId: String): Flow<List<RoomSeat>> = flow {
        emitAll(
            db.collection("party_rooms").document(roomId).collection("seats")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(RoomSeat::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.seatIndex }
                }
                .logFirestoreErrors(OperationType.LIST, "party_rooms/$roomId/seats", userId)
        )
    }

    fun observeMessages(roomId: String, userId: String): Flow<List<RoomMessage>> = flow {
        emitAll(
            db.collection("party_rooms").document(roomId).collection("messages")
                .whereEqualTo("visibility", "PUBLIC")
                .limit(80)
                .snapshots()
                .map { snap ->
                    snap.toObjects(RoomMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(OperationType.LIST, "party_rooms/$roomId/messages", userId)
        )
    }

    suspend fun createPartyRoom(
        profile: UserProfile,
        title: String,
        category: RoomCategory,
        topic: String
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val safeTitle = title.trim().take(60)
        if (safeTitle.length < 2) return Result.failure(IllegalArgumentException("Room title must be at least 2 characters"))
        val safeTopic = topic.trim().take(100).ifBlank { "Come chill, talk & play!" }
        val safeHost = profile.displayName.trim().take(40).ifBlank { "Host" }
        return try {
            val roomRef = db.collection("party_rooms").document()
            roomRef.set(
                mapOf(
                    "hostId" to uid,
                    "hostName" to safeHost,
                    "title" to safeTitle,
                    "category" to category.name,
                    "visibility" to "PUBLIC",
                    "activeTopic" to safeTopic,
                    "memberCount" to 1L,
                    "giftTotal" to 0L,
                    "roomStatus" to "LIVE",
                    "themeId" to "NEON_NIGHT",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val seatBatch = db.batch()
            seatBatch.set(
                roomRef.collection("seats").document("seat_0"),
                mapOf(
                    "seatIndex" to 0L,
                    "occupantId" to uid,
                    "occupantName" to safeHost,
                    "avatarStyle" to profile.avatarStyle.coerceIn(0L, 5L),
                    "vipLevel" to computeVipTier(profile.vipPoints).level.toLong(),
                    "activeTag" to profile.activeTag.take(24),
                    "activeNameColor" to profile.activeNameColor.take(24),
                    "muted" to true,
                    "speaking" to false,
                    "visibility" to "PUBLIC",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            seatBatch.set(
                roomRef.collection("messages").document(),
                mapOf(
                    "senderId" to uid,
                    "senderName" to safeHost,
                    "avatarStyle" to profile.avatarStyle.coerceIn(0L, 5L),
                    "vipLevel" to computeVipTier(profile.vipPoints).level.toLong(),
                    "activeTag" to profile.activeTag.take(24),
                    "activeNameColor" to profile.activeNameColor.take(24),
                    "text" to "Welcome to $safeTitle! Tap any mic seat to join.",
                    "msgType" to "SYSTEM",
                    "visibility" to "PUBLIC",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            seatBatch.commit().await()
            Result.success(roomRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "party_rooms")
            Result.failure(e)
        }
    }

    suspend fun toggleSeat(
        roomId: String,
        seatIndex: Int,
        currentSeat: RoomSeat?,
        profile: UserProfile
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val safeName = profile.displayName.trim().take(40).ifBlank { "Player" }
        val seatRef = db.collection("party_rooms").document(roomId)
            .collection("seats").document("seat_$seatIndex")
        val vipLvl = computeVipTier(profile.vipPoints).level.toLong()
        return try {
            when {
                currentSeat == null -> {
                    seatRef.set(
                        mapOf(
                            "seatIndex" to seatIndex.toLong(),
                            "occupantId" to uid,
                            "occupantName" to safeName,
                            "avatarStyle" to profile.avatarStyle.coerceIn(0L, 5L),
                            "vipLevel" to vipLvl,
                            "activeTag" to profile.activeTag.take(24),
                            "activeNameColor" to profile.activeNameColor.take(24),
                            "muted" to true,
                            "speaking" to false,
                            "visibility" to "PUBLIC",
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
                currentSeat.occupantId == uid -> {
                    seatRef.update(
                        mapOf(
                            "occupantId" to "",
                            "occupantName" to "",
                            "vipLevel" to 0L,
                            "activeTag" to "",
                            "activeNameColor" to "",
                            "muted" to true,
                            "speaking" to false,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
                currentSeat.occupantId.isBlank() -> {
                    seatRef.update(
                        mapOf(
                            "occupantId" to uid,
                            "occupantName" to safeName,
                            "avatarStyle" to profile.avatarStyle.coerceIn(0L, 5L),
                            "vipLevel" to vipLvl,
                            "activeTag" to profile.activeTag.take(24),
                            "activeNameColor" to profile.activeNameColor.take(24),
                            "muted" to true,
                            "speaking" to false,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
                else -> return Result.failure(IllegalStateException("Seat is already occupied"))
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, seatRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateSeatMicState(
        roomId: String,
        seatIndex: Int,
        muted: Boolean,
        speaking: Boolean
    ): Result<Unit> {
        try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val seatRef = db.collection("party_rooms").document(roomId)
            .collection("seats").document("seat_$seatIndex")
        return try {
            seatRef.update(
                mapOf(
                    "muted" to muted,
                    "speaking" to (!muted && speaking),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, seatRef.path)
            Result.failure(e)
        }
    }

    suspend fun sendRoomMessage(
        roomId: String,
        profile: UserProfile,
        text: String,
        msgType: String = "CHAT",
        giftId: String? = null
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val safeText = text.trim().take(240)
        if (safeText.isEmpty()) return Result.failure(IllegalArgumentException("Message cannot be empty"))
        val msgRef = db.collection("party_rooms").document(roomId).collection("messages").document()
        val payload = mapOf(
            "senderId" to uid,
            "senderName" to profile.displayName.trim().take(40).ifBlank { "Player" },
            "avatarStyle" to profile.avatarStyle.coerceIn(0L, 5L),
            "vipLevel" to computeVipTier(profile.vipPoints).level.toLong(),
            "activeTag" to profile.activeTag.take(24),
            "activeNameColor" to profile.activeNameColor.take(24),
            "text" to safeText,
            "msgType" to msgType,
            "giftId" to giftId?.take(32),
            "visibility" to "PUBLIC",
            "createdAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null }
        return try {
            msgRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, msgRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateRoomTheme(roomId: String, themeId: String): Result<Unit> {
        try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val safeTheme = ROOM_THEMES.firstOrNull { it.id == themeId }?.id ?: "NEON_NIGHT"
        val roomRef = db.collection("party_rooms").document(roomId)
        return try {
            roomRef.update(
                mapOf(
                    "themeId" to safeTheme,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, roomRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateRoomCategory(roomId: String, category: RoomCategory): Result<Unit> {
        try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val roomRef = db.collection("party_rooms").document(roomId)
        return try {
            roomRef.update(
                mapOf(
                    "category" to category.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, roomRef.path)
            Result.failure(e)
        }
    }

    suspend fun sendGift(
        room: PartyRoom,
        profile: UserProfile,
        gift: GiftItem,
        quantity: Int = 1
    ): Result<GiftSendResult> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val safeQty = quantity.coerceIn(1, 1314)
        val totalCost = gift.costCoins * safeQty.toLong()
        if (profile.coins < totalCost) {
            return Result.failure(IllegalStateException("Need ${compactShort(totalCost)} M Coins! Top-Up or lower qty."))
        }
        val safeSender = profile.displayName.trim().take(40).ifBlank { "Player" }
        val roomRef = db.collection("party_rooms").document(room.id)
        val userRef = db.collection("users").document(uid)

        // Lucky Coins Return roll: 15% common, 30% lucky, 50% super, 100% JACKPOT
        val roll = kotlin.random.Random.nextInt(100)
        val returnPct = when {
            roll < 5 -> 100
            roll < 15 -> 50
            roll < 40 -> 30
            else -> 15
        }
        val coinsReturn = ((totalCost * returnPct) / 100L).coerceAtLeast(1L)
        val charmReturn = (totalCost + (totalCost / 4L)).coerceAtLeast(10L)

        val afterSpend = (profile.coins - totalCost).coerceAtLeast(0L)
        val finalCoins = (afterSpend + coinsReturn).coerceAtMost(900_000_000_000_000L)
        val newCharm = (profile.charm + charmReturn).coerceAtMost(900_000_000_000_000L)
        val newXp = (profile.xp + (totalCost / 2L).coerceAtLeast(10L)).coerceAtMost(900_000_000_000_000L)
        val newVip = (profile.vipPoints + totalCost).coerceAtMost(900_000_000_000_000L)
        val newVipLevel = computeVipTier(newVip).level.coerceIn(0, 99999)
        val charmTierLevel = computeCharmTier(newCharm).level
        val withGiftBadge = withVipBadge(withBadge(profile.badges, "HIGH_ROLLER"), newVip)
        val badges = if (charmTierLevel >= 25) withBadge(withGiftBadge, "CHARM_KING") else withGiftBadge
        val qtyPrefix = if (safeQty > 1) "${safeQty}x " else ""
        return try {
            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "coins" to finalCoins,
                    "charm" to newCharm,
                    "xp" to newXp,
                    "level" to computeLevel(newXp),
                    "vipPoints" to newVip,
                    "badges" to badges,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("public_profiles").document(uid),
                mapOf(
                    "xp" to newXp,
                    "level" to computeLevel(newXp),
                    "vipLevel" to newVipLevel.toLong(),
                    "charm" to newCharm,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                userRef.collection("wallet_txns").document(),
                mapOf(
                    "txnType" to "GIFT_SENT",
                    "title" to "${qtyPrefix}${gift.emoji} ${gift.name} in ${room.title.take(20)}".take(80),
                    "amount" to -totalCost,
                    "balanceAfter" to afterSpend,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                userRef.collection("wallet_txns").document(),
                mapOf(
                    "txnType" to "BONUS",
                    "title" to "Lucky Return ${returnPct}% (${qtyPrefix}${gift.name})".take(80),
                    "amount" to coinsReturn,
                    "balanceAfter" to finalCoins,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                roomRef,
                mapOf(
                    "giftTotal" to (room.giftTotal + totalCost).coerceAtMost(900_000_000_000_000L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                roomRef.collection("messages").document(),
                mapOf(
                    "senderId" to uid,
                    "senderName" to safeSender,
                    "avatarStyle" to profile.avatarStyle.coerceIn(0L, 5L),
                    "vipLevel" to newVipLevel.toLong(),
                    "activeTag" to profile.activeTag.take(24),
                    "activeNameColor" to profile.activeNameColor.take(24),
                    "text" to "sent ${qtyPrefix}${gift.emoji} ${gift.name} • Return +${compactShort(coinsReturn)}M (${returnPct}%) • +${compactShort(charmReturn)} Charm".take(240),
                    "msgType" to "GIFT",
                    "giftId" to gift.id,
                    "visibility" to "PUBLIC",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(
                GiftSendResult(
                    quantity = safeQty,
                    totalSpent = totalCost,
                    coinsReturn = coinsReturn,
                    charmReturn = charmReturn,
                    returnPct = returnPct,
                    senderVipLevel = newVipLevel
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, roomRef.path)
            Result.failure(e)
        }
    }

    suspend fun closeRoom(roomId: String): Result<Unit> {
        try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val roomRef = db.collection("party_rooms").document(roomId)
        return try {
            roomRef.update(
                mapOf(
                    "roomStatus" to "CLOSED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, roomRef.path)
            Result.failure(e)
        }
    }

    // --- Social Club Moments ---

    fun observeMoments(userId: String): Flow<List<ClubMoment>> = flow {
        emitAll(
            db.collection("moments")
                .whereEqualTo("visibility", "PUBLIC")
                .limit(50)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ClubMoment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(OperationType.LIST, "moments", userId)
        )
    }

    suspend fun postMoment(
        profile: UserProfile,
        content: String,
        tag: MomentTag
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val safeContent = content.trim().take(280)
        if (safeContent.isEmpty()) return Result.failure(IllegalArgumentException("Write something first!"))
        val ref = db.collection("moments").document()
        return try {
            ref.set(
                mapOf(
                    "authorId" to uid,
                    "authorName" to profile.displayName.trim().take(40).ifBlank { "Player" },
                    "avatarStyle" to profile.avatarStyle.coerceIn(0L, 5L),
                    "content" to safeContent,
                    "tag" to tag.name,
                    "likesCount" to 0L,
                    "likedByUids" to emptyList<String>(),
                    "visibility" to "PUBLIC",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun toggleMomentLike(moment: ClubMoment): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val currentLikes = moment.likedByUids.toMutableList()
        if (currentLikes.contains(uid)) {
            currentLikes.remove(uid)
        } else if (currentLikes.size < 50) {
            currentLikes.add(uid)
        }
        val ref = db.collection("moments").document(moment.id)
        return try {
            ref.update(
                mapOf(
                    "likedByUids" to currentLikes,
                    "likesCount" to currentLikes.size.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun deleteMoment(momentId: String): Result<Unit> {
        try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val ref = db.collection("moments").document(momentId)
        return try {
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, ref.path)
            Result.failure(e)
        }
    }

    // --- Shop, Tags, CP Partner & Luxury Rings ---

    suspend fun buyShopItem(
        profile: UserProfile,
        itemKey: String,
        title: String,
        costCoins: Long,
        activateTagId: String? = null,
        activateNameColorId: String? = null
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val safeCost = costCoins.coerceAtLeast(0L)
        val alreadyOwned = profile.ownedItems.contains(itemKey) || safeCost == 0L
        if (!alreadyOwned && profile.coins < safeCost) {
            return Result.failure(IllegalStateException("Need ${compactShort(safeCost)} M Coins! Top-Up first."))
        }
        val newCoins = if (alreadyOwned) profile.coins else (profile.coins - safeCost).coerceAtLeast(0L)
        val newVip = if (alreadyOwned) profile.vipPoints else (profile.vipPoints + safeCost).coerceAtMost(900_000_000_000_000L)
        val newOwned = appendOwnedItem(profile.ownedItems, itemKey)
        val newTag = activateTagId ?: profile.activeTag
        val newNameColor = activateNameColorId ?: profile.activeNameColor
        val userRef = db.collection("users").document(uid)
        return try {
            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "coins" to newCoins,
                    "vipPoints" to newVip,
                    "ownedItems" to newOwned,
                    "activeTag" to newTag.take(24),
                    "activeNameColor" to newNameColor.take(24),
                    "badges" to withVipBadge(profile.badges, newVip),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("public_profiles").document(uid),
                mapOf(
                    "vipLevel" to computeVipTier(newVip).level.toLong().coerceIn(0L, 99999L),
                    "activeTag" to newTag.take(24),
                    "activeNameColor" to newNameColor.take(24),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (!alreadyOwned && safeCost > 0L) {
                batch.set(
                    userRef.collection("wallet_txns").document(),
                    mapOf(
                        "txnType" to "SHOP",
                        "title" to title.take(80),
                        "amount" to -safeCost,
                        "balanceAfter" to newCoins,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun equipTag(profile: UserProfile, tagId: String): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val safeTag = tagId.take(24)
        return try {
            val batch = db.batch()
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "activeTag" to safeTag,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("public_profiles").document(uid),
                mapOf(
                    "activeTag" to safeTag,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun equipNameColor(profile: UserProfile, colorId: String): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val safeColor = colorId.take(24)
        return try {
            val batch = db.batch()
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "activeNameColor" to safeColor,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("public_profiles").document(uid),
                mapOf(
                    "activeNameColor" to safeColor,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun equipRing(profile: UserProfile, ringId: String): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val safeRing = ringId.take(32)
        return try {
            val batch = db.batch()
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "activeRingId" to safeRing,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("public_profiles").document(uid),
                mapOf(
                    "activeRingId" to safeRing,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun setCpPartner(
        partnerUid: String,
        partnerName: String,
        partnerAvatar: Long
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "cpPartnerUid" to partnerUid.take(128),
                    "cpPartnerName" to partnerName.trim().take(40),
                    "cpPartnerAvatar" to partnerAvatar.coerceIn(0L, 5L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun giftCpRing(profile: UserProfile, ring: CpRingDef): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        if (profile.coins < ring.priceCoins) {
            return Result.failure(IllegalStateException("Need ${compactShort(ring.priceCoins)} M Coins for ${ring.name}!"))
        }
        val newCoins = (profile.coins - ring.priceCoins).coerceAtLeast(0L)
        val newCpPoints = (profile.cpPoints + ring.cpPointsBonus).coerceAtMost(900_000_000_000_000L)
        val newCharm = (profile.charm + ring.charmBonus).coerceAtMost(900_000_000_000_000L)
        val newVip = (profile.vipPoints + ring.vipBonus).coerceAtMost(900_000_000_000_000L)
        val newOwned = appendOwnedItem(profile.ownedItems, "ring_${ring.id}")
        val badges = withVipBadge(profile.badges, newVip).let {
            if (computeCharmTier(newCharm).level >= 25) withBadge(it, "CHARM_KING") else it
        }
        val userRef = db.collection("users").document(uid)
        return try {
            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "coins" to newCoins,
                    "cpPoints" to newCpPoints,
                    "charm" to newCharm,
                    "vipPoints" to newVip,
                    "ownedItems" to newOwned,
                    "activeRingId" to ring.id.take(32),
                    "badges" to badges,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("public_profiles").document(uid),
                mapOf(
                    "vipLevel" to computeVipTier(newVip).level.toLong().coerceIn(0L, 99999L),
                    "charm" to newCharm,
                    "activeRingId" to ring.id.take(32),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                userRef.collection("wallet_txns").document(),
                mapOf(
                    "txnType" to "CP_RING",
                    "title" to "${ring.emoji} ${ring.name} Ring (+${compactShort(ring.cpPointsBonus)} CP)".take(80),
                    "amount" to -ring.priceCoins,
                    "balanceAfter" to newCoins,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid")
            Result.failure(e)
        }
    }
}
