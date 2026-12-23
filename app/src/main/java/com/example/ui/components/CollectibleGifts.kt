package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CatalogData
import com.example.data.GiftCardData
import com.example.data.GiftIconKey
import com.example.data.GiftRarity
import com.example.ui.theme.LocalSumerColors
import kotlin.math.cos
import kotlin.math.sin

fun rarityGradientColors(rarity: GiftRarity): List<Color> = when (rarity) {
    GiftRarity.royal -> listOf(Color(0xFF9333EA), Color(0xFFEC4899), Color(0xFFF59E0B))
    GiftRarity.upgraded -> listOf(Color(0xFFF59E0B), Color(0xFFEA580C), Color(0xFF7C2D12))
    GiftRarity.rare -> listOf(Color(0xFF0EA5E9), Color(0xFF4F46E5), Color(0xFF1E1B4B))
    GiftRarity.normal -> listOf(Color(0xFF334155), Color(0xFF1E293B), Color(0xFF0F172A))
}

fun rarityAccentColor(rarity: GiftRarity): Color = when (rarity) {
    GiftRarity.royal -> Color(0xFFE879F9)
    GiftRarity.upgraded -> Color(0xFFFBBF24)
    GiftRarity.rare -> Color(0xFF38BDF8)
    GiftRarity.normal -> Color(0xFF94A3B8)
}

/**
 * بطاقة هدية ثلاثية الأبعاد متحركة (Canvas + Vector Artwork + Shimmer + Particles).
 */
@Composable
fun AnimatedGiftArtwork(
    iconKey: GiftIconKey? = null,
    emoji: String = "🎁",
    rarity: GiftRarity = GiftRarity.normal,
    size: Dp = 68.dp,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "gift_anim")
    val pulse by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )
    val shimmer by infinite.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "shimmer"
    )
    val orbit by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(tween(5200, easing = LinearEasing), RepeatMode.Restart),
        label = "orbit"
    )

    val grad = rarityGradientColors(rarity)
    val accent = rarityAccentColor(rarity)
    val shape = RoundedCornerShape(size * 0.28f)

    Box(
        modifier = modifier
            .size(size)
            .shadow(if (rarity == GiftRarity.normal) 4.dp else 14.dp, shape, ambientColor = accent, spotColor = accent)
            .clip(shape)
            .background(Brush.linearGradient(grad))
            .border(
                width = if (rarity == GiftRarity.royal || rarity == GiftRarity.upgraded) 1.5.dp else 1.dp,
                brush = Brush.linearGradient(listOf(Color.White.copy(alpha = 0.72f), accent.copy(alpha = 0.45f), Color.White.copy(alpha = 0.25f))),
                shape = shape
            ),
        contentAlignment = Alignment.Center
    ) {
        // Ambient glow, particles & specular shimmer
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val r = w * 0.28f

            // Inner radial spotlight
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.28f), Color.Transparent),
                    center = Offset(w * 0.35f, h * 0.28f),
                    radius = w * 0.65f
                )
            )

            // Orbiting light particles for Rare / Legendary / Royal
            if (rarity != GiftRarity.normal) {
                val particleCount = if (rarity == GiftRarity.royal) 5 else 3
                for (i in 0 until particleCount) {
                    val angle = orbit + i * (6.28318f / particleCount)
                    val px = w / 2f + cos(angle) * (w * 0.36f)
                    val py = h / 2f + sin(angle) * (h * 0.36f)
                    drawCircle(
                        color = Color.White.copy(alpha = 0.75f),
                        radius = (w * 0.032f).coerceAtLeast(1.8f),
                        center = Offset(px, py)
                    )
                }
            }

            // Diagonal shimmer sweep
            val sx = w * shimmer
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.26f), Color.Transparent),
                    start = Offset(sx - w * 0.35f, 0f),
                    end = Offset(sx + w * 0.15f, h)
                ),
                cornerRadius = CornerRadius(r, r),
                size = Size(w, h)
            )

            // Custom vector emblem overlay for Sumerian heritage gifts
            when (iconKey) {
                GiftIconKey.ziggurat -> {
                    val tierColor = Color(0xFFFFF8E1).copy(alpha = 0.18f)
                    drawRoundRect(tierColor, Offset(w * 0.16f, h * 0.66f), Size(w * 0.68f, h * 0.14f), CornerRadius(6f, 6f))
                    drawRoundRect(tierColor, Offset(w * 0.26f, h * 0.50f), Size(w * 0.48f, h * 0.14f), CornerRadius(6f, 6f))
                    drawRoundRect(tierColor, Offset(w * 0.36f, h * 0.36f), Size(w * 0.28f, h * 0.12f), CornerRadius(6f, 6f))
                }
                GiftIconKey.diamond -> {
                    val path = Path().apply {
                        moveTo(w * 0.5f, h * 0.15f)
                        lineTo(w * 0.85f, h * 0.5f)
                        lineTo(w * 0.5f, h * 0.85f)
                        lineTo(w * 0.15f, h * 0.5f)
                        close()
                    }
                    drawPath(path, color = Color.White.copy(alpha = 0.16f), style = Stroke(width = 2.5f))
                }
                else -> {}
            }
        }

        // Apple iOS Emoji artwork centered with gentle float pulse
        AppleEmojiGlyph(
            emoji = emoji,
            size = size * 0.58f,
            modifier = Modifier.scale(if (rarity == GiftRarity.normal) 1f else pulse)
        )
    }
}

/**
 * بطاقة شهادة الهدية الفاخرة داخل المحادثة.
 */
@Composable
fun GiftCertificateBubbleCard(
    giftCard: GiftCardData,
    isOutgoing: Boolean,
    onViewGift: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalSumerColors.current
    val accent = rarityAccentColor(giftCard.rarity)
    val grad = rarityGradientColors(giftCard.rarity)

    Surface(
        modifier = modifier
            .widthIn(min = 210.dp, max = 270.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable { onViewGift() }
            .testTag("gift_bubble_card"),
        shape = RoundedCornerShape(24.dp),
        color = colors.glassBgStrong,
        border = BorderStroke(
            1.2.dp,
            Brush.linearGradient(listOf(accent.copy(alpha = 0.8f), colors.glassBorderBright, accent.copy(alpha = 0.4f)))
        ),
        shadowElevation = 10.dp
    ) {
        Column(
            modifier = Modifier
                .background(Brush.verticalGradient(listOf(grad.first().copy(alpha = 0.22f), Color.Transparent)))
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
                Text(
                    text = if (isOutgoing) "أرسلت هدية فاخرة" else "هدية خاصة لك",
                    color = accent,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            AnimatedGiftArtwork(
                iconKey = giftCard.iconKey,
                emoji = giftCard.customEmoji ?: "🎁",
                rarity = giftCard.rarity,
                size = 84.dp
            )

            Text(
                text = giftCard.title,
                color = colors.text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(shape = CircleShape, color = accent.copy(alpha = 0.2f), border = BorderStroke(0.8.dp, accent.copy(alpha = 0.5f))) {
                    Text(
                        text = CatalogData.getRarityLabel(giftCard.rarity),
                        color = accent,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                if (!giftCard.serialNumber.isNullOrBlank()) {
                    Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.1f)) {
                        Text(
                            text = giftCard.serialNumber,
                            color = colors.textMuted,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            if (!giftCard.note.isNullOrBlank()) {
                AppleEmojiText(
                    text = "«${giftCard.note}»",
                    color = colors.textMuted,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Button(
                onClick = onViewGift,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = accent.copy(alpha = 0.9f)),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
                    .testTag("gift_card_view_button")
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text("عرض الهدية", color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}
