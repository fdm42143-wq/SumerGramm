package com.example

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.*
import com.example.ui.SumerGramViewModel
import com.example.ui.components.AnimatedGiftArtwork
import com.example.ui.components.AppleEmojiText
import com.example.ui.components.FloatingTabBar
import com.example.ui.components.ImageLightboxDialog
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.components.ToastOverlay
import com.example.ui.screens.*
import com.example.ui.theme.LocalSumerColors
import com.example.ui.theme.SumerGramTheme
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: SumerGramViewModel = viewModel()
            SumerGramRoot(vm)
        }
    }
}

private fun copyUriToInternalStorage(context: Context, uri: Uri, prefix: String, ext: String = "jpg"): String? {
    return try {
        val file = File(context.filesDir, "${prefix}_${System.currentTimeMillis()}.$ext")
        context.contentResolver.openInputStream(uri)?.use { input ->
            file.outputStream().use { output -> input.copyTo(output) }
        }
        file.absolutePath
    } catch (_: Exception) {
        null
    }
}

@Composable
private fun SumerGramRoot(vm: SumerGramViewModel) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Automatically engage App Passcode Lock when app moves to background
    DisposableEffect(lifecycleOwner, state.persisted.privacy.passcodeHash) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP && !state.persisted.privacy.passcodeHash.isNullOrBlank()) {
                vm.lockNow()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var mediaPickPurpose by remember { mutableStateOf("chat") } // chat, chat_video, avatar, story_image, story_video, sticker
    var pendingStoryMediaPath by remember { mutableStateOf<String?>(null) }
    var pendingStoryMediaType by remember { mutableStateOf("text") }
    var pendingStickerImagePath by remember { mutableStateOf<String?>(null) }
    var activeGiftCard by remember { mutableStateOf<GiftCardData?>(null) }
    var openChatSearch by remember { mutableStateOf(false) }

    // Zero-permission Android Photo & Video Picker
    val mediaPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val isVideoPurpose = mediaPickPurpose == "chat_video" || mediaPickPurpose == "story_video"
            val ext = if (isVideoPurpose) "mp4" else "jpg"
            val savedPath = copyUriToInternalStorage(context, uri, mediaPickPurpose, ext)
            if (savedPath != null) {
                when (mediaPickPurpose) {
                    "chat" -> state.activeChatId?.let { cid ->
                        vm.sendMessage(chatId = cid, kind = MessageKind.image, mediaUrl = savedPath)
                    }
                    "chat_video" -> state.activeChatId?.let { cid ->
                        vm.sendMessage(chatId = cid, kind = MessageKind.video, mediaUrl = savedPath)
                    }
                    "avatar" -> state.currentUser?.let { me ->
                        vm.editSelfProfile(me.name, me.username, me.bio, me.birthday, savedPath)
                    }
                    "story_image" -> {
                        pendingStoryMediaPath = savedPath
                        pendingStoryMediaType = "image"
                    }
                    "story_video" -> {
                        pendingStoryMediaPath = savedPath
                        pendingStoryMediaType = "video"
                    }
                    "sticker" -> pendingStickerImagePath = savedPath
                }
            }
        }
    }

    // Runtime permission for voice note recording
    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) vm.startVoiceRecording()
        else vm.showToast("يرجى السماح بصلاحية الميكروفون لتسجيل الرسائل الصوتية")
    }

    fun requestVoiceRecord() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) vm.startVoiceRecording()
        else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    fun launchMediaPicker(purpose: String, videoOnly: Boolean = false) {
        mediaPickPurpose = purpose
        val req = if (videoOnly) {
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
        } else {
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        }
        mediaPickerLauncher.launch(req)
    }

    val themeOption = APP_THEMES.find { it.id == state.persisted.themeId } ?: APP_THEMES.first()
    val isEn = state.persisted.language == AppLanguage.en

    SumerGramTheme(themeId = state.persisted.themeId, language = state.persisted.language) {
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                state.isRestoringSession -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                state.currentUser == null || state.addAccountMode -> {
                    AuthScreen(
                        isDark = themeOption.isDark,
                        isLoading = state.isAuthLoading,
                        errorMessage = state.authError,
                        isSupabaseConfigured = state.isSupabaseConfigured,
                        showCancel = state.addAccountMode && state.currentUser != null,
                        onCancel = { vm.cancelAddAccount() },
                        onClearError = { vm.clearAuthError() },
                        onLogin = { u, p -> vm.login(u, p) },
                        onRegister = { n, u, p -> vm.register(n, u, p) }
                    )
                }

                state.devPanelOpen -> {
                    DeveloperPanelScreen(
                        state = state,
                        initialTab = state.devPanelInitialTab,
                        onClose = { vm.closeDevPanel() },
                        onUpdateUser = { id, b, r, ban, s, prem -> vm.devUpdateUser(id, b, r, ban, s, prem) },
                        onUpdateChatBadge = { cid, b -> vm.devUpdateChatBadge(cid, b) },
                        onDeleteChat = { cid -> vm.deleteChat(cid) },
                        onSaveGift = { g -> vm.devSaveCustomGift(g) },
                        onDeleteGift = { gid -> vm.devDeleteCustomGift(gid) },
                        onUpdateTonWallet = { w -> vm.devUpdateTonWallet(w) },
                        onResolveTonOrder = { oid, ok -> vm.devResolveTonOrder(oid, ok) },
                        onAddSticker = { pack, e, lbl, c -> vm.devAddSticker(pack, e, lbl, c) },
                        onDeleteSticker = { sid -> vm.devDeleteSticker(sid) },
                        onReplySupport = { t, txt -> vm.devReplySupport(t, txt) },
                        onBroadcast = { txt -> vm.devBroadcast(txt) },
                        onNotify = { vm.showToast(it) }
                    )
                }

                state.viewingProfileUserId != null || state.viewingProfileChatId != null -> {
                    val pUser = state.persisted.users.find { it.id == state.viewingProfileUserId }
                    val pChat = state.persisted.chats.find { it.id == state.viewingProfileChatId }
                    ProfileScreen(
                        isSelf = pUser?.id == state.currentUser?.id,
                        targetUser = pUser,
                        targetChat = pChat,
                        state = state,
                        onBack = { vm.closeProfileViewer() },
                        onMessage = pUser?.let { { vm.openPrivateChatWith(it.id) } },
                        onToggleMute = pChat?.let { { vm.toggleChatFlag(it.id, "mute") } },
                        onToggleBlock = pUser?.let { { vm.toggleBlockUser(it.id) } },
                        onLeaveChannel = pChat?.let { { vm.joinOrLeaveChannel(it.id, false); vm.closeProfileViewer() } },
                        onSearchInChat = pChat?.let {
                            {
                                openChatSearch = true
                                vm.closeProfileViewer()
                                vm.openChat(it.id)
                            }
                        },
                        onOpenChannelManage = pChat?.let { { vm.setChannelManageChat(it.id) } },
                        onOpenBotSettings = pUser?.let { { vm.setBotSettingsBot(it.id) } },
                        onOpenMedia = { url -> vm.setLightbox(url) },
                        onAddStory = { vm.setAddStoryOpen(true) },
                        onPickAvatar = { launchMediaPicker("avatar") },
                        onEditSelf = { n, u, b, bd -> vm.editSelfProfile(n, u, b, bd, null) },
                        onSendGift = { uid, g, note -> vm.sendGiftToUser(uid, g, note) },
                        onToggleGiftDisplay = { gid -> vm.toggleGiftDisplay(gid) },
                        onWearGift = { gid -> vm.wearGift(gid) },
                        onConvertGiftToStars = { gid -> vm.convertGiftToStars(gid) },
                        onListGiftOnMarket = { g, cur, price -> vm.listGiftOnMarket(g, cur, price) },
                        onBuyMarketGift = { lst -> vm.buyMarketGift(lst) },
                        onUpgradeGift = { gid -> vm.upgradeGift(gid) },
                        onReport = { type, id, reason -> vm.reportEntity(type, id, reason) },
                        onOpenStory = { sid -> vm.setStoryViewer(sid) },
                        onNotify = { vm.showToast(it) }
                    )
                }

                state.activeChat != null -> {
                    val chat = state.activeChat!!
                    val me = state.currentUser!!
                    ChatWindowScreen(
                        chat = chat,
                        state = state,
                        initialSearchOpen = openChatSearch,
                        pickedStickerImagePath = pendingStickerImagePath,
                        onClearPickedStickerImage = { pendingStickerImagePath = null },
                        onBack = { openChatSearch = false; vm.closeChat() },
                        onOpenProfile = {
                            if (chat.type == ChatType.private) {
                                val oid = chat.memberIds.firstOrNull { it != me.id }
                                if (oid != null) vm.openUserProfile(oid) else vm.openChatProfile(chat.id)
                            } else {
                                vm.openChatProfile(chat.id)
                            }
                        },
                        onToggleMute = { vm.toggleChatFlag(chat.id, "mute") },
                        onJoinChannel = { vm.joinOrLeaveChannel(chat.id, true) },
                        onSendText = { txt, reply -> vm.sendMessage(chat.id, MessageKind.text, text = txt, replyTo = reply) },
                        onSendSticker = { stk -> vm.sendMessage(chat.id, MessageKind.sticker, sticker = stk) },
                        onCreateCustomSticker = { pack, emoji, label, img -> vm.createCustomSticker(pack, emoji, label, img) },
                        onPickStickerImage = { launchMediaPicker("sticker") },
                        onSendPoll = { poll -> vm.sendMessage(chat.id, MessageKind.text, poll = poll) },
                        onSendLocation = {
                            vm.sendMessage(chat.id, MessageKind.location, text = "بغداد، العراق", latitude = 33.3152, longitude = 44.3661)
                        },
                        onPickImage = { launchMediaPicker("chat") },
                        onPickVideo = { launchMediaPicker("chat_video", videoOnly = true) },
                        onStartVoiceRecord = { requestVoiceRecord() },
                        onStopVoiceRecord = { send -> vm.stopVoiceRecording(if (send) chat.id else null) },
                        onPlayAudio = { track -> vm.playAudio(track) },
                        onEditMessage = { mid, txt -> vm.editMessage(chat.id, mid, txt) },
                        onDeleteMessage = { mid -> vm.deleteMessage(chat.id, mid) },
                        onReactMessage = { mid, e -> vm.reactMessage(chat.id, mid, e) },
                        onPinMessage = { mid -> vm.pinMessage(chat.id, mid) },
                        onForwardMessage = { msg -> vm.setForwardMessage(msg) },
                        onBotButtonClick = { action, label -> vm.handleBotButtonClick(chat.id, action, label) },
                        onVotePoll = { mid, oid -> vm.votePoll(chat.id, mid, oid) },
                        onOpenImage = { url -> vm.setLightbox(url) },
                        onViewGift = { gc -> activeGiftCard = gc },
                        onReportMessage = { msg, reason -> vm.reportEntity("message", msg.id, reason) },
                        onNotify = { vm.showToast(it) }
                    )
                }

                else -> {
                    when (state.activeTab) {
                        MainTab.chats -> ChatListScreen(
                            state = state,
                            onSelectChat = { openChatSearch = false; vm.openChat(it) },
                            onStartPrivate = { openChatSearch = false; vm.openPrivateChatWith(it) },
                            onToggleChatFlag = { cid, flag -> vm.toggleChatFlag(cid, flag) },
                            onDeleteChat = { vm.deleteChat(it) },
                            onBulkAction = { ids, act -> vm.bulkChatAction(ids, act) },
                            onOpenNewModal = { vm.setNewChatModal(it) },
                            onOpenSaved = { vm.openSavedMessages() },
                            onOpenFoldersManager = { vm.setFoldersModalOpen(true) },
                            onAddManualFolder = { name, ids -> vm.addManualFolder(name, ids) },
                            onOpenStory = { vm.setStoryViewer(it) },
                            onAddStory = { vm.setAddStoryOpen(true) }
                        )
                        MainTab.contacts -> ContactsScreen(
                            state = state,
                            onStartChat = { vm.openPrivateChatWith(it) },
                            onSaveAlias = { uid, alias -> vm.saveContactAlias(uid, alias) },
                            onNotify = { vm.showToast(it) }
                        )
                        MainTab.settings -> SettingsScreen(
                            state = state,
                            onOpenMyProfile = { vm.selectTab(MainTab.profile) },
                            onOpenSaved = { vm.openSavedMessages() },
                            onOpenFolders = { vm.setFoldersModalOpen(true) },
                            onOpenNewBot = { vm.setNewChatModal("bot") },
                            onOpenDeveloper = { vm.openDevPanel("users") },
                            onAskSupport = { vm.openPrivateChatWith(BotEngines.SUPPORT_BOT_ID) },
                            onSwitchAccount = { vm.switchAccount(it) },
                            onAddAccount = { vm.openAddAccount() },
                            onChangeThemeId = { vm.setThemeId(it) },
                            onChangeWallpaper = { vm.setWallpaperStyle(it) },
                            onChangeLanguage = { vm.setLanguage(it) },
                            onChangeFontSize = { vm.setFontSize(it) },
                            onChangeBubbleStyle = { vm.setBubbleStyle(it) },
                            onUpdateNotifications = { vm.updateNotifications(it) },
                            onUpdatePrivacy = { vm.updatePrivacy(it) },
                            onSetPasscode = { vm.setPasscode(it) },
                            onSubmitTonOrder = { type, pid, lbl, ton, stars, mo, note ->
                                vm.submitTonOrder(type, pid, lbl, ton, stars, mo, note)
                            },
                            onLockNow = { vm.lockNow() },
                            onLogout = { vm.logout() },
                            onNotify = { vm.showToast(it) }
                        )
                        MainTab.profile -> ProfileScreen(
                            isSelf = true,
                            targetUser = state.currentUser,
                            state = state,
                            onOpenMedia = { url -> vm.setLightbox(url) },
                            onAddStory = { vm.setAddStoryOpen(true) },
                            onPickAvatar = { launchMediaPicker("avatar") },
                            onEditSelf = { n, u, b, bd -> vm.editSelfProfile(n, u, b, bd, null) },
                            onSendGift = { uid, g, note -> vm.sendGiftToUser(uid, g, note) },
                            onToggleGiftDisplay = { gid -> vm.toggleGiftDisplay(gid) },
                            onWearGift = { gid -> vm.wearGift(gid) },
                            onConvertGiftToStars = { gid -> vm.convertGiftToStars(gid) },
                            onListGiftOnMarket = { g, cur, price -> vm.listGiftOnMarket(g, cur, price) },
                            onBuyMarketGift = { lst -> vm.buyMarketGift(lst) },
                            onUpgradeGift = { gid -> vm.upgradeGift(gid) },
                            onReport = { type, id, reason -> vm.reportEntity(type, id, reason) },
                            onOpenStory = { sid -> vm.setStoryViewer(sid) },
                            onNotify = { vm.showToast(it) }
                        )
                    }

                    // Persistent Floating Liquid Glass Tab Bar
                    FloatingTabBar(
                        activeTab = state.activeTab,
                        unreadTotal = state.unreadTotal,
                        onChangeTab = { vm.selectTab(it) },
                        isEn = isEn,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }

            // Global Mini Audio Player
            state.activeAudioTrack?.let { track ->
                MiniAudioPlayerBar(
                    track = track,
                    isPlaying = state.isAudioPlaying,
                    currentSec = state.audioCurrentSec,
                    totalSec = state.audioTotalSec,
                    speed = state.audioSpeed,
                    onTogglePlay = { vm.toggleAudioPlayPause() },
                    onCycleSpeed = { vm.cycleAudioSpeed() },
                    onClose = { vm.stopAudio() },
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(top = 62.dp)
                )
            }

            // Modals & Dialogs
            state.newChatModalMode?.let { mode ->
                NewChatModal(
                    mode = mode,
                    state = state,
                    onStartPrivate = { vm.openPrivateChatWith(it) },
                    onCreateGroupOrChannel = { type, t, u, d, g, m, priv ->
                        vm.createGroupOrChannel(type, t, u, d, null, g, m, priv)
                    },
                    onCreateBot = { n, u, d -> vm.createCustomBot(n, u, d) },
                    onDismiss = { vm.setNewChatModal(null) }
                )
            }

            state.forwardMessage?.let { msg ->
                ForwardMessageModal(
                    chats = state.persisted.chats,
                    onForwardTo = { targetId -> vm.forwardToChat(targetId, msg) },
                    onDismiss = { vm.setForwardMessage(null) }
                )
            }

            if (state.foldersModalOpen) {
                FoldersManagerModal(
                    folders = state.persisted.folders,
                    onSave = { vm.saveFolders(it) },
                    onDismiss = { vm.setFoldersModalOpen(false) }
                )
            }

            state.channelManageChatId?.let { cid ->
                LaunchedEffect(cid) { vm.loadChannelLogs(cid) }
                state.persisted.chats.find { it.id == cid }?.let { ch ->
                    ChannelManageModal(
                        chat = ch,
                        allUsers = state.persisted.users,
                        channelLogs = state.persisted.channelLogs[cid].orEmpty(),
                        onSave = { t, d, u, priv, com, sign, react, w, allowedReacts, accent ->
                            vm.updateChannelInfo(cid, t, d, u, priv, com, sign, react, w, allowedReacts, accent)
                        },
                        onUpdateAdminPerms = { uid, perms -> vm.updateChannelAdminPermissions(cid, uid, perms) },
                        onRemoveMember = { uid -> vm.removeChannelMember(cid, uid) },
                        onBoost = { vm.boostChannel(cid) },
                        onDeleteChannel = { vm.deleteChat(cid); vm.closeProfileViewer() },
                        onDismiss = { vm.setChannelManageChat(null) }
                    )
                }
            }

            state.botSettingsBotId?.let { bid ->
                state.persisted.users.find { it.id == bid }?.let { bot ->
                    BotSettingsModal(
                        bot = bot,
                        onSave = { n, b, d, dis, cmds, btns, ars ->
                            vm.updateBot(bid, n, b, d, dis, cmds, btns, ars)
                        },
                        onDelete = { vm.deleteBot(bid) },
                        onDismiss = { vm.setBotSettingsBot(null) }
                    )
                }
            }

            state.storyViewerInitialId?.let { sid ->
                StoryViewerDialog(
                    initialStoryId = sid,
                    allStories = state.persisted.stories,
                    allUsers = state.persisted.users,
                    currentUserId = state.currentUser?.id.orEmpty(),
                    onMarkViewed = { vm.markStoryViewed(it) },
                    onReact = { id, e -> vm.reactStory(id, e) },
                    onTogglePin = { vm.togglePinStory(it) },
                    onToggleArchive = { vm.toggleArchiveStory(it) },
                    onDelete = { vm.deleteStory(it) },
                    onReplyStory = { st, txt ->
                        vm.openPrivateChatWith(st.userId)
                        state.activeChatId?.let { cid ->
                            vm.sendMessage(cid, MessageKind.text, text = "رد على قصتك: $txt")
                        }
                        vm.setStoryViewer(null)
                    },
                    onSaveStoryMedia = { url -> vm.setLightbox(url) },
                    onDismiss = { vm.setStoryViewer(null) }
                )
            }

            if (state.addStoryOpen) {
                AddStoryDialog(
                    pickedMediaUri = pendingStoryMediaPath,
                    pickedMediaType = pendingStoryMediaType,
                    isPremium = state.currentUser?.isPremium == true,
                    onPickImage = { launchMediaPicker("story_image") },
                    onPickVideo = { launchMediaPicker("story_video", videoOnly = true) },
                    onPublish = { text, grad, media, mediaType, durationHours ->
                        vm.addStory(text, grad, media, mediaType, durationHours)
                        pendingStoryMediaPath = null
                        pendingStoryMediaType = "text"
                    },
                    onDismiss = {
                        vm.setAddStoryOpen(false)
                        pendingStoryMediaPath = null
                        pendingStoryMediaType = "text"
                    }
                )
            }

            state.lightboxUrl?.let { url ->
                ImageLightboxDialog(
                    imageUrl = url,
                    onNotify = { vm.showToast(it) },
                    onDismiss = { vm.setLightbox(null) }
                )
            }

            activeGiftCard?.let { gc ->
                val colors = LocalSumerColors.current
                AlertDialog(
                    onDismissRequest = { activeGiftCard = null },
                    containerColor = colors.surface,
                    shape = RoundedCornerShape(28.dp),
                    title = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            AnimatedGiftArtwork(iconKey = gc.iconKey, emoji = gc.customEmoji ?: "🎁", rarity = gc.rarity, size = 96.dp)
                            Spacer(Modifier.height(8.dp))
                            Text(gc.title, color = colors.text, fontWeight = FontWeight.Bold)
                            Text(CatalogData.getRarityLabel(gc.rarity), color = colors.accent, style = MaterialTheme.typography.labelMedium)
                        }
                    },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("القيمة: ${gc.starsCost} نجمة", color = colors.text, style = MaterialTheme.typography.bodyMedium)
                            gc.serialNumber?.let { Text("الرقم التسلسلي: $it", color = colors.textMuted, style = MaterialTheme.typography.bodySmall) }
                            gc.note?.let { AppleEmojiText("الإهداء: «$it»", color = colors.text, style = MaterialTheme.typography.bodySmall) }
                        }
                    },
                    confirmButton = { TextButton(onClick = { activeGiftCard = null }) { Text("إغلاق") } }
                )
            }

            // Passcode lock overlay
            if (state.isLocked && state.currentUser != null) {
                PasscodeLockScreen(onVerifyPin = { vm.unlockWithPin(it) })
            }

            // Floating toast overlay
            ToastOverlay(
                message = state.toastMessage,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}
