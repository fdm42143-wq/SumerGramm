package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.APP_THEMES
import com.example.data.AppLanguage
import com.example.data.AppThemeId
import com.example.data.AppThemeOption

// خطوط نظيفة بأسلوب Apple SF Arabic & SF Pro (IBM Plex Sans Arabic + Cairo + Inter)
val SumerArabicFontFamily = FontFamily(
    Font(R.font.ibm_plex_sans_arabic, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_arabic, FontWeight.SemiBold),
    Font(R.font.ibm_plex_sans_arabic, FontWeight.Bold)
)

val SumerCairoFontFamily = FontFamily(
    Font(R.font.cairo, FontWeight.Normal),
    Font(R.font.cairo, FontWeight.Medium),
    Font(R.font.cairo, FontWeight.SemiBold),
    Font(R.font.cairo, FontWeight.Bold)
)

val SumerLatinFontFamily = FontFamily(
    Font(R.font.inter, FontWeight.Normal),
    Font(R.font.inter, FontWeight.Medium),
    Font(R.font.inter, FontWeight.SemiBold),
    Font(R.font.inter, FontWeight.Bold)
)

// Fallback family paired with AppleEmojiResolver (64px Apple Color Emoji cached PNG renderer)
val EmojiFontFamily: FontFamily = FontFamily.Default

@Immutable
data class SumerGramColors(
    val isDark: Boolean,
    val bg: Color,
    val surface: Color,
    val headerSolid: Color,
    val glassBg: Color,
    val glassBgStrong: Color,
    val glassHighlight: Color,
    val glassBorder: Color,
    val glassBorderBright: Color,
    val hairline: Color,
    val text: Color,
    val textMuted: Color,
    val accent: Color,
    val accentSoft: Color,
    val bubbleIn: Color,
    val bubbleOut: Color,
    val bubbleOutText: Color,
    val success: Color = Color(0xFF34C759),
    val warning: Color = Color(0xFFFF9F0A),
    val danger: Color = Color(0xFFFF453A)
)

val LocalSumerColors = staticCompositionLocalOf {
    SumerGramColors(
        isDark = true,
        bg = Color(0xFF000000),
        surface = Color(0xFF1C1C1E),
        headerSolid = Color(0xD90A0A0C),
        glassBg = Color(0x24FFFFFF),
        glassBgStrong = Color(0x38FFFFFF),
        glassHighlight = Color(0x26FFFFFF),
        glassBorder = Color(0x38FFFFFF),
        glassBorderBright = Color(0x47FFFFFF),
        hairline = Color(0x1EFFFFFF),
        text = Color(0xFFFFFFFF),
        textMuted = Color(0xFF8E8E93),
        accent = Color(0xFF0A84FF),
        accentSoft = Color(0x2E0A84FF),
        bubbleIn = Color(0xFF1C1C1E),
        bubbleOut = Color(0xFF0A84FF),
        bubbleOutText = Color(0xFFFFFFFF)
    )
}

fun buildSumerColors(option: AppThemeOption): SumerGramColors {
    val accent = Color(option.accentHex)
    return if (option.isDark) {
        SumerGramColors(
            isDark = true,
            bg = Color(option.bgHex),
            surface = Color(option.surfaceHex).copy(alpha = 0.88f),
            headerSolid = Color(option.headerHex).copy(alpha = 0.82f),
            glassBg = Color.White.copy(alpha = 0.14f),
            glassBgStrong = Color(option.surfaceHex).copy(alpha = 0.78f),
            glassHighlight = Color.White.copy(alpha = 0.18f),
            glassBorder = Color.White.copy(alpha = 0.22f),
            glassBorderBright = Color.White.copy(alpha = 0.30f),
            hairline = Color.White.copy(alpha = 0.12f),
            text = Color(0xFFFFFFFF),
            textMuted = Color(0xFF8E8E93),
            accent = accent,
            accentSoft = accent.copy(alpha = 0.22f),
            bubbleIn = Color(option.bubbleInHex).copy(alpha = 0.92f),
            bubbleOut = Color(option.bubbleOutHex),
            bubbleOutText = Color(option.bubbleOutTextHex)
        )
    } else {
        SumerGramColors(
            isDark = false,
            bg = Color(option.bgHex),
            surface = Color.White,
            headerSolid = Color(option.headerHex).copy(alpha = 0.84f),
            glassBg = Color.White.copy(alpha = 0.68f),
            glassBgStrong = Color.White.copy(alpha = 0.88f),
            glassHighlight = Color.White,
            glassBorder = Color(0xFF000000).copy(alpha = 0.10f),
            glassBorderBright = Color.White,
            hairline = Color(0xFF3C3C43).copy(alpha = 0.14f),
            text = Color(0xFF000000),
            textMuted = Color(0xFF6E6E73),
            accent = accent,
            accentSoft = accent.copy(alpha = 0.13f),
            bubbleIn = Color.White,
            bubbleOut = Color(option.bubbleOutHex),
            bubbleOutText = Color(option.bubbleOutTextHex)
        )
    }
}

private fun sumerTypography(isArabic: Boolean): Typography {
    val family = if (isArabic) SumerArabicFontFamily else SumerLatinFontFamily
    return Typography(
        displayLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = 33.sp, lineHeight = 39.sp, letterSpacing = (-0.5).sp),
        headlineMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 30.sp, letterSpacing = (-0.3).sp),
        titleLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = 19.sp, lineHeight = 25.sp, letterSpacing = (-0.2).sp),
        titleMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp, letterSpacing = (-0.15).sp),
        titleSmall = TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = 14.5.sp, lineHeight = 20.sp),
        bodyLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 15.5.sp, lineHeight = 22.sp),
        bodyMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 19.5.sp),
        bodySmall = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.5.sp),
        labelLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
        labelMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = 12.sp),
        labelSmall = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 10.5.sp)
    )
}

fun avatarGradientBrush(key: String): Brush = when (key) {
    "indigo" -> Brush.linearGradient(listOf(Color(0xFF5E5CE6), Color(0xFF7D7AFF)))
    "emerald" -> Brush.linearGradient(listOf(Color(0xFF30D158), Color(0xFF00C7BE)))
    "rose" -> Brush.linearGradient(listOf(Color(0xFFFF375F), Color(0xFFFF6482)))
    "amber" -> Brush.linearGradient(listOf(Color(0xFFFF9F0A), Color(0xFFFF6B00)))
    "cyan" -> Brush.linearGradient(listOf(Color(0xFF32ADE6), Color(0xFF0A84FF)))
    "slate" -> Brush.linearGradient(listOf(Color(0xFF636366), Color(0xFF2C2C2E)))
    "fuchsia" -> Brush.linearGradient(listOf(Color(0xFFBF5AF2), Color(0xFFFF375F)))
    else -> Brush.linearGradient(listOf(Color(0xFF38BDF8), Color(0xFF0A84FF)))
}

fun storyGradientBrush(key: String): Brush = when (key) {
    "rose" -> Brush.verticalGradient(listOf(Color(0xFFFF375F), Color(0xFFBF5AF2), Color(0xFF2D1048)))
    "emerald" -> Brush.verticalGradient(listOf(Color(0xFF30D158), Color(0xFF00B8A9), Color(0xFF0E3E4A)))
    "amber" -> Brush.verticalGradient(listOf(Color(0xFFFF9F0A), Color(0xFFFF6B00), Color(0xFF6E1D14)))
    "slate" -> Brush.verticalGradient(listOf(Color(0xFF3A3A3C), Color(0xFF1C1C1E), Color(0xFF000000)))
    else -> Brush.verticalGradient(listOf(Color(0xFF0A84FF), Color(0xFF5E5CE6), Color(0xFF1A1744)))
}

fun ambientGlassBackdrop(colors: SumerGramColors): Brush = if (colors.isDark) {
    Brush.verticalGradient(
        listOf(
            Color(0xFF000000),
            Color(0xFF000000),
            Color(0xFF070709)
        )
    )
} else {
    Brush.verticalGradient(
        listOf(
            Color(0xFFF2F2F7),
            Color(0xFFF2F2F7),
            Color(0xFFEBEBF2)
        )
    )
}

@Composable
fun iosSwitchColors(): androidx.compose.material3.SwitchColors {
    val colors = LocalSumerColors.current
    return androidx.compose.material3.SwitchDefaults.colors(
        checkedThumbColor = Color.White,
        checkedTrackColor = Color(0xFF34C759),
        checkedBorderColor = Color.Transparent,
        uncheckedThumbColor = Color.White,
        uncheckedTrackColor = if (colors.isDark) Color(0xFF39393D) else Color(0xFFE9E9EB),
        uncheckedBorderColor = Color.Transparent
    )
}

@Composable
fun SumerGramTheme(
    themeId: AppThemeId = AppThemeId.sumer_dark,
    language: AppLanguage = AppLanguage.ar,
    content: @Composable () -> Unit
) {
    val option = APP_THEMES.find { it.id == themeId } ?: APP_THEMES.first()
    val colors = buildSumerColors(option)
    val layoutDirection = if (language == AppLanguage.ar) LayoutDirection.Rtl else LayoutDirection.Ltr

    val m3Scheme = if (option.isDark) {
        darkColorScheme(
            primary = colors.accent,
            onPrimary = Color.White,
            secondary = colors.accent,
            background = colors.bg,
            onBackground = colors.text,
            surface = colors.surface,
            onSurface = colors.text,
            surfaceVariant = colors.bubbleIn,
            onSurfaceVariant = colors.textMuted,
            error = colors.danger
        )
    } else {
        lightColorScheme(
            primary = colors.accent,
            onPrimary = Color.White,
            secondary = colors.accent,
            background = colors.bg,
            onBackground = colors.text,
            surface = colors.surface,
            onSurface = colors.text,
            surfaceVariant = colors.bubbleIn,
            onSurfaceVariant = colors.textMuted,
            error = colors.danger
        )
    }

    CompositionLocalProvider(
        LocalSumerColors provides colors,
        LocalLayoutDirection provides layoutDirection
    ) {
        MaterialTheme(
            colorScheme = m3Scheme,
            typography = sumerTypography(language == AppLanguage.ar),
            content = content
        )
    }
}
