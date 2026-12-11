package com.zacharris.cardshelp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// one fixed black/red/gold scheme. dynamic (wallpaper) colors are off on purpose,
// otherwise Android 12+ would replace these colors with the phone's wallpaper colors
private val PokerColorScheme = darkColorScheme(
    primary = CasinoRed,
    onPrimary = Color.White,
    primaryContainer = WineRed,
    onPrimaryContainer = OffWhite,
    secondary = Gold,
    onSecondary = Color.Black,
    secondaryContainer = RailBrown,
    onSecondaryContainer = Gold,
    tertiary = FeltGreen,
    onTertiary = Color.White,
    background = TableBlack,
    onBackground = OffWhite,
    surface = Charcoal,
    onSurface = OffWhite,
    surfaceVariant = CharcoalLight,
    onSurfaceVariant = MutedGrey,
    surfaceContainerLowest = TableBlack,
    surfaceContainerLow = Charcoal,
    surfaceContainer = Charcoal,
    surfaceContainerHigh = CharcoalLight,
    surfaceContainerHighest = CharcoalHigh,
    outline = OutlineGrey,
    outlineVariant = OutlineGrey,
    error = ErrorRed,
    onError = Color.Black
)

// always dark, even when the phone is in light mode
@Composable
fun CardsHelpTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PokerColorScheme,
        typography = Typography,
        content = content
    )
}
