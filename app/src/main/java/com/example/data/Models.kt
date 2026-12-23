package com.example.data

import kotlinx.serialization.Serializable

@Serializable
enum class VerificationBadge { none, blue, gold, developer }

@Serializable
enum class UserRole { user, moderator, developer }

@Serializable
enum class GiftIconKey {
    iraq_flag, palm, ziggurat, dallah, cigarette,
    teddy, rose, heart, butterfly, strawberry,
    lips, headphones, trophy, rocket, diamond, crown, cake
}

@Serializable
enum class GiftRarity { normal, rare, upgraded, royal }

@Serializable
data class UserGift(
    val id: String,
    val giftId: String? = null,
    val iconKey: GiftIconKey? = null,
    val emoji: String = "🎁",
    val title: String,
    val starsCost: Int,
    val rarity: GiftRarity = GiftRarity.normal,
    val serialNumber: String? = null,
    val pattern: String? = null,
    val backdropGradient: String? = null,
    val fromUserId: String? = null,
    val fromUserName: String,
    val note: String? = null,
    val showOnProfile: Boolean = true,
    val isWorn: Boolean = false,
    val customImageUrl: String? = null,
    val customEmoji: String? = null,
    val createdAt: String
)

@Serializable
data class AudioTrack(
    val id: String,
    val url: String,
    val title: String,
    val artist: String,
    val duration: Int = 0,
    val isVoice: Boolean = false
)

@Serializable
data class BotCommand(
    val command: String,
    val description: String,
    val replyText: String? = null
)

@Serializable
data class BotAutoReply(
    val id: String,
    val keyword: String,
    val reply: String
)

@Serializable
data class InlineBotButton(
    val label: String,
    val action: String
)

@Serializable
data class PollOption(
    val id: String,
    val label: String,
    val voterIds: List<String> = emptyList()
)

@Serializable
data class PollData(
    val id: String,
    val question: String,
    val options: List<PollOption> = emptyList()
)

@Serializable
data class ChannelAdminPermissions(
    val canChangeInfo: Boolean = false,
    val canPost: Boolean = true,
    val canEditMessages: Boolean = true,
    val canDelete: Boolean = true,
    val canInviteUsers: Boolean = true,
    val canAddAdmins: Boolean = false
)

@Serializable
data class ChannelRecentAction(
    val id: String,
    val chatId: String,
    val actorId: String,
    val actorName: String,
    val action: String, // join, leave, post, delete, admin, edit
    val summary: String,
    val createdAt: String
)

@Serializable
data class SGUser(
    val id: String,
    val name: String,
    val username: String,
    val bio: String = "",
    val birthday: String? = null,
    val avatarUrl: String? = null,
    val avatarGradient: String = "sky",
    val badge: VerificationBadge = VerificationBadge.none,
    val role: UserRole = UserRole.user,
    val isBanned: Boolean = false,
    val isOnline: Boolean = true,
    val lastSeen: String,
    val createdAt: String,
    val isBot: Boolean = false,
    val botKind: String? = null, // maker, contact, channel, autoreply, poll, custom
    val botOwnerId: String? = null,
    val botDescription: String? = null,
    val botDisabled: Boolean = false,
    val botCommands: List<BotCommand> = emptyList(),
    val botButtons: List<InlineBotButton> = emptyList(),
    val botAutoReplies: List<BotAutoReply> = emptyList(),
    val profileMusic: AudioTrack? = null,
    val starsBalance: Int = 0,
    val gifts: List<UserGift> = emptyList(),
    val isPremium: Boolean = false,
    val wearableGiftIconKey: GiftIconKey? = null,
    val wearableGiftTitle: String? = null,
    val profileHeaderAccent: String? = null
)

@Serializable
enum class ChatType { private, group, channel, saved }

@Serializable
data class SGChat(
    val id: String,
    val type: ChatType,
    val title: String,
    val username: String? = null,
    val description: String? = null,
    val avatarUrl: String? = null,
    val avatarGradient: String = "sky",
    val badge: VerificationBadge = VerificationBadge.none,
    val memberIds: List<String> = emptyList(),
    val adminIds: List<String> = emptyList(),
    val adminPermissions: Map<String, ChannelAdminPermissions> = emptyMap(),
    val ownerId: String = "system",
    val isPinned: Boolean = false,
    val isMuted: Boolean = false,
    val isFavorite: Boolean = false,
    val isArchived: Boolean = false,
    val isPrivateChannel: Boolean = false,
    val inviteCode: String? = null,
    val pinnedMessageId: String? = null,
    val lastMessageText: String? = null,
    val lastMessageAt: String? = null,
    val lastMessageSenderId: String? = null,
    val unreadCount: Int = 0,
    val starsBalance: Int = 0,
    val welcomeMessage: String? = null,
    val welcomeEnabled: Boolean = false,
    val allowComments: Boolean = false,
    val signMessages: Boolean = false,
    val reactionsEnabled: Boolean = true,
    val allowedReactions: List<String> = listOf("❤️", "👍", "🔥", "👏", "😂", "😮"),
    val removedUserIds: List<String> = emptyList(),
    val themeAccent: String? = null,
    val boostCount: Int = 0,
    val boostLevel: Int = 0,
    val gifts: List<UserGift> = emptyList(),
    val createdAt: String
)

@Serializable
enum class MessageKind { text, sticker, image, video, voice, audio, file, location, system }

@Serializable
data class MessageReaction(
    val emoji: String,
    val userIds: List<String> = emptyList()
)

@Serializable
data class GiftCardData(
    val giftId: String? = null,
    val iconKey: GiftIconKey? = null,
    val title: String,
    val starsCost: Int,
    val rarity: GiftRarity = GiftRarity.normal,
    val serialNumber: String? = null,
    val customEmoji: String? = null,
    val kind: String = "gift", // gift, stars, boost
    val note: String? = null
)

@Serializable
data class SGMessage(
    val id: String,
    val chatId: String,
    val senderId: String,
    val senderName: String,
    val senderBadge: VerificationBadge = VerificationBadge.none,
    val kind: MessageKind = MessageKind.text,
    val text: String = "",
    val mediaUrl: String? = null,
    val fileName: String? = null,
    val fileSize: Long? = null,
    val audioTitle: String? = null,
    val audioArtist: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val stickerId: String? = null,
    val stickerEmoji: String? = null,
    val stickerLabel: String? = null,
    val stickerPackName: String? = null,
    val voiceDuration: Int? = null,
    val replyToId: String? = null,
    val replyToSender: String? = null,
    val replyToText: String? = null,
    val forwardedFrom: String? = null,
    val inlineButtons: List<InlineBotButton> = emptyList(),
    val poll: PollData? = null,
    val giftCard: GiftCardData? = null,
    val reactions: List<MessageReaction> = emptyList(),
    val readBy: List<String> = emptyList(),
    val viewsCount: Int = 1,
    val deliveryStatus: String = "read", // sending, sent, read
    val isEdited: Boolean = false,
    val isDeleted: Boolean = false,
    val createdAt: String
)

@Serializable
data class SGSticker(
    val id: String,
    val packId: String,
    val packName: String,
    val emoji: String,
    val label: String,
    val imageUrl: String? = null,
    val bgColorHex: String = "#007AFF"
)

@Serializable
data class SGStory(
    val id: String,
    val userId: String,
    val userName: String,
    val userBadge: VerificationBadge = VerificationBadge.none,
    val avatarUrl: String? = null,
    val avatarGradient: String = "sky",
    val text: String = "",
    val caption: String? = null,
    val mediaType: String = "text", // text, image
    val bgGradient: String = "sky",
    val imageUrl: String? = null,
    val viewerIds: List<String> = emptyList(),
    val reactions: List<MessageReaction> = emptyList(),
    val isPinned: Boolean = false,
    val isArchived: Boolean = false,
    val createdAt: String,
    val expiresAt: String
)

@Serializable
data class SGReport(
    val id: String,
    val reporterId: String,
    val reporterName: String,
    val targetType: String,
    val targetId: String,
    val reason: String,
    val status: String = "open", // open, resolved
    val createdAt: String
)

@Serializable
data class SGAppSettings(
    val allowRegistration: Boolean = true,
    val welcomeNotice: String = "أهلاً بك في سومرگرام — تواصل فوري بتصميم زجاجي فاخر.",
    val appName: String = "سومرگرام",
    val maintenanceMode: Boolean = false,
    val tonWallet: String = "UQAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAJKZ"
)

@Serializable
data class CustomFolder(
    val id: String,
    val name: String,
    val chatIds: List<String> = emptyList(),
    val includeTypes: List<ChatType> = emptyList(),
    val onlyUnread: Boolean = false
)

@Serializable
enum class PrivacyAudience { everyone, contacts, nobody, selected }

@Serializable
data class PrivacySettings(
    val hideLastSeen: Boolean = false,
    val hideReadReceipts: Boolean = false,
    val passcodeHash: String? = null,
    val blockedUserIds: List<String> = emptyList(),
    val lastSeenAudience: PrivacyAudience = PrivacyAudience.everyone,
    val photoAudience: PrivacyAudience = PrivacyAudience.everyone,
    val forwardsAudience: PrivacyAudience = PrivacyAudience.everyone,
    val callsAudience: PrivacyAudience = PrivacyAudience.everyone,
    val groupInvitesAudience: PrivacyAudience = PrivacyAudience.everyone,
    val messagesAudience: PrivacyAudience = PrivacyAudience.everyone
)

@Serializable
data class NotificationSettings(
    val soundEnabled: Boolean = true,
    val previewEnabled: Boolean = true,
    val vibrateEnabled: Boolean = true
)

@Serializable
enum class AppLanguage { ar, en }

@Serializable
enum class BubbleStyle { ios, rounded, classic }

@Serializable
enum class WallpaperStyle { sumer, aurora, minimal, midnight }

@Serializable
enum class MainTab { chats, contacts, settings, profile }

@Serializable
enum class AppThemeId {
    sumer_dark,
    babylon_gold,
    midnight_blue,
    emerald_night,
    royal_purple,
    amoled_black,
    sumer_light
}

data class AppThemeOption(
    val id: AppThemeId,
    val nameAr: String,
    val nameEn: String,
    val isDark: Boolean,
    val headerHex: Long,
    val bgHex: Long,
    val surfaceHex: Long,
    val accentHex: Long,
    val bubbleInHex: Long,
    val bubbleOutHex: Long,
    val bubbleOutTextHex: Long
)

val APP_THEMES: List<AppThemeOption> = listOf(
    AppThemeOption(
        id = AppThemeId.sumer_dark,
        nameAr = "سومر الليلي",
        nameEn = "Sumer Dark",
        isDark = true,
        headerHex = 0xFF0A0A0C,
        bgHex = 0xFF000000,
        surfaceHex = 0xFF1C1C1E,
        accentHex = 0xFF0A84FF,
        bubbleInHex = 0xFF1C1C1E,
        bubbleOutHex = 0xFF0A84FF,
        bubbleOutTextHex = 0xFFFFFFFF
    ),
    AppThemeOption(
        id = AppThemeId.babylon_gold,
        nameAr = "بابل الذهبي",
        nameEn = "Babylon Gold",
        isDark = true,
        headerHex = 0xFF120F08,
        bgHex = 0xFF000000,
        surfaceHex = 0xFF1C1912,
        accentHex = 0xFFF59E0B,
        bubbleInHex = 0xFF1F1B14,
        bubbleOutHex = 0xFF9C6D14,
        bubbleOutTextHex = 0xFFFFFBEB
    ),
    AppThemeOption(
        id = AppThemeId.midnight_blue,
        nameAr = "دجلة الأزرق",
        nameEn = "Tigris Deep",
        isDark = true,
        headerHex = 0xFF080E16,
        bgHex = 0xFF000000,
        surfaceHex = 0xFF111C2A,
        accentHex = 0xFF38BDF8,
        bubbleInHex = 0xFF132030,
        bubbleOutHex = 0xFF1A5A8C,
        bubbleOutTextHex = 0xFFF8FAFC
    ),
    AppThemeOption(
        id = AppThemeId.emerald_night,
        nameAr = "أور الزمردي",
        nameEn = "Ur Emerald",
        isDark = true,
        headerHex = 0xFF09120F,
        bgHex = 0xFF000000,
        surfaceHex = 0xFF12211C,
        accentHex = 0xFF30D158,
        bubbleInHex = 0xFF14241F,
        bubbleOutHex = 0xFF186B3B,
        bubbleOutTextHex = 0xFFF0FDF4
    ),
    AppThemeOption(
        id = AppThemeId.royal_purple,
        nameAr = "بنفسجي ملكي",
        nameEn = "Royal Violet",
        isDark = true,
        headerHex = 0xFF100B18,
        bgHex = 0xFF000000,
        surfaceHex = 0xFF1B1528,
        accentHex = 0xFFBF5AF2,
        bubbleInHex = 0xFF1F182D,
        bubbleOutHex = 0xFF6B2FA0,
        bubbleOutTextHex = 0xFFFAF5FF
    ),
    AppThemeOption(
        id = AppThemeId.amoled_black,
        nameAr = "أسود أموليد",
        nameEn = "AMOLED Black",
        isDark = true,
        headerHex = 0xFF000000,
        bgHex = 0xFF000000,
        surfaceHex = 0xFF141416,
        accentHex = 0xFF0A84FF,
        bubbleInHex = 0xFF1C1C1E,
        bubbleOutHex = 0xFF0A66C2,
        bubbleOutTextHex = 0xFFFFFFFF
    ),
    AppThemeOption(
        id = AppThemeId.sumer_light,
        nameAr = "الوضع النهاري",
        nameEn = "iOS Light",
        isDark = false,
        headerHex = 0xFFF2F2F7,
        bgHex = 0xFFF2F2F7,
        surfaceHex = 0xFFFFFFFF,
        accentHex = 0xFF007AFF,
        bubbleInHex = 0xFFFFFFFF,
        bubbleOutHex = 0xFF007AFF,
        bubbleOutTextHex = 0xFFFFFFFF
    )
)

@Serializable
data class GiftCatalogItem(
    val id: String,
    val iconKey: GiftIconKey = GiftIconKey.crown,
    val emoji: String = "🎁",
    val title: String,
    val titleEn: String,
    val description: String = "",
    val starsCost: Int,
    val rarity: GiftRarity = GiftRarity.normal,
    val accentHex: String = "#F59E0B",
    val serialPrefix: String = "SG",
    val supplyLabel: String? = null,
    val customImageUrl: String? = null,
    val customEmoji: String? = null,
    val stockLimit: Int? = null,
    val stockSold: Int = 0,
    val isCustom: Boolean = false
)

@Serializable
enum class MarketCurrency { stars, ton }

@Serializable
data class GiftMarketListing(
    val id: String,
    val gift: UserGift,
    val sellerId: String,
    val sellerName: String,
    val sellerHandle: String,
    val currency: MarketCurrency = MarketCurrency.stars,
    val priceStars: Int = 0,
    val priceTon: Double = 0.0,
    val createdAt: Long
)

@Serializable
enum class TonOrderType { stars, premium }

@Serializable
enum class TonOrderStatus { pending, approved, rejected }

@Serializable
data class TonPaymentOrder(
    val id: String,
    val userId: String,
    val userName: String,
    val userHandle: String,
    val type: TonOrderType,
    val packageId: String,
    val packageLabel: String,
    val tonAmount: Double,
    val starsAmount: Int? = null,
    val premiumMonths: Int? = null,
    val memo: String,
    val txHashOrNote: String,
    val status: TonOrderStatus = TonOrderStatus.pending,
    val createdAt: Long,
    val resolvedAt: Long? = null
)

@Serializable
data class SupportInboxItem(
    val id: String,
    val userId: String,
    val userName: String,
    val userUsername: String,
    val chatId: String,
    val text: String,
    val fromOwner: Boolean = false,
    val createdAt: String
)

@Serializable
data class SavedAccountEntry(
    val id: String,
    val name: String,
    val username: String,
    val avatarUrl: String? = null,
    val avatarGradient: String = "sky"
)

@Serializable
data class BotMakerSession(
    val step: String = "idle", // idle, await_name, await_username
    val kind: String? = null,
    val draftName: String? = null
)

@Serializable
data class PersistedSumerGramState(
    val currentUserId: String? = null,
    val users: List<SGUser> = emptyList(),
    val chats: List<SGChat> = emptyList(),
    val messages: Map<String, List<SGMessage>> = emptyMap(),
    val stickers: List<SGSticker> = emptyList(),
    val stories: List<SGStory> = emptyList(),
    val reports: List<SGReport> = emptyList(),
    val customGifts: List<GiftCatalogItem> = emptyList(),
    val marketListings: List<GiftMarketListing> = emptyList(),
    val tonOrders: List<TonPaymentOrder> = emptyList(),
    val supportInbox: List<SupportInboxItem> = emptyList(),
    val channelLogs: Map<String, List<ChannelRecentAction>> = emptyMap(),
    val botSessions: Map<String, BotMakerSession> = emptyMap(),
    val folders: List<CustomFolder> = emptyList(),
    val contactAliases: Map<String, Map<String, String>> = emptyMap(),
    val recentStickerIds: List<String> = emptyList(),
    val savedAccountIds: List<String> = emptyList(),
    val settings: SGAppSettings = SGAppSettings(),
    val privacy: PrivacySettings = PrivacySettings(),
    val notifications: NotificationSettings = NotificationSettings(),
    val themeId: AppThemeId = AppThemeId.sumer_dark,
    val wallpaperStyle: WallpaperStyle = WallpaperStyle.sumer,
    val customWallpaperPath: String? = null,
    val language: AppLanguage = AppLanguage.ar,
    val fontSizeSp: Float = 15f,
    val bubbleStyle: BubbleStyle = BubbleStyle.ios
)
