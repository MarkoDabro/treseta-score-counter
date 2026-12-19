package com.markodabro.treseta.ui.theme

import android.content.Context
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private const val PREFS_NAME = "treseta_prefs"
private const val KEY_SELECTED_THEME = "selected_theme"

enum class TresetaThemeStyle(
    val storageKey: String,
    val displayName: String,
    val subtitle: String
) {
    TRIESTINE("triestine", "Triestine Navy", "Klasični tršćanski stol"),
    EMERALD("emerald", "Emerald Felt", "Tradicionalni zeleni stol");

    companion object {
        fun fromStorageKey(key: String?): TresetaThemeStyle {
            return entries.firstOrNull { it.storageKey == key } ?: TRIESTINE
        }
    }
}

@Immutable
data class TresetaPalette(
    val style: TresetaThemeStyle,
    val tableDeep: Color,
    val tableMid: Color,
    val traySurface: Color,
    val trayBorder: Color,
    val cardSurface: Color,
    val cardPaperWarm: Color,
    val cardTileSurface: Color,
    val cardInk: Color,
    val cardInkMuted: Color,
    val ruleLineInk: Color,
    val cardOuterBorder: Color,
    val cardInnerAccent: Color,
    val teamMiAccent: Color,
    val teamMiDark: Color,
    val teamMiSoft: Color,
    val teamViAccent: Color,
    val teamViDark: Color,
    val teamViSoft: Color,
    val goldAccent: Color,
    val goldDeep: Color,
    val goldSoft: Color
)

val TriestineNavyPalette = TresetaPalette(
    style = TresetaThemeStyle.TRIESTINE,
    tableDeep = TableNavyDeep,
    tableMid = TableNavyMid,
    traySurface = TrayNavy,
    trayBorder = TrayNavyBorder,
    cardSurface = CardIvory,
    cardPaperWarm = CardPaperWarm,
    cardTileSurface = CardWhitePure,
    cardInk = CardInk,
    cardInkMuted = CardInkMuted,
    ruleLineInk = RuleLineInk,
    cardOuterBorder = CardInk,
    cardInnerAccent = ModianoGoldDeep,
    teamMiAccent = TriestineBlue,
    teamMiDark = TriestineBlueDark,
    teamMiSoft = TriestineBlueSoft,
    teamViAccent = TriestineCrimson,
    teamViDark = TriestineCrimsonDark,
    teamViSoft = TriestineCrimsonSoft,
    goldAccent = ModianoGold,
    goldDeep = ModianoGoldDeep,
    goldSoft = ModianoGoldSoft
)

val EmeraldFeltPalette = TresetaPalette(
    style = TresetaThemeStyle.EMERALD,
    tableDeep = TableEmeraldDeep,
    tableMid = TableEmeraldMid,
    traySurface = TrayEmerald,
    trayBorder = TrayEmeraldBorder,
    cardSurface = CardIvory,
    cardPaperWarm = CardPaperWarm,
    cardTileSurface = CardWhitePure,
    cardInk = CardInk,
    cardInkMuted = CardInkMuted,
    ruleLineInk = RuleLineInk,
    cardOuterBorder = CardInk,
    cardInnerAccent = EmeraldGoldDeep,
    teamMiAccent = EmeraldAccent,
    teamMiDark = EmeraldAccentDark,
    teamMiSoft = EmeraldAccentSoft,
    teamViAccent = TriestineCrimson,
    teamViDark = TriestineCrimsonDark,
    teamViSoft = TriestineCrimsonSoft,
    goldAccent = EmeraldGold,
    goldDeep = EmeraldGoldDeep,
    goldSoft = EmeraldGoldSoft
)

val LocalTresetaPalette = staticCompositionLocalOf { TriestineNavyPalette }

fun loadSavedThemeStyle(context: Context): TresetaThemeStyle {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    return TresetaThemeStyle.fromStorageKey(prefs.getString(KEY_SELECTED_THEME, null))
}

fun saveThemeStyle(context: Context, style: TresetaThemeStyle) {
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_SELECTED_THEME, style.storageKey)
        .apply()
}

private fun paletteToLightColorScheme(palette: TresetaPalette) = lightColorScheme(
    primary = palette.goldAccent,
    onPrimary = palette.cardInk,
    primaryContainer = palette.goldSoft,
    onPrimaryContainer = palette.cardInk,
    secondary = palette.teamMiAccent,
    onSecondary = Color.White,
    secondaryContainer = palette.teamMiSoft,
    onSecondaryContainer = palette.teamMiDark,
    tertiary = palette.teamViAccent,
    onTertiary = Color.White,
    tertiaryContainer = palette.teamViSoft,
    onTertiaryContainer = palette.teamViDark,
    background = palette.tableDeep,
    onBackground = palette.cardSurface,
    surface = palette.cardSurface,
    onSurface = palette.cardInk,
    surfaceVariant = palette.cardPaperWarm,
    onSurfaceVariant = palette.cardInkMuted,
    outline = palette.ruleLineInk,
    error = palette.teamViAccent,
    onError = Color.White
)

private fun paletteToDarkColorScheme(palette: TresetaPalette) = darkColorScheme(
    primary = palette.goldAccent,
    onPrimary = palette.cardInk,
    secondary = palette.teamMiAccent,
    onSecondary = Color.White,
    tertiary = palette.teamViAccent,
    onTertiary = Color.White,
    background = palette.tableDeep,
    onBackground = palette.cardSurface,
    surface = palette.cardSurface,
    onSurface = palette.cardInk
)

@Composable
fun TresetaTheme(
    themeStyle: TresetaThemeStyle = TresetaThemeStyle.TRIESTINE,
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val palette = when (themeStyle) {
        TresetaThemeStyle.TRIESTINE -> TriestineNavyPalette
        TresetaThemeStyle.EMERALD -> EmeraldFeltPalette
    }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> paletteToDarkColorScheme(palette)
        else -> paletteToLightColorScheme(palette)
    }

    CompositionLocalProvider(LocalTresetaPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
