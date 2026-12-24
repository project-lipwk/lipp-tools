package com.lipp.tools.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lipp.tools.service.OverlayService
import com.lipp.tools.util.OverlayPerm
import com.lipp.tools.util.Prefs
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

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
    var chPosX by remember { mutableStateOf(prefs.chPosX) }
    var chPosY by remember { mutableStateOf(prefs.chPosY) }
    var rogMon by remember { mutableStateOf(prefs.rogMonitor) }

    fun requireOverlay(): Boolean {
        if (!OverlayPerm.canDraw(ctx)) {
            Toast.makeText(ctx, "Izin latar belakang (Overlay) belum aktif — aktifkan dulu", Toast.LENGTH_LONG).show()
            OverlayPerm.request(ctx)
            return false
        }
        return true
    }

    fun moveBy(dx: Int, dy: Int) {
        chPosX += dx
        chPosY += dy
        prefs.chPosX = chPosX
        prefs.chPosY = chPosY
        prefs.chPosSet = true
        OverlayService.refresh(ctx)
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        TopHeader()

        TweakCard(
            "Rog Monitoring",
            "Menampilkan realtime monitoring handphone dengan nuansa ROG.",
            Icons.Default.RemoveRedEye, rogMon
        ) { enabled ->
            if (enabled && !requireOverlay()) { rogMon = false; prefs.rogMonitor = false; return@TweakCard }
            rogMon = enabled; prefs.rogMonitor = enabled
            if (enabled) OverlayService.toggle(ctx, true)
            OverlayService.refresh(ctx)
            if (!enabled && !prefs.crosshairOn) OverlayService.toggle(ctx, false)
        }

        TweakCard(
            "Crosshair Aim-Assist",
            "Menampilkan crosshair external untuk membantu bidikan lebih presisi.",
            Icons.Default.GpsFixed, chOn
        ) { enabled ->
            if (enabled && !requireOverlay()) { chOn = false; prefs.crosshairOn = false; return@TweakCard }
            chOn = enabled; prefs.crosshairOn = enabled
            if (enabled) OverlayService.toggle(ctx, true)
            OverlayService.refresh(ctx)
            if (!enabled && !prefs.rogMonitor) OverlayService.toggle(ctx, false)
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
                Text("Size: ${"%.1f".format(chSize / 30f)}x", color = LippText,
                    fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Slider(value = chSize, onValueChange = {
                    chSize = it; prefs.crosshairSize = it.toInt(); OverlayService.refresh(ctx)
                }, valueRange = 10f..100f,
                    colors = SliderDefaults.colors(thumbColor = LippBlue,
                        activeTrackColor = LippBlue, inactiveTrackColor = Color(0xFF2A2A31)))

                Spacer(Modifier.height(10.dp))
                Text("Alpha: ${chAlpha.toInt()}%", color = LippText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Slider(value = chAlpha, onValueChange = {
                    chAlpha = it; prefs.crosshairAlpha = it.toInt(); OverlayService.refresh(ctx)
                }, valueRange = 0f..100f,
                    colors = SliderDefaults.colors(thumbColor = LippBlue,
                        activeTrackColor = LippBlue, inactiveTrackColor = Color(0xFF2A2A31)))

                Spacer(Modifier.height(14.dp))

                // 4 tombol panah — tap 5px, tahan untuk repeat
                Text("Pindah Crosshair", color = LippText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Row(horizontalArrangement = Arrangement.Center) {
                        ArrowButton(Icons.Default.KeyboardArrowUp) { moveBy(0, -5) }
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ArrowButton(Icons.Default.KeyboardArrowLeft) { moveBy(-5, 0) }
                        Column(horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(100.dp)) {
                            Text("X: $chPosX", color = LippDim, fontSize = 10.sp)
                            Text("Y: $chPosY", color = LippDim, fontSize = 10.sp)
                        }
                        ArrowButton(Icons.Default.KeyboardArrowRight) { moveBy(5, 0) }
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.Center) {
                        ArrowButton(Icons.Default.KeyboardArrowDown) { moveBy(0, 5) }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Tap panah → geser 5px · Tahan panah → repeat otomatis · Atau ubah X/Y manual",
                    color = LippDim, fontSize = 10.sp, lineHeight = 14.sp
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        Modifier.weight(1f).height(38.dp).clip(RoundedCornerShape(50))
                            .background(Color(0xFF232329))
                            .border(1.dp, LippBlue.copy(0.4f), RoundedCornerShape(50))
                            .clickable {
                                chPosX = 0; chPosY = 0
                                prefs.chPosX = 0; prefs.chPosY = 0
                                prefs.chPosSet = false
                                OverlayService.refresh(ctx)
                                Toast.makeText(ctx, "Crosshair ke tengah", Toast.LENGTH_SHORT).show()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Reset ke Tengah", color = LippBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun ArrowButton(icon: ImageVector, onClick: () -> Unit) {
    var pressed by remember { mutableStateOf(false) }
    Box(
        Modifier.size(48.dp).clip(RoundedCornerShape(12.dp))
            .background(if (pressed) LippBlue.copy(0.5f) else LippBlue.copy(0.2f))
            .border(1.dp, LippBlue.copy(0.5f), RoundedCornerShape(12.dp))
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        onClick() // tap sekali langsung jalan
                        val job = try {
                            // tunggu sampai long-press (~300ms), lalu repeat
                            val repeatJob = coroutineContext.let { null }
                            kotlinx.coroutines.CoroutineScope(coroutineContext).launch {
                                delay(300)
                                while (isActive && pressed) {
                                    onClick()
                                    delay(50)
                                }
                            }
                            repeatJob
                        } catch (_: Exception) { null }
                        tryAwaitRelease()
                        pressed = false
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, null, tint = LippBlue, modifier = Modifier.size(26.dp))
    }
}

fun crosshairGlyph(i: Int): String = when (i) { 0 -> "⊕"; 1 -> "◱"; 2 -> "·"; 3 -> "⊙"; 4 -> "+"; else -> "✛" }
