package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.SumerGramUiState
import com.example.ui.components.GlassCircleButton
import com.example.ui.components.SumerAvatar
import com.example.ui.components.VerifiedBadgeIcon
import com.example.ui.components.liquidGlassSurface
import com.example.ui.theme.LocalSumerColors
import com.example.ui.theme.ambientGlassBackdrop

@Composable
fun DeveloperPanelScreen(
    state: SumerGramUiState,
    initialTab: String = "users",
    onClose: () -> Unit,
    onUpdateUser: (String, VerificationBadge?, UserRole?, Boolean?, Int, Boolean?) -> Unit,
    onUpdateChatBadge: (String, VerificationBadge) -> Unit,
    onDeleteChat: (String) -> Unit,
    onSaveGift: (GiftCatalogItem) -> Unit,
    onDeleteGift: (String) -> Unit,
    onUpdateTonWallet: (String) -> Unit,
    onResolveTonOrder: (String, Boolean) -> Unit,
    onAddSticker: (String, String, String, String) -> Unit,
    onDeleteSticker: (String) -> Unit,
    onReplySupport: (SupportInboxItem, String) -> Unit,
    onBroadcast: (String) -> Unit,
    onNotify: (String) -> Unit
) {
    BackHandler { onClose() }

    val colors = LocalSumerColors.current
    val clipboard = LocalClipboardManager.current
    var tab by remember { mutableStateOf(initialTab) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ambientGlassBackdrop(colors))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .liquidGlassSurface(cornerRadius = 24.dp, strong = true, elevation = 12.dp)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Rounded.Shield, contentDescription = null, tint = colors.accent)
                Column {
                    Text("لوحة المطور والتوثيق", style = MaterialTheme.typography.titleMedium, color = colors.text, fontWeight = FontWeight.Bold)
                    Text("${state.persisted.users.size} عضو · ${state.persisted.chats.size} محادثة", style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
                }
            }
            GlassCircleButton(onClick = onClose, contentDescription = "إغلاق", testTag = "dev_panel_close") {
                Icon(Icons.Rounded.Close, contentDescription = null, tint = colors.text)
            }
        }

        // Tabs bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "users" to "الأعضاء",
                "gifts" to "الهدايا",
                "ton" to "TON",
                "support" to "الدعم",
                "chats" to "المحادثات",
                "stickers" to "الملصقات",
                "broadcast" to "إذاعة",
                "sql" to "SQL"
            ).forEach { (id, lbl) ->
                val active = tab == id
                Surface(
                    shape = CircleShape,
                    color = if (active) colors.accent else colors.surface,
                    modifier = Modifier.clickable { tab = id }
                ) {
                    Text(lbl, color = if (active) Color.White else colors.textMuted, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (tab == "users") {
                items(state.persisted.users, key = { it.id }) { u ->
                    Box(modifier = Modifier.fillMaxWidth().liquidGlassSurface(cornerRadius = 20.dp)) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                SumerAvatar(u.name, u.avatarUrl, u.avatarGradient, size = 40.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(u.name, color = colors.text, style = MaterialTheme.typography.titleSmall)
                                        VerifiedBadgeIcon(u.badge, size = 14.dp)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text("@${u.username}", color = colors.textMuted, style = MaterialTheme.typography.labelSmall)
                                        Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(12.dp))
                                        Text("${u.starsBalance}", color = colors.textMuted, style = MaterialTheme.typography.labelSmall)
                                        if (u.isPremium) {
                                            Icon(Icons.Rounded.WorkspacePremium, contentDescription = "مميز", tint = Color(0xFFF59E0B), modifier = Modifier.size(13.dp))
                                        }
                                    }
                                }
                            }
                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(onClick = { onUpdateUser(u.id, VerificationBadge.blue, null, null, 0, null) }) { Text("توثيق أزرق", fontSize = 11.sp) }
                                OutlinedButton(onClick = { onUpdateUser(u.id, VerificationBadge.gold, null, null, 0, null) }) { Text("ذهبي", fontSize = 11.sp) }
                                OutlinedButton(onClick = { onUpdateUser(u.id, null, null, null, 200, null) }) {
                                    Text("+200", fontSize = 11.sp)
                                    Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(13.dp))
                                }
                                OutlinedButton(onClick = { onUpdateUser(u.id, null, null, null, 0, !u.isPremium) }) { Text(if (u.isPremium) "إلغاء مميز" else "منح مميز", fontSize = 11.sp) }
                                OutlinedButton(onClick = { onUpdateUser(u.id, null, null, !u.isBanned, 0, null) }) { Text(if (u.isBanned) "فك حظر" else "حظر", color = colors.danger, fontSize = 11.sp) }
                            }
                        }
                    }
                }
            }

            if (tab == "gifts") {
                item {
                    var title by remember { mutableStateOf("") }
                    var emoji by remember { mutableStateOf("👑") }
                    var price by remember { mutableStateOf("150") }
                    Box(modifier = Modifier.fillMaxWidth().liquidGlassSurface(cornerRadius = 20.dp)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("إضافة هدية مخصصة (@SumerGiftsBot)", color = colors.text, style = MaterialTheme.typography.titleSmall)
                            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("اسم الهدية") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = emoji, onValueChange = { emoji = it }, label = { Text("إيموجي") }, singleLine = true, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("السعر بالنجوم") }, singleLine = true, modifier = Modifier.weight(1f))
                            }
                            Button(colors = ButtonDefaults.buttonColors(containerColor = colors.accent), onClick = {
                                if (title.isNotBlank()) {
                                    onSaveGift(GiftCatalogItem(id = "cg-${System.currentTimeMillis()}", emoji = emoji, title = title, titleEn = title, starsCost = price.toIntOrNull() ?: 50, rarity = GiftRarity.upgraded, isCustom = true))
                                    title = ""
                                }
                            }, modifier = Modifier.fillMaxWidth()) { Text("إضافة إلى الكتالوج", color = Color.White) }
                        }
                    }
                }
                items(state.persisted.customGifts, key = { it.id }) { g ->
                    Box(modifier = Modifier.fillMaxWidth().liquidGlassSurface(cornerRadius = 18.dp)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("${g.emoji} ${g.title}", color = colors.text)
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(14.dp))
                                Text("${g.starsCost}", color = colors.textMuted)
                            }
                            IconButton(onClick = { onDeleteGift(g.id) }) { Icon(Icons.Rounded.Delete, contentDescription = "حذف", tint = colors.danger) }
                        }
                    }
                }
            }

            if (tab == "ton") {
                item {
                    var wallet by remember { mutableStateOf(state.persisted.settings.tonWallet) }
                    Box(modifier = Modifier.fillMaxWidth().liquidGlassSurface(cornerRadius = 20.dp)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = wallet, onValueChange = { wallet = it }, label = { Text("عنوان محفظة TON") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Button(onClick = { onUpdateTonWallet(wallet) }, modifier = Modifier.fillMaxWidth()) { Text("حفظ المحفظة") }
                        }
                    }
                }
                items(state.persisted.tonOrders, key = { it.id }) { order ->
                    Box(modifier = Modifier.fillMaxWidth().liquidGlassSurface(cornerRadius = 20.dp)) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("${order.userName} (@${order.userHandle}) — ${order.packageLabel}", color = colors.text, fontWeight = FontWeight.Bold)
                            Text("${order.tonAmount} TON · الحالة: ${order.status.name}", color = colors.textMuted, style = MaterialTheme.typography.labelSmall)
                            if (order.status == TonOrderStatus.pending) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { onResolveTonOrder(order.id, true) }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))) { Text("موافقة", color = Color.White) }
                                    OutlinedButton(onClick = { onResolveTonOrder(order.id, false) }) { Text("رفض", color = colors.danger) }
                                }
                            }
                        }
                    }
                }
            }

            if (tab == "support") {
                val openTickets = state.persisted.supportInbox.filter { !it.fromOwner }
                items(openTickets, key = { it.id }) { t ->
                    var reply by remember { mutableStateOf("") }
                    Box(modifier = Modifier.fillMaxWidth().liquidGlassSurface(cornerRadius = 20.dp)) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("${t.userName} (@${t.userUsername})", color = colors.accent, fontWeight = FontWeight.Bold)
                            Text(t.text, color = colors.text)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(value = reply, onValueChange = { reply = it }, placeholder = { Text("اكتب الرد...") }, singleLine = true, modifier = Modifier.weight(1f))
                                Button(onClick = { if (reply.isNotBlank()) { onReplySupport(t, reply); reply = "" } }) { Text("إرسال") }
                            }
                        }
                    }
                }
            }

            if (tab == "chats") {
                items(state.persisted.chats, key = { it.id }) { c ->
                    Box(modifier = Modifier.fillMaxWidth().liquidGlassSurface(cornerRadius = 20.dp)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                                SumerAvatar(c.title, c.avatarUrl, c.avatarGradient, size = 38.dp, kind = c.type.name)
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(c.title, color = colors.text, style = MaterialTheme.typography.titleSmall)
                                        VerifiedBadgeIcon(c.badge, size = 14.dp)
                                    }
                                    Text(c.type.name, color = colors.textMuted, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            Row {
                                OutlinedButton(onClick = { onUpdateChatBadge(c.id, if (c.badge == VerificationBadge.gold) VerificationBadge.blue else VerificationBadge.gold) }) { Text("توثيق", fontSize = 11.sp) }
                                IconButton(onClick = { onDeleteChat(c.id) }) { Icon(Icons.Rounded.Delete, contentDescription = "حذف", tint = colors.danger) }
                            }
                        }
                    }
                }
            }

            if (tab == "stickers") {
                item {
                    var pack by remember { mutableStateOf("ملصقات المطور") }
                    var emoji by remember { mutableStateOf("🔥") }
                    var label by remember { mutableStateOf("") }
                    Box(modifier = Modifier.fillMaxWidth().liquidGlassSurface(cornerRadius = 20.dp)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = pack, onValueChange = { pack = it }, label = { Text("اسم الحزمة") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = emoji, onValueChange = { emoji = it }, label = { Text("إيموجي") }, singleLine = true, modifier = Modifier.weight(0.4f))
                                OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("تسمية") }, singleLine = true, modifier = Modifier.weight(0.6f))
                            }
                            Button(onClick = { onAddSticker(pack, emoji, label, "#007AFF"); label = "" }, modifier = Modifier.fillMaxWidth()) { Text("إضافة ملصق") }
                        }
                    }
                }
                items(state.persisted.stickers, key = { it.id }) { s ->
                    Box(modifier = Modifier.fillMaxWidth().liquidGlassSurface(cornerRadius = 18.dp)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${s.emoji} ${s.label} (${s.packName})", color = colors.text)
                            IconButton(onClick = { onDeleteSticker(s.id) }) { Icon(Icons.Rounded.Delete, contentDescription = "حذف", tint = colors.danger) }
                        }
                    }
                }
            }

            if (tab == "broadcast") {
                item {
                    var text by remember { mutableStateOf("") }
                    Box(modifier = Modifier.fillMaxWidth().liquidGlassSurface(cornerRadius = 20.dp)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("بث إعلان في قناة سومرگرام الرسمية", color = colors.text, style = MaterialTheme.typography.titleSmall)
                            OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text("نص الإعلان") }, minLines = 4, modifier = Modifier.fillMaxWidth())
                            Button(colors = ButtonDefaults.buttonColors(containerColor = colors.accent), onClick = {
                                if (text.isNotBlank()) { onBroadcast(text); text = "" }
                            }, modifier = Modifier.fillMaxWidth()) { Text("نشر الآن", color = Color.White) }
                        }
                    }
                }
            }

            if (tab == "sql") {
                item {
                    Box(modifier = Modifier.fillMaxWidth().liquidGlassSurface(cornerRadius = 20.dp)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("مخطط Supabase SQL", color = colors.text, style = MaterialTheme.typography.titleSmall)
                                OutlinedButton(onClick = {
                                    clipboard.setText(AnnotatedString(CatalogData.SUPABASE_SCHEMA_SQL))
                                    onNotify("تم نسخ كود SQL")
                                }) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = null)
                                    Text(" نسخ")
                                }
                            }
                            Text(CatalogData.SUPABASE_SCHEMA_SQL, color = colors.textMuted, fontSize = 11.sp, lineHeight = 16.sp)
                        }
                    }
                }
            }
        }
    }
}
