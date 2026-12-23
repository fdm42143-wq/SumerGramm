package com.example.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

object TimeUtils {
    private val isoFormat: SimpleDateFormat
        get() = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }

    fun nowIso(): String = isoFormat.format(Date())

    fun plusHoursIso(hours: Long): String =
        isoFormat.format(Date(System.currentTimeMillis() + hours * 3_600_000L))

    fun formatTime12h(iso: String?): String {
        val date = parseIso(iso) ?: return ""
        return SimpleDateFormat("h:mm a", Locale.US).format(date)
    }

    fun formatShortDate(iso: String?): String {
        val date = parseIso(iso) ?: return ""
        val now = Date()
        val sameDay = SimpleDateFormat("yyyyMMdd", Locale.US).format(date) ==
            SimpleDateFormat("yyyyMMdd", Locale.US).format(now)
        return if (sameDay) {
            formatTime12h(iso)
        } else {
            SimpleDateFormat("d MMM", Locale("ar")).format(date)
        }
    }

    fun formatDateSeparator(iso: String?): String {
        val date = parseIso(iso) ?: return ""
        val now = Date()
        val fmt = SimpleDateFormat("yyyyMMdd", Locale.US)
        return if (fmt.format(date) == fmt.format(now)) {
            "اليوم"
        } else {
            SimpleDateFormat("d MMMM yyyy", Locale("ar")).format(date)
        }
    }

    fun formatLastSeenArabic(lastSeenIso: String?, isOnline: Boolean, hideLastSeen: Boolean): String {
        if (hideLastSeen) return "آخر ظهور قريباً"
        if (isOnline) return "متصل الآن"
        val date = parseIso(lastSeenIso) ?: return "آخر ظهور قريباً"
        val diffMin = ((System.currentTimeMillis() - date.time) / 60_000L).coerceAtLeast(0L)
        return when {
            diffMin < 2 -> "متصل الآن"
            diffMin < 60 -> "آخر ظهور منذ $diffMin د"
            diffMin < 1440 -> "آخر ظهور اليوم ${formatTime12h(lastSeenIso)}"
            else -> "آخر ظهور ${SimpleDateFormat("d MMM", Locale("ar")).format(date)}"
        }
    }

    fun formatRelativeArabic(iso: String?): String {
        val date = parseIso(iso) ?: return ""
        val diffSec = ((System.currentTimeMillis() - date.time) / 1000L).coerceAtLeast(0L)
        val diffMin = diffSec / 60L
        val diffHr = diffMin / 60L
        val diffDay = diffHr / 24L
        return when {
            diffMin < 1 -> "الآن"
            diffMin == 1L -> "منذ دقيقة"
            diffMin == 2L -> "منذ دقيقتين"
            diffMin < 11 -> "منذ $diffMin دقائق"
            diffMin < 60 -> "منذ $diffMin دقيقة"
            diffHr == 1L -> "منذ ساعة"
            diffHr == 2L -> "منذ ساعتين"
            diffHr < 11 -> "منذ $diffHr ساعات"
            diffHr < 24 -> "منذ $diffHr ساعة"
            diffDay == 1L -> "أمس"
            diffDay == 2L -> "منذ يومين"
            else -> "منذ $diffDay أيام"
        }
    }

    fun parseIso(iso: String?): Date? {
        if (iso.isNullOrBlank()) return null
        return try {
            isoFormat.parse(iso)
        } catch (_: Exception) {
            try {
                SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }.parse(iso)
            } catch (_: Exception) {
                null
            }
        }
    }

    fun formatDuration(seconds: Int?): String {
        val s = (seconds ?: 0).coerceAtLeast(0)
        return "${s / 60}:${(s % 60).toString().padStart(2, '0')}"
    }
}

object BotEngines {
    const val BOTMAKER_ID = "bot-maker"
    const val SUPPORT_BOT_ID = "bot-sumer-support"
    const val GIFTS_BOT_ID = "bot-sumer-gifts"
    const val OFFICIAL_CHANNEL_ID = "channel-sumergram"

    val BOT_KIND_LABELS = mapOf(
        "maker" to "صانع البوتات",
        "contact" to "بوت تواصل",
        "channel" to "بوت إدارة ونشر قنوات",
        "autoreply" to "بوت ردود تلقائية",
        "poll" to "بوت استطلاعات وتصويت",
        "custom" to "بوت عام"
    )

    val BOTMAKER_MAIN_BUTTONS = listOf(
        InlineBotButton("إنشاء بوت تواصل", "new_contact"),
        InlineBotButton("بوت إدارة ونشر في القنوات", "new_channel"),
        InlineBotButton("بوت ردود تلقائية ذكية", "new_autoreply"),
        InlineBotButton("بوت استطلاعات وتصويت", "new_poll"),
        InlineBotButton("بوتاتي وإعداداتها", "my_bots")
    )

    fun createBotMakerUser(): SGUser = SGUser(
        id = BOTMAKER_ID,
        name = "صانع البوتات",
        username = "botmaker",
        bio = "الأداة الرسمية لإنشاء وإدارة بوتات سومرگرام: تواصل، إدارة قنوات، ردود تلقائية، واستطلاعات.",
        botDescription = "أرسل /start لإنشاء بوت جديد أو تعديل إعدادات بوتاتك الحالية.",
        avatarUrl = "res://img_botmaker_avatar",
        avatarGradient = "indigo",
        badge = VerificationBadge.blue,
        role = UserRole.user,
        isOnline = true,
        lastSeen = TimeUtils.nowIso(),
        createdAt = "2025-01-01T00:00:00.000Z",
        isBot = true,
        botKind = "maker"
    )

    fun createSupportBotUser(): SGUser = SGUser(
        id = SUPPORT_BOT_ID,
        name = "دعم سومرگرام",
        username = "SumerSupport",
        bio = "البوت الرسمي لدعم سومرگرام — أرسل سؤالك وسنجيبك فوراً أو عبر فريق الدعم.",
        avatarUrl = "res://img_sumergram_icon",
        avatarGradient = "sky",
        badge = VerificationBadge.blue,
        role = UserRole.moderator,
        isOnline = true,
        lastSeen = TimeUtils.nowIso(),
        createdAt = "2025-01-01T00:00:00.000Z",
        isBot = true,
        botKind = "contact",
        botDescription = "بوت الدعم الرسمي لتطبيق سومرگرام"
    )

    fun createGiftsBotUser(): SGUser = SGUser(
        id = GIFTS_BOT_ID,
        name = "بوت هدايا سومرگرام",
        username = "SumerGiftsBot",
        bio = "البوت الرسمي لإصدارات هدايا سومرگرام، متابعة المخزون المحدود، وتنبيهات المقتنيات الرقمية.",
        avatarUrl = "res://img_mascot_hi",
        avatarGradient = "amber",
        badge = VerificationBadge.gold,
        role = UserRole.user,
        isOnline = true,
        isPremium = true,
        lastSeen = TimeUtils.nowIso(),
        createdAt = "2025-01-01T00:00:00.000Z",
        isBot = true,
        botKind = "custom",
        botDescription = "إدارة واستعراض هدايا سومرگرام النادرة والمطوّرة والمخزون الحصري.",
        botCommands = listOf(
            BotCommand("start", "بدء الاستخدام واستعراض القائمة الرئيسية"),
            BotCommand("gifts", "عرض كتالوج الهدايا المتوفرة"),
            BotCommand("stock", "متابعة الهدايا ذات الكمية المحدودة"),
            BotCommand("wallet", "معرفة رصيدك الخاص من النجوم"),
            BotCommand("newgift", "فتح مدير الهدايا (للمالك فقط)")
        )
    )

    data class BotMakerResponse(
        val text: String,
        val inlineButtons: List<InlineBotButton> = emptyList(),
        val nextSession: BotMakerSession,
        val createdBot: SGUser? = null,
        val openSettingsBotId: String? = null
    )

    private val DEFAULT_GRADIENTS = mapOf(
        "contact" to "emerald",
        "channel" to "sky",
        "autoreply" to "amber",
        "poll" to "fuchsia"
    )

    private val DEFAULT_BIOS = mapOf(
        "contact" to "بوت تواصل — أرسل رسالتك وستصل مباشرة إلى صاحب البوت.",
        "channel" to "بوت إدارة ونشر في القنوات مع أزرار تفاعلية.",
        "autoreply" to "بوت ردود تلقائية ذكية على الكلمات المفتاحية والأوامر.",
        "poll" to "بوت استطلاعات وتصويت تفاعلي للقنوات والمجموعات."
    )

    fun processBotMakerInput(
        input: String,
        action: String?,
        session: BotMakerSession,
        ownerId: String,
        existingUsernames: List<String>,
        ownerBots: List<SGUser>
    ): BotMakerResponse {
        val trimmed = input.trim()
        val cmd = (action ?: trimmed).lowercase()

        if (cmd.startsWith("manage_bot:")) {
            val botId = cmd.removePrefix("manage_bot:")
            val target = ownerBots.find { it.id == botId }
            if (target != null) {
                return BotMakerResponse(
                    text = "فتح إعدادات البوت «${target.name}» (@${target.username}).",
                    inlineButtons = BOTMAKER_MAIN_BUTTONS,
                    nextSession = BotMakerSession("idle"),
                    openSettingsBotId = botId
                )
            }
        }

        if (cmd in listOf("/start", "start", "/cancel", "إلغاء")) {
            return BotMakerResponse(
                text = "أهلاً بك في صانع البوتات الرسمي لسومرگرام.\nاختر نوع البوت الذي تريد إنشاءه أو افتح إعدادات بوتاتك:",
                inlineButtons = BOTMAKER_MAIN_BUTTONS,
                nextSession = BotMakerSession("idle")
            )
        }

        if (cmd in listOf("my_bots", "/mybots") || trimmed in listOf("بوتاتي", "بوتاتي وإعداداتها")) {
            if (ownerBots.isEmpty()) {
                return BotMakerResponse(
                    text = "ليس لديك أي بوتات بعد.\nاختر نوع البوت من القائمة أدناه لإنشاء أول بوت:",
                    inlineButtons = BOTMAKER_MAIN_BUTTONS,
                    nextSession = BotMakerSession("idle")
                )
            }
            val lines = ownerBots.mapIndexed { i, b ->
                val status = if (b.botDisabled) " [متوقف]" else ""
                "${i + 1}. ${b.name} (@${b.username}) — ${BOT_KIND_LABELS[b.botKind ?: "custom"]}$status"
            }.joinToString("\n")
            val btns = ownerBots.map {
                InlineBotButton("إعدادات: ${it.name} (@${it.username})", "manage_bot:${it.id}")
            } + InlineBotButton("العودة للقائمة الرئيسية", "/start")
            return BotMakerResponse(
                text = "بوتاتك (${ownerBots.size}):\n\n$lines\n\nاضغط على أي بوت لفتح لوحة إعداداته الكاملة:",
                inlineButtons = btns,
                nextSession = BotMakerSession("idle")
            )
        }

        fun startCreation(kind: String, desc: String) = BotMakerResponse(
            text = "$desc\n\nأرسل الآن الاسم الذي تريده للبوت:",
            nextSession = BotMakerSession(step = "await_name", kind = kind)
        )

        if (cmd == "new_contact" || trimmed == "إنشاء بوت تواصل") {
            return startCreation("contact", "إنشاء بوت تواصل: يستقبل رسائل المستخدمين ويرسلها لك فوراً.")
        }
        if (cmd == "new_channel" || trimmed == "بوت إدارة ونشر في القنوات") {
            return startCreation("channel", "إنشاء بوت إدارة ونشر في القنوات: ينشر منشورات وأزراراً تفاعلية مباشرة في قنواتك.")
        }
        if (cmd == "new_autoreply" || trimmed == "بوت ردود تلقائية ذكية") {
            return startCreation("autoreply", "إنشاء بوت ردود تلقائية ذكية: يرد تلقائياً على الكلمات المفتاحية والأوامر.")
        }
        if (cmd == "new_poll" || trimmed == "بوت استطلاعات وتصويت") {
            return startCreation("poll", "إنشاء بوت استطلاعات وتصويت: ينشئ تصويتات حية في المحادثات والقنوات.")
        }

        if (session.step == "await_name") {
            if (trimmed.length < 2) {
                return BotMakerResponse(
                    text = "الاسم قصير جداً. أرسل اسماً واضحاً للبوت (حرفان على الأقل):",
                    nextSession = session
                )
            }
            return BotMakerResponse(
                text = "تم اختيار الاسم: $trimmed\n\nالآن أرسل يوزر البوت باللغة الإنجليزية (يجب أن ينتهي بـ bot، مثال: my_helper_bot):",
                nextSession = BotMakerSession("await_username", session.kind ?: "contact", trimmed)
            )
        }

        if (session.step == "await_username") {
            val clean = trimmed.trimStart('@').lowercase()
            val rx = Regex("^[a-z][a-z0-9_]{2,28}bot$")
            if (!rx.matches(clean)) {
                return BotMakerResponse(
                    text = "اليوزر غير صالح.\nيجب أن يبدأ بحرف إنجليزي، ويحتوي على أحرف وأرقام و (_) فقط، وينتهي بـ bot (مثال: sumer_help_bot).",
                    nextSession = session
                )
            }
            if (existingUsernames.any { it.equals(clean, ignoreCase = true) }) {
                return BotMakerResponse(
                    text = "اليوزر @$clean مستخدم بالفعل.\nاختر يوزراً آخر ينتهي بـ bot:",
                    nextSession = session
                )
            }
            val kind = session.kind ?: "contact"
            val name = session.draftName ?: clean
            val now = TimeUtils.nowIso()
            val createdBot = SGUser(
                id = "bot-${System.currentTimeMillis()}-${UUID.randomUUID().toString().take(4)}",
                name = name,
                username = clean,
                bio = DEFAULT_BIOS[kind] ?: "",
                botDescription = DEFAULT_BIOS[kind] ?: "",
                avatarGradient = DEFAULT_GRADIENTS[kind] ?: "sky",
                badge = VerificationBadge.none,
                role = UserRole.user,
                isOnline = true,
                lastSeen = now,
                createdAt = now,
                isBot = true,
                botKind = kind,
                botOwnerId = ownerId,
                botCommands = listOf(BotCommand("start", "بدء المحادثة مع البوت", "أهلاً بك في $name!")),
                botAutoReplies = if (kind == "autoreply") {
                    listOf(BotAutoReply("ar-1", "مرحبا", "أهلاً بك! معك $name."))
                } else emptyList()
            )
            return BotMakerResponse(
                text = "تم إنشاء «$name» بنجاح!\nالنوع: ${BOT_KIND_LABELS[kind]}\nاليوزر: @$clean",
                inlineButtons = listOf(InlineBotButton("إعدادات: $name", "manage_bot:${createdBot.id}")) + BOTMAKER_MAIN_BUTTONS,
                nextSession = BotMakerSession("idle"),
                createdBot = createdBot
            )
        }

        return BotMakerResponse(
            text = "اختر من الأزرار أدناه أو أرسل /start لإدارة بوتاتك:",
            inlineButtons = BOTMAKER_MAIN_BUTTONS,
            nextSession = BotMakerSession("idle")
        )
    }

    fun getSupportAutoReply(input: String, isEn: Boolean = false): String {
        val q = input.trim().lowercase()
        return when {
            q in listOf("/start", "مرحبا", "هلو", "السلام عليكم", "hi", "hello") ->
                if (isEn) "Welcome to SumerGram Support! Ask about verification, Premium, Stars, gifts, or privacy."
                else "أهلاً بك في دعم سومرگرام الرسمي. يمكنك السؤال عن التوثيق، سومرگرام المُميز، النجوم، الهدايا، أو الخصوصية — كما يراجع فريق الدعم رسالتك مباشرة."
            q.contains("توثيق") || q.contains("شارة") || q.contains("verif") || q.contains("badge") ->
                if (isEn) "Verification badges (blue & gold) are granted exclusively by the SumerGram developer team."
                else "تُمنح شارات التوثيق (الزرقاء والذهبية) حصرياً من فريق مطور سومرگرام للحسابات والقنوات الرسمية والنشطة."
            q.contains("مميز") || q.contains("مُميز") || q.contains("premium") ->
                if (isEn) "SumerGram Premium unlocks unlimited daily stories, 5+ multi-accounts, DM privacy control, and wearable gift status."
                else "سومرگرام المُميز يمنحك قصصاً يومية غير محدودة، تبديل حتى 5 حسابات، التحكم بمن يمكنه مراسلتك، وارتداء أي هدية كشارة بجانب اسمك."
            q.contains("نجوم") || q.contains("نجمة") || q.contains("stars") || q.contains("رصيد") ->
                if (isEn) "Your Star balance is private inside Settings -> SumerGram Stars."
                else "رصيد نجومك خاص بك 100% ولا يظهر للآخرين، ويمكنك مشاهدته فقط داخل الإعدادات ← نجوم سومرگرام."
            q.contains("هدايا") || q.contains("هدية") || q.contains("gift") ->
                if (isEn) "Open any profile or channel and tap Gift to send classic or rare Iraqi collectibles."
                else "افتح ملف أي صديق أو قناة واضغط على زر «هدية» لإرسال هدايا عراقية عادية أو مطورة نادرة."
            q.contains("خصوصية") || q.contains("حظر") || q.contains("privacy") ->
                if (isEn) "Control Last Seen, Photo, Forwards, and Calls from Settings -> Privacy & Security."
                else "يمكنك ضبط خصوصية آخر ظهور، الصورة، الرسائل المحوّلة، المكالمات من الإعدادات ← الخصوصية والأمان."
            else ->
                if (isEn) "Thanks! Your message has been added to the Support Inbox."
                else "شكراً لتواصلك! وصلت رسالتك إلى صندوق دعم سومرگرام وسيقوم فريق الدعم بالرد عليك هنا مباشرة."
        }
    }

    data class GiftsBotReply(val text: String, val inlineButtons: List<InlineBotButton> = emptyList())

    fun getGiftsBotReply(
        input: String,
        user: SGUser,
        isOwner: Boolean,
        catalog: List<GiftCatalogItem>
    ): GiftsBotReply {
        val cmd = input.trim().lowercase()
        val limited = catalog.filter { it.stockLimit != null }
        val upgradedCount = catalog.count { it.rarity == GiftRarity.upgraded }
        val rareCount = catalog.count { it.rarity == GiftRarity.rare }

        if (cmd in listOf("/start", "start", "مرحبا", "اهلا")) {
            val btns = mutableListOf(
                InlineBotButton("استعراض الكتالوج", "gifts_cmd:/gifts"),
                InlineBotButton("المخزون المحدود", "gifts_cmd:/stock"),
                InlineBotButton("رصيد النجوم", "gifts_cmd:/wallet")
            )
            if (isOwner) btns.add(InlineBotButton("مدير الهدايا (المالك)", "open_dev_gifts"))
            return GiftsBotReply(
                text = "أهلاً بك يا ${user.name} في @SumerGiftsBot\n" +
                    "• إجمالي الهدايا المتوفرة: ${catalog.size}\n" +
                    "• هدايا مطوّرة / أسطورية: $upgradedCount\n" +
                    "• هدايا نادرة / محدودة: $rareCount\n\n" +
                    "الأوامر السريعة: /gifts • /stock • /wallet${if (isOwner) " • /newgift" else ""}",
                inlineButtons = btns
            )
        }
        if (cmd == "/gifts" || cmd.contains("كتالوج") || cmd.contains("هدايا")) {
            val lines = catalog.take(10).joinToString("\n") { g ->
                val r = CatalogData.getRarityLabel(g.rarity)
                val s = g.stockLimit?.let { " (متبقي ${(it - g.stockSold).coerceAtLeast(0)}/$it)" } ?: ""
                "• ${g.emoji} ${g.title} — ${g.starsCost} نجمة [$r]$s"
            }
            return GiftsBotReply(
                text = "كتالوج الهدايا النشطة:\n\n$lines",
                inlineButtons = if (isOwner) listOf(InlineBotButton("إدارة وإضافة هدايا", "open_dev_gifts"))
                else listOf(InlineBotButton("القائمة الرئيسية", "gifts_cmd:/start"))
            )
        }
        if (cmd == "/stock" || cmd.contains("مخزون") || cmd.contains("كمية")) {
            return if (limited.isEmpty()) {
                GiftsBotReply(
                    text = "جميع الهدايا الحالية متاحة بدون حد مخزون صارم.",
                    inlineButtons = if (isOwner) listOf(InlineBotButton("إنشاء إصدار محدود", "open_dev_gifts")) else emptyList()
                )
            } else {
                val lines = limited.joinToString("\n") { g ->
                    val left = ((g.stockLimit ?: 0) - g.stockSold).coerceAtLeast(0)
                    "• ${g.emoji} ${g.title}: متبقي $left من أصل ${g.stockLimit}"
                }
                GiftsBotReply(text = "حالة المخزون المحدود:\n\n$lines")
            }
        }
        if (cmd == "/wallet" || cmd.contains("رصيد") || cmd.contains("نجوم")) {
            return GiftsBotReply(
                text = "رصيدك الحالي (خاص بك وحدك): ${user.starsBalance} نجمة.\nيمكنك شحن النجوم عبر TON من الإعدادات ← نجوم سومرگرام.",
                inlineButtons = listOf(InlineBotButton("شحن النجوم عبر TON", "open_stars_settings"))
            )
        }
        if (cmd == "/newgift") {
            return if (!isOwner) {
                GiftsBotReply(text = "هذا الأمر مخصص لمالك سومرگرام فقط لإصدار الهدايا الحصرية.")
            } else {
                GiftsBotReply(
                    text = "يمكنك إنشاء هدية جديدة وتحديد سعرها ومخزونها المحدود من مدير الهدايا مباشرة.",
                    inlineButtons = listOf(InlineBotButton("فتح مدير الهدايا الآن", "open_dev_gifts"))
                )
            }
        }
        return GiftsBotReply(
            text = "جرّب أحد الأوامر: /gifts • /stock • /wallet${if (isOwner) " • /newgift" else ""}",
            inlineButtons = listOf(InlineBotButton("القائمة الرئيسية", "gifts_cmd:/start"))
        )
    }
}
