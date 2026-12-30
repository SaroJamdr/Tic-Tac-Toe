package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class GamePalette(
    val playerX: Color,
    val playerXContainer: Color,
    val playerXWinTile: Color,
    val playerO: Color,
    val playerOContainer: Color,
    val playerOWinTile: Color,
    val winAccent: Color,
    val winAccentContainer: Color,
    val boardTray: Color,
    val tileSurface: Color,
    val tileBorder: Color,
    val subtleDot: Color,
)

private val LightGamePalette = GamePalette(
    playerX = CoralXLight,
    playerXContainer = CoralXContainerLight,
    playerXWinTile = CoralXWinTileLight,
    playerO = TealOLight,
    playerOContainer = TealOContainerLight,
    playerOWinTile = TealOWinTileLight,
    winAccent = BrassAccentLight,
    winAccentContainer = BrassContainerLight,
    boardTray = WarmTray,
    tileSurface = CeramicTileLight,
    tileBorder = LinenOutline,
    subtleDot = Color(0xFFDCD2C0),
)

private val DarkGamePalette = GamePalette(
    playerX = CoralXDark,
    playerXContainer = CoralXContainerDark,
    playerXWinTile = CoralXWinTileDark,
    playerO = TealODark,
    playerOContainer = TealOContainerDark,
    playerOWinTile = TealOWinTileDark,
    winAccent = GoldAccentDark,
    winAccentContainer = GoldContainerDark,
    boardTray = SlateTray,
    tileSurface = SlateTileDark,
    tileBorder = SlateOutline,
    subtleDot = Color(0xFF232E3A),
)

val LocalGamePalette = staticCompositionLocalOf { LightGamePalette }

private val DarkColorScheme = darkColorScheme(
    primary = CoralXDark,
    onPrimary = Color(0xFF240906),
    primaryContainer = CoralXContainerDark,
    onPrimaryContainer = Color(0xFFFFDAD4),
    secondary = TealODark,
    onSecondary = Color(0xFF042020),
    secondaryContainer = TealOContainerDark,
    onSecondaryContainer = Color(0xFFB7F1EF),
    tertiary = GoldAccentDark,
    onTertiary = Color(0xFF261A03),
    tertiaryContainer = GoldContainerDark,
    onTertiaryContainer = Color(0xFFFDE5A6),
    background = SlateBackground,
    onBackground = IvoryInk,
    surface = SlateSurface,
    onSurface = IvoryInk,
    surfaceVariant = SlateTrayLow,
    onSurfaceVariant = MistMuted,
    surfaceContainerLow = SlateTrayLow,
    surfaceContainer = SlateTray,
    surfaceContainerHigh = SlateTileDark,
    outline = SlateOutline,
    outlineVariant = Color(0xFF2D3A47),
)

private val LightColorScheme = lightColorScheme(
    primary = CoralXLight,
    onPrimary = Color.White,
    primaryContainer = CoralXContainerLight,
    onPrimaryContainer = Color(0xFF4B140C),
    secondary = TealOLight,
    onSecondary = Color.White,
    secondaryContainer = TealOContainerLight,
    onSecondaryContainer = Color(0xFF052D2C),
    tertiary = BrassAccentLight,
    onTertiary = Color.White,
    tertiaryContainer = BrassContainerLight,
    onTertiaryContainer = Color(0xFF412800),
    background = LinenBackground,
    onBackground = EspressoInk,
    surface = AlabasterSurface,
    onSurface = EspressoInk,
    surfaceVariant = WarmTrayLow,
    onSurfaceVariant = StoneMuted,
    surfaceContainerLow = WarmTrayLow,
    surfaceContainer = WarmTray,
    surfaceContainerHigh = CeramicTileLight,
    outline = LinenOutline,
    outlineVariant = Color(0xFFE3DACE),
)

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun TicTacToeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val gamePalette = if (darkTheme) DarkGamePalette else LightGamePalette

    CompositionLocalProvider(LocalGamePalette provides gamePalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
