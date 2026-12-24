package com.lipp.tools.ui

import android.widget.Toast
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
import com.lipp.tools.service.OverlayService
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
    var chMove by remember { mutableStateOf(prefs.chMoveMode) }
    var fakeFps by remember { mutableStateOf(prefs.fakeFps) }
    var fpsTarget by remember { mutableStateOf(prefs.fakeFpsTarget) }
    var rogMon by remember { mutableStateOf(prefs.rogMonitor) }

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

        // 1. Fake emulator fps
        TweakCard(
            "Fake emulator fps",
            "Menampilkan FPS emulator palsu.",
            Icons.Default.Speed, fakeFps
        ) { enabled ->
            if (enabled && !requireOverlay()) { fakeFps = false; prefs.fakeFps = false; return@TweakCard }
            fakeFps = enabled; prefs.fakeFps = enabled
            if (enabled) OverlayService.toggle(ctx, true)
            OverlayService.refresh(ctx)
            if (!enabled && !prefs.crosshairOn && !prefs.rogMonitor) OverlayService.toggle(ctx, false)
        }
        if (fakeFps) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(180, 240).forEach { v ->
                    val sel = fpsTarget == v
                    Box(Modifier.weight(1f).height(40.dp).clip(RoundedCornerShape(20.dp))
                        .background(if (sel) LippBlue else Color(0xFF0E0E12))
                        .clickable { fpsTarget = v; prefs.fakeFpsTarget = v; OverlayService.refresh(ctx) },
                        contentAlignment = Alignment.Center) {
                        Text("$v FPS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        // 2. ROG Monitoring
        TweakCard(
            "Rog Monitoring",
            "Menampilkan realtime monitoring handphone dengan nuansa ROG.",
            Icons.Default.RemoveRedEye, rogMon
        ) { enabled ->
            if (enabled && !requireOverlay()) { rogMon = false; prefs.rogMonitor = false; return@TweakCard }
            rogMon = enabled; prefs.rogMonitor = enabled
            if (enabled) OverlayService.toggle(ctx, true)
            OverlayService.refresh(ctx)
            if (!enabled && !prefs.crosshairOn && !prefs.fakeFps) OverlayService.toggle(ctx, false)
        }

        // 3. Crosshair Aim-Assist — tanpa preview bulat, tanpa tulisan "Crosshair Studio"
        TweakCard(
            "Crosshair Aim-Assist",
            "Menampilkan crosshair external untuk membantu bidikan lebih presisi.",
            Icons.Default.GpsFixed, chOn
        ) { enabled ->
            if (enabled && !requireOverlay()) { chOn = false; prefs.crosshairOn = false; return@TweakCard }
            chOn = enabled; prefs.crosshairOn = enabled
            if (enabled) OverlayService.toggle(ctx, true)
            OverlayService.refresh(ctx)
            if (!enabled && !prefs.rogMonitor && !prefs.fakeFps) OverlayService.toggle(ctx, false)
        }

        if (chOn) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp)
                .glassCard().padding(14.dp)) {
                Text("Type Crosshair", color = LippText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    (0..4).forEach { i ->
                        val sel = chType == i
                        Box(Modifier.size(38.dp).clip(RoundedCornerShape(50))
                            .background(if (sel) LippBlue.copy(0.3f) else Color(0xFF0E0E12))
                            .border(1.dp, if (sel) LippBlue else Color.Transparent, RoundedCornerShape(50))
                            .clickable { chType = i; prefs.crosshairType = i; OverlayService.refresh(ctx) },
                            contentAlignment = Alignment.Center) {
                            Text(crosshairGlyph(i), color = LippText, fontSize = 16.sp)
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Text("Color Crosshair", color = LippText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    crosshairColors.forEach { c ->
                        Box(Modifier.size(34.dp).clip(RoundedCornerShape(8.dp)).background(Color(c))
                            .border(if (chColor == c) 2.dp else 0.dp, Color.White, RoundedCornerShape(8.dp))
                            .clickable { chColor = c; prefs.crosshairColor = c; OverlayService.refresh(ctx) })
                    }
                }

                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Size: ${"%.1f".format(chSize / 30f)}x", color = LippText,
                            fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Slider(value = chSize, onValueChange = {
                            chSize = it; prefs.crosshairSize = it.toInt(); OverlayService.refresh(ctx)
                        }, valueRange = 10f..100f,
                            colors = SliderDefaults.colors(thumbColor = LippBlue,
                                activeTrackColor = LippBlue, inactiveTrackColor = Color(0xFF2A2A31)))
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(Modifier.clip(RoundedCornerShape(50))
                        .background(if (chMove) LippBlue else Color(0xFF232329))
                        .border(1.dp, if (chMove) LippBlue else Color(0x44FFFFFF), RoundedCornerShape(50))
                        .clickable {
                            chMove = !chMove
                            prefs.chMoveMode = chMove
                            OverlayService.refresh(ctx)
                            Toast.makeText(ctx,
                                if (chMove) "Mode pindah aktif — geser crosshair di layar"
                                else "Posisi crosshair tersimpan", Toast.LENGTH_SHORT).show()
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp)) {
                        Text(
                            if (chMove) "Selesai" else "Pindah",
                            color = if (chMove) Color.White else LippText,
                            fontSize = 11.sp, fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                Text("Alpha: ${chAlpha.toInt()}%", color = LippText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Slider(value = chAlpha, onValueChange = {
                    chAlpha = it; prefs.crosshairAlpha = it.toInt(); OverlayService.refresh(ctx)
                }, valueRange = 0f..100f,
                    colors = SliderDefaults.colors(thumbColor = LippBlue,
                        activeTrackColor = LippBlue, inactiveTrackColor = Color(0xFF2A2A31)))
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

fun crosshairGlyph(i: Int): String = when (i) { 0 -> "⊕"; 1 -> "◱"; 2 -> "·"; 3 -> "⊙"; 4 -> "+"; else -> "✛" }
