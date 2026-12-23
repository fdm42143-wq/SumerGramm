package com.example.data

import kotlin.random.Random

object CatalogData {
    val SUMERGRAM_GIFTS_CATALOG: List<GiftCatalogItem> = listOf(
        GiftCatalogItem(
            id = "gift-teddy",
            iconKey = GiftIconKey.teddy,
            emoji = "🧸",
            title = "تيدي",
            titleEn = "Teddy",
            description = "دب تيدي لطيف لإسعاد أصدقائك وتزيين ملفهم.",
            starsCost = 15,
            rarity = GiftRarity.normal,
            accentHex = "#F59E0B",
            supplyLabel = "هدية",
            serialPrefix = "TD"
        ),
        GiftCatalogItem(
            id = "gift-heart",
            iconKey = GiftIconKey.heart,
            emoji = "💘",
            title = "قلب",
            titleEn = "Heart",
            description = "قلب يعبر عن المحبة والتقدير الصادق.",
            starsCost = 15,
            rarity = GiftRarity.normal,
            accentHex = "#FB7185",
            supplyLabel = "هدية",
            serialPrefix = "HT"
        ),
        GiftCatalogItem(
            id = "gift-rose",
            iconKey = GiftIconKey.rose,
            emoji = "🌷",
            title = "وردة",
            titleEn = "Rose",
            description = "وردة أنيقة لمناسباتك ولحظاتك الجميلة.",
            starsCost = 15,
            rarity = GiftRarity.normal,
            accentHex = "#F43F5E",
            supplyLabel = "هدية",
            serialPrefix = "RS"
        ),
        GiftCatalogItem(
            id = "gift-butterfly",
            iconKey = GiftIconKey.butterfly,
            emoji = "🦋",
            title = "فراشة",
            titleEn = "Butterfly",
            description = "فراشة زرقاء رقيقة تضيف لمسة جمال للملف الشخصي.",
            starsCost = 20,
            rarity = GiftRarity.normal,
            accentHex = "#38BDF8",
            supplyLabel = "هدية",
            serialPrefix = "BF"
        ),
        GiftCatalogItem(
            id = "gift-strawberry",
            iconKey = GiftIconKey.strawberry,
            emoji = "🍓",
            title = "فراولة",
            titleEn = "Strawberry",
            description = "فراولة حلوة ومميزة لإهدائها لأعز الأصدقاء.",
            starsCost = 20,
            rarity = GiftRarity.normal,
            accentHex = "#F43F5E",
            supplyLabel = "هدية",
            serialPrefix = "SB"
        ),
        GiftCatalogItem(
            id = "gift-lips",
            iconKey = GiftIconKey.lips,
            emoji = "💋",
            title = "شفاه",
            titleEn = "Lips",
            description = "هدية مميزة للتعبير عن المودة والاهتمام.",
            starsCost = 25,
            rarity = GiftRarity.normal,
            accentHex = "#E11D48",
            supplyLabel = "هدية",
            serialPrefix = "LP"
        ),
        GiftCatalogItem(
            id = "gift-headphones",
            iconKey = GiftIconKey.headphones,
            emoji = "🎧",
            title = "سماعة",
            titleEn = "Headphones",
            description = "سماعة أنيقة لعشاق الموسيقى والأجواء الهادئة.",
            starsCost = 25,
            rarity = GiftRarity.normal,
            accentHex = "#818CF8",
            supplyLabel = "هدية",
            serialPrefix = "HP"
        ),
        GiftCatalogItem(
            id = "gift-rocket",
            iconKey = GiftIconKey.rocket,
            emoji = "🚀",
            title = "صاروخ",
            titleEn = "Rocket",
            description = "صاروخ منطلق نحو النجوم يرمز للطموح والتميز.",
            starsCost = 25,
            rarity = GiftRarity.normal,
            accentHex = "#38BDF8",
            supplyLabel = "هدية",
            serialPrefix = "RK"
        ),
        GiftCatalogItem(
            id = "gift-ziggurat",
            iconKey = GiftIconKey.ziggurat,
            emoji = "🏛️",
            title = "زقورة سومر",
            titleEn = "Sumerian Ziggurat",
            description = "رمز حضارة وادي الرافدين العريقة بإصدار نادر.",
            starsCost = 100,
            rarity = GiftRarity.rare,
            accentHex = "#F59E0B",
            supplyLabel = "نادرة",
            serialPrefix = "ZG"
        ),
        GiftCatalogItem(
            id = "gift-iraq-flag",
            iconKey = GiftIconKey.iraq_flag,
            emoji = "🇮🇶",
            title = "علم العراق",
            titleEn = "Iraq Flag",
            description = "مقتنية فاخرة مطورة ترمز إلى الأصالة والاعتزاز.",
            starsCost = 150,
            rarity = GiftRarity.upgraded,
            accentHex = "#10B981",
            supplyLabel = "أسطورية",
            serialPrefix = "IQ"
        )
    )

    val GIFT_TITLE_BY_ICON_KEY: Map<GiftIconKey, String> = mapOf(
        GiftIconKey.teddy to "تيدي",
        GiftIconKey.heart to "قلب",
        GiftIconKey.rose to "وردة",
        GiftIconKey.butterfly to "فراشة",
        GiftIconKey.strawberry to "فراولة",
        GiftIconKey.lips to "شفاه",
        GiftIconKey.headphones to "سماعة",
        GiftIconKey.rocket to "صاروخ",
        GiftIconKey.trophy to "كأس",
        GiftIconKey.diamond to "الماسة",
        GiftIconKey.crown to "تاج",
        GiftIconKey.cake to "كعكة",
        GiftIconKey.iraq_flag to "علم العراق",
        GiftIconKey.ziggurat to "زقورة سومر",
        GiftIconKey.palm to "نخلة",
        GiftIconKey.dallah to "دلة",
        GiftIconKey.cigarette to "جكارة"
    )

    fun generateGiftSerial(prefix: String = "SG"): String {
        val num = 100 + Random.nextInt(900)
        return "$prefix #$num"
    }

    fun getRarityLabel(rarity: GiftRarity, isEn: Boolean = false): String = when (rarity) {
        GiftRarity.royal -> if (isEn) "Royal" else "ملكي"
        GiftRarity.upgraded -> if (isEn) "Legendary" else "أسطوري"
        GiftRarity.rare -> if (isEn) "Rare" else "نادر"
        GiftRarity.normal -> if (isEn) "Classic" else "عادي"
    }

    data class EmojiCategory(val id: String, val label: String, val icon: String, val emojis: List<String>)

    val EMOJI_CATEGORIES: List<EmojiCategory> = listOf(
        EmojiCategory(
            "recent", "الشائعة", "🕒",
            listOf("😀", "😂", "🥰", "😍", "😎", "😭", "❤️", "🔥", "👍", "🙏", "✨", "🎉", "🤝", "🫡", "💯", "🌹")
        ),
        EmojiCategory(
            "faces", "الوجوه", "😀",
            listOf(
                "😀", "😃", "😄", "😁", "😆", "😅", "🤣", "😂", "🙂", "🙃", "😉", "😊", "😇", "🥰", "😍",
                "🤩", "😘", "😋", "😛", "😜", "🤪", "🤑", "🤗", "🤭", "🤫", "🤔", "🫡", "😐", "😏", "😒",
                "🙄", "😬", "😌", "😔", "😴", "🥳", "😎", "🤓", "😕", "😮", "😳", "🥺", "🥹", "😢", "😭", "😱", "😡"
            )
        ),
        EmojiCategory(
            "hearts", "القلوب", "❤️",
            listOf(
                "❤️", "🩷", "🧡", "💛", "💚", "💙", "🩵", "💜", "🤎", "🖤", "🤍", "💔",
                "💕", "💞", "💓", "💗", "💖", "💘", "💝", "🫶", "💌", "💋", "🌹", "🌸", "🌺", "🌷"
            )
        ),
        EmojiCategory(
            "hands", "الإيماءات", "👍",
            listOf(
                "👋", "👌", "✌️", "🤞", "🤟", "🤙", "👍", "👎", "👏", "🙌", "🫶", "🤝", "🙏", "💪",
                "🎉", "🎊", "🔥", "⭐", "🌟", "✨", "💫", "⚡", "💥", "💯"
            )
        ),
        EmojiCategory(
            "life", "منوعات", "☕",
            listOf(
                "☕", "🍵", "🍰", "🍕", "🍔", "🍉", "🍓", "🍒", "🍇", "🚗", "✈️", "🚀", "🏠", "🕌",
                "🌙", "☀️", "🌈", "❄️", "💎", "👑", "🏆", "🎯", "🎮", "🎧", "🎤", "📱", "💻", "📷", "🔔", "🔒", "🎵"
            )
        )
    )

    val QUICK_REACTIONS = listOf("❤️", "👍", "😂", "🔥", "😮", "😢")

    val AVATAR_GRADIENTS = listOf("sky", "indigo", "emerald", "rose", "amber", "cyan", "slate", "fuchsia")

    val STORY_GRADIENTS = listOf("sky", "rose", "emerald", "amber", "slate")

    data class TonStarPackage(
        val id: String,
        val stars: Int,
        val bonusStars: Int = 0,
        val tonAmount: Double,
        val labelAr: String,
        val labelEn: String,
        val popular: Boolean = false
    )

    data class TonPremiumPackage(
        val id: String,
        val months: Int,
        val tonAmount: Double,
        val labelAr: String,
        val labelEn: String,
        val saveBadge: String? = null
    )

    val TON_STAR_PACKAGES = listOf(
        TonStarPackage("stars_100", 100, 0, 0.5, "100 نجمة", "100 Stars"),
        TonStarPackage("stars_250", 250, 15, 1.15, "250 نجمة", "250 Stars", popular = true),
        TonStarPackage("stars_500", 500, 50, 2.2, "500 نجمة", "500 Stars"),
        TonStarPackage("stars_1000", 1000, 150, 4.0, "1000 نجمة", "1000 Stars")
    )

    val TON_PREMIUM_PACKAGES = listOf(
        TonPremiumPackage("premium_1m", 1, 1.5, "اشتراك شهر واحد", "1 Month Premium"),
        TonPremiumPackage("premium_12m", 12, 12.0, "اشتراك سنة كاملة", "1 Year Premium", "وفّر 33%")
    )

    const val DEFAULT_TON_WALLET = "UQAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAJKZ"

    val SUPABASE_SCHEMA_SQL = """
        -- راجع ملف supabase_schema.sql الكامل في جذر المشروع
        -- الجداول: sg_users, sg_auth (bcrypt), sg_sessions, sg_contacts,
        -- sg_chats, sg_messages, sg_stories, sg_folders, sg_stickers,
        -- sg_reports, custom_gifts, gift_market_listings,
        -- sg_ton_orders, sg_support_inbox, sg_channel_logs, sg_app_settings
        -- دوال RPC: sg_register, sg_login, sg_get_session, sg_logout, sg_sync_username
        -- Storage Bucket: sumergram-media
        -- إعدادات الربط: ملف SupabaseConfig.kt + .env / Secrets Panel
    """.trimIndent()
}
