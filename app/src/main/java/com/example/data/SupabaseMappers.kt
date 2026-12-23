package com.example.data

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.*

internal val sgJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
    explicitNulls = false
}

internal fun JsonObject.str(key: String, default: String = ""): String =
    (this[key] as? JsonPrimitive)?.contentOrNull ?: default

internal fun JsonObject.strOrNull(key: String): String? =
    (this[key] as? JsonPrimitive)?.contentOrNull

internal fun JsonObject.bool(key: String, default: Boolean = false): Boolean =
    (this[key] as? JsonPrimitive)?.booleanOrNull ?: default

internal fun JsonObject.int(key: String, default: Int = 0): Int =
    (this[key] as? JsonPrimitive)?.intOrNull ?: default

internal fun JsonObject.longOrNull(key: String): Long? =
    (this[key] as? JsonPrimitive)?.longOrNull

internal fun JsonObject.double(key: String, default: Double = 0.0): Double =
    (this[key] as? JsonPrimitive)?.doubleOrNull ?: default

internal fun JsonObject.doubleOrNull(key: String): Double? =
    (this[key] as? JsonPrimitive)?.doubleOrNull

internal fun JsonObject.strList(key: String): List<String> =
    (this[key] as? JsonArray)?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull } ?: emptyList()

internal inline fun <reified T> JsonObject.decodeObj(key: String): T? =
    this[key]?.takeIf { it !is JsonNull }?.let {
        try { sgJson.decodeFromJsonElement<T>(it) } catch (_: Exception) { null }
    }

internal inline fun <reified T> JsonObject.decodeList(key: String): List<T> =
    (this[key] as? JsonArray)?.mapNotNull {
        try { sgJson.decodeFromJsonElement<T>(it) } catch (_: Exception) { null }
    } ?: emptyList()

internal inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, default: T): T {
    if (raw.isNullOrBlank()) return default
    return enumValues<T>().firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: default
}

internal fun List<String>.toJsonArray(): JsonArray = buildJsonArray { forEach { add(it) } }

internal object SupabaseMappers {

    fun userFromJson(obj: JsonObject): SGUser = SGUser(
        id = obj.str("id"),
        name = obj.str("name", "مستخدم"),
        username = obj.str("username"),
        bio = obj.str("bio"),
        birthday = obj.strOrNull("birthday"),
        avatarUrl = obj.strOrNull("avatar_url"),
        avatarGradient = obj.str("avatar_gradient", "sky"),
        badge = enumOrDefault(obj.strOrNull("badge"), VerificationBadge.none),
        role = enumOrDefault(obj.strOrNull("role"), UserRole.user),
        isBanned = obj.bool("is_banned"),
        isOnline = obj.bool("is_online"),
        lastSeen = obj.str("last_seen", TimeUtils.nowIso()),
        createdAt = obj.str("created_at", TimeUtils.nowIso()),
        isBot = obj.bool("is_bot"),
        botKind = obj.strOrNull("bot_kind"),
        botOwnerId = obj.strOrNull("bot_owner_id"),
        botDescription = obj.strOrNull("bot_description"),
        botDisabled = obj.bool("bot_disabled"),
        botCommands = obj.decodeList("bot_commands"),
        botButtons = obj.decodeList("bot_buttons"),
        botAutoReplies = obj.decodeList("bot_auto_replies"),
        profileMusic = obj.decodeObj("profile_music"),
        starsBalance = obj.int("stars_balance"),
        gifts = obj.decodeList("gifts"),
        isPremium = obj.bool("is_premium"),
        wearableGiftIconKey = obj.strOrNull("wearable_gift_icon_key")?.let {
            enumOrDefault(it, GiftIconKey.crown).takeIf { k -> k.name.equals(it, ignoreCase = true) }
        },
        wearableGiftTitle = obj.strOrNull("wearable_gift_title"),
        profileHeaderAccent = obj.strOrNull("profile_header_accent")
    )

    fun userToJson(u: SGUser): JsonObject = buildJsonObject {
        put("id", u.id)
        put("name", u.name)
        put("username", u.username)
        put("bio", u.bio)
        u.birthday?.let { put("birthday", it) } ?: put("birthday", JsonNull)
        u.avatarUrl?.let { put("avatar_url", it) } ?: put("avatar_url", JsonNull)
        put("avatar_gradient", u.avatarGradient)
        put("badge", u.badge.name)
        put("role", u.role.name)
        put("is_banned", u.isBanned)
        put("is_online", u.isOnline)
        put("last_seen", u.lastSeen)
        put("stars_balance", u.starsBalance)
        put("is_premium", u.isPremium)
        put("is_bot", u.isBot)
        u.botKind?.let { put("bot_kind", it) }
        u.botOwnerId?.let { put("bot_owner_id", it) }
        u.botDescription?.let { put("bot_description", it) }
        put("bot_disabled", u.botDisabled)
        put("bot_commands", sgJson.encodeToJsonElement(u.botCommands))
        put("bot_buttons", sgJson.encodeToJsonElement(u.botButtons))
        put("bot_auto_replies", sgJson.encodeToJsonElement(u.botAutoReplies))
        u.profileMusic?.let { put("profile_music", sgJson.encodeToJsonElement(it)) }
        put("gifts", sgJson.encodeToJsonElement(u.gifts))
        u.wearableGiftIconKey?.let { put("wearable_gift_icon_key", it.name) } ?: put("wearable_gift_icon_key", JsonNull)
        u.wearableGiftTitle?.let { put("wearable_gift_title", it) } ?: put("wearable_gift_title", JsonNull)
        u.profileHeaderAccent?.let { put("profile_header_accent", it) } ?: put("profile_header_accent", JsonNull)
    }

    fun chatFromJson(obj: JsonObject): SGChat = SGChat(
        id = obj.str("id"),
        type = enumOrDefault(obj.strOrNull("type"), ChatType.private),
        title = obj.str("title"),
        username = obj.strOrNull("username"),
        description = obj.strOrNull("description"),
        avatarUrl = obj.strOrNull("avatar_url"),
        avatarGradient = obj.str("avatar_gradient", "sky"),
        badge = enumOrDefault(obj.strOrNull("badge"), VerificationBadge.none),
        memberIds = obj.strList("member_ids"),
        adminIds = obj.strList("admin_ids"),
        adminPermissions = obj.decodeObj<Map<String, ChannelAdminPermissions>>("admin_permissions").orEmpty(),
        ownerId = obj.str("owner_id", "system"),
        isPinned = obj.bool("is_pinned"),
        isMuted = obj.bool("is_muted"),
        isFavorite = obj.bool("is_favorite"),
        isArchived = obj.bool("is_archived"),
        isPrivateChannel = obj.bool("is_private_channel"),
        inviteCode = obj.strOrNull("invite_code"),
        pinnedMessageId = obj.strOrNull("pinned_message_id"),
        lastMessageText = obj.strOrNull("last_message_text"),
        lastMessageAt = obj.strOrNull("last_message_at"),
        lastMessageSenderId = obj.strOrNull("last_message_sender_id"),
        unreadCount = obj.int("unread_count"),
        starsBalance = obj.int("stars_balance"),
        welcomeMessage = obj.strOrNull("welcome_message"),
        welcomeEnabled = obj.bool("welcome_enabled"),
        allowComments = obj.bool("allow_comments"),
        signMessages = obj.bool("sign_messages"),
        reactionsEnabled = obj.bool("reactions_enabled", true),
        allowedReactions = obj.strList("allowed_reactions").ifEmpty { listOf("❤️", "👍", "🔥", "👏", "😂", "😮") },
        removedUserIds = obj.strList("removed_user_ids"),
        themeAccent = obj.strOrNull("theme_accent"),
        boostCount = obj.int("boost_count"),
        boostLevel = obj.int("boost_level"),
        gifts = obj.decodeList("gifts"),
        createdAt = obj.str("created_at", TimeUtils.nowIso())
    )

    fun chatToJson(c: SGChat): JsonObject = buildJsonObject {
        put("id", c.id)
        put("type", c.type.name)
        put("title", c.title)
        c.username?.let { put("username", it) } ?: put("username", JsonNull)
        c.description?.let { put("description", it) } ?: put("description", JsonNull)
        c.avatarUrl?.let { put("avatar_url", it) } ?: put("avatar_url", JsonNull)
        put("avatar_gradient", c.avatarGradient)
        put("badge", c.badge.name)
        put("member_ids", c.memberIds.toJsonArray())
        put("admin_ids", c.adminIds.toJsonArray())
        put("admin_permissions", sgJson.encodeToJsonElement(c.adminPermissions))
        put("owner_id", c.ownerId)
        put("is_pinned", c.isPinned)
        put("is_muted", c.isMuted)
        put("is_favorite", c.isFavorite)
        put("is_archived", c.isArchived)
        put("is_private_channel", c.isPrivateChannel)
        c.inviteCode?.let { put("invite_code", it) }
        c.pinnedMessageId?.let { put("pinned_message_id", it) } ?: put("pinned_message_id", JsonNull)
        c.lastMessageText?.let { put("last_message_text", it) }
        c.lastMessageAt?.let { put("last_message_at", it) }
        c.lastMessageSenderId?.let { put("last_message_sender_id", it) }
        put("unread_count", c.unreadCount)
        put("stars_balance", c.starsBalance)
        c.welcomeMessage?.let { put("welcome_message", it) } ?: put("welcome_message", JsonNull)
        put("welcome_enabled", c.welcomeEnabled)
        put("allow_comments", c.allowComments)
        put("sign_messages", c.signMessages)
        put("reactions_enabled", c.reactionsEnabled)
        put("allowed_reactions", c.allowedReactions.toJsonArray())
        put("removed_user_ids", c.removedUserIds.toJsonArray())
        c.themeAccent?.let { put("theme_accent", it) }
        put("boost_count", c.boostCount)
        put("boost_level", c.boostLevel)
        put("gifts", sgJson.encodeToJsonElement(c.gifts))
        put("created_at", c.createdAt)
    }

    fun messageFromJson(obj: JsonObject): SGMessage = SGMessage(
        id = obj.str("id"),
        chatId = obj.str("chat_id"),
        senderId = obj.str("sender_id"),
        senderName = obj.str("sender_name"),
        senderBadge = enumOrDefault(obj.strOrNull("sender_badge"), VerificationBadge.none),
        kind = enumOrDefault(obj.strOrNull("kind"), MessageKind.text),
        text = obj.str("text"),
        mediaUrl = obj.strOrNull("media_url"),
        fileName = obj.strOrNull("file_name"),
        fileSize = obj.longOrNull("file_size"),
        audioTitle = obj.strOrNull("audio_title"),
        audioArtist = obj.strOrNull("audio_artist"),
        latitude = obj.doubleOrNull("latitude"),
        longitude = obj.doubleOrNull("longitude"),
        stickerId = obj.strOrNull("sticker_id"),
        stickerEmoji = obj.strOrNull("sticker_emoji"),
        stickerLabel = obj.strOrNull("sticker_label"),
        stickerPackName = obj.strOrNull("sticker_pack_name"),
        voiceDuration = (obj["voice_duration"] as? JsonPrimitive)?.intOrNull,
        replyToId = obj.strOrNull("reply_to_id"),
        replyToSender = obj.strOrNull("reply_to_sender"),
        replyToText = obj.strOrNull("reply_to_text"),
        forwardedFrom = obj.strOrNull("forwarded_from"),
        inlineButtons = obj.decodeList("inline_buttons"),
        poll = obj.decodeObj("poll"),
        giftCard = obj.decodeObj("gift_card"),
        reactions = obj.decodeList("reactions"),
        readBy = obj.strList("read_by"),
        viewsCount = obj.int("views_count", 1),
        deliveryStatus = obj.str("delivery_status", "read"),
        isEdited = obj.bool("is_edited"),
        isDeleted = obj.bool("is_deleted"),
        createdAt = obj.str("created_at", TimeUtils.nowIso())
    )

    fun messageToJson(m: SGMessage): JsonObject = buildJsonObject {
        put("id", m.id)
        put("chat_id", m.chatId)
        put("sender_id", m.senderId)
        put("sender_name", m.senderName)
        put("sender_badge", m.senderBadge.name)
        put("kind", m.kind.name)
        put("text", m.text)
        m.mediaUrl?.let { put("media_url", it) }
        m.fileName?.let { put("file_name", it) }
        m.fileSize?.let { put("file_size", it) }
        m.audioTitle?.let { put("audio_title", it) }
        m.audioArtist?.let { put("audio_artist", it) }
        m.latitude?.let { put("latitude", it) }
        m.longitude?.let { put("longitude", it) }
        m.stickerId?.let { put("sticker_id", it) }
        m.stickerEmoji?.let { put("sticker_emoji", it) }
        m.stickerLabel?.let { put("sticker_label", it) }
        m.stickerPackName?.let { put("sticker_pack_name", it) }
        m.voiceDuration?.let { put("voice_duration", it) }
        m.replyToId?.let { put("reply_to_id", it) }
        m.replyToSender?.let { put("reply_to_sender", it) }
        m.replyToText?.let { put("reply_to_text", it) }
        m.forwardedFrom?.let { put("forwarded_from", it) }
        put("inline_buttons", sgJson.encodeToJsonElement(m.inlineButtons))
        m.poll?.let { put("poll", sgJson.encodeToJsonElement(it)) }
        m.giftCard?.let { put("gift_card", sgJson.encodeToJsonElement(it)) }
        put("reactions", sgJson.encodeToJsonElement(m.reactions))
        put("read_by", m.readBy.toJsonArray())
        put("views_count", m.viewsCount)
        put("delivery_status", m.deliveryStatus)
        put("is_edited", m.isEdited)
        put("is_deleted", m.isDeleted)
        put("created_at", m.createdAt)
    }

    fun storyFromJson(obj: JsonObject): SGStory = SGStory(
        id = obj.str("id"),
        userId = obj.str("user_id"),
        userName = obj.str("user_name"),
        userBadge = enumOrDefault(obj.strOrNull("user_badge"), VerificationBadge.none),
        avatarUrl = obj.strOrNull("avatar_url"),
        avatarGradient = obj.str("avatar_gradient", "sky"),
        text = obj.str("text"),
        caption = obj.strOrNull("caption"),
        mediaType = obj.str("media_type", "text"),
        bgGradient = obj.str("bg_gradient", "sky"),
        imageUrl = obj.strOrNull("image_url"),
        viewerIds = obj.strList("viewer_ids"),
        reactions = obj.decodeList("reactions"),
        isPinned = obj.bool("is_pinned"),
        isArchived = obj.bool("is_archived"),
        createdAt = obj.str("created_at", TimeUtils.nowIso()),
        expiresAt = obj.str("expires_at", TimeUtils.plusHoursIso(24))
    )

    fun storyToJson(s: SGStory): JsonObject = buildJsonObject {
        put("id", s.id)
        put("user_id", s.userId)
        put("user_name", s.userName)
        put("user_badge", s.userBadge.name)
        s.avatarUrl?.let { put("avatar_url", it) }
        put("avatar_gradient", s.avatarGradient)
        put("text", s.text)
        s.caption?.let { put("caption", it) }
        put("media_type", s.mediaType)
        put("bg_gradient", s.bgGradient)
        s.imageUrl?.let { put("image_url", it) }
        put("viewer_ids", s.viewerIds.toJsonArray())
        put("reactions", sgJson.encodeToJsonElement(s.reactions))
        put("is_pinned", s.isPinned)
        put("is_archived", s.isArchived)
        put("created_at", s.createdAt)
        put("expires_at", s.expiresAt)
    }

    fun folderFromJson(obj: JsonObject): CustomFolder = CustomFolder(
        id = obj.str("id"),
        name = obj.str("name"),
        chatIds = obj.strList("chat_ids"),
        includeTypes = obj.strList("include_types").map { enumOrDefault(it, ChatType.private) },
        onlyUnread = obj.bool("only_unread")
    )

    fun folderToJson(f: CustomFolder, ownerId: String): JsonObject = buildJsonObject {
        put("id", f.id)
        put("owner_id", ownerId)
        put("name", f.name)
        put("chat_ids", f.chatIds.toJsonArray())
        put("include_types", f.includeTypes.map { it.name }.toJsonArray())
        put("only_unread", f.onlyUnread)
    }

    fun stickerFromJson(obj: JsonObject): SGSticker = SGSticker(
        id = obj.str("id"),
        packId = obj.str("pack_id"),
        packName = obj.str("pack_name"),
        emoji = obj.str("emoji"),
        label = obj.str("label"),
        imageUrl = obj.strOrNull("image_url"),
        bgColorHex = obj.str("bg_color_hex", "#007AFF")
    )

    fun stickerToJson(s: SGSticker): JsonObject = buildJsonObject {
        put("id", s.id)
        put("pack_id", s.packId)
        put("pack_name", s.packName)
        put("emoji", s.emoji)
        put("label", s.label)
        s.imageUrl?.let { put("image_url", it) }
        put("bg_color_hex", s.bgColorHex)
    }

    fun reportFromJson(obj: JsonObject): SGReport = SGReport(
        id = obj.str("id"),
        reporterId = obj.str("reporter_id"),
        reporterName = obj.str("reporter_name"),
        targetType = obj.str("target_type"),
        targetId = obj.str("target_id"),
        reason = obj.str("reason"),
        status = obj.str("status", "open"),
        createdAt = obj.str("created_at", TimeUtils.nowIso())
    )

    fun reportToJson(r: SGReport): JsonObject = buildJsonObject {
        put("id", r.id)
        put("reporter_id", r.reporterId)
        put("reporter_name", r.reporterName)
        put("target_type", r.targetType)
        put("target_id", r.targetId)
        put("reason", r.reason)
        put("status", r.status)
        put("created_at", r.createdAt)
    }

    fun giftCatalogFromJson(obj: JsonObject): GiftCatalogItem = GiftCatalogItem(
        id = obj.str("id"),
        iconKey = enumOrDefault(obj.strOrNull("icon_key"), GiftIconKey.crown),
        emoji = obj.str("emoji", "🎁"),
        title = obj.str("title"),
        titleEn = obj.str("title_en"),
        description = obj.str("description"),
        starsCost = obj.int("stars_cost", 50),
        rarity = enumOrDefault(obj.strOrNull("rarity"), GiftRarity.normal),
        accentHex = obj.str("accent_hex", "#F59E0B"),
        serialPrefix = obj.str("serial_prefix", "SG"),
        supplyLabel = obj.strOrNull("supply_label"),
        customImageUrl = obj.strOrNull("custom_image_url"),
        customEmoji = obj.strOrNull("custom_emoji"),
        stockLimit = (obj["stock_limit"] as? JsonPrimitive)?.intOrNull,
        stockSold = obj.int("stock_sold"),
        isCustom = obj.bool("is_custom", true)
    )

    fun giftCatalogToJson(g: GiftCatalogItem): JsonObject = buildJsonObject {
        put("id", g.id)
        put("icon_key", g.iconKey.name)
        put("emoji", g.emoji)
        put("title", g.title)
        put("title_en", g.titleEn)
        put("description", g.description)
        put("stars_cost", g.starsCost)
        put("rarity", g.rarity.name)
        put("accent_hex", g.accentHex)
        put("serial_prefix", g.serialPrefix)
        g.supplyLabel?.let { put("supply_label", it) }
        g.customImageUrl?.let { put("custom_image_url", it) }
        g.customEmoji?.let { put("custom_emoji", it) }
        g.stockLimit?.let { put("stock_limit", it) }
        put("stock_sold", g.stockSold)
        put("is_custom", g.isCustom)
    }

    fun marketFromJson(obj: JsonObject): GiftMarketListing? {
        val gift = obj.decodeObj<UserGift>("gift_data") ?: return null
        return GiftMarketListing(
            id = obj.str("id"),
            gift = gift,
            sellerId = obj.str("seller_id"),
            sellerName = obj.str("seller_name"),
            sellerHandle = obj.str("seller_handle"),
            currency = enumOrDefault(obj.strOrNull("currency"), MarketCurrency.stars),
            priceStars = obj.int("price_stars"),
            priceTon = obj.double("price_ton"),
            createdAt = obj.longOrNull("created_at") ?: System.currentTimeMillis()
        )
    }

    fun marketToJson(m: GiftMarketListing): JsonObject = buildJsonObject {
        put("id", m.id)
        put("gift_data", sgJson.encodeToJsonElement(m.gift))
        put("seller_id", m.sellerId)
        put("seller_name", m.sellerName)
        put("seller_handle", m.sellerHandle)
        put("currency", m.currency.name)
        put("price_stars", m.priceStars)
        put("price_ton", m.priceTon)
        put("created_at", m.createdAt)
    }

    fun tonOrderFromJson(obj: JsonObject): TonPaymentOrder = TonPaymentOrder(
        id = obj.str("id"),
        userId = obj.str("user_id"),
        userName = obj.str("user_name"),
        userHandle = obj.str("user_handle"),
        type = enumOrDefault(obj.strOrNull("type"), TonOrderType.stars),
        packageId = obj.str("package_id"),
        packageLabel = obj.str("package_label"),
        tonAmount = obj.double("ton_amount"),
        starsAmount = (obj["stars_amount"] as? JsonPrimitive)?.intOrNull,
        premiumMonths = (obj["premium_months"] as? JsonPrimitive)?.intOrNull,
        memo = obj.str("memo"),
        txHashOrNote = obj.str("tx_hash_or_note"),
        status = enumOrDefault(obj.strOrNull("status"), TonOrderStatus.pending),
        createdAt = obj.longOrNull("created_at") ?: System.currentTimeMillis(),
        resolvedAt = obj.longOrNull("resolved_at")
    )

    fun tonOrderToJson(o: TonPaymentOrder): JsonObject = buildJsonObject {
        put("id", o.id)
        put("user_id", o.userId)
        put("user_name", o.userName)
        put("user_handle", o.userHandle)
        put("type", o.type.name)
        put("package_id", o.packageId)
        put("package_label", o.packageLabel)
        put("ton_amount", o.tonAmount)
        o.starsAmount?.let { put("stars_amount", it) }
        o.premiumMonths?.let { put("premium_months", it) }
        put("memo", o.memo)
        put("tx_hash_or_note", o.txHashOrNote)
        put("status", o.status.name)
        put("created_at", o.createdAt)
        o.resolvedAt?.let { put("resolved_at", it) }
    }

    fun supportFromJson(obj: JsonObject): SupportInboxItem = SupportInboxItem(
        id = obj.str("id"),
        userId = obj.str("user_id"),
        userName = obj.str("user_name"),
        userUsername = obj.str("user_username"),
        chatId = obj.str("chat_id"),
        text = obj.str("text"),
        fromOwner = obj.bool("from_owner"),
        createdAt = obj.str("created_at", TimeUtils.nowIso())
    )

    fun supportToJson(s: SupportInboxItem): JsonObject = buildJsonObject {
        put("id", s.id)
        put("user_id", s.userId)
        put("user_name", s.userName)
        put("user_username", s.userUsername)
        put("chat_id", s.chatId)
        put("text", s.text)
        put("from_owner", s.fromOwner)
        put("created_at", s.createdAt)
    }

    fun channelLogFromJson(obj: JsonObject): ChannelRecentAction = ChannelRecentAction(
        id = obj.str("id"),
        chatId = obj.str("chat_id"),
        actorId = obj.str("actor_id"),
        actorName = obj.str("actor_name"),
        action = obj.str("action"),
        summary = obj.str("summary"),
        createdAt = obj.str("created_at", TimeUtils.nowIso())
    )

    fun channelLogToJson(l: ChannelRecentAction): JsonObject = buildJsonObject {
        put("id", l.id)
        put("chat_id", l.chatId)
        put("actor_id", l.actorId)
        put("actor_name", l.actorName)
        put("action", l.action)
        put("summary", l.summary)
        put("created_at", l.createdAt)
    }

    fun settingsFromJson(obj: JsonObject): SGAppSettings = SGAppSettings(
        allowRegistration = obj.bool("allow_registration", true),
        welcomeNotice = obj.str("welcome_notice", "أهلاً بك في سومرگرام — تواصل فوري بتصميم زجاجي فاخر."),
        appName = obj.str("app_name", "سومرگرام"),
        maintenanceMode = obj.bool("maintenance_mode"),
        tonWallet = obj.str("ton_wallet", CatalogData.DEFAULT_TON_WALLET)
    )

    fun encodeInlineButtons(list: List<InlineBotButton>): JsonElement = sgJson.encodeToJsonElement(list)
    fun encodeReactions(list: List<MessageReaction>): JsonElement = sgJson.encodeToJsonElement(list)
    fun encodePoll(poll: PollData): JsonElement = sgJson.encodeToJsonElement(poll)
    fun encodeGifts(list: List<UserGift>): JsonElement = sgJson.encodeToJsonElement(list)
}
