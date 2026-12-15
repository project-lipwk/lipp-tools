package com.lipp.tools.ui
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lipp.tools.service.OverlayService
import com.lipp.tools.util.Prefs

val crosshairColors = listOf(
    0xFFFF0000.toInt(), 0xFF00E000.toInt(), 0xFF0000FF.toInt(),
    0xFFFFFF00.toInt(), 0xFFFF00FF.toInt(), 0xFF00FFFF.toInt(), 0xFFFFFFFF.toInt()
)

@Composable
fun VisualScreen() {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    var fakeFps by remember { mutableStateOf(prefs.fakeFps) }
    var fpsSize by remember { mutableStateOf(prefs.fakeFpsSize.toFloat()) }
    var fpsStretch by remember { mutableStateOf(prefs.fakeFpsStretch) }
    var fpsTarget by remember { mutableStateOf(prefs.fakeFpsTarget) }
    var rogMon by remember { mutableStateOf(prefs.rogMonitor) }
    var chOn by remember { mutableStateOf(prefs.crosshairOn) }
    var chType by remember { mutableStateOf(prefs.crosshairType) }
    var chColor by remember { mutableStateOf(prefs.crosshairColor) }
    var chSize by remember { mutableStateOf(prefs.crosshairSize.toFloat()) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        TopHeader()
        Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(16.dp)).background(LippCard).padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(LippRed.copy(0.12f)),
                    contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Speed, null, tint = LippRed, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Fake emulator fps", color = LippRed, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("Menampilkan FPS emulator palsu.", color = LippDim, fontSize = 11.sp)
                }
                Switch(checked = fakeFps, onCheckedChange = { fakeFps = it; prefs.fakeFps = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = LippRed, checkedThumbColor = Color.White))
            }
            if (fakeFps) {
                RedSlider("Size: ${fpsSize.toInt()}", fpsSize, 1f..50f, { fpsSize = it; prefs.fakeFpsSize = it.toInt() }, "")
                RedSlider("Stretch: ${"%.1f".format(fpsStretch)}", fpsStretch, 0.1f..2f, { fpsStretch = it; prefs.fakeFpsStretch = it }, "")
                Text("Set fps count: ${fpsTarget}", color = LippText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(180, 240).forEach { target ->
                        val sel = fpsTarget == target
                        Box(Modifier.weight(1f).clip(RoundedCornerShape(20.dp))
                            .background(if (sel) LippRed else Color(0xFF0E0E12))
                            .clickable { fpsTarget = target; prefs.fakeFpsTarget = target }
                            .padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                            Text(target.toString(), color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(16.dp)).background(LippCard).padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(LippRed.copy(0.12f)),
                    contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.RemoveRedEye, null, tint = LippRed, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Rog Monitoring", color = LippRed, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("Menampilkan realtime monitoring handphone dengan nuansa ROG.", color = LippDim, fontSize = 11.sp)
                }
                Switch(checked = rogMon, onCheckedChange = {
                    rogMon = it; prefs.rogMonitor = it
                    OverlayService.toggle(ctx, true); OverlayService.refresh(ctx)
                }, colors = SwitchDefaults.colors(checkedTrackColor = LippRed, checkedThumbColor = Color.White))
            }
            if (rogMon) {
                Spacer(Modifier.height(10.dp))
                MonitorCheckRow("CPU Information", prefs.monCpu) { prefs.monCpu = it; OverlayService.refresh(ctx) }
                MonitorCheckRow("GPU Information", prefs.monGpu) { prefs.monGpu = it; OverlayService.refresh(ctx) }
                MonitorCheckRow("RAM Information", prefs.monRam) { prefs.monRam = it; OverlayService.refresh(ctx) }
                MonitorCheckRow("Battery Information", prefs.monBattery) { prefs.monBattery = it; OverlayService.refresh(ctx) }
                MonitorCheckRow("Termometer Information", prefs.monTemp) { prefs.monTemp = it; OverlayService.refresh(ctx) }
                MonitorCheckRow("FPS Information", prefs.monFps) { prefs.monFps = it; OverlayService.refresh(ctx) }
                MonitorCheckRow("Time Information", prefs.monTime) { prefs.monTime = it; OverlayService.refresh(ctx) }
            }
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(16.dp)).background(LippCard).padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(LippRed.copy(0.12f)),
                    contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.GpsFixed, null, tint = LippRed, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Crosshair Aim-Assist", color = LippRed, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("Menampilkan crosshair external untuk membantu bidikan lebih presisi.", color = LippDim, fontSize = 11.sp)
                }
                Switch(checked = chOn, onCheckedChange = {
                    chOn = it; prefs.crosshairOn = it
                    OverlayService.toggle(ctx, true); OverlayService.refresh(ctx)
                }, colors = SwitchDefaults.colors(checkedTrackColor = LippRed, checkedThumbColor = Color.White))
            }
            if (chOn) {
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Type Crosshair", color = LippText, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Box(Modifier.clip(RoundedCornerShape(50)).background(Color(0xFF232329)).padding(horizontal = 12.dp, vertical = 4.dp)) {
                        Text("Custom +", color = LippText, fontSize = 11.sp)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    (0..6).forEach { i ->
                        val sel = chType == i
                        Box(Modifier.size(38.dp).clip(RoundedCornerShape(50))
                            .background(if (sel) LippRed.copy(0.25f) else Color(0xFF0E0E12))
                            .border(1.dp, if (sel) LippRed else Color.Transparent, RoundedCornerShape(50))
                            .clickable { chType = i; prefs.crosshairType = i; OverlayService.refresh(ctx) },
                            contentAlignment = Alignment.Center) {
                            Text(crosshairGlyph(i), color = LippText, fontSize = 16.sp)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("Color Crosshair", color = LippText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    crosshairColors.forEach { c ->
                        Box(Modifier.size(34.dp).clip(RoundedCornerShape(8.dp)).background(Color(c))
                            .border(if (chColor == c) 2.dp else 0.dp, Color.White, RoundedCornerShape(8.dp))
                            .clickable { chColor = c; prefs.crosshairColor = c; OverlayService.refresh(ctx) })
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("Size: ${chSize.toInt()}%", color = LippText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Slider(value = chSize,
                    onValueChange = { chSize = it; prefs.crosshairSize = it.toInt(); OverlayService.refresh(ctx) },
                    valueRange = 10f..100f,
                    colors = SliderDefaults.colors(thumbColor = LippRed, activeTrackColor = LippRed, inactiveTrackColor = Color(0xFF2A2A31)))
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

fun crosshairGlyph(i: Int): String = when (i) {
    0 -> "⊕"; 1 -> "◱"; 2 -> "·"; 3 -> "⊙"; 4 -> "+"; 5 -> "⁙"; 6 -> "◎"; else -> "✛"
}

@Composable
fun MonitorCheckRow(label: String, initial: Boolean, onChange: (Boolean) -> Unit) {
    var checked by remember { mutableStateOf(initial) }
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = LippText, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        Box(Modifier.size(22.dp).clip(RoundedCornerShape(4.dp))
            .background(if (checked) LippRed else Color.Transparent)
            .border(2.dp, LippRed, RoundedCornerShape(4.dp))
            .clickable { checked = !checked; onChange(checked) }, contentAlignment = Alignment.Center) {
            if (checked) Text("✓", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Black)
        }
    }
}
