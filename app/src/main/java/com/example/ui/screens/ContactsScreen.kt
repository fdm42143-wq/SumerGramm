package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TimeUtils
import com.example.ui.SumerGramUiState
import com.example.ui.components.GlassCircleButton
import com.example.ui.components.SumerAvatar
import com.example.ui.components.VerifiedBadgeIcon
import com.example.ui.components.liquidGlassSurface
import com.example.ui.theme.LocalSumerColors
import com.example.ui.theme.ambientGlassBackdrop

@Composable
fun ContactsScreen(
    state: SumerGramUiState,
    onStartChat: (String) -> Unit,
    onSaveAlias: (String, String) -> Unit,
    onNotify: (String) -> Unit
) {
    val colors = LocalSumerColors.current
    val clipboard = LocalClipboardManager.current
    val me = state.currentUser ?: return
    var search by remember { mutableStateOf("") }
    var addDialogOpen by remember { mutableStateOf(false) }

    val allContacts = remember(state.persisted.users, search, state.persisted.contactAliases) {
        val q = search.trim().trimStart('@').lowercase()
        state.persisted.users
            .filter { it.id != me.id && !it.isBanned }
            .filter {
                q.isEmpty() ||
                    state.displayNameForUser(it).lowercase().contains(q) ||
                    it.username.lowercase().contains(q)
            }
            .sortedBy { state.displayNameForUser(it).lowercase() }
    }

    val saved = allContacts.filter { state.aliasFor(it.id).isNotBlank() }
    val bots = allContacts.filter { it.isBot }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ambientGlassBackdrop(colors))
    ) {
        // Liquid Glass Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.glassBgStrong.copy(alpha = if (colors.isDark) 0.84f else 0.90f))
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(Modifier.width(42.dp))
                Box(
                    modifier = Modifier
                        .liquidGlassSurface(cornerRadius = 26.dp, strong = true, elevation = 6.dp)
                        .padding(horizontal = 18.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = "جهات الاتصال",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.text,
                        fontWeight = FontWeight.Bold
                    )
                }
                GlassCircleButton(
                    onClick = { addDialogOpen = true },
                    contentDescription = "إضافة جهة اتصال",
                    testTag = "contacts_add_button"
                ) {
                    Icon(Icons.Rounded.PersonAdd, contentDescription = null, tint = colors.accent, modifier = Modifier.size(19.dp))
                }
            }

            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("بحث في جهات الاتصال أو البوتات...", color = colors.textMuted, fontSize = 13.5.sp) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = colors.textMuted, modifier = Modifier.size(18.dp)) },
                trailingIcon = {
                    if (search.isNotEmpty()) {
                        IconButton(onClick = { search = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "مسح", tint = colors.textMuted, modifier = Modifier.size(18.dp))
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
                    .testTag("contacts_search_input")
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 114.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassSurface(cornerRadius = 22.dp, strong = false, elevation = 4.dp)
                        .testTag("contacts_invite_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                clipboard.setText(AnnotatedString("sg.me/${me.username}"))
                                onNotify("تم نسخ رابط الدعوة sg.me/${me.username}")
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, tint = colors.accent)
                        Text("دعوة أصدقاء إلى سومرگرام", color = colors.accent, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = colors.accent.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
                    }
                }
            }

            if (saved.isNotEmpty()) {
                item {
                    Text("جهات الاتصال المحفوظة (${saved.size})", color = colors.textMuted, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 6.dp))
                }
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlassSurface(cornerRadius = 22.dp, strong = false, elevation = 4.dp)
                    ) {
                        saved.forEachIndexed { idx, u ->
                            if (idx > 0) HorizontalDivider(color = colors.hairline)
                            ContactRow(
                                name = state.displayNameForUser(u),
                                subtitle = TimeUtils.formatLastSeenArabic(u.lastSeen, u.isOnline, state.persisted.privacy.hideLastSeen),
                                avatarUrl = u.avatarUrl,
                                gradient = u.avatarGradient,
                                badge = u.badge,
                                isBot = u.isBot,
                                isOnline = u.isOnline,
                                onClick = { onStartChat(u.id) }
                            )
                        }
                    }
                }
            }

            if (bots.isNotEmpty()) {
                item {
                    Text("البوتات والخدمات الرسمية", color = colors.textMuted, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 6.dp))
                }
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlassSurface(cornerRadius = 22.dp, strong = false, elevation = 4.dp)
                    ) {
                        bots.forEachIndexed { idx, u ->
                            if (idx > 0) HorizontalDivider(color = colors.hairline)
                            ContactRow(
                                name = u.name,
                                subtitle = "@${u.username}",
                                avatarUrl = u.avatarUrl,
                                gradient = u.avatarGradient,
                                badge = u.badge,
                                isBot = true,
                                isOnline = true,
                                onClick = { onStartChat(u.id) }
                            )
                        }
                    }
                }
            }

            if (saved.isEmpty() && search.isBlank()) {
                item {
                    Text(
                        text = "أضف أصدقاءك باليوزر من زر (+) بالأعلى ليظهروا هنا دائماً.",
                        color = colors.textMuted,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp)
                    )
                }
            }
        }
    }

    if (addDialogOpen) {
        var handle by remember { mutableStateOf("") }
        var alias by remember { mutableStateOf("") }
        var err by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { addDialogOpen = false },
            containerColor = colors.surface,
            title = { Text("إضافة جهة اتصال", color = colors.text) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = handle,
                        onValueChange = { handle = it; err = null },
                        placeholder = { Text("@username") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = alias,
                        onValueChange = { alias = it },
                        placeholder = { Text("اسم مخصص (اختياري)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (!err.isNullOrBlank()) {
                        Text(err ?: "", color = colors.danger, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                    onClick = {
                        val clean = handle.trim().trimStart('@').lowercase()
                        val found = state.persisted.users.find { it.username.equals(clean, ignoreCase = true) && it.id != me.id }
                        if (found == null) {
                            err = "لم يتم العثور على مستخدم بهذا اليوزر"
                        } else {
                            onSaveAlias(found.id, alias.trim().ifBlank { found.name })
                            addDialogOpen = false
                            onStartChat(found.id)
                        }
                    }
                ) { Text("حفظ وفتح محادثة", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { addDialogOpen = false }) { Text("إلغاء") }
            }
        )
    }
}

@Composable
private fun ContactRow(
    name: String,
    subtitle: String,
    avatarUrl: String?,
    gradient: String,
    badge: com.example.data.VerificationBadge,
    isBot: Boolean,
    isOnline: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalSumerColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SumerAvatar(name = name, imageUrl = avatarUrl, gradient = gradient, size = 44.dp, isOnline = isOnline)
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(name, style = MaterialTheme.typography.titleSmall, color = colors.text, fontWeight = FontWeight.SemiBold)
                VerifiedBadgeIcon(badge, size = 14.dp)
                if (isBot) Icon(Icons.Rounded.SmartToy, contentDescription = "بوت", tint = colors.accent, modifier = Modifier.size(14.dp))
            }
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = if (isOnline && !isBot) colors.accent else colors.textMuted)
        }
    }
}
