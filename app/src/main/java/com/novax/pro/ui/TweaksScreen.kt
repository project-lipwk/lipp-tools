package com.novax.pro.ui

import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novax.pro.service.OverlayService
import com.novax.pro.util.OverlayPerm
import com.novax.pro.shizuku.AdbTweaks
import com.novax.pro.shizuku.ShizukuManager
import com.novax.pro.util.Booster
import com.novax.pro.util.Prefs

@Composable
fun TweaksScreen() {
    val ctx = LocalContext.current
    val acc = LocalAccent.current
    val prefs = remember { Prefs(ctx) }

    var chOn by remember { mutableStateOf(prefs.crosshairOn) }
    var mouse by remember { mutableStateOf(prefs.mouseTweaks) }
    var showResDialog by remember { mutableStateOf(false) }
    var resW by remember { mutableStateOf(prefs.resW.toString()) }
    var resH by remember { mutableStateOf(prefs.resH.toString()) }
    var resDen by remember { mutableStateOf(prefs.resDpi.toString()) }
    var sens by remember { mutableStateOf(prefs.sensitivityDef) }
    var gfx by remember { mutableStateOf(prefs.renderingGfx) }
    var touch by remember { mutableStateOf(prefs.touchManager) }
    var mc by remember { mutableStateOf(prefs.grafikMc) }
    var mcLevel by remember { mutableStateOf(prefs.grafikMcLevel) }
    var mc_reset by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var pendingAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    fun requireShizuku(): Boolean {
        if (!ShizukuManager.isGranted()) {
            ShizukuManager.requestPermission()
            Toast.makeText(ctx, "Shizuku not active — enable it first", Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        TopHeader()


        // Card Resolution
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF14161C))
                .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(16.dp))
                .clickable { showResDialog = true }
                .padding(14.dp)
        ) {
            Text("Resolution", color = LippText, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text("Ubah resolusi & density layar", color = LippDim, fontSize = 11.sp)
        }


        
        ExpandCard(
            "Crosshair Dynamic",
            chOn,
            { enabled ->
                if (enabled && !OverlayPerm.canDraw(ctx)) {
                    Toast.makeText(ctx, "Overlay permission needed", Toast.LENGTH_LONG).show()
                    OverlayPerm.request(ctx)
                    chOn = false; prefs.crosshairOn = false; return@ExpandCard
                }
                chOn = enabled; prefs.crosshairOn = enabled
                if (enabled && prefs.crosshairSize == 0) prefs.crosshairSize = 30
                if (enabled) OverlayService.toggle(ctx, true)
                OverlayService.refresh(ctx)
                if (!enabled && !prefs.rogMonitor) OverlayService.toggle(ctx, false)
            }
        ) {
            Text("External crosshair overlay aktif", color = LippDim, fontSize = 11.sp)
        }

        ExpandCard(
            "Mouse Tweaks",
            mouse,
            { enabled ->
                if (enabled && !requireShizuku()) { mouse = false; prefs.mouseTweaks = false; return@ExpandCard }
                mouse = enabled; prefs.mouseTweaks = enabled
                pendingAction = { AdbTweaks.applyMouseSmooth(enabled) }
                loading = true
            }
        ) {
            Text("Mouse smooth aktif saat toggle ON", color = LippDim, fontSize = 11.sp)
        }

        ExpandCard(
            "Sensitivity Definition",
            sens,
            { enabled ->
                if (enabled && !requireShizuku()) { sens = false; prefs.sensitivityDef = false; return@ExpandCard }
                sens = enabled; prefs.sensitivityDef = enabled
                pendingAction = {
                    if (enabled) AdbTweaks.setSensitivityLevel(5)
                    else AdbTweaks.revertSensitivity()
                }
                loading = true
            }
        ) {
            Text("Sensitivity optimized via ADB", color = LippDim, fontSize = 11.sp)
        }

        ExpandCard(
            "Inject Smooth",
            gfx,
            { enabled ->
                if (enabled && !requireShizuku()) { gfx = false; prefs.renderingGfx = false; return@ExpandCard }
                gfx = enabled; prefs.renderingGfx = enabled
                pendingAction = { AdbTweaks.injectSmooth(enabled) }
                loading = true
            }
        ) {
            Text("FPS stabil + animasi ringan saat toggle ON", color = LippDim, fontSize = 11.sp)
        }

        ExpandCard(
            "Touch Manager",
            touch,
            { enabled ->
                if (enabled && !requireShizuku()) { touch = false; prefs.touchManager = false; return@ExpandCard }
                touch = enabled; prefs.touchManager = enabled
                pendingAction = { AdbTweaks.applyTouchResponsive(enabled) }
                loading = true
            }
        ) {
            Text("Layar responsif tanpa delay saat toggle ON", color = LippDim, fontSize = 11.sp)
        }

        ExpandCard(
            "Grafik Minecraft",
            mc,
            { enabled ->
                if (enabled && !requireShizuku()) { mc = false; prefs.grafikMc = false; return@ExpandCard }
                mc = enabled; prefs.grafikMc = enabled
                pendingAction = {
                    if (enabled) AdbTweaks.applyGrafikMc(mcLevel)
                    else AdbTweaks.revertGrafikMc()
                }
                loading = true
            }
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(1, 2).forEach { lvl ->
                    val sel = mcLevel == lvl
                    Box(
                        Modifier.weight(1f).height(38.dp).clip(RoundedCornerShape(8.dp))
                            .background(if (sel) acc.copy(0.2f) else Color(0x22FFFFFF))
                            .border(1.5.dp, if (sel) acc else Color(0x22FFFFFF), RoundedCornerShape(8.dp))
                            .clickable {
                                mcLevel = lvl
                                prefs.grafikMcLevel = lvl
                                if (mc) AdbTweaks.applyGrafikMc(lvl)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (lvl == 1) "Level 1 · Kotak" else "Level 2 · Ekstrem",
                            color = if (sel) acc else LippText,
                            fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        // Reset All: card tap-only (bukan toggle)
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF14161C))
                .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(16.dp))
                .clickable {
                    if (!requireShizuku()) return@clickable
                    mouse = false; prefs.mouseTweaks = false
                    sens = false; prefs.sensitivityDef = false
                    gfx = false; prefs.renderingGfx = false
                    touch = false; prefs.touchManager = false
                    mc = false; prefs.grafikMc = false
                    chOn = false; prefs.crosshairOn = false
                    if (ShizukuManager.isGranted()) {
                        AdbTweaks.revertMouse()
                        AdbTweaks.revertSensitivity()
                        AdbTweaks.revertRendering()
                        AdbTweaks.revertTouch()
                        AdbTweaks.revertGrafikMc()
                        AdbTweaks.cleanCache()
                    }
                    Booster.killBackground(ctx)
                    Toast.makeText(ctx, "Semua fitur direset", Toast.LENGTH_SHORT).show()
                }.padding(14.dp)
        ) {
            Text("Reset All", color = Color(0xFFE53935), fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text("Reset semua fitur di tab Feature ke default", color = LippDim, fontSize = 11.sp)
        }

        Spacer(Modifier.height(24.dp))
    }

    LoadingOverlay(visible = loading) {
        loading = false
        pendingAction?.invoke()
        pendingAction = null
    }

    if (showResDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showResDialog = false },
            title = { Text("Resolution", color = LippText) },
            text = {
                Column {
                    OutlinedTextField(value = resW, onValueChange = { resW = it }, label = { Text("W") }, singleLine = true)
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(value = resH, onValueChange = { resH = it }, label = { Text("H") }, singleLine = true)
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(value = resDen, onValueChange = { resDen = it }, label = { Text("Density") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val iw = resW.toIntOrNull(); val ih = resH.toIntOrNull(); val id = resDen.toIntOrNull()
                    if (iw != null && ih != null && id != null && iw > 0 && ih > 0 && id > 0) {
                        if (requireShizuku()) AdbTweaks.applyResolution(iw, ih, id)
                        prefs.resW = iw; prefs.resH = ih; prefs.resDpi = id
                    }
                    showResDialog = false
                }) { Text("Apply", color = LocalAccent.current) }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        if (requireShizuku()) AdbTweaks.resetResolution()
                        showResDialog = false
                    }) { Text("Reset", color = Color(0xFFE53935)) }
                    TextButton(onClick = { showResDialog = false }) { Text("Batal", color = LippDim) }
                }
            }
        )
    }

}

@Composable
fun ExpandCard(
    title: String,
    checked: Boolean,
    onChecked: (Boolean) -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    // Toggle dengan loading overlay (dipanggil balik dari state)
    var loading by remember { mutableStateOf(false) }
    var pending by remember { mutableStateOf<(() -> Unit)?>(null) }

    val cardBg by androidx.compose.animation.animateColorAsState(
        targetValue = if (checked) Color(0xCC18212D) else Color(0xFF14161C),
        animationSpec = androidx.compose.animation.core.tween(280), label = "cardBg"
    )
    val borderCol by androidx.compose.animation.animateColorAsState(
        targetValue = if (checked) LocalAccent.current.copy(0.55f) else Color(0x22FFFFFF),
        animationSpec = androidx.compose.animation.core.tween(280), label = "borderCol"
    )

    Column(
        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(cardBg)
            .border(1.dp, borderCol, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = LippText, fontSize = 15.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f))
            Spacer(Modifier.width(10.dp))
            AnimatedToggle(checked = checked, onChecked = { newVal ->
                loading = true
                pending = { onChecked(newVal) }
            })
        }
        if (checked) {
            Spacer(Modifier.height(14.dp))
            content()
        }
    }

    if (loading) {
        com.novax.pro.ui.LoadingOverlay(
            visible = true,
            onComplete = {
                loading = false
                pending?.invoke()
                pending = null
            }
        )
    }
}
}

@Composable
fun AnimatedToggle(checked: Boolean, onChecked: (Boolean) -> Unit) {
    val bgColor by androidx.compose.animation.animateColorAsState(
        targetValue = if (checked) LocalAccent.current else Color(0xFF2A2A31),
        animationSpec = androidx.compose.animation.core.tween(140), label = "bg"
    )
    val scale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (checked) 1.03f else 1f,
        animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.75f, stiffness = 600f), label = "sc"
    )
    Box(
        Modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .clickable { onChecked(!checked) }
            .padding(horizontal = 14.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(if (checked) "ON" else "OFF",
            color = if (checked) Color.White else Color(0xFFB0B3C0),
            fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}
