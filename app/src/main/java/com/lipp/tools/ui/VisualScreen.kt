package com.lipp.tools.ui

import android.widget.Toast
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lipp.tools.service.OverlayService
import com.lipp.tools.shizuku.AdbTweaks
import com.lipp.tools.shizuku.ShizukuManager
import com.lipp.tools.util.OverlayPerm
import com.lipp.tools.util.Prefs

val crosshairColors = listOf(
    0xFF00E000.toInt(), 0xFFFFFFFF.toInt(), 0xFFFF0000.toInt(),
    0xFFFF9800.toInt(), 0xFFFFEB3B.toInt(), 0xFF2196F3.toInt()
)

@Composable
fun VisualScreen() {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    var chOn by remember { mutableStateOf(prefs.crosshairOn) }
    var chType by remember { mutableStateOf(prefs.crosshairType) }
    var chColor by remember { mutableStateOf(prefs.crosshairColor) }
    var chSize by remember { mutableStateOf(prefs.crosshairSize.toFloat()) }
    var chAlpha by remember { mutableStateOf(prefs.crosshairAlpha.toFloat()) }
    var hz by remember { mutableStateOf(prefs.targetHz) }
    var hzEnabled by remember { mutableStateOf(false) }
    var rogMon by remember { mutableStateOf(prefs.rogMonitor) }
    var monCpu by remember { mutableStateOf(prefs.monCpu) }
    var monRam by remember { mutableStateOf(prefs.monRam) }
    var monBat by remember { mutableStateOf(prefs.monBattery) }
    var monTemp by remember { mutableStateOf(prefs.monTemp) }
    var monFps by remember { mutableStateOf(prefs.monFps) }
    var monTime by remember { mutableStateOf(prefs.monTime) }
    var monGpu by remember { mutableStateOf(prefs.monGpu) }

    fun requireShizuku(): Boolean {
        if (!ShizukuManager.isGranted()) {
            ShizukuManager.requestPermission()
            Toast.makeText(ctx, "Shizuku belum aktif — aktifkan dulu", Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }

    fun requireOverlay(): Boolean {
        if (!OverlayPerm.canDraw(ctx)) {
            Toast.makeText(ctx, "Izin latar belakang (Overlay) belum aktif — aktifkan dulu", Toast.LENGTH_LONG).show()
            OverlayPerm.request(ctx)
            return false
        }
        return true
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        TopHeader()

        // Crosshair Studio
        Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(16.dp)).background(LippCard).padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(LippRed.copy(0.12f)),
                    contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.GpsFixed, null, tint = LippRed, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Crosshair", color = LippText, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("Crosshair Studio", color = LippRed, fontSize = 11.sp)
                }
                Switch(checked = chOn, onCheckedChange = { enabled ->
                    if (enabled && !requireOverlay()) {
                        chOn = false; prefs.crosshairOn = false
                        return@Switch
                    }
                    chOn = enabled; prefs.crosshairOn = enabled
                    if (enabled) OverlayService.toggle(ctx, true)
                    OverlayService.refresh(ctx)
                    if (!enabled && !prefs.rogMonitor) OverlayService.toggle(ctx, false)
                }, colors = SwitchDefaults.colors(checkedTrackColor = LippRed, checkedThumbColor = Color.White))
            }
            if (chOn) {
                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        (0..4).forEach { i ->
                            val sel = chType == i
                            Box(Modifier.size(38.dp).clip(RoundedCornerShape(10.dp))
                                .background(if (sel) LippRed.copy(0.22f) else Color(0xFF0E0E12))
                                .border(1.dp, if (sel) LippRed else Color.Transparent, RoundedCornerShape(10.dp))
                                .clickable { chType = i; prefs.crosshairType = i; OverlayService.refresh(ctx) },
                                contentAlignment = Alignment.Center) {
                                Text(crosshairGlyph(i), color = LippText, fontSize = 16.sp)
                            }
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    // preview lebih pendek & proporsional
                    Box(Modifier.weight(1f).height(110.dp).clip(RoundedCornerShape(50))
                        .background(Color(0xFF0E0E12)).border(1.dp, Color.White.copy(0.08f), RoundedCornerShape(50)),
                        contentAlignment = Alignment.Center) {
                        CrosshairPreview(color = Color(chColor), size = chSize, alpha = chAlpha, type = chType)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Size", color = LippDim, fontSize = 10.sp)
                        Text("${"%.1f".format(chSize / 30f)}x", color = LippText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Slider(value = chSize, onValueChange = { chSize = it; prefs.crosshairSize = it.toInt(); OverlayService.refresh(ctx) },
                            valueRange = 10f..100f, modifier = Modifier.width(90.dp),
                            colors = SliderDefaults.colors(thumbColor = LippRed, activeTrackColor = LippRed, inactiveTrackColor = Color(0xFF2A2A31)))
                        Spacer(Modifier.height(12.dp))
                        Text("Alpha", color = LippDim, fontSize = 10.sp)
                        Text("${chAlpha.toInt()}%", color = LippText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Slider(value = chAlpha, onValueChange = { chAlpha = it; prefs.crosshairAlpha = it.toInt(); OverlayService.refresh(ctx) },
                            valueRange = 0f..100f, modifier = Modifier.width(90.dp),
                            colors = SliderDefaults.colors(thumbColor = LippRed, activeTrackColor = LippRed, inactiveTrackColor = Color(0xFF2A2A31)))
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    crosshairColors.forEach { c ->
                        Box(Modifier.weight(1f).height(34.dp).clip(RoundedCornerShape(8.dp)).background(Color(c))
                            .border(if (chColor == c) 2.dp else 0.dp, Color.White, RoundedCornerShape(8.dp))
                            .clickable { chColor = c; prefs.crosshairColor = c; OverlayService.refresh(ctx) })
                    }
                }
            }
        }

        // Refresh Rate Target
        Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(16.dp)).background(LippCard).padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Refresh Rate Target", color = LippRed, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Switch(checked = hzEnabled, onCheckedChange = { enabled ->
                    if (enabled && !requireShizuku()) { hzEnabled = false; return@Switch }
                    hzEnabled = enabled
                    if (enabled) AdbTweaks.setRefreshRate(hz) else AdbTweaks.revertRefreshRate()
                }, colors = SwitchDefaults.colors(checkedTrackColor = LippRed, checkedThumbColor = Color.White))
            }
            if (hzEnabled) {
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(60, 90, 120, 144).forEach { v ->
                        val sel = hz == v
                        Box(Modifier.weight(1f).clip(RoundedCornerShape(20.dp))
                            .background(if (sel) LippRed else Color(0xFF0E0E12))
                            .clickable {
                                if (!requireShizuku()) return@clickable
                                hz = v; prefs.targetHz = v
                                OverlayService.refresh(ctx)
                                AdbTweaks.setRefreshRate(v)
                            }
                            .padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                            Text("$v", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // ROG Monitoring
        Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(16.dp)).background(LippCard).padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(LippRed.copy(0.12f)),
                    contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.RemoveRedEye, null, tint = LippRed, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("ROG Monitoring", color = LippRed, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("Widget floating bisa digeser — CPU, RAM, temp, battery, Hz, waktu.", color = LippDim, fontSize = 11.sp)
                }
                Switch(checked = rogMon, onCheckedChange = { enabled ->
                    if (enabled && !requireOverlay()) {
                        rogMon = false; prefs.rogMonitor = false
                        return@Switch
                    }
                    rogMon = enabled; prefs.rogMonitor = enabled
                    if (enabled) OverlayService.toggle(ctx, true)
                    OverlayService.refresh(ctx)
                    if (!enabled && !prefs.crosshairOn) OverlayService.toggle(ctx, false)
                }, colors = SwitchDefaults.colors(checkedTrackColor = LippRed, checkedThumbColor = Color.White))
            }
            if (rogMon) {
                Spacer(Modifier.height(10.dp))
                MonitorCheckRow("CPU", monCpu) { monCpu = it; prefs.monCpu = it; OverlayService.refresh(ctx) }
                MonitorCheckRow("GPU", monGpu) { monGpu = it; prefs.monGpu = it; OverlayService.refresh(ctx) }
                MonitorCheckRow("RAM", monRam) { monRam = it; prefs.monRam = it; OverlayService.refresh(ctx) }
                MonitorCheckRow("Battery", monBat) { monBat = it; prefs.monBattery = it; OverlayService.refresh(ctx) }
                MonitorCheckRow("Temperature", monTemp) { monTemp = it; prefs.monTemp = it; OverlayService.refresh(ctx) }
                MonitorCheckRow("FPS", monFps) { monFps = it; prefs.monFps = it; OverlayService.refresh(ctx) }
                MonitorCheckRow("Time", monTime) { monTime = it; prefs.monTime = it; OverlayService.refresh(ctx) }
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
fun CrosshairPreview(color: Color, size: Float, alpha: Float, type: Int) {
    val radius = 8f + (size / 100f) * 14f
    Canvas(Modifier.size(100.dp)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val a = (alpha / 100f).coerceIn(0f, 1f)
        val stroke = 1.8f
        val arm = radius * 0.45f
        val gap = radius * 0.22f
        when (type) {
            0 -> {
                drawCircle(color.copy(alpha = a), radius * 0.55f, Offset(cx, cy), style = Stroke(stroke))
                drawLine(color.copy(alpha = a), Offset(cx, cy - gap - arm), Offset(cx, cy - gap), stroke)
                drawLine(color.copy(alpha = a), Offset(cx, cy + gap), Offset(cx, cy + gap + arm), stroke)
                drawLine(color.copy(alpha = a), Offset(cx - gap - arm, cy), Offset(cx - gap, cy), stroke)
                drawLine(color.copy(alpha = a), Offset(cx + gap, cy), Offset(cx + gap + arm, cy), stroke)
            }
            1 -> {
                val b = radius * 0.55f
                drawLine(color.copy(alpha = a), Offset(cx - b, cy - b), Offset(cx - b * 0.45f, cy - b), stroke)
                drawLine(color.copy(alpha = a), Offset(cx - b, cy - b), Offset(cx - b, cy - b * 0.45f), stroke)
                drawLine(color.copy(alpha = a), Offset(cx + b, cy - b), Offset(cx + b * 0.45f, cy - b), stroke)
                drawLine(color.copy(alpha = a), Offset(cx + b, cy - b), Offset(cx + b, cy - b * 0.45f), stroke)
                drawLine(color.copy(alpha = a), Offset(cx - b, cy + b), Offset(cx - b * 0.45f, cy + b), stroke)
                drawLine(color.copy(alpha = a), Offset(cx - b, cy + b), Offset(cx - b, cy + b * 0.45f), stroke)
                drawLine(color.copy(alpha = a), Offset(cx + b, cy + b), Offset(cx + b * 0.45f, cy + b), stroke)
                drawLine(color.copy(alpha = a), Offset(cx + b, cy + b), Offset(cx + b, cy + b * 0.45f), stroke)
                drawCircle(color.copy(alpha = a), 1.8f, Offset(cx, cy))
            }
            2 -> drawCircle(color.copy(alpha = a), 2f, Offset(cx, cy))
            3 -> {
                drawCircle(color.copy(alpha = a), radius * 0.5f, Offset(cx, cy), style = Stroke(stroke))
                drawCircle(color.copy(alpha = a), 1.8f, Offset(cx, cy))
            }
            4 -> {
                drawLine(color.copy(alpha = a), Offset(cx, cy - gap - arm), Offset(cx, cy - gap), stroke)
                drawLine(color.copy(alpha = a), Offset(cx, cy + gap), Offset(cx, cy + gap + arm), stroke)
                drawLine(color.copy(alpha = a), Offset(cx - gap - arm, cy), Offset(cx - gap, cy), stroke)
                drawLine(color.copy(alpha = a), Offset(cx + gap, cy), Offset(cx + gap + arm, cy), stroke)
            }
        }
    }
}

fun crosshairGlyph(i: Int): String = when (i) { 0 -> "⊕"; 1 -> "◱"; 2 -> "·"; 3 -> "⊙"; 4 -> "+"; else -> "✛" }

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
