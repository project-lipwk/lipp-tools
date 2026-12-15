package com.lipp.tools.ui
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
    MenuItem("Game Mode", "DND · Network · Boost", Icons.Default.SportsEsports, "game"),
    MenuItem("Performance", "FPS · CPU · Temp", Icons.Default.Speed, "perf"),
    MenuItem("Network", "Ping · DNS · Stats", Icons.Default.Wifi, "net"),
)
@Composable
fun HomeScreen(nav: NavController, activity: android.app.Activity) {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    var overlayOn by remember { mutableStateOf(prefs.overlayOn) }
    var gameMode by remember { mutableStateOf(prefs.gameMode) }
    Column(Modifier.fillMaxSize().background(LippDark).padding(16.dp)) {
        Spacer(Modifier.height(24.dp))
        Text("LIPP TOOLS", color = LippRed, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
        Text("Control Center", color = LippText, fontSize = 26.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(20.dp))
        Row(Modifier.fillMaxWidth().background(LippSurface, RoundedCornerShape(12.dp)).padding(14.dp)) {
            StatusCell("MODE", if (gameMode) "GAME" else "NORMAL", Modifier.weight(1f))
            StatusCell("OVERLAY", if (overlayOn) "ON" else "OFF", Modifier.weight(1f))
            StatusCell("BOOST", "READY", Modifier.weight(1f))
        }
        Spacer(Modifier.height(20.dp))
        Text("TOOLS", color = LippText.copy(0.5f), fontSize = 12.sp, letterSpacing = 2.sp)
        Spacer(Modifier.height(10.dp))
        menuItems.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { item -> CardTile(item, Modifier.weight(1f)) { nav.navigate(item.route) } }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
        }
        Spacer(Modifier.weight(1f))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickBtn("Overlay", Icons.Default.Layers, Modifier.weight(1f)) {
                overlayOn = !overlayOn; prefs.overlayOn = overlayOn; OverlayService.toggle(ctx, overlayOn)
            }
            QuickBtn("Boost RAM", Icons.Default.RocketLaunch, Modifier.weight(1f)) { Booster.killBackground(ctx) }
        }
        Spacer(Modifier.height(12.dp))
        QuickBtn("Accessibility", Icons.Default.Settings, Modifier.fillMaxWidth()) {
            ctx.startActivity(android.content.Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
    }
}
@Composable
fun StatusCell(label: String, value: String, mod: Modifier) {
    Column(mod, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = LippText.copy(0.45f), fontSize = 10.sp, letterSpacing = 1.sp)
        Text(value, color = LippRed, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}
@Composable
fun CardTile(item: MenuItem, mod: Modifier, onClick: () -> Unit) {
    Column(mod.height(130.dp).background(LippSurface, RoundedCornerShape(14.dp)).border(1.dp, Color.White.copy(0.05f), RoundedCornerShape(14.dp)).clickable(onClick = onClick).padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
        Icon(item.icon, null, tint = LippRed, modifier = Modifier.size(32.dp))
        Column {
            Text(item.title, color = LippText, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Text(item.sub, color = LippText.copy(0.45f), fontSize = 11.sp)
        }
    }
}
@Composable
fun QuickBtn(label: String, icon: ImageVector, mod: Modifier, onClick: () -> Unit) {
    Row(mod.background(LippSurface, RoundedCornerShape(10.dp)).clickable(onClick = onClick).padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        Icon(icon, null, tint = LippRed, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(label, color = LippText, fontSize = 13.sp)
    }
}
