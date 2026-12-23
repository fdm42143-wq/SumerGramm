package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.PermMedia
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.*
import com.example.ui.SumerGramUiState
import com.example.ui.components.AnimatedGiftArtwork
import com.example.ui.components.AppleEmojiGlyph
import com.example.ui.components.AppleEmojiText
import com.example.ui.components.GlassCircleButton
import com.example.ui.components.IosGroupedCard
import com.example.ui.components.SumerAvatar
import com.example.ui.components.VerifiedBadgeIcon
import com.example.ui.components.resolveDrawableRes
import com.example.ui.theme.LocalSumerColors
import com.example.ui.theme.ambientGlassBackdrop
import com.example.ui.theme.avatarGradientBrush

@Composable
fun ProfileScreen(
    isSelf: Boolean,
    targetUser: SGUser? = null,
    targetChat: SGChat? = null,
    state: SumerGramUiState,
    onBack: (() -> Unit)? = null,
    onMessage: (() -> Unit)? = null,
    onToggleMute: (() -> Unit)? = null,
    onToggleBlock: (() -> Unit)? = null,
    onLeaveChannel: (() -> Unit)? = null,
    onSearchInChat: (() -> Unit)? = null,
    onOpenChannelManage: (() -> Unit)? = null,
    onOpenBotSettings: (() -> Unit)? = null,
    onOpenMedia: (String) -> Unit = {},
    onAddStory: () -> Unit,
    onPickAvatar: () -> Unit,
    onEditSelf: (name: String, username: String, bio: String, birthday: String?) -> Unit,
    onSendGift: (String, GiftCatalogItem, String) -> Boolean,
    onToggleGiftDisplay: (String) -> Unit,
    onWearGift: (String) -> Unit,
    onConvertGiftToStars: (String) -> Unit,
    onListGiftOnMarket: (UserGift, MarketCurrency, Double) -> Unit,
    onBuyMarketGift: (GiftMarketListing) -> Boolean,
    onUpgradeGift: (String) -> Unit = {},
    onReport: (targetType: String, targetId: String, reason: String) -> Unit = { _, _, _ -> },
    onOpenStory: (String) -> Unit,
    onNotify: (String) -> Unit
) {
    if (onBack != null) BackHandler { onBack() }

    val colors = LocalSumerColors.current
    val clipboard = LocalClipboardManager.current
    val me = state.currentUser ?: return
    val listState = rememberLazyListState()

    val user = if (isSelf) me else targetUser
    val title = when {
        targetChat?.type == ChatType.saved -> "الرسائل المحفوظة"
        user != null -> if (isSelf) user.name else state.displayNameForUser(user)
        targetChat != null -> targetChat.title
        else -> me.name
    }
    val username = user?.username ?: targetChat?.username
    val bio = user?.bio ?: targetChat?.description ?: ""
    val avatarUrl = user?.avatarUrl ?: targetChat?.avatarUrl
    val gradient = user?.avatarGradient ?: targetChat?.avatarGradient ?: "sky"
    val badge = user?.badge ?: targetChat?.badge ?: VerificationBadge.none
    val gifts = user?.gifts ?: targetChat?.gifts ?: emptyList()

    val stories = remember(state.persisted.stories, user?.id) {
        if (user == null) emptyList() else state.persisted.stories.filter { it.userId == user.id }
    }

    // Gather shared media & files from the relevant chat
    val relevantChat = remember(targetChat, user?.id, state.persisted.chats, isSelf, me.id) {
        targetChat ?: if (isSelf) {
            state.persisted.chats.find { it.type == ChatType.saved && it.ownerId == me.id }
        } else if (user != null) {
            state.persisted.chats.find { it.type == ChatType.private && user.id in it.memberIds && me.id in it.memberIds }
        } else null
    }
    val chatMessages = remember(relevantChat?.id, state.persisted.messages) {
        relevantChat?.let { state.messagesFor(it.id) } ?: emptyList()
    }
    val mediaMessages = remember(chatMessages) {
        chatMessages.filter {
            (it.kind == MessageKind.image || it.kind == MessageKind.video) && !it.mediaUrl.isNullOrBlank()
        }.reversed()
    }
    val fileMessages = remember(chatMessages) {
        chatMessages.filter {
            it.kind == MessageKind.file || it.kind == MessageKind.voice || it.kind == MessageKind.audio
        }.reversed()
    }
    val linkMessages = remember(chatMessages) {
        val urlRegex = Regex("""(https?://\S+|sg\.me/\S+)""")
        chatMessages.mapNotNull { m ->
            val match = urlRegex.find(m.text)?.value ?: return@mapNotNull null
            Triple(m.id, match, m.createdAt)
        }.reversed()
    }

    val isBlocked = user != null && user.id in state.persisted.privacy.blockedUserIds
    val canManageChannel = (targetChat?.type == ChatType.channel || targetChat?.type == ChatType.group) &&
        (targetChat.ownerId == me.id || me.id in targetChat.adminIds || state.isDeveloper)
    val canEditBot = user?.isBot == true && (user.botOwnerId == me.id || state.isDeveloper)

    var activeTab by remember { mutableStateOf("media") }
    var editOpen by remember { mutableStateOf(false) }
    var sendGiftOpen by remember { mutableStateOf(false) }
    var activeGift by remember { mutableStateOf<UserGift?>(null) }
    var moreMenuOpen by remember { mutableStateOf(false) }
    var reportOpen by remember { mutableStateOf(false) }

    // Interactive pull-down hero avatar expansion (works on ALL profiles: self, peer, channel, group, bot)
    var pullExpandProgress by remember { mutableFloatStateOf(0f) }
    val smoothExpand by animateFloatAsState(
        targetValue = pullExpandProgress.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.85f),
        label = "hero_expand"
    )
    val isCollapsed by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 180
        }
    }

    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < 0 && pullExpandProgress > 0f) {
                    val consumed = (-available.y / 420f).coerceAtMost(pullExpandProgress)
                    pullExpandProgress = (pullExpandProgress - consumed).coerceIn(0f, 1f)
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (available.y > 0 && listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0) {
                    pullExpandProgress = (pullExpandProgress + available.y / 420f).coerceIn(0f, 1f)
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ambientGlassBackdrop(colors))
            .nestedScroll(nestedScrollConnection)
    ) {
        val screenWidth = maxWidth
        val expandedHeroHeight = (screenWidth * 0.92f).coerceIn(300.dp, 460.dp)
        val avatarSize by animateDpAsState(
            targetValue = lerp(98.dp, expandedHeroHeight, smoothExpand),
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
            label = "avatar_size"
        )
        val avatarCorner by animateDpAsState(
            targetValue = lerp(49.dp, 0.dp, smoothExpand),
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
            label = "avatar_corner"
        )

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = if (isSelf) 100.dp else 36.dp)
        ) {
            // Interactive Expandable Liquid Glass Hero Header
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(colors.accent.copy(alpha = if (colors.isDark) 0.28f else 0.18f), Color.Transparent)
                            )
                        )
                        .pointerInput(Unit) {
                            detectVerticalDragGestures { _, dragAmount ->
                                if (listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0) {
                                    if (dragAmount > 0) {
                                        pullExpandProgress = (pullExpandProgress + dragAmount / 400f).coerceIn(0f, 1f)
                                    } else if (pullExpandProgress > 0f) {
                                        pullExpandProgress = (pullExpandProgress + dragAmount / 400f).coerceIn(0f, 1f)
                                    }
                                }
                            }
                        }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (smoothExpand < 0.3f) Modifier.statusBarsPadding() else Modifier),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (smoothExpand < 0.55f) {
                            Spacer(Modifier.height(54.dp))
                        }

                        // Morphing Avatar -> Full-Width Square Hero
                        Box(
                            modifier = Modifier
                                .then(
                                    if (smoothExpand > 0.15f) {
                                        Modifier.fillMaxWidth(0.32f + smoothExpand * 0.68f).height(avatarSize)
                                    } else {
                                        Modifier.size(avatarSize)
                                    }
                                )
                                .clip(RoundedCornerShape(avatarCorner))
                                .background(avatarGradientBrush(gradient))
                                .border(
                                    width = if (smoothExpand > 0.6f) 0.dp else 1.5.dp,
                                    color = Color.White.copy(alpha = 0.28f),
                                    shape = RoundedCornerShape(avatarCorner)
                                )
                                .clickable {
                                    pullExpandProgress = if (pullExpandProgress > 0.5f) 0f else 1f
                                }
                                .testTag("profile_hero_avatar"),
                            contentAlignment = Alignment.Center
                        ) {
                            val resId = resolveDrawableRes(avatarUrl)
                            when {
                                resId != null -> Image(
                                    painter = painterResource(id = resId),
                                    contentDescription = title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                !avatarUrl.isNullOrBlank() -> AsyncImage(
                                    model = avatarUrl,
                                    contentDescription = title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                else -> SumerAvatar(
                                    name = title,
                                    imageUrl = null,
                                    gradient = gradient,
                                    size = avatarSize,
                                    kind = when (targetChat?.type) {
                                        ChatType.saved -> "saved"
                                        ChatType.channel -> "channel"
                                        ChatType.group -> "group"
                                        else -> "user"
                                    }
                                )
                            }

                            // When expanded: Name & @username overlaid on translucent bottom scrim
                            if (smoothExpand > 0.5f) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .align(Alignment.BottomCenter)
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))
                                            )
                                        )
                                        .padding(horizontal = 20.dp, vertical = 18.dp)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            AppleEmojiText(
                                                text = title,
                                                color = Color.White,
                                                style = MaterialTheme.typography.headlineSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            VerifiedBadgeIcon(badge, size = 20.dp)
                                        }
                                        if (!username.isNullOrBlank()) {
                                            Text(
                                                "@$username",
                                                color = Color.White.copy(alpha = 0.85f),
                                                style = MaterialTheme.typography.bodyMedium,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }

                            if (isSelf && smoothExpand < 0.5f) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(2.dp)
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(colors.accent)
                                        .border(2.dp, colors.bg, CircleShape)
                                        .clickable { onPickAvatar() }
                                        .testTag("profile_avatar_pick"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.CameraAlt, contentDescription = "تغيير الصورة", tint = Color.White, modifier = Modifier.size(15.dp))
                                }
                            }
                        }

                        // Collapsed metadata under circular avatar
                        AnimatedVisibility(visible = smoothExpand <= 0.5f) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp, start = 16.dp, end = 16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    AppleEmojiText(
                                        text = title,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = colors.text,
                                        fontWeight = FontWeight.Bold
                                    )
                                    VerifiedBadgeIcon(badge, size = 20.dp)
                                    if (user?.isPremium == true) {
                                        Icon(Icons.Rounded.Star, contentDescription = "مميز", tint = Color(0xFFFFD60A), modifier = Modifier.size(18.dp))
                                    }
                                }

                                if (!username.isNullOrBlank()) {
                                    Surface(
                                        shape = CircleShape,
                                        color = colors.glassBgStrong,
                                        border = BorderStroke(0.9.dp, colors.glassBorderBright),
                                        modifier = Modifier.clickable {
                                            clipboard.setText(AnnotatedString("sg.me/$username"))
                                            onNotify("تم نسخ الرابط sg.me/$username")
                                        }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                "@$username",
                                                color = colors.accent,
                                                style = MaterialTheme.typography.labelLarge,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Icon(Icons.Rounded.ContentCopy, contentDescription = "نسخ", tint = colors.accent, modifier = Modifier.size(13.dp))
                                        }
                                    }
                                }

                                if (bio.isNotBlank()) {
                                    AppleEmojiText(
                                        text = bio,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textMuted,
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                }
                            }
                        }

                        // 4 Equal Frosted Glass Action Capsules
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (isSelf) {
                                ProfilePillAction(Icons.Rounded.Add, "قصة", colors.accent, Modifier.weight(1f), onAddStory)
                                ProfilePillAction(Icons.Rounded.Edit, "تعديل", colors.text, Modifier.weight(1f)) { editOpen = true }
                                ProfilePillAction(Icons.Rounded.CardGiftcard, "الهدايا", Color(0xFFFF9F0A), Modifier.weight(1f)) { sendGiftOpen = true }
                                ProfilePillAction(Icons.Rounded.Share, "مشاركة", colors.accent, Modifier.weight(1f)) {
                                    val link = "sg.me/${me.username}"
                                    clipboard.setText(AnnotatedString(link))
                                    onNotify("تم نسخ رابط حسابك $link")
                                }
                            } else {
                                if (onMessage != null) {
                                    ProfilePillAction(Icons.Rounded.ChatBubble, "رسالة", colors.accent, Modifier.weight(1f), onMessage)
                                } else {
                                    ProfilePillAction(Icons.Rounded.Share, "مشاركة", colors.accent, Modifier.weight(1f)) {
                                        val handle = username ?: targetChat?.inviteCode ?: targetChat?.id.orEmpty()
                                        val link = if (username != null) "sg.me/$username" else "sg.me/+$handle"
                                        clipboard.setText(AnnotatedString(link))
                                        onNotify("تم نسخ الرابط $link")
                                    }
                                }
                                if (onToggleMute != null) {
                                    ProfilePillAction(
                                        if (targetChat?.isMuted == true) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                                        if (targetChat?.isMuted == true) "تفعيل" else "كتم",
                                        colors.text,
                                        Modifier.weight(1f),
                                        onToggleMute
                                    )
                                } else if (user != null) {
                                    ProfilePillAction(Icons.Rounded.CardGiftcard, "هدية", Color(0xFFFF9F0A), Modifier.weight(1f)) { sendGiftOpen = true }
                                }
                                if (onSearchInChat != null) {
                                    ProfilePillAction(Icons.Rounded.Search, "بحث", colors.text, Modifier.weight(1f), onSearchInChat)
                                } else {
                                    ProfilePillAction(Icons.Rounded.ContentCopy, "نسخ", colors.text, Modifier.weight(1f)) {
                                        val txt = if (!username.isNullOrBlank()) "@$username" else title
                                        clipboard.setText(AnnotatedString(txt))
                                        onNotify("تم النسخ")
                                    }
                                }
                                Box(modifier = Modifier.weight(1f)) {
                                    ProfilePillAction(Icons.Rounded.MoreHoriz, "المزيد", colors.text, Modifier.fillMaxWidth()) {
                                        moreMenuOpen = true
                                    }
                                    DropdownMenu(
                                        expanded = moreMenuOpen,
                                        onDismissRequest = { moreMenuOpen = false },
                                        containerColor = colors.surface
                                    ) {
                                        if (!username.isNullOrBlank()) {
                                            DropdownMenuItem(
                                                text = { Text("مشاركة الرابط", color = colors.text) },
                                                leadingIcon = { Icon(Icons.Rounded.Share, contentDescription = null, tint = colors.accent) },
                                                onClick = {
                                                    moreMenuOpen = false
                                                    clipboard.setText(AnnotatedString("sg.me/$username"))
                                                    onNotify("تم نسخ الرابط sg.me/$username")
                                                }
                                            )
                                        }
                                        if (user != null) {
                                            DropdownMenuItem(
                                                text = { Text("إرسال هدية", color = colors.text) },
                                                leadingIcon = { Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = Color(0xFFFF9F0A)) },
                                                onClick = { moreMenuOpen = false; sendGiftOpen = true }
                                            )
                                        }
                                        if (canManageChannel && onOpenChannelManage != null) {
                                            DropdownMenuItem(
                                                text = { Text("إدارة القناة/المجموعة", color = colors.text) },
                                                leadingIcon = { Icon(Icons.Rounded.Settings, contentDescription = null, tint = colors.accent) },
                                                onClick = { moreMenuOpen = false; onOpenChannelManage() }
                                            )
                                        }
                                        if (canEditBot && onOpenBotSettings != null) {
                                            DropdownMenuItem(
                                                text = { Text("إعدادات البوت", color = colors.text) },
                                                leadingIcon = { Icon(Icons.Rounded.Settings, contentDescription = null, tint = colors.accent) },
                                                onClick = { moreMenuOpen = false; onOpenBotSettings() }
                                            )
                                        }
                                        if ((targetChat?.type == ChatType.channel || targetChat?.type == ChatType.group) && onLeaveChannel != null) {
                                            DropdownMenuItem(
                                                text = { Text("مغادرة", color = colors.danger) },
                                                leadingIcon = { Icon(Icons.AutoMirrored.Rounded.ExitToApp, contentDescription = null, tint = colors.danger) },
                                                onClick = { moreMenuOpen = false; onLeaveChannel() }
                                            )
                                        }
                                        if (onToggleBlock != null && user != null && !user.isBot) {
                                            DropdownMenuItem(
                                                text = { Text(if (isBlocked) "فك الحظر" else "حظر المستخدم", color = colors.danger) },
                                                leadingIcon = { Icon(Icons.Rounded.Block, contentDescription = null, tint = colors.danger) },
                                                onClick = { moreMenuOpen = false; onToggleBlock() }
                                            )
                                        }
                                        DropdownMenuItem(
                                            text = { Text("إبلاغ", color = colors.danger) },
                                            leadingIcon = { Icon(Icons.Rounded.Flag, contentDescription = null, tint = colors.danger) },
                                            onClick = { moreMenuOpen = false; reportOpen = true }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Info Glass Card
            item {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = colors.glassBgStrong,
                        border = BorderStroke(0.9.dp, Brush.verticalGradient(listOf(colors.glassBorderBright, colors.glassBorder)))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (!user?.birthday.isNullOrBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Icon(Icons.Rounded.Cake, contentDescription = null, tint = colors.accent, modifier = Modifier.size(18.dp))
                                    Text("تاريخ الميلاد: ${user?.birthday}", color = colors.text, style = MaterialTheme.typography.bodyMedium)
                                }
                                HorizontalDivider(color = colors.hairline)
                            }
                            if (targetChat?.type == ChatType.channel || targetChat?.type == ChatType.group) {
                                Text(
                                    text = "${targetChat.memberIds.size.coerceAtLeast(1)} ${if (targetChat.type == ChatType.channel) "مشترك" else "عضو"} · مستوى التعزيز ${targetChat.boostLevel}",
                                    color = colors.text,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            } else if (isSelf) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("رصيد النجوم (خاص بك فقط)", color = colors.textMuted, style = MaterialTheme.typography.bodyMedium)
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFFFD60A), modifier = Modifier.size(17.dp))
                                        Text(
                                            text = me.starsBalance.toString(),
                                            color = Color(0xFFFF9F0A),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            } else {
                                Text(
                                    text = TimeUtils.formatLastSeenArabic(user?.lastSeen, user?.isOnline == true, state.persisted.privacy.hideLastSeen),
                                    color = colors.textMuted,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }

                    // 5 Organized Profile Tabs: الوسائط، الملفات، الروابط، القصص، الهدايا
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val tabs = listOf(
                            Triple("media", "الوسائط (${mediaMessages.size})", Icons.Rounded.PermMedia),
                            Triple("files", "الملفات (${fileMessages.size})", Icons.Rounded.Description),
                            Triple("links", "الروابط (${linkMessages.size})", Icons.Rounded.Link),
                            Triple("stories", "القصص (${stories.size})", Icons.Rounded.AutoAwesome),
                            Triple("gifts", "الهدايا (${gifts.size})", Icons.Rounded.CardGiftcard)
                        )
                        tabs.forEach { (id, lbl, icon) ->
                            val selected = activeTab == id
                            val bg by animateColorAsState(if (selected) colors.accent else colors.glassBgStrong, label = "ptab_bg")
                            Surface(
                                shape = CircleShape,
                                color = bg,
                                border = BorderStroke(0.9.dp, if (selected) colors.accent else colors.glassBorder),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { activeTab = id }
                                    .testTag("profile_tab_$id")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(icon, contentDescription = null, tint = if (selected) Color.White else colors.textMuted, modifier = Modifier.size(15.dp))
                                    Text(
                                        text = lbl,
                                        color = if (selected) Color.White else colors.textMuted,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Tab Contents
            when (activeTab) {
                "media" -> {
                    if (mediaMessages.isEmpty()) {
                        item { ProfileEmptyState(Icons.Rounded.PermMedia, "لا توجد وسائط مشتركة بعد", "الصور والفيديوهات المرسلة في المحادثة تظهر هنا") }
                    } else {
                        item {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                mediaMessages.chunked(3).forEach { row ->
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        row.forEach { m ->
                                            val url = m.mediaUrl.orEmpty()
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .aspectRatio(1f)
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(colors.glassBgStrong)
                                                    .border(0.6.dp, colors.glassBorder, RoundedCornerShape(14.dp))
                                                    .clickable { onOpenMedia(url) }
                                            ) {
                                                AsyncImage(
                                                    model = url,
                                                    contentDescription = "وسائط",
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                                if (m.kind == MessageKind.video) {
                                                    Box(
                                                        modifier = Modifier
                                                            .align(Alignment.Center)
                                                            .size(34.dp)
                                                            .clip(CircleShape)
                                                            .background(Color.Black.copy(alpha = 0.55f)),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(Icons.Rounded.PlayArrow, contentDescription = "فيديو", tint = Color.White, modifier = Modifier.size(20.dp))
                                                    }
                                                }
                                            }
                                        }
                                        repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                                    }
                                }
                            }
                        }
                    }
                }

                "files" -> {
                    if (fileMessages.isEmpty()) {
                        item { ProfileEmptyState(Icons.Rounded.Description, "لا توجد ملفات أو تسجيلات", "الملفات والرسائل الصوتية المشتركة تظهر هنا") }
                    } else {
                        items(fileMessages, key = { it.id }) { m ->
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = colors.glassBgStrong,
                                border = BorderStroke(0.8.dp, colors.glassBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(colors.accentSoft),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (m.kind == MessageKind.voice) Icons.Rounded.Mic else Icons.Rounded.Description,
                                            contentDescription = null,
                                            tint = colors.accent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (m.kind == MessageKind.voice) "رسالة صوتية (${TimeUtils.formatDuration(m.voiceDuration)})"
                                            else m.fileName ?: m.text.ifBlank { "ملف" },
                                            color = colors.text,
                                            style = MaterialTheme.typography.labelLarge,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(TimeUtils.formatShortDate(m.createdAt), color = colors.textMuted, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }

                "links" -> {
                    if (linkMessages.isEmpty()) {
                        item { ProfileEmptyState(Icons.Rounded.Link, "لا توجد روابط مشتركة بعد", "الروابط المرسلة في المحادثة تظهر هنا") }
                    } else {
                        items(linkMessages, key = { it.first }) { (_, url, createdAt) ->
                            IosGroupedCard(
                                modifier = Modifier
                                    .padding(horizontal = 14.dp, vertical = 4.dp)
                                    .clickable {
                                        clipboard.setText(AnnotatedString(url))
                                        onNotify("تم نسخ الرابط")
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(colors.accentSoft),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.Link, contentDescription = null, tint = colors.accent, modifier = Modifier.size(19.dp))
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(url, color = colors.accent, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(TimeUtils.formatShortDate(createdAt), color = colors.textMuted, style = MaterialTheme.typography.labelSmall)
                                    }
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "نسخ", tint = colors.textMuted, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }

                "stories" -> {
                    if (stories.isEmpty()) {
                        item { ProfileEmptyState(Icons.Rounded.AutoAwesome, "لا توجد قصص منشورة", "اضغط إضافة قصة لنشر صورة أو فيديو أو نص") }
                    } else {
                        item {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                stories.forEach { s ->
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = colors.glassBgStrong,
                                        border = BorderStroke(0.8.dp, colors.glassBorder),
                                        modifier = Modifier.fillMaxWidth().clickable { onOpenStory(s.id) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(colors.accentSoft),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = if (s.mediaType == "video") Icons.Rounded.PlayArrow else Icons.Rounded.AutoAwesome,
                                                    contentDescription = null,
                                                    tint = colors.accent,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            AppleEmojiText(
                                                text = s.caption ?: s.text.ifBlank { if (s.mediaType == "video") "قصة فيديو" else "قصة مصورة" },
                                                color = colors.text,
                                                style = MaterialTheme.typography.bodyMedium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(TimeUtils.formatShortDate(s.createdAt), color = colors.textMuted, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    if (gifts.isEmpty()) {
                        item { ProfileEmptyState(Icons.Rounded.CardGiftcard, "لا توجد هدايا معروضة بعد", "يمكنك إرسال الهدايا المتحركة الفاخرة من متجر الهدايا") }
                    } else {
                        item {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                gifts.chunked(3).forEach { row ->
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        row.forEach { g ->
                                            Surface(
                                                shape = RoundedCornerShape(20.dp),
                                                color = colors.glassBgStrong,
                                                border = BorderStroke(0.9.dp, colors.glassBorderBright),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clickable { activeGift = g }
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(10.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    AnimatedGiftArtwork(emoji = g.emoji, rarity = g.rarity, size = 56.dp)
                                                    Text(g.title, color = colors.text, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    Text(CatalogData.getRarityLabel(g.rarity), color = colors.accent, fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold)
                                                    g.serialNumber?.let {
                                                        Text(it, color = colors.textMuted, fontSize = 9.sp)
                                                    }
                                                }
                                            }
                                        }
                                        repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sticky Frosted Glass Top Bar (smoothly shows collapsed avatar + title on scroll up)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (isCollapsed || smoothExpand > 0.6f) colors.glassBgStrong.copy(alpha = 0.86f) else Color.Transparent)
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBack != null) {
                GlassCircleButton(onClick = onBack, contentDescription = "رجوع", testTag = "profile_back_btn") {
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = colors.text, modifier = Modifier.size(19.dp))
                }
            } else {
                Spacer(Modifier.width(44.dp))
            }

            AnimatedVisibility(visible = isCollapsed, enter = fadeIn(), exit = fadeOut()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SumerAvatar(name = title, imageUrl = avatarUrl, gradient = gradient, size = 32.dp)
                    AppleEmojiText(text = title, color = colors.text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    VerifiedBadgeIcon(badge, size = 14.dp)
                }
            }

            when {
                isSelf -> GlassCircleButton(onClick = { editOpen = true }, contentDescription = "تعديل الملف", testTag = "profile_edit_btn") {
                    Icon(Icons.Rounded.Edit, contentDescription = null, tint = colors.accent, modifier = Modifier.size(18.dp))
                }
                canManageChannel && onOpenChannelManage != null -> GlassCircleButton(onClick = onOpenChannelManage, contentDescription = "إدارة", testTag = "channel_manage_btn") {
                    Icon(Icons.Rounded.Settings, contentDescription = null, tint = colors.accent, modifier = Modifier.size(19.dp))
                }
                canEditBot && onOpenBotSettings != null -> GlassCircleButton(onClick = onOpenBotSettings, contentDescription = "إعدادات البوت", testTag = "bot_settings_btn") {
                    Icon(Icons.Rounded.Settings, contentDescription = null, tint = colors.accent, modifier = Modifier.size(19.dp))
                }
                else -> Spacer(Modifier.width(44.dp))
            }
        }
    }

    // Edit Self Dialog
    if (editOpen) {
        var nameD by remember { mutableStateOf(me.name) }
        var userD by remember { mutableStateOf(me.username) }
        var bioD by remember { mutableStateOf(me.bio) }
        var bdayD by remember { mutableStateOf(me.birthday.orEmpty()) }
        AlertDialog(
            onDismissRequest = { editOpen = false },
            containerColor = colors.surface,
            shape = RoundedCornerShape(26.dp),
            title = { Text("تعديل الملف الشخصي", color = colors.text, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = nameD, onValueChange = { nameD = it }, label = { Text("الاسم") }, singleLine = true, shape = RoundedCornerShape(14.dp))
                    OutlinedTextField(value = userD, onValueChange = { userD = it }, label = { Text("اسم المستخدم") }, singleLine = true, shape = RoundedCornerShape(14.dp))
                    OutlinedTextField(value = bioD, onValueChange = { bioD = it }, label = { Text("النبذة") }, maxLines = 3, shape = RoundedCornerShape(14.dp))
                    OutlinedTextField(value = bdayD, onValueChange = { bdayD = it }, label = { Text("تاريخ الميلاد (اختياري)") }, singleLine = true, shape = RoundedCornerShape(14.dp))
                }
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                    shape = CircleShape,
                    onClick = { onEditSelf(nameD, userD, bioD, bdayD); editOpen = false }
                ) { Text("حفظ", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { editOpen = false }) { Text("إلغاء", color = colors.textMuted) } }
        )
    }

    // Luxury Gift Shop & Marketplace Dialog
    if (sendGiftOpen) {
        var tab by remember { mutableStateOf("shop") }
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { sendGiftOpen = false },
            containerColor = colors.surface,
            shape = RoundedCornerShape(28.dp),
            title = {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isSelf) "متجر الهدايا والسوق" else "إرسال هدية فاخرة", color = colors.text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFFFD60A), modifier = Modifier.size(16.dp))
                        Text("${me.starsBalance}", color = Color(0xFFFF9F0A), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                }
            },
            text = {
                Column(modifier = Modifier.height(360.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = if (tab == "shop") colors.accent else colors.accentSoft,
                            modifier = Modifier.minimumInteractiveComponentSize().clickable { tab = "shop" }
                        ) {
                            Text("المتجر", color = if (tab == "shop") Color.White else colors.accent, modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp))
                        }
                        Surface(
                            shape = CircleShape,
                            color = if (tab == "market") colors.accent else colors.accentSoft,
                            modifier = Modifier.minimumInteractiveComponentSize().clickable { tab = "market" }
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Storefront, contentDescription = null, tint = if (tab == "market") Color.White else colors.accent, modifier = Modifier.size(15.dp))
                                Text("السوق (${state.persisted.marketListings.size})", color = if (tab == "market") Color.White else colors.accent)
                            }
                        }
                    }

                    if (tab == "shop") {
                        OutlinedTextField(
                            value = note,
                            onValueChange = { note = it },
                            placeholder = { Text("اكتب إهداءً لطيفاً...") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(state.effectiveGiftCatalog, key = { it.id }) { g ->
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = colors.glassBgStrong,
                                    border = BorderStroke(0.9.dp, colors.glassBorderBright),
                                    modifier = Modifier.clickable {
                                        val recipient = user?.id ?: me.id
                                        if (onSendGift(recipient, g, note)) {
                                            sendGiftOpen = false
                                        }
                                    }
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        AnimatedGiftArtwork(iconKey = g.iconKey, emoji = g.customEmoji ?: g.emoji, rarity = g.rarity, size = 54.dp)
                                        Text(g.title, color = colors.text, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(CatalogData.getRarityLabel(g.rarity), color = colors.accent, fontSize = 9.5.sp)
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFFFD60A), modifier = Modifier.size(13.dp))
                                            Text("${g.starsCost}", color = Color(0xFFFF9F0A), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        if (state.persisted.marketListings.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("لا توجد هدايا معروضة للبيع حالياً", color = colors.textMuted, style = MaterialTheme.typography.bodySmall)
                            }
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(state.persisted.marketListings.size) { idx ->
                                    val listing = state.persisted.marketListings[idx]
                                    Surface(shape = RoundedCornerShape(16.dp), color = colors.glassBgStrong, border = BorderStroke(0.8.dp, colors.glassBorder)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            AnimatedGiftArtwork(emoji = listing.gift.emoji, rarity = listing.gift.rarity, size = 48.dp)
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(listing.gift.title, color = colors.text, style = MaterialTheme.typography.labelLarge)
                                                Text("@${listing.sellerHandle}", color = colors.textMuted, style = MaterialTheme.typography.labelSmall)
                                            }
                                            Button(shape = CircleShape, onClick = { if (onBuyMarketGift(listing)) sendGiftOpen = false }) {
                                                if (listing.currency == MarketCurrency.stars) {
                                                    Icon(Icons.Rounded.Star, contentDescription = null, modifier = Modifier.size(13.dp))
                                                    Spacer(Modifier.width(3.dp))
                                                    Text("${listing.priceStars}", fontSize = 11.sp)
                                                } else {
                                                    Text("${listing.priceTon} TON", fontSize = 11.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { sendGiftOpen = false }) { Text("إغلاق") } }
        )
    }

    // Active Received Gift Certificate Inspector
    activeGift?.let { g ->
        AlertDialog(
            onDismissRequest = { activeGift = null },
            containerColor = colors.surface,
            shape = RoundedCornerShape(28.dp),
            title = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    AnimatedGiftArtwork(emoji = g.emoji, rarity = g.rarity, size = 92.dp)
                    Spacer(Modifier.height(8.dp))
                    Text(g.title, color = colors.text, fontWeight = FontWeight.Bold)
                    Text(CatalogData.getRarityLabel(g.rarity), color = colors.accent, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("من: ${g.fromUserName}", color = colors.text, style = MaterialTheme.typography.bodyMedium)
                    g.serialNumber?.let { Text("الرقم التسلسلي: $it", color = colors.textMuted, style = MaterialTheme.typography.bodySmall) }
                    g.note?.let { AppleEmojiText("الإهداء: «$it»", color = colors.text, style = MaterialTheme.typography.bodySmall) }
                    if (isSelf) {
                        Spacer(Modifier.height(8.dp))
                        if (g.rarity != GiftRarity.royal) {
                            val upgradeCost = when (g.rarity) {
                                GiftRarity.normal -> 25
                                GiftRarity.rare -> 50
                                else -> 100
                            }
                            Button(
                                shape = CircleShape,
                                onClick = { onUpgradeGift(g.id); activeGift = null },
                                colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                                modifier = Modifier.fillMaxWidth().testTag("gift_upgrade_button")
                            ) {
                                Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("تطوير الهدية ($upgradeCost نجمة)", color = Color.White)
                            }
                        }
                        OutlinedButton(shape = CircleShape, onClick = { onWearGift(g.id); activeGift = null }, modifier = Modifier.fillMaxWidth()) {
                            Text("ارتداء الشارة بجانب الاسم")
                        }
                        OutlinedButton(shape = CircleShape, onClick = { onToggleGiftDisplay(g.id); activeGift = null }, modifier = Modifier.fillMaxWidth()) {
                            Text(if (g.showOnProfile) "إخفاء من الملف الشخصي" else "تثبيت وعرض في الملف")
                        }
                        OutlinedButton(shape = CircleShape, onClick = { onListGiftOnMarket(g, MarketCurrency.stars, g.starsCost * 1.2); activeGift = null }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Rounded.Storefront, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("عرض للبيع (${(g.starsCost * 1.2).toInt()} نجمة)")
                        }
                        Button(
                            shape = CircleShape,
                            onClick = { onConvertGiftToStars(g.id); activeGift = null },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9F0A)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("تحويل إلى ${(g.starsCost * 0.85).toInt()} نجمة", color = Color.White)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { activeGift = null }) { Text("تم") } }
        )
    }

    // Report Dialog (sg_reports)
    if (reportOpen) {
        var reason by remember { mutableStateOf("محتوى مخالف") }
        val presets = listOf("محتوى مخالف", "رسائل مزعجة", "انتحال شخصية", "احتيال مالي")
        AlertDialog(
            onDismissRequest = { reportOpen = false },
            containerColor = colors.surface,
            shape = RoundedCornerShape(24.dp),
            title = { Text("إرسال بلاغ", color = colors.text, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    presets.forEach { p ->
                        val active = reason == p
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) colors.accentSoft else colors.glassBg,
                            border = BorderStroke(0.5.dp, if (active) colors.accent else colors.glassBorder),
                            modifier = Modifier.fillMaxWidth().clickable { reason = p }
                        ) {
                            Text(p, color = if (active) colors.accent else colors.text, modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp))
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = colors.danger),
                    onClick = {
                        val tType = if (user != null) "user" else "chat"
                        val tId = user?.id ?: targetChat?.id.orEmpty()
                        if (tId.isNotBlank()) onReport(tType, tId, reason)
                        reportOpen = false
                    }
                ) { Text("إرسال البلاغ", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { reportOpen = false }) { Text("إلغاء") } }
        )
    }
}

@Composable
private fun ProfileEmptyState(icon: ImageVector, title: String, subtitle: String) {
    val colors = LocalSumerColors.current
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 42.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(CircleShape)
                .background(colors.accentSoft)
                .border(0.9.dp, colors.glassBorderBright, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = colors.accent, modifier = Modifier.size(26.dp))
        }
        Text(title, style = MaterialTheme.typography.titleSmall, color = colors.text, fontWeight = FontWeight.SemiBold)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = colors.textMuted)
    }
}

@Composable
private fun ProfilePillAction(
    icon: ImageVector,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = LocalSumerColors.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.glassBgStrong,
        border = BorderStroke(0.5.dp, Color.White.copy(alpha = if (colors.isDark) 0.22f else 0.7f)),
        shadowElevation = 2.dp,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
            Text(
                label,
                color = colors.text,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
