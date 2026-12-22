package com.example.data

import android.content.Context
import com.google.firebase.Timestamp
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.random.Random

/**
 * On-device persistence strictly for local Guest ID sessions so players can explore
 * PlayVibe, play all 4 mini-games, customize their profile, and test 4K gift FX
 * without touching Cloud Firestore or anonymous Firebase auth.
 */
class GuestSessionStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isGuestActive(): Boolean = prefs.getBoolean(KEY_ACTIVE, false)

    fun setGuestActive(active: Boolean) {
        prefs.edit().putBoolean(KEY_ACTIVE, active).apply()
    }

    fun getOrCreateProfile(preferredNickname: String = ""): UserProfile {
        val existingId = prefs.getString(KEY_GUEST_ID, null)
        if (existingId == null) {
            val code = Random.nextInt(1000, 9999)
            val guestId = "GUEST-$code"
            val name = preferredNickname.trim().take(40).ifBlank { "Guest_$code" }
            val profile = UserProfile(
                userId = guestId,
                displayName = name,
                bio = "Playing with Guest ID • Link Google to go online!",
                avatarStyle = (code % 6).toLong(),
                frameStyle = 1L,
                level = 1L,
                xp = 0L,
                coins = 1000L,
                gems = 50L,
                wins = 0L,
                gamesPlayed = 0L,
                vipPoints = 40L,
                badges = listOf("FIRST_JOIN"),
                dailyStreak = 0L,
                lastClaimDay = ""
            )
            saveProfile(profile)
            addWalletTxn("BONUS", "Guest Welcome M Coins", 1000L, 1000L)
            return profile
        }
        val cleanOverride = preferredNickname.trim().take(40)
        if (cleanOverride.isNotEmpty() && cleanOverride != prefs.getString(KEY_DISPLAY_NAME, "")) {
            prefs.edit().putString(KEY_DISPLAY_NAME, cleanOverride).apply()
        }
        val badgesRaw = prefs.getString(KEY_BADGES, "FIRST_JOIN") ?: "FIRST_JOIN"
        val badges = badgesRaw.split(",").filter { it.isNotBlank() }.ifEmpty { listOf("FIRST_JOIN") }
        val rewardsRaw = prefs.getString(KEY_CLAIMED_REWARDS, "") ?: ""
        val claimedRewards = rewardsRaw.split(",").filter { it.isNotBlank() }
        val ownedRaw = prefs.getString(KEY_OWNED_ITEMS, "") ?: ""
        val ownedItems = ownedRaw.split(",").filter { it.isNotBlank() }
        return UserProfile(
            userId = existingId,
            displayName = prefs.getString(KEY_DISPLAY_NAME, "Guest") ?: "Guest",
            bio = prefs.getString(KEY_BIO, "Playing with Guest ID") ?: "Playing with Guest ID",
            avatarStyle = prefs.getLong(KEY_AVATAR, 0L),
            frameStyle = prefs.getLong(KEY_FRAME, 1L),
            level = prefs.getLong(KEY_LEVEL, 1L),
            xp = prefs.getLong(KEY_XP, 0L),
            coins = prefs.getLong(KEY_COINS, 1000L),
            gems = prefs.getLong(KEY_GEMS, 50L),
            wins = prefs.getLong(KEY_WINS, 0L),
            gamesPlayed = prefs.getLong(KEY_GAMES, 0L),
            vipPoints = prefs.getLong(KEY_VIP, 40L),
            charm = prefs.getLong(KEY_CHARM, 0L),
            badges = badges,
            claimedRewards = claimedRewards,
            ownedItems = ownedItems,
            activeTag = prefs.getString(KEY_ACTIVE_TAG, "") ?: "",
            activeNameColor = prefs.getString(KEY_ACTIVE_NAME_COLOR, "") ?: "",
            activeRingId = prefs.getString(KEY_ACTIVE_RING, "") ?: "",
            cpPartnerUid = prefs.getString(KEY_CP_UID, "") ?: "",
            cpPartnerName = prefs.getString(KEY_CP_NAME, "") ?: "",
            cpPartnerAvatar = prefs.getLong(KEY_CP_AVATAR, 0L),
            cpPoints = prefs.getLong(KEY_CP_POINTS, 0L),
            dailyStreak = prefs.getLong(KEY_STREAK, 0L),
            lastClaimDay = prefs.getString(KEY_LAST_CLAIM, "") ?: ""
        )
    }

    fun saveProfile(p: UserProfile) {
        prefs.edit()
            .putString(KEY_GUEST_ID, p.userId)
            .putString(KEY_DISPLAY_NAME, p.displayName.take(40))
            .putString(KEY_BIO, p.bio.take(160))
            .putLong(KEY_AVATAR, p.avatarStyle.coerceIn(0L, 5L))
            .putLong(KEY_FRAME, p.frameStyle.coerceIn(0L, 3L))
            .putLong(KEY_LEVEL, p.level.coerceAtLeast(1L))
            .putLong(KEY_XP, p.xp.coerceAtLeast(0L))
            .putLong(KEY_COINS, p.coins.coerceAtLeast(0L))
            .putLong(KEY_GEMS, p.gems.coerceAtLeast(0L))
            .putLong(KEY_WINS, p.wins.coerceAtLeast(0L))
            .putLong(KEY_GAMES, p.gamesPlayed.coerceAtLeast(0L))
            .putLong(KEY_VIP, p.vipPoints.coerceAtLeast(0L))
            .putLong(KEY_CHARM, p.charm.coerceAtLeast(0L))
            .putString(KEY_BADGES, p.badges.distinct().take(20).joinToString(","))
            .putString(KEY_CLAIMED_REWARDS, p.claimedRewards.distinct().take(80).joinToString(","))
            .putString(KEY_OWNED_ITEMS, p.ownedItems.distinct().take(120).joinToString(","))
            .putString(KEY_ACTIVE_TAG, p.activeTag.take(24))
            .putString(KEY_ACTIVE_NAME_COLOR, p.activeNameColor.take(24))
            .putString(KEY_ACTIVE_RING, p.activeRingId.take(32))
            .putString(KEY_CP_UID, p.cpPartnerUid.take(128))
            .putString(KEY_CP_NAME, p.cpPartnerName.take(40))
            .putLong(KEY_CP_AVATAR, p.cpPartnerAvatar.coerceIn(0L, 5L))
            .putLong(KEY_CP_POINTS, p.cpPoints.coerceAtLeast(0L))
            .putLong(KEY_STREAK, p.dailyStreak.coerceAtLeast(0L))
            .putString(KEY_LAST_CLAIM, p.lastClaimDay)
            .apply()
    }

    fun loadWalletTxns(): List<WalletTxn> {
        val raw = prefs.getString(KEY_TXNS_JSON, "[]") ?: "[]"
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                WalletTxn(
                    id = o.optString("id", "txn_$i"),
                    txnType = o.optString("txnType", "BONUS"),
                    title = o.optString("title", ""),
                    amount = o.optLong("amount", 0L),
                    balanceAfter = o.optLong("balanceAfter", 0L),
                    createdAt = Timestamp(Date(o.optLong("ts", System.currentTimeMillis())))
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun addWalletTxn(txnType: String, title: String, amount: Long, balanceAfter: Long): List<WalletTxn> {
        val current = loadWalletTxns().toMutableList()
        val now = System.currentTimeMillis()
        val objList = JSONArray()
        val updated = listOf(
            WalletTxn(
                id = "guest_txn_$now",
                txnType = txnType,
                title = title.take(80),
                amount = amount,
                balanceAfter = balanceAfter,
                createdAt = Timestamp(Date(now))
            )
        ) + current.take(24)

        updated.forEach { t ->
            objList.put(
                JSONObject()
                    .put("id", t.id)
                    .put("txnType", t.txnType)
                    .put("title", t.title)
                    .put("amount", t.amount)
                    .put("balanceAfter", t.balanceAfter)
                    .put("ts", t.createdAt?.toDate()?.time ?: now)
            )
        }
        prefs.edit().putString(KEY_TXNS_JSON, objList.toString()).apply()
        return updated
    }

    fun loadMatchHistory(): List<MatchRecord> {
        val raw = prefs.getString(KEY_HISTORY_JSON, "[]") ?: "[]"
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                MatchRecord(
                    id = o.optString("id", "m_$i"),
                    gameType = o.optString("gameType", "WHO_IS_SPY"),
                    title = o.optString("title", ""),
                    outcome = o.optString("outcome", "WIN"),
                    score = o.optLong("score", 0L),
                    coinsEarned = o.optLong("coinsEarned", 0L),
                    xpEarned = o.optLong("xpEarned", 0L),
                    createdAt = Timestamp(Date(o.optLong("ts", System.currentTimeMillis())))
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun addMatchRecord(
        gameType: GameType,
        outcome: String,
        score: Long,
        coinsEarned: Long,
        xpEarned: Long
    ): List<MatchRecord> {
        val current = loadMatchHistory().toMutableList()
        val now = System.currentTimeMillis()
        val updated = listOf(
            MatchRecord(
                id = "guest_match_$now",
                gameType = gameType.name,
                title = gameType.label,
                outcome = outcome,
                score = score,
                coinsEarned = coinsEarned,
                xpEarned = xpEarned,
                createdAt = Timestamp(Date(now))
            )
        ) + current.take(19)

        val arr = JSONArray()
        updated.forEach { m ->
            arr.put(
                JSONObject()
                    .put("id", m.id)
                    .put("gameType", m.gameType)
                    .put("title", m.title)
                    .put("outcome", m.outcome)
                    .put("score", m.score)
                    .put("coinsEarned", m.coinsEarned)
                    .put("xpEarned", m.xpEarned)
                    .put("ts", m.createdAt?.toDate()?.time ?: now)
            )
        }
        prefs.edit().putString(KEY_HISTORY_JSON, arr.toString()).apply()
        return updated
    }

    fun todayUtcKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date())

    companion object {
        private const val PREFS_NAME = "playvibe_guest_session"
        private const val KEY_ACTIVE = "guest_active"
        private const val KEY_GUEST_ID = "guest_id"
        private const val KEY_DISPLAY_NAME = "guest_name"
        private const val KEY_BIO = "guest_bio"
        private const val KEY_AVATAR = "guest_avatar"
        private const val KEY_FRAME = "guest_frame"
        private const val KEY_LEVEL = "guest_level"
        private const val KEY_XP = "guest_xp"
        private const val KEY_COINS = "guest_coins"
        private const val KEY_GEMS = "guest_gems"
        private const val KEY_WINS = "guest_wins"
        private const val KEY_GAMES = "guest_games"
        private const val KEY_VIP = "guest_vip"
        private const val KEY_CHARM = "guest_charm"
        private const val KEY_BADGES = "guest_badges"
        private const val KEY_CLAIMED_REWARDS = "guest_claimed_rewards"
        private const val KEY_OWNED_ITEMS = "guest_owned_items"
        private const val KEY_ACTIVE_TAG = "guest_active_tag"
        private const val KEY_ACTIVE_NAME_COLOR = "guest_active_name_color"
        private const val KEY_ACTIVE_RING = "guest_active_ring"
        private const val KEY_CP_UID = "guest_cp_uid"
        private const val KEY_CP_NAME = "guest_cp_name"
        private const val KEY_CP_AVATAR = "guest_cp_avatar"
        private const val KEY_CP_POINTS = "guest_cp_points"
        private const val KEY_STREAK = "guest_streak"
        private const val KEY_LAST_CLAIM = "guest_last_claim"
        private const val KEY_TXNS_JSON = "guest_txns"
        private const val KEY_HISTORY_JSON = "guest_history"
    }
}
