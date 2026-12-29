package com.lipp.tools.ui

import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lipp.tools.shizuku.AdbTweaks
import com.lipp.tools.shizuku.ShizukuManager
import com.lipp.tools.util.Booster
import com.lipp.tools.util.Prefs

val levelLabels = listOf("Slow", "Normal", "Balanced", "High", "Ultra")

@Composable
fun TweaksScreen() {

    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    var mouse by remember { mutableStateOf(prefs.mouseTweaks) }
    var mouseLvl by remember { mutableStateOf(prefs.mouseLevel) }
    var gfx by remember { mutableStateOf(prefs.renderingGfx) }
    var gfxPreset by remember { mutableStateOf(prefs.renderingPreset) }
    var touch by remember { mutableStateOf(prefs.touchManager) }
    var mc_reset by remember { mutableStateOf(false) }
    var touchS by remember { mutableStateOf(prefs.touchSingle) }
    var touchM by remember { mutableStateOf(prefs.touchMulti) }
    var sf by remember { mutableStateOf(prefs.surfaceFlinger) }
    var mc by remember { mutableStateOf(prefs.grafikMc) }

    fun requireShizuku(): Boolean {
        if (!ShizukuManager.isGranted()) {
            ShizukuManager.requestPermission()
            Toast.makeText(ctx, "Shizuku not active — aktifkan dulu", Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        TopHeader()

        ExpandCard(
            "Mouse Tweaks",
            mouse,
            { enabled ->
                if (enabled && !requireShizuku()) { mouse = false; prefs.mouseTweaks = false; return@ExpandCard }
                mouse = enabled; prefs.mouseTweaks = enabled
                val msg = AdbTweaks.applyMouseSmooth(enabled)
                Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()
            }
        ) {
            Text("Mouse smooth aktif saat toggle ON", color = LippDim, fontSize = 11.sp)
        }
        }

        

        ExpandCard(
            "Inject Smooth",
            gfx,
            { enabled ->
                if (enabled && !requireShizuku()) { gfx = false; prefs.renderingGfx = false; return@ExpandCard }
                gfx = enabled; prefs.renderingGfx = enabled
                if (enabled) {
                    AdbTweaks.injectSmooth(true)
                    Toast.makeText(ctx, "Inject Smooth ON — FPS stabil & licin", Toast.LENGTH_SHORT).show()
                } else {
                    AdbTweaks.injectSmooth(false)
                    Toast.makeText(ctx, "Inject Smooth OFF", Toast.LENGTH_SHORT).show()
                }
            }
        ) {
        }

        
        ExpandCard(
            "GRAFIK MC",
            mc,
            { enabled ->
                if (enabled) {
                    if (!requireShizuku()) { mc = false; prefs.grafikMc = false; return@ExpandCard }
                    mc = true; prefs.grafikMc = true
                    val msg = AdbTweaks.applyGrafikMc(prefs.grafikMcLevel)
                    Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()
                } else {
                    mc = false; prefs.grafikMc = false
                    AdbTweaks.revertGrafikMc()
                }
            }
        ) {
            var mcLevel by remember { mutableStateOf(prefs.grafikMcLevel) }
            Text("Level: $mcLevel — ${if (mcLevel == 1) "Kotak Minicraft" else "Ekstrem"}",
                color = LippText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(1, 2).forEach { lvl ->
                    val sel = mcLevel == lvl
                    Box(
                        Modifier.weight(1f).height(38.dp).clip(RoundedCornerShape(8.dp))
                            .background(if (sel) LippBlue.copy(0.2f) else Color(0x22FFFFFF))
                            .border(1.5.dp, if (sel) LippBlue else Color(0x22FFFFFF), RoundedCornerShape(8.dp))
                            .clickable {
                                mcLevel = lvl
                                prefs.grafikMcLevel = lvl
                                if (mc) AdbTweaks.applyGrafikMc(lvl)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (lvl == 1) "Level 1 · Kotak" else "Level 2 · Ekstrem",
                            color = if (sel) LippBlue else LippText,
                            fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

        }

        ExpandCard(
            "Touch Manager",
            touch,
            { enabled ->
                if (enabled && !requireShizuku()) { touch = false; prefs.touchManager = false; return@ExpandCard }
                touch = enabled; prefs.touchManager = enabled
                val msg = AdbTweaks.applyTouchResponsive(enabled)
                Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()
            }
        ) {
            Text("Layar responsif tanpa delay saat toggle ON", color = LippDim, fontSize = 11.sp)
        }
        ExpandCard(
            "Reset All",
            mc_reset,
            { enabled ->
                if (enabled && !requireShizuku()) { mc_reset = false; return@ExpandCard }
                mc_reset = enabled
                // Reset semua toggle
                mouse = false; prefs.mouseTweaks = false
                touch = false; prefs.touchManager = false
                if (ShizukuManager.isGranted()) {
                    AdbTweaks.revertMouse()
                    AdbTweaks.revertTouch()
                    AdbTweaks.cleanCache()
                }
                Booster.killBackground(ctx)
                Toast.makeText(ctx, "Semua pengaturan direset", Toast.LENGTH_SHORT).show()
                mc_reset = false
            }
        ) {
            Text("Reset semua pengaturan di tab ini ke default", color = LippDim, fontSize = 11.sp)
        }

// ExpandCard dengan animasi — toggle switch scale, color, card border
@Composable


@Composable
fun ExpandCard(
    title: String,
    checked: Boolean,
    onChecked: (Boolean) -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val cardBg by animateColorAsState(
        targetValue = if (checked) Color(0xCC18212D) else Color(0xFF14161C),
        animationSpec = tween(280), label = "cardBg"
    )
    val borderCol by animateColorAsState(
        targetValue = if (checked) LippBlue.copy(0.55f) else Color(0x22FFFFFF),
        animationSpec = tween(280), label = "borderCol"
    )
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(cardBg)
            .border(1.dp, borderCol, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = LippBlue, fontSize = 15.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f))
            Spacer(Modifier.width(10.dp))
            AnimatedToggle(checked = checked, onChecked = onChecked)
        }
        if (checked) {
            Spacer(Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
fun AnimatedToggle(checked: Boolean, onChecked: (Boolean) -> Unit) {
    val thumbScale by animateFloatAsState(
        targetValue = if (checked) 1.15f else 0.95f,
        animationSpec = tween(220), label = "thumbScale"
    )
    val trackColor by animateColorAsState(
        targetValue = if (checked) LippBlue else Color(0xFF2A2A31),
        animationSpec = tween(220), label = "trackColor"
    )
    val thumbColor by animateColorAsState(
        targetValue = if (checked) Color.White else LippBlue,
        animationSpec = tween(220), label = "thumbColor"
    )
    Switch(
        checked = checked,
        onCheckedChange = onChecked,
        colors = SwitchDefaults.colors(
            checkedThumbColor = thumbColor,
            checkedTrackColor = trackColor,
            uncheckedThumbColor = thumbColor,
            uncheckedTrackColor = trackColor,
            uncheckedBorderColor = Color.Transparent,
            checkedBorderColor = Color.Transparent
        )
    )
}
