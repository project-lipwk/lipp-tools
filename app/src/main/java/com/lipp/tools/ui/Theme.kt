package com.lipp.tools.ui

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val LippBlue = Color(0xFF2196F3)
val LippBlueDark = Color(0xFF1565C0)
val LippBlueAccent = Color(0xFF64B5F6)
// alias biar file lain yang masih pakai LippRed ikut biru
val LippRed = LippBlue
val LippDark = Color(0xFF0B0B0D)
val LippSurface = Color(0xFF15151A)
val LippCard = Color(0xFF1C1C22)
val LippGlass = Color(0x22FFFFFF)
val LippGlassBorder = Color(0x44FFFFFF)
val LippText = Color(0xFFEDEDED)
val LippDim = Color(0xFF8A8A92)

private val DarkScheme = darkColorScheme(
    primary = LippBlue,
    onPrimary = Color.White,
    primaryContainer = LippBlueDark,
    onPrimaryContainer = Color.White,
    background = LippDark,
    surface = LippCard,
    onSurface = LippText,
    onBackground = LippText,
    surfaceVariant = Color(0xFF1F1F26),
    onSurfaceVariant = LippDim,
)

@Composable
fun LippTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DarkScheme, typography = Typography(), content = content)
}
