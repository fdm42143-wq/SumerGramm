package com.example.ui

import android.app.Application
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.SumerGramApp
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.io.File
import java.util.UUID

data class SumerGramUiState(
    val persisted: PersistedSumerGramState = PersistedSumerGramState(),
    val activeTab: MainTab = MainTab.chats,
    val activeChatId: String? = null,
    val viewingProfileUserId: String? = null,
    val viewingProfileChatId: String? = null,
    val isLocked: Boolean = false,
    val isAuthLoading: Boolean = false,
    val isRestoringSession: Boolean = false,
    val isSyncing: Boolean = false,
    val authError: String? = null,
    val addAccountMode: Boolean = false,
    val toastMessage: String? = null,
    val lightboxUrl: String? = null,
    val storyViewerInitialId: String? = null,
    val addStoryOpen: Boolean = false,
    val newChatModalMode: String? = null, // private, group, channel
    val foldersModalOpen: Boolean = false,
    val devPanelOpen: Boolean = false,
    val devPanelInitialTab: String = "users",
    val forwardMessage: SGMessage? = null,
    val channelManageChatId: String? = null,
    val botSettingsBotId: String? = null,
    val activeAudioTrack: AudioTrack? = null,
    val isAudioPlaying: Boolean = false,
    val audioCurrentSec: Int = 0,
    val audioTotalSec: Int = 0,
    val audioSpeed: Float = 1f,
    val isRecordingVoice: Boolean = false,
    val recordingDurationSec: Int = 0
) {
    val isSupabaseConfigured: Boolean
        get() = SupabaseConfig.isConfigured

    val currentUser: SGUser?
        get() = persisted.users.find { it.id == persisted.currentUserId }

    val isDeveloper: Boolean
        get() = currentUser?.let {
            it.username.equals("bmw", ignoreCase = true) || it.role == UserRole.developer
        } ?: false

    val effectiveGiftCatalog: List<GiftCatalogItem>
        get() {
            val customIds = persisted.customGifts.map { it.id }.toSet()
            return persisted.customGifts + CatalogData.SUMERGRAM_GIFTS_CATALOG.filter { it.id !in customIds }
        }

    val savedAccounts: List<SavedAccountEntry>
        get() = persisted.savedAccountIds.mapNotNull { id ->
            persisted.users.find { it.id == id }?.let {
                SavedAccountEntry(it.id, it.name, it.username, it.avatarUrl, it.avatarGradient)
            }
        }

    val unreadTotal: Int
        get() = persisted.chats.filter { !it.isArchived && !it.isMuted }.sumOf { it.unreadCount }

    val activeChat: SGChat?
        get() = persisted.chats.find { it.id == activeChatId }

    fun messagesFor(chatId: String): List<SGMessage> =
        persisted.messages[chatId].orEmpty().filter { it.chatId == chatId }

    fun displayNameForUser(user: SGUser): String {
        val uid = currentUser?.id ?: return user.name
        val alias = persisted.contactAliases[uid]?.get(user.id)
        return if (!alias.isNullOrBlank()) alias else user.name
    }

    fun aliasFor(targetUserId: String): String {
        val uid = currentUser?.id ?: return ""
        return persisted.contactAliases[uid]?.get(targetUserId).orEmpty()
    }
}

class SumerGramViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as SumerGramApp
    private val api = app.api
    private val sessionStore = app.sessionStore

    private val _uiState = MutableStateFlow(SumerGramUiState())
    val uiState: StateFlow<SumerGramUiState> = _uiState.asStateFlow()

    private var toastJob: Job? = null
    private var syncJob: Job? = null
    private var mediaPlayer: MediaPlayer? = null
    private var audioProgressJob: Job? = null
    private var mediaRecorder: MediaRecorder? = null
    private var currentVoiceFile: File? = null
    private var recordingJob: Job? = null

    init {
        restoreSessionIfAvailable()
    }

    private fun updateState(transform: (PersistedSumerGramState) -> PersistedSumerGramState) {
        _uiState.update { it.copy(persisted = transform(it.persisted)) }
    }

    private fun launchDb(errorPrefix: String = "تعذر المزامنة مع Supabase", block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            block().onFailure { err ->
                showToast("$errorPrefix: ${err.message ?: "خطأ غير معروف"}")
            }
        }
    }

    fun showToast(msg: String) {
        toastJob?.cancel()
        _uiState.update { it.copy(toastMessage = msg) }
        toastJob = viewModelScope.launch {
            delay(3000)
            _uiState.update { it.copy(toastMessage = null) }
        }
    }

    fun clearAuthError() {
        _uiState.update { it.copy(authError = null) }
    }

    // ==================== SESSION & LIVE SYNC ====================
    private fun restoreSessionIfAvailable() {
        val savedToken = sessionStore.token ?: return
        if (!SupabaseConfig.isConfigured) {
            _uiState.update { it.copy(authError = SupabaseConfig.NOT_CONFIGURED_MESSAGE) }
            return
        }
        _uiState.update { it.copy(isRestoringSession = true) }
        viewModelScope.launch {
            api.getSession(savedToken)
                .onSuccess { user ->
                    updateState { prev ->
                        prev.copy(
                            currentUserId = user.id,
                            users = mergeUsers(prev.users, listOf(user)),
                            savedAccountIds = (prev.savedAccountIds + user.id).distinct()
                        )
                    }
                    refreshAllData(user.id)
                    startLiveSyncLoop()
                }
                .onFailure {
                    sessionStore.clear()
                }
            _uiState.update { it.copy(isRestoringSession = false) }
        }
    }

    fun refreshAllData(userIdOverride: String? = null) {
        val uid = userIdOverride ?: _uiState.value.persisted.currentUserId ?: return
        if (!SupabaseConfig.isConfigured) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true) }
            api.fetchBootstrap(uid)
                .onSuccess { data ->
                    val ensuredUsers = ensureCoreBots(data.users)
                    updateState { prev ->
                        prev.copy(
                            currentUserId = uid,
                            users = ensuredUsers,
                            chats = data.chats,
                            messages = prev.messages + data.messages,
                            stories = data.stories,
                            contactAliases = prev.contactAliases + (uid to data.contactAliases),
                            folders = data.folders,
                            stickers = data.stickers,
                            reports = data.reports,
                            customGifts = data.customGifts,
                            marketListings = data.marketListings,
                            tonOrders = data.tonOrders,
                            supportInbox = data.supportInbox,
                            settings = data.settings
                        )
                    }
                }
                .onFailure { err ->
                    showToast("خطأ في جلب البيانات من Supabase: ${err.message}")
                }
            _uiState.update { it.copy(isSyncing = false) }
        }
    }

    private fun startLiveSyncLoop() {
        syncJob?.cancel()
        syncJob = viewModelScope.launch {
            var tick = 0
            while (true) {
                delay(3000)
                val uid = _uiState.value.persisted.currentUserId ?: break
                val activeCid = _uiState.value.activeChatId
                if (activeCid != null) {
                    api.fetchMessages(activeCid).onSuccess { msgs ->
                        val isolated = msgs.filter { it.chatId == activeCid }
                        updateState { prev ->
                            if (prev.messages[activeCid] == isolated) prev
                            else prev.copy(messages = prev.messages + (activeCid to isolated))
                        }
                    }
                }
                tick++
                if (tick % 3 == 0) {
                    api.fetchChatsForUser(uid).onSuccess { chats ->
                        updateState { prev -> if (prev.chats == chats) prev else prev.copy(chats = chats) }
                    }
                    api.fetchStories().onSuccess { stories ->
                        updateState { prev -> if (prev.stories == stories) prev else prev.copy(stories = stories) }
                    }
                    api.fetchUsers().onSuccess { users ->
                        val ensured = ensureCoreBots(users)
                        updateState { prev -> if (prev.users == ensured) prev else prev.copy(users = ensured) }
                    }
                }
                if (tick >= 1000) tick = 0
            }
        }
    }

    private fun ensureCoreBots(users: List<SGUser>): List<SGUser> {
        val list = users.toMutableList()
        if (list.none { it.id == BotEngines.BOTMAKER_ID }) list.add(BotEngines.createBotMakerUser())
        if (list.none { it.id == BotEngines.SUPPORT_BOT_ID }) list.add(BotEngines.createSupportBotUser())
        if (list.none { it.id == BotEngines.GIFTS_BOT_ID }) list.add(BotEngines.createGiftsBotUser())
        return list
    }

    private fun mergeUsers(existing: List<SGUser>, incoming: List<SGUser>): List<SGUser> {
        val map = existing.associateBy { it.id }.toMutableMap()
        incoming.forEach { map[it.id] = it }
        return map.values.toList()
    }

    // ==================== AUTH (Name, Username, Password only) ====================
    fun register(name: String, usernameRaw: String, password: String) {
        val cleanName = name.trim()
        val cleanUser = usernameRaw.trim().trimStart('@').lowercase()
        if (!SupabaseConfig.isConfigured) {
            _uiState.update { it.copy(authError = SupabaseConfig.NOT_CONFIGURED_MESSAGE) }
            return
        }
        if (cleanName.length < 2) {
            _uiState.update { it.copy(authError = "يرجى إدخال اسم واضح (حرفان على الأقل)") }
            return
        }
        if (!Regex("^[a-z][a-z0-9_]{2,24}$").matches(cleanUser)) {
            _uiState.update { it.copy(authError = "اسم المستخدم يجب أن يبدأ بحرف إنجليزي (3 أحرف على الأقل، أحرف وأرقام و _ فقط)") }
            return
        }
        if (password.length < 4) {
            _uiState.update { it.copy(authError = "الرمز السري يجب أن يكون 4 أحرف على الأقل") }
            return
        }

        _uiState.update { it.copy(isAuthLoading = true, authError = null) }
        viewModelScope.launch {
            api.register(cleanName, cleanUser, password)
                .onSuccess { auth ->
                    sessionStore.token = auth.token
                    updateState { prev ->
                        prev.copy(
                            currentUserId = auth.user.id,
                            users = ensureCoreBots(mergeUsers(prev.users, listOf(auth.user))),
                            savedAccountIds = (prev.savedAccountIds + auth.user.id).distinct()
                        )
                    }
                    _uiState.update {
                        it.copy(
                            isAuthLoading = false,
                            addAccountMode = false,
                            activeTab = MainTab.chats,
                            activeChatId = null,
                            isLocked = false
                        )
                    }
                    refreshAllData(auth.user.id)
                    startLiveSyncLoop()
                    showToast("أهلاً بك في سومرگرام، ${auth.user.name}!")
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isAuthLoading = false, authError = err.message ?: "تعذر إنشاء الحساب") }
                }
        }
    }

    fun login(usernameRaw: String, password: String) {
        val cleanUser = usernameRaw.trim().trimStart('@').lowercase()
        if (!SupabaseConfig.isConfigured) {
            _uiState.update { it.copy(authError = SupabaseConfig.NOT_CONFIGURED_MESSAGE) }
            return
        }
        if (cleanUser.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(authError = "يرجى إدخال اسم المستخدم والرمز السري") }
            return
        }

        _uiState.update { it.copy(isAuthLoading = true, authError = null) }
        viewModelScope.launch {
            api.login(cleanUser, password)
                .onSuccess { auth ->
                    sessionStore.token = auth.token
                    updateState { prev ->
                        prev.copy(
                            currentUserId = auth.user.id,
                            users = ensureCoreBots(mergeUsers(prev.users, listOf(auth.user))),
                            savedAccountIds = (prev.savedAccountIds + auth.user.id).distinct()
                        )
                    }
                    _uiState.update {
                        it.copy(
                            isAuthLoading = false,
                            addAccountMode = false,
                            activeTab = MainTab.chats,
                            activeChatId = null,
                            isLocked = false
                        )
                    }
                    refreshAllData(auth.user.id)
                    startLiveSyncLoop()
                    showToast("مرحباً بعودتك، ${auth.user.name}")
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isAuthLoading = false, authError = err.message ?: "تعذر تسجيل الدخول") }
                }
        }
    }

    fun switchAccount(accountId: String) {
        if (_uiState.value.persisted.users.any { it.id == accountId }) {
            updateState { it.copy(currentUserId = accountId) }
            _uiState.update { it.copy(activeChatId = null, activeTab = MainTab.chats) }
            refreshAllData(accountId)
            showToast("تم التبديل إلى الحساب")
        }
    }

    fun openAddAccount() { _uiState.update { it.copy(addAccountMode = true, authError = null) } }
    fun cancelAddAccount() { _uiState.update { it.copy(addAccountMode = false, authError = null) } }

    fun logout() {
        stopAudio()
        syncJob?.cancel()
        val oldToken = sessionStore.token
        val uid = _uiState.value.currentUser?.id
        sessionStore.clear()
        viewModelScope.launch {
            if (oldToken != null) api.logout(oldToken)
            if (uid != null) api.patchUser(uid, buildJsonObject { put("is_online", false); put("last_seen", TimeUtils.nowIso()) })
        }
        _uiState.update {
            SumerGramUiState(
                persisted = PersistedSumerGramState(
                    themeId = it.persisted.themeId,
                    language = it.persisted.language
                )
            )
        }
    }

    fun unlockWithPin(pin: String): Boolean {
        val expected = _uiState.value.persisted.privacy.passcodeHash ?: return true
        val ok = SupabaseApi.sha256(pin) == expected
        if (ok) _uiState.update { it.copy(isLocked = false) }
        return ok
    }

    fun lockNow() {
        if (!_uiState.value.persisted.privacy.passcodeHash.isNullOrBlank()) {
            _uiState.update { it.copy(isLocked = true) }
        } else {
            showToast("فعّل رمز القفل من الخصوصية والأمان أولاً")
        }
    }

    // ==================== NAVIGATION & MODALS ====================
    fun selectTab(tab: MainTab) {
        _uiState.update { it.copy(activeTab = tab, viewingProfileUserId = null, viewingProfileChatId = null) }
    }

    fun openChat(chatId: String) {
        updateState { prev ->
            prev.copy(chats = prev.chats.map { if (it.id == chatId) it.copy(unreadCount = 0) else it })
        }
        _uiState.update { it.copy(activeChatId = chatId, viewingProfileUserId = null, viewingProfileChatId = null) }
        viewModelScope.launch {
            api.fetchMessages(chatId).onSuccess { msgs ->
                updateState { prev -> prev.copy(messages = prev.messages + (chatId to msgs)) }
            }
            api.patchChat(chatId, buildJsonObject { put("unread_count", 0) })
        }
    }

    fun closeChat() { _uiState.update { it.copy(activeChatId = null) } }

    fun openSavedMessages() {
        val uid = _uiState.value.currentUser?.id ?: return
        val savedId = "saved-$uid"
        val now = TimeUtils.nowIso()
        if (_uiState.value.persisted.chats.none { it.id == savedId }) {
            val savedChat = SGChat(
                id = savedId,
                type = ChatType.saved,
                title = "الرسائل المحفوظة",
                ownerId = uid,
                memberIds = listOf(uid),
                lastMessageText = "احتفظ برسائلك وملاحظاتك هنا",
                lastMessageAt = now,
                createdAt = now
            )
            updateState { prev -> prev.copy(chats = listOf(savedChat) + prev.chats) }
            launchDb { api.upsertChat(savedChat) }
        }
        openChat(savedId)
    }

    fun openPrivateChatWith(targetUserId: String) {
        val me = _uiState.value.currentUser ?: return
        if (targetUserId == me.id) {
            openSavedMessages()
            return
        }
        val target = _uiState.value.persisted.users.find { it.id == targetUserId } ?: return
        val existing = _uiState.value.persisted.chats.find {
            it.type == ChatType.private && me.id in it.memberIds && targetUserId in it.memberIds
        }
        if (existing != null) {
            openChat(existing.id)
            return
        }
        val now = TimeUtils.nowIso()
        val chatId = "priv-${me.id.takeLast(4)}-${targetUserId.takeLast(6)}-${System.currentTimeMillis() % 10000}"
        val newChat = SGChat(
            id = chatId,
            type = ChatType.private,
            title = target.name,
            username = target.username,
            avatarUrl = target.avatarUrl,
            avatarGradient = target.avatarGradient,
            badge = target.badge,
            memberIds = listOf(me.id, targetUserId),
            ownerId = me.id,
            lastMessageAt = now,
            lastMessageText = if (target.isBot) "اضغط /start لبدء المحادثة" else "",
            createdAt = now
        )
        val initialMsgs = when (target.id) {
            BotEngines.BOTMAKER_ID -> listOf(
                SGMessage(
                    id = "msg-${UUID.randomUUID().toString().take(8)}",
                    chatId = chatId,
                    senderId = target.id,
                    senderName = target.name,
                    senderBadge = target.badge,
                    text = "أهلاً بك في صانع البوتات الرسمي لسومرگرام.\nاختر نوع البوت الذي تريد إنشاءه أو افتح إعدادات بوتاتك:",
                    inlineButtons = BotEngines.BOTMAKER_MAIN_BUTTONS,
                    createdAt = now
                )
            )
            BotEngines.SUPPORT_BOT_ID -> listOf(
                SGMessage(
                    id = "msg-${UUID.randomUUID().toString().take(8)}",
                    chatId = chatId,
                    senderId = target.id,
                    senderName = target.name,
                    senderBadge = target.badge,
                    text = BotEngines.getSupportAutoReply("/start", _uiState.value.persisted.language == AppLanguage.en),
                    createdAt = now
                )
            )
            BotEngines.GIFTS_BOT_ID -> {
                val reply = BotEngines.getGiftsBotReply("/start", me, _uiState.value.isDeveloper, _uiState.value.effectiveGiftCatalog)
                listOf(
                    SGMessage(
                        id = "msg-${UUID.randomUUID().toString().take(8)}",
                        chatId = chatId,
                        senderId = target.id,
                        senderName = target.name,
                        senderBadge = target.badge,
                        text = reply.text,
                        inlineButtons = reply.inlineButtons,
                        createdAt = now
                    )
                )
            }
            else -> emptyList()
        }

        updateState { prev ->
            prev.copy(
                chats = listOf(newChat) + prev.chats,
                messages = if (initialMsgs.isNotEmpty()) prev.messages + (chatId to initialMsgs) else prev.messages
            )
        }
        viewModelScope.launch {
            api.upsertChat(newChat).onSuccess {
                initialMsgs.forEach { api.insertMessage(it) }
            }.onFailure { err ->
                showToast("تعذر إنشاء المحادثة: ${err.message}")
            }
        }
        openChat(chatId)
    }

    fun openMention(handleRaw: String) {
        val clean = handleRaw.trimStart('@').lowercase()
        val state = _uiState.value.persisted
        val user = state.users.find { it.username.equals(clean, ignoreCase = true) }
        if (user != null) { openPrivateChatWith(user.id); return }
        val chat = state.chats.find { it.username.equals(clean, ignoreCase = true) }
        if (chat != null) { openChat(chat.id); return }
        showToast("لم يتم العثور على @$clean")
    }

    fun openUserProfile(userId: String) {
        _uiState.update { it.copy(viewingProfileUserId = userId, viewingProfileChatId = null) }
    }

    fun openChatProfile(chatId: String) {
        _uiState.update { it.copy(viewingProfileChatId = chatId, viewingProfileUserId = null) }
    }

    fun closeProfileViewer() {
        _uiState.update { it.copy(viewingProfileUserId = null, viewingProfileChatId = null) }
    }

    fun setLightbox(url: String?) { _uiState.update { it.copy(lightboxUrl = url) } }
    fun setStoryViewer(storyId: String?) { _uiState.update { it.copy(storyViewerInitialId = storyId) } }
    fun setAddStoryOpen(open: Boolean) { _uiState.update { it.copy(addStoryOpen = open) } }
    fun setNewChatModal(mode: String?) { _uiState.update { it.copy(newChatModalMode = mode) } }
    fun setFoldersModalOpen(open: Boolean) { _uiState.update { it.copy(foldersModalOpen = open) } }
    fun openDevPanel(tab: String = "users") { _uiState.update { it.copy(devPanelOpen = true, devPanelInitialTab = tab) } }
    fun closeDevPanel() { _uiState.update { it.copy(devPanelOpen = false) } }
    fun setForwardMessage(msg: SGMessage?) { _uiState.update { it.copy(forwardMessage = msg) } }
    fun setChannelManageChat(chatId: String?) { _uiState.update { it.copy(channelManageChatId = chatId) } }
    fun setBotSettingsBot(botId: String?) { _uiState.update { it.copy(botSettingsBotId = botId) } }

    // ==================== CHATS & FOLDERS ====================
    fun createGroupOrChannel(
        type: ChatType,
        title: String,
        username: String?,
        description: String?,
        avatarUrl: String?,
        gradient: String,
        memberIds: List<String>,
        isPrivateChannel: Boolean
    ) {
        val me = _uiState.value.currentUser ?: return
        val now = TimeUtils.nowIso()
        val id = "${type.name}-${System.currentTimeMillis()}"
        val newChat = SGChat(
            id = id,
            type = type,
            title = title.trim(),
            username = if (isPrivateChannel) null else username?.trimStart('@')?.lowercase()?.ifBlank { null },
            description = description?.trim()?.ifBlank { null },
            avatarUrl = avatarUrl,
            avatarGradient = gradient,
            ownerId = me.id,
            memberIds = (memberIds + me.id).distinct(),
            adminIds = listOf(me.id),
            adminPermissions = mapOf(me.id to ChannelAdminPermissions(true, true, true, true, true, true)),
            isPrivateChannel = isPrivateChannel,
            inviteCode = UUID.randomUUID().toString().take(8),
            lastMessageText = if (type == ChatType.channel) "تم إنشاء القناة" else "تم إنشاء المجموعة",
            lastMessageAt = now,
            createdAt = now
        )
        updateState { prev -> prev.copy(chats = listOf(newChat) + prev.chats) }
        _uiState.update { it.copy(newChatModalMode = null) }
        launchDb("تعذر إنشاء المحادثة") { api.upsertChat(newChat) }
        openChat(id)
        showToast(if (type == ChatType.channel) "تم إنشاء القناة وحفظها أونلاين" else "تم إنشاء المجموعة وحفظها أونلاين")
    }

    fun toggleChatFlag(chatId: String, flag: String) {
        var updatedChat: SGChat? = null
        updateState { prev ->
            prev.copy(
                chats = prev.chats.map { c ->
                    if (c.id != chatId) c else {
                        val next = when (flag) {
                            "pin" -> c.copy(isPinned = !c.isPinned)
                            "mute" -> c.copy(isMuted = !c.isMuted)
                            "favorite" -> c.copy(isFavorite = !c.isFavorite)
                            "archive" -> c.copy(isArchived = !c.isArchived)
                            else -> c
                        }
                        updatedChat = next
                        next
                    }
                }
            )
        }
        updatedChat?.let { c ->
            val col = when (flag) {
                "pin" -> "is_pinned" to c.isPinned
                "mute" -> "is_muted" to c.isMuted
                "favorite" -> "is_favorite" to c.isFavorite
                "archive" -> "is_archived" to c.isArchived
                else -> return
            }
            launchDb { api.patchChat(chatId, buildJsonObject { put(col.first, col.second) }) }
        }
    }

    fun deleteChat(chatId: String) {
        updateState { prev ->
            prev.copy(chats = prev.chats.filterNot { it.id == chatId }, messages = prev.messages - chatId)
        }
        if (_uiState.value.activeChatId == chatId) closeChat()
        launchDb("تعذر حذف المحادثة") { api.deleteChat(chatId) }
        showToast("تم حذف المحادثة")
    }

    fun bulkChatAction(chatIds: Set<String>, action: String) {
        updateState { prev ->
            when (action) {
                "pin" -> prev.copy(chats = prev.chats.map { if (it.id in chatIds) it.copy(isPinned = true) else it })
                "archive" -> prev.copy(chats = prev.chats.map { if (it.id in chatIds) it.copy(isArchived = true) else it })
                "delete" -> prev.copy(
                    chats = prev.chats.filterNot { it.id in chatIds },
                    messages = prev.messages.filterKeys { it !in chatIds }
                )
                else -> prev
            }
        }
        viewModelScope.launch {
            chatIds.forEach { cid ->
                when (action) {
                    "pin" -> api.patchChat(cid, buildJsonObject { put("is_pinned", true) })
                    "archive" -> api.patchChat(cid, buildJsonObject { put("is_archived", true) })
                    "delete" -> api.deleteChat(cid)
                }
            }
        }
        showToast("تم تنفيذ الإجراء على ${chatIds.size} محادثة")
    }

    fun saveFolders(folders: List<CustomFolder>) {
        val uid = _uiState.value.currentUser?.id ?: return
        updateState { it.copy(folders = folders) }
        launchDb("تعذر حفظ المجلدات") { api.replaceFolders(uid, folders) }
        showToast("تم حفظ المجلدات أونلاين")
    }

    fun addManualFolder(name: String, chatIds: List<String>) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        val newFolder = CustomFolder(
            id = "fld-${System.currentTimeMillis()}",
            name = clean,
            chatIds = chatIds.distinct()
        )
        val next = _uiState.value.persisted.folders + newFolder
        saveFolders(next)
    }

    fun deleteManualFolder(folderId: String) {
        val next = _uiState.value.persisted.folders.filterNot { it.id == folderId }
        saveFolders(next)
    }

    fun joinOrLeaveChannel(chatId: String, join: Boolean) {
        val me = _uiState.value.currentUser ?: return
        var newMembers: List<String>? = null
        updateState { prev ->
            prev.copy(
                chats = prev.chats.map { c ->
                    if (c.id != chatId) c else {
                        val members = if (join) (c.memberIds + me.id).distinct() else c.memberIds - me.id
                        newMembers = members
                        c.copy(memberIds = members)
                    }
                }
            )
        }
        newMembers?.let { members ->
            launchDb { api.patchChat(chatId, buildJsonObject { put("member_ids", members.toJsonArray()) }) }
        }
        appendChannelLog(chatId, if (join) "join" else "leave", "${me.name} ${if (join) "انضم إلى القناة" else "غادر القناة"}")
        showToast(if (join) "تم الانضمام للقناة" else "تم مغادرة القناة")
    }

    private fun appendChannelLog(chatId: String, action: String, summary: String) {
        val me = _uiState.value.currentUser ?: return
        val entry = ChannelRecentAction(
            id = "log-${System.currentTimeMillis()}-${UUID.randomUUID().toString().take(4)}",
            chatId = chatId,
            actorId = me.id,
            actorName = me.name,
            action = action,
            summary = summary,
            createdAt = TimeUtils.nowIso()
        )
        updateState { prev ->
            val current = prev.channelLogs[chatId].orEmpty()
            prev.copy(channelLogs = prev.channelLogs + (chatId to (listOf(entry) + current).take(80)))
        }
        launchDb { api.insertChannelLog(entry) }
    }

    fun loadChannelLogs(chatId: String) {
        viewModelScope.launch {
            api.fetchChannelLogs(chatId).onSuccess { logs ->
                updateState { prev -> prev.copy(channelLogs = prev.channelLogs + (chatId to logs)) }
            }
        }
    }

    fun updateChannelInfo(
        chatId: String,
        title: String,
        description: String,
        username: String,
        isPrivate: Boolean,
        allowComments: Boolean,
        signMessages: Boolean,
        reactionsEnabled: Boolean,
        welcomeMessage: String,
        allowedReactions: List<String>? = null,
        themeAccent: String? = null
    ) {
        val cleanTitle = title.trim()
        val cleanDesc = description.trim().ifBlank { null }
        val cleanUser = if (isPrivate) null else username.trimStart('@').lowercase().ifBlank { null }
        val cleanWelcome = welcomeMessage.ifBlank { null }
        updateState { prev ->
            prev.copy(
                chats = prev.chats.map { c ->
                    if (c.id != chatId) c else c.copy(
                        title = cleanTitle.ifEmpty { c.title },
                        description = cleanDesc,
                        username = cleanUser,
                        isPrivateChannel = isPrivate,
                        allowComments = allowComments,
                        signMessages = signMessages,
                        reactionsEnabled = reactionsEnabled,
                        welcomeMessage = cleanWelcome,
                        allowedReactions = allowedReactions ?: c.allowedReactions,
                        themeAccent = themeAccent ?: c.themeAccent
                    )
                }
            )
        }
        launchDb("تعذر حفظ إعدادات القناة") {
            api.patchChat(
                chatId,
                buildJsonObject {
                    if (cleanTitle.isNotEmpty()) put("title", cleanTitle)
                    put("description", cleanDesc?.let { kotlinx.serialization.json.JsonPrimitive(it) } ?: JsonNull)
                    put("username", cleanUser?.let { kotlinx.serialization.json.JsonPrimitive(it) } ?: JsonNull)
                    put("is_private_channel", isPrivate)
                    put("allow_comments", allowComments)
                    put("sign_messages", signMessages)
                    put("reactions_enabled", reactionsEnabled)
                    put("welcome_message", cleanWelcome?.let { kotlinx.serialization.json.JsonPrimitive(it) } ?: JsonNull)
                    allowedReactions?.let { put("allowed_reactions", it.toJsonArray()) }
                    themeAccent?.let { put("theme_accent", it) }
                }
            )
        }
        appendChannelLog(chatId, "edit", "تم تحديث إعدادات ومعلومات القناة")
        showToast("تم حفظ إعدادات القناة")
    }

    fun updateChannelAdminPermissions(chatId: String, targetUserId: String, perms: ChannelAdminPermissions) {
        var nextAdmins: List<String>? = null
        var nextPerms: Map<String, ChannelAdminPermissions>? = null
        updateState { prev ->
            prev.copy(chats = prev.chats.map { c ->
                if (c.id != chatId) c else {
                    val admins = (c.adminIds + targetUserId).distinct()
                    val permsMap = c.adminPermissions + (targetUserId to perms)
                    nextAdmins = admins
                    nextPerms = permsMap
                    c.copy(adminIds = admins, adminPermissions = permsMap)
                }
            })
        }
        if (nextAdmins != null && nextPerms != null) {
            launchDb("تعذر تحديث صلاحيات المشرف") {
                api.patchChat(chatId, buildJsonObject {
                    put("admin_ids", nextAdmins!!.toJsonArray())
                    put("admin_permissions", buildJsonObject {
                        nextPerms!!.forEach { (uid, p) ->
                            put(uid, sgJson.encodeToJsonElement(ChannelAdminPermissions.serializer(), p))
                        }
                    })
                })
            }
            val uname = _uiState.value.persisted.users.find { it.id == targetUserId }?.name ?: "عضو"
            appendChannelLog(chatId, "admin", "تم تحديث صلاحيات المشرف: $uname")
            showToast("تم تحديث صلاحيات المشرف")
        }
    }

    fun removeChannelMember(chatId: String, targetUserId: String) {
        var nextMembers: List<String>? = null
        var nextAdmins: List<String>? = null
        var nextRemoved: List<String>? = null
        updateState { prev ->
            prev.copy(chats = prev.chats.map { c ->
                if (c.id != chatId) c else {
                    val m = c.memberIds.filterNot { it == targetUserId }
                    val a = c.adminIds.filterNot { it == targetUserId }
                    val r = (c.removedUserIds + targetUserId).distinct()
                    nextMembers = m; nextAdmins = a; nextRemoved = r
                    c.copy(memberIds = m, adminIds = a, removedUserIds = r)
                }
            })
        }
        if (nextMembers != null) {
            launchDb("تعذر إزالة العضو") {
                api.patchChat(chatId, buildJsonObject {
                    put("member_ids", nextMembers!!.toJsonArray())
                    put("admin_ids", nextAdmins!!.toJsonArray())
                    put("removed_user_ids", nextRemoved!!.toJsonArray())
                })
            }
            val uname = _uiState.value.persisted.users.find { it.id == targetUserId }?.name ?: "عضو"
            appendChannelLog(chatId, "delete", "تم حظر/إزالة العضو: $uname")
            showToast("تمت إزالة العضو من القائمة")
        }
    }

    fun boostChannel(chatId: String) {
        var nextCount = 0
        var nextLevel = 0
        updateState { prev ->
            prev.copy(chats = prev.chats.map { c ->
                if (c.id != chatId) c else {
                    nextCount = c.boostCount + 1
                    nextLevel = (nextCount / 5).coerceAtMost(10)
                    c.copy(boostCount = nextCount, boostLevel = nextLevel)
                }
            })
        }
        launchDb("تعذر تعزيز القناة") {
            api.patchChat(chatId, buildJsonObject {
                put("boost_count", nextCount)
                put("boost_level", nextLevel)
            })
        }
        appendChannelLog(chatId, "edit", "تم تعزيز القناة (المستوى $nextLevel)")
        showToast("تم تعزيز القناة بنجاح!")
    }

    // ==================== MEDIA UPLOAD HELPER ====================
    private suspend fun uploadIfLocalFile(pathOrUrl: String?, prefix: String, mimeType: String, ext: String): String? {
        if (pathOrUrl.isNullOrBlank()) return null
        if (pathOrUrl.startsWith("http://") || pathOrUrl.startsWith("https://") || pathOrUrl.startsWith("res://")) {
            return pathOrUrl
        }
        val file = File(pathOrUrl)
        if (!file.exists()) return pathOrUrl
        val bytes = withContext(Dispatchers.IO) { file.readBytes() }
        val objectPath = "$prefix/${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.$ext"
        return api.uploadMedia(bytes, objectPath, mimeType).getOrElse {
            showToast("ملاحظة: تعذر رفع الملف إلى Storage (${it.message})")
            null
        }
    }

    // ==================== MESSAGES ====================
    fun sendMessage(
        chatId: String,
        kind: MessageKind = MessageKind.text,
        text: String = "",
        mediaUrl: String? = null,
        fileName: String? = null,
        audioTitle: String? = null,
        audioArtist: String? = null,
        voiceDuration: Int? = null,
        latitude: Double? = null,
        longitude: Double? = null,
        sticker: SGSticker? = null,
        poll: PollData? = null,
        replyTo: SGMessage? = null
    ) {
        val me = _uiState.value.currentUser ?: return
        val chat = _uiState.value.persisted.chats.find { it.id == chatId } ?: return
        val now = TimeUtils.nowIso()
        val msgId = "msg-${System.currentTimeMillis()}-${UUID.randomUUID().toString().take(4)}"
        val initialMsg = SGMessage(
            id = msgId,
            chatId = chatId,
            senderId = me.id,
            senderName = me.name,
            senderBadge = me.badge,
            kind = kind,
            text = text,
            mediaUrl = mediaUrl,
            fileName = fileName,
            audioTitle = audioTitle,
            audioArtist = audioArtist,
            voiceDuration = voiceDuration,
            latitude = latitude,
            longitude = longitude,
            stickerId = sticker?.id,
            stickerEmoji = sticker?.emoji,
            stickerLabel = sticker?.label,
            stickerPackName = sticker?.packName,
            poll = poll,
            replyToId = replyTo?.id,
            replyToSender = replyTo?.senderName,
            replyToText = replyTo?.text?.ifBlank { replyTo.stickerEmoji ?: replyTo.kind.name },
            readBy = listOf(me.id),
            deliveryStatus = "sending",
            createdAt = now
        )
        val preview = when (kind) {
            MessageKind.sticker -> "${sticker?.emoji ?: "🎨"} ملصق"
            MessageKind.image -> if (text.isNotBlank()) "📷 $text" else "📷 صورة"
            MessageKind.voice -> "🎤 رسالة صوتية (${TimeUtils.formatDuration(voiceDuration)})"
            MessageKind.audio -> "🎵 ${audioTitle ?: "مقطع صوتي"}"
            MessageKind.location -> "📍 موقع جغرافي"
            MessageKind.file -> "📎 ${fileName ?: "ملف"}"
            else -> if (poll != null) "📊 ${poll.question}" else text
        }

        updateState { prev ->
            val list = prev.messages[chatId].orEmpty() + initialMsg
            val recent = if (sticker != null) {
                (listOf(sticker.id) + prev.recentStickerIds).distinct().take(24)
            } else prev.recentStickerIds
            prev.copy(
                messages = prev.messages + (chatId to list),
                recentStickerIds = recent,
                chats = prev.chats.map {
                    if (it.id == chatId) it.copy(lastMessageText = preview, lastMessageAt = now, lastMessageSenderId = me.id)
                    else it
                }
            )
        }

        viewModelScope.launch {
            val remoteMedia = when (kind) {
                MessageKind.image -> uploadIfLocalFile(mediaUrl, "images", "image/jpeg", "jpg") ?: mediaUrl
                MessageKind.video -> uploadIfLocalFile(mediaUrl, "videos", "video/mp4", "mp4") ?: mediaUrl
                MessageKind.voice -> uploadIfLocalFile(mediaUrl, "voices", "audio/mp4", "m4a") ?: mediaUrl
                MessageKind.sticker -> sticker?.imageUrl ?: mediaUrl
                else -> mediaUrl
            }
            val finalMsg = initialMsg.copy(
                mediaUrl = remoteMedia,
                deliveryStatus = "read"
            )
            api.insertMessage(finalMsg)
                .onSuccess {
                    updateState { prev ->
                        prev.copy(
                            messages = prev.messages + (
                                chatId to prev.messages[chatId].orEmpty().map { if (it.id == msgId) finalMsg else it }
                            )
                        )
                    }
                    api.patchChat(
                        chatId,
                        buildJsonObject {
                            put("last_message_text", preview)
                            put("last_message_at", now)
                            put("last_message_sender_id", me.id)
                        }
                    )
                }
                .onFailure { err ->
                    showToast("فشل إرسال الرسالة: ${err.message}")
                }
        }

        if (chat.type == ChatType.channel) {
            appendChannelLog(chatId, "post", "نشر منشور جديد في القناة")
        }

        if (chat.type == ChatType.private && kind == MessageKind.text) {
            val otherId = chat.memberIds.firstOrNull { it != me.id }
            val other = _uiState.value.persisted.users.find { it.id == otherId }
            if (other?.isBot == true && !other.botDisabled) {
                handleBotInteraction(chatId, other, text, null)
            }
        }
    }

    fun handleBotButtonClick(chatId: String, action: String, label: String) {
        val chat = _uiState.value.persisted.chats.find { it.id == chatId } ?: return
        if (action == "open_dev_gifts") { openDevPanel("gifts"); return }
        if (action == "open_stars_settings") {
            _uiState.update { it.copy(activeChatId = null, activeTab = MainTab.settings) }
            showToast("افتح نجوم سومرگرام داخل الإعدادات")
            return
        }
        val me = _uiState.value.currentUser ?: return
        val otherId = chat.memberIds.firstOrNull { it != me.id }
        val bot = _uiState.value.persisted.users.find { it.id == otherId && it.isBot }
            ?: _uiState.value.persisted.users.find { it.id == BotEngines.BOTMAKER_ID } ?: return
        handleBotInteraction(chatId, bot, label, action)
    }

    private fun handleBotInteraction(chatId: String, bot: SGUser, input: String, action: String?) {
        val me = _uiState.value.currentUser ?: return
        val now = TimeUtils.nowIso()
        val replyMsg: SGMessage? = when (bot.id) {
            BotEngines.BOTMAKER_ID -> {
                val session = _uiState.value.persisted.botSessions[me.id] ?: BotMakerSession()
                val ownerBots = _uiState.value.persisted.users.filter { it.isBot && it.botOwnerId == me.id }
                val existingUsernames = _uiState.value.persisted.users.map { it.username }
                val res = BotEngines.processBotMakerInput(input, action, session, me.id, existingUsernames, ownerBots)
                updateState { prev ->
                    prev.copy(
                        botSessions = prev.botSessions + (me.id to res.nextSession),
                        users = if (res.createdBot != null) prev.users + res.createdBot else prev.users
                    )
                }
                res.createdBot?.let { created -> launchDb("تعذر حفظ البوت") { api.upsertUser(created) } }
                if (res.openSettingsBotId != null) setBotSettingsBot(res.openSettingsBotId)
                SGMessage(
                    id = "msg-${System.currentTimeMillis()}-b",
                    chatId = chatId, senderId = bot.id, senderName = bot.name, senderBadge = bot.badge,
                    text = res.text, inlineButtons = res.inlineButtons, createdAt = now
                )
            }
            BotEngines.SUPPORT_BOT_ID -> {
                val ticket = SupportInboxItem(
                    id = "sup-${System.currentTimeMillis()}", userId = me.id, userName = me.name,
                    userUsername = me.username, chatId = chatId, text = input, fromOwner = false, createdAt = now
                )
                updateState { prev -> prev.copy(supportInbox = prev.supportInbox + ticket) }
                launchDb { api.insertSupportItem(ticket) }
                SGMessage(
                    id = "msg-${System.currentTimeMillis()}-s",
                    chatId = chatId, senderId = bot.id, senderName = bot.name, senderBadge = bot.badge,
                    text = BotEngines.getSupportAutoReply(input, _uiState.value.persisted.language == AppLanguage.en),
                    createdAt = now
                )
            }
            BotEngines.GIFTS_BOT_ID -> {
                val cmd = action?.removePrefix("gifts_cmd:") ?: input
                val res = BotEngines.getGiftsBotReply(cmd, me, _uiState.value.isDeveloper, _uiState.value.effectiveGiftCatalog)
                SGMessage(
                    id = "msg-${System.currentTimeMillis()}-g",
                    chatId = chatId, senderId = bot.id, senderName = bot.name, senderBadge = bot.badge,
                    text = res.text, inlineButtons = res.inlineButtons, createdAt = now
                )
            }
            else -> {
                val matchedCmd = bot.botCommands.find { "/${it.command}".equals(input.trim(), ignoreCase = true) }
                val matchedAr = bot.botAutoReplies.find { input.contains(it.keyword, ignoreCase = true) }
                val replyText = matchedCmd?.replyText ?: matchedAr?.reply ?: "أهلاً بك! تم استلام رسالتك في ${bot.name}."
                SGMessage(
                    id = "msg-${System.currentTimeMillis()}-cb",
                    chatId = chatId, senderId = bot.id, senderName = bot.name, senderBadge = bot.badge,
                    text = replyText, inlineButtons = bot.botButtons, createdAt = now
                )
            }
        }
        if (replyMsg != null) {
            val preview = replyMsg.text.lines().firstOrNull().orEmpty()
            updateState { prev ->
                prev.copy(
                    messages = prev.messages + (chatId to (prev.messages[chatId].orEmpty() + replyMsg)),
                    chats = prev.chats.map {
                        if (it.id == chatId) it.copy(lastMessageText = preview, lastMessageAt = now) else it
                    }
                )
            }
            viewModelScope.launch {
                api.insertMessage(replyMsg)
                api.patchChat(chatId, buildJsonObject { put("last_message_text", preview); put("last_message_at", now) })
            }
        }
    }

    fun editMessage(chatId: String, messageId: String, newText: String) {
        updateState { prev ->
            prev.copy(
                messages = prev.messages + (
                    chatId to prev.messages[chatId].orEmpty().map {
                        if (it.id == messageId) it.copy(text = newText, isEdited = true) else it
                    }
                )
            )
        }
        launchDb("تعذر تعديل الرسالة") {
            api.patchMessage(messageId, buildJsonObject { put("text", newText); put("is_edited", true) })
        }
        showToast("تم تعديل الرسالة")
    }

    fun deleteMessage(chatId: String, messageId: String) {
        var newLast = ""
        updateState { prev ->
            val updated = prev.messages[chatId].orEmpty().filterNot { it.id == messageId }
            newLast = updated.lastOrNull()?.text.orEmpty()
            prev.copy(
                messages = prev.messages + (chatId to updated),
                chats = prev.chats.map {
                    if (it.id == chatId) it.copy(
                        pinnedMessageId = if (it.pinnedMessageId == messageId) null else it.pinnedMessageId,
                        lastMessageText = newLast
                    ) else it
                }
            )
        }
        viewModelScope.launch {
            api.deleteMessage(messageId)
            api.patchChat(chatId, buildJsonObject { put("last_message_text", newLast) })
        }
        showToast("تم حذف الرسالة")
    }

    fun reactMessage(chatId: String, messageId: String, emoji: String) {
        val uid = _uiState.value.currentUser?.id ?: return
        var nextReactions: List<MessageReaction>? = null
        updateState { prev ->
            prev.copy(
                messages = prev.messages + (
                    chatId to prev.messages[chatId].orEmpty().map { msg ->
                        if (msg.id != messageId) msg else {
                            val existing = msg.reactions.find { it.emoji == emoji }
                            val updated = if (existing == null) {
                                msg.reactions + MessageReaction(emoji, listOf(uid))
                            } else if (uid in existing.userIds) {
                                msg.reactions.mapNotNull { r ->
                                    if (r.emoji != emoji) r else {
                                        val left = r.userIds - uid
                                        if (left.isEmpty()) null else r.copy(userIds = left)
                                    }
                                }
                            } else {
                                msg.reactions.map { r -> if (r.emoji == emoji) r.copy(userIds = r.userIds + uid) else r }
                            }
                            nextReactions = updated
                            msg.copy(reactions = updated)
                        }
                    }
                )
            )
        }
        nextReactions?.let { r ->
            launchDb { api.patchMessage(messageId, buildJsonObject { put("reactions", SupabaseMappers.encodeReactions(r)) }) }
        }
    }

    fun pinMessage(chatId: String, messageId: String?) {
        updateState { prev ->
            prev.copy(chats = prev.chats.map { if (it.id == chatId) it.copy(pinnedMessageId = messageId) else it })
        }
        launchDb {
            api.patchChat(
                chatId,
                buildJsonObject {
                    put("pinned_message_id", messageId?.let { kotlinx.serialization.json.JsonPrimitive(it) } ?: JsonNull)
                }
            )
        }
        showToast(if (messageId != null) "تم تثبيت الرسالة" else "تم إلغاء التثبيت")
    }

    fun forwardToChat(targetChatId: String, msg: SGMessage) {
        val me = _uiState.value.currentUser ?: return
        val now = TimeUtils.nowIso()
        val copyMsg = msg.copy(
            id = "msg-${System.currentTimeMillis()}-fwd",
            chatId = targetChatId,
            senderId = me.id,
            senderName = me.name,
            senderBadge = me.badge,
            forwardedFrom = msg.forwardedFrom ?: msg.senderName,
            createdAt = now
        )
        val preview = "↪ ${copyMsg.text.ifBlank { copyMsg.kind.name }}"
        updateState { prev ->
            prev.copy(
                messages = prev.messages + (targetChatId to (prev.messages[targetChatId].orEmpty() + copyMsg)),
                chats = prev.chats.map { if (it.id == targetChatId) it.copy(lastMessageText = preview, lastMessageAt = now) else it }
            )
        }
        viewModelScope.launch {
            api.insertMessage(copyMsg)
            api.patchChat(targetChatId, buildJsonObject { put("last_message_text", preview); put("last_message_at", now) })
        }
        setForwardMessage(null)
        showToast("تم إعادة توجيه الرسالة")
    }

    fun votePoll(chatId: String, messageId: String, optionId: String) {
        val uid = _uiState.value.currentUser?.id ?: return
        var updatedPoll: PollData? = null
        updateState { prev ->
            prev.copy(
                messages = prev.messages + (
                    chatId to prev.messages[chatId].orEmpty().map { msg ->
                        val poll = msg.poll
                        if (msg.id != messageId || poll == null) msg else {
                            val nextPoll = poll.copy(
                                options = poll.options.map { opt ->
                                    val cleaned = opt.voterIds - uid
                                    if (opt.id == optionId && uid !in opt.voterIds) opt.copy(voterIds = cleaned + uid)
                                    else opt.copy(voterIds = cleaned)
                                }
                            )
                            updatedPoll = nextPoll
                            msg.copy(poll = nextPoll)
                        }
                    }
                )
            )
        }
        updatedPoll?.let { p ->
            launchDb { api.patchMessage(messageId, buildJsonObject { put("poll", SupabaseMappers.encodePoll(p)) }) }
        }
    }

    // ==================== VOICE RECORDING & AUDIO PLAYER ====================
    fun startVoiceRecording() {
        val ctx = getApplication<Application>()
        try {
            stopVoiceRecording(sendToChatId = null)
            val file = File(ctx.cacheDir, "voice_${System.currentTimeMillis()}.m4a")
            currentVoiceFile = file
            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MediaRecorder(ctx)
            else @Suppress("DEPRECATION") MediaRecorder()
            recorder.setAudioSource(MediaRecorder.AudioSource.MIC)
            recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            recorder.setOutputFile(file.absolutePath)
            recorder.prepare()
            recorder.start()
            mediaRecorder = recorder
            _uiState.update { it.copy(isRecordingVoice = true, recordingDurationSec = 0) }
            recordingJob = viewModelScope.launch {
                while (true) {
                    delay(1000)
                    _uiState.update { it.copy(recordingDurationSec = it.recordingDurationSec + 1) }
                }
            }
        } catch (_: Exception) {
            _uiState.update { it.copy(isRecordingVoice = false, recordingDurationSec = 0) }
            showToast("تعذر بدء تسجيل الصوت")
        }
    }

    fun stopVoiceRecording(sendToChatId: String?) {
        recordingJob?.cancel()
        val duration = _uiState.value.recordingDurationSec.coerceAtLeast(1)
        val file = currentVoiceFile
        try { mediaRecorder?.stop() } catch (_: Exception) {} finally {
            mediaRecorder?.release()
            mediaRecorder = null
        }
        _uiState.update { it.copy(isRecordingVoice = false, recordingDurationSec = 0) }
        if (sendToChatId != null && file != null && file.exists() && file.length() > 0) {
            sendMessage(
                chatId = sendToChatId,
                kind = MessageKind.voice,
                text = "رسالة صوتية",
                mediaUrl = file.absolutePath,
                voiceDuration = duration
            )
        } else {
            file?.delete()
        }
        currentVoiceFile = null
    }

    fun playAudio(track: AudioTrack) {
        val current = _uiState.value.activeAudioTrack
        if (current?.id == track.id) { toggleAudioPlayPause(); return }
        stopAudio()
        try {
            val mp = MediaPlayer()
            mp.setDataSource(track.url)
            mp.prepare()
            mp.start()
            mp.setOnCompletionListener {
                _uiState.update { it.copy(isAudioPlaying = false, audioCurrentSec = 0) }
                audioProgressJob?.cancel()
            }
            mediaPlayer = mp
            val durSec = (mp.duration / 1000).coerceAtLeast(track.duration.coerceAtLeast(1))
            _uiState.update {
                it.copy(activeAudioTrack = track, isAudioPlaying = true, audioCurrentSec = 0, audioTotalSec = durSec)
            }
            startAudioProgressLoop()
        } catch (_: Exception) {
            showToast("تعذر تشغيل الملف الصوتي")
        }
    }

    fun toggleAudioPlayPause() {
        val mp = mediaPlayer ?: return
        if (mp.isPlaying) {
            mp.pause()
            audioProgressJob?.cancel()
            _uiState.update { it.copy(isAudioPlaying = false) }
        } else {
            mp.start()
            _uiState.update { it.copy(isAudioPlaying = true) }
            startAudioProgressLoop()
        }
    }

    fun cycleAudioSpeed() {
        val next = when (_uiState.value.audioSpeed) { 1f -> 1.5f; 1.5f -> 2f; else -> 1f }
        _uiState.update { it.copy(audioSpeed = next) }
        try { mediaPlayer?.let { it.playbackParams = it.playbackParams.setSpeed(next) } } catch (_: Exception) {}
    }

    private fun startAudioProgressLoop() {
        audioProgressJob?.cancel()
        audioProgressJob = viewModelScope.launch {
            while (true) {
                delay(400)
                val pos = mediaPlayer?.currentPosition ?: break
                _uiState.update { it.copy(audioCurrentSec = pos / 1000) }
            }
        }
    }

    fun stopAudio() {
        audioProgressJob?.cancel()
        try { mediaPlayer?.stop(); mediaPlayer?.release() } catch (_: Exception) {}
        mediaPlayer = null
        _uiState.update { it.copy(activeAudioTrack = null, isAudioPlaying = false, audioCurrentSec = 0, audioTotalSec = 0) }
    }

    // ==================== STORIES (Text, Image & Video) ====================
    fun addStory(text: String, bgGradient: String, mediaUrl: String?, mediaType: String = "text", durationHours: Int = 24) {
        val me = _uiState.value.currentUser ?: return
        val allowedHours = if (durationHours == 48 && !me.isPremium) 24 else durationHours.coerceIn(6, 48)
        val now = TimeUtils.nowIso()
        val storyId = "st-${System.currentTimeMillis()}"
        val resolvedType = when {
            mediaUrl.isNullOrBlank() -> "text"
            mediaType == "video" || com.example.ui.components.isVideoMediaUrl(mediaUrl) -> "video"
            else -> "image"
        }
        val localStory = SGStory(
            id = storyId,
            userId = me.id,
            userName = me.name,
            userBadge = me.badge,
            avatarUrl = me.avatarUrl,
            avatarGradient = me.avatarGradient,
            text = text.trim(),
            caption = text.trim().ifBlank { null },
            mediaType = resolvedType,
            bgGradient = bgGradient,
            imageUrl = mediaUrl,
            createdAt = now,
            expiresAt = TimeUtils.plusHoursIso(allowedHours.toLong())
        )
        updateState { prev -> prev.copy(stories = listOf(localStory) + prev.stories) }
        setAddStoryOpen(false)
        viewModelScope.launch {
            val remoteMedia = if (resolvedType == "video") {
                uploadIfLocalFile(mediaUrl, "stories/videos", "video/mp4", "mp4") ?: mediaUrl
            } else {
                uploadIfLocalFile(mediaUrl, "stories", "image/jpeg", "jpg") ?: mediaUrl
            }
            val remoteStory = localStory.copy(imageUrl = remoteMedia)
            api.insertStory(remoteStory)
                .onSuccess {
                    updateState { prev ->
                        prev.copy(stories = prev.stories.map { if (it.id == storyId) remoteStory else it })
                    }
                    showToast("تم نشر قصتك أونلاين")
                }
                .onFailure { err -> showToast("تعذر نشر القصة: ${err.message}") }
        }
    }

    fun markStoryViewed(storyId: String) {
        val uid = _uiState.value.currentUser?.id ?: return
        var nextViewers: List<String>? = null
        updateState { prev ->
            prev.copy(
                stories = prev.stories.map {
                    if (it.id == storyId && uid !in it.viewerIds) {
                        val v = it.viewerIds + uid
                        nextViewers = v
                        it.copy(viewerIds = v)
                    } else it
                }
            )
        }
        nextViewers?.let { v ->
            launchDb { api.patchStory(storyId, buildJsonObject { put("viewer_ids", v.toJsonArray()) }) }
        }
    }

    fun reactStory(storyId: String, emoji: String) {
        val uid = _uiState.value.currentUser?.id ?: return
        var nextReactions: List<MessageReaction>? = null
        updateState { prev ->
            prev.copy(
                stories = prev.stories.map { s ->
                    if (s.id != storyId) s else {
                        val existing = s.reactions.find { it.emoji == emoji }
                        val next = if (existing == null) s.reactions + MessageReaction(emoji, listOf(uid))
                        else s.reactions.map { if (it.emoji == emoji) it.copy(userIds = (it.userIds + uid).distinct()) else it }
                        nextReactions = next
                        s.copy(reactions = next)
                    }
                }
            )
        }
        nextReactions?.let { r ->
            launchDb { api.patchStory(storyId, buildJsonObject { put("reactions", SupabaseMappers.encodeReactions(r)) }) }
        }
    }

    fun togglePinStory(storyId: String) {
        var pinned = false
        updateState { prev ->
            prev.copy(stories = prev.stories.map {
                if (it.id == storyId) { pinned = !it.isPinned; it.copy(isPinned = pinned) } else it
            })
        }
        launchDb { api.patchStory(storyId, buildJsonObject { put("is_pinned", pinned) }) }
    }

    fun toggleArchiveStory(storyId: String) {
        var archived = false
        updateState { prev ->
            prev.copy(stories = prev.stories.map {
                if (it.id == storyId) { archived = !it.isArchived; it.copy(isArchived = archived) } else it
            })
        }
        launchDb("تعذر أرشفة القصة") { api.patchStory(storyId, buildJsonObject { put("is_archived", archived) }) }
        showToast(if (archived) "تمت أرشفة القصة في ملفك الشخصي" else "تمت إعادة نشر القصة")
    }

    fun deleteStory(storyId: String) {
        updateState { prev -> prev.copy(stories = prev.stories.filterNot { it.id == storyId }) }
        setStoryViewer(null)
        launchDb("تعذر حذف القصة") { api.deleteStory(storyId) }
        showToast("تم حذف القصة")
    }

    // ==================== CONTACTS & PROFILE ====================
    fun saveContactAlias(targetUserId: String, alias: String) {
        val uid = _uiState.value.currentUser?.id ?: return
        updateState { prev ->
            val currentMap = prev.contactAliases[uid].orEmpty().toMutableMap()
            if (alias.isBlank()) currentMap.remove(targetUserId) else currentMap[targetUserId] = alias.trim()
            prev.copy(contactAliases = prev.contactAliases + (uid to currentMap))
        }
        launchDb("تعذر حفظ جهة الاتصال") {
            if (alias.isBlank()) api.deleteContact(uid, targetUserId)
            else api.upsertContact(uid, targetUserId, alias)
        }
        showToast("تم حفظ جهة الاتصال أونلاين")
    }

    fun editSelfProfile(name: String, username: String, bio: String, birthday: String?, avatarUrl: String?) {
        val me = _uiState.value.currentUser ?: return
        val cleanName = name.trim().ifBlank { me.name }
        val cleanUser = username.trim().trimStart('@').lowercase().ifBlank { me.username }
        val cleanBio = bio.trim()
        val cleanBirthday = birthday?.ifBlank { null }
        updateState { prev ->
            prev.copy(
                users = prev.users.map {
                    if (it.id == me.id) it.copy(
                        name = cleanName, username = cleanUser, bio = cleanBio,
                        birthday = cleanBirthday, avatarUrl = avatarUrl ?: it.avatarUrl
                    ) else it
                }
            )
        }
        viewModelScope.launch {
            val remoteAvatar = uploadIfLocalFile(avatarUrl, "avatars", "image/jpeg", "jpg") ?: avatarUrl ?: me.avatarUrl
            val patch = buildJsonObject {
                put("name", cleanName)
                put("username", cleanUser)
                put("bio", cleanBio)
                put("birthday", cleanBirthday?.let { kotlinx.serialization.json.JsonPrimitive(it) } ?: JsonNull)
                put("avatar_url", remoteAvatar?.let { kotlinx.serialization.json.JsonPrimitive(it) } ?: JsonNull)
            }
            api.patchUser(me.id, patch)
                .onSuccess {
                    if (cleanUser != me.username) api.syncAuthUsername(me.id, cleanUser)
                    updateState { prev ->
                        prev.copy(users = prev.users.map { if (it.id == me.id) it.copy(avatarUrl = remoteAvatar) else it })
                    }
                    showToast("تم تحديث ملفك الشخصي أونلاين")
                }
                .onFailure { err -> showToast("تعذر تحديث الملف الشخصي: ${err.message}") }
        }
    }

    fun toggleBlockUser(targetUserId: String) {
        updateState { prev ->
            val list = prev.privacy.blockedUserIds
            val next = if (targetUserId in list) list - targetUserId else list + targetUserId
            prev.copy(privacy = prev.privacy.copy(blockedUserIds = next))
        }
        showToast("تم تحديث قائمة الحظر")
    }

    // ==================== GIFTS, MARKET & TON ====================
    fun sendGiftToUser(targetUserId: String, item: GiftCatalogItem, note: String): Boolean {
        val me = _uiState.value.currentUser ?: return false
        if (me.starsBalance < item.starsCost) {
            showToast("رصيد النجوم غير كافٍ (تحتاج ${item.starsCost} نجمة)")
            return false
        }
        val gift = UserGift(
            id = "ug-${System.currentTimeMillis()}", giftId = item.id, iconKey = item.iconKey,
            emoji = item.customEmoji ?: item.emoji, title = item.title, starsCost = item.starsCost,
            rarity = item.rarity, serialNumber = CatalogData.generateGiftSerial(item.serialPrefix),
            fromUserId = me.id, fromUserName = me.name, note = note.trim().ifBlank { null },
            createdAt = TimeUtils.nowIso()
        )
        var newSenderStars = 0
        var newTargetGifts: List<UserGift> = emptyList()
        updateState { prev ->
            prev.copy(
                users = prev.users.map { u ->
                    when (u.id) {
                        me.id -> {
                            newSenderStars = (u.starsBalance - item.starsCost).coerceAtLeast(0)
                            u.copy(starsBalance = newSenderStars)
                        }
                        targetUserId -> {
                            newTargetGifts = listOf(gift) + u.gifts
                            u.copy(gifts = newTargetGifts)
                        }
                        else -> u
                    }
                },
                customGifts = prev.customGifts.map { if (it.id == item.id) it.copy(stockSold = it.stockSold + 1) else it }
            )
        }
        viewModelScope.launch {
            api.patchUser(me.id, buildJsonObject { put("stars_balance", newSenderStars) })
            api.patchUser(targetUserId, buildJsonObject { put("gifts", SupabaseMappers.encodeGifts(newTargetGifts)) })

            // Send luxury Gift Certificate message strictly into the exact recipient's chatId
            if (targetUserId != me.id) {
                val existingChat = _uiState.value.persisted.chats.find {
                    it.type == ChatType.private && me.id in it.memberIds && targetUserId in it.memberIds
                }
                val targetUser = _uiState.value.persisted.users.find { it.id == targetUserId }
                val chatId = existingChat?.id ?: "priv-${me.id.takeLast(4)}-${targetUserId.takeLast(6)}-${System.currentTimeMillis() % 10000}"
                val now = TimeUtils.nowIso()
                if (existingChat == null && targetUser != null) {
                    val newChat = SGChat(
                        id = chatId, type = ChatType.private, title = targetUser.name, username = targetUser.username,
                        avatarUrl = targetUser.avatarUrl, avatarGradient = targetUser.avatarGradient, badge = targetUser.badge,
                        memberIds = listOf(me.id, targetUserId), ownerId = me.id,
                        lastMessageText = "هدية: ${item.title}", lastMessageAt = now, lastMessageSenderId = me.id, createdAt = now
                    )
                    updateState { prev -> prev.copy(chats = listOf(newChat) + prev.chats) }
                    api.upsertChat(newChat)
                }
                val giftMsg = SGMessage(
                    id = "msg-gift-${System.currentTimeMillis()}",
                    chatId = chatId,
                    senderId = me.id,
                    senderName = me.name,
                    senderBadge = me.badge,
                    kind = MessageKind.text,
                    text = "هدية «${item.title}»",
                    giftCard = GiftCardData(
                        giftId = gift.id,
                        iconKey = item.iconKey,
                        title = item.title,
                        starsCost = item.starsCost,
                        rarity = item.rarity,
                        serialNumber = gift.serialNumber,
                        customEmoji = gift.emoji,
                        note = gift.note
                    ),
                    readBy = listOf(me.id),
                    deliveryStatus = "read",
                    createdAt = now
                )
                updateState { prev ->
                    prev.copy(
                        messages = prev.messages + (chatId to (prev.messages[chatId].orEmpty() + giftMsg)),
                        chats = prev.chats.map { if (it.id == chatId) it.copy(lastMessageText = "هدية: ${item.title}", lastMessageAt = now, lastMessageSenderId = me.id) else it }
                    )
                }
                api.insertMessage(giftMsg)
                api.patchChat(chatId, buildJsonObject { put("last_message_text", "هدية: ${item.title}"); put("last_message_at", now); put("last_message_sender_id", me.id) })
            }
        }
        showToast("تم إرسال هدية «${item.title}» بنجاح!")
        return true
    }

    fun createCustomSticker(packName: String, emoji: String, label: String, localImagePath: String?) {
        val cleanPack = packName.trim().ifBlank { "حزمة ملصقاتي" }
        val cleanEmoji = emoji.trim().ifBlank { "✨" }
        val cleanLabel = label.trim().ifBlank { "ملصق" }
        viewModelScope.launch {
            val remoteImg = uploadIfLocalFile(localImagePath, "stickers", "image/jpeg", "jpg")
            val stk = SGSticker(
                id = "stk-${System.currentTimeMillis()}-${UUID.randomUUID().toString().take(4)}",
                packId = "pack-${cleanPack.lowercase().hashCode()}",
                packName = cleanPack,
                emoji = cleanEmoji,
                label = cleanLabel,
                imageUrl = remoteImg ?: localImagePath,
                bgColorHex = "#0A84FF"
            )
            updateState { prev -> prev.copy(stickers = prev.stickers + stk) }
            api.insertSticker(stk)
                .onSuccess { showToast("تم حفظ الملصق داخل حزمة «$cleanPack» أونلاين") }
                .onFailure { err -> showToast("تعذر حفظ الملصق: ${err.message}") }
        }
    }

    fun toggleGiftDisplay(giftId: String) {
        val me = _uiState.value.currentUser ?: return
        var updatedGifts: List<UserGift>? = null
        updateState { prev ->
            prev.copy(users = prev.users.map { u ->
                if (u.id != me.id) u else {
                    val g = u.gifts.map { if (it.id == giftId) it.copy(showOnProfile = !it.showOnProfile) else it }
                    updatedGifts = g
                    u.copy(gifts = g)
                }
            })
        }
        updatedGifts?.let { g ->
            launchDb { api.patchUser(me.id, buildJsonObject { put("gifts", SupabaseMappers.encodeGifts(g)) }) }
        }
    }

    fun wearGift(giftId: String) {
        val me = _uiState.value.currentUser ?: return
        val g = me.gifts.find { it.id == giftId } ?: return
        val nextKey = if (me.wearableGiftTitle == g.title) null else g.iconKey
        val nextTitle = if (me.wearableGiftTitle == g.title) null else g.title
        updateState { prev ->
            prev.copy(users = prev.users.map { u ->
                if (u.id != me.id) u else u.copy(wearableGiftIconKey = nextKey, wearableGiftTitle = nextTitle)
            })
        }
        launchDb {
            api.patchUser(me.id, buildJsonObject {
                put("wearable_gift_icon_key", nextKey?.let { kotlinx.serialization.json.JsonPrimitive(it.name) } ?: JsonNull)
                put("wearable_gift_title", nextTitle?.let { kotlinx.serialization.json.JsonPrimitive(it) } ?: JsonNull)
            })
        }
        showToast("تم تحديث شارة الهدية")
    }

    fun convertGiftToStars(giftId: String) {
        val me = _uiState.value.currentUser ?: return
        val g = me.gifts.find { it.id == giftId } ?: return
        val refund = (g.starsCost * 0.85).toInt().coerceAtLeast(1)
        val nextStars = me.starsBalance + refund
        val nextGifts = me.gifts.filterNot { it.id == giftId }
        updateState { prev ->
            prev.copy(users = prev.users.map { u ->
                if (u.id != me.id) u else u.copy(starsBalance = nextStars, gifts = nextGifts)
            })
        }
        launchDb {
            api.patchUser(me.id, buildJsonObject {
                put("stars_balance", nextStars)
                put("gifts", SupabaseMappers.encodeGifts(nextGifts))
            })
        }
        showToast("تم تحويل الهدية إلى $refund نجمة")
    }

    fun upgradeGift(giftId: String) {
        val me = _uiState.value.currentUser ?: return
        val g = me.gifts.find { it.id == giftId } ?: return
        val nextRarity = when (g.rarity) {
            GiftRarity.normal -> GiftRarity.rare
            GiftRarity.rare -> GiftRarity.upgraded
            GiftRarity.upgraded -> GiftRarity.royal
            GiftRarity.royal -> {
                showToast("هذه الهدية مطورة إلى أقصى مستوى ملكي!")
                return
            }
        }
        val cost = when (nextRarity) {
            GiftRarity.rare -> 25
            GiftRarity.upgraded -> 50
            GiftRarity.royal -> 100
            else -> 25
        }
        if (me.starsBalance < cost) {
            showToast("تحتاج إلى $cost نجمة لتطوير هذه الهدية")
            return
        }
        val upgraded = g.copy(
            rarity = nextRarity,
            starsCost = g.starsCost + cost,
            serialNumber = g.serialNumber ?: CatalogData.generateGiftSerial("SG")
        )
        val nextStars = me.starsBalance - cost
        val nextGifts = me.gifts.map { if (it.id == giftId) upgraded else it }
        updateState { prev ->
            prev.copy(users = prev.users.map { u ->
                if (u.id != me.id) u else u.copy(starsBalance = nextStars, gifts = nextGifts)
            })
        }
        launchDb("تعذر تطوير الهدية") {
            api.patchUser(me.id, buildJsonObject {
                put("stars_balance", nextStars)
                put("gifts", SupabaseMappers.encodeGifts(nextGifts))
            })
        }
        showToast("تم تطوير الهدية إلى ${CatalogData.getRarityLabel(nextRarity)}!")
    }

    fun listGiftOnMarket(gift: UserGift, currency: MarketCurrency, price: Double) {
        val me = _uiState.value.currentUser ?: return
        val listing = GiftMarketListing(
            id = "mkt-${System.currentTimeMillis()}", gift = gift, sellerId = me.id,
            sellerName = me.name, sellerHandle = me.username, currency = currency,
            priceStars = if (currency == MarketCurrency.stars) price.toInt().coerceAtLeast(1) else 0,
            priceTon = if (currency == MarketCurrency.ton) price.coerceAtLeast(0.1) else 0.0,
            createdAt = System.currentTimeMillis()
        )
        val nextGifts = me.gifts.filterNot { it.id == gift.id }
        updateState { prev ->
            prev.copy(
                marketListings = listOf(listing) + prev.marketListings,
                users = prev.users.map { u -> if (u.id == me.id) u.copy(gifts = nextGifts) else u }
            )
        }
        viewModelScope.launch {
            api.insertMarketListing(listing)
            api.patchUser(me.id, buildJsonObject { put("gifts", SupabaseMappers.encodeGifts(nextGifts)) })
        }
        showToast("تم عرض الهدية في السوق")
    }

    fun buyMarketGift(listing: GiftMarketListing): Boolean {
        val me = _uiState.value.currentUser ?: return false
        if (listing.currency == MarketCurrency.stars && me.starsBalance < listing.priceStars) {
            showToast("رصيد النجوم غير كافٍ")
            return false
        }
        var nextMyStars = me.starsBalance
        var nextMyGifts = me.gifts
        var nextSellerStars: Int? = null
        updateState { prev ->
            prev.copy(
                marketListings = prev.marketListings.filterNot { it.id == listing.id },
                users = prev.users.map { u ->
                    when (u.id) {
                        me.id -> {
                            nextMyStars = if (listing.currency == MarketCurrency.stars) (u.starsBalance - listing.priceStars).coerceAtLeast(0) else u.starsBalance
                            nextMyGifts = listOf(listing.gift.copy(fromUserName = listing.sellerName)) + u.gifts
                            u.copy(starsBalance = nextMyStars, gifts = nextMyGifts)
                        }
                        listing.sellerId -> {
                            val s = if (listing.currency == MarketCurrency.stars) u.starsBalance + listing.priceStars else u.starsBalance
                            nextSellerStars = s
                            u.copy(starsBalance = s)
                        }
                        else -> u
                    }
                }
            )
        }
        viewModelScope.launch {
            api.deleteMarketListing(listing.id)
            api.patchUser(me.id, buildJsonObject {
                put("stars_balance", nextMyStars)
                put("gifts", SupabaseMappers.encodeGifts(nextMyGifts))
            })
            nextSellerStars?.let { api.patchUser(listing.sellerId, buildJsonObject { put("stars_balance", it) }) }
        }
        showToast("تم شراء الهدية بنجاح!")
        return true
    }

    fun cancelMarketListing(listingId: String) {
        val listing = _uiState.value.persisted.marketListings.find { it.id == listingId } ?: return
        var nextGifts: List<UserGift>? = null
        updateState { prev ->
            prev.copy(
                marketListings = prev.marketListings.filterNot { it.id == listingId },
                users = prev.users.map { u ->
                    if (u.id == listing.sellerId) {
                        val g = listOf(listing.gift) + u.gifts
                        nextGifts = g
                        u.copy(gifts = g)
                    } else u
                }
            )
        }
        viewModelScope.launch {
            api.deleteMarketListing(listingId)
            nextGifts?.let { api.patchUser(listing.sellerId, buildJsonObject { put("gifts", SupabaseMappers.encodeGifts(it)) }) }
        }
        showToast("تم سحب العرض من السوق")
    }

    fun submitTonOrder(
        type: TonOrderType,
        packageId: String,
        packageLabel: String,
        tonAmount: Double,
        starsAmount: Int?,
        premiumMonths: Int?,
        txNote: String
    ) {
        val me = _uiState.value.currentUser ?: return
        val order = TonPaymentOrder(
            id = "ton-${System.currentTimeMillis()}", userId = me.id, userName = me.name, userHandle = me.username,
            type = type, packageId = packageId, packageLabel = packageLabel, tonAmount = tonAmount,
            starsAmount = starsAmount, premiumMonths = premiumMonths,
            memo = "SG-${me.username}-${System.currentTimeMillis() % 9999}",
            txHashOrNote = txNote.trim(), createdAt = System.currentTimeMillis()
        )
        updateState { prev -> prev.copy(tonOrders = listOf(order) + prev.tonOrders) }
        launchDb("تعذر إرسال الطلب") { api.insertTonOrder(order) }
        showToast("تم إرسال طلب الدفع للمراجعة")
    }

    // ==================== SETTINGS (In-memory session preferences) ====================
    fun setThemeId(id: AppThemeId) { updateState { it.copy(themeId = id) } }
    fun setWallpaperStyle(style: WallpaperStyle) { updateState { it.copy(wallpaperStyle = style, customWallpaperPath = null) } }
    fun setCustomWallpaper(path: String?) { updateState { it.copy(customWallpaperPath = path) } }
    fun setLanguage(lang: AppLanguage) { updateState { it.copy(language = lang) } }
    fun setFontSize(sizeSp: Float) { updateState { it.copy(fontSizeSp = sizeSp.coerceIn(12f, 20f)) } }
    fun setBubbleStyle(style: BubbleStyle) { updateState { it.copy(bubbleStyle = style) } }
    fun updateNotifications(n: NotificationSettings) { updateState { it.copy(notifications = n) } }
    fun updatePrivacy(p: PrivacySettings) { updateState { it.copy(privacy = p) } }
    fun setPasscode(pin: String?) {
        val hash = pin?.let { SupabaseApi.sha256(it) }
        updateState { it.copy(privacy = it.privacy.copy(passcodeHash = hash)) }
        showToast(if (hash != null) "تم تفعيل رمز قفل التطبيق" else "تم إلغاء رمز القفل")
    }

    // ==================== BOTS & DEVELOPER PANEL ====================
    fun updateBot(
        botId: String, name: String, bio: String, description: String, disabled: Boolean,
        commands: List<BotCommand>, buttons: List<InlineBotButton>, autoReplies: List<BotAutoReply>
    ) {
        var updatedBot: SGUser? = null
        updateState { prev ->
            prev.copy(users = prev.users.map {
                if (it.id != botId) it else {
                    val b = it.copy(
                        name = name.trim().ifBlank { it.name }, bio = bio.trim(),
                        botDescription = description.trim(), botDisabled = disabled,
                        botCommands = commands, botButtons = buttons, botAutoReplies = autoReplies
                    )
                    updatedBot = b
                    b
                }
            })
        }
        updatedBot?.let { b -> launchDb("تعذر حفظ البوت") { api.upsertUser(b) } }
        showToast("تم حفظ إعدادات البوت")
    }

    fun createCustomBot(name: String, usernameRaw: String, description: String) {
        val me = _uiState.value.currentUser ?: return
        val cleanName = name.trim()
        val cleanUser = usernameRaw.trim().trimStart('@').lowercase().let {
            if (it.endsWith("bot")) it else "${it}_bot"
        }
        if (cleanName.length < 2 || cleanUser.length < 4) {
            showToast("يرجى إدخال اسم ويوزر صحيحين للبوت")
            return
        }
        val now = TimeUtils.nowIso()
        val bot = SGUser(
            id = "bot-${System.currentTimeMillis()}",
            name = cleanName,
            username = cleanUser,
            bio = description.trim().ifBlank { "بوت تفاعلي في سومرگرام" },
            avatarGradient = CatalogData.AVATAR_GRADIENTS.random(),
            isBot = true,
            botKind = "custom",
            botOwnerId = me.id,
            botDescription = description.trim(),
            botCommands = listOf(
                BotCommand("start", "بدء المحادثة", "أهلاً بك في $cleanName!"),
                BotCommand("help", "المساعدة", "استخدم الأزرار التفاعلية أدناه.")
            ),
            botButtons = listOf(InlineBotButton("بدء الاستخدام", "/start")),
            lastSeen = now,
            createdAt = now
        )
        updateState { prev -> prev.copy(users = prev.users + bot) }
        launchDb("تعذر إنشاء البوت") { api.upsertUser(bot) }
        setBotSettingsBot(bot.id)
        showToast("تم إنشاء البوت @$cleanUser")
    }

    fun deleteBot(botId: String) {
        updateState { prev -> prev.copy(users = prev.users.filterNot { it.id == botId }) }
        setBotSettingsBot(null)
        launchDb("تعذر حذف البوت") { api.deleteUser(botId) }
        showToast("تم حذف البوت")
    }

    fun devUpdateUser(userId: String, badge: VerificationBadge? = null, role: UserRole? = null, isBanned: Boolean? = null, addStars: Int = 0, isPremium: Boolean? = null) {
        var updated: SGUser? = null
        updateState { prev ->
            prev.copy(users = prev.users.map { u ->
                if (u.id != userId) u else {
                    val next = u.copy(
                        badge = badge ?: u.badge, role = role ?: u.role, isBanned = isBanned ?: u.isBanned,
                        starsBalance = (u.starsBalance + addStars).coerceAtLeast(0),
                        isPremium = isPremium ?: u.isPremium
                    )
                    updated = next
                    next
                }
            })
        }
        updated?.let { u ->
            launchDb("تعذر تحديث المستخدم") {
                api.patchUser(userId, buildJsonObject {
                    put("badge", u.badge.name)
                    put("role", u.role.name)
                    put("is_banned", u.isBanned)
                    put("stars_balance", u.starsBalance)
                    put("is_premium", u.isPremium)
                })
            }
        }
        showToast("تم تحديث بيانات المستخدم أونلاين")
    }

    fun devUpdateChatBadge(chatId: String, badge: VerificationBadge) {
        updateState { prev -> prev.copy(chats = prev.chats.map { if (it.id == chatId) it.copy(badge = badge) else it }) }
        launchDb { api.patchChat(chatId, buildJsonObject { put("badge", badge.name) }) }
        showToast("تم تحديث شارة القناة/المجموعة")
    }

    fun devSaveCustomGift(gift: GiftCatalogItem) {
        updateState { prev ->
            val exists = prev.customGifts.any { it.id == gift.id }
            val next = if (exists) prev.customGifts.map { if (it.id == gift.id) gift else it } else listOf(gift) + prev.customGifts
            prev.copy(customGifts = next)
        }
        launchDb("تعذر حفظ الهدية") { api.upsertCustomGift(gift) }
        showToast("تم حفظ الهدية في الكتالوج")
    }

    fun devDeleteCustomGift(giftId: String) {
        updateState { prev -> prev.copy(customGifts = prev.customGifts.filterNot { it.id == giftId }) }
        launchDb { api.deleteCustomGift(giftId) }
        showToast("تم حذف الهدية")
    }

    fun devResolveTonOrder(orderId: String, approve: Boolean) {
        val order = _uiState.value.persisted.tonOrders.find { it.id == orderId } ?: return
        val status = if (approve) TonOrderStatus.approved else TonOrderStatus.rejected
        val resolvedAt = System.currentTimeMillis()
        var updatedUser: SGUser? = null
        updateState { prev ->
            prev.copy(
                tonOrders = prev.tonOrders.map { if (it.id == orderId) it.copy(status = status, resolvedAt = resolvedAt) else it },
                users = if (!approve) prev.users else prev.users.map { u ->
                    if (u.id != order.userId) u else {
                        val nu = u.copy(
                            starsBalance = u.starsBalance + (order.starsAmount ?: 0),
                            isPremium = if (order.type == TonOrderType.premium) true else u.isPremium
                        )
                        updatedUser = nu
                        nu
                    }
                }
            )
        }
        viewModelScope.launch {
            api.patchTonOrder(orderId, status, resolvedAt)
            updatedUser?.let { nu ->
                api.patchUser(nu.id, buildJsonObject { put("stars_balance", nu.starsBalance); put("is_premium", nu.isPremium) })
            }
        }
        showToast(if (approve) "تم اعتماد الطلب وإضافة الرصيد" else "تم رفض الطلب")
    }

    fun devUpdateTonWallet(wallet: String) {
        val next = _uiState.value.persisted.settings.copy(tonWallet = wallet.trim())
        updateState { it.copy(settings = next) }
        launchDb { api.patchAppSettings(next) }
        showToast("تم حفظ عنوان محفظة TON")
    }

    fun devAddSticker(packName: String, emoji: String, label: String, colorHex: String) {
        val stk = SGSticker(
            id = "stk-${System.currentTimeMillis()}", packId = "pack-${packName.hashCode()}",
            packName = packName.trim().ifBlank { "ملصقات المطور" }, emoji = emoji.trim().ifBlank { "✨" },
            label = label.trim().ifBlank { "ملصق" }, bgColorHex = colorHex
        )
        updateState { prev -> prev.copy(stickers = prev.stickers + stk) }
        launchDb { api.insertSticker(stk) }
        showToast("تمت إضافة الملصق")
    }

    fun devDeleteSticker(stickerId: String) {
        updateState { prev -> prev.copy(stickers = prev.stickers.filterNot { it.id == stickerId }) }
        launchDb { api.deleteSticker(stickerId) }
    }

    fun devReplySupport(ticket: SupportInboxItem, replyText: String) {
        val bot = _uiState.value.persisted.users.find { it.id == BotEngines.SUPPORT_BOT_ID } ?: return
        val now = TimeUtils.nowIso()
        val msg = SGMessage(
            id = "msg-${System.currentTimeMillis()}-sr", chatId = ticket.chatId,
            senderId = bot.id, senderName = bot.name, senderBadge = bot.badge,
            text = replyText.trim(), createdAt = now
        )
        val replyItem = ticket.copy(id = "sup-r-${System.currentTimeMillis()}", text = replyText.trim(), fromOwner = true, createdAt = now)
        updateState { prev ->
            prev.copy(
                supportInbox = prev.supportInbox + replyItem,
                messages = prev.messages + (ticket.chatId to (prev.messages[ticket.chatId].orEmpty() + msg))
            )
        }
        viewModelScope.launch {
            api.insertSupportItem(replyItem)
            api.insertMessage(msg)
        }
        showToast("تم إرسال رد الدعم")
    }

    fun devBroadcast(text: String) {
        if (text.isBlank()) return
        val now = TimeUtils.nowIso()
        val msg = SGMessage(
            id = "msg-${System.currentTimeMillis()}-bc", chatId = BotEngines.OFFICIAL_CHANNEL_ID,
            senderId = "system", senderName = "سومرگرام الرسمية", senderBadge = VerificationBadge.gold,
            text = text.trim(), createdAt = now
        )
        updateState { prev ->
            prev.copy(
                messages = prev.messages + (BotEngines.OFFICIAL_CHANNEL_ID to (prev.messages[BotEngines.OFFICIAL_CHANNEL_ID].orEmpty() + msg)),
                chats = prev.chats.map {
                    if (it.id == BotEngines.OFFICIAL_CHANNEL_ID) it.copy(lastMessageText = text.trim(), lastMessageAt = now, unreadCount = it.unreadCount + 1)
                    else it
                }
            )
        }
        viewModelScope.launch {
            api.insertMessage(msg)
            api.patchChat(BotEngines.OFFICIAL_CHANNEL_ID, buildJsonObject { put("last_message_text", text.trim()); put("last_message_at", now) })
        }
        showToast("تم بث الرسالة في القناة الرسمية")
    }

    fun devReportChat(chatId: String, reason: String) = reportEntity("chat", chatId, reason)

    fun reportEntity(targetType: String, targetId: String, reason: String) {
        val me = _uiState.value.currentUser ?: return
        val clean = reason.trim().ifBlank { "محتوى مخالف" }
        val report = SGReport(
            id = "rep-${System.currentTimeMillis()}", reporterId = me.id, reporterName = me.name,
            targetType = targetType, targetId = targetId, reason = clean, createdAt = TimeUtils.nowIso()
        )
        updateState { prev -> prev.copy(reports = listOf(report) + prev.reports) }
        launchDb("تعذر إرسال البلاغ") { api.insertReport(report) }
        showToast("تم إرسال البلاغ بنجاح للمراجعة")
    }

    override fun onCleared() {
        super.onCleared()
        syncJob?.cancel()
        stopAudio()
        stopVoiceRecording(null)
    }
}
