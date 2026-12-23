package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.*
import com.example.ui.theme.LocalSumerColors
import com.example.ui.theme.avatarGradientBrush
import kotlin.math.cos
import kotlin.math.sin

fun resolveDrawableRes(resUrl: String?): Int? = when (resUrl) {
    "res://img_official_channel" -> R.drawable.img_official_channel
    "res://img_botmaker_avatar" -> R.drawable.img_botmaker_avatar
    "res://img_mascot_hi" -> R.drawable.img_mascot_hi
    "res://img_sumergram_icon" -> R.drawable.img_sumergram_icon
    "res://img_wallpaper_dark" -> R.drawable.img_wallpaper_dark
    "res://img_wallpaper_light" -> R.drawable.img_wallpaper_light
    else -> null
}

/**
 * Pure iOS Liquid Glass Modifier with layered translucent gradients (0.14f..0.24f sheen),
 * specular top-edge border (1.dp, white @ 28%), soft ambient shadow, and 22.dp continuous corners.
 */
@Composable
fun Modifier.liquidGlassSurface(
    cornerRadius: Dp = 14.dp,
    strong: Boolean = false,
    elevation: Dp = if (strong) 12.dp else 2.dp
): Modifier {
    val colors = LocalSumerColors.current
    val shape = RoundedCornerShape(cornerRadius)
    val baseFill = if (strong) {
        if (colors.isDark) Color(0xCC1C1C1E) else Color(0xE0FFFFFF)
    } else {
        if (colors.isDark) Color(0xFF1C1C1E).copy(alpha = 0.78f) else Color.White.copy(alpha = 0.92f)
    }
    val sheenTop = Color.White.copy(alpha = if (colors.isDark) 0.14f else 0.35f)
    val sheenBottom = Color.White.copy(alpha = if (colors.isDark) 0.03f else 0.12f)
    val borderColor = if (colors.isDark) Color.White.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.08f)

    return this
        .shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = Color.Black.copy(alpha = if (colors.isDark) 0.45f else 0.10f),
            spotColor = colors.accent.copy(alpha = if (colors.isDark) 0.14f else 0.06f)
        )
        .clip(shape)
        .background(baseFill)
        .background(Brush.verticalGradient(listOf(sheenTop, Color.Transparent, sheenBottom)))
        .border(
            width = 0.5.dp,
            brush = Brush.verticalGradient(listOf(borderColor, borderColor.copy(alpha = 0.08f))),
            shape = shape
        )
}

/**
 * Pure iOS Grouped Rounded Card (14.dp radius, 0.5.dp hairline border).
 */
@Composable
fun IosGroupedCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalSumerColors.current
    val shape = RoundedCornerShape(cornerRadius)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (colors.isDark) Color(0xFF1C1C1E) else Color.White)
            .border(
                width = 0.5.dp,
                color = if (colors.isDark) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.07f),
                shape = shape
            ),
        content = content
    )
}

/**
 * Pure iOS Liquid Glass Card with specular rim highlight & translucent frosted surface.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp,
    strong: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier.liquidGlassSurface(cornerRadius = cornerRadius, strong = strong),
        content = content
    )
}

@Composable
fun SumerAvatar(
    name: String,
    imageUrl: String? = null,
    gradient: String = "sky",
    size: Dp = 48.dp,
    kind: String = "user", // user, saved, channel, group
    isOnline: Boolean = false,
    hasStoryRing: Boolean = false,
    storyUnseen: Boolean = false,
    modifier: Modifier = Modifier
) {
    val colors = LocalSumerColors.current
    val outerSize = if (hasStoryRing) size + 6.dp else size

    Box(modifier = modifier.size(outerSize), contentAlignment = Alignment.Center) {
        if (hasStoryRing) {
            val ringBrush = if (storyUnseen) {
                Brush.sweepGradient(listOf(colors.accent, Color(0xFF5E5CE6), Color(0xFFFF375F), Color(0xFFFF9F0A), colors.accent))
            } else {
                Brush.linearGradient(listOf(colors.textMuted.copy(alpha = 0.4f), colors.textMuted.copy(alpha = 0.25f)))
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(2.4.dp, ringBrush, CircleShape)
            )
        }

        val resId = resolveDrawableRes(imageUrl)
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(
                    when (kind) {
                        "saved" -> Brush.linearGradient(listOf(Color(0xFF0A84FF), Color(0xFF32ADE6)))
                        else -> avatarGradientBrush(gradient)
                    }
                )
                .border(0.75.dp, Color.White.copy(alpha = 0.22f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            when {
                kind == "saved" -> Icon(
                    imageVector = Icons.Rounded.Bookmark,
                    contentDescription = "الرسائل المحفوظة",
                    tint = Color.White,
                    modifier = Modifier.size(size * 0.48f)
                )
                resId != null -> Image(
                    painter = painterResource(id = resId),
                    contentDescription = name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                !imageUrl.isNullOrBlank() -> AsyncImage(
                    model = imageUrl,
                    contentDescription = name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                kind == "channel" -> Icon(
                    imageVector = Icons.Rounded.Campaign,
                    contentDescription = name,
                    tint = Color.White,
                    modifier = Modifier.size(size * 0.48f)
                )
                kind == "group" -> Icon(
                    imageVector = Icons.Rounded.Groups,
                    contentDescription = name,
                    tint = Color.White,
                    modifier = Modifier.size(size * 0.48f)
                )
                else -> {
                    val initials = name.trim().take(1).uppercase().ifEmpty { "S" }
                    Text(
                        text = initials,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = (size.value * 0.40f).sp
                    )
                }
            }
        }

        if (isOnline && kind == "user") {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .size((size * 0.26f).coerceIn(11.dp, 16.dp))
                    .clip(CircleShape)
                    .background(colors.bg)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(colors.success)
            )
        }
    }
}

@Composable
fun VerifiedBadgeIcon(
    badge: VerificationBadge,
    size: Dp = 16.dp,
    modifier: Modifier = Modifier
) {
    if (badge == VerificationBadge.none) return
    val brush = when (badge) {
        VerificationBadge.developer -> Brush.linearGradient(
            listOf(Color(0xFF32ADE6), Color(0xFF0A84FF), Color(0xFF5E5CE6))
        )
        VerificationBadge.gold -> Brush.linearGradient(
            listOf(Color(0xFFFFD60A), Color(0xFFFF9F0A), Color(0xFFD97706))
        )
        else -> Brush.linearGradient(listOf(Color(0xFF0A84FF), Color(0xFF32ADE6)))
    }
    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val outerR = this.size.minDimension * 0.49f
        val innerR = this.size.minDimension * 0.38f
        val points = 16
        val path = Path()
        for (i in 0 until points) {
            val r = if (i % 2 == 0) outerR else innerR
            val angle = Math.toRadians((i * 360.0 / points) - 90.0)
            val x = cx + (r * cos(angle)).toFloat()
            val y = cy + (r * sin(angle)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path = path, brush = brush)

        val check = Path().apply {
            moveTo(this@Canvas.size.width * 0.30f, this@Canvas.size.height * 0.52f)
            lineTo(this@Canvas.size.width * 0.44f, this@Canvas.size.height * 0.66f)
            lineTo(this@Canvas.size.width * 0.72f, this@Canvas.size.height * 0.36f)
        }
        drawPath(
            path = check,
            color = Color.White,
            style = Stroke(
                width = this.size.minDimension * 0.12f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

@Composable
fun GiftBadgeArt(
    emoji: String,
    rarity: GiftRarity,
    size: Dp = 56.dp,
    iconKey: GiftIconKey? = null,
    modifier: Modifier = Modifier
) {
    AnimatedGiftArtwork(
        iconKey = iconKey,
        emoji = emoji,
        rarity = rarity,
        size = size,
        modifier = modifier
    )
}

@Composable
fun FloatingTabBar(
    activeTab: MainTab,
    unreadTotal: Int,
    onChangeTab: (MainTab) -> Unit,
    isEn: Boolean = false,
    modifier: Modifier = Modifier
) {
    val colors = LocalSumerColors.current
    val items = listOf(
        Triple(MainTab.contacts, if (isEn) "Contacts" else "جهات الاتصال", Icons.Rounded.People),
        Triple(MainTab.chats, if (isEn) "Chats" else "المحادثات", Icons.Rounded.ChatBubble),
        Triple(MainTab.settings, if (isEn) "Settings" else "الإعدادات", Icons.Rounded.Settings)
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 360.dp)
                .fillMaxWidth()
                .height(60.dp)
                .liquidGlassSurface(cornerRadius = 30.dp, strong = true, elevation = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { (tab, label, icon) ->
                    val selected = activeTab == tab || (tab == MainTab.settings && activeTab == MainTab.profile)
                    val bg by animateColorAsState(
                        targetValue = if (selected) {
                            if (colors.isDark) Color.White.copy(alpha = 0.16f) else colors.accent.copy(alpha = 0.12f)
                        } else Color.Transparent,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "tab_bg"
                    )
                    val tint by animateColorAsState(
                        targetValue = if (selected) colors.accent else colors.textMuted,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "tab_tint"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(25.dp))
                            .background(bg)
                            .border(
                                width = if (selected) 0.5.dp else 0.dp,
                                color = if (selected) Color.White.copy(alpha = if (colors.isDark) 0.22f else 0.6f) else Color.Transparent,
                                shape = RoundedCornerShape(25.dp)
                            )
                            .clickable { onChangeTab(tab) }
                            .testTag("tab_${tab.name}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    tint = tint,
                                    modifier = Modifier.size(21.dp)
                                )
                                if (tab == MainTab.chats && unreadTotal > 0) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .offset(x = 10.dp, y = (-5).dp)
                                            .clip(CircleShape)
                                            .background(colors.danger)
                                            .padding(horizontal = 4.dp, vertical = 0.5.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (unreadTotal > 99) "99+" else unreadTotal.toString(),
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                            Text(
                                text = label,
                                color = tint,
                                fontSize = 10.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MiniAudioPlayerBar(
    track: AudioTrack,
    isPlaying: Boolean,
    currentSec: Int,
    totalSec: Int,
    speed: Float,
    onTogglePlay: () -> Unit,
    onCycleSpeed: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalSumerColors.current
    val duration = if (totalSec > 0) totalSec else track.duration.coerceAtLeast(1)
    val fraction = (currentSec.toFloat() / duration.toFloat()).coerceIn(0f, 1f)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        shape = RoundedCornerShape(28.dp),
        color = colors.glassBgStrong,
        border = BorderStroke(1.dp, colors.glassBorderBright),
        shadowElevation = 12.dp
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onTogglePlay, modifier = Modifier.testTag("mini_player_toggle")) {
                    Box(
                        modifier = Modifier.size(34.dp).clip(CircleShape).background(colors.accent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlaying) "إيقاف مؤقت" else "تشغيل",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Icon(
                    imageVector = if (track.isVoice) Icons.Rounded.Mic else Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(track.title, style = MaterialTheme.typography.labelLarge, color = colors.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        "${track.artist} · ${TimeUtils.formatDuration(currentSec)} / ${TimeUtils.formatDuration(duration)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textMuted,
                        maxLines = 1
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = colors.accentSoft,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { onCycleSpeed() }
                        .testTag("mini_player_speed")
                ) {
                    Text(
                        text = "${if (speed == speed.toInt().toFloat()) speed.toInt() else speed}x",
                        color = colors.accent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                IconButton(onClick = onClose, modifier = Modifier.testTag("mini_player_close")) {
                    Icon(Icons.Rounded.Close, contentDescription = "إغلاق المشغل", tint = colors.textMuted, modifier = Modifier.size(18.dp))
                }
            }
            Box(modifier = Modifier.fillMaxWidth().height(3.dp).background(colors.hairline)) {
                Box(modifier = Modifier.fillMaxWidth(fraction).height(3.dp).background(colors.accent))
            }
        }
    }
}

@Composable
fun ToastOverlay(message: String?, modifier: Modifier = Modifier) {
    val colors = LocalSumerColors.current
    AnimatedVisibility(
        visible = !message.isNullOrBlank(),
        enter = fadeIn() + slideInVertically { -it },
        exit = fadeOut() + slideOutVertically { -it },
        modifier = modifier
            .statusBarsPadding()
            .padding(top = 12.dp, start = 20.dp, end = 20.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = colors.glassBgStrong,
            border = BorderStroke(1.dp, colors.glassBorderBright),
            shadowElevation = 14.dp
        ) {
            AppleEmojiText(
                text = message ?: "",
                color = colors.text,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ImageLightboxDialog(imageUrl: String, onNotify: (String) -> Unit = {}, onDismiss: () -> Unit) {
    FullScreenMediaViewer(
        mediaUrl = imageUrl,
        onNotify = onNotify,
        onDismiss = onDismiss
    )
}

@Composable
fun GlassCircleButton(
    onClick: () -> Unit,
    contentDescription: String,
    testTag: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val colors = LocalSumerColors.current
    IconButton(
        onClick = onClick,
        modifier = modifier.testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(colors.glassBgStrong)
                .border(
                    width = 0.9.dp,
                    brush = Brush.verticalGradient(listOf(colors.glassBorderBright, colors.glassBorder)),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}
