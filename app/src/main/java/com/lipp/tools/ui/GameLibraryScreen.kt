package com.lipp.tools.ui

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

data class GameEntry(val name: String, val pkg: String, val desc: String, val gradient: List<Color>)

val games = listOf(
    GameEntry("Free Fire", "com.dts.freefireth", "Battle Royale · 50 players", listOf(Color(0xFFFF5722), Color(0xFF8B0000))),
    GameEntry("Free Fire MAX", "com.dts.freefiremax", "High-res · Ultra graphics", listOf(Color(0xFFFF9800), Color(0xFFB71C1C))),
)

@Composable
fun GameLibraryScreen(nav: NavController) {
    val ctx = LocalContext.current
    val pm = remember { ctx.packageManager }

    Column(Modifier.fillMaxSize().background(LippDark).verticalScroll(rememberScrollState()).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { nav.popBackStack() }) {
                Icon(Icons.Default.ArrowBack, null, tint = LippText)
            }
            Column {
                Text("GAME LIBRARY", color = LippRed, fontSize = 12.sp, letterSpacing = 3.sp)
                Text("Quick Launch", color = LippText, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(20.dp))

        games.forEach { game ->
            val installed = isInstalled(pm, game.pkg)
            GameCard(game, installed) {
                if (installed) {
                    val intent = pm.getLaunchIntentForPackage(game.pkg)
                    if (intent != null) {
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        ctx.startActivity(intent)
                    }
                } else {
                    try {
                        ctx.startActivity(Intent(Intent.ACTION_VIEW,
                            android.net.Uri.parse("market://details?id=${game.pkg}")).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        })
                    } catch (_: Exception) {
                        ctx.startActivity(Intent(Intent.ACTION_VIEW,
                            android.net.Uri.parse("https://play.google.com/store/apps/details?id=${game.pkg}")).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        })
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
        }

        Spacer(Modifier.height(10.dp))
        Text("Tip: aktifkan Overlay + Crosshair dulu sebelum launch game. Kalau game di-detect overlay, disable crosshair — FF punya anti-cheat yang rewel dengan overlay agresif.",
            color = LippText.copy(0.4f), fontSize = 11.sp, lineHeight = 16.sp)
    }
}

fun isInstalled(pm: PackageManager, pkg: String): Boolean = try {
    @Suppress("DEPRECATION")
    pm.getPackageInfo(pkg, 0); true
} catch (_: Exception) { false }

@Composable
fun GameCard(game: GameEntry, installed: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(18.dp))
            .background(Brush.horizontalGradient(game.gradient))
            .clickable(onClick = onClick).padding(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(56.dp).clip(RoundedCornerShape(14.dp))
                .background(Color.Black.copy(0.25f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.SportsEsports, null, tint = Color.White, modifier = Modifier.size(32.dp))
        }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(game.name, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            Text(game.desc, color = Color.White.copy(0.8f), fontSize = 11.sp)
            Spacer(Modifier.height(6.dp))
            Box(
                Modifier.clip(RoundedCornerShape(50))
                    .background(if (installed) Color(0xFF00C853) else Color.Black.copy(0.3f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(if (installed) "INSTALLED · TAP TO PLAY" else "NOT INSTALLED · PLAY STORE",
                    color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }
        Icon(Icons.Default.PlayArrow, null, tint = Color.White, modifier = Modifier.size(30.dp))
    }
}
