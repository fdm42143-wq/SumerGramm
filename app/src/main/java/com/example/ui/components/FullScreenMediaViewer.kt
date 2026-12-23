package com.example.ui.components

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.URL

fun isVideoMediaUrl(url: String?): Boolean {
    if (url.isNullOrBlank()) return false
    val lower = url.lowercase().substringBefore("?")
    return lower.endsWith(".mp4") || lower.endsWith(".mov") || lower.endsWith(".webm") || lower.endsWith(".mkv")
}

private suspend fun saveMediaToGallery(context: Context, urlOrPath: String, isVideo: Boolean): Boolean =
    withContext(Dispatchers.IO) {
        try {
            val mime = if (isVideo) "video/mp4" else "image/jpeg"
            val ext = if (isVideo) "mp4" else "jpg"
            val fileName = "SumerGram_${System.currentTimeMillis()}.$ext"
            val collection = if (isVideo) {
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI
            } else {
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            }

            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, mime)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val dir = if (isVideo) Environment.DIRECTORY_MOVIES else Environment.DIRECTORY_PICTURES
                    put(MediaStore.MediaColumns.RELATIVE_PATH, "$dir/SumerGram")
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }
            }

            val resolver = context.contentResolver
            val targetUri = resolver.insert(collection, values) ?: return@withContext false

            val copied = resolver.openOutputStream(targetUri)?.use { out ->
                when {
                    urlOrPath.startsWith("http://") || urlOrPath.startsWith("https://") -> {
                        URL(urlOrPath).openStream().use { input -> input.copyTo(out) }
                        true
                    }
                    urlOrPath.startsWith("res://") -> false
                    urlOrPath.startsWith("content://") -> {
                        resolver.openInputStream(Uri.parse(urlOrPath))?.use { input -> input.copyTo(out) }
                        true
                    }
                    else -> {
                        val file = File(urlOrPath)
                        if (file.exists()) {
                            file.inputStream().use { input -> input.copyTo(out) }
                            true
                        } else false
                    }
                }
            } ?: false

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.MediaColumns.IS_PENDING, 0)
                resolver.update(targetUri, values, null, null)
            }
            if (!copied) resolver.delete(targetUri, null, null)
            copied
        } catch (_: Exception) {
            false
        }
    }

@Composable
fun FullScreenMediaViewer(
    mediaUrl: String,
    isVideo: Boolean = isVideoMediaUrl(mediaUrl),
    onNotify: (String) -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var saving by remember { mutableStateOf(false) }
    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    var controlsVisible by remember { mutableStateOf(true) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            // Subtle blurred ambient backdrop matching the media
            val resId = resolveDrawableRes(mediaUrl)
            if (!isVideo) {
                if (resId != null) {
                    Image(
                        painter = painterResource(id = resId),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        alpha = 0.25f,
                        modifier = Modifier.fillMaxSize().blur(28.dp)
                    )
                } else {
                    AsyncImage(
                        model = mediaUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        alpha = 0.25f,
                        modifier = Modifier.fillMaxSize().blur(28.dp)
                    )
                }
            }

            if (isVideo) {
                SumerVideoPlayer(
                    videoUrl = mediaUrl,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                val mediaMod = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onTap = { controlsVisible = !controlsVisible },
                            onDoubleTap = {
                                if (scale > 1.2f) {
                                    scale = 1f; offsetX = 0f; offsetY = 0f
                                } else {
                                    scale = 2.6f
                                }
                            }
                        )
                    }
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val next = (scale * zoom).coerceIn(1f, 5f)
                            scale = next
                            if (next > 1f) {
                                offsetX += pan.x
                                offsetY += pan.y
                            } else {
                                offsetX = 0f; offsetY = 0f
                            }
                        }
                    }
                    .graphicsLayer(
                        scaleX = scale,
                        scaleY = scale,
                        translationX = offsetX,
                        translationY = offsetY
                    )

                if (resId != null) {
                    Image(
                        painter = painterResource(id = resId),
                        contentDescription = "معاينة الصورة",
                        contentScale = ContentScale.Fit,
                        modifier = mediaMod
                    )
                } else {
                    AsyncImage(
                        model = mediaUrl,
                        contentDescription = "معاينة الصورة",
                        contentScale = ContentScale.Fit,
                        modifier = mediaMod
                    )
                }
            }

            // Frosted glass top controls
            AnimatedVisibility(
                visible = controlsVisible,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.55f),
                        modifier = Modifier.size(44.dp)
                    ) {
                        IconButton(onClick = onDismiss, modifier = Modifier.testTag("lightbox_close_button")) {
                            Icon(Icons.Rounded.Close, contentDescription = "إغلاق", tint = Color.White)
                        }
                    }

                    if (!mediaUrl.startsWith("res://")) {
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.55f)
                        ) {
                            IconButton(
                                onClick = {
                                    if (!saving) {
                                        saving = true
                                        scope.launch {
                                            val ok = saveMediaToGallery(context, mediaUrl, isVideo)
                                            saving = false
                                            onNotify(if (ok) "تم الحفظ في معرض الصور بنجاح" else "تعذر حفظ الملف في المعرض")
                                        }
                                    }
                                },
                                modifier = Modifier.testTag("media_save_gallery_button")
                            ) {
                                if (saving) {
                                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                                } else {
                                    Icon(Icons.Rounded.Download, contentDescription = "حفظ في المعرض", tint = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SumerVideoPlayer(
    videoUrl: String,
    autoPlay: Boolean = true,
    showControls: Boolean = true,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isPlaying by remember { mutableStateOf(autoPlay) }
    var videoRef by remember { mutableStateOf<VideoView?>(null) }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        AndroidView(
            factory = { ctx ->
                VideoView(ctx).apply {
                    if (showControls) {
                        val mc = MediaController(ctx)
                        mc.setAnchorView(this)
                        setMediaController(mc)
                    }
                    setVideoURI(Uri.parse(videoUrl))
                    setOnPreparedListener { mp ->
                        mp.isLooping = true
                        if (autoPlay) start()
                    }
                    videoRef = this
                }
            },
            update = { view ->
                videoRef = view
            },
            modifier = Modifier.fillMaxSize()
        )

        if (!showControls) {
            Surface(
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.45f),
                modifier = Modifier.size(48.dp)
            ) {
                IconButton(
                    onClick = {
                        videoRef?.let { v ->
                            if (v.isPlaying) { v.pause(); isPlaying = false }
                            else { v.start(); isPlaying = true }
                        }
                    }
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isPlaying) "إيقاف" else "تشغيل",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

/**
 * بطاقة صورة أو فيديو بأبعادها الطبيعية الكاملة دون قصّ مشوّه مع خلفية ضبابية ناعمة.
 */
@Composable
fun UncroppedMediaBox(
    mediaUrl: String,
    isVideo: Boolean = isVideoMediaUrl(mediaUrl),
    maxHeight: androidx.compose.ui.unit.Dp = 320.dp,
    modifier: Modifier = Modifier
) {
    val resId = resolveDrawableRes(mediaUrl)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 120.dp, max = maxHeight)
            .clip(RoundedCornerShape(18.dp))
            .background(Color.Black.copy(alpha = 0.28f)),
        contentAlignment = Alignment.Center
    ) {
        if (isVideo) {
            Box(modifier = Modifier.fillMaxWidth().height(220.dp), contentAlignment = Alignment.Center) {
                Box(modifier = Modifier.fillMaxSize().background(Color(0xFF0B1220)))
                Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.22f), modifier = Modifier.size(56.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = "فيديو", tint = Color.White, modifier = Modifier.size(32.dp))
                    }
                }
                Text(
                    text = "فيديو · اضغط للتشغيل",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 11.sp,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp)
                )
            }
        } else {
            // Soft blurred fill behind image so aspect ratio is preserved cleanly
            if (resId != null) {
                Image(
                    painter = painterResource(id = resId),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alpha = 0.35f,
                    modifier = Modifier.matchParentSize().blur(18.dp)
                )
                Image(
                    painter = painterResource(id = resId),
                    contentDescription = "صورة",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth().heightIn(max = maxHeight)
                )
            } else {
                AsyncImage(
                    model = mediaUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alpha = 0.35f,
                    modifier = Modifier.matchParentSize().blur(18.dp)
                )
                AsyncImage(
                    model = mediaUrl,
                    contentDescription = "صورة",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth().heightIn(max = maxHeight)
                )
            }
        }
    }
}
