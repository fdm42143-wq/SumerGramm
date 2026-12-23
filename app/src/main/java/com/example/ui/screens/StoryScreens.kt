package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.CatalogData
import com.example.data.SGStory
import com.example.data.SGUser
import com.example.data.TimeUtils
import com.example.ui.components.AppleEmojiGlyph
import com.example.ui.components.AppleEmojiText
import com.example.ui.components.SumerAvatar
import com.example.ui.components.SumerVideoPlayer
import com.example.ui.components.VerifiedBadgeIcon
import com.example.ui.components.isVideoMediaUrl
import com.example.ui.theme.LocalSumerColors
import com.example.ui.theme.storyGradientBrush
import kotlinx.coroutines.delay

@Composable
fun StoryViewerDialog(
    initialStoryId: String,
    allStories: List<SGStory>,
    allUsers: List<SGUser> = emptyList(),
    currentUserId: String,
    onMarkViewed: (String) -> Unit,
    onReact: (String, String) -> Unit,
    onTogglePin: (String) -> Unit,
    onToggleArchive: (String) -> Unit = {},
    onDelete: (String) -> Unit,
    onReplyStory: (SGStory, String) -> Unit = { _, _ -> },
    onSaveStoryMedia: (String) -> Unit = {},
    onDismiss: () -> Unit
) {
    val target = allStories.find { it.id == initialStoryId } ?: return
    val userStories = remember(allStories, target.userId) {
        allStories.filter { it.userId == target.userId }
    }
    var index by remember { mutableIntStateOf(userStories.indexOfFirst { it.id == initialStoryId }.coerceAtLeast(0)) }
    val story = userStories.getOrNull(index) ?: return
    var progress by remember { mutableFloatStateOf(0f) }
    var replyText by remember { mutableStateOf("") }
    var isPaused by remember { mutableStateOf(false) }
    var showViewers by remember { mutableStateOf(false) }

    val mediaUrl = story.imageUrl
    val isVideo = !mediaUrl.isNullOrBlank() && (story.mediaType == "video" || isVideoMediaUrl(mediaUrl))

    LaunchedEffect(story.id, isPaused, replyText.isNotEmpty()) {
        onMarkViewed(story.id)
        if (replyText.isNotEmpty() || isPaused) return@LaunchedEffect
        progress = 0f
        val step = if (isVideo) 0.005f else 0.012f
        while (progress < 1f) {
            delay(65)
            progress += step
        }
        if (index < userStories.lastIndex) index++ else onDismiss()
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .clickable {
                    if (replyText.isBlank()) {
                        if (index < userStories.lastIndex) index++ else onDismiss()
                    }
                }
        ) {
            // Natural uncropped media layer with ambient blurred backdrop
            if (!mediaUrl.isNullOrBlank()) {
                if (isVideo) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(storyGradientBrush(story.bgGradient)),
                        contentAlignment = Alignment.Center
                    ) {
                        SumerVideoPlayer(
                            videoUrl = mediaUrl,
                            modifier = Modifier.fillMaxSize(),
                            autoPlay = true,
                            showControls = false
                        )
                    }
                } else {
                    AsyncImage(
                        model = mediaUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .blur(32.dp)
                    )
                    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)))
                    AsyncImage(
                        model = mediaUrl,
                        contentDescription = story.caption ?: "قصة",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(storyGradientBrush(story.bgGradient))
                )
            }

            // Soft top/bottom glass scrims for readability
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .align(Alignment.TopCenter)
                    .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.6f), Color.Transparent)))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .align(Alignment.BottomCenter)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))))
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        userStories.forEachIndexed { idx, _ ->
                            val value = when {
                                idx < index -> 1f
                                idx == index -> progress
                                else -> 0f
                            }
                            LinearProgressIndicator(
                                progress = { value },
                                color = Color.White,
                                trackColor = Color.White.copy(alpha = 0.28f),
                                modifier = Modifier.weight(1f).height(3.dp).clip(CircleShape)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SumerAvatar(story.userName, story.avatarUrl, story.avatarGradient, size = 40.dp)
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    AppleEmojiText(
                                        text = story.userName,
                                        color = Color.White,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    VerifiedBadgeIcon(story.userBadge, size = 14.dp)
                                }
                                Text(
                                    text = TimeUtils.formatRelativeArabic(story.createdAt).ifBlank { TimeUtils.formatTime12h(story.createdAt) },
                                    color = Color.White.copy(alpha = 0.80f),
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (!mediaUrl.isNullOrBlank()) {
                                IconButton(
                                    onClick = { isPaused = true; onSaveStoryMedia(mediaUrl) },
                                    modifier = Modifier.testTag("story_save_button")
                                ) {
                                    Icon(Icons.Rounded.Download, contentDescription = "حفظ القصة", tint = Color.White)
                                }
                            }
                            if (story.userId == currentUserId) {
                                IconButton(
                                    onClick = { onToggleArchive(story.id) },
                                    modifier = Modifier.testTag("story_archive_button")
                                ) {
                                    Icon(
                                        imageVector = if (story.isArchived) Icons.Rounded.Unarchive else Icons.Rounded.Archive,
                                        contentDescription = if (story.isArchived) "إلغاء الأرشفة" else "أرشفة القصة",
                                        tint = if (story.isArchived) Color(0xFF64D2FF) else Color.White
                                    )
                                }
                                IconButton(onClick = { onTogglePin(story.id) }) {
                                    Icon(
                                        Icons.Rounded.PushPin,
                                        contentDescription = "تثبيت",
                                        tint = if (story.isPinned) Color(0xFFFFD60A) else Color.White
                                    )
                                }
                                IconButton(onClick = { onDelete(story.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "حذف", tint = Color.White)
                                }
                            }
                            IconButton(onClick = onDismiss) {
                                Icon(Icons.Rounded.Close, contentDescription = "إغلاق", tint = Color.White)
                            }
                        }
                    }
                }

                // Story Center Text (for text-only stories)
                if (story.text.isNotBlank() && mediaUrl.isNullOrBlank()) {
                    AppleEmojiText(
                        text = story.text,
                        color = Color.White,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                    )
                }

                // Footer: Caption + Apple Emoji Reactions + Reply + Views
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val captionText = story.caption?.takeIf { it.isNotBlank() } ?: story.text.takeIf { it.isNotBlank() && !mediaUrl.isNullOrBlank() }
                    if (!captionText.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color.Black.copy(alpha = 0.45f),
                            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.22f))
                        ) {
                            AppleEmojiText(
                                text = captionText,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("❤️", "🔥", "😂", "😮", "👏").forEach { emoji ->
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.42f),
                                border = BorderStroke(0.9.dp, Color.White.copy(alpha = 0.28f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { onReact(story.id, emoji) }
                                    .testTag("story_react_$emoji")
                            ) {
                                Box(modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                                    AppleEmojiGlyph(emoji = emoji, size = 22.dp)
                                }
                            }
                        }
                    }

                    if (story.userId != currentUserId) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = replyText,
                                onValueChange = { replyText = it },
                                placeholder = { Text("اكتب رداً على القصة...", color = Color.White.copy(alpha = 0.68f), fontSize = 13.sp) },
                                singleLine = true,
                                shape = CircleShape,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color.White.copy(alpha = 0.55f),
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                                    focusedContainerColor = Color.Black.copy(alpha = 0.38f),
                                    unfocusedContainerColor = Color.Black.copy(alpha = 0.32f),
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                modifier = Modifier.weight(1f).testTag("story_reply_input")
                            )
                            if (replyText.isNotBlank()) {
                                IconButton(
                                    onClick = {
                                        onReplyStory(story, replyText.trim())
                                        replyText = ""
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF0A84FF))
                                        .testTag("story_reply_send")
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "إرسال رد", tint = Color.White, modifier = Modifier.size(19.dp))
                                }
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                isPaused = true
                                showViewers = true
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("story_viewers_button")
                    ) {
                        Icon(Icons.Rounded.Visibility, contentDescription = null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(15.dp))
                        Text(
                            text = "${story.viewerIds.size} مشاهدة",
                            color = Color.White.copy(alpha = 0.85f),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }
    }

    if (showViewers) {
        val viewers = story.viewerIds.mapNotNull { vid -> allUsers.find { it.id == vid } }
        AlertDialog(
            onDismissRequest = { showViewers = false; isPaused = false },
            containerColor = LocalSumerColors.current.surface,
            shape = RoundedCornerShape(22.dp),
            title = { Text("مشاهدو القصة (${story.viewerIds.size})", color = LocalSumerColors.current.text, fontWeight = FontWeight.Bold) },
            text = {
                if (viewers.isEmpty()) {
                    Text("لا توجد مشاهدات مسجلة بعد.", color = LocalSumerColors.current.textMuted, style = MaterialTheme.typography.bodySmall)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        viewers.forEach { v ->
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                SumerAvatar(v.name, v.avatarUrl, v.avatarGradient, size = 34.dp)
                                Column {
                                    Text(v.name, color = LocalSumerColors.current.text, style = MaterialTheme.typography.labelLarge)
                                    Text("@${v.username}", color = LocalSumerColors.current.accent, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showViewers = false; isPaused = false }) { Text("إغلاق") }
            }
        )
    }
}

@Composable
fun AddStoryDialog(
    pickedMediaUri: String?,
    pickedMediaType: String = "text", // "text" | "image" | "video"
    isPremium: Boolean = false,
    onPickImage: () -> Unit,
    onPickVideo: () -> Unit,
    onPublish: (text: String, gradient: String, mediaUrl: String?, mediaType: String, durationHours: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalSumerColors.current
    var text by remember { mutableStateOf("") }
    var gradient by remember { mutableStateOf(CatalogData.STORY_GRADIENTS.first()) }
    var durationHours by remember { mutableIntStateOf(24) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        shape = RoundedCornerShape(26.dp),
        title = { Text("إضافة قصة جديدة", color = colors.text, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(storyGradientBrush(gradient)),
                    contentAlignment = Alignment.Center
                ) {
                    if (!pickedMediaUri.isNullOrBlank()) {
                        if (pickedMediaType == "video") {
                            SumerVideoPlayer(
                                videoUrl = pickedMediaUri,
                                modifier = Modifier.fillMaxSize(),
                                autoPlay = true,
                                showControls = false
                            )
                        } else {
                            AsyncImage(
                                model = pickedMediaUri,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize().blur(24.dp)
                            )
                            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.25f)))
                            AsyncImage(
                                model = pickedMediaUri,
                                contentDescription = "معاينة",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    } else {
                        AppleEmojiText(
                            text = text.ifBlank { "اكتب قصتك هنا..." },
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    placeholder = { Text(if (!pickedMediaUri.isNullOrBlank()) "أضف تعليقاً للقصة..." else "نص القصة...") },
                    maxLines = 3,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("story_text_input")
                )

                if (pickedMediaUri.isNullOrBlank()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        CatalogData.STORY_GRADIENTS.forEach { g ->
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(storyGradientBrush(g))
                                    .border(
                                        if (gradient == g) 2.5.dp else 1.dp,
                                        if (gradient == g) colors.accent else Color.White.copy(alpha = 0.2f),
                                        CircleShape
                                    )
                                    .clickable { gradient = g }
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(6 to "6 س", 12 to "12 س", 24 to "24 س", 48 to "48 س").forEach { (h, lbl) ->
                        val active = durationHours == h
                        val enabled = h != 48 || isPremium
                        Surface(
                            shape = CircleShape,
                            color = if (active) colors.accent else colors.glassBg,
                            border = BorderStroke(0.5.dp, if (active) colors.accent else colors.glassBorder),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clickable(enabled = enabled) { durationHours = h }
                                .testTag("story_duration_$h")
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = 7.dp)
                            ) {
                                Text(
                                    text = lbl,
                                    color = if (active) Color.White else if (enabled) colors.text else colors.textMuted.copy(alpha = 0.55f),
                                    fontSize = 11.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                                if (h == 48 && !isPremium) {
                                    Spacer(Modifier.width(3.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = "مميز",
                                        tint = colors.textMuted.copy(alpha = 0.55f),
                                        modifier = Modifier.size(11.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = onPickImage,
                        shape = CircleShape,
                        modifier = Modifier.weight(1f).testTag("story_pick_image")
                    ) {
                        Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("صورة", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onPickVideo,
                        shape = CircleShape,
                        modifier = Modifier.weight(1f).testTag("story_pick_video")
                    ) {
                        Icon(Icons.Rounded.Videocam, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("فيديو", maxLines = 1)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                shape = CircleShape,
                onClick = {
                    if (text.isNotBlank() || !pickedMediaUri.isNullOrBlank()) {
                        val mt = if (!pickedMediaUri.isNullOrBlank()) pickedMediaType else "text"
                        onPublish(text, gradient, pickedMediaUri, mt, durationHours)
                    }
                },
                modifier = Modifier.testTag("story_publish_btn")
            ) {
                Text("نشر القصة", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء", color = colors.textMuted) }
        }
    )
}
