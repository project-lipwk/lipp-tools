package com.novax.pro.ui

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import android.content.Context
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.rememberAsyncImagePainter
import com.novax.pro.util.Prefs

val LippBlue = Color(0xFF2196F3)
val LippBlueDark = Color(0xFF1565C0)
val LippBlueAccent = Color(0xFF64B5F6)
val LippRed = LippBlue
val LippDark = Color(0xFF0B0B0D)
val LippSurface = Color(0xFF15151A)
val LippCard = Color(0xFF1C1C22)
val LippGlass = Color(0x22FFFFFF)
val LippGlassBorder = Color(0x44FFFFFF)
val LippText = Color(0xFFEDEDED)
val LippDim = Color(0xFF8A8A92)

val LocalAccent = compositionLocalOf { LippBlue }

val accentPresets = listOf(
    Color(0xFF2196F3), // biru
    Color(0xFF9C27B0), // ungu
    Color(0xFF4CAF50), // hijau
    Color(0xFFFF9800), // oranye
    Color(0xFFE53935), // merah
    Color(0xFFE91E63), // pink
)

@Composable
fun LippTheme(content: @Composable () -> Unit) {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    var accent by remember { mutableStateOf(Color(prefs.uiAccentColor)) }
    var bgUri by remember { mutableStateOf(prefs.backgroundUri) }

    // Listener SharedPreferences → update state kalau accent/bgUri berubah
    DisposableEffect(Unit) {
        val sp = ctx.getSharedPreferences("lipp", Context.MODE_PRIVATE)
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            when (key) {
                "uiAccentColor" -> accent = Color(prefs.uiAccentColor)
                "backgroundUri" -> bgUri = prefs.backgroundUri
            }
        }
        sp.registerOnSharedPreferenceChangeListener(listener)
        onDispose { sp.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    val scheme = darkColorScheme(
        primary = accent,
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

    CompositionLocalProvider(LocalAccent provides accent) {
        MaterialTheme(colorScheme = scheme, typography = Typography()) {
            Box(Modifier.fillMaxSize()) {
                if (bgUri.isNotEmpty()) {
                    Image(
                        painter = rememberAsyncImagePainter(bgUri),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(Modifier.fillMaxSize().background(LippDark))
                }
                content()
            }
        }
    }
}
