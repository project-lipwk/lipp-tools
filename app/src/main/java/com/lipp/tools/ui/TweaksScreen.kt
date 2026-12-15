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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lipp.tools.service.OverlayService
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
    var sens by remember { mutableStateOf(prefs.sensitivityDef) }
    var sensLvl by remember { mutableStateOf(prefs.sensitivityLevel) }
    var gfx by remember { mutableStateOf(prefs.renderingGfx) }
    var gfxPreset by remember { mutableStateOf(prefs.renderingPreset) }
    var touch by remember { mutableStateOf(prefs.touchManager) }
    var touchS by remember { mutableStateOf(prefs.touchSingle) }
    var touchM by remember { mutableStateOf(prefs.touchMulti) }
    var sf by remember { mutableStateOf(prefs.surfaceFlinger) }
    var panel by remember { mutableStateOf(prefs.lippPanel) }

    fun applyShizuku(action: () -> Unit) {
        if (!ShizukuManager.isGranted()) {
            ShizukuManager.requestPermission()
            Toast.makeText(ctx, "Minta izin Shizuku...", Toast.LENGTH_SHORT).show()
            return
        }
        action()
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        TopHeader()

        TweakCard(
            "Lipp Floating Panel",
            "Panel overlay dengan CPU GHz, RAM GB, tombol cepat (Network, Hz, Floating, Auto Boost, Master Touch, Crosshair), mode Eco/Balance/Beast, slider brightness & volume.",
            Icons.Default.Dashboard,
            panel
        ) {
            panel = it; prefs.lippPanel = it
            OverlayService.toggle(ctx, true); OverlayService.refresh(ctx)
        }

        ExpandCard(
            title = "Mouse Tweaks",
            desc = "Terapkan konfigurasi sensitivitas dan responsivitas secara instan untuk mengoptimalkan kontrol player.",
            icon = Icons.Default.Mouse,
            checked = mouse,
            onChecked = {
                mouse = it; prefs.mouseTweaks = it
                if (it) applyShizuku { AdbTweaks.setMouseLevel(mouseLvl) }
            }
        ) {
            Text("Config Mouse:", color = LippText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            LevelSlider(mouseLvl) {
                mouseLvl = it; prefs.mouseLevel = it
                applyShizuku { AdbTweaks.setMouseLevel(it) }
            }
        }

        ExpandCard(
            title = "Sensitivity Definition",
            desc = "Mengoptimalkan parameter input-response secara sistemik tanpa memodifikasi resolusi statis atau nilai DPI native.",
            icon = Icons.Default.DirectionsRun,
            checked = sens,
            onChecked = {
                sens = it; prefs.sensitivityDef = it
                if (it) applyShizuku { AdbTweaks.setSensitivityLevel(sensLvl) }
            }
        ) {
            Text("Sensitivity Level:", color = LippRed, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text("Jika game mengalami layar hitam, atau keluar sendiri(FC). Coba gunakan level 2/3.", color = LippDim, fontSize = 10.sp)
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (1..6).forEach { lvl ->
                    val sel = sensLvl == lvl
                    Box(
                        Modifier.weight(1f).height(42.dp).clip(RoundedCornerShape(10.dp))
                            .background(if (sel) Color(0xFF2A1014) else Color(0xFF0E0E12))
                            .border(1.5.dp, if (sel) LippRed else Color.Transparent, RoundedCornerShape(10.dp))
                            .clickable {
                                sensLvl = lvl; prefs.sensitivityLevel = lvl
                                applyShizuku { AdbTweaks.setSensitivityLevel(lvl) }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("$lvl", color = if (sel) LippRed else LippText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }

        ExpandCard(
            title = "Rendering Graphics",
            desc = "Mengoptimalkan rendering grafis via ANGLE dengan preset Grafik Mirip PC dan Grafik Mirip ROG.",
            icon = Icons.Default.FormatPaint,
            checked = gfx,
            onChecked = {
                gfx = it; prefs.renderingGfx = it
                if (it) applyShizuku { AdbTweaks.applyRendering(gfxPreset) }
            }
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PresetTile("Low Texture", 0, gfxPreset, Modifier.weight(1f)) {
                    gfxPreset = 0; prefs.renderingPreset = 0
                    applyShizuku { AdbTweaks.applyRendering(0) }
                }
                PresetTile("Low Pixel", 1, gfxPreset, Modifier.weight(1f)) {
                    gfxPreset = 1; prefs.renderingPreset = 1
                    applyShizuku { AdbTweaks.applyRendering(1) }
                }
            }
        }

        ExpandCard(
            title = "Touch Manager",
            desc = "Fitur optimasi non-root untuk menghilangkan delay sentuhan dan memaksimalkan respon layar.",
            icon = Icons.Default.TouchApp,
            checked = touch,
            onChecked = {
                touch = it; prefs.touchManager = it
                if (it) applyShizuku { AdbTweaks.setTouchLevel(touchS, touchM) }
            }
        ) {
            Text("Single Touch:", color = LippText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            LevelSlider(touchS) {
                touchS = it; prefs.touchSingle = it
                applyShizuku { AdbTweaks.setTouchLevel(it, touchM) }
            }
            Spacer(Modifier.height(12.dp))
            Text("Multi Touch:", color = LippText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            LevelSlider(touchM) {
                touchM = it; prefs.touchMulti = it
                applyShizuku { AdbTweaks.setTouchLevel(touchS, it) }
            }
        }

        TweakCard(
            "SurfaceFlinger Improvement",
            "Optimalkan SurfaceFlinger bagian menerima buffer, menyusun buffer, dan mengirimkan buffer ke layar.",
            Icons.Default.Layers,
            sf
        ) {
            sf = it; prefs.surfaceFlinger = it
            applyShizuku { AdbTweaks.applySurfaceFlinger(it) }
        }

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(16.dp)).background(LippCard).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(LippRed.copy(0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Cached, null, tint = LippRed, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Clean cache", color = LippRed, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text("Menghapus berkas dan folder sampah pada direktori data.", color = LippDim, fontSize = 11.sp)
            }
            Box(
                Modifier.clip(RoundedCornerShape(50)).background(LippRed)
                    .clickable {
                        applyShizuku {
                            val res = AdbTweaks.cleanCache()
                            Toast.makeText(ctx, "Cache cleaned: ${res.take(40)}", Toast.LENGTH_SHORT).show()
                            Booster.killBackground(ctx)
                        }
                    }.padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text("CLEAR", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun ExpandCard(
    title: String,
    desc: String,
    icon: ImageVector,
    checked: Boolean,
    onChecked: (Boolean) -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(16.dp)).background(LippCard).padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(LippRed.copy(0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = LippRed, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = LippRed, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(desc, color = LippDim, fontSize = 11.sp, lineHeight = 15.sp)
            }
            Spacer(Modifier.width(10.dp))
            Switch(
                checked = checked, onCheckedChange = onChecked,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = LippRed,
                    uncheckedTrackColor = Color(0xFF2A2A31),
                    uncheckedThumbColor = LippRed
                )
            )
        }
        if (checked) {
            Spacer(Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
fun LevelSlider(level: Int, onChange: (Int) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Box(
            Modifier.fillMaxWidth().height(16.dp).clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF0E0E12))
        ) {
            Box(
                Modifier.fillMaxWidth((level + 1) / 5f).height(16.dp)
                    .clip(RoundedCornerShape(8.dp)).background(LippRed)
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            levelLabels.forEachIndexed { i, label ->
                val sel = level == i
                Text(
                    label,
                    color = if (sel) LippRed else LippText.copy(0.7f),
                    fontSize = 10.sp,
                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier.clickable { onChange(i) }
                )
            }
        }
    }
}

@Composable
fun PresetTile(label: String, index: Int, current: Int, mod: Modifier, onClick: () -> Unit) {
    val sel = current == index
    Column(
        mod.clip(RoundedCornerShape(14.dp))
            .background(if (sel) Color(0xFF2A1014) else Color(0xFF0E0E12))
            .border(2.dp, if (sel) LippRed else Color.Transparent, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick).padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.fillMaxWidth().height(90.dp).clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF232329)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.VideogameAsset, null, tint = LippRed.copy(0.6f), modifier = Modifier.size(40.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(label, color = LippText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}
