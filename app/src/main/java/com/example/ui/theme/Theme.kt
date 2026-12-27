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
data class LedgerSemanticColors(
    val given: Color,
    val givenContainer: Color,
    val returned: Color,
    val returnedContainer: Color,
    val settled: Color,
    val settledContainer: Color,
    val overdue: Color,
    val overdueContainer: Color,
    val payable: Color,
    val payableContainer: Color,
    val goldAccent: Color,
    val goldContainer: Color
)

private val LightSemanticColors = LedgerSemanticColors(
    given = EmeraldPrimary,
    givenContainer = EmeraldContainer,
    returned = TealTertiary,
    returnedContainer = TealContainer,
    settled = SettledGreen,
    settledContainer = SettledGreenContainer,
    overdue = OverdueRed,
    overdueContainer = OverdueRedContainer,
    payable = PayableTerracotta,
    payableContainer = PayableTerracottaContainer,
    goldAccent = AmberSecondary,
    goldContainer = AmberContainer
)

private val DarkSemanticColors = LedgerSemanticColors(
    given = DarkEmeraldPrimary,
    givenContainer = DarkEmeraldContainer,
    returned = DarkTealTertiary,
    returnedContainer = DarkTealContainer,
    settled = DarkEmeraldPrimary,
    settledContainer = DarkEmeraldContainer,
    overdue = DarkOverdueRed,
    overdueContainer = DarkOverdueRedContainer,
    payable = DarkPayableTerracotta,
    payableContainer = DarkPayableTerracottaContainer,
    goldAccent = DarkAmberSecondary,
    goldContainer = DarkAmberContainer
)

val LocalLedgerColors = staticCompositionLocalOf { LightSemanticColors }

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = OnEmeraldContainer,
    secondary = AmberSecondary,
    onSecondary = Color.White,
    secondaryContainer = AmberContainer,
    onSecondaryContainer = OnAmberContainer,
    tertiary = TealTertiary,
    onTertiary = Color.White,
    tertiaryContainer = TealContainer,
    onTertiaryContainer = OnTealContainer,
    background = PaperBackground,
    onBackground = InkOnSurface,
    surface = PaperSurface,
    onSurface = InkOnSurface,
    surfaceVariant = PaperSurfaceVariant,
    onSurfaceVariant = InkOnSurfaceVariant,
    surfaceContainerLowest = PaperSurface,
    surfaceContainerLow = PaperBackground,
    surfaceContainer = PaperSurfaceContainer,
    surfaceContainerHigh = PaperSurfaceContainerHigh,
    surfaceContainerHighest = PaperSurfaceVariant,
    outline = OutlineSubtle,
    outlineVariant = OutlineSoft,
    error = OverdueRed,
    onError = Color.White,
    errorContainer = OverdueRedContainer,
    onErrorContainer = OnOverdueRedContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkEmeraldPrimary,
    onPrimary = DarkOnEmeraldPrimary,
    primaryContainer = DarkEmeraldContainer,
    onPrimaryContainer = DarkOnEmeraldContainer,
    secondary = DarkAmberSecondary,
    onSecondary = DarkOnAmberSecondary,
    secondaryContainer = DarkAmberContainer,
    onSecondaryContainer = DarkOnAmberContainer,
    tertiary = DarkTealTertiary,
    onTertiary = DarkTealContainer,
    tertiaryContainer = DarkTealContainer,
    onTertiaryContainer = DarkOnTealContainer,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceContainerHigh,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkOutlineVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = DarkOverdueRed,
    onError = Color(0xFF490B0B),
    errorContainer = DarkOverdueRedContainer,
    onErrorContainer = Color(0xFFFFDADA)
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun HaolatTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

    CompositionLocalProvider(LocalLedgerColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content
        )
    }
}

object LedgerTheme {
    val colors: LedgerSemanticColors
        @Composable
        get() = LocalLedgerColors.current
}
