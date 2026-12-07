package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = AmberGold,
    onPrimary = DeepShale,
    primaryContainer = DeepAmber,
    onPrimaryContainer = AmberGlow,
    secondary = JadeEmerald,
    onSecondary = DeepShale,
    secondaryContainer = Color(0xFF1D4231),
    onSecondaryContainer = Color(0xFFB3ECD0),
    tertiary = FossilTeal,
    onTertiary = DeepShale,
    background = DeepShale,
    onBackground = InkLight,
    surface = SlateQuarry,
    onSurface = InkLight,
    surfaceVariant = LimestoneDark,
    onSurfaceVariant = MutedSage,
    surfaceContainerHigh = LimestoneElevated,
    outline = Color(0xFF3E4E46),
    error = Color(0xFFE57373),
    onError = DeepShale
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFFB57818),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE5B8),
    onPrimaryContainer = Color(0xFF3F2700),
    secondary = Color(0xFF2D7D59),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCFF2DF),
    onSecondaryContainer = Color(0xFF0A3823),
    tertiary = Color(0xFF2B7D7A),
    onTertiary = Color.White,
    background = ParchmentLight,
    onBackground = InkDark,
    surface = CardLight,
    onSurface = InkDark,
    surfaceVariant = LimestoneLight,
    onSurfaceVariant = MutedStone,
    surfaceContainerHigh = LimestoneLight,
    outline = Color(0xFFCBBFA9),
    error = Color(0xFFC62828),
    onError = Color.White
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun FossilQuestTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
