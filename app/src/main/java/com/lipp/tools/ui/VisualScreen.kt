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
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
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
            rogMon
        ) { enabled ->
            if (enabled && !requireOverlay()) { rogMon = false; prefs.rogMonitor = false; return@TweakCard }
            rogMon = enabled; prefs.rogMonitor = enabled
            if (enabled) OverlayService.toggle(ctx, true)
            OverlayService.refresh(ctx)
            if (!enabled && !prefs.crosshairOn) OverlayService.toggle(ctx, false)
        }

        TweakCard(
            "Crosshair Aim-Assist",
            chOn
        ) { enabled ->
            if (enabled && !requireOverlay()) { chOn = false; prefs.crosshairOn = false; return@TweakCard }
            chOn = enabled; prefs.crosshairOn = enabled
            if (enabled) OverlayService.toggle(ctx, true)
            OverlayService.refresh(ctx)
            if (!enabled && !prefs.rogMonitor) OverlayService.toggle(ctx, false)
        }

        
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun ArrowButton(icon: ImageVector, onClick: () -> Unit) {
    var pressed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Box(
        Modifier.size(48.dp).clip(RoundedCornerShape(12.dp))
            .background(if (pressed) LippBlue.copy(0.5f) else LippBlue.copy(0.2f))
            .border(1.dp, LippBlue.copy(0.5f), RoundedCornerShape(12.dp))
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        onClick()
                        val job = scope.launch {
                            delay(300)
                            while (isActive && pressed) {
                                onClick()
                                delay(50)
                            }
                        }
                        tryAwaitRelease()
                        pressed = false
                        job.cancel()
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
    }
}

fun crosshairGlyph(i: Int): String = when (i) { 0 -> "⊕"; 1 -> "◱"; 2 -> "·"; 3 -> "⊙"; 4 -> "+"; else -> "✛" }
