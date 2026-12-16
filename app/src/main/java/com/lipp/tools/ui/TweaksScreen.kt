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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.graphics.shapes.CornerRounding
import androidx.graphics.shapes.Cubic
import androidx.graphics.shapes.RoundedPolygon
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

        ExpandCard(
            "Sensitivity Definition",
            "Mengoptimalkan parameter input-response secara sistemik tanpa memodifikasi resolusi statis atau nilai DPI native.",
            Icons.Default.DirectionsRun, sens,
            { enabled ->
                if (enabled && !requireShizuku()) { sens = false; prefs.sensitivityDef = false; return@ExpandCard }
                sens = enabled; prefs.sensitivityDef = enabled
                if (enabled) AdbTweaks.setSensitivityLevel(sensLvl) else AdbTweaks.revertSensitivity()
            }
        ) {
            Text("Sensitivity Level:", color = LippBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text("Jika game mengalami layar hitam, atau keluar sendiri(FC). Coba gunakan level 2/3.", color = LippDim, fontSize = 10.sp)
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (1..10).forEach { lvl ->
                    val sel = sensLvl == lvl
                    Box(
                        Modifier.weight(1f).height(42.dp).clip(RoundedCornerShape(10.dp))
                            .background(if (sel) Color(0x332196F3) else Color(0x22000000))
                            .border(1.5.dp, if (sel) LippBlue else Color(0x22FFFFFF), RoundedCornerShape(10.dp))
                            .clickable {
                                if (sens && !requireShizuku()) return@clickable
                                sensLvl = lvl; prefs.sensitivityLevel = lvl
                                if (sens) AdbTweaks.setSensitivityLevel(lvl)
                            },
                        contentAlignment = Alignment.Center
                    ) { Text("$lvl", color = if (sel) LippBlue else LippText, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                }
            }
        }

        ExpandCard(
            "Rendering Graphics",
            "Mengoptimalkan rendering grafis via ANGLE dengan preset Grafik Mirip PC dan Grafik Mirip ROG.",
            Icons.Default.FormatPaint, gfx,
            { enabled ->
                if (enabled && !requireShizuku()) { gfx = false; prefs.renderingGfx = false; return@ExpandCard }
                gfx = enabled; prefs.renderingGfx = enabled
                if (enabled) {
                    val out = AdbTweaks.applyRendering(gfxPreset)
                    Toast.makeText(ctx, "Rendering ON: ${out.take(50)}", Toast.LENGTH_SHORT).show()
                } else {
                    val out = AdbTweaks.revertRendering()
                    Toast.makeText(ctx, "Rendering OFF: ${out.take(50)}", Toast.LENGTH_SHORT).show()
                }
            }
        ) {
            RogGraphPanel(active = gfx, preset = gfxPreset)
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PresetTile("Low Texture", 0, gfxPreset, Modifier.weight(1f)) {
                    if (gfx && !requireShizuku()) return@PresetTile
                    gfxPreset = 0; prefs.renderingPreset = 0
                    if (gfx) AdbTweaks.applyRendering(0)
                }
                PresetTile("Low Pixel", 1, gfxPreset, Modifier.weight(1f)) {
                    if (gfx && !requireShizuku()) return@PresetTile
                    gfxPreset = 1; prefs.renderingPreset = 1
                    if (gfx) AdbTweaks.applyRendering(1)
                }
            }
        }

        ExpandCard(
            "Touch Manager",
            "Fitur optimasi non-root untuk menghilangkan delay sentuhan dan memaksimalkan respon layar.",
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

@Composable
fun ExpandCard(
    title: String, desc: String, icon: ImageVector,
    checked: Boolean, onChecked: (Boolean) -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
        .glassCard().padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(LippBlue.copy(0.18f)),
                contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = LippBlue, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = LippBlue, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(desc, color = LippDim, fontSize = 11.sp, lineHeight = 15.sp)
            }
            Spacer(Modifier.width(10.dp))
            Switch(checked = checked, onCheckedChange = onChecked,
                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = LippBlue,
                    uncheckedTrackColor = Color(0xFF2A2A31), uncheckedThumbColor = LippBlue))
        }
        if (checked) { Spacer(Modifier.height(14.dp)); content() }
    }
}

@Composable
fun LevelSlider(level: Int, onChange: (Int) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().height(16.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFF0E0E12))) {
            Box(Modifier.fillMaxWidth((level + 1) / 5f).height(16.dp).clip(RoundedCornerShape(8.dp)).background(LippBlue))
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            levelLabels.forEachIndexed { i, label ->
                val sel = level == i
                Text(label, color = if (sel) LippBlue else LippText.copy(0.7f), fontSize = 10.sp,
                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier.clickable { onChange(i) })
            }
        }
    }
}

@Composable
fun PresetTile(label: String, index: Int, current: Int, mod: Modifier, onClick: () -> Unit) {
    val sel = current == index
    Column(mod.glassSoft(RoundedCornerShape(14.dp))
        .border(2.dp, if (sel) LippBlue else Color.Transparent, RoundedCornerShape(14.dp))
        .clickable(onClick = onClick).padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {

        Box(
            Modifier.fillMaxWidth().height(90.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFF232329)),
            contentAlignment = Alignment.Center
        ) {
            if (index == 1) PixelGridPreview(active = sel)
            else Icon(Icons.Default.VideogameAsset, null, tint = LippBlue.copy(0.6f), modifier = Modifier.size(40.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(label, color = LippText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun PixelGridPreview(active: Boolean) {
    val base = if (active) LippBlue else Color(0xFF3A3F4B)
    val hi = if (active) LippBlueAccent else Color(0xFF4A4F5B)
    Canvas(Modifier.fillMaxSize().padding(8.dp)) {
        val cols = 9; val rows = 7
        val cell = minOf(size.width / cols, size.height / rows)
        val startX = (size.width - cell * cols) / 2f
        val startY = (size.height - cell * rows) / 2f
        val pattern = arrayOf(
            "001100110",
            "011111110",
            "111111111",
            "011111110",
            "001111100",
            "000111000",
            "000010000"
        )
        for (r in 0 until rows) for (c in 0 until cols) {
            if (pattern[r][c] != '1') continue
            val x = startX + c * cell; val y = startY + r * cell
            val color = if (r in 2..4 && c in 2..6) hi else base
            drawRoundRect(
                color = color,
                topLeft = Offset(x + 1f, y + 1f),
                size = Size(cell - 2f, cell - 2f),
                cornerRadius = CornerRadius(2f, 2f)
            )
        }
    }
}

@Composable
fun RogGraphPanel(active: Boolean, preset: Int) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF0E1016))
            .border(1.dp, if (active) LippBlue.copy(0.5f) else Color(0x22FFFFFF), RoundedCornerShape(14.dp))
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "ROG GRAPHIC · ${if (preset == 0) "LOW TEXTURE" else "LOW PIXEL"}",
                color = if (active) LippBlue else LippDim,
                fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp,
                modifier = Modifier.weight(1f)
            )
            Text(
                if (active) "ACTIVE" else "IDLE",
                color = if (active) LippBlue else LippDim,
                fontSize = 10.sp, fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(8.dp))
        RogRoundedGraph(active = active)
    }
}

@Composable
fun RogRoundedGraph(active: Boolean) {
    val barColor = if (active) LippBlue else Color(0xFF3A3F4B)
    val hiColor = if (active) LippBlueAccent else Color(0xFF4A4F5B)
    val heights = listOf(0.25f, 0.40f, 0.32f, 0.50f, 0.45f, 0.60f, 0.55f, 0.72f, 0.66f, 0.80f, 0.74f, 0.86f, 0.78f, 0.90f, 0.84f, 0.95f)

    Canvas(Modifier.fillMaxWidth().height(110.dp).padding(6.dp)) {
        val w = size.width; val h = size.height
        val gapX = w * 0.02f
        val barW = (w - gapX * (heights.size - 1)) / heights.size

        for (g in 1..3) {
            val y = h * g / 4f
            drawLine(Color(0x22FFFFFF), Offset(0f, y), Offset(w, y), 1f)
        }

        drawIntoCanvas { composeCanvas ->
            val native = composeCanvas.nativeCanvas
            val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                style = android.graphics.Paint.Style.FILL
            }
            heights.forEachIndexed { i, f ->
                val bh = h * f
                val x = i * (barW + gapX)
                val c = if (i >= heights.size - 3) hiColor else barColor
                paint.color = android.graphics.Color.argb(
                    (c.alpha * 255).toInt(),
                    (c.red * 255).toInt(),
                    (c.green * 255).toInt(),
                    (c.blue * 255).toInt()
                )

                // Build rounded bar via Cubic (4 cubic sides) — pakai library graphics-shapes
                val r = minOf(barW * 0.35f, bh * 0.35f)
                val left = x
                val right = x + barW
                val top = h - bh
                val bottom = h
                val k = r * 0.5523f  // cubic circle constant

                val path = android.graphics.Path()
                // top-left corner
                val c1 = Cubic(
                    floatArrayOf(
                        left + r, top,
                        left + r - k, top,
                        left, top + r - k,
                        left, top + r
                    )
                )
                path.moveTo(left + r, top)
                path.cubicTo(c1.control0X, c1.control0Y, c1.control1X, c1.control1Y, c1.anchor1X, c1.anchor1Y)

                // top edge
                path.lineTo(right - r, top)

                // top-right corner
                val c2 = Cubic(
                    floatArrayOf(
                        right - r, top,
                        right - r + k, top,
                        right, top + r - k,
                        right, top + r
                    )
                )
                path.cubicTo(c2.control0X, c2.control0Y, c2.control1X, c2.control1Y, c2.anchor1X, c2.anchor1Y)

                // right edge
                path.lineTo(right, bottom - r)

                // bottom-right corner
                val c3 = Cubic(
                    floatArrayOf(
                        right, bottom - r,
                        right, bottom - r + k,
                        right - r + k, bottom,
                        right - r, bottom
                    )
                )
                path.cubicTo(c3.control0X, c3.control0Y, c3.control1X, c3.control1Y, c3.anchor1X, c3.anchor1Y)

                // bottom edge
                path.lineTo(left + r, bottom)

                // bottom-left corner
                val c4 = Cubic(
                    floatArrayOf(
                        left + r, bottom,
                        left + r - k, bottom,
                        left, bottom - r + k,
                        left, bottom - r
                    )
                )
                path.cubicTo(c4.control0X, c4.control0Y, c4.control1X, c4.control1Y, c4.anchor1X, c4.anchor1Y)

                path.close()
                native.drawPath(path, paint)

                // Optional: CornerRounding reference (kept for parity with library)
                @Suppress("UNUSED_VARIABLE")
                val rounding = CornerRounding(radius = r, smoothing = 0.6f)
            }
        }
        drawLine(Color(0x44FFFFFF), Offset(0f, h), Offset(w, h), 1.5f)
    }
}
