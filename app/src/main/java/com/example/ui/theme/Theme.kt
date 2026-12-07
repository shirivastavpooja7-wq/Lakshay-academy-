package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class ThemeMode(val code: String, val label: String) {
    SYSTEM("SYSTEM", "System Default"),
    LIGHT("LIGHT", "Light Mode"),
    DARK("DARK", "Dark Mode");

    companion object {
        fun fromCode(raw: String?): ThemeMode =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: SYSTEM
    }
}

enum class AppThemePalette(
    val code: String,
    val label: String,
    val swatchColor: Color
) {
    ROYAL_BLUE("ROYAL_BLUE", "Royal Blue", RoyalBlue),
    EMERALD_TEAL("EMERALD_TEAL", "Emerald Teal", EmeraldPrimary),
    CRIMSON_MAROON("CRIMSON_MAROON", "KVS Maroon", MaroonPrimary),
    INDIGO_VIOLET("INDIGO_VIOLET", "Indigo Scholar", IndigoPrimary),
    AMBER_GOLD("AMBER_GOLD", "Amber Heritage", AmberPrimary),
    OCEAN_CYAN("OCEAN_CYAN", "Ocean Cyan", OceanPrimary);

    companion object {
        fun fromCode(raw: String?): AppThemePalette =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: ROYAL_BLUE
    }
}

private fun lightSchemeFor(palette: AppThemePalette): ColorScheme = when (palette) {
    AppThemePalette.ROYAL_BLUE -> lightColorScheme(
        primary = RoyalBlue,
        onPrimary = Color.White,
        primaryContainer = RoyalBlueContainer,
        onPrimaryContainer = OnRoyalBlueContainer,
        secondary = CeruleanSky,
        onSecondary = Color.White,
        secondaryContainer = CeruleanContainer,
        onSecondaryContainer = OnCeruleanContainer,
        tertiary = AcademicGold,
        onTertiary = Color.White,
        tertiaryContainer = AcademicGoldContainer,
        onTertiaryContainer = OnAcademicGoldContainer,
        error = CrestCrimson,
        onError = Color.White,
        errorContainer = CrestCrimsonContainer,
        onErrorContainer = OnCrestCrimsonContainer,
        background = SurfaceIce,
        onBackground = InkPrimary,
        surface = SurfaceWhite,
        onSurface = InkPrimary,
        surfaceVariant = SurfaceVariantMist,
        onSurfaceVariant = InkSecondary,
        outline = OutlineMist,
        outlineVariant = Color(0xFFE2E8F0)
    )
    AppThemePalette.EMERALD_TEAL -> lightColorScheme(
        primary = EmeraldPrimary,
        onPrimary = Color.White,
        primaryContainer = EmeraldContainer,
        onPrimaryContainer = OnEmeraldContainer,
        secondary = OceanPrimary,
        onSecondary = Color.White,
        secondaryContainer = OceanContainer,
        onSecondaryContainer = OnOceanContainer,
        tertiary = AcademicGold,
        onTertiary = Color.White,
        tertiaryContainer = AcademicGoldContainer,
        onTertiaryContainer = OnAcademicGoldContainer,
        error = CrestCrimson,
        onError = Color.White,
        errorContainer = CrestCrimsonContainer,
        onErrorContainer = OnCrestCrimsonContainer,
        background = Color(0xFFF3FAF8),
        onBackground = InkPrimary,
        surface = SurfaceWhite,
        onSurface = InkPrimary,
        surfaceVariant = Color(0xFFE4F4F1),
        onSurfaceVariant = InkSecondary,
        outline = Color(0xFFBBDCD6),
        outlineVariant = Color(0xFFD9ECE8)
    )
    AppThemePalette.CRIMSON_MAROON -> lightColorScheme(
        primary = MaroonPrimary,
        onPrimary = Color.White,
        primaryContainer = MaroonContainer,
        onPrimaryContainer = OnMaroonContainer,
        secondary = RoyalBlue,
        onSecondary = Color.White,
        secondaryContainer = RoyalBlueContainer,
        onSecondaryContainer = OnRoyalBlueContainer,
        tertiary = AcademicGold,
        onTertiary = Color.White,
        tertiaryContainer = AcademicGoldContainer,
        onTertiaryContainer = OnAcademicGoldContainer,
        error = CrestCrimson,
        onError = Color.White,
        errorContainer = CrestCrimsonContainer,
        onErrorContainer = OnCrestCrimsonContainer,
        background = Color(0xFFFCF6F7),
        onBackground = InkPrimary,
        surface = SurfaceWhite,
        onSurface = InkPrimary,
        surfaceVariant = Color(0xFFF7E9EC),
        onSurfaceVariant = InkSecondary,
        outline = Color(0xFFE5C4CC),
        outlineVariant = Color(0xFFF1DCE1)
    )
    AppThemePalette.INDIGO_VIOLET -> lightColorScheme(
        primary = IndigoPrimary,
        onPrimary = Color.White,
        primaryContainer = IndigoContainer,
        onPrimaryContainer = OnIndigoContainer,
        secondary = CeruleanSky,
        onSecondary = Color.White,
        secondaryContainer = CeruleanContainer,
        onSecondaryContainer = OnCeruleanContainer,
        tertiary = AcademicGold,
        onTertiary = Color.White,
        tertiaryContainer = AcademicGoldContainer,
        onTertiaryContainer = OnAcademicGoldContainer,
        error = CrestCrimson,
        onError = Color.White,
        errorContainer = CrestCrimsonContainer,
        onErrorContainer = OnCrestCrimsonContainer,
        background = Color(0xFFF6F6FD),
        onBackground = InkPrimary,
        surface = SurfaceWhite,
        onSurface = InkPrimary,
        surfaceVariant = Color(0xFFECECFC),
        onSurfaceVariant = InkSecondary,
        outline = Color(0xFFCBCBF0),
        outlineVariant = Color(0xFFE1E1F7)
    )
    AppThemePalette.AMBER_GOLD -> lightColorScheme(
        primary = AmberPrimary,
        onPrimary = Color.White,
        primaryContainer = AmberContainer,
        onPrimaryContainer = OnAmberContainer,
        secondary = RoyalBlue,
        onSecondary = Color.White,
        secondaryContainer = RoyalBlueContainer,
        onSecondaryContainer = OnRoyalBlueContainer,
        tertiary = EmeraldPrimary,
        onTertiary = Color.White,
        tertiaryContainer = EmeraldContainer,
        onTertiaryContainer = OnEmeraldContainer,
        error = CrestCrimson,
        onError = Color.White,
        errorContainer = CrestCrimsonContainer,
        onErrorContainer = OnCrestCrimsonContainer,
        background = Color(0xFFFCF9F2),
        onBackground = InkPrimary,
        surface = SurfaceWhite,
        onSurface = InkPrimary,
        surfaceVariant = Color(0xFFF6EFE0),
        onSurfaceVariant = InkSecondary,
        outline = Color(0xFFE5D5B5),
        outlineVariant = Color(0xFFF1E7D2)
    )
    AppThemePalette.OCEAN_CYAN -> lightColorScheme(
        primary = OceanPrimary,
        onPrimary = Color.White,
        primaryContainer = OceanContainer,
        onPrimaryContainer = OnOceanContainer,
        secondary = EmeraldPrimary,
        onSecondary = Color.White,
        secondaryContainer = EmeraldContainer,
        onSecondaryContainer = OnEmeraldContainer,
        tertiary = AcademicGold,
        onTertiary = Color.White,
        tertiaryContainer = AcademicGoldContainer,
        onTertiaryContainer = OnAcademicGoldContainer,
        error = CrestCrimson,
        onError = Color.White,
        errorContainer = CrestCrimsonContainer,
        onErrorContainer = OnCrestCrimsonContainer,
        background = Color(0xFFF2F9FD),
        onBackground = InkPrimary,
        surface = SurfaceWhite,
        onSurface = InkPrimary,
        surfaceVariant = Color(0xFFE4F1FA),
        onSurfaceVariant = InkSecondary,
        outline = Color(0xFFBDD9EC),
        outlineVariant = Color(0xFFD9EAF5)
    )
}

private fun darkSchemeFor(palette: AppThemePalette): ColorScheme {
    val primary = when (palette) {
        AppThemePalette.ROYAL_BLUE -> DarkPrimary
        AppThemePalette.EMERALD_TEAL -> EmeraldDarkPrimary
        AppThemePalette.CRIMSON_MAROON -> MaroonDarkPrimary
        AppThemePalette.INDIGO_VIOLET -> IndigoDarkPrimary
        AppThemePalette.AMBER_GOLD -> AmberDarkPrimary
        AppThemePalette.OCEAN_CYAN -> OceanDarkPrimary
    }
    val primaryContainer = when (palette) {
        AppThemePalette.ROYAL_BLUE -> DarkPrimaryContainer
        AppThemePalette.EMERALD_TEAL -> Color(0xFF115E59)
        AppThemePalette.CRIMSON_MAROON -> Color(0xFF881337)
        AppThemePalette.INDIGO_VIOLET -> Color(0xFF3730A3)
        AppThemePalette.AMBER_GOLD -> Color(0xFF92400E)
        AppThemePalette.OCEAN_CYAN -> Color(0xFF075985)
    }
    return darkColorScheme(
        primary = primary,
        onPrimary = Color(0xFF0A1429),
        primaryContainer = primaryContainer,
        onPrimaryContainer = Color(0xFFF1F5F9),
        secondary = DarkSecondary,
        onSecondary = DarkOnSecondary,
        secondaryContainer = DarkSecondaryContainer,
        onSecondaryContainer = Color(0xFFE0F2FE),
        tertiary = Color(0xFFFBBF24),
        onTertiary = Color(0xFF451A03),
        tertiaryContainer = Color(0xFF78350F),
        onTertiaryContainer = Color(0xFFFEF3C7),
        error = Color(0xFFF87171),
        onError = Color(0xFF450A0A),
        errorContainer = Color(0xFF7F1D1D),
        onErrorContainer = Color(0xFFFEE2E2),
        background = DarkBackground,
        onBackground = DarkOnSurface,
        surface = DarkSurface,
        onSurface = DarkOnSurface,
        surfaceVariant = DarkSurfaceVariant,
        onSurfaceVariant = DarkOnSurfaceVariant,
        outline = DarkOutline,
        outlineVariant = Color(0xFF233252)
    )
}

val LakshyaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun LakshyaAcademyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    palette: AppThemePalette = AppThemePalette.ROYAL_BLUE,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) darkSchemeFor(palette) else lightSchemeFor(palette)
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = LakshyaShapes,
        content = content
    )
}
