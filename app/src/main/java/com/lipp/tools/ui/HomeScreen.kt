package com.lipp.tools.ui

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.lipp.tools.service.OverlayService
import com.lipp.tools.util.Booster
import com.lipp.tools.util.Prefs

data class MenuItem(val title: String, val sub: String, val icon: ImageVector, val route: String)

val menuItems = listOf(
    MenuItem("Game Mode", "Auto DND · Boost", Icons.Default.SportsEsports, "game"),
    MenuItem("Performance", "FPS · CPU · Temp", Icons.Default.Speed, "perf"),
    MenuItem("Network", "Ping · DNS", Icons.Default.Wifi, "net"),
    MenuItem("Crosshair", "Style · Color", Icons.Default.GpsFixed, "cross"),
    MenuItem("Game Library", "FreeFire · FF Max", Icons.Default.SportsMma, "games"),
)

@Composable
fun HomeScreen(nav: NavController) {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    var overlayOn by remember { mutableStateOf(prefs.overlayOn) }
    var gameMode by remember { mutableStateOf(prefs.gameMode) }
    var crossOn by remember { mutableStateOf(prefs.crosshairOn) }

    Column(Modifier.fillMaxSize().background(
        Brush.verticalGradient(listOf(Color(0xFF12060A), LippDark, LippDark))
    )) {
        // header
        Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp).padding(top = 28.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("LIPP TOOLS", color = LippRed, fontSize = 12.sp,
                        fontWeight = FontWeight.Bold, letterSpacing = 5.sp)
                    Text("Control Center", color = LippText, fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold)
                }
                Box(
                    Modifier.clip(RoundedCornerShape(50)).background(LippRed.copy(0.15f))
                        .border(1.dp, LippRed.copy(0.6f), RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(7.dp).clip(RoundedCornerShape(50)).background(LippRed))
                        Spacer(Modifier.width(6.dp))
                        Text(if (gameMode) "GAME" else "IDLE", color = LippRed,
                            fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(Modifier.height(22.dp))

        Column(Modifier.weight(1f).padding(horizontal = 16.dp)) {
            // hero stats
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HeroCard("OVERLAY", if (overlayOn) "ON" else "OFF", Modifier.weight(1f)) {
                    overlayOn = !overlayOn; prefs.overlayOn = overlayOn
                    OverlayService.toggle(ctx, overlayOn)
                }
                HeroCard("CROSSHAIR", if (crossOn) "ON" else "OFF", Modifier.weight(1f)) {
                    crossOn = !crossOn; prefs.crosshairOn = crossOn
                    if (crossOn) OverlayService.toggle(ctx, true)
                }
                HeroCard("BOOST", "RAM", Modifier.weight(1f)) { Booster.killBackground(ctx) }
            }

            Spacer(Modifier.height(22.dp))
            Text("T O O L S", color = LippText.copy(0.4f), fontSize = 11.sp, letterSpacing = 3.sp)
            Spacer(Modifier.height(10.dp))

            menuItems.chunked(2).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { item ->
                        CardTile(item, Modifier.weight(1f)) { nav.navigate(item.route) }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
            }

            Spacer(Modifier.weight(1f))

            // bottom quick actions
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BottomPill("Overlay", Icons.Default.Layers, Modifier.weight(1f)) {
                    overlayOn = !overlayOn; prefs.overlayOn = overlayOn
                    OverlayService.toggle(ctx, overlayOn)
                }
                BottomPill("Boost", Icons.Default.RocketLaunch, Modifier.weight(1f)) {
                    Booster.killBackground(ctx)
                }
                BottomPill("A11y", Icons.Default.Accessibility, Modifier.weight(1f)) {
                    ctx.startActivity(Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS))
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun HeroCard(label: String, value: String, mod: Modifier, onClick: () -> Unit) {
    Column(
        mod.clip(RoundedCornerShape(16.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF221016), LippSurface)))
            .border(1.dp, Color.White.copy(0.06f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick).padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, color = LippText.copy(0.45f), fontSize = 9.sp, letterSpacing = 1.5.sp)
        Spacer(Modifier.height(4.dp))
        Text(value, color = LippRed, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
fun CardTile(item: MenuItem, mod: Modifier, onClick: () -> Unit) {
    Column(
        mod.height(118.dp).clip(RoundedCornerShape(18.dp))
            .background(LippSurface)
            .border(1.dp, Color.White.copy(0.05f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick).padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            Modifier.size(40.dp).clip(RoundedCornerShape(12.dp))
                .background(LippRed.copy(0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(item.icon, null, tint = LippRed, modifier = Modifier.size(22.dp))
        }
        Column {
            Text(item.title, color = LippText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(item.sub, color = LippText.copy(0.4f), fontSize = 10.sp)
        }
    }
}

@Composable
fun BottomPill(label: String, icon: ImageVector, mod: Modifier, onClick: () -> Unit) {
    Column(
        mod.clip(RoundedCornerShape(14.dp)).background(LippSurface)
            .clickable(onClick = onClick).padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, null, tint = LippRed, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(4.dp))
        Text(label, color = LippText.copy(0.8f), fontSize = 11.sp)
    }
}
