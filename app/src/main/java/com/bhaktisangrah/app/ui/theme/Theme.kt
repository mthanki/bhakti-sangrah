package com.bhaktisangrah.app.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.bhaktisangrah.app.R

val NotoSerifDevanagari = FontFamily(
    Font(R.font.noto_serif_devanagari_regular, FontWeight.Normal),
    Font(R.font.noto_serif_devanagari_medium, FontWeight.Medium),
    Font(R.font.noto_serif_devanagari_semibold, FontWeight.SemiBold),
    Font(R.font.noto_serif_devanagari_bold, FontWeight.Bold)
)

val NotoSerifGujarati = FontFamily(
    Font(R.font.noto_serif_gujarati_regular, FontWeight.Normal),
    Font(R.font.noto_serif_gujarati_semibold, FontWeight.SemiBold),
    Font(R.font.noto_serif_gujarati_bold, FontWeight.Bold)
)

// Traditional Hindu Granth / Pothi palette paired with Material 3 tokens
private val SaffronPrimary = Color(0xFFB8430E)
private val MarigoldContainer = Color(0xFFFFDFC4)
private val KumkumSecondary = Color(0xFF7E1F28)
private val SandalwoodRose = Color(0xFFF6DADF)
private val TempleGold = Color(0xFF9C6914)
private val ParchmentBg = Color(0xFFFFF7EA)
private val SandalwoodInk = Color(0xFF2B1609)

private val SacredLightColorScheme = lightColorScheme(
    primary = SaffronPrimary,
    onPrimary = Color(0xFFFFFBF5),
    primaryContainer = MarigoldContainer,
    onPrimaryContainer = Color(0xFF3E1200),
    secondary = KumkumSecondary,
    onSecondary = Color(0xFFFFF8F6),
    secondaryContainer = SandalwoodRose,
    onSecondaryContainer = Color(0xFF3B0910),
    tertiary = TempleGold,
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFBE7BA),
    onTertiaryContainer = Color(0xFF331F00),
    background = ParchmentBg,
    onBackground = SandalwoodInk,
    surface = ParchmentBg,
    onSurface = SandalwoodInk,
    surfaceVariant = Color(0xFFF6E7CE),
    onSurfaceVariant = Color(0xFF5D3A22),
    surfaceContainerLowest = Color(0xFFFFFCF6),
    surfaceContainerLow = Color(0xFFFFF2DE),
    surfaceContainer = Color(0xFFFCECD3),
    surfaceContainerHigh = Color(0xFFF5E2C3),
    surfaceContainerHighest = Color(0xFFECD5B0),
    outline = Color(0xFFC59B6D),
    outlineVariant = Color(0xFFE3C8A4)
)

private val SacredDarkColorScheme = darkColorScheme(
    primary = Color(0xFFFF9B54),
    onPrimary = Color(0xFF471800),
    primaryContainer = Color(0xFF6B2806),
    onPrimaryContainer = Color(0xFFFFDEC5),
    secondary = Color(0xFFE69BA2),
    onSecondary = Color(0xFF4C1118),
    secondaryContainer = Color(0xFF621B23),
    onSecondaryContainer = Color(0xFFFFDADE),
    tertiary = Color(0xFFE4B95C),
    onTertiary = Color(0xFF3E2900),
    tertiaryContainer = Color(0xFF5C3E02),
    onTertiaryContainer = Color(0xFFFFE6AE),
    background = Color(0xFF1A0F09),
    onBackground = Color(0xFFF6E7D1),
    surface = Color(0xFF1A0F09),
    onSurface = Color(0xFFF6E7D1),
    surfaceVariant = Color(0xFF2D1C12),
    onSurfaceVariant = Color(0xFFD9BCA0),
    surfaceContainerLowest = Color(0xFF140B06),
    surfaceContainerLow = Color(0xFF22140C),
    surfaceContainer = Color(0xFF28180F),
    surfaceContainerHigh = Color(0xFF331F14),
    surfaceContainerHighest = Color(0xFF3F271A),
    outline = Color(0xFF8C6843),
    outlineVariant = Color(0xFF4A311E)
)

private val SacredTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = NotoSerifDevanagari,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 40.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = NotoSerifDevanagari,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 34.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = NotoSerifDevanagari,
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        lineHeight = 30.sp
    ),
    titleLarge = TextStyle(
        fontFamily = NotoSerifDevanagari,
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontFamily = NotoSerifDevanagari,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    titleSmall = TextStyle(
        fontFamily = NotoSerifDevanagari,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 21.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = NotoSerifDevanagari,
        fontWeight = FontWeight.Normal,
        fontSize = 17.sp,
        lineHeight = 28.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = NotoSerifDevanagari,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 24.sp
    ),
    bodySmall = TextStyle(
        fontFamily = NotoSerifDevanagari,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp
    ),
    labelLarge = TextStyle(
        fontFamily = NotoSerifDevanagari,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = NotoSerifDevanagari,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 17.sp
    ),
    labelSmall = TextStyle(
        fontFamily = NotoSerifDevanagari,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp
    )
)

@Composable
fun BhaktiSangrahTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) SacredDarkColorScheme else SacredLightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val bgColor = colorScheme.background.toArgb()
            @Suppress("DEPRECATION")
            window.statusBarColor = bgColor
            @Suppress("DEPRECATION")
            window.navigationBarColor = bgColor
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SacredTypography,
        content = content
    )
}
