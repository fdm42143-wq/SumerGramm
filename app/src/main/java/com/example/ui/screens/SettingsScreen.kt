package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.SumerGramUiState
import com.example.ui.components.GlassCircleButton
import com.example.ui.components.IosGroupedCard
import com.example.ui.components.SumerAvatar
import com.example.ui.components.VerifiedBadgeIcon
import com.example.ui.components.liquidGlassSurface
import com.example.ui.theme.LocalSumerColors
import com.example.ui.theme.ambientGlassBackdrop
import com.example.ui.theme.iosSwitchColors

@Composable
fun SettingsScreen(
    state: SumerGramUiState,
    onOpenMyProfile: () -> Unit,
    onOpenSaved: () -> Unit,
    onOpenFolders: () -> Unit,
    onOpenNewBot: () -> Unit = {},
    onOpenDeveloper: () -> Unit,
    onAskSupport: () -> Unit,
    onSwitchAccount: (String) -> Unit,
    onAddAccount: () -> Unit,
    onChangeThemeId: (AppThemeId) -> Unit,
    onChangeWallpaper: (WallpaperStyle) -> Unit,
    onChangeLanguage: (AppLanguage) -> Unit,
    onChangeFontSize: (Float) -> Unit,
    onChangeBubbleStyle: (BubbleStyle) -> Unit,
    onUpdateNotifications: (NotificationSettings) -> Unit,
    onUpdatePrivacy: (PrivacySettings) -> Unit,
    onSetPasscode: (String?) -> Unit,
    onSubmitTonOrder: (TonOrderType, String, String, Double, Int?, Int?, String) -> Unit,
    onLockNow: () -> Unit,
    onLogout: () -> Unit,
    onNotify: (String) -> Unit
) {
    val colors = LocalSumerColors.current
    val clipboard = LocalClipboardManager.current
    val me = state.currentUser ?: return
    val isEn = state.persisted.language == AppLanguage.en
    var sub by remember { mutableStateOf("main") }

    if (sub != "main") {
        BackHandler { sub = "main" }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ambientGlassBackdrop(colors))
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (sub != "main") {
                GlassCircleButton(onClick = { sub = "main" }, contentDescription = "رجوع", testTag = "settings_back_btn") {
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = colors.accent, modifier = Modifier.size(19.dp))
                }
            } else {
                Spacer(Modifier.width(42.dp))
            }

            Box(
                modifier = Modifier.liquidGlassSurface(cornerRadius = 26.dp, strong = true, elevation = 10.dp)
            ) {
                Text(
                    text = when (sub) {
                        "appearance" -> if (isEn) "Appearance" else "المظهر والثيمات"
                        "privacy" -> if (isEn) "Privacy & Security" else "الخصوصية والأمان"
                        "notifications" -> if (isEn) "Notifications" else "الإشعارات والأصوات"
                        "stars" -> if (isEn) "SumerGram Stars" else "نجوم سومرگرام"
                        "data" -> if (isEn) "Data & Storage" else "البيانات والتخزين"
                        "help" -> if (isEn) "Help" else "المساعدة"
                        else -> if (isEn) "Settings" else "الإعدادات"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.text,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
            }
            Spacer(Modifier.width(42.dp))
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (sub == "main") {
                // Profile Card
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlassSurface(cornerRadius = 24.dp, strong = true, elevation = 10.dp)
                            .clickable { onOpenMyProfile() }
                            .testTag("settings_profile_card")
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            SumerAvatar(name = me.name, imageUrl = me.avatarUrl, gradient = me.avatarGradient, size = 56.dp, isOnline = true)
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(me.name, style = MaterialTheme.typography.titleMedium, color = colors.text, fontWeight = FontWeight.Bold)
                                    VerifiedBadgeIcon(me.badge, size = 16.dp)
                                }
                                Text("@${me.username}", style = MaterialTheme.typography.bodySmall, color = colors.accent)
                            }
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = null, tint = colors.textMuted)
                        }
                    }
                }

                // Multi-account switcher
                item {
                    IosGroupedCard(cornerRadius = 14.dp) {
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            state.savedAccounts.forEach { acc ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSwitchAccount(acc.id) }
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    SumerAvatar(acc.name, acc.avatarUrl, acc.avatarGradient, size = 34.dp)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(acc.name, color = colors.text, style = MaterialTheme.typography.labelLarge)
                                        Text("@${acc.username}", color = colors.textMuted, style = MaterialTheme.typography.labelSmall)
                                    }
                                    if (acc.id == me.id) Icon(Icons.Rounded.Check, contentDescription = "نشط", tint = colors.accent)
                                }
                            }
                            if (state.savedAccounts.size < (if (me.isPremium) 5 else 2)) {
                                HorizontalDivider(color = colors.hairline)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onAddAccount() }
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, tint = colors.accent)
                                    Text("إضافة حساب آخر", color = colors.accent, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }

                // Primary group
                item {
                    IosGroupedCard(cornerRadius = 14.dp) {
                        SettingsRow(Icons.Rounded.Bookmark, "الرسائل المحفوظة", Color(0xFF0A84FF), onClick = onOpenSaved)
                        HorizontalDivider(color = colors.hairline, modifier = Modifier.padding(start = 60.dp))
                        SettingsRow(Icons.Rounded.Folder, "مجلدات المحادثات", Color(0xFF6366F1), onClick = onOpenFolders)
                        HorizontalDivider(color = colors.hairline, modifier = Modifier.padding(start = 60.dp))
                        SettingsRow(Icons.Rounded.SmartToy, "إنشاء بوت جديد", Color(0xFF0EA5E9), onClick = onOpenNewBot)
                        HorizontalDivider(color = colors.hairline, modifier = Modifier.padding(start = 60.dp))
                        SettingsRow(Icons.Rounded.Star, "نجوم سومرگرام (${me.starsBalance})", Color(0xFFF59E0B), onClick = { sub = "stars" })
                        if (state.isDeveloper) {
                            HorizontalDivider(color = colors.hairline, modifier = Modifier.padding(start = 60.dp))
                            SettingsRow(Icons.Rounded.Shield, "لوحة المطور والتوثيق", Color(0xFF2AABEE), onClick = onOpenDeveloper)
                        }
                    }
                }

                // Preferences group
                item {
                    IosGroupedCard(cornerRadius = 14.dp) {
                        SettingsRow(Icons.Rounded.Palette, "المظهر والثيمات (7 ثيمات)", Color(0xFFEC4899), onClick = { sub = "appearance" })
                        HorizontalDivider(color = colors.hairline, modifier = Modifier.padding(start = 60.dp))
                        SettingsRow(Icons.Rounded.Notifications, "الإشعارات والأصوات", Color(0xFFEF4444), onClick = { sub = "notifications" })
                        HorizontalDivider(color = colors.hairline, modifier = Modifier.padding(start = 60.dp))
                        SettingsRow(Icons.Rounded.Lock, "الخصوصية والأمان وقفل الرمز", Color(0xFF34C759), onClick = { sub = "privacy" })
                        HorizontalDivider(color = colors.hairline, modifier = Modifier.padding(start = 60.dp))
                        SettingsRow(Icons.Rounded.Storage, "البيانات والتخزين", Color(0xFF06B6D4), onClick = { sub = "data" })
                        HorizontalDivider(color = colors.hairline, modifier = Modifier.padding(start = 60.dp))
                        SettingsRow(Icons.Rounded.Language, if (isEn) "Language: English" else "اللغة: العربية", Color(0xFF8B5CF6)) {
                            onChangeLanguage(if (isEn) AppLanguage.ar else AppLanguage.en)
                        }
                        HorizontalDivider(color = colors.hairline, modifier = Modifier.padding(start = 60.dp))
                        SettingsRow(Icons.Rounded.HelpOutline, "المساعدة والدعم الرسمي", Color(0xFF64748B), onClick = { sub = "help" })
                    }
                }

                // Logout
                item {
                    OutlinedButton(
                        onClick = onLogout,
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.dp, colors.danger.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("settings_logout_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = colors.danger)
                        Spacer(Modifier.width(8.dp))
                        Text("تسجيل الخروج", color = colors.danger, style = MaterialTheme.typography.titleSmall)
                    }
                }
            }

            if (sub == "appearance") {
                item {
                    Text("اختر الثيم المفضل", color = colors.textMuted, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 4.dp))
                }
                item {
                    IosGroupedCard(cornerRadius = 14.dp) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            APP_THEMES.forEach { opt ->
                                val active = state.persisted.themeId == opt.id
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (active) colors.accentSoft else Color.Transparent)
                                        .clickable { onChangeThemeId(opt.id) }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(Color(opt.bgHex))
                                            .border(2.5.dp, Color(opt.accentHex), CircleShape)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(opt.nameAr, color = colors.text, style = MaterialTheme.typography.titleSmall)
                                        Text(opt.nameEn, color = colors.textMuted, style = MaterialTheme.typography.labelSmall)
                                    }
                                    if (active) Icon(Icons.Rounded.Check, contentDescription = "مفعل", tint = colors.accent)
                                }
                            }
                        }
                    }
                }
                item {
                    IosGroupedCard(cornerRadius = 14.dp) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("خلفية المحادثات", color = colors.text, style = MaterialTheme.typography.titleSmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(
                                    WallpaperStyle.sumer to "سومر",
                                    WallpaperStyle.aurora to "شفق",
                                    WallpaperStyle.midnight to "ليل",
                                    WallpaperStyle.minimal to "هادئة"
                                ).forEach { (ws, label) ->
                                    val active = state.persisted.wallpaperStyle == ws
                                    Surface(
                                        shape = CircleShape,
                                        color = if (active) colors.accent else colors.bg,
                                        modifier = Modifier.clickable { onChangeWallpaper(ws) }
                                    ) {
                                        Text(label, color = if (active) Color.White else colors.text, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                                    }
                                }
                            }
                            HorizontalDivider(color = colors.hairline)
                            Text("نمط فقاعات الرسائل", color = colors.text, style = MaterialTheme.typography.titleSmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(BubbleStyle.ios to "iOS", BubbleStyle.rounded to "دائري", BubbleStyle.classic to "كلاسيك").forEach { (bs, lbl) ->
                                    val active = state.persisted.bubbleStyle == bs
                                    Surface(
                                        shape = CircleShape,
                                        color = if (active) colors.accent else colors.bg,
                                        modifier = Modifier.clickable { onChangeBubbleStyle(bs) }
                                    ) {
                                        Text(lbl, color = if (active) Color.White else colors.text, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
                                    }
                                }
                            }
                            HorizontalDivider(color = colors.hairline)
                            Text("حجم خط الرسائل: ${state.persisted.fontSizeSp.toInt()}sp", color = colors.text, style = MaterialTheme.typography.titleSmall)
                            Slider(
                                value = state.persisted.fontSizeSp,
                                onValueChange = onChangeFontSize,
                                valueRange = 12f..20f,
                                colors = SliderDefaults.colors(thumbColor = colors.accent, activeTrackColor = colors.accent)
                            )
                        }
                    }
                }
            }

            if (sub == "privacy") {
                item {
                    var pinDraft by remember { mutableStateOf("") }
                    val p = state.persisted.privacy
                    IosGroupedCard(cornerRadius = 14.dp) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            ToggleRow("إخفاء آخر ظهور", p.hideLastSeen) { onUpdatePrivacy(p.copy(hideLastSeen = it)) }
                            ToggleRow("إخفاء مؤشر القراءة", p.hideReadReceipts) { onUpdatePrivacy(p.copy(hideReadReceipts = it)) }
                            HorizontalDivider(color = colors.hairline)
                            Text("رمز قفل التطبيق (4 أرقام)", color = colors.text, style = MaterialTheme.typography.titleSmall)
                            OutlinedTextField(
                                value = pinDraft,
                                onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) pinDraft = it },
                                placeholder = { Text("مثال: 1234") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        if (pinDraft.length == 4) {
                                            onSetPasscode(pinDraft)
                                            pinDraft = ""
                                        } else onNotify("أدخل 4 أرقام بالضبط")
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent)
                                ) { Text("تفعيل الرمز", color = Color.White) }
                                if (!p.passcodeHash.isNullOrBlank()) {
                                    OutlinedButton(onClick = onLockNow) { Text("قفل الآن") }
                                    OutlinedButton(onClick = { onSetPasscode(null) }) { Text("إلغاء", color = colors.danger) }
                                }
                            }
                        }
                    }
                }
            }

            if (sub == "notifications") {
                item {
                    val n = state.persisted.notifications
                    IosGroupedCard(cornerRadius = 14.dp) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            ToggleRow("الأصوات", n.soundEnabled) { onUpdateNotifications(n.copy(soundEnabled = it)) }
                            ToggleRow("معاينة الرسائل", n.previewEnabled) { onUpdateNotifications(n.copy(previewEnabled = it)) }
                            ToggleRow("الاهتزاز", n.vibrateEnabled) { onUpdateNotifications(n.copy(vibrateEnabled = it)) }
                        }
                    }
                }
            }

            if (sub == "stars") {
                item {
                    var txNote by remember { mutableStateOf("") }
                    Box(modifier = Modifier.fillMaxWidth().liquidGlassSurface(cornerRadius = 24.dp, strong = true)) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("رصيدك الحالي (خاص بك فقط)", color = colors.textMuted, style = MaterialTheme.typography.bodySmall)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(30.dp))
                                Text("${me.starsBalance} نجمة", color = Color(0xFFF59E0B), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                            }
                            HorizontalDivider(color = colors.hairline)
                            Text("محفظة TON الرسمية:", color = colors.textMuted, style = MaterialTheme.typography.labelSmall)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .liquidGlassSurface(cornerRadius = 14.dp)
                                    .clickable {
                                        clipboard.setText(AnnotatedString(state.persisted.settings.tonWallet))
                                        onNotify("تم نسخ عنوان محفظة TON")
                                    }
                            ) {
                                Text(
                                    text = state.persisted.settings.tonWallet,
                                    color = colors.accent,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                            OutlinedTextField(
                                value = txNote,
                                onValueChange = { txNote = it },
                                placeholder = { Text("هاش التحويل أو ملاحظة الطلب...") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text("باقات النجوم", color = colors.text, style = MaterialTheme.typography.titleSmall)
                            CatalogData.TON_STAR_PACKAGES.forEach { pkg ->
                                Box(modifier = Modifier.fillMaxWidth().liquidGlassSurface(cornerRadius = 16.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(18.dp))
                                            Column {
                                                Text("${pkg.labelAr}${if (pkg.bonusStars > 0) " +${pkg.bonusStars}" else ""}", color = colors.text, style = MaterialTheme.typography.titleSmall)
                                                Text("${pkg.tonAmount} TON", color = colors.accent, style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                        Button(
                                            colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                                            onClick = {
                                                onSubmitTonOrder(TonOrderType.stars, pkg.id, pkg.labelAr, pkg.tonAmount, pkg.stars + pkg.bonusStars, null, txNote)
                                                txNote = ""
                                            }
                                        ) { Text("طلب شحن", color = Color.White, fontSize = 12.sp) }
                                    }
                                }
                            }
                            Text("باقات سومرگرام المميز", color = colors.text, style = MaterialTheme.typography.titleSmall)
                            CatalogData.TON_PREMIUM_PACKAGES.forEach { pkg ->
                                Box(modifier = Modifier.fillMaxWidth().liquidGlassSurface(cornerRadius = 16.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(18.dp))
                                            Column {
                                                Text(pkg.labelAr, color = colors.text, style = MaterialTheme.typography.titleSmall)
                                                Text("${pkg.tonAmount} TON", color = colors.accent, style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                        Button(
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                                            onClick = {
                                                onSubmitTonOrder(TonOrderType.premium, pkg.id, pkg.labelAr, pkg.tonAmount, null, pkg.months, txNote)
                                                txNote = ""
                                            }
                                        ) { Text("تفعيل", color = Color.White, fontSize = 12.sp) }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (sub == "data") {
                val msgCount = state.persisted.messages.values.sumOf { it.size }
                item {
                    Box(modifier = Modifier.fillMaxWidth().liquidGlassSurface(cornerRadius = 22.dp)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("حالة المزامنة السحابية", color = colors.text, style = MaterialTheme.typography.titleSmall)
                            Text("المحادثات: ${state.persisted.chats.size}", color = colors.textMuted)
                            Text("الرسائل: $msgCount", color = colors.textMuted)
                            Text("القصص: ${state.persisted.stories.size}", color = colors.textMuted)
                            Text("المستخدمون والبوتات: ${state.persisted.users.size}", color = colors.textMuted)
                            Text("جميع البيانات متزامنة أونلاين عبر Supabase بدون تخزين محلي JSON.", color = colors.accent, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            if (sub == "help") {
                item {
                    Box(modifier = Modifier.fillMaxWidth().liquidGlassSurface(cornerRadius = 22.dp)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("تحتاج مساعدة؟", color = colors.text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("فريق دعم سومرگرام جاهز للرد على استفساراتك حول التوثيق، الهدايا، النجوم، والخصوصية.", color = colors.textMuted, style = MaterialTheme.typography.bodySmall)
                            Button(
                                onClick = onAskSupport,
                                colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("مراسلة دعم سومرگرام @SumerSupport", color = Color.White) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsRow(icon: ImageVector, label: String, iconBg: Color, onClick: () -> Unit) {
    val colors = LocalSumerColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(iconBg.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconBg, modifier = Modifier.size(19.dp))
        }
        Text(label, color = colors.text, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = null, tint = colors.textMuted)
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val colors = LocalSumerColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = colors.text, style = MaterialTheme.typography.titleSmall)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = iosSwitchColors()
        )
    }
}
