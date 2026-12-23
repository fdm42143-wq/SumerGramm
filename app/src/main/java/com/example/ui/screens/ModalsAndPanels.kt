package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.PersonRemove
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.SumerGramUiState
import com.example.ui.components.AppleEmojiGlyph
import com.example.ui.components.IosGroupedCard
import com.example.ui.components.SumerAvatar
import com.example.ui.components.liquidGlassSurface
import com.example.ui.theme.LocalSumerColors
import com.example.ui.theme.avatarGradientBrush
import com.example.ui.theme.iosSwitchColors
import java.util.UUID

private val AVATAR_GRADIENTS = listOf("sky", "violet", "sunset", "emerald", "rose", "amber")
private val CHANNEL_ACCENTS = listOf("#0A84FF", "#34C759", "#FF9F0A", "#FF453A", "#BF5AF2", "#64D2FF")
private val ALL_CHANNEL_REACTIONS = listOf("❤️", "👍", "🔥", "👏", "😂", "😮", "🎉", "⭐")

@Composable
fun NewChatModal(
    mode: String, // private, group, channel, bot
    state: SumerGramUiState,
    onStartPrivate: (String) -> Unit,
    onCreateGroupOrChannel: (ChatType, String, String?, String?, String, List<String>, Boolean) -> Unit,
    onCreateBot: (name: String, username: String, description: String) -> Unit = { _, _, _ -> },
    onDismiss: () -> Unit
) {
    val colors = LocalSumerColors.current
    val me = state.currentUser ?: return
    var title by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var isPrivate by remember { mutableStateOf(false) }
    var selectedGradient by remember { mutableStateOf("sky") }
    var selectedMembers by remember { mutableStateOf(setOf<String>()) }
    val invitePreview = remember { "sg.me/+${UUID.randomUUID().toString().take(8)}" }

    val others = state.persisted.users.filter { it.id != me.id && !it.isBanned }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = colors.surface,
        title = {
            Text(
                when (mode) {
                    "group" -> "إنشاء مجموعة جديدة"
                    "channel" -> "إنشاء قناة جديدة"
                    "bot" -> "إنشاء بوت جديد"
                    else -> "محادثة جديدة"
                },
                color = colors.text,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            LazyColumn(
                modifier = Modifier.height(380.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (mode != "private") {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SumerAvatar(
                                name = title.ifBlank { if (mode == "bot") "B" else "S" },
                                imageUrl = null,
                                gradient = selectedGradient,
                                size = 62.dp,
                                kind = if (mode == "channel") "channel" else if (mode == "group") "group" else "user"
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AVATAR_GRADIENTS.forEach { g ->
                                    val active = selectedGradient == g
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(avatarGradientBrush(g))
                                            .border(
                                                if (active) 2.5.dp else 0.5.dp,
                                                if (active) colors.text else Color.White.copy(alpha = 0.25f),
                                                CircleShape
                                            )
                                            .clickable { selectedGradient = g }
                                    )
                                }
                            }
                        }
                    }

                    item {
                        IosGroupedCard(cornerRadius = 14.dp) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = title,
                                    onValueChange = { title = it },
                                    label = {
                                        Text(
                                            when (mode) {
                                                "channel" -> "اسم القناة"
                                                "bot" -> "اسم البوت"
                                                else -> "اسم المجموعة"
                                            }
                                        )
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("new_chat_title_input")
                                )
                                OutlinedTextField(
                                    value = description,
                                    onValueChange = { description = it },
                                    label = { Text("الوصف (اختياري)") },
                                    maxLines = 2,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                if (mode == "bot") {
                                    OutlinedTextField(
                                        value = username,
                                        onValueChange = { username = it.trimStart('@').lowercase() },
                                        label = { Text("معرّف البوت (ينتهي بـ bot)") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth().testTag("new_bot_username_input")
                                    )
                                }
                            }
                        }
                    }

                    if (mode == "channel") {
                        item {
                            IosGroupedCard(cornerRadius = 14.dp) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("قناة خاصة", color = colors.text, style = MaterialTheme.typography.bodyMedium)
                                        Switch(
                                            checked = isPrivate,
                                            onCheckedChange = { isPrivate = it },
                                            colors = iosSwitchColors()
                                        )
                                    }
                                    if (!isPrivate) {
                                        OutlinedTextField(
                                            value = username,
                                            onValueChange = { username = it.trimStart('@').lowercase() },
                                            label = { Text("الرابط العام sg.me/") },
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    } else {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(colors.accentSoft)
                                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                        ) {
                                            Icon(Icons.Rounded.Link, contentDescription = null, tint = colors.accent, modifier = Modifier.size(16.dp))
                                            Text(invitePreview, color = colors.accent, style = MaterialTheme.typography.labelLarge)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (mode != "bot") {
                    item {
                        Text(
                            if (mode == "private") "اختر مستخدماً أو بوتاً" else "إضافة أعضاء (${selectedMembers.size})",
                            color = colors.textMuted,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    items(others, key = { it.id }) { u ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (mode == "private") {
                                        onStartPrivate(u.id); onDismiss()
                                    } else {
                                        selectedMembers = if (u.id in selectedMembers) selectedMembers - u.id else selectedMembers + u.id
                                    }
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (mode != "private") {
                                Checkbox(
                                    checked = u.id in selectedMembers,
                                    onCheckedChange = {
                                        selectedMembers = if (it) selectedMembers + u.id else selectedMembers - u.id
                                    }
                                )
                            }
                            SumerAvatar(u.name, u.avatarUrl, u.avatarGradient, size = 38.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(u.name, color = colors.text, style = MaterialTheme.typography.labelLarge)
                                    if (u.isBot) Icon(Icons.Rounded.SmartToy, contentDescription = "بوت", tint = colors.accent, modifier = Modifier.size(14.dp))
                                }
                                Text("@${u.username}", color = colors.accent, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (mode != "private") {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                    shape = CircleShape,
                    modifier = Modifier.testTag("new_chat_confirm_btn"),
                    onClick = {
                        if (mode == "bot") {
                            if (title.trim().length >= 2 && username.trim().length >= 3) {
                                onCreateBot(title.trim(), username.trim(), description.trim())
                                onDismiss()
                            }
                        } else if (title.trim().length >= 2) {
                            onCreateGroupOrChannel(
                                if (mode == "channel") ChatType.channel else ChatType.group,
                                title,
                                username.ifBlank { null },
                                description.ifBlank { null },
                                selectedGradient,
                                selectedMembers.toList(),
                                isPrivate
                            )
                        }
                    }
                ) { Text("إنشاء", color = Color.White) }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إغلاق") } }
    )
}

@Composable
fun ForwardMessageModal(
    chats: List<SGChat>,
    onForwardTo: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalSumerColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = colors.surface,
        title = { Text("إعادة توجيه إلى...", color = colors.text, fontWeight = FontWeight.Bold) },
        text = {
            LazyColumn(modifier = Modifier.height(280.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(chats, key = { it.id }) { c ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onForwardTo(c.id) }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SumerAvatar(c.title, c.avatarUrl, c.avatarGradient, size = 38.dp, kind = c.type.name)
                        Text(c.title, color = colors.text, style = MaterialTheme.typography.titleSmall)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable
fun FoldersManagerModal(
    folders: List<CustomFolder>,
    onSave: (List<CustomFolder>) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalSumerColors.current
    var name by remember { mutableStateOf("") }
    var list by remember { mutableStateOf(folders) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = colors.surface,
        title = { Text("إدارة مجلدات المحادثات", color = colors.text, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        placeholder = { Text("اسم المجلد الجديد") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                        onClick = {
                            if (name.isNotBlank()) {
                                list = list + CustomFolder("fld-${System.currentTimeMillis()}", name.trim(), includeTypes = listOf(ChatType.private))
                                name = ""
                            }
                        }
                    ) { Icon(Icons.Rounded.Add, contentDescription = "إضافة", tint = Color.White) }
                }
                list.forEach { f ->
                    IosGroupedCard(cornerRadius = 14.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(f.name, color = colors.text)
                            IconButton(onClick = { list = list.filterNot { it.id == f.id } }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "حذف", tint = colors.danger)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(colors = ButtonDefaults.buttonColors(containerColor = colors.accent), onClick = { onSave(list); onDismiss() }) {
                Text("حفظ", color = Color.White)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable
fun ChannelManageModal(
    chat: SGChat,
    allUsers: List<SGUser> = emptyList(),
    channelLogs: List<ChannelRecentAction> = emptyList(),
    onSave: (
        title: String,
        desc: String,
        username: String,
        isPrivate: Boolean,
        comments: Boolean,
        sign: Boolean,
        reactions: Boolean,
        welcome: String,
        allowedReactions: List<String>,
        themeAccent: String?
    ) -> Unit,
    onUpdateAdminPerms: (targetUserId: String, perms: ChannelAdminPermissions) -> Unit = { _, _ -> },
    onRemoveMember: (targetUserId: String) -> Unit = {},
    onBoost: () -> Unit = {},
    onDeleteChannel: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalSumerColors.current
    var activeTab by remember { mutableStateOf("general") }
    var title by remember { mutableStateOf(chat.title) }
    var desc by remember { mutableStateOf(chat.description.orEmpty()) }
    var username by remember { mutableStateOf(chat.username.orEmpty()) }
    var isPrivate by remember { mutableStateOf(chat.isPrivateChannel) }
    var comments by remember { mutableStateOf(chat.allowComments) }
    var sign by remember { mutableStateOf(chat.signMessages) }
    var reactions by remember { mutableStateOf(chat.reactionsEnabled) }
    var welcome by remember { mutableStateOf(chat.welcomeMessage.orEmpty()) }
    var allowedReactions by remember { mutableStateOf(chat.allowedReactions.ifEmpty { ALL_CHANNEL_REACTIONS.take(6) }) }
    var themeAccent by remember { mutableStateOf(chat.themeAccent) }
    var expandedAdminUserId by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = colors.surface,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    if (chat.type == ChatType.channel) "إدارة القناة" else "إدارة المجموعة",
                    color = colors.text,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(
                        Triple("general", "عام", Icons.Rounded.Settings),
                        Triple("members", "الأعضاء", Icons.Rounded.Security),
                        Triple("logs", "السجل", Icons.Rounded.History)
                    ).forEach { (id, lbl, icon) ->
                        val active = activeTab == id
                        Surface(
                            shape = CircleShape,
                            color = if (active) colors.accent else colors.glassBg,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clickable { activeTab = id }
                                .testTag("channel_tab_$id")
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 7.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(icon, contentDescription = null, tint = if (active) Color.White else colors.textMuted, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(lbl, color = if (active) Color.White else colors.textMuted, fontSize = 11.sp, maxLines = 1)
                            }
                        }
                    }
                }
            }
        },
        text = {
            LazyColumn(modifier = Modifier.height(360.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                when (activeTab) {
                    "general" -> {
                        item {
                            // Boost Progress Bar
                            IosGroupedCard(cornerRadius = 14.dp) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Icon(Icons.Rounded.Bolt, contentDescription = null, tint = Color(0xFFFF9F0A), modifier = Modifier.size(18.dp))
                                            Text("مستوى التعزيز ${chat.boostLevel}", color = colors.text, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                                        }
                                        Text("${chat.boostCount} تعزيز", color = colors.textMuted, style = MaterialTheme.typography.labelSmall)
                                    }
                                    LinearProgressIndicator(
                                        progress = { ((chat.boostCount % 5) / 5f).coerceIn(0.05f, 1f) },
                                        color = Color(0xFFFF9F0A),
                                        trackColor = colors.accentSoft,
                                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape)
                                    )
                                    OutlinedButton(onClick = onBoost, shape = CircleShape, modifier = Modifier.fillMaxWidth()) {
                                        Icon(Icons.Rounded.Bolt, contentDescription = null, tint = Color(0xFFFF9F0A), modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("تعزيز القناة (+1)", color = Color(0xFFFF9F0A))
                                    }
                                }
                            }
                        }

                        item {
                            IosGroupedCard(cornerRadius = 14.dp) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("الاسم") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("الوصف") }, maxLines = 2, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                                    OutlinedTextField(value = username, onValueChange = { username = it.trimStart('@').lowercase() }, label = { Text("المعرّف") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                                    OutlinedTextField(value = welcome, onValueChange = { welcome = it }, label = { Text("رسالة الترحيب") }, maxLines = 2, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                                }
                            }
                        }

                        item {
                            IosGroupedCard(cornerRadius = 14.dp) {
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                                    ChannelSwitchRow("خاصة (رابط دعوة)", isPrivate) { isPrivate = it }
                                    HorizontalDivider(color = colors.hairline)
                                    ChannelSwitchRow("التعليقات", comments) { comments = it }
                                    HorizontalDivider(color = colors.hairline)
                                    ChannelSwitchRow("توقيع المنشورات", sign) { sign = it }
                                    HorizontalDivider(color = colors.hairline)
                                    ChannelSwitchRow("التفاعلات", reactions) { reactions = it }
                                }
                            }
                        }

                        item {
                            IosGroupedCard(cornerRadius = 14.dp) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("التفاعلات المسموحة", color = colors.text, style = MaterialTheme.typography.labelLarge)
                                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        ALL_CHANNEL_REACTIONS.forEach { emoji ->
                                            val sel = emoji in allowedReactions
                                            Box(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(CircleShape)
                                                    .background(if (sel) colors.accentSoft else colors.glassBg)
                                                    .border(if (sel) 1.5.dp else 0.5.dp, if (sel) colors.accent else colors.glassBorder, CircleShape)
                                                    .clickable {
                                                        allowedReactions = if (sel && allowedReactions.size > 1) allowedReactions - emoji else if (!sel) allowedReactions + emoji else allowedReactions
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                AppleEmojiGlyph(emoji = emoji, size = 18.dp)
                                            }
                                        }
                                    }
                                    Text("لون المظهر المميز", color = colors.text, style = MaterialTheme.typography.labelLarge)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        CHANNEL_ACCENTS.forEach { hex ->
                                            val col = Color(android.graphics.Color.parseColor(hex))
                                            val active = themeAccent == hex
                                            Box(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .background(col)
                                                    .border(if (active) 2.5.dp else 0.dp, colors.text, CircleShape)
                                                    .clickable { themeAccent = hex }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            OutlinedButton(
                                onClick = { onDeleteChannel(); onDismiss() },
                                border = BorderStroke(1.dp, colors.danger.copy(alpha = 0.45f)),
                                shape = CircleShape,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("حذف القناة نهائياً", color = colors.danger)
                            }
                        }
                    }

                    "members" -> {
                        val members = chat.memberIds.mapNotNull { id -> allUsers.find { it.id == id } }
                        if (members.isEmpty()) {
                            item {
                                Text("لا يوجد أعضاء لعرضهم", color = colors.textMuted, modifier = Modifier.padding(12.dp))
                            }
                        } else {
                            items(members, key = { it.id }) { m ->
                                val isOwner = m.id == chat.ownerId
                                val isAdmin = m.id in chat.adminIds
                                val perms = chat.adminPermissions[m.id] ?: ChannelAdminPermissions()
                                val expanded = expandedAdminUserId == m.id
                                IosGroupedCard(cornerRadius = 14.dp) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            SumerAvatar(m.name, m.avatarUrl, m.avatarGradient, size = 36.dp)
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(m.name, color = colors.text, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text(
                                                    when {
                                                        isOwner -> "المالك"
                                                        isAdmin -> "مشرف"
                                                        else -> "@${m.username}"
                                                    },
                                                    color = if (isOwner || isAdmin) colors.accent else colors.textMuted,
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                            }
                                            if (!isOwner) {
                                                IconButton(onClick = { expandedAdminUserId = if (expanded) null else m.id }) {
                                                    Icon(Icons.Rounded.Security, contentDescription = "صلاحيات", tint = colors.accent, modifier = Modifier.size(18.dp))
                                                }
                                                IconButton(onClick = { onRemoveMember(m.id) }) {
                                                    Icon(Icons.Rounded.PersonRemove, contentDescription = "حظر وإزالة", tint = colors.danger, modifier = Modifier.size(18.dp))
                                                }
                                            }
                                        }
                                        if (expanded && !isOwner) {
                                            HorizontalDivider(color = colors.hairline)
                                            ChannelSwitchRow("نشر الرسائل", perms.canPost) { onUpdateAdminPerms(m.id, perms.copy(canPost = it)) }
                                            ChannelSwitchRow("تعديل الرسائل", perms.canEditMessages) { onUpdateAdminPerms(m.id, perms.copy(canEditMessages = it)) }
                                            ChannelSwitchRow("حذف الرسائل", perms.canDelete) { onUpdateAdminPerms(m.id, perms.copy(canDelete = it)) }
                                            ChannelSwitchRow("تعديل المعلومات", perms.canChangeInfo) { onUpdateAdminPerms(m.id, perms.copy(canChangeInfo = it)) }
                                            ChannelSwitchRow("إضافة مشرفين", perms.canAddAdmins) { onUpdateAdminPerms(m.id, perms.copy(canAddAdmins = it)) }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        if (channelLogs.isEmpty()) {
                            item {
                                Text("لا توجد أحداث مسجّلة حتى الآن", color = colors.textMuted, modifier = Modifier.padding(12.dp))
                            }
                        } else {
                            items(channelLogs, key = { it.id }) { log ->
                                IosGroupedCard(cornerRadius = 14.dp) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(log.actorName, color = colors.accent, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                            Text(TimeUtils.formatRelativeArabic(log.createdAt), color = colors.textMuted, style = MaterialTheme.typography.labelSmall)
                                        }
                                        Text(log.summary, color = colors.text, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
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
                    onSave(title, desc, username, isPrivate, comments, sign, reactions, welcome, allowedReactions, themeAccent)
                    onDismiss()
                }
            ) { Text("حفظ", color = Color.White) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إغلاق") } }
    )
}

@Composable
private fun ChannelSwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val colors = LocalSumerColors.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = colors.text, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onCheckedChange, colors = iosSwitchColors())
    }
}

@Composable
fun BotSettingsModal(
    bot: SGUser,
    onSave: (name: String, bio: String, desc: String, disabled: Boolean, cmds: List<BotCommand>, btns: List<InlineBotButton>, ars: List<BotAutoReply>) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalSumerColors.current
    var name by remember { mutableStateOf(bot.name) }
    var bio by remember { mutableStateOf(bot.bio) }
    var desc by remember { mutableStateOf(bot.botDescription.orEmpty()) }
    var disabled by remember { mutableStateOf(bot.botDisabled) }

    var cmds by remember { mutableStateOf(bot.botCommands) }
    var cmdKey by remember { mutableStateOf("") }
    var cmdReply by remember { mutableStateOf("") }

    var btns by remember { mutableStateOf(bot.botButtons) }
    var btnLabel by remember { mutableStateOf("") }
    var btnAction by remember { mutableStateOf("") }

    var ars by remember { mutableStateOf(bot.botAutoReplies) }
    var arKey by remember { mutableStateOf("") }
    var arReply by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = colors.surface,
        title = { Text("إعدادات البوت @${bot.username}", color = colors.text, fontWeight = FontWeight.Bold) },
        text = {
            LazyColumn(modifier = Modifier.height(380.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    IosGroupedCard(cornerRadius = 14.dp) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("اسم البوت") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("النبذة") }, maxLines = 2, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("الوصف") }, maxLines = 2, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                            ChannelSwitchRow("إيقاف البوت مؤقتاً", disabled) { disabled = it }
                        }
                    }
                }

                // Commands editor
                item {
                    IosGroupedCard(cornerRadius = 14.dp) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("الأوامر (${cmds.size})", color = colors.accent, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                            cmds.forEach { c ->
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Text("/${c.command} → ${c.replyText.orEmpty().ifBlank { c.description }}", color = colors.text, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    IconButton(onClick = { cmds = cmds.filterNot { it.command == c.command } }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "حذف", tint = colors.danger, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedTextField(value = cmdKey, onValueChange = { cmdKey = it }, placeholder = { Text("start") }, singleLine = true, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(0.4f))
                                OutlinedTextField(value = cmdReply, onValueChange = { cmdReply = it }, placeholder = { Text("الرد") }, singleLine = true, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(0.6f))
                            }
                            OutlinedButton(
                                shape = CircleShape,
                                onClick = {
                                    if (cmdKey.isNotBlank()) {
                                        val clean = cmdKey.trim().trimStart('/')
                                        cmds = cmds + BotCommand(clean, clean, cmdReply.trim())
                                        cmdKey = ""; cmdReply = ""
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("إضافة أمر") }
                        }
                    }
                }

                // Inline buttons editor
                item {
                    IosGroupedCard(cornerRadius = 14.dp) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("الأزرار التفاعلية (${btns.size})", color = colors.accent, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                            btns.forEachIndexed { idx, b ->
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Text("${b.label} (${b.action})", color = colors.text, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    IconButton(onClick = { btns = btns.filterIndexed { i, _ -> i != idx } }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "حذف", tint = colors.danger, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedTextField(value = btnLabel, onValueChange = { btnLabel = it }, placeholder = { Text("عنوان الزر") }, singleLine = true, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(0.5f))
                                OutlinedTextField(value = btnAction, onValueChange = { btnAction = it }, placeholder = { Text("الأمر") }, singleLine = true, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(0.5f))
                            }
                            OutlinedButton(
                                shape = CircleShape,
                                onClick = {
                                    if (btnLabel.isNotBlank() && btnAction.isNotBlank()) {
                                        btns = btns + InlineBotButton(btnLabel.trim(), btnAction.trim())
                                        btnLabel = ""; btnAction = ""
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("إضافة زر") }
                        }
                    }
                }

                // Auto-replies editor
                item {
                    IosGroupedCard(cornerRadius = 14.dp) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("الردود التلقائية (${ars.size})", color = colors.accent, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                            ars.forEach { r ->
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Text("${r.keyword} → ${r.reply}", color = colors.text, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    IconButton(onClick = { ars = ars.filterNot { it.id == r.id } }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "حذف", tint = colors.danger, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedTextField(value = arKey, onValueChange = { arKey = it }, placeholder = { Text("كلمة مفتاحية") }, singleLine = true, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(0.45f))
                                OutlinedTextField(value = arReply, onValueChange = { arReply = it }, placeholder = { Text("الرد") }, singleLine = true, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(0.55f))
                            }
                            OutlinedButton(
                                shape = CircleShape,
                                onClick = {
                                    if (arKey.isNotBlank() && arReply.isNotBlank()) {
                                        ars = ars + BotAutoReply("ar-${UUID.randomUUID().toString().take(6)}", arKey.trim(), arReply.trim())
                                        arKey = ""; arReply = ""
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("إضافة رد تلقائي") }
                        }
                    }
                }

                item {
                    OutlinedButton(
                        onClick = onDelete,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, colors.danger.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("حذف البوت", color = colors.danger)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                shape = CircleShape,
                onClick = {
                    onSave(name, bio, desc, disabled, cmds, btns, ars)
                    onDismiss()
                }
            ) { Text("حفظ", color = Color.White) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}
