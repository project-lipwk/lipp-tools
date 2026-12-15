package com.lipp.tools.ui
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lipp.tools.util.Booster
import com.lipp.tools.util.Prefs

@Composable
fun TweaksScreen() {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    var mouse by remember { mutableStateOf(prefs.mouseTweaks) }
    var sens by remember { mutableStateOf(prefs.sensitivityDef) }
    var gfx by remember { mutableStateOf(prefs.renderingGfx) }
    var touch by remember { mutableStateOf(prefs.touchManager) }
    var sf by remember { mutableStateOf(prefs.surfaceFlinger) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        TopHeader()
        TweakCard("Mouse Tweaks", "Terapkan konfigurasi sensitivitas dan responsivitas secara instan untuk mengoptimalkan kontrol player.", Icons.Default.Mouse, mouse) { mouse = it; prefs.mouseTweaks = it }
        TweakCard("Sensitivity Definition", "Mengoptimalkan parameter input-response secara sistemik tanpa memodifikasi resolusi statis atau nilai DPI native.", Icons.Default.DirectionsRun, sens) { sens = it; prefs.sensitivityDef = it }
        TweakCard("Rendering Graphics", "Mengoptimalkan rendering grafis via ANGLE dengan preset Grafik Mirip PC dan Grafik Mirip ROG (render ringan).", Icons.Default.FormatPaint, gfx) { gfx = it; prefs.renderingGfx = it }
        TweakCard("Touch Manager", "Fitur optimasi ADB (non-root) untuk menghilangkan delay sentuhan dan memaksimalkan respon layar.", Icons.Default.TouchApp, touch) { touch = it; prefs.touchManager = it }
        TweakCard("SurfaceFlinger Improvement", "Optimalkan SurfaceFlinger bagian menerima buffer, menyusun buffer, dan mengirimkan buffer ke layar.", Icons.Default.Layers, sf) { sf = it; prefs.surfaceFlinger = it }
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(16.dp)).background(LippCard).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(LippRed.copy(0.12f)),
                contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Cached, null, tint = LippRed, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Clean cache", color = LippRed, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text("Menghapus berkas dan folder sampah pada direktori data.", color = LippDim, fontSize = 11.sp, lineHeight = 15.sp)
            }
            Box(Modifier.clip(RoundedCornerShape(50)).background(LippRed)
                .clickable { Booster.killBackground(ctx) }.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text("CLEAR", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}
