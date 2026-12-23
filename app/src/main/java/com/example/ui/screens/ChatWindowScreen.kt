package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Forward
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Poll
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SentimentSatisfied
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.*
import com.example.ui.SumerGramUiState
import com.example.ui.components.AppleEmojiGlyph
import com.example.ui.components.AppleEmojiText
import com.example.ui.components.GiftCertificateBubbleCard
import com.example.ui.components.GlassCircleButton
import com.example.ui.components.SumerAvatar
import com.example.ui.components.UncroppedMediaBox
import com.example.ui.components.VerifiedBadgeIcon
import com.example.ui.components.isVideoMediaUrl
import com.example.ui.components.resolveDrawableRes
import com.example.ui.theme.LocalSumerColors
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ChatWindowScreen(
    chat: SGChat,
    state: SumerGramUiState,
    initialSearchOpen: Boolean = false,
    pickedStickerImagePath: String? = null,
    onClearPickedStickerImage: () -> Unit = {},
    onBack: () -> Unit,
    onOpenProfile: () -> Unit,
    onToggleMute: () -> Unit,
    onJoinChannel: () -> Unit,
    onSendText: (String, SGMessage?) -> Unit,
    onSendSticker: (SGSticker) -> Unit,
    onCreateCustomSticker: (packName: String, emoji: String, label: String, localImagePath: String?) -> Unit = { _, _, _, _ -> },
    onPickStickerImage: () -> Unit = {},
    onSendPoll: (PollData) -> Unit,
    onSendLocation: () -> Unit,
    onPickImage: () -> Unit,
    onPickVideo: () -> Unit = {},
    onStartVoiceRecord: () -> Unit,
    onStopVoiceRecord: (send: Boolean) -> Unit,
    onPlayAudio: (AudioTrack) -> Unit,
    onEditMessage: (String, String) -> Unit,
    onDeleteMessage: (String) -> Unit,
    onReactMessage: (String, String) -> Unit,
    onPinMessage: (String?) -> Unit,
    onForwardMessage: (SGMessage) -> Unit,
    onBotButtonClick: (String, String) -> Unit,
    onVotePoll: (String, String) -> Unit,
    onOpenImage: (String) -> Unit,
    onViewGift: (GiftCardData) -> Unit = {},
    onReportMessage: (SGMessage, String) -> Unit = { _, _ -> },
    onNotify: (String) -> Unit
) {
    BackHandler { onBack() }

    val colors = LocalSumerColors.current
    val clipboard = LocalClipboardManager.current
    val me = state.currentUser ?: return
    val allMessages = state.messagesFor(chat.id)
    val listState = rememberLazyListState()

    var input by remember { mutableStateOf("") }
    var searchOpen by remember { mutableStateOf(initialSearchOpen) }
    var searchQuery by remember { mutableStateOf("") }
    var replyTarget by remember { mutableStateOf<SGMessage?>(null) }
    var editingMessage by remember { mutableStateOf<SGMessage?>(null) }
    var contextMessage by remember { mutableStateOf<SGMessage?>(null) }
    var emojiPanelOpen by remember { mutableStateOf(false) }
    var emojiCategoryIdx by remember { mutableIntStateOf(0) } // -1 = stickers, -2 = sticker studio
    var attachSheetOpen by remember { mutableStateOf(false) }
    var pollDialogOpen by remember { mutableStateOf(false) }

    // Sticker Studio draft state
    var studioPackName by remember { mutableStateOf("حزمتي") }
    var studioEmoji by remember { mutableStateOf("✨") }
    var studioLabel by remember { mutableStateOf("") }

    val messages = remember(allMessages, searchOpen, searchQuery) {
        if (!searchOpen || searchQuery.isBlank()) allMessages
        else {
            val q = searchQuery.trim().lowercase()
            allMessages.filter { it.text.lowercase().contains(q) || it.senderName.lowercase().contains(q) }
        }
    }

    val otherUser = if (chat.type == ChatType.private) {
        val oid = chat.memberIds.firstOrNull { it != me.id }
        state.persisted.users.find { it.id == oid }
    } else null
    val title = when {
        chat.type == ChatType.saved -> "الرسائل المحفوظة"
        otherUser != null -> state.displayNameForUser(otherUser)
        else -> chat.title
    }
    val subtitle = when {
        chat.type == ChatType.saved -> "مساحة خاصة متزامنة سحابياً"
        chat.type == ChatType.channel -> "${chat.memberIds.size.coerceAtLeast(1)} مشترك"
        chat.type == ChatType.group -> "${chat.memberIds.size.coerceAtLeast(1)} عضو"
        otherUser?.isBot == true -> "بوت"
        otherUser != null -> TimeUtils.formatLastSeenArabic(otherUser.lastSeen, otherUser.isOnline, state.persisted.privacy.hideLastSeen)
        else -> ""
    }
    val pinnedMsg = allMessages.find { it.id == chat.pinnedMessageId }
    val isMember = me.id in chat.memberIds || chat.ownerId == me.id || chat.type != ChatType.channel
    val canPostInChannel = chat.type != ChatType.channel || chat.ownerId == me.id || me.id in chat.adminIds || state.isDeveloper

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty() && !searchOpen) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Wallpaper Background
        val wallpaperStyle = state.persisted.wallpaperStyle
        val customPath = state.persisted.customWallpaperPath
        if (!customPath.isNullOrBlank()) {
            AsyncImage(
                model = customPath,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(Modifier.fillMaxSize().background(colors.bg.copy(alpha = 0.42f)))
        } else if (wallpaperStyle == WallpaperStyle.sumer) {
            Image(
                painter = painterResource(
                    id = if (colors.isDark) R.drawable.img_wallpaper_dark else R.drawable.img_wallpaper_light
                ),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(if (colors.isDark) 0.40f else 0.55f)
            )
            Box(Modifier.fillMaxSize().background(colors.bg.copy(alpha = 0.34f)))
        } else {
            val brush = when (wallpaperStyle) {
                WallpaperStyle.aurora -> Brush.verticalGradient(
                    if (colors.isDark) listOf(Color(0xFF0A1F33), Color(0xFF0F2B42), Color(0xFF081222))
                    else listOf(Color(0xFFCFFAFE), Color(0xFFE0F2FE), Color(0xFFEEF2FF))
                )
                WallpaperStyle.midnight -> Brush.verticalGradient(listOf(Color(0xFF020617), Color(0xFF0F172A)))
                else -> Brush.verticalGradient(listOf(colors.bg, colors.surface))
            }
            Box(Modifier.fillMaxSize().background(brush))
        }

        Column(modifier = Modifier.fillMaxSize()) {
            // Pure iOS Liquid Glass Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.glassBgStrong.copy(alpha = if (colors.isDark) 0.86f else 0.92f))
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassCircleButton(
                        onClick = onBack,
                        contentDescription = "رجوع",
                        testTag = "chat_back_button"
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = colors.text, modifier = Modifier.size(19.dp))
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onOpenProfile() }
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                            .testTag("chat_header_profile"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SumerAvatar(
                            name = title,
                            imageUrl = otherUser?.avatarUrl ?: chat.avatarUrl,
                            gradient = otherUser?.avatarGradient ?: chat.avatarGradient,
                            size = 42.dp,
                            kind = when (chat.type) {
                                ChatType.saved -> "saved"
                                ChatType.channel -> "channel"
                                ChatType.group -> "group"
                                ChatType.private -> "user"
                            },
                            isOnline = otherUser?.isOnline == true && !state.persisted.privacy.hideLastSeen
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                AppleEmojiText(
                                    text = title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.text,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                VerifiedBadgeIcon(otherUser?.badge ?: chat.badge, size = 14.dp)
                            }
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (otherUser?.isOnline == true) colors.accent else colors.textMuted,
                                maxLines = 1
                            )
                        }
                    }

                    GlassCircleButton(
                        onClick = { searchOpen = !searchOpen; if (!searchOpen) searchQuery = "" },
                        contentDescription = "بحث في المحادثة",
                        testTag = "chat_search_button"
                    ) {
                        Icon(
                            imageVector = if (searchOpen) Icons.Rounded.Close else Icons.Rounded.Search,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    GlassCircleButton(
                        onClick = onToggleMute,
                        contentDescription = "كتم أو تفعيل الصوت",
                        testTag = "chat_mute_button"
                    ) {
                        Icon(
                            imageVector = if (chat.isMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // In-chat Search bar
                AnimatedVisibility(visible = searchOpen) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("بحث داخل المحادثة...", color = colors.textMuted, fontSize = 13.sp) },
                        singleLine = true,
                        shape = CircleShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.glassBorderBright,
                            unfocusedBorderColor = colors.glassBorder,
                            focusedContainerColor = colors.glassBg,
                            unfocusedContainerColor = colors.glassBg
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                // Pinned message bar
                if (pinnedMsg != null && !searchOpen) {
                    HorizontalDivider(color = colors.hairline)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.PushPin, contentDescription = null, tint = colors.accent, modifier = Modifier.size(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("رسالة مثبتة", color = colors.accent, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                            AppleEmojiText(
                                text = pinnedMsg.text.ifBlank { pinnedMsg.kind.name },
                                color = colors.text,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { onPinMessage(null) }) {
                            Icon(Icons.Rounded.Close, contentDescription = "إزالة التثبيت", tint = colors.textMuted, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            // Messages List
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (messages.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = RoundedCornerShape(26.dp),
                                color = colors.glassBgStrong,
                                border = BorderStroke(0.9.dp, colors.glassBorderBright)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 22.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(CircleShape)
                                            .background(colors.accentSoft),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = null, tint = colors.accent, modifier = Modifier.size(26.dp))
                                    }
                                    Text("لا توجد رسائل بعد", style = MaterialTheme.typography.titleSmall, color = colors.text, fontWeight = FontWeight.SemiBold)
                                    Text("ابدأ المحادثة بإرسال رسالة أو ملصق!", style = MaterialTheme.typography.bodySmall, color = colors.textMuted)
                                }
                            }
                        }
                    }
                } else {
                    itemsIndexed(messages, key = { _, m -> m.id }) { idx, msg ->
                        val prev = messages.getOrNull(idx - 1)
                        val showDate = prev == null || TimeUtils.formatDateSeparator(prev.createdAt) != TimeUtils.formatDateSeparator(msg.createdAt)
                        if (showDate) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = colors.glassBgStrong,
                                    border = BorderStroke(0.7.dp, colors.glassBorder)
                                ) {
                                    Text(
                                        text = TimeUtils.formatDateSeparator(msg.createdAt),
                                        color = colors.textMuted,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        val isOut = msg.senderId == me.id && chat.type != ChatType.channel
                        val bubbleShape = when (state.persisted.bubbleStyle) {
                            BubbleStyle.rounded -> RoundedCornerShape(24.dp)
                            BubbleStyle.classic -> RoundedCornerShape(12.dp)
                            BubbleStyle.ios -> RoundedCornerShape(
                                topStart = 20.dp,
                                topEnd = 20.dp,
                                bottomStart = if (isOut) 20.dp else 4.dp,
                                bottomEnd = if (isOut) 4.dp else 20.dp
                            )
                        }

                        SwipeToReplyBubble(
                            onSwipeReply = { replyTarget = msg }
                        ) {
                            MessageBubbleRow(
                                msg = msg,
                                isOut = isOut,
                                showSender = chat.type != ChatType.private && !isOut,
                                shape = bubbleShape,
                                fontSizeSp = state.persisted.fontSizeSp,
                                myUserId = me.id,
                                activeAudioTrackId = state.activeAudioTrack?.id,
                                isAudioPlaying = state.isAudioPlaying,
                                onPlayAudio = onPlayAudio,
                                onLongClick = { contextMessage = msg },
                                onReact = { emoji -> onReactMessage(msg.id, emoji) },
                                onBotButtonClick = onBotButtonClick,
                                onVotePoll = { optId -> onVotePoll(msg.id, optId) },
                                onOpenImage = onOpenImage,
                                onViewGift = onViewGift
                            )
                        }
                    }
                }
            }

            // Frosted Glass Bottom Composer
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.glassBgStrong.copy(alpha = if (colors.isDark) 0.88f else 0.94f))
                    .imePadding()
                    .navigationBarsPadding()
            ) {
                if (!isMember) {
                    Button(
                        onClick = onJoinChannel,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .height(48.dp)
                            .testTag("chat_join_channel_button")
                    ) {
                        Text("انضمام إلى القناة", color = Color.White, style = MaterialTheme.typography.titleSmall)
                    }
                } else if (!canPostInChannel) {
                    Text(
                        text = if (chat.isMuted) "القناة مكتومة · اضغط لتفعيل الإشعارات" else "النشر متاح لمشرفي القناة فقط",
                        color = colors.textMuted,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleMute() }
                            .padding(vertical = 14.dp),
                        textAlign = TextAlign.Center
                    )
                } else {
                    // Reply / Edit preview bar
                    AnimatedVisibility(visible = replyTarget != null || editingMessage != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(colors.accentSoft)
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (editingMessage != null) Icons.Rounded.Edit else Icons.AutoMirrored.Rounded.Reply,
                                contentDescription = null,
                                tint = colors.accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (editingMessage != null) "تعديل الرسالة" else "رد على ${replyTarget?.senderName ?: ""}",
                                    color = colors.accent,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                AppleEmojiText(
                                    text = (editingMessage?.text ?: replyTarget?.text).orEmpty().ifBlank { "وسائط" },
                                    color = colors.text,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(onClick = { replyTarget = null; editingMessage = null; input = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "إلغاء", tint = colors.textMuted, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    if (state.isRecordingVoice) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(onClick = { onStopVoiceRecord(false) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "إلغاء التسجيل", tint = colors.danger)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(Modifier.size(10.dp).clip(CircleShape).background(colors.danger))
                                Text(
                                    text = "جاري التسجيل... ${TimeUtils.formatDuration(state.recordingDurationSec)}",
                                    color = colors.text,
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                            IconButton(
                                onClick = { onStopVoiceRecord(true) },
                                modifier = Modifier.testTag("chat_voice_send_button")
                            ) {
                                Box(Modifier.size(40.dp).clip(CircleShape).background(colors.accent), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Stop, contentDescription = "إرسال الصوت", tint = Color.White)
                                }
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            IconButton(
                                onClick = { emojiPanelOpen = !emojiPanelOpen },
                                modifier = Modifier.testTag("chat_emoji_toggle")
                            ) {
                                Icon(
                                    Icons.Rounded.SentimentSatisfied,
                                    contentDescription = "إيموجي وملصقات",
                                    tint = if (emojiPanelOpen) colors.accent else colors.textMuted
                                )
                            }
                            OutlinedTextField(
                                value = input,
                                onValueChange = { input = it },
                                placeholder = { Text("اكتب رسالة...", color = colors.textMuted, fontSize = 14.sp) },
                                maxLines = 4,
                                shape = RoundedCornerShape(24.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = colors.glassBorderBright,
                                    unfocusedBorderColor = colors.glassBorder,
                                    focusedContainerColor = colors.surface.copy(alpha = 0.72f),
                                    unfocusedContainerColor = colors.surface.copy(alpha = 0.52f),
                                    focusedTextColor = colors.text,
                                    unfocusedTextColor = colors.text
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("chat_message_input")
                            )
                            IconButton(
                                onClick = { attachSheetOpen = true },
                                modifier = Modifier.testTag("chat_attach_button")
                            ) {
                                Icon(Icons.Rounded.AttachFile, contentDescription = "إرفاق", tint = colors.textMuted)
                            }
                            if (input.isNotBlank()) {
                                IconButton(
                                    onClick = {
                                        val txt = input.trim()
                                        if (editingMessage != null) {
                                            onEditMessage(editingMessage!!.id, txt)
                                            editingMessage = null
                                        } else {
                                            onSendText(txt, replyTarget)
                                            replyTarget = null
                                        }
                                        input = ""
                                    },
                                    modifier = Modifier.testTag("chat_send_button")
                                ) {
                                    Box(Modifier.size(40.dp).clip(CircleShape).background(colors.accent), contentAlignment = Alignment.Center) {
                                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "إرسال", tint = Color.White, modifier = Modifier.size(18.dp))
                                    }
                                }
                            } else {
                                IconButton(
                                    onClick = onStartVoiceRecord,
                                    modifier = Modifier.testTag("chat_mic_button")
                                ) {
                                    Box(Modifier.size(40.dp).clip(CircleShape).background(colors.accent), contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.Mic, contentDescription = "تسجيل رسالة صوتية", tint = Color.White, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }

                    // Apple Emoji + Stickers + Sticker Studio Panel
                    AnimatedVisibility(visible = emojiPanelOpen) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(276.dp)
                                .background(colors.surface.copy(alpha = 0.96f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CatalogData.EMOJI_CATEGORIES.forEachIndexed { idx, cat ->
                                    val selected = emojiCategoryIdx == idx
                                    Surface(
                                        shape = CircleShape,
                                        color = if (selected) colors.accentSoft else Color.Transparent,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clickable { emojiCategoryIdx = idx }
                                    ) {
                                        Box(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), contentAlignment = Alignment.Center) {
                                            AppleEmojiGlyph(emoji = cat.icon, size = 18.dp)
                                        }
                                    }
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = if (emojiCategoryIdx == -1) colors.accentSoft else Color.Transparent,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable { emojiCategoryIdx = -1 }
                                        .testTag("stickers_tab_btn")
                                ) {
                                    Text(
                                        "ملصقات",
                                        color = colors.accent,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = if (emojiCategoryIdx == -2) colors.accent else colors.glassBgStrong,
                                    border = BorderStroke(0.8.dp, colors.glassBorderBright),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable { emojiCategoryIdx = -2 }
                                        .testTag("sticker_studio_tab_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = if (emojiCategoryIdx == -2) Color.White else colors.accent,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            "استوديو الملصقات",
                                            color = if (emojiCategoryIdx == -2) Color.White else colors.accent,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }

                            when (emojiCategoryIdx) {
                                -1 -> {
                                    LazyVerticalGrid(
                                        columns = GridCells.Fixed(4),
                                        contentPadding = PaddingValues(10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        items(state.persisted.stickers, key = { it.id }) { stk ->
                                            Surface(
                                                shape = RoundedCornerShape(16.dp),
                                                color = colors.glassBgStrong,
                                                border = BorderStroke(0.7.dp, colors.glassBorder),
                                                modifier = Modifier.clickable { onSendSticker(stk); emojiPanelOpen = false }
                                            ) {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                                    modifier = Modifier.padding(8.dp)
                                                ) {
                                                    if (!stk.imageUrl.isNullOrBlank()) {
                                                        AsyncImage(
                                                            model = stk.imageUrl,
                                                            contentDescription = stk.label,
                                                            contentScale = ContentScale.Fit,
                                                            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(8.dp))
                                                        )
                                                    } else {
                                                        AppleEmojiGlyph(emoji = stk.emoji, size = 30.dp)
                                                    }
                                                    Text(stk.label, style = MaterialTheme.typography.labelSmall, color = colors.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                }
                                            }
                                        }
                                    }
                                }

                                -2 -> {
                                    // Sticker Studio: Create custom pack sticker from image + emoji + label
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 14.dp, vertical = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            "إنشاء حزمة ملصقات مخصصة",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = colors.text,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            OutlinedTextField(
                                                value = studioPackName,
                                                onValueChange = { studioPackName = it },
                                                label = { Text("اسم الحزمة", fontSize = 11.sp) },
                                                singleLine = true,
                                                shape = RoundedCornerShape(14.dp),
                                                modifier = Modifier.weight(1.3f)
                                            )
                                            OutlinedTextField(
                                                value = studioEmoji,
                                                onValueChange = { studioEmoji = it },
                                                label = { Text("إيموجي", fontSize = 11.sp) },
                                                singleLine = true,
                                                shape = RoundedCornerShape(14.dp),
                                                modifier = Modifier.weight(0.7f)
                                            )
                                        }
                                        OutlinedTextField(
                                            value = studioLabel,
                                            onValueChange = { studioLabel = it },
                                            label = { Text("عنوان قصير للملصق", fontSize = 11.sp) },
                                            singleLine = true,
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            OutlinedButton(
                                                onClick = onPickStickerImage,
                                                shape = CircleShape,
                                                modifier = Modifier.weight(1f).testTag("sticker_studio_pick_image")
                                            ) {
                                                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(5.dp))
                                                Text(if (!pickedStickerImagePath.isNullOrBlank()) "تم اختيار صورة" else "اختر صورة", maxLines = 1)
                                            }
                                            Button(
                                                onClick = {
                                                    val lbl = studioLabel.trim().ifBlank { studioEmoji }
                                                    onCreateCustomSticker(studioPackName.trim(), studioEmoji.trim().ifBlank { "✨" }, lbl, pickedStickerImagePath)
                                                    studioLabel = ""
                                                    onClearPickedStickerImage()
                                                    emojiCategoryIdx = -1
                                                },
                                                shape = CircleShape,
                                                colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                                                modifier = Modifier.weight(1f).testTag("sticker_studio_save_btn")
                                            ) {
                                                Text("حفظ ونشر", color = Color.White)
                                            }
                                        }
                                    }
                                }

                                else -> {
                                    val cat = CatalogData.EMOJI_CATEGORIES.getOrElse(emojiCategoryIdx) { CatalogData.EMOJI_CATEGORIES.first() }
                                    LazyVerticalGrid(
                                        columns = GridCells.Fixed(7),
                                        contentPadding = PaddingValues(8.dp)
                                    ) {
                                        items(cat.emojis) { emoji ->
                                            Box(
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .clip(CircleShape)
                                                    .clickable { input += emoji },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                AppleEmojiGlyph(emoji = emoji, size = 25.dp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Attachment sheet (Photo, Video, Poll, Location, Voice)
        if (attachSheetOpen) {
            ModalBottomSheet(
                onDismissRequest = { attachSheetOpen = false },
                containerColor = colors.glassBgStrong.copy(alpha = 0.96f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 18.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    AttachOption(Icons.Rounded.Image, "صورة", colors.accent) {
                        attachSheetOpen = false; onPickImage()
                    }
                    AttachOption(Icons.Rounded.Videocam, "فيديو", Color(0xFFFF375F)) {
                        attachSheetOpen = false; onPickVideo()
                    }
                    AttachOption(Icons.Rounded.Poll, "استطلاع", Color(0xFF5E5CE6)) {
                        attachSheetOpen = false; pollDialogOpen = true
                    }
                    AttachOption(Icons.Rounded.LocationOn, "موقع", Color(0xFF30D158)) {
                        attachSheetOpen = false; onSendLocation()
                    }
                    AttachOption(Icons.Rounded.Mic, "صوتية", Color(0xFFFF9F0A)) {
                        attachSheetOpen = false; onStartVoiceRecord()
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }

        // Poll creation dialog
        if (pollDialogOpen) {
            var q by remember { mutableStateOf("") }
            var o1 by remember { mutableStateOf("") }
            var o2 by remember { mutableStateOf("") }
            var o3 by remember { mutableStateOf("") }
            AlertDialog(
                onDismissRequest = { pollDialogOpen = false },
                containerColor = colors.surface,
                shape = RoundedCornerShape(26.dp),
                title = { Text("إنشاء استطلاع جديد", color = colors.text, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = q, onValueChange = { q = it }, label = { Text("السؤال") }, singleLine = true, shape = RoundedCornerShape(14.dp))
                        OutlinedTextField(value = o1, onValueChange = { o1 = it }, label = { Text("الخيار الأول") }, singleLine = true, shape = RoundedCornerShape(14.dp))
                        OutlinedTextField(value = o2, onValueChange = { o2 = it }, label = { Text("الخيار الثاني") }, singleLine = true, shape = RoundedCornerShape(14.dp))
                        OutlinedTextField(value = o3, onValueChange = { o3 = it }, label = { Text("الخيار الثالث (اختياري)") }, singleLine = true, shape = RoundedCornerShape(14.dp))
                    }
                },
                confirmButton = {
                    Button(
                        shape = CircleShape,
                        onClick = {
                            val opts = listOf(o1, o2, o3).filter { it.isNotBlank() }.mapIndexed { i, lbl ->
                                PollOption("opt-$i", lbl.trim())
                            }
                            if (q.isNotBlank() && opts.size >= 2) {
                                onSendPoll(PollData("poll-${UUID.randomUUID().toString().take(6)}", q.trim(), opts))
                                pollDialogOpen = false
                            }
                        }
                    ) { Text("نشر الاستطلاع") }
                },
                dismissButton = {
                    TextButton(onClick = { pollDialogOpen = false }) { Text("إلغاء") }
                }
            )
        }

        // Message context sheet with Apple Emoji reactions
        contextMessage?.let { msg ->
            ModalBottomSheet(
                onDismissRequest = { contextMessage = null },
                containerColor = colors.glassBgStrong.copy(alpha = 0.96f)
            ) {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        CatalogData.QUICK_REACTIONS.forEach { emoji ->
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(colors.accentSoft)
                                    .clickable { onReactMessage(msg.id, emoji); contextMessage = null },
                                contentAlignment = Alignment.Center
                            ) {
                                AppleEmojiGlyph(emoji = emoji, size = 23.dp)
                            }
                        }
                    }
                    HorizontalDivider(color = colors.hairline, modifier = Modifier.padding(vertical = 12.dp))
                    ContextAction(Icons.AutoMirrored.Rounded.Reply, "رد", colors.text) {
                        replyTarget = msg; contextMessage = null
                    }
                    if (msg.text.isNotBlank()) {
                        ContextAction(Icons.Rounded.ContentCopy, "نسخ النص", colors.text) {
                            clipboard.setText(AnnotatedString(msg.text))
                            onNotify("تم نسخ الرسالة")
                            contextMessage = null
                        }
                    }
                    ContextAction(Icons.AutoMirrored.Rounded.Forward, "إعادة توجيه", colors.text) {
                        onForwardMessage(msg); contextMessage = null
                    }
                    ContextAction(Icons.Rounded.PushPin, if (chat.pinnedMessageId == msg.id) "إلغاء التثبيت" else "تثبيت", colors.accent) {
                        onPinMessage(if (chat.pinnedMessageId == msg.id) null else msg.id); contextMessage = null
                    }
                    if (msg.senderId == me.id && msg.kind == MessageKind.text) {
                        ContextAction(Icons.Rounded.Edit, "تعديل", colors.accent) {
                            editingMessage = msg; input = msg.text; contextMessage = null
                        }
                    }
                    if (msg.senderId == me.id || state.isDeveloper) {
                        ContextAction(Icons.Rounded.Delete, "حذف", colors.danger) {
                            onDeleteMessage(msg.id); contextMessage = null
                        }
                    } else {
                        ContextAction(Icons.Rounded.Flag, "إبلاغ عن الرسالة", colors.danger) {
                            onReportMessage(msg, "رسالة مخالفة")
                            contextMessage = null
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun SwipeToReplyBubble(
    onSwipeReply: () -> Unit,
    content: @Composable () -> Unit
) {
    val colors = LocalSumerColors.current
    val scope = rememberCoroutineScope()
    val offsetX = remember { Animatable(0f) }

    Box(modifier = Modifier.fillMaxWidth()) {
        if (offsetX.value > 18f) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 10.dp)
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(colors.accentSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.Reply,
                    contentDescription = "رد",
                    tint = colors.accent,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Box(
            modifier = Modifier
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (offsetX.value > 72f) {
                                onSwipeReply()
                            }
                            scope.launch {
                                offsetX.animateTo(0f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
                            }
                        },
                        onDragCancel = {
                            scope.launch { offsetX.animateTo(0f) }
                        },
                        onHorizontalDrag = { _, dragAmount ->
                            val next = (offsetX.value + dragAmount).coerceIn(0f, 110f)
                            scope.launch { offsetX.snapTo(next) }
                        }
                    )
                }
        ) {
            content()
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MessageBubbleRow(
    msg: SGMessage,
    isOut: Boolean,
    showSender: Boolean,
    shape: RoundedCornerShape,
    fontSizeSp: Float,
    myUserId: String,
    activeAudioTrackId: String?,
    isAudioPlaying: Boolean,
    onPlayAudio: (AudioTrack) -> Unit,
    onLongClick: () -> Unit,
    onReact: (String) -> Unit,
    onBotButtonClick: (String, String) -> Unit,
    onVotePoll: (String) -> Unit,
    onOpenImage: (String) -> Unit,
    onViewGift: (GiftCardData) -> Unit
) {
    val colors = LocalSumerColors.current
    val bgColor = if (isOut) colors.bubbleOut else colors.bubbleIn
    val textColor = if (isOut) colors.bubbleOutText else colors.text

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isOut) Alignment.End else Alignment.Start
    ) {
        when {
            msg.giftCard != null -> {
                GiftCertificateBubbleCard(
                    giftCard = msg.giftCard,
                    isOutgoing = isOut,
                    onViewGift = { onViewGift(msg.giftCard) },
                    modifier = Modifier.combinedClickable(onClick = { onViewGift(msg.giftCard) }, onLongClick = onLongClick)
                )
            }

            msg.kind == MessageKind.sticker -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .combinedClickable(onClick = {}, onLongClick = onLongClick)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    if (!msg.mediaUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = msg.mediaUrl,
                            contentDescription = msg.stickerLabel ?: "ملصق",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(128.dp).clip(RoundedCornerShape(16.dp))
                        )
                    } else {
                        AppleEmojiGlyph(emoji = msg.stickerEmoji ?: "✨", size = 76.dp)
                    }
                    if (!msg.stickerLabel.isNullOrBlank()) {
                        Text(msg.stickerLabel, style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
                    }
                }
            }

            else -> {
                val bubbleBrush = if (isOut) {
                    Brush.linearGradient(
                        listOf(
                            colors.accent.copy(alpha = if (colors.isDark) 0.94f else 0.98f),
                            bgColor
                        )
                    )
                } else {
                    Brush.linearGradient(listOf(bgColor, bgColor))
                }
                Surface(
                    shape = shape,
                    color = Color.Transparent,
                    border = BorderStroke(
                        width = 0.5.dp,
                        color = Color.White.copy(alpha = if (isOut) 0.24f else if (colors.isDark) 0.14f else 0.65f)
                    ),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .widthIn(max = 316.dp)
                        .clip(shape)
                        .background(bubbleBrush)
                        .combinedClickable(onClick = {}, onLongClick = onLongClick)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        if (showSender) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(msg.senderName, color = colors.accent, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                VerifiedBadgeIcon(msg.senderBadge, size = 13.dp)
                            }
                        }
                        if (!msg.forwardedFrom.isNullOrBlank()) {
                            Text("مُعاد توجيهها من ${msg.forwardedFrom}", color = colors.accent, style = MaterialTheme.typography.labelSmall)
                        }
                        if (!msg.replyToSender.isNullOrBlank()) {
                            Surface(shape = RoundedCornerShape(10.dp), color = colors.accent.copy(alpha = 0.14f), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                                    Text(msg.replyToSender, color = colors.accent, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    AppleEmojiText(
                                        text = msg.replyToText.orEmpty(),
                                        color = textColor.copy(alpha = 0.82f),
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        // Uncropped Media Image / Video
                        if ((msg.kind == MessageKind.image || msg.kind == MessageKind.video) && !msg.mediaUrl.isNullOrBlank()) {
                            val resId = resolveDrawableRes(msg.mediaUrl)
                            val isVid = msg.kind == MessageKind.video || isVideoMediaUrl(msg.mediaUrl)
                            if (resId != null) {
                                Image(
                                    painter = painterResource(id = resId),
                                    contentDescription = "صورة",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(220.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color.Black.copy(alpha = 0.18f))
                                        .clickable { onOpenImage(msg.mediaUrl) }
                                )
                            } else {
                                UncroppedMediaBox(
                                    mediaUrl = msg.mediaUrl,
                                    isVideo = isVid,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenImage(msg.mediaUrl) }
                                )
                            }
                        }

                        // Voice note bubble with waveform
                        if (msg.kind == MessageKind.voice && !msg.mediaUrl.isNullOrBlank()) {
                            val isThisPlaying = activeAudioTrackId == msg.id && isAudioPlaying
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(vertical = 2.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        onPlayAudio(AudioTrack(msg.id, msg.mediaUrl, "رسالة صوتية", msg.senderName, msg.voiceDuration ?: 0, isVoice = true))
                                    }
                                ) {
                                    Box(Modifier.size(38.dp).clip(CircleShape).background(colors.accent), contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (isThisPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = "تشغيل الصوت",
                                            tint = Color.White
                                        )
                                    }
                                }
                                Column {
                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                                        val bars = listOf(8, 16, 22, 14, 24, 18, 12, 20, 26, 15, 19, 11, 22, 14, 18, 10)
                                        bars.forEach { h ->
                                            Box(
                                                Modifier
                                                    .width(3.dp)
                                                    .height(h.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isThisPlaying) colors.accent else textColor.copy(alpha = 0.45f))
                                            )
                                        }
                                    }
                                    Text(TimeUtils.formatDuration(msg.voiceDuration), style = MaterialTheme.typography.labelSmall, color = textColor.copy(alpha = 0.7f))
                                }
                            }
                        }

                        // Location card
                        if (msg.kind == MessageKind.location) {
                            Surface(shape = RoundedCornerShape(12.dp), color = colors.accent.copy(alpha = 0.14f)) {
                                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = Color(0xFF30D158))
                                    Column {
                                        Text("موقع جغرافي", style = MaterialTheme.typography.labelLarge, color = textColor)
                                        Text("${msg.latitude ?: 33.3152}, ${msg.longitude ?: 44.3661}", style = MaterialTheme.typography.labelSmall, color = textColor.copy(alpha = 0.75f))
                                    }
                                }
                            }
                        }

                        // Interactive Poll
                        msg.poll?.let { poll ->
                            val totalVotes = poll.options.sumOf { it.voterIds.size }.coerceAtLeast(1)
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.Poll, contentDescription = null, tint = colors.accent, modifier = Modifier.size(16.dp))
                                    AppleEmojiText(poll.question, color = textColor, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                }
                                poll.options.forEach { opt ->
                                    val voted = myUserId in opt.voterIds
                                    val pct = (opt.voterIds.size * 100) / totalVotes
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (voted) colors.accent.copy(alpha = 0.25f) else Color.Black.copy(alpha = 0.12f),
                                        border = BorderStroke(1.dp, if (voted) colors.accent else Color.Transparent),
                                        modifier = Modifier.fillMaxWidth().clickable { onVotePoll(opt.id) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            AppleEmojiText(opt.label, color = textColor, style = MaterialTheme.typography.bodySmall)
                                            Text("$pct%", color = colors.accent, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        if (msg.text.isNotBlank() && msg.kind != MessageKind.voice) {
                            AppleEmojiText(
                                text = msg.text,
                                color = textColor,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = fontSizeSp.sp,
                                    lineHeight = (fontSizeSp + 6f).sp
                                )
                            )
                        }

                        // Footer timestamp & read ticks (✓ / ✓✓)
                        Row(
                            modifier = Modifier.align(Alignment.End),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (msg.isEdited) {
                                Text("معدلة", color = textColor.copy(alpha = 0.6f), fontSize = 10.sp)
                            }
                            Text(TimeUtils.formatTime12h(msg.createdAt), color = textColor.copy(alpha = 0.65f), fontSize = 10.sp)
                            if (isOut) {
                                val read = msg.deliveryStatus == "read"
                                Icon(
                                    imageVector = if (read) Icons.Rounded.DoneAll else Icons.Rounded.Done,
                                    contentDescription = if (read) "مقروءة" else "مرسلة",
                                    tint = if (read) (if (colors.isDark) Color(0xFF64D2FF) else colors.accent) else textColor.copy(alpha = 0.6f),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }

                // Inline bot buttons
                if (msg.inlineButtons.isNotEmpty()) {
                    Column(
                        modifier = Modifier.widthIn(max = 316.dp).padding(top = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        msg.inlineButtons.forEach { btn ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colors.glassBgStrong,
                                border = BorderStroke(0.9.dp, colors.accent.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onBotButtonClick(btn.action, btn.label) }
                                    .testTag("bot_btn_${btn.action}")
                            ) {
                                AppleEmojiText(
                                    text = btn.label,
                                    color = colors.accent,
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }

        // Apple Emoji Reactions row
        if (msg.reactions.isNotEmpty()) {
            Row(
                modifier = Modifier.padding(top = 3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                msg.reactions.forEach { r ->
                    val mine = myUserId in r.userIds
                    Surface(
                        shape = CircleShape,
                        color = if (mine) colors.accentSoft else colors.glassBgStrong,
                        border = BorderStroke(0.9.dp, if (mine) colors.accent else colors.glassBorder),
                        modifier = Modifier.clickable { onReact(r.emoji) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            AppleEmojiGlyph(emoji = r.emoji, size = 14.dp)
                            Text(r.userIds.size.toString(), color = colors.text, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AttachOption(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable { onClick() }
            .padding(6.dp)
    ) {
        Box(
            modifier = Modifier.size(52.dp).clip(CircleShape).background(tint.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(25.dp))
        }
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun ContextAction(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(21.dp))
        Text(label, color = tint, style = MaterialTheme.typography.titleSmall)
    }
}
