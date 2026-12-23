package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.SumerGramUiState
import com.example.ui.components.AppleEmojiText
import com.example.ui.components.GlassCircleButton
import com.example.ui.components.SumerAvatar
import com.example.ui.components.VerifiedBadgeIcon
import com.example.ui.components.liquidGlassSurface
import com.example.ui.theme.LocalSumerColors
import com.example.ui.theme.ambientGlassBackdrop
import kotlinx.coroutines.launch

private data class HomeFolderTab(val id: String, val label: String, val customFolder: CustomFolder? = null)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ChatListScreen(
    state: SumerGramUiState,
    onSelectChat: (String) -> Unit,
    onStartPrivate: (String) -> Unit,
    onToggleChatFlag: (String, String) -> Unit,
    onDeleteChat: (String) -> Unit,
    onBulkAction: (Set<String>, String) -> Unit,
    onOpenNewModal: (String) -> Unit,
    onOpenSaved: () -> Unit,
    onOpenFoldersManager: () -> Unit,
    onAddManualFolder: (String, List<String>) -> Unit,
    onOpenStory: (String) -> Unit,
    onAddStory: () -> Unit
) {
    val colors = LocalSumerColors.current
    val me = state.currentUser ?: return
    val isEn = state.persisted.language == AppLanguage.en
    val scope = rememberCoroutineScope()

    var search by remember { mutableStateOf("") }
    var showArchived by remember { mutableStateOf(false) }
    var editMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(setOf<String>()) }
    var newMenuExpanded by remember { mutableStateOf(false) }
    var actionTargetChat by remember { mutableStateOf<SGChat?>(null) }
    var createFolderOpen by remember { mutableStateOf(false) }

    // Default tab is strictly "All" ONLY + user-created manual folders
    val folderTabs = remember(state.persisted.folders, isEn) {
        buildList {
            add(HomeFolderTab(id = "all", label = if (isEn) "All" else "الكل"))
            state.persisted.folders.forEach { cf ->
                add(HomeFolderTab(id = cf.id, label = cf.name, customFolder = cf))
            }
        }
    }

    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { folderTabs.size }
    )

    // Unique active (non-archived) stories grouped by user
    val storyUsers = remember(state.persisted.stories) {
        state.persisted.stories.filter { !it.isArchived }.distinctBy { it.userId }
    }

    // Discoverable users & bots when searching in top glass search bar
    val searchUsers = remember(search, state.persisted.users, me.id) {
        val q = search.trim().trimStart('@').lowercase()
        if (q.isEmpty()) emptyList()
        else state.persisted.users.filter {
            it.id != me.id && (it.name.lowercase().contains(q) || it.username.lowercase().contains(q))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ambientGlassBackdrop(colors))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Pure iOS 18+ Translucent Glass Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.headerSolid)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(
                        onClick = {
                            editMode = !editMode
                            selectedIds = emptySet()
                        },
                        modifier = Modifier.testTag("chats_edit_button")
                    ) {
                        Text(
                            text = if (editMode) (if (isEn) "Done" else "تم") else (if (isEn) "Edit" else "تعديل"),
                            color = colors.accent,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (isEn) "Chats" else "المحادثات",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.text,
                            fontWeight = FontWeight.Bold
                        )
                        if (state.unreadTotal > 0) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(colors.accent)
                                    .padding(horizontal = 6.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = if (state.unreadTotal > 99) "99+" else state.unreadTotal.toString(),
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Box {
                        GlassCircleButton(
                            onClick = { newMenuExpanded = true },
                            contentDescription = "إنشاء جديد",
                            testTag = "chats_new_menu_button"
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, tint = colors.accent, modifier = Modifier.size(19.dp))
                        }
                        DropdownMenu(
                            expanded = newMenuExpanded,
                            onDismissRequest = { newMenuExpanded = false },
                            containerColor = colors.surface
                        ) {
                            DropdownMenuItem(
                                text = { Text("محادثة خاصة", color = colors.text) },
                                leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null, tint = colors.accent) },
                                onClick = { newMenuExpanded = false; onOpenNewModal("private") }
                            )
                            DropdownMenuItem(
                                text = { Text("مجموعة جديدة", color = colors.text) },
                                leadingIcon = { Icon(Icons.Rounded.Groups, contentDescription = null, tint = colors.accent) },
                                onClick = { newMenuExpanded = false; onOpenNewModal("group") }
                            )
                            DropdownMenuItem(
                                text = { Text("قناة جديدة", color = colors.text) },
                                leadingIcon = { Icon(Icons.Rounded.Campaign, contentDescription = null, tint = colors.accent) },
                                onClick = { newMenuExpanded = false; onOpenNewModal("channel") }
                            )
                            DropdownMenuItem(
                                text = { Text("إنشاء بوت جديد", color = colors.text) },
                                leadingIcon = { Icon(Icons.Rounded.SmartToy, contentDescription = null, tint = colors.accent) },
                                onClick = { newMenuExpanded = false; onOpenNewModal("bot") }
                            )
                            DropdownMenuItem(
                                text = { Text("الرسائل المحفوظة", color = colors.text) },
                                leadingIcon = { Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = colors.accent) },
                                onClick = { newMenuExpanded = false; onOpenSaved() }
                            )
                            DropdownMenuItem(
                                text = { Text("إنشاء مجلد يدوي", color = colors.text) },
                                leadingIcon = { Icon(Icons.Rounded.CreateNewFolder, contentDescription = null, tint = colors.accent) },
                                onClick = { newMenuExpanded = false; createFolderOpen = true }
                            )
                            DropdownMenuItem(
                                text = { Text("إدارة المجلدات", color = colors.text) },
                                leadingIcon = { Icon(Icons.Rounded.Folder, contentDescription = null, tint = colors.textMuted) },
                                onClick = { newMenuExpanded = false; onOpenFoldersManager() }
                            )
                        }
                    }
                }

                // Liquid Glass Stories Strip (Photo + Video + Text)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    item {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onAddStory() }
                                .padding(2.dp)
                                .testTag("story_add_button")
                        ) {
                            Box(contentAlignment = Alignment.BottomStart) {
                                SumerAvatar(
                                    name = me.name,
                                    imageUrl = me.avatarUrl,
                                    gradient = me.avatarGradient,
                                    size = 52.dp
                                )
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(colors.accent)
                                        .border(1.5.dp, colors.bg, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = "إضافة قصة", tint = Color.White, modifier = Modifier.size(13.dp))
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (isEn) "My Story" else "قصتي",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textMuted,
                                maxLines = 1
                            )
                        }
                    }
                    items(storyUsers, key = { it.id }) { story ->
                        val unseen = me.id !in story.viewerIds
                        val isVideo = story.mediaType == "video"
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onOpenStory(story.id) }
                                .padding(2.dp)
                                .testTag("story_item_${story.id}")
                        ) {
                            Box(contentAlignment = Alignment.BottomStart) {
                                SumerAvatar(
                                    name = story.userName,
                                    imageUrl = story.avatarUrl,
                                    gradient = story.avatarGradient,
                                    size = 52.dp,
                                    hasStoryRing = true,
                                    storyUnseen = unseen
                                )
                                if (isVideo) {
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(colors.accent)
                                            .border(1.2.dp, colors.bg, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = "فيديو", tint = Color.White, modifier = Modifier.size(12.dp))
                                    }
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = story.userName.split(" ").firstOrNull() ?: story.userName,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (unseen) colors.text else colors.textMuted,
                                fontWeight = if (unseen) FontWeight.SemiBold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Liquid Glass Search Bar (also finds @users, channels, and bots)
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = {
                        Text(
                            if (isEn) "Search chats, bots or @username..." else "بحث في المحادثات أو @اسم_المستخدم أو بوت...",
                            color = colors.textMuted,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Rounded.Search, contentDescription = null, tint = colors.textMuted, modifier = Modifier.size(19.dp))
                    },
                    trailingIcon = {
                        if (search.isNotEmpty()) {
                            IconButton(onClick = { search = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "مسح البحث", tint = colors.textMuted, modifier = Modifier.size(18.dp))
                            }
                        }
                    },
                    singleLine = true,
                    shape = CircleShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.glassBorderBright,
                        unfocusedBorderColor = colors.glassBorder,
                        focusedContainerColor = colors.glassBgStrong,
                        unfocusedContainerColor = colors.glassBg,
                        focusedTextColor = colors.text,
                        unfocusedTextColor = colors.text
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("chats_search_input")
                )

                // Manual Folder Tabs ("الكل" default + custom folders + sleek '+' button) with spring-animated sliding glass pill
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val fractionOffset = pagerState.currentPageOffsetFraction
                    Box(
                        modifier = Modifier
                            .liquidGlassSurface(cornerRadius = 26.dp, strong = false, elevation = 2.dp)
                            .padding(horizontal = 4.dp, vertical = 4.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            folderTabs.forEachIndexed { idx, tab ->
                                val dist = kotlin.math.abs((pagerState.currentPage + fractionOffset) - idx).coerceIn(0f, 1f)
                                val pillAlpha = 1f - dist
                                val active = pillAlpha > 0.5f
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(CircleShape)
                                        .background(colors.accent.copy(alpha = pillAlpha))
                                        .border(
                                            width = if (pillAlpha > 0.1f) 0.8.dp else 0.dp,
                                            color = Color.White.copy(alpha = 0.28f * pillAlpha),
                                            shape = CircleShape
                                        )
                                        .clickable { scope.launch { pagerState.animateScrollToPage(idx) } }
                                        .testTag("folder_tab_${tab.id}")
                                        .padding(horizontal = 16.dp, vertical = 7.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = tab.label,
                                        color = if (active) Color.White else colors.textMuted,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    // Sleek '+' manual folder creator pill
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .liquidGlassSurface(cornerRadius = 24.dp, strong = true, elevation = 4.dp)
                            .clickable { createFolderOpen = true }
                            .testTag("folder_add_manual_button")
                            .padding(horizontal = 13.dp, vertical = 9.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "إنشاء مجلد جديد", tint = colors.accent, modifier = Modifier.size(16.dp))
                            Text(
                                text = if (isEn) "Folder" else "مجلد",
                                color = colors.accent,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Bulk edit action bar
            AnimatedVisibility(visible = editMode && selectedIds.isNotEmpty()) {
                Surface(
                    color = colors.accentSoft,
                    border = BorderStroke(0.8.dp, colors.accent.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "محدد: ${selectedIds.size}",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.accent,
                            fontWeight = FontWeight.Bold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(onClick = { onBulkAction(selectedIds, "pin"); selectedIds = emptySet(); editMode = false }) {
                                Icon(Icons.Rounded.PushPin, contentDescription = "تثبيت", tint = colors.accent)
                            }
                            IconButton(onClick = { onBulkAction(selectedIds, "archive"); selectedIds = emptySet(); editMode = false }) {
                                Icon(Icons.Rounded.Archive, contentDescription = "أرشفة", tint = colors.warning)
                            }
                            IconButton(onClick = { onBulkAction(selectedIds, "delete"); selectedIds = emptySet(); editMode = false }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "حذف", tint = colors.danger)
                            }
                        }
                    }
                }
            }

            // Smooth HorizontalPager switching between "الكل" and custom manual folders
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { pageIndex ->
                val tab = folderTabs.getOrNull(pageIndex) ?: folderTabs.first()
                val sortedChats = remember(state.persisted.chats, tab, search) {
                    val q = search.trim().lowercase()
                    state.persisted.chats
                        .filter { chat ->
                            val matchesFolder = tab.customFolder?.let { cf ->
                                chat.id in cf.chatIds || (cf.includeTypes.isNotEmpty() && chat.type in cf.includeTypes)
                            } ?: true
                            val matchesSearch = q.isEmpty() ||
                                chat.title.lowercase().contains(q) ||
                                (chat.username?.lowercase()?.contains(q) == true) ||
                                (chat.lastMessageText?.lowercase()?.contains(q) == true)
                            matchesFolder && matchesSearch
                        }
                        .sortedWith(
                            compareByDescending<SGChat> { it.isPinned }
                                .thenByDescending { it.lastMessageAt ?: it.createdAt }
                        )
                }

                val visibleChats = sortedChats.filter { !it.isArchived }
                val archivedChats = sortedChats.filter { it.isArchived }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 2.dp, bottom = 100.dp)
                ) {
                    if (archivedChats.isNotEmpty()) {
                        item(key = "arch_toggle_${tab.id}") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showArchived = !showArchived }
                                    .testTag("archived_chats_toggle")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(colors.accentSoft),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.Archive, contentDescription = null, tint = colors.accent, modifier = Modifier.size(20.dp))
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        "المحادثات المؤرشفة (${archivedChats.size})",
                                        color = colors.text,
                                        style = MaterialTheme.typography.titleSmall,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        if (showArchived) "إخفاء" else "عرض",
                                        color = colors.accent,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                HorizontalDivider(
                                    modifier = Modifier.padding(start = 76.dp),
                                    thickness = 0.5.dp,
                                    color = colors.hairline
                                )
                            }
                        }
                        if (showArchived) {
                            items(archivedChats, key = { "arch_${tab.id}_${it.id}" }) { chat ->
                                ChatRowCard(
                                    chat = chat,
                                    currentUser = me,
                                    state = state,
                                    editMode = editMode,
                                    isSelected = chat.id in selectedIds,
                                    onClick = {
                                        if (editMode) {
                                            selectedIds = if (chat.id in selectedIds) selectedIds - chat.id else selectedIds + chat.id
                                        } else onSelectChat(chat.id)
                                    },
                                    onLongClick = { actionTargetChat = chat }
                                )
                            }
                        }
                    }

                    items(visibleChats, key = { "${tab.id}_${it.id}" }) { chat ->
                        ChatRowCard(
                            chat = chat,
                            currentUser = me,
                            state = state,
                            editMode = editMode,
                            isSelected = chat.id in selectedIds,
                            onClick = {
                                if (editMode) {
                                    selectedIds = if (chat.id in selectedIds) selectedIds - chat.id else selectedIds + chat.id
                                } else onSelectChat(chat.id)
                            },
                            onLongClick = { actionTargetChat = chat }
                        )
                    }

                    // Global search results for users & bots via top search bar
                    if (searchUsers.isNotEmpty()) {
                        item(key = "search_hdr_${tab.id}") {
                            Text(
                                text = if (isEn) "Users & Bots" else "مستخدمون وبوتات",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textMuted,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
                        items(searchUsers, key = { "usr_${tab.id}_${it.id}" }) { u ->
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = colors.glassBgStrong,
                                border = BorderStroke(0.8.dp, colors.glassBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onStartPrivate(u.id) }
                                    .testTag("search_user_${u.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    SumerAvatar(name = u.name, imageUrl = u.avatarUrl, gradient = u.avatarGradient, size = 44.dp, isOnline = u.isOnline)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            AppleEmojiText(text = u.name, style = MaterialTheme.typography.titleSmall, color = colors.text)
                                            VerifiedBadgeIcon(u.badge, size = 14.dp)
                                            if (u.isBot) Icon(Icons.Rounded.SmartToy, contentDescription = "بوت", tint = colors.accent, modifier = Modifier.size(14.dp))
                                        }
                                        Text("@${u.username}", style = MaterialTheme.typography.bodySmall, color = colors.accent)
                                    }
                                }
                            }
                        }
                    }

                    if (visibleChats.isEmpty() && searchUsers.isEmpty()) {
                        item(key = "empty_${tab.id}") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 56.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(colors.accentSoft)
                                        .border(1.dp, colors.glassBorderBright, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (tab.customFolder != null) Icons.Rounded.Folder else Icons.Rounded.ChatBubbleOutline,
                                        contentDescription = null,
                                        tint = colors.accent,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                                Text(
                                    text = if (tab.customFolder != null) "هذا المجلد فارغ حالياً" else "لا توجد محادثات بعد",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.text,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "ابحث عن @username في الأعلى أو اضغط + لبدء محادثة",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textMuted
                                )
                            }
                        }
                    }
                }
            }
        }

        // Liquid Glass Compose FAB above FloatingTabBar
        FloatingActionButton(
            onClick = { onOpenNewModal("private") },
            containerColor = colors.accent,
            contentColor = Color.White,
            shape = CircleShape,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 8.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 98.dp)
                .testTag("chats_compose_fab")
        ) {
            Icon(Icons.Rounded.Edit, contentDescription = "محادثة جديدة")
        }

        // Manual Folder Creator Dialog
        if (createFolderOpen) {
            CreateManualFolderDialog(
                chats = state.persisted.chats,
                onSave = { name, ids ->
                    onAddManualFolder(name, ids)
                    createFolderOpen = false
                },
                onDismiss = { createFolderOpen = false }
            )
        }

        // Long-press Glass Bottom Sheet
        actionTargetChat?.let { target ->
            ModalBottomSheet(
                onDismissRequest = { actionTargetChat = null },
                containerColor = colors.glassBgStrong.copy(alpha = 0.96f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    AppleEmojiText(
                        text = target.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.text,
                        fontWeight = FontWeight.Bold
                    )
                    HorizontalDivider(color = colors.hairline, modifier = Modifier.padding(vertical = 8.dp))
                    SheetActionRow(Icons.Rounded.PushPin, if (target.isPinned) "إلغاء التثبيت" else "تثبيت المحادثة", colors.accent) {
                        onToggleChatFlag(target.id, "pin"); actionTargetChat = null
                    }
                    SheetActionRow(
                        if (target.isMuted) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                        if (target.isMuted) "إلغاء الكتم" else "كتم الإشعارات",
                        colors.warning
                    ) {
                        onToggleChatFlag(target.id, "mute"); actionTargetChat = null
                    }
                    SheetActionRow(Icons.Rounded.Star, if (target.isFavorite) "إزالة من المفضلة" else "إضافة للمفضلة", Color(0xFFFF9F0A)) {
                        onToggleChatFlag(target.id, "favorite"); actionTargetChat = null
                    }
                    SheetActionRow(
                        if (target.isArchived) Icons.Rounded.Unarchive else Icons.Rounded.Archive,
                        if (target.isArchived) "إرجاع من الأرشيف" else "أرشفة",
                        Color(0xFF5E5CE6)
                    ) {
                        onToggleChatFlag(target.id, "archive"); actionTargetChat = null
                    }
                    SheetActionRow(Icons.Rounded.Delete, "حذف المحادثة", colors.danger) {
                        onDeleteChat(target.id); actionTargetChat = null
                    }
                    Spacer(Modifier.height(18.dp))
                }
            }
        }
    }
}

@Composable
private fun CreateManualFolderDialog(
    chats: List<SGChat>,
    onSave: (String, List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalSumerColors.current
    var name by remember { mutableStateOf("") }
    var chosenIds by remember { mutableStateOf(setOf<String>()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        shape = RoundedCornerShape(26.dp),
        title = { Text("إنشاء مجلد جديد", color = colors.text, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text("اسم المجلد (مثل: العمل، العائلة)") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("manual_folder_name_input")
                )
                Text("اختر المحادثات المضافة للمجلد:", style = MaterialTheme.typography.labelMedium, color = colors.textMuted)
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(chats, key = { it.id }) { c ->
                        val checked = c.id in chosenIds
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    chosenIds = if (checked) chosenIds - c.id else chosenIds + c.id
                                }
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = {
                                    chosenIds = if (checked) chosenIds - c.id else chosenIds + c.id
                                },
                                colors = CheckboxDefaults.colors(checkedColor = colors.accent)
                            )
                            SumerAvatar(name = c.title, imageUrl = c.avatarUrl, gradient = c.avatarGradient, size = 34.dp)
                            Text(c.title, color = colors.text, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                shape = CircleShape,
                onClick = {
                    val clean = name.trim()
                    if (clean.isNotEmpty()) {
                        onSave(clean, chosenIds.toList())
                    }
                },
                modifier = Modifier.testTag("manual_folder_save_btn")
            ) {
                Text("حفظ المجلد", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء", color = colors.textMuted) }
        }
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatRowCard(
    chat: SGChat,
    currentUser: SGUser,
    state: SumerGramUiState,
    editMode: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val colors = LocalSumerColors.current
    val otherUser = if (chat.type == ChatType.private) {
        val otherId = chat.memberIds.firstOrNull { it != currentUser.id }
        state.persisted.users.find { it.id == otherId }
    } else null

    val title = when {
        chat.type == ChatType.saved -> "الرسائل المحفوظة"
        otherUser != null -> state.displayNameForUser(otherUser)
        else -> chat.title
    }
    val avatarUrl = otherUser?.avatarUrl ?: chat.avatarUrl
    val gradient = otherUser?.avatarGradient ?: chat.avatarGradient
    val badge = otherUser?.badge ?: chat.badge
    val isOutgoing = chat.lastMessageSenderId == currentUser.id

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isSelected) colors.accentSoft else Color.Transparent)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .testTag("chat_row_${chat.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (editMode) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) colors.accent else colors.hairline),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }

            SumerAvatar(
                name = title,
                imageUrl = avatarUrl,
                gradient = gradient,
                size = 52.dp,
                kind = when (chat.type) {
                    ChatType.saved -> "saved"
                    ChatType.channel -> "channel"
                    ChatType.group -> "group"
                    ChatType.private -> "user"
                },
                isOnline = otherUser?.isOnline == true && !state.persisted.privacy.hideLastSeen
            )

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        AppleEmojiText(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.text,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = FontWeight.Bold
                        )
                        VerifiedBadgeIcon(badge, size = 15.dp)
                        if (chat.isMuted) {
                            Icon(Icons.Rounded.VolumeOff, contentDescription = "مكتوم", tint = colors.textMuted, modifier = Modifier.size(13.dp))
                        }
                    }
                    Text(
                        text = TimeUtils.formatShortDate(chat.lastMessageAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (chat.unreadCount > 0) colors.accent else colors.textMuted
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (isOutgoing) {
                            Icon(
                                imageVector = if (chat.unreadCount == 0) Icons.Rounded.DoneAll else Icons.Rounded.Done,
                                contentDescription = null,
                                tint = colors.accent,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        AppleEmojiText(
                            text = chat.lastMessageText?.ifBlank { "لا توجد رسائل بعد" } ?: "لا توجد رسائل بعد",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (chat.isPinned) {
                            Icon(Icons.Rounded.PushPin, contentDescription = "مثبت", tint = colors.textMuted, modifier = Modifier.size(14.dp))
                        }
                        if (chat.unreadCount > 0) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (chat.isMuted) colors.textMuted else colors.accent)
                                    .padding(horizontal = 7.dp, vertical = 2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = chat.unreadCount.toString(),
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
        HorizontalDivider(
            modifier = Modifier.padding(start = 76.dp),
            thickness = 0.5.dp,
            color = colors.hairline
        )
    }
}

@Composable
private fun SheetActionRow(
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
            .padding(horizontal = 12.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        Text(label, color = tint, style = MaterialTheme.typography.titleSmall)
    }
}
