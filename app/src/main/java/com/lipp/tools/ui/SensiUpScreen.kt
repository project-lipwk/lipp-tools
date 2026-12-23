package com.lipp.tools.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lipp.tools.shizuku.AdbTweaks
import com.lipp.tools.shizuku.ShizukuManager
import com.lipp.tools.util.Prefs
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class ResPreset(val name: String, val w: Int, val h: Int, val dpi: Int)

@Composable
fun SensiUpScreen() {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    val dm = ctx.resources.displayMetrics
    val origW = dm.widthPixels
    val origH = dm.heightPixels
    val origDpi = dm.densityDpi

    var w by remember { mutableStateOf(origW.toString()) }
    var h by remember { mutableStateOf(origH.toString()) }
    var dpi by remember { mutableStateOf(origDpi.toString()) }
    var currentSize by remember { mutableStateOf("—") }
    var currentDensity by remember { mutableStateOf("—") }
    var showPreset by remember { mutableStateOf(false) }
    var refreshing by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    val presets = remember {
        listOf(
            ResPreset("Original HP", origW, origH, origDpi),
            ResPreset("HD+ 720×1600", 720, 1600, 230),
            ResPreset("FHD+ 1080×2400", 1080, 2400, 395),
            ResPreset("FHD 1080×1920", 1080, 1920, 400),
            ResPreset("HD 720×1280", 720, 1280, 280),
            ResPreset("QHD 1440×3200", 1440, 3200, 515)
        )
    }

    suspend fun refreshCurrent(expectSize: String? = null, expectDensity: String? = null) {
        refreshing = true
        if (!ShizukuManager.isGranted()) {
            currentSize = "Shizuku belum aktif"
            currentDensity = "Shizuku belum aktif"
            refreshing = false
            return
        }
        var attempt = 0
        while (attempt < 12) {
            delay(200)
            val s = ShizukuManager.exec("wm size").trim()
            val d = ShizukuManager.exec("wm density").trim()
            val sizeLine = s.lines().lastOrNull { it.contains("Override size", true) }
                ?: s.lines().firstOrNull { it.contains("Physical size", true) }
                ?: s.lines().lastOrNull() ?: "—"
            val densLine = d.lines().lastOrNull { it.contains("Override density", true) }
                ?: d.lines().firstOrNull { it.contains("Physical density", true) }
                ?: d.lines().lastOrNull() ?: "—"
            val sizeVal = sizeLine.substringAfter(":", sizeLine).trim()
            val densVal = densLine.substringAfter(":", densLine).trim()
            currentSize = sizeVal
            currentDensity = densVal
            val matchSize = expectSize == null || sizeVal.replace(" ", "").contains(expectSize.replace(" ", ""), true)
            val matchDens = expectDensity == null || densVal.replace(" ", "").contains(expectDensity.replace(" ", ""), true)
            if (matchSize && matchDens) break
            attempt++
        }
        refreshing = false
    }

    LaunchedEffect(Unit) { refreshCurrent() }

    fun gate(action: () -> Unit): Boolean {
        if (!ShizukuManager.isGranted()) {
            ShizukuManager.requestPermission()
            Toast.makeText(ctx, "Shizuku belum aktif — aktifkan dulu", Toast.LENGTH_SHORT).show()
            return false
        }
        action()
        return true
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        TopHeader()

        Column(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.verticalGradient(listOf(Color(0x22FFFFFF), Color(0x05FFFFFF))))
                .border(1.dp, LippGlassBorder, RoundedCornerShape(18.dp))
                .background(Color(0xCC16181F))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(LippBlue.copy(0.18f)),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Default.AspectRatio, null, tint = LippBlue, modifier = Modifier.size(22.dp)) }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Resolution Engine", color = LippBlue, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("Ubah resolusi & DPI via Shizuku (ADB shell)", color = LippDim, fontSize = 11.sp)
                }
            }

            Spacer(Modifier.height(14.dp))

            GlassInfo("Resolusi asli HP", "${origW} × ${origH} @ ${origDpi} dpi")
            Spacer(Modifier.height(6.dp))
            GlassInfo("Resolusi aktif sekarang", if (refreshing) "Loading..." else currentSize)
            Spacer(Modifier.height(6.dp))
            GlassInfo("Density aktif sekarang", if (refreshing) "Loading..." else currentDensity)

            Spacer(Modifier.height(14.dp))

            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0E0E12))
                    .clickable { showPreset = !showPreset }.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Preset Resolution", color = LippBlue, fontSize = 14.sp,
                    fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Icon(if (showPreset) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    null, tint = LippBlue)
            }
            if (showPreset) {
                Spacer(Modifier.height(6.dp))
                presets.forEach { p ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 3.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF14141A))
                            .clickable {
                                w = p.w.toString(); h = p.h.toString(); dpi = p.dpi.toString()
                                prefs.resW = p.w; prefs.resH = p.h; prefs.resDpi = p.dpi
                                showPreset = false
                            }.padding(12.dp)
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(p.name, color = LippText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("${p.w} × ${p.h} · ${p.dpi} dpi", color = LippDim, fontSize = 10.sp)
                        }
                        if (p.name == "Original HP") {
                            Box(Modifier.clip(RoundedCornerShape(50)).background(LippBlue.copy(0.2f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)) {
                                Text("DEFAULT", color = LippBlue, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Icon(Icons.Default.ChevronRight, null, tint = LippDim)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Text("Setup Resolution", color = LippBlue, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ResField(w, { w = it }, "W", Modifier.weight(1f))
                Text("×", color = LippDim, fontSize = 16.sp, modifier = Modifier.align(Alignment.CenterVertically))
                ResField(h, { h = it }, "H", Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            ResField(dpi, { dpi = it }, "Den", Modifier.fillMaxWidth())

            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    Modifier.weight(1f).height(42.dp).clip(RoundedCornerShape(50))
                        .background(Color(0xFF232329))
                        .border(1.dp, LippBlue.copy(0.4f), RoundedCornerShape(50))
                        .clickable {
                            w = origW.toString(); h = origH.toString(); dpi = origDpi.toString()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("Pakai Default HP", color = LippBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(12.dp))

            Box(
                Modifier.fillMaxWidth().height(50.dp).clip(RoundedCornerShape(50))
                    .background(LippBlue)
                    .clickable {
                        val iw = w.toIntOrNull(); val ih = h.toIntOrNull(); val id = dpi.toIntOrNull()
                        if (iw == null || ih == null || id == null) {
                            Toast.makeText(ctx, "Input nggak valid", Toast.LENGTH_SHORT).show()
                            return@clickable
                        }
                        if (iw < 240 || iw > 4096 || ih < 320 || ih > 4096 || id < 100 || id > 800) {
                            Toast.makeText(ctx, "Range: W 240–4096, H 320–4096, DPI 100–800",
                                Toast.LENGTH_LONG).show()
                            return@clickable
                        }
                        gate {
                            prefs.resW = iw; prefs.resH = ih; prefs.resDpi = id
                            AdbTweaks.applyResolution(iw, ih, id)
                            w = iw.toString()
                            h = ih.toString()
                            dpi = id.toString()
                            currentSize = "${iw}x${ih}"
                            currentDensity = "${id}"
                            Toast.makeText(ctx, "Applied: ${iw}×${ih} @ ${id}dpi", Toast.LENGTH_SHORT).show()
                            scope.launch { refreshCurrent("${iw}x${ih}", "${id}") }
                        }
                    },
                contentAlignment = Alignment.Center
            ) { Text("Apply Resolution", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp) }

            Spacer(Modifier.height(10.dp))

            Box(
                Modifier.fillMaxWidth().height(46.dp).clip(RoundedCornerShape(50))
                    .background(Color(0xFF232329))
                    .border(1.dp, LippGlassBorder, RoundedCornerShape(50))
                    .clickable {
                        gate {
                            prefs.resW = origW; prefs.resH = origH; prefs.resDpi = origDpi
                            w = origW.toString(); h = origH.toString(); dpi = origDpi.toString()
                            AdbTweaks.resetResolution()
                            currentSize = "${origW}x${origH}"
                            currentDensity = "${origDpi}"
                            Toast.makeText(ctx, "Resolution di-reset ke default HP", Toast.LENGTH_SHORT).show()
                            scope.launch { refreshCurrent("${origW}x${origH}", "${origDpi}") }
                        }
                    },
                contentAlignment = Alignment.Center
            ) { Text("Reset Resolution (default HP)", color = LippText, fontWeight = FontWeight.Bold, fontSize = 13.sp) }

            Spacer(Modifier.height(10.dp))
            Text(
                "Catatan: resolusi aneh bisa bikin UI Android kacau. Reset kalau layar error. Beberapa HP butuh reboot biar efeknya kelihatan. Semua command lewat Shizuku (ADB shell).",
                color = LippDim, fontSize = 10.sp, lineHeight = 14.sp
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun GlassInfo(label: String, value: String) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
            .background(Brush.verticalGradient(listOf(Color(0x18FFFFFF), Color(0x04FFFFFF))))
            .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(12.dp))
            .background(Color(0xCC14161C))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, color = LippBlue, fontSize = 10.sp)
            Text(value, color = LippText, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun ResField(value: String, onValue: (String) -> Unit, suffix: String, mod: Modifier) {
    Row(
        mod.clip(RoundedCornerShape(10.dp)).background(Color(0xFF0E0E12)).padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BasicTextField(
            value = value,
            onValueChange = { v -> onValue(v.filter { it.isDigit() }) },
            singleLine = true,
            textStyle = TextStyle(color = LippText, fontSize = 15.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
            cursorBrush = SolidColor(LippBlue),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f)
        )
        Text(suffix, color = LippDim, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}
