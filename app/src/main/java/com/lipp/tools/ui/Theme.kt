package com.lipp.tools.ui
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
val LippRed = Color(0xFFFF1A1A)
val LippDark = Color(0xFF0B0B0D)
val LippSurface = Color(0xFF15151A)
val LippCard = Color(0xFF1C1C22)
val LippText = Color(0xFFEDEDED)
val LippDim = Color(0xFF8A8A92)
private val DarkScheme = darkColorScheme(
    primary = LippRed, onPrimary = Color.White,
    background = LippDark, surface = LippCard,
    onSurface = LippText, onBackground = LippText,
)
@Composable
fun LippTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DarkScheme, typography = Typography(), content = content)
}
