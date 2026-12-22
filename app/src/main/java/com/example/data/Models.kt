package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class GameType(val label: String, val subtitle: String, val rewardCoins: Int, val rewardXp: Int) {
    WHO_IS_SPY("Who's the Spy", "Bluff, spot clues & vote out the spy", 110, 80),
    DRAW_GUESS("Draw & Guess", "Sketch fast or guess mystery doodles", 95, 70),
    DICE_CLASH("Dice Clash", "Race to 20 with doubles & lucky 7s", 85, 60),
    TRIVIA_BLITZ("Trivia Blitz", "8 rapid questions & combo multipliers", 100, 75);

    companion object {
        fun fromRaw(raw: String): GameType =
            entries.firstOrNull { it.name == raw } ?: WHO_IS_SPY
    }
}

enum class RoomCategory(
    val label: String,
    val emoji: String = "🎙️",
    val accentHex: Long = 0xFFC084FC,
    val bannerHint: String = "Tap any mic seat to join live voice!"
) {
    VOICE("Voice", "🎙️", 0xFFC084FC, "Open mic hangout — chill & chat live!"),
    SPY("Spy", "🕵️", 0xFF8B5CF6, "Find the secret Spy before voting ends!"),
    DRAW("Draw", "🎨", 0xFFF43F7A, "Sketch crazy clues & race to guess!"),
    DICE("Dice", "🎲", 0xFFFBBF24, "Lucky 7s & doubles clash on stage!"),
    TRIVIA("Trivia", "🧠", 0xFF10F5A0, "Fast-fire quiz streaks & glory points!"),
    PK_BATTLE("PK Battle", "⚔️", 0xFFFF4D6D, "Host vs Challenger — drop gifts to win PK!"),
    KARAOKE("Karaoke", "🎤", 0xFF22D3EE, "Live singing stage — clap & send roses!"),
    BLIND_DATE("Blind Date", "💘", 0xFFF472B6, "Matchmaking stage — light up hearts!"),
    TRUTH_DARE("Truth/Dare", "🔥", 0xFFF97316, "Spin the bottle — bold dares & laughs!"),
    DJ_NIGHT("DJ Night", "🎧", 0xFF38BDF8, "Club bass beats, neon lasers & dancing!"),
    AUCTION("Auction", "🔨", 0xFFFDE047, "VIP bidding war — flex your M Coins!"),
    ROYAL_BALL("Royal Ball", "👑", 0xFFE879F9, "Black-tie palace gala for VIP legends!");

    companion object {
        fun fromRaw(raw: String): RoomCategory =
            entries.firstOrNull { it.name == raw } ?: VOICE
    }
}

enum class MomentTag(val label: String) {
    PARTY("Party"),
    WIN("Big Win"),
    LFG("Need Squad"),
    VIBE("Good Vibe");

    companion object {
        fun fromRaw(raw: String): MomentTag =
            entries.firstOrNull { it.name == raw } ?: VIBE
    }
}

data class GiftItem(
    val id: String,
    val name: String,
    val emoji: String,
    val costCoins: Long,
    val accentHex: Long,
    val secondaryHex: Long,
    val tierLabel: String,
    val fxStyle: String, // "PETALS" | "HEART" | "CROWN" | "ROCKET" | "PHOENIX" | "DRAGON"
    val category: String = "Popular" // "Popular" | "Party" | "Luxury" | "Mythic" | "Supreme" | "Godlike"
)

val GIFT_CATEGORIES = listOf("All", "Popular", "Party", "Luxury", "Mythic", "Supreme", "Godlike")
val GIFT_COMBO_QTYS = listOf(1, 10, 66, 99, 520, 999, 1314)

val PARTY_GIFTS = listOf(
    // Popular (Starter & Daily WePlay Classics)
    GiftItem("rose", "Rose", "🌹", 10L, 0xFFF43F7A, 0xFFA855F7, "HD", "PETALS", "Popular"),
    GiftItem("heart_balloon", "Love Balloon", "🎈", 20L, 0xFFEC4899, 0xFFC084FC, "HD", "HEART", "Popular"),
    GiftItem("lollipop", "Lollipop", "🍭", 30L, 0xFFFB7185, 0xFF22D3EE, "HD", "PETALS", "Popular"),
    GiftItem("coffee", "Latte Cup", "☕", 50L, 0xFFD97706, 0xFFFBBF24, "PRO", "HEART", "Popular"),
    GiftItem("teddy", "Teddy Bear", "🧸", 60L, 0xFFF59E0B, 0xFFEC4899, "PRO", "PETALS", "Popular"),
    GiftItem("ice_cream", "Ice Cream", "🍦", 75L, 0xFF22D3EE, 0xFFF472B6, "PRO", "HEART", "Popular"),
    GiftItem("mic_glow", "Neon Mic", "🎤", 99L, 0xFFA855F7, 0xFF22D3EE, "PRO", "CROWN", "Popular"),
    GiftItem("rainbow_ring", "Rainbow Ring", "🌈", 120L, 0xFF8B5CF6, 0xFF10F5A0, "EPIC", "CROWN", "Popular"),
    GiftItem("lucky_clover", "Lucky Clover", "🍀", 150L, 0xFF10F5A0, 0xFFFBBF24, "EPIC", "PETALS", "Popular"),

    // Party (Fun Social Stage Gifts)
    GiftItem("sunglasses", "VIP Shades", "🕶️", 180L, 0xFF6366F1, 0xFFC084FC, "EPIC", "CROWN", "Party"),
    GiftItem("party_cake", "Party Cake", "🎂", 200L, 0xFFF472B6, 0xFFFBBF24, "EPIC", "HEART", "Party"),
    GiftItem("boombox", "DJ Boombox", "📻", 250L, 0xFF8B5CF6, 0xFF22D3EE, "EPIC", "ROCKET", "Party"),
    GiftItem("love_letter", "Love Letter", "💌", 300L, 0xFFF43F7A, 0xFFFF75A0, "EPIC", "HEART", "Party"),
    GiftItem("kiss", "Magic Kiss", "💋", 350L, 0xFFEC4899, 0xFFF43F7A, "EPIC", "HEART", "Party"),
    GiftItem("fireworks", "Fireworks", "🎆", 450L, 0xFFFBBF24, 0xFFA855F7, "4K", "ROCKET", "Party"),
    GiftItem("cyber_heart", "Cyber Heart", "💜", 520L, 0xFFA855F7, 0xFF22D3EE, "4K", "HEART", "Party"),
    GiftItem("magic_wand", "Star Wand", "🪄", 666L, 0xFFC084FC, 0xFFFBBF24, "4K", "PHOENIX", "Party"),
    GiftItem("diamond_ring", "Diamond Ring", "💍", 888L, 0xFF22D3EE, 0xFFC084FC, "4K", "CROWN", "Party"),
    GiftItem("royal_crown", "Royal Crown", "👑", 999L, 0xFFFBBF24, 0xFFF43F7A, "4K", "CROWN", "Party"),

    // Luxury (Big Flex Gifts)
    GiftItem("sports_car", "Sports Car", "🏎️", 1_200L, 0xFFF43F7A, 0xFFFBBF24, "4K", "ROCKET", "Luxury"),
    GiftItem("speedboat", "Speedboat", "🚤", 1_800L, 0xFF06B6D4, 0xFF8B5CF6, "4K", "ROCKET", "Luxury"),
    GiftItem("gold_mic", "Gold Mic", "🏆", 2_200L, 0xFFFBBF24, 0xFFEC4899, "4K", "CROWN", "Luxury"),
    GiftItem("private_jet", "Private Jet", "✈️", 3_500L, 0xFF22D3EE, 0xFFA855F7, "4K+", "ROCKET", "Luxury"),
    GiftItem("luxury_yacht", "Luxury Yacht", "🛥️", 5_200L, 0xFF38BDF8, 0xFFFBBF24, "4K+", "ROCKET", "Luxury"),
    GiftItem("superbike", "Neon Bike", "🏍️", 6_666L, 0xFFA855F7, 0xFFF43F7A, "4K+", "ROCKET", "Luxury"),
    GiftItem("mansion", "Royal Villa", "🏰", 8_888L, 0xFFFBBF24, 0xFF8B5CF6, "4K+", "CROWN", "Luxury"),
    GiftItem("golden_throne", "Gold Throne", "🪑", 9_999L, 0xFFF59E0B, 0xFFC084FC, "4K+", "CROWN", "Luxury"),

    // Mythic 4K (WePlay Ultimate Showstoppers)
    GiftItem("galaxy_carousel", "Carousel", "🎠", 12_000L, 0xFFC084FC, 0xFF22D3EE, "4K+", "PHOENIX", "Mythic"),
    GiftItem("nebula_rocket", "Space Rocket", "🚀", 18_000L, 0xFF8B5CF6, 0xFF22D3EE, "4K+", "ROCKET", "Mythic"),
    GiftItem("phoenix", "Plasma Phoenix", "🔥", 25_000L, 0xFFF59E0B, 0xFFF43F7A, "ULTRA 4K", "PHOENIX", "Mythic"),
    GiftItem("meteor", "Meteor Shower", "☄️", 35_000L, 0xFFEC4899, 0xFFFBBF24, "ULTRA 4K", "PHOENIX", "Mythic"),
    GiftItem("pegasus", "Royal Pegasus", "🦄", 50_000L, 0xFFC084FC, 0xFFF472B6, "ULTRA 4K", "DRAGON", "Mythic"),
    GiftItem("dragon", "Void Dragon", "🐉", 66_666L, 0xFFA855F7, 0xFFFBBF24, "ULTRA 4K", "DRAGON", "Mythic"),
    GiftItem("palace", "Star Palace", "🌌", 88_888L, 0xFF6366F1, 0xFFFBBF24, "ULTRA 4K", "DRAGON", "Mythic"),
    GiftItem("supreme_crown", "God Crown", "⚜️", 99_999L, 0xFFFBBF24, 0xFFF43F7A, "ULTRA 4K", "DRAGON", "Mythic"),
    GiftItem("universe", "Universe King", "🪐", 100_000L, 0xFFC084FC, 0xFF22D3EE, "MYTHIC 4K", "DRAGON", "Mythic"),

    // Supreme Mega Gifts (Colossal Whale Showstoppers)
    GiftItem("galaxy_cruiser", "Galaxy Cruiser", "🛸", 150_000L, 0xFF22D3EE, 0xFFA855F7, "MEGA 8K", "ROCKET", "Supreme"),
    GiftItem("imperial_titan", "Imperial Titan", "⚡", 250_000L, 0xFFFBBF24, 0xFF38BDF8, "MEGA 8K", "CROWN", "Supreme"),
    GiftItem("dragon_god", "Dragon God", "🐲", 500_000L, 0xFFA855F7, 0xFFF43F7A, "GOD 8K", "DRAGON", "Supreme"),
    GiftItem("omega_universe", "Omega Universe", "🌠", 1_000_000L, 0xFFE879F9, 0xFFFBBF24, "SUPREME", "DRAGON", "Supreme"),
    GiftItem("astral_empire", "Astral Empire", "🏛️", 2_500_000L, 0xFF67E8F9, 0xFFFBBF24, "IMMORTAL", "CROWN", "Supreme"),
    GiftItem("infinite_throne", "Infinite Throne", "🔱", 5_000_000L, 0xFFF97316, 0xFFFBBF24, "ETERNAL", "DRAGON", "Supreme"),
    GiftItem("supreme_deity", "PlayVibe Deity", "🌞", 10_000_000L, 0xFFFBBF24, 0xFFE879F9, "OMNI GOD", "DRAGON", "Supreme"),

    // Godlike Billion-Coin Ultra Gifts (for ₹50L Whale Players!)
    GiftItem("titan_supernova", "Titan Supernova", "💥", 50_000_000L, 0xFFF97316, 0xFF22D3EE, "16K NOVA", "PHOENIX", "Godlike"),
    GiftItem("diamond_city", "Diamond City", "🌆", 150_000_000L, 0xFF38BDF8, 0xFFE879F9, "16K CITY", "CROWN", "Godlike"),
    GiftItem("solar_empire", "Solar Empire", "☀️", 500_000_000L, 0xFFFDE047, 0xFFF43F7A, "CELESTIAL", "PHOENIX", "Godlike"),
    GiftItem("celestial_ark", "Celestial Ark", "🚢", 1_000_000_000L, 0xFF22D3EE, 0xFFFBBF24, "1B ARK", "ROCKET", "Godlike"),
    GiftItem("eternal_galaxy", "Eternal Galaxy", "🌀", 5_000_000_000L, 0xFFA855F7, 0xFF10F5A0, "5B VOID", "DRAGON", "Godlike"),
    GiftItem("quantum_crown", "Quantum Crown", "💎", 10_000_000_000L, 0xFF67E8F9, 0xFFF43F7A, "10B KING", "CROWN", "Godlike"),
    GiftItem("multiverse_god", "Multiverse God", "🌌", 25_000_000_000L, 0xFFE879F9, 0xFFFDE047, "25B GOD", "DRAGON", "Godlike"),
    GiftItem("genesis_creator", "Genesis Creator", "👁️", 50_000_000_000L, 0xFFFBBF24, 0xFF22D3EE, "50B MAX", "DRAGON", "Godlike")
)

data class RoomTheme(
    val id: String,
    val name: String,
    val emoji: String,
    val topHex: Long,
    val midHex: Long,
    val bottomHex: Long,
    val accentHex: Long,
    val priceCoins: Long = 0L,
    val isShopItem: Boolean = false,
    val sceneStyle: String = "NEON_GRID" // 3D parallax Canvas backdrop style
)

val ROOM_THEMES = listOf(
    RoomTheme("NEON_NIGHT", "Neon Night 3D", "💜", 0xFF280D56, 0xFF0A0812, 0xFF040209, 0xFFA855F7, 0L, false, "NEON_GRID"),
    RoomTheme("ROYAL_GOLD", "Royal Gold 3D", "👑", 0xFF422806, 0xFF140D04, 0xFF070402, 0xFFFBBF24, 0L, false, "ROYAL_PALACE"),
    RoomTheme("CYBER_AQUA", "Cyber Aqua 3D", "⚡", 0xFF052E42, 0xFF07111F, 0xFF03070D, 0xFF22D3EE, 0L, false, "CYBER_TUNNEL"),
    RoomTheme("SAKURA_GLOW", "Sakura Glow 3D", "🌸", 0xFF4A1238, 0xFF1B0718, 0xFF09030A, 0xFFEC4899, 0L, false, "SAKURA_GARDEN"),
    RoomTheme("INFERNO_DRAGON", "Inferno 3D", "🔥", 0xFF4D1407, 0xFF1E0806, 0xFF0A0302, 0xFFF97316, 2_500L, true, "INFERNO_VOLCANO"),
    RoomTheme("CELESTIAL_COSMOS", "Cosmos 3D", "🌌", 0xFF1A104F, 0xFF091B3A, 0xFF030510, 0xFFE879F9, 5_000L, true, "COSMOS_NEBULA"),
    RoomTheme("EMERALD_FOREST", "Emerald Jade 3D", "🌿", 0xFF063B2C, 0xFF071813, 0xFF020806, 0xFF10F5A0, 12_000L, true, "EMERALD_TEMPLE"),
    RoomTheme("BLOOD_MOON", "Blood Moon 3D", "🌑", 0xFF4C0A1B, 0xFF1B050B, 0xFF080204, 0xFFF43F7A, 25_000L, true, "BLOOD_ECLIPSE"),
    RoomTheme("AURORA_ICE", "Aurora Ice 3D", "❄️", 0xFF0B2F4A, 0xFF0C1A33, 0xFF030812, 0xFF67E8F9, 50_000L, true, "AURORA_PEAKS"),
    RoomTheme("DIAMOND_PALACE", "Diamond Hall 3D", "💎", 0xFF243452, 0xFF111829, 0xFF060911, 0xFF38BDF8, 120_000L, true, "DIAMOND_CATHEDRAL"),
    RoomTheme("GALAXY_VOID", "Galaxy Void 3D", "🪐", 0xFF2E0B63, 0xFF12062B, 0xFF05020D, 0xFFC084FC, 350_000L, true, "GALAXY_PORTAL"),
    RoomTheme("OMNI_SUPREME", "Supreme Deity 3D", "🌞", 0xFF522A04, 0xFF2B0E3B, 0xFF0A030E, 0xFFFDE047, 1_000_000L, true, "OMNI_THRONE"),
    RoomTheme("CYBER_TOKYO", "Cyber Tokyo 3D", "🏙️", 0xFF210847, 0xFF071D3B, 0xFF03060E, 0xFF38BDF8, 5_000_000L, true, "CYBER_TUNNEL"),
    RoomTheme("PHOENIX_ARENA", "Phoenix Arena 3D", "🦅", 0xFF5A1605, 0xFF24071A, 0xFF080208, 0xFFFBBF24, 15_000_000L, true, "INFERNO_VOLCANO"),
    RoomTheme("STAR_SANCTUARY", "Star Sanctuary 3D", "✨", 0xFF13265A, 0xFF1D0942, 0xFF04020B, 0xFF67E8F9, 50_000_000L, true, "GALAXY_PORTAL"),
    RoomTheme("MULTIVERSE_CORE", "Multiverse 3D", "🌀", 0xFF3B0764, 0xFF082F49, 0xFF03020A, 0xFFFDE047, 250_000_000L, true, "OMNI_THRONE")
)

fun roomThemeById(id: String): RoomTheme =
    ROOM_THEMES.firstOrNull { it.id == id } ?: ROOM_THEMES.first()

data class ProfileTagDef(
    val id: String,
    val label: String,
    val emoji: String,
    val priceCoins: Long,
    val accentHex: Long,
    val secondaryHex: Long
)

val PROFILE_TAGS = listOf(
    ProfileTagDef("tag_viber", "Viber", "🎧", 0L, 0xFF22D3EE, 0xFF8B5CF6),
    ProfileTagDef("tag_gamer", "Pro Gamer", "🎮", 1_500L, 0xFF10F5A0, 0xFF22D3EE),
    ProfileTagDef("tag_cutie", "Cutie", "💕", 2_500L, 0xFFF472B6, 0xFFEC4899),
    ProfileTagDef("tag_star", "Super Star", "⭐", 5_000L, 0xFFFBBF24, 0xFFF59E0B),
    ProfileTagDef("tag_boss", "Big Boss", "🕶️", 12_000L, 0xFFA855F7, 0xFF6366F1),
    ProfileTagDef("tag_rich", "Rich Tycoon", "💰", 25_000L, 0xFFFBBF24, 0xFF10F5A0),
    ProfileTagDef("tag_king", "Stage King", "👑", 50_000L, 0xFFFBBF24, 0xFFF43F7A),
    ProfileTagDef("tag_dragon", "Void Dragon", "🐉", 100_000L, 0xFFA855F7, 0xFFF97316),
    ProfileTagDef("tag_cosmic", "Cosmic Lord", "🌌", 250_000L, 0xFFE879F9, 0xFF22D3EE),
    ProfileTagDef("tag_no1", "Rank #1", "🏆", 500_000L, 0xFFFDE047, 0xFFF43F7A),
    ProfileTagDef("tag_legend", "Legend", "⚡", 1_200_000L, 0xFF38BDF8, 0xFFFBBF24),
    ProfileTagDef("tag_vipgod", "VIP GOD", "🪐", 5_000_000L, 0xFFFBBF24, 0xFFE879F9),
    ProfileTagDef("tag_emperor", "Emperor", "🔱", 25_000_000L, 0xFFF97316, 0xFFFDE047),
    ProfileTagDef("tag_phantom", "Phantom", "👻", 75_000_000L, 0xFF67E8F9, 0xFFA855F7),
    ProfileTagDef("tag_celestial", "Celestial", "🌟", 250_000_000L, 0xFFFDE047, 0xFF22D3EE),
    ProfileTagDef("tag_creator", "OMNI 99999", "👁️", 1_000_000_000L, 0xFFE879F9, 0xFFFBBF24)
)

fun profileTagById(id: String): ProfileTagDef? =
    PROFILE_TAGS.firstOrNull { it.id == id }

data class NameColorDef(
    val id: String,
    val label: String,
    val emoji: String,
    val priceCoins: Long,
    val colors: List<Long>,
    val animated: Boolean = true
)

val NAME_COLORS = listOf(
    NameColorDef("nc_gold", "Radiant Gold", "👑", 0L, listOf(0xFFFFF3B0, 0xFFFBBF24, 0xFFD97706), false),
    NameColorDef("nc_aurora", "Aurora Wave", "🌌", 2_000L, listOf(0xFF10F5A0, 0xFF22D3EE, 0xFFA855F7, 0xFF10F5A0)),
    NameColorDef("nc_sakura", "Sakura Glow", "🌸", 5_000L, listOf(0xFFFFE4F0, 0xFFF472B6, 0xFFEC4899, 0xFFC084FC)),
    NameColorDef("nc_cyber", "Cyber Neon", "⚡", 12_000L, listOf(0xFF22D3EE, 0xFF38BDF8, 0xFFFFFFFF, 0xFFA855F7)),
    NameColorDef("nc_lava", "Phoenix Lava", "🔥", 30_000L, listOf(0xFFFDE047, 0xFFF97316, 0xFFF43F7A, 0xFFFBBF24)),
    NameColorDef("nc_diamond", "Diamond Frost", "💎", 80_000L, listOf(0xFFFFFFFF, 0xFF67E8F9, 0xFF38BDF8, 0xFFE0F2FE)),
    NameColorDef("nc_emerald", "Jade Pulse", "🌿", 200_000L, listOf(0xFF10F5A0, 0xFFFDE047, 0xFF22D3EE, 0xFF10F5A0)),
    NameColorDef("nc_rainbow", "Rainbow Prism", "🌈", 1_000_000L, listOf(0xFFF43F7A, 0xFFFBBF24, 0xFF10F5A0, 0xFF22D3EE, 0xFFA855F7, 0xFFF43F7A)),
    NameColorDef("nc_void", "Galaxy Void", "🪐", 5_000_000L, listOf(0xFFE879F9, 0xFF6366F1, 0xFF22D3EE, 0xFFFDE047, 0xFFE879F9)),
    NameColorDef("nc_omni", "Omni God FX", "👁️", 25_000_000L, listOf(0xFFFFFFFF, 0xFFFBBF24, 0xFFF43F7A, 0xFF22D3EE, 0xFF10F5A0, 0xFFE879F9, 0xFFFFFFFF))
)

fun nameColorById(id: String): NameColorDef? =
    NAME_COLORS.firstOrNull { it.id == id }

data class CpRingDef(
    val id: String,
    val name: String,
    val emoji: String,
    val rarity: String,
    val priceCoins: Long,
    val cpPointsBonus: Long,
    val charmBonus: Long,
    val vipBonus: Long,
    val accentHex: Long,
    val secondaryHex: Long,
    val designKey: String = "BAND" // Custom 3D metallic Canvas ring design
)

val CP_RINGS = listOf(
    CpRingDef("ring_silver", "Silver Promise", "🤍", "COMMON", 500L, 120L, 400L, 250L, 0xFFD8DEE9, 0xFF38BDF8, "BAND"),
    CpRingDef("ring_rose", "Rose Velvet", "🌹", "RARE", 2_000L, 450L, 1_800L, 1_000L, 0xFFF472B6, 0xFFF43F7A, "ROSE"),
    CpRingDef("ring_heartlock", "Heart Lock", "💗", "RARE", 5_000L, 1_000L, 4_500L, 2_500L, 0xFFEC4899, 0xFFC084FC, "HEART_LOCK"),
    CpRingDef("ring_diamond", "Diamond Solitaire", "💍", "EPIC", 8_000L, 1_600L, 7_500L, 4_500L, 0xFF67E8F9, 0xFFA855F7, "DIAMOND"),
    CpRingDef("ring_lotus", "Crystal Lotus", "🪷", "EPIC", 16_000L, 3_200L, 15_000L, 9_000L, 0xFF22D3EE, 0xFFF472B6, "LOTUS"),
    CpRingDef("ring_crown", "Imperial Crown", "👑", "EPIC", 25_000L, 5_000L, 25_000L, 15_000L, 0xFFFBBF24, 0xFFF59E0B, "CROWN"),
    CpRingDef("ring_phoenix", "Phoenix Wings", "🔥", "LEGENDARY", 80_000L, 16_000L, 85_000L, 50_000L, 0xFFF97316, 0xFFF43F7A, "PHOENIX"),
    CpRingDef("ring_aurora", "Aurora Halo", "❄️", "LEGENDARY", 150_000L, 32_000L, 160_000L, 95_000L, 0xFF67E8F9, 0xFF10F5A0, "AURORA"),
    CpRingDef("ring_galaxy", "Galaxy Orbit", "🌌", "LEGENDARY", 250_000L, 50_000L, 280_000L, 160_000L, 0xFFE879F9, 0xFF22D3EE, "GALAXY"),
    CpRingDef("ring_thunder", "Thunder Crest", "⚡", "MYTHIC", 500_000L, 100_000L, 550_000L, 320_000L, 0xFF38BDF8, 0xFFFDE047, "THUNDER"),
    CpRingDef("ring_deity", "Eternal Deity", "🔱", "MYTHIC", 1_000_000L, 200_000L, 1_200_000L, 700_000L, 0xFFFDE047, 0xFFA855F7, "DEITY"),
    CpRingDef("ring_dragon", "Dragon Sovereign", "🐉", "MYTHIC", 2_500_000L, 500_000L, 3_000_000L, 1_750_000L, 0xFFA855F7, 0xFFFBBF24, "DRAGON"),
    CpRingDef("ring_omni", "PlayVibe Omni", "🪐", "OMNI GOD", 5_000_000L, 1_000_000L, 6_500_000L, 3_500_000L, 0xFFFBBF24, 0xFFE879F9, "OMNI"),
    CpRingDef("ring_infinity", "Infinity Star", "♾️", "IMMORTAL", 25_000_000L, 5_000_000L, 30_000_000L, 16_000_000L, 0xFF22D3EE, 0xFF10F5A0, "INFINITY"),
    CpRingDef("ring_solar", "Solar Monarch", "☀️", "CELESTIAL", 100_000_000L, 20_000_000L, 120_000_000L, 65_000_000L, 0xFFFDE047, 0xFFF97316, "SOLAR"),
    CpRingDef("ring_genesis", "Genesis Relic", "👁️", "MAX GOD", 500_000_000L, 100_000_000L, 600_000_000L, 350_000_000L, 0xFFFFFFFF, 0xFFE879F9, "GENESIS")
)

fun cpRingById(id: String): CpRingDef? =
    CP_RINGS.firstOrNull { it.id == id }

fun computeCpLevel(cpPoints: Long): Int {
    if (cpPoints <= 0L) return 1
    return (1L + kotlin.math.sqrt(cpPoints.toDouble() / 120.0).toLong()).coerceIn(1L, 999L).toInt()
}

fun cpPointsForLevel(level: Int): Long {
    val l = level.coerceIn(1, 999)
    if (l <= 1) return 0L
    val d = (l - 1).toLong()
    return d * d * 120L
}

data class GachaPrize(
    val id: String,
    val label: String,
    val emoji: String,
    val rarity: String, // "COMMON" | "RARE" | "EPIC" | "LEGENDARY" | "MYTHIC"
    val coins: Long,
    val gems: Long,
    val vipPoints: Long,
    val charm: Long,
    val glory: Long,
    val accentHex: Long,
    val weight: Int
)

val GACHA_PRIZES = listOf(
    GachaPrize("g_c1", "Coin Pouch", "🪙", "COMMON", 80L, 2L, 30L, 50L, 20L, 0xFF38BDF8, 35),
    GachaPrize("g_c2", "Spark Gem", "💠", "COMMON", 120L, 5L, 50L, 80L, 30L, 0xFF22D3EE, 25),
    GachaPrize("g_r1", "Purple Crate", "🎁", "RARE", 300L, 12L, 150L, 250L, 80L, 0xFFA855F7, 18),
    GachaPrize("g_r2", "Crow Charm", "🪽", "RARE", 450L, 18L, 200L, 600L, 120L, 0xFFC084FC, 10),
    GachaPrize("g_e1", "Gold Surge", "🏆", "EPIC", 1_200L, 40L, 600L, 1_500L, 300L, 0xFFF59E0B, 6),
    GachaPrize("g_l1", "Dragon Egg", "🥚", "LEGENDARY", 5_000L, 120L, 2_500L, 6_000L, 1_000L, 0xFFF43F7A, 4),
    GachaPrize("g_m1", "Cosmos Jackpot", "🪐", "MYTHIC", 25_000L, 500L, 12_000L, 30_000L, 5_000L, 0xFFFBBF24, 2)
)

data class FamilyTaskDef(
    val id: String,
    val title: String,
    val subtitle: String,
    val emoji: String,
    val coins: Long,
    val vipPoints: Long,
    val charm: Long,
    val glory: Long
)

val FAMILY_DAILY_TASKS = listOf(
    FamilyTaskDef("ft_checkin", "Clan Check-In", "Salute your Family today", "🫡", 250L, 150L, 200L, 120L),
    FamilyTaskDef("ft_cheer", "Stage Cheer", "Boost voice room hype", "📣", 400L, 250L, 350L, 200L),
    FamilyTaskDef("ft_party", "Squad Match", "Finish a party round", "🎮", 600L, 400L, 500L, 320L),
    FamilyTaskDef("ft_glory", "Glory Tribute", "Fuel the Family banner", "🔥", 1_000L, 700L, 900L, 600L)
)

data class RareChestDef(
    val id: String,
    val name: String,
    val rarity: String,
    val emoji: String,
    val costCoins: Long,
    val minCoins: Long,
    val maxCoins: Long,
    val gems: Long,
    val vipPoints: Long,
    val charm: Long,
    val glory: Long,
    val accentHex: Long
)

val RARE_CHESTS = listOf(
    RareChestDef("chest_silver", "Silver Chest", "RARE", "🧰", 200L, 120L, 900L, 15L, 200L, 350L, 100L, 0xFF94A3B8),
    RareChestDef("chest_gold", "Golden Chest", "EPIC", "🧳", 1_000L, 600L, 6_000L, 60L, 1_200L, 2_000L, 450L, 0xFFFBBF24),
    RareChestDef("chest_diamond", "Diamond Chest", "LEGENDARY", "💎", 5_000L, 3_000L, 35_000L, 250L, 7_500L, 12_000L, 2_000L, 0xFF22D3EE),
    RareChestDef("chest_mythic", "Mythic Vault", "MYTHIC", "👑", 25_000L, 15_000L, 200_000L, 1_200L, 45_000L, 75_000L, 10_000L, 0xFFE879F9)
)

data class RewardOpenResult(
    val title: String,
    val rarity: String,
    val emoji: String,
    val coinsWon: Long,
    val gemsWon: Long,
    val vipPointsWon: Long,
    val charmWon: Long,
    val gloryWon: Long,
    val accentHex: Long
)

data class MilestoneReward(
    val id: String,
    val targetLevel: Int,
    val title: String,
    val coins: Long,
    val gems: Long,
    val bonusStat: Long, // charm for VIP rewards, vipPoints for Charm rewards
    val perkBadge: String,
    val accentHex: Long
)

val VIP_MILESTONE_REWARDS = listOf(
    MilestoneReward("VR_1", 1, "VIP 1 Welcome", 500L, 15L, 200L, "Cyan Tag", 0xFF22D3EE),
    MilestoneReward("VR_5", 5, "VIP 5 Amethyst", 2_000L, 40L, 1_000L, "Aura Frame", 0xFFC084FC),
    MilestoneReward("VR_10", 10, "VIP 10 Gold Duke", 8_000L, 100L, 4_000L, "Gold Limo", 0xFFFBBF24),
    MilestoneReward("VR_20", 20, "VIP 20 Mythic Lord", 25_000L, 300L, 15_000L, "Void Dragon", 0xFFE879F9),
    MilestoneReward("VR_30", 30, "VIP 30 Sovereign", 75_000L, 800L, 40_000L, "Universe Throne", 0xFFFBBF24),
    MilestoneReward("VR_50", 50, "VIP 50 Starlight", 150_000L, 1_500L, 80_000L, "Star Emperor", 0xFF38BDF8),
    MilestoneReward("VR_100", 100, "VIP 100 Centurion", 400_000L, 3_500L, 200_000L, "Galactic Titan", 0xFF10F5A0),
    MilestoneReward("VR_250", 250, "VIP 250 Archon", 1_000_000L, 8_000L, 500_000L, "Astral Archon", 0xFFF43F7A),
    MilestoneReward("VR_500", 500, "VIP 500 Deity", 3_000_000L, 20_000L, 1_500_000L, "Eternal Deity", 0xFFA855F7),
    MilestoneReward("VR_999", 999, "VIP 999 Omni God", 10_000_000L, 50_000L, 5_000_000L, "PlayVibe Creator", 0xFFFBBF24),
    MilestoneReward("VR_5000", 5000, "VIP 5K Titan", 100_000_000L, 250_000L, 50_000_000L, "Star Sovereign", 0xFF38BDF8),
    MilestoneReward("VR_10000", 10000, "VIP 10K Monarch", 500_000_000L, 1_000_000L, 250_000_000L, "Galaxy Monarch", 0xFFE879F9),
    MilestoneReward("VR_50000", 50000, "VIP 50K Immortal", 5_000_000_000L, 5_000_000L, 2_000_000_000L, "Immortal Legend", 0xFFF97316),
    MilestoneReward("VR_99999", 99999, "VIP 99999 MAX", 50_000_000_000L, 25_000_000L, 20_000_000_000L, "Universe Founder", 0xFFFDE047)
)

val CHARM_MILESTONE_REWARDS = listOf(
    MilestoneReward("CR_1", 1, "Charm Lv.1 Spark", 400L, 10L, 150L, "Spark Crest", 0xFF38BDF8),
    MilestoneReward("CR_6", 6, "Charm Lv.6 Crow", 1_800L, 35L, 800L, "Crow Wing Crest", 0xFFA855F7),
    MilestoneReward("CR_16", 16, "Charm Lv.16 Star", 5_000L, 80L, 2_500L, "Nova Star Crest", 0xFFFBBF24),
    MilestoneReward("CR_21", 21, "Charm Lv.21 Crown", 12_000L, 180L, 6_000L, "Gold Crown Crest", 0xFFF59E0B),
    MilestoneReward("CR_31", 31, "Charm Lv.31 Lotus", 35_000L, 450L, 18_000L, "Crystal Lotus", 0xFF22D3EE),
    MilestoneReward("CR_50", 50, "Charm Lv.50 Cosmos", 100_000L, 1_200L, 50_000L, "Eternal Cosmos", 0xFFE879F9),
    MilestoneReward("CR_100", 100, "Charm Lv.100 Dragon", 350_000L, 3_000L, 160_000L, "Dragon Emperor", 0xFFA855F7),
    MilestoneReward("CR_250", 250, "Charm Lv.250 Seraph", 900_000L, 7_500L, 400_000L, "Seraphim Nova", 0xFFFDE047),
    MilestoneReward("CR_500", 500, "Charm Lv.500 Phoenix", 2_500_000L, 18_000L, 1_200_000L, "Celestial Phoenix", 0xFFF97316),
    MilestoneReward("CR_999", 999, "Charm Lv.999 Infinite", 10_000_000L, 50_000L, 5_000_000L, "Galaxy God Relic", 0xFFFBBF24),
    MilestoneReward("CR_5000", 5000, "Charm 5K Nova", 100_000_000L, 250_000L, 50_000_000L, "Supernova Relic", 0xFF67E8F9),
    MilestoneReward("CR_10000", 10000, "Charm 10K Astral", 500_000_000L, 1_000_000L, 250_000_000L, "Astral Goddess", 0xFFE879F9),
    MilestoneReward("CR_50000", 50000, "Charm 50K Eternal", 5_000_000_000L, 5_000_000L, 2_000_000_000L, "Eternal Aura", 0xFFF43F7A),
    MilestoneReward("CR_99999", 99999, "Charm 99999 MAX", 50_000_000_000L, 25_000_000L, 20_000_000_000L, "Genesis Charm God", 0xFFFDE047)
)

data class GiftBurstEvent(
    val gift: GiftItem,
    val senderName: String,
    val comboCount: Int,
    val quantity: Int = 1,
    val triggerId: Long = System.currentTimeMillis(),
    val coinsReturn: Long = 0L,
    val charmReturn: Long = 0L,
    val returnPct: Int = 0,
    val senderVipLevel: Int = 0
)

data class GiftSendResult(
    val quantity: Int,
    val totalSpent: Long,
    val coinsReturn: Long,
    val charmReturn: Long,
    val returnPct: Int,
    val senderVipLevel: Int
)

data class LoginRewardDay(
    val day: Int,
    val coins: Long,
    val gems: Long,
    val vipPoints: Long,
    val label: String
)

val LOGIN_REWARDS_7DAY = listOf(
    LoginRewardDay(1, 200L, 5L, 20L, "Day 1"),
    LoginRewardDay(2, 350L, 8L, 35L, "Day 2"),
    LoginRewardDay(3, 500L, 10L, 50L, "Day 3"),
    LoginRewardDay(4, 750L, 12L, 75L, "Day 4"),
    LoginRewardDay(5, 1000L, 15L, 100L, "Day 5"),
    LoginRewardDay(6, 1500L, 20L, 150L, "Day 6"),
    LoginRewardDay(7, 3000L, 30L, 300L, "Day 7 MEGA")
)

data class CoinTopUpPack(
    val id: String,
    val title: String,
    val coins: Long,
    val bonusCoins: Long,
    val gems: Long,
    val vipPoints: Long,
    val displayPrice: String,
    val tag: String,
    val accentHex: Long
) {
    val totalCoins: Long get() = coins + bonusCoins
}

val COIN_TOP_UP_PACKS = listOf(
    CoinTopUpPack("starter", "Starter Pack", 1_000L, 100L, 10L, 100L, "₹10 Demo", "POPULAR", 0xFF22D3EE),
    CoinTopUpPack("party", "Party Pack", 5_000L, 600L, 25L, 500L, "₹49 Demo", "+12%", 0xFF8B5CF6),
    CoinTopUpPack("gamer", "Gamer Pack", 15_000L, 2_500L, 60L, 1_500L, "₹149 Demo", "HOT", 0xFFA855F7),
    CoinTopUpPack("royal", "Royal Pack", 50_000L, 10_000L, 150L, 5_000L, "₹499 Demo", "+20%", 0xFFF43F7A),
    CoinTopUpPack("vip_whale", "VIP Titan", 500_000L, 150_000L, 1_000L, 50_000L, "₹1,299 Demo", "BEST", 0xFFF59E0B),
    CoinTopUpPack("sovereign", "Sovereign Vault", 5_000_000L, 2_000_000L, 8_000L, 500_000L, "₹3,999 Demo", "MEGA", 0xFFFBBF24),
    CoinTopUpPack("billionaire", "Billionaire Box", 15_000_000L, 5_000_000L, 25_000L, 1_500_000L, "₹9,999 Demo", "VIP+", 0xFF38BDF8),
    CoinTopUpPack("galaxy_whale", "Galaxy Whale", 80_000_000L, 25_000_000L, 120_000L, 8_000_000L, "₹49,999 Demo", "WHALE", 0xFFE879F9),
    CoinTopUpPack("lakh_1", "1 Lakh Vault", 200_000_000L, 60_000_000L, 300_000L, 20_000_000L, "₹1L Demo", "+30%", 0xFF10F5A0),
    CoinTopUpPack("lakh_5", "5 Lakh Empire", 1_200_000_000L, 400_000_000L, 1_500_000L, 100_000_000L, "₹5L Demo", "ROYAL", 0xFFF97316),
    CoinTopUpPack("lakh_10", "10 Lakh Sultan", 3_000_000_000L, 1_000_000_000L, 4_000_000L, 250_000_000L, "₹10L Demo", "ULTRA", 0xFFF43F7A),
    CoinTopUpPack("lakh_25", "25 Lakh Monarch", 10_000_000_000L, 3_500_000_000L, 12_000_000L, 800_000_000L, "₹25L Demo", "GODLY", 0xFFA855F7),
    CoinTopUpPack("lakh_50", "50 Lakh Omni God", 50_000_000_000L, 10_000_000_000L, 50_000_000L, 3_000_000_000L, "₹50L Demo", "MAX 50L", 0xFFFBBF24)
)

data class BadgeDef(
    val id: String,
    val label: String,
    val emoji: String,
    val desc: String,
    val colorHex: Long
)

val BADGE_CATALOG = listOf(
    BadgeDef("FIRST_JOIN", "Star Rookie", "🌟", "Joined PlayVibe", 0xFF22D3EE),
    BadgeDef("FIRST_WIN", "First Victory", "🏆", "Won a mini-game", 0xFFFBBF24),
    BadgeDef("HIGH_ROLLER", "Gift King", "🎁", "Sent a luxury gift", 0xFFF43F7A),
    BadgeDef("FAMILY_STAR", "Clan Warrior", "🛡️", "Joined a Family", 0xFFA855F7),
    BadgeDef("SOCIAL_PRO", "Party Magnet", "💬", "Added a friend", 0xFF10F5A0),
    BadgeDef("VIP_ELITE", "Purple VIP", "👑", "Reached VIP 2+", 0xFFC084FC),
    BadgeDef("VIP_ROYAL", "Gold Duke", "⚜️", "Reached VIP 10+", 0xFFF59E0B),
    BadgeDef("VIP_EMPEROR", "Mythic Lord", "🐉", "Reached VIP 20+", 0xFFE879F9),
    BadgeDef("VIP_GOD", "Sovereign God", "🪐", "Reached VIP 30", 0xFFFBBF24),
    BadgeDef("CHARM_KING", "Charm Legend", "💎", "Reached Charm Lv.25+", 0xFFF43F7A),
    BadgeDef("TOP_UP_PRO", "Coin Tycoon", "💰", "Claimed a Top-Up", 0xFF22D3EE)
)

data class VipTier(
    val level: Int,
    val title: String,
    val minPoints: Long,
    val accentHex: Long,
    val perk: String,
    val entranceName: String = "Starlight Step",
    val entranceEmoji: String = "✨"
)

data class VipEntranceEvent(
    val userName: String,
    val avatarStyle: Int,
    val vipLevel: Int,
    val charm: Long = 0L,
    val triggerId: Long = System.currentTimeMillis()
)

val VIP_TIERS = listOf(
    VipTier(0, "Member", 0L, 0xFF7B6EA0, "Start playing to unlock VIP 1", "Stage Walk", "🎧"),
    VipTier(1, "VIP 1 • Spark", 100L, 0xFF22D3EE, "Cyan VIP tag & daily boost", "Cyan Spark", "✨"),
    VipTier(2, "VIP 2 • Neon", 300L, 0xFF38BDF8, "Neon glow avatar ring", "Neon Scooter", "🛴"),
    VipTier(3, "VIP 3 • Velvet", 700L, 0xFF8B5CF6, "Purple VIP frame & badge", "Velvet Hover", "🛸"),
    VipTier(4, "VIP 4 • Prism", 1_400L, 0xFFA855F7, "Priority room mic badge", "Prism Wave", "🌊"),
    VipTier(5, "VIP 5 • Amethyst", 2_500L, 0xFFC084FC, "Amethyst aura highlight", "Amethyst Drift", "💜"),
    VipTier(6, "VIP 6 • Gold Star", 4_500L, 0xFFFBBF24, "GOLD Name unlocked everywhere!", "Gold Roadster", "🏎️"),
    VipTier(7, "VIP 7 • Auric", 7_000L, 0xFFF59E0B, "Gold Name + spark trail", "Auric Coupe", "🚗"),
    VipTier(8, "VIP 8 • Crimson Gold", 10_000L, 0xFFFB7185, "Gold Name + double energy", "Crimson Bike", "🏍️"),
    VipTier(9, "VIP 9 • Eclipse", 14_500L, 0xFFF43F7A, "Gold Name + eclipse glow", "Eclipse Speedboat", "🚤"),
    VipTier(10, "VIP 10 • Grand Duke", 20_000L, 0xFFFBBF24, "Gold Duke badge & crown", "Royal Limo", "🚘"),
    VipTier(11, "VIP 11 • Rose Sovereign", 27_000L, 0xFFF472B6, "Shimmer Rose-Gold Name FX!", "Rose Yacht", "🛥️"),
    VipTier(12, "VIP 12 • Archlord", 35_000L, 0xFF10F5A0, "Shimmer Name + emerald halo", "Jade Jet", "✈️"),
    VipTier(13, "VIP 13 • Tempest", 44_000L, 0xFF38BDF8, "Shimmer Name + storm beam", "Storm Chariot", "⚡"),
    VipTier(14, "VIP 14 • Astral", 54_000L, 0xFFD946EF, "Shimmer Name + starfall", "Astral Wing", "🦋"),
    VipTier(15, "VIP 15 • Overlord", 65_000L, 0xFFFBBF24, "Shimmer Name + gold blast", "Golden Castle", "🏰"),
    VipTier(16, "VIP 16 • Prism King", 80_000L, 0xFF22D3EE, "Cyan-Gold Prism Name FX!", "Prism Phoenix", "🦅"),
    VipTier(17, "VIP 17 • Valkyrie", 96_000L, 0xFF67E8F9, "Prism Name + wing burst", "Sky Cruiser", "🚀"),
    VipTier(18, "VIP 18 • Solaris", 114_000L, 0xFFFDE047, "Prism Name + solar ring", "Solar Pegasus", "🦄"),
    VipTier(19, "VIP 19 • Nebular", 132_000L, 0xFFC084FC, "Prism Name + comet rain", "Comet Carriage", "☄️"),
    VipTier(20, "VIP 20 • Mythic Lord", 150_000L, 0xFFE879F9, "Mythic Lord crest & aura", "Void Dragon", "🐉"),
    VipTier(21, "VIP 21 • Flame Duke", 180_000L, 0xFFF97316, "Flame-Violet Gold Name FX!", "Inferno Griffin", "🔥"),
    VipTier(22, "VIP 22 • Obsidian King", 215_000L, 0xFFA855F7, "Flame Name + shadow storm", "Obsidian Dragon", "🐲"),
    VipTier(23, "VIP 23 • Titan", 255_000L, 0xFFF43F7A, "Flame Name + titan shockwave", "Titan Airship", "🛸"),
    VipTier(24, "VIP 24 • Seraph", 300_000L, 0xFFFBBF24, "Flame Name + angel halo", "Seraph Throne", "🪽"),
    VipTier(25, "VIP 25 • Immortal", 350_000L, 0xFFE879F9, "Immortal hall-of-fame FX", "Star Palace", "🌌"),
    VipTier(26, "VIP 26 • Celestial", 410_000L, 0xFF22D3EE, "Rainbow-Gold Diamond Name!", "Diamond Meteor", "💎"),
    VipTier(27, "VIP 27 • Infinity", 480_000L, 0xFF10F5A0, "Diamond Name + orbit rings", "Infinity Ark", "🌠"),
    VipTier(28, "VIP 28 • Monarch", 560_000L, 0xFFF43F7A, "Diamond Name + monarch beam", "Monarch Crown", "⚜️"),
    VipTier(29, "VIP 29 • Eternal", 650_000L, 0xFFC084FC, "Diamond Name + cosmos burst", "Eternal Phoenix", "🔱"),
    VipTier(30, "VIP 30 • Sovereign God", 750_000L, 0xFFFBBF24, "MAX God Name + Universe FX!", "Universe Throne", "🪐")
)

fun vipTierForLevel(level: Int): VipTier {
    val safe = level.coerceIn(0, 99999)
    VIP_TIERS.firstOrNull { it.level == safe }?.let { return it }
    val minPts = 750_000L + (safe - 30).toLong() * 120_000L
    return when {
        safe <= 60 -> VipTier(safe, "VIP $safe • Star Emperor", minPts, 0xFF38BDF8, "Rainbow-Gold Name & Star Beam", "Starlight Cruiser", "🌌")
        safe <= 100 -> VipTier(safe, "VIP $safe • Galactic Titan", minPts, 0xFF10F5A0, "Diamond Name & Titan Storm", "Galactic Titan", "⚡")
        safe <= 250 -> VipTier(safe, "VIP $safe • Dragon Lord", minPts, 0xFFA855F7, "Mythic Name & Dragon Aura", "Immortal Dragon", "🐉")
        safe <= 500 -> VipTier(safe, "VIP $safe • Astral Archon", minPts, 0xFFF43F7A, "Archon Beam & Halo Wings", "Astral Archon", "🪽")
        safe <= 1_000 -> VipTier(safe, "VIP $safe • Cosmic Monarch", minPts, 0xFFE879F9, "Monarch Throne Entrance", "Cosmic Throne", "⚜️")
        safe <= 5_000 -> VipTier(safe, "VIP $safe • Eternal Deity", minPts, 0xFFF97316, "Deity Shockwave & Aura", "Eternal Phoenix", "🔱")
        safe <= 15_000 -> VipTier(safe, "VIP $safe • Nebula Sovereign", minPts, 0xFF22D3EE, "Nebula Prism Halo FX", "Nebula Ark", "💎")
        safe <= 50_000 -> VipTier(safe, "VIP $safe • Multiverse King", minPts, 0xFFC084FC, "Multiverse Beam & Rain", "Multiverse Throne", "🌀")
        safe < 99999 -> VipTier(safe, "VIP $safe • Genesis God", minPts, 0xFFF43F7A, "Genesis God Stage Aura", "Genesis Chariot", "👁️")
        else -> VipTier(99999, "VIP 99999 • Omni Creator", minPts, 0xFFFDE047, "MAX VIP 99999 Supreme God!", "Universe Founder", "🪐")
    }
}

fun computeVipTier(vipPoints: Long): VipTier {
    if (vipPoints < 750_000L) {
        return VIP_TIERS.lastOrNull { vipPoints >= it.minPoints } ?: VIP_TIERS.first()
    }
    val extra = ((vipPoints - 750_000L) / 120_000L).toInt()
    val lvl = (30 + extra).coerceIn(30, 99999)
    return vipTierForLevel(lvl)
}

fun computeNextVipTier(vipPoints: Long): VipTier? {
    val cur = computeVipTier(vipPoints)
    if (cur.level >= 99999) return null
    return vipTierForLevel(cur.level + 1)
}

data class CharmTier(
    val level: Int,
    val groupName: String,
    val minCharm: Long,
    val emblemKey: String,
    val accentHex: Long,
    val secondaryHex: Long,
    val perk: String
)

private data class CharmGroupSpec(
    val group: String,
    val emblem: String,
    val accent: Long,
    val secondary: Long,
    val perk: String
)

private fun buildCharmTiers(): List<CharmTier> {
    val list = mutableListOf(
        CharmTier(0, "Newcomer", 0L, "SPARK", 0xFF7B6EA0, 0xFFA855F7, "Send gifts to earn Charm Lv.1")
    )
    var threshold = 100L
    for (lvl in 1..50) {
        val spec = when (lvl) {
            in 1..5 -> CharmGroupSpec("Spark", "SPARK", 0xFF38BDF8L, 0xFF22D3EEL, "Glowing ember star crest")
            in 6..10 -> CharmGroupSpec("Crow Wing", "RAVEN", 0xFFA855F7L, 0xFFF43F7AL, "Obsidian Crow / Raven wing crest")
            in 11..15 -> CharmGroupSpec("Crescent", "CRESCENT", 0xFF818CF8L, 0xFF67E8F9L, "Moonlight blade aura crest")
            in 16..20 -> CharmGroupSpec("Nova Star", "STAR", 0xFFFBBF24L, 0xFFC084FCL, "Radiant 8-point twin star")
            in 21..25 -> CharmGroupSpec("Gold Crown", "CROWN", 0xFFF59E0BL, 0xFFF43F7AL, "Jewel-set imperial crown")
            in 26..30 -> CharmGroupSpec("Phoenix", "PHOENIX", 0xFFF97316L, 0xFFFBBF24L, "Blazing phoenix wings crest")
            in 31..35 -> CharmGroupSpec("Lotus", "LOTUS", 0xFF22D3EEL, 0xFFE879F9L, "Animated crystal lotus halo")
            in 36..40 -> CharmGroupSpec("Seraph Halo", "SERAPH", 0xFFFDE047L, 0xFFA855F7L, "Rotating sun-ring seraph crest")
            in 41..45 -> CharmGroupSpec("Void Dragon", "DRAGON", 0xFFA855F7L, 0xFFFBBF24L, "Horned void dragon shield")
            else -> CharmGroupSpec("Eternal Cosmos", "COSMOS", 0xFFFBBF24L, 0xFF22D3EEL, "Ultimate galaxy relic (Beyond Crown!)")
        }
        list.add(
            CharmTier(
                level = lvl,
                groupName = spec.group,
                minCharm = threshold,
                emblemKey = spec.emblem,
                accentHex = spec.accent,
                secondaryHex = spec.secondary,
                perk = spec.perk
            )
        )
        val step = when {
            lvl < 5 -> 150L
            lvl < 10 -> 400L
            lvl < 15 -> 900L
            lvl < 20 -> 1_800L
            lvl < 25 -> 3_200L
            lvl < 30 -> 5_500L
            lvl < 35 -> 9_000L
            lvl < 40 -> 14_000L
            lvl < 45 -> 22_000L
            else -> 35_000L
        }
        threshold += step
    }
    return list
}

val CHARM_TIERS: List<CharmTier> = buildCharmTiers()

fun charmTierForLevel(level: Int): CharmTier {
    val safe = level.coerceIn(0, 99999)
    CHARM_TIERS.firstOrNull { it.level == safe }?.let { return it }
    val base = CHARM_TIERS.last().minCharm
    val minC = base + (safe - 50).toLong() * 150_000L
    return when {
        safe <= 100 -> CharmTier(safe, "Eternal Cosmos", minC, "COSMOS", 0xFFFBBF24, 0xFF22D3EE, "Galaxy relic halo aura")
        safe <= 250 -> CharmTier(safe, "Dragon Emperor", minC, "DRAGON", 0xFFA855F7, 0xFFFBBF24, "Mythic void dragon shield")
        safe <= 500 -> CharmTier(safe, "Seraphim Nova", minC, "SERAPH", 0xFFFDE047, 0xFFE879F9, "Angelic sun-ring seraph")
        safe <= 1_000 -> CharmTier(safe, "Diamond Lotus", minC, "LOTUS", 0xFF22D3EE, 0xFFE879F9, "Crystal lotus prestige")
        safe <= 5_000 -> CharmTier(safe, "Celestial Phoenix", minC, "PHOENIX", 0xFFF97316, 0xFFFBBF24, "Blazing rebirth phoenix")
        safe <= 15_000 -> CharmTier(safe, "Astral Sovereign", minC, "COSMOS", 0xFF38BDF8, 0xFFF43F7A, "Supreme astral deity crest")
        safe <= 50_000 -> CharmTier(safe, "Multiverse Empress", minC, "SERAPH", 0xFFE879F9, 0xFF10F5A0, "Multiverse starlight halo")
        safe < 99999 -> CharmTier(safe, "Genesis Relic", minC, "DRAGON", 0xFFF43F7A, 0xFFFDE047, "Genesis immortal aura")
        else -> CharmTier(99999, "Omni Charm God", minC, "COSMOS", 0xFFFDE047, 0xFFE879F9, "MAX Charm 99999 Galaxy God!")
    }
}

fun computeCharmTier(charm: Long): CharmTier {
    val maxCurated = CHARM_TIERS.last().minCharm
    if (charm < maxCurated) {
        return CHARM_TIERS.lastOrNull { charm >= it.minCharm } ?: CHARM_TIERS.first()
    }
    val extra = ((charm - maxCurated) / 150_000L).toInt()
    val lvl = (50 + extra).coerceIn(50, 99999)
    return charmTierForLevel(lvl)
}

fun computeNextCharmTier(charm: Long): CharmTier? {
    val cur = computeCharmTier(charm)
    if (cur.level >= 99999) return null
    return charmTierForLevel(cur.level + 1)
}

fun rewardForStreakDay(streakDay: Long): LoginRewardDay {
    val idx = ((streakDay - 1L).coerceAtLeast(0L) % 7L).toInt()
    return LOGIN_REWARDS_7DAY[idx]
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Player",
    val bio: String = "Ready to dominate the stage!",
    val avatarStyle: Long = 0L,
    val frameStyle: Long = 0L,
    val level: Long = 1L,
    val xp: Long = 0L,
    val coins: Long = 1000L,
    val gems: Long = 50L,
    val wins: Long = 0L,
    val gamesPlayed: Long = 0L,
    val vipPoints: Long = 0L,
    val charm: Long = 0L,
    val familyId: String = "",
    val familyName: String = "",
    val badges: List<String> = listOf("FIRST_JOIN"),
    val claimedRewards: List<String> = emptyList(),
    val ownedItems: List<String> = emptyList(),
    val activeTag: String = "",
    val activeNameColor: String = "",
    val activeRingId: String = "",
    val cpPartnerUid: String = "",
    val cpPartnerName: String = "",
    val cpPartnerAvatar: Long = 0L,
    val cpPoints: Long = 0L,
    val dailyStreak: Long = 0L,
    val lastClaimDay: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WalletTxn(
    @DocumentId val id: String = "",
    val txnType: String = "BONUS",
    val title: String = "",
    val amount: Long = 0L,
    val balanceAfter: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FriendEntry(
    @DocumentId val id: String = "",
    val friendUid: String = "",
    val displayName: String = "",
    val avatarStyle: Long = 0L,
    val vipLevel: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MatchRecord(
    @DocumentId val id: String = "",
    val gameType: String = "WHO_IS_SPY",
    val title: String = "",
    val outcome: String = "WIN",
    val score: Long = 0L,
    val coinsEarned: Long = 0L,
    val xpEarned: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PublicProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Player",
    val avatarStyle: Long = 0L,
    val frameStyle: Long = 0L,
    val level: Long = 1L,
    val xp: Long = 0L,
    val wins: Long = 0L,
    val vipLevel: Long = 0L,
    val charm: Long = 0L,
    val familyName: String = "",
    val activeTag: String = "",
    val activeNameColor: String = "",
    val activeRingId: String = "",
    val discoverable: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Family(
    @DocumentId val id: String = "",
    val leaderId: String = "",
    val leaderName: String = "",
    val name: String = "",
    val motto: String = "",
    val emblemStyle: Long = 0L,
    val gloryPoints: Long = 0L,
    val memberCount: Long = 1L,
    val memberUids: List<String> = emptyList(),
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DmThread(
    @DocumentId val id: String = "",
    val memberUids: List<String> = emptyList(),
    val memberNames: Map<String, String> = emptyMap(),
    val memberAvatars: Map<String, Long> = emptyMap(),
    val lastMessage: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DmMessage(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PartyRoom(
    @DocumentId val id: String = "",
    val hostId: String = "",
    val hostName: String = "",
    val title: String = "",
    val category: String = "VOICE",
    val visibility: String = "PUBLIC",
    val activeTopic: String = "",
    val memberCount: Long = 1L,
    val giftTotal: Long = 0L,
    val roomStatus: String = "LIVE",
    val themeId: String = "NEON_NIGHT",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RoomSeat(
    @DocumentId val id: String = "",
    val seatIndex: Long = 0L,
    val occupantId: String = "",
    val occupantName: String = "",
    val avatarStyle: Long = 0L,
    val vipLevel: Long = 0L,
    val activeTag: String = "",
    val activeNameColor: String = "",
    val muted: Boolean = true,
    val speaking: Boolean = false,
    val visibility: String = "PUBLIC",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RoomMessage(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val avatarStyle: Long = 0L,
    val vipLevel: Long = 0L,
    val activeTag: String = "",
    val activeNameColor: String = "",
    val text: String = "",
    val msgType: String = "CHAT",
    val giftId: String = "",
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ClubMoment(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val avatarStyle: Long = 0L,
    val content: String = "",
    val tag: String = "VIBE",
    val likesCount: Long = 0L,
    val likedByUids: List<String> = emptyList(),
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
