package com.semyqofu.qohub.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

enum class ThemePalette(val displayName: String, val previewSeed: Color, val previewAccent: Color) {
    INDIGO_HUB("Космос", Color(0xFF4C4AD8), Color(0xFF008B86)),
    COOKIE_MINT("Печенька", Color(0xFF3E8E26), Color(0xFF2E9BFF)),
    SKY_OCEAN("Небо", Color(0xFF006495), Color(0xFF478A28)),
    BERRY_POP("Ягода", Color(0xFF9C3869), Color(0xFF6B53A8))
}

enum class ThemeMode(val label: String) {
    SYSTEM("Система"),
    LIGHT("Светлая"),
    DARK("Тёмная")
}

// Brand Indigo Hub palette — expressive indigo-violet primary paired with crisp teal tertiary
private val IndigoHubLight = lightColorScheme(
    primary = Color(0xFF4844C7),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE2E0FF),
    onPrimaryContainer = Color(0xFF0D006A),
    secondary = Color(0xFF5D5B72),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE3E0F9),
    onSecondaryContainer = Color(0xFF1A192C),
    tertiary = Color(0xFF006A66),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFF9CF2EC),
    onTertiaryContainer = Color(0xFF00201E),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFFCF8FF),
    onBackground = Color(0xFF1B1B23),
    surface = Color(0xFFFCF8FF),
    onSurface = Color(0xFF1B1B23),
    surfaceVariant = Color(0xFFE4E1F0),
    onSurfaceVariant = Color(0xFF474653),
    outline = Color(0xFF787685),
    outlineVariant = Color(0xFFC8C5D4),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF6F2FC),
    surfaceContainer = Color(0xFFF0ECF6),
    surfaceContainerHigh = Color(0xFFEAE6F1),
    surfaceContainerHighest = Color(0xFFE4E1EB),
    inverseSurface = Color(0xFF302F38),
    inverseOnSurface = Color(0xFFF3EFFA),
    inversePrimary = Color(0xFFC3C0FF)
)

private val IndigoHubDark = darkColorScheme(
    primary = Color(0xFFC3C0FF),
    onPrimary = Color(0xFF1D0D99),
    primaryContainer = Color(0xFF322CB0),
    onPrimaryContainer = Color(0xFFE2E0FF),
    secondary = Color(0xFFC7C4DD),
    onSecondary = Color(0xFF2F2E42),
    secondaryContainer = Color(0xFF454459),
    onSecondaryContainer = Color(0xFFE3E0F9),
    tertiary = Color(0xFF80D5D0),
    onTertiary = Color(0xFF003735),
    tertiaryContainer = Color(0xFF00504C),
    onTertiaryContainer = Color(0xFF9CF2EC),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF12121A),
    onBackground = Color(0xFFE4E1EB),
    surface = Color(0xFF12121A),
    onSurface = Color(0xFFE4E1EB),
    surfaceVariant = Color(0xFF474653),
    onSurfaceVariant = Color(0xFFC8C5D4),
    outline = Color(0xFF918F9E),
    outlineVariant = Color(0xFF474653),
    surfaceContainerLowest = Color(0xFF0D0D14),
    surfaceContainerLow = Color(0xFF1B1B23),
    surfaceContainer = Color(0xFF1F1F27),
    surfaceContainerHigh = Color(0xFF2A2932),
    surfaceContainerHighest = Color(0xFF35343D),
    inverseSurface = Color(0xFFE4E1EB),
    inverseOnSurface = Color(0xFF302F38),
    inversePrimary = Color(0xFF4844C7)
)

private val CookieMintLight = lightColorScheme(
    primary = Color(0xFF2E6C18),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFB3FA8F),
    onPrimaryContainer = Color(0xFF0A2100),
    secondary = Color(0xFF53634B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD6E8C9),
    onSecondaryContainer = Color(0xFF111F0C),
    tertiary = Color(0xFF00639B),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFCEE5FF),
    onTertiaryContainer = Color(0xFF001D33),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF7FBF1),
    onBackground = Color(0xFF181D16),
    surface = Color(0xFFF7FBF1),
    onSurface = Color(0xFF181D16),
    surfaceVariant = Color(0xFFDFE5D7),
    onSurfaceVariant = Color(0xFF43493E),
    outline = Color(0xFF73796D),
    outlineVariant = Color(0xFFC3C8BB),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF1F5EB),
    surfaceContainer = Color(0xFFEBEFE5),
    surfaceContainerHigh = Color(0xFFE5EAE0),
    surfaceContainerHighest = Color(0xFFE0E4DA),
    inverseSurface = Color(0xFF2D322B),
    inverseOnSurface = Color(0xFFEEF2E8),
    inversePrimary = Color(0xFF98DD76)
)

private val CookieMintDark = darkColorScheme(
    primary = Color(0xFF98DD76),
    onPrimary = Color(0xFF123800),
    primaryContainer = Color(0xFF1E5206),
    onPrimaryContainer = Color(0xFFB3FA8F),
    secondary = Color(0xFFBACCAE),
    onSecondary = Color(0xFF263420),
    secondaryContainer = Color(0xFF3C4B35),
    onSecondaryContainer = Color(0xFFD6E8C9),
    tertiary = Color(0xFF96CCFF),
    onTertiary = Color(0xFF003353),
    tertiaryContainer = Color(0xFF004A76),
    onTertiaryContainer = Color(0xFFCEE5FF),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF10150E),
    onBackground = Color(0xFFE0E4DA),
    surface = Color(0xFF10150E),
    onSurface = Color(0xFFE0E4DA),
    surfaceVariant = Color(0xFF43493E),
    onSurfaceVariant = Color(0xFFC3C8BB),
    outline = Color(0xFF8D9386),
    outlineVariant = Color(0xFF43493E),
    surfaceContainerLowest = Color(0xFF0B0F09),
    surfaceContainerLow = Color(0xFF181D16),
    surfaceContainer = Color(0xFF1C211A),
    surfaceContainerHigh = Color(0xFF272B24),
    surfaceContainerHighest = Color(0xFF31362E),
    inverseSurface = Color(0xFFE0E4DA),
    inverseOnSurface = Color(0xFF2D322B),
    inversePrimary = Color(0xFF2E6C18)
)

private val SkyOceanLight = lightColorScheme(
    primary = Color(0xFF00629E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCFE5FF),
    onPrimaryContainer = Color(0xFF001D34),
    secondary = Color(0xFF516070),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD5E4F7),
    onSecondaryContainer = Color(0xFF0E1D2A),
    tertiary = Color(0xFF3A6A1D),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFBBF395),
    onTertiaryContainer = Color(0xFF0B2000),
    background = Color(0xFFF7F9FF),
    onBackground = Color(0xFF181C20),
    surface = Color(0xFFF7F9FF),
    onSurface = Color(0xFF181C20),
    surfaceVariant = Color(0xFFDEE3EB),
    onSurfaceVariant = Color(0xFF42474E),
    outline = Color(0xFF72777F),
    outlineVariant = Color(0xFFC2C7CF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF1F4FA),
    surfaceContainer = Color(0xFFEBEEF4),
    surfaceContainerHigh = Color(0xFFE5E8EE),
    surfaceContainerHighest = Color(0xFFE0E3E9)
)

private val SkyOceanDark = darkColorScheme(
    primary = Color(0xFF99CBFF),
    onPrimary = Color(0xFF003355),
    primaryContainer = Color(0xFF004A79),
    onPrimaryContainer = Color(0xFFCFE5FF),
    secondary = Color(0xFFB9C8DA),
    onSecondary = Color(0xFF243240),
    secondaryContainer = Color(0xFF3A4857),
    onSecondaryContainer = Color(0xFFD5E4F7),
    tertiary = Color(0xFFA0D67B),
    onTertiary = Color(0xFF173800),
    tertiaryContainer = Color(0xFF245105),
    onTertiaryContainer = Color(0xFFBBF395),
    background = Color(0xFF101418),
    onBackground = Color(0xFFE0E3E9),
    surface = Color(0xFF101418),
    onSurface = Color(0xFFE0E3E9),
    surfaceVariant = Color(0xFF42474E),
    onSurfaceVariant = Color(0xFFC2C7CF),
    outline = Color(0xFF8C9199),
    outlineVariant = Color(0xFF42474E),
    surfaceContainerLowest = Color(0xFF0B0E12),
    surfaceContainerLow = Color(0xFF181C20),
    surfaceContainer = Color(0xFF1C2024),
    surfaceContainerHigh = Color(0xFF262A2F),
    surfaceContainerHighest = Color(0xFF31353A)
)

private val BerryPopLight = lightColorScheme(
    primary = Color(0xFF983867),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFD8E6),
    onPrimaryContainer = Color(0xFF3E0022),
    secondary = Color(0xFF735762),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFD9E5),
    onSecondaryContainer = Color(0xFF2A151F),
    tertiary = Color(0xFF66569B),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE9DDFF),
    onTertiaryContainer = Color(0xFF221154),
    background = Color(0xFFFFF8F9),
    onBackground = Color(0xFF22191C),
    surface = Color(0xFFFFF8F9),
    onSurface = Color(0xFF22191C),
    surfaceVariant = Color(0xFFF2DDE3),
    onSurfaceVariant = Color(0xFF514348),
    outline = Color(0xFF837378),
    outlineVariant = Color(0xFFD5C2C7),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFDF0F3),
    surfaceContainer = Color(0xFFF7EAED),
    surfaceContainerHigh = Color(0xFFF1E4E7),
    surfaceContainerHighest = Color(0xFFEBDFE2)
)

private val BerryPopDark = darkColorScheme(
    primary = Color(0xFFFFB0D0),
    onPrimary = Color(0xFF5E0838),
    primaryContainer = Color(0xFF7B204F),
    onPrimaryContainer = Color(0xFFFFD8E6),
    secondary = Color(0xFFE1BDCB),
    onSecondary = Color(0xFF412A34),
    secondaryContainer = Color(0xFF59404A),
    onSecondaryContainer = Color(0xFFFFD9E5),
    tertiary = Color(0xFFD1BCFF),
    onTertiary = Color(0xFF372769),
    tertiaryContainer = Color(0xFF4E3E81),
    onTertiaryContainer = Color(0xFFE9DDFF),
    background = Color(0xFF191114),
    onBackground = Color(0xFFEBDFE2),
    surface = Color(0xFF191114),
    onSurface = Color(0xFFEBDFE2),
    surfaceVariant = Color(0xFF514348),
    onSurfaceVariant = Color(0xFFD5C2C7),
    outline = Color(0xFF9D8D92),
    outlineVariant = Color(0xFF514348),
    surfaceContainerLowest = Color(0xFF130C0F),
    surfaceContainerLow = Color(0xFF22191C),
    surfaceContainer = Color(0xFF261D20),
    surfaceContainerHigh = Color(0xFF31272B),
    surfaceContainerHighest = Color(0xFF3C3236)
)

fun paletteColorScheme(palette: ThemePalette, darkTheme: Boolean): ColorScheme = when (palette) {
    ThemePalette.INDIGO_HUB -> if (darkTheme) IndigoHubDark else IndigoHubLight
    ThemePalette.COOKIE_MINT -> if (darkTheme) CookieMintDark else CookieMintLight
    ThemePalette.SKY_OCEAN -> if (darkTheme) SkyOceanDark else SkyOceanLight
    ThemePalette.BERRY_POP -> if (darkTheme) BerryPopDark else BerryPopLight
}

fun ColorScheme.withAmoledBlack(): ColorScheme = copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF0E0E14),
    surfaceContainer = Color(0xFF15151C),
    surfaceContainerHigh = Color(0xFF1E1E26),
    surfaceContainerHighest = Color(0xFF282832)
)
