package com.example.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage

/**
 * عارض إيموجي Apple iOS الأصلي عالي الدقة مع كاش Coil سريع وسلس.
 * يعتمد على حزمة Apple Color Emoji (64px) لعرض كل إيموجي داخل المحادثات والتفاعلات والقصص
 * بنفس مظهر آيفون الأصلي مع fallback تلقائي عند عدم توفر الإنترنت.
 */
object AppleEmojiResolver {
    private const val CDN_BASE = "https://cdn.jsdelivr.net/npm/emoji-datasource-apple@15.1.2/img/apple/64/"

    private val emojiRegex = Regex(
        """((?:\p{Regional_Indicator}{2})|(?:[0-9#*]\uFE0F?\u20E3)|(?:[\u203C-\u3299\u00A9\u00AE\uD83C-\uDBFF][\uDC00-\uDFFF]?[\uFE0F\u200D\uD83C-\uDBFF\uDC00-\uDFFF]*))"""
    )

    fun toAppleUrl(emoji: String): String {
        val codePoints = mutableListOf<String>()
        var i = 0
        while (i < emoji.length) {
            val cp = emoji.codePointAt(i)
            i += Character.charCount(cp)
            if (cp != 0xFE0F && cp != 0xFE0E) {
                codePoints.add(cp.toString(16).lowercase())
            }
        }
        return "$CDN_BASE${codePoints.joinToString("-")}.png"
    }

    fun isLikelyEmoji(segment: String): Boolean {
        if (segment.isBlank()) return false
        val firstCp = segment.codePointAt(0)
        return firstCp >= 0x1F000 ||
            firstCp in 0x2600..0x27BF ||
            firstCp in 0x2300..0x23FF ||
            firstCp in 0x2B00..0x2BFF ||
            firstCp in 0x1F1E6..0x1F1FF ||
            firstCp == 0x2764 || firstCp == 0x2728 || firstCp == 0x2B50 ||
            firstCp == 0x2705 || firstCp == 0x274C || firstCp == 0x26A1 ||
            segment.contains('\u20E3')
    }

    fun extractTokens(text: String): List<Pair<String, Boolean>> {
        if (text.isEmpty()) return emptyList()
        val result = mutableListOf<Pair<String, Boolean>>()
        var lastIndex = 0
        for (match in emojiRegex.findAll(text)) {
            if (match.range.first > lastIndex) {
                result.add(text.substring(lastIndex, match.range.first) to false)
            }
            val token = match.value
            if (isLikelyEmoji(token) && token != "✓" && token != "✓✓") {
                result.add(token to true)
            } else {
                result.add(token to false)
            }
            lastIndex = match.range.last + 1
        }
        if (lastIndex < text.length) {
            result.add(text.substring(lastIndex) to false)
        }
        return result
    }
}

@Composable
fun AppleEmojiGlyph(
    emoji: String,
    size: Dp = 24.dp,
    modifier: Modifier = Modifier
) {
    val url = remember(emoji) { AppleEmojiResolver.toAppleUrl(emoji) }
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        SubcomposeAsyncImage(
            model = url,
            contentDescription = emoji,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(),
            loading = {
                Text(
                    text = emoji,
                    fontSize = (size.value * 0.78f).sp,
                    textAlign = TextAlign.Center
                )
            },
            error = {
                Text(
                    text = emoji,
                    fontSize = (size.value * 0.78f).sp,
                    textAlign = TextAlign.Center
                )
            }
        )
    }
}

@Composable
fun AppleEmojiText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    style: TextStyle = LocalTextStyle.current,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip
) {
    val effectiveSize = when {
        fontSize != TextUnit.Unspecified -> fontSize
        style.fontSize != TextUnit.Unspecified -> style.fontSize
        else -> 15.sp
    }
    val emojiSizeSp = (effectiveSize.value * 1.18f).sp
    val tokens = remember(text) { AppleEmojiResolver.extractTokens(text) }
    val hasEmoji = remember(tokens) { tokens.any { it.second } }

    if (!hasEmoji) {
        Text(
            text = text,
            modifier = modifier,
            color = color,
            style = style,
            fontSize = fontSize,
            fontWeight = fontWeight,
            textAlign = textAlign,
            maxLines = maxLines,
            overflow = overflow
        )
        return
    }

    val (annotated, inlineMap) = remember(tokens, emojiSizeSp) {
        val inline = mutableMapOf<String, InlineTextContent>()
        val str = buildAnnotatedString {
            var counter = 0
            for ((segment, isEmoji) in tokens) {
                if (isEmoji) {
                    val id = "ae_$counter"
                    counter++
                    appendInlineContent(id = id, alternateText = segment)
                    inline[id] = InlineTextContent(
                        Placeholder(
                            width = emojiSizeSp,
                            height = emojiSizeSp,
                            placeholderVerticalAlign = PlaceholderVerticalAlign.Center
                        )
                    ) {
                        AppleEmojiGlyph(
                            emoji = segment,
                            size = emojiSizeSp.value.dp
                        )
                    }
                } else {
                    append(segment)
                }
            }
        }
        str to inline
    }

    Text(
        text = annotated,
        inlineContent = inlineMap,
        modifier = modifier,
        color = color,
        style = style,
        fontSize = fontSize,
        fontWeight = fontWeight,
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = overflow
    )
}
