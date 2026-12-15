package com.lipp.tools.ui
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
val LippRed = Color(0xFFE60012)
val LippDark = Color(0xFF0E0E10)
val LippSurface = Color(0xFF1A1A1E)
val LippText = Color(0xFFEDEDED)
private val DarkScheme = darkColorScheme(primary = LippRed, onPrimary = Color.White, background = LippDark, surface = LippSurface, onSurface = LippText, onBackground = LippText)
@Composable
fun LippTheme(content: @Composable () -> Unit) { MaterialTheme(colorScheme = DarkScheme, typography = Typography(), content = content) }
