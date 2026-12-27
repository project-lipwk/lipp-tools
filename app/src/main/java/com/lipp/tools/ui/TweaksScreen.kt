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
    var touchS by remember { mutableStateOf(prefs.touchSingle) }
    var touchM by remember { mutableStateOf(prefs.touchMulti) }
    var sf by remember { mutableStateOf(prefs.surfaceFlinger) }
    var nvidia by remember { mutableStateOf(prefs.grafikNvidia) }
    var rog by remember { mutableStateOf(prefs.grafikRog) }
    var sensiSet by remember { mutableStateOf(prefs.sensiSetting) }
    var mc by remember { mutableStateOf(prefs.grafikMc) }

    fun requireShizuku(): Boolean {
        if (!ShizukuManager.isGranted()) {
            ShizukuManager.requestPermission()
            Toast.makeText(ctx, "Shizuku belum aktif — aktifkan dulu", Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        TopHeader()

        
        ExpandCard(
            "Grafik NVIDIA",
            "ANGLE + forceNearestFiltering — tekstur kotak ala Minicraft (butuh driver ANGLE).",
            Icons.Default.VideogameAsset, nvidia,
            { enabled ->
                if (enabled) {
                    if (!requireShizuku()) { nvidia = false; prefs.grafikNvidia = false; return@ExpandCard }
                    nvidia = true; prefs.grafikNvidia = true
                    AdbTweaks.applyGrafikNvidia()
                } else {
                    nvidia = false; prefs.grafikNvidia = false
                    AdbTweaks.revertGrafikNvidia()
                }
            }
        ) {
            Text("Level: forceNearestFiltering", color = LippDim, fontSize = 11.sp)
        }

        ExpandCard(
            "Grafik ROG",
            "ANGLE + forceNearestFiltering + disableAnisotropicFiltering + forceTextureLodOffset4.",
            Icons.Default.VideogameAsset, rog,
            { enabled ->
                if (enabled) {
                    if (!requireShizuku()) { rog = false; prefs.grafikRog = false; return@ExpandCard }
                    rog = true; prefs.grafikRog = true
                    AdbTweaks.applyGrafikRog()
                } else {
                    rog = false; prefs.grafikRog = false
                    AdbTweaks.revertGrafikRog()
                }
            }
        ) {
            Text("Level: extreme (LOD offset 4)", color = LippDim, fontSize = 11.sp)
        }

        ExpandCard(
            "Sensi Setting",
            "Touch slop 0, pointer_speed 7, animasi 0 — layar licin 100x.",
            Icons.Default.DirectionsRun, sensiSet,
            { enabled ->
                if (enabled && !requireShizuku()) { sensiSet = false; prefs.sensiSetting = false; return@ExpandCard }
                sensiSet = enabled; prefs.sensiSetting = enabled
                AdbTweaks.applySensiSetting(enabled)
            }
        ) {
            Text("pointer_speed 7 · touch_slop 0", color = LippDim, fontSize = 11.sp)
        }

        ExpandCard(
            "Mouse Tweaks",
            "Terapkan konfigurasi sensitivitas dan responsivitas secara instan untuk mengoptimalkan kontrol player.",
            Icons.Default.Mouse, mouse,
            { enabled ->
                if (enabled && !requireShizuku()) { mouse = false; prefs.mouseTweaks = false; return@ExpandCard }
                mouse = enabled; prefs.mouseTweaks = enabled
                if (enabled) AdbTweaks.setMouseLevel(mouseLvl) else AdbTweaks.revertMouse()
            }
        ) {
            Text("Config Mouse:", color = LippText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            LevelSlider(mouseLvl) { lvl ->
                if (mouse && !requireShizuku()) return@LevelSlider
                mouseLvl = lvl; prefs.mouseLevel = lvl
                if (mouse) AdbTweaks.setMouseLevel(lvl)
            }
        }
            }
        }

        ExpandCard(
            "Boost FPS",
            "Boost FPS: respons sentuh cepat, pointer_speed 7, animasi 0, cache proses 64",
            Icons.Default.FormatPaint, gfx,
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
            "Paksa ANGLE + forceNearestFiltering -> tekstur jadi kotak-kotak ala Minicraft.",
            Icons.Default.VideogameAsset, mc,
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
            Text("Level: ${prefs.grafikMcLevel} (1=standar, 2=ekstrem)", color = LippDim, fontSize = 11.sp)
        }

        ExpandCard(
            "Touch Manager",
            "Touch manager untuk memberikan atau membantu me responsif kan layar",
            Icons.Default.TouchApp, touch,
            { enabled ->
                if (enabled && !requireShizuku()) { touch = false; prefs.touchManager = false; return@ExpandCard }
                touch = enabled; prefs.touchManager = enabled
                if (enabled) AdbTweaks.setTouchLevel(touchS, touchM) else AdbTweaks.revertTouch()
            }
        ) {
            Text("Single Touch:", color = LippText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            LevelSlider(touchS) { v ->
                if (touch && !requireShizuku()) return@LevelSlider
                touchS = v; prefs.touchSingle = v
                if (touch) AdbTweaks.setTouchLevel(v, touchM)
            }
            Spacer(Modifier.height(12.dp))
            Text("Multi Touch:", color = LippText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            LevelSlider(touchM) { v ->
                if (touch && !requireShizuku()) return@LevelSlider
                touchM = v; prefs.touchMulti = v
                if (touch) AdbTweaks.setTouchLevel(touchS, v)
            }
        }

        TweakCard(
            "SurfaceFlinger Improvement",
            "Optimalkan SurfaceFlinger bagian menerima buffer, menyusun buffer, dan mengirimkan buffer ke layar.",
            Icons.Default.Layers, sf
        ) { enabled ->
            if (enabled && !requireShizuku()) { sf = false; prefs.surfaceFlinger = false; return@TweakCard }
            sf = enabled; prefs.surfaceFlinger = enabled
            AdbTweaks.applySurfaceFlinger(enabled)
        }

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
                .glassCard().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(LippBlue.copy(0.18f)),
                contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Cached, null, tint = LippBlue, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Clean cache", color = LippBlue, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text("Menghapus berkas dan folder sampah pada direktori data.", color = LippDim, fontSize = 11.sp)
            }
            Box(
                Modifier.clip(RoundedCornerShape(50)).background(LippBlue)
                    .clickable {
                        if (!requireShizuku()) return@clickable
                        val res = AdbTweaks.cleanCache()
                        Toast.makeText(ctx, "Cache cleaned: ${res.take(40)}", Toast.LENGTH_SHORT).show()
                        Booster.killBackground(ctx)
                    }.padding(horizontal = 16.dp, vertical = 8.dp)
            ) { Text("CLEAR", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
        }
        Spacer(Modifier.height(24.dp))
    }
}

// ExpandCard dengan animasi — toggle switch scale, color, card border
@Composable
fun ExpandCard(
    title: String, desc: String, icon: ImageVector,
    checked: Boolean, onChecked: (Boolean) -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val cardBg by animateColorAsState(
        targetValue = if (checked) Color(0xCC18212D) else Color(0xB316181F),
        animationSpec = tween(280), label = "cardBg"
    )
    val border by animateColorAsState(
        targetValue = if (checked) LippBlue.copy(0.55f) else Color(0x44FFFFFF),
        animationSpec = tween(280), label = "border"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (checked) 1.08f else 1f,
        animationSpec = tween(240), label = "iconScale"
    )
    val iconBg by animateColorAsState(
        targetValue = if (checked) LippBlue.copy(0.28f) else LippBlue.copy(0.18f),
        animationSpec = tween(240), label = "iconBg"
    )

    Column(
        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(cardBg)
            .border(1.dp, border, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).scale(iconScale).clip(RoundedCornerShape(10.dp)).background(iconBg),
                contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = LippBlue, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = LippBlue, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(desc, color = LippDim, fontSize = 11.sp, lineHeight = 15.sp)
            }
            Spacer(Modifier.width(10.dp))
            AnimatedToggle(checked = checked, onChecked = onChecked)
        }
        if (checked) { Spacer(Modifier.height(14.dp)); content() }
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
            uncheckedTrackColor = trackColor
        )
    )
}

@Composable
fun LevelSlider(level: Int, onChange: (Int) -> Unit) {
    val targetFraction = (level + 1) / 5f
    val animFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(220), label = "levelAnim"
    )
    Column(Modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().height(16.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFF0E0E12))) {
            Box(Modifier.fillMaxWidth(animFraction).height(16.dp).clip(RoundedCornerShape(8.dp)).background(LippBlue))
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            levelLabels.forEachIndexed { i, label ->
                val sel = level == i
                val c by animateColorAsState(
                    targetValue = if (sel) LippBlue else LippText.copy(0.7f),
                    animationSpec = tween(200), label = "labelColor"
                )
                Text(label, color = c, fontSize = 10.sp,
                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier.clickable { onChange(i) })
            }
        }
    }
}

@Composable
fun PresetTile(label: String, index: Int, current: Int, mod: Modifier, onClick: () -> Unit) {
    val sel = current == index
    val border by animateColorAsState(
        targetValue = if (sel) LippBlue else Color.Transparent,
        animationSpec = tween(220), label = "presetBorder"
    )
    val bg by animateColorAsState(
        targetValue = if (sel) Color(0xFF15212D) else Color(0xFF0E0E12),
        animationSpec = tween(220), label = "presetBg"
    )
    val scale by animateFloatAsState(
        targetValue = if (sel) 1.02f else 1f,
        animationSpec = tween(220), label = "presetScale"
    )
    Column(mod.scale(scale).glassSoft(RoundedCornerShape(14.dp))
        .background(bg)
        .border(2.dp, border, RoundedCornerShape(14.dp))
        .clickable(onClick = onClick).padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.fillMaxWidth().height(90.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFF232329)),
            contentAlignment = Alignment.Center
        ) {
            if (index == 1) Icon(Icons.Default.Apps, null, tint = LippBlue.copy(0.6f), modifier = Modifier.size(40.dp))
            else Icon(Icons.Default.VideogameAsset, null, tint = LippBlue.copy(0.6f), modifier = Modifier.size(40.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(label, color = LippText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}
