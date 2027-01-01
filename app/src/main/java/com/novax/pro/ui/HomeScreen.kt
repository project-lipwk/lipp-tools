package com.novax.pro.ui

import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.io.File
import java.net.InetAddress

@Composable
fun HomeScreen() {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val acc = LocalAccent.current
    val prefs = remember { com.novax.pro.util.Prefs(ctx) }
    var cpuPct by remember { mutableStateOf(0) }
    var cpuTemp by remember { mutableStateOf("N/A") }
    var ping by remember { mutableStateOf("—") }
    var ramUsed by remember { mutableStateOf(0L) }
    var ramTotal by remember { mutableStateOf(0L) }
    var cpuHistory by remember { mutableStateOf(List(60) { 0f }) }

    LaunchedEffect(Unit) {
        var lastTotal = 0L
        var lastIdle = 0L
        while (true) {
            val (total, idle) = readCpuStat()
            if (lastTotal != 0L) {
                val dTotal = total - lastTotal
                val dIdle = idle - lastIdle
                if (dTotal > 0) {
                    cpuPct = (((dTotal - dIdle).toFloat() / dTotal) * 100).toInt().coerceIn(0, 100)
                    cpuHistory = (cpuHistory.drop(1) + (cpuPct / 100f))
                }
            }
            lastTotal = total
            lastIdle = idle
            cpuTemp = readCpuTemp()
            ping = readPing()
            val (u, t) = readRam()
            ramUsed = u; ramTotal = t
            delay(1000)
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
        TopHeader()
        Spacer(Modifier.height(8.dp))
        Text("PEMANTAUAN REAL-TIME", color = acc, fontSize = 11.sp, letterSpacing = 2.sp,
            fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp))
        Spacer(Modifier.height(10.dp))

        // Row 1: CPU (kiri) | Ping (kanan)
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MonitorCard("CPU", "$cpuPct%", Icons.Default.Memory, Modifier.weight(1f), showBar = true, barPct = cpuPct / 100f)
            MonitorCard("Ping", ping, Icons.Default.Wifi, Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        // Row 2: Suhu (kiri) | RAM (kanan)
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MonitorCard("Suhu", cpuTemp, Icons.Default.Thermostat, Modifier.weight(1f), showBar = true, barPct = cpuTemp.filter { it.isDigit() }.toFloatOrNull()?.div(100f) ?: 0f)
            MonitorCard("RAM", if (ramTotal > 0) "${ramUsed / 1024 / 1024} MB" else "—", Icons.Default.Storage, Modifier.weight(1f), showBar = true, barPct = if (ramTotal > 0) (ramUsed.toFloat() / ramTotal) else 0f)
        }

        Spacer(Modifier.height(14.dp))
        // Grafik CPU
        Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp)
            .clip(RoundedCornerShape(16.dp)).background(Color(0xFF14161C))
            .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(16.dp)).padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Grafik CPU", color = LippText, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f))
                Text("$cpuPct%", color = acc, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            CpuGraph(cpuHistory, Modifier.fillMaxWidth().height(140.dp))
        }


        Spacer(Modifier.height(16.dp))
        TampilanPicker(ctx = ctx, prefs = prefs)

        Spacer(Modifier.height(16.dp))
        ConsoleShell()
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun MonitorCard(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector,
                        mod: Modifier, showBar: Boolean = false, barPct: Float = 0f) {
    com.novax.pro.ui.BubbleAppear(modifier = mod) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFF14161C))
        .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(16.dp)).padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = LippBlue, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(label, color = LippDim, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        }
        Spacer(Modifier.height(10.dp))
        Text(value, color = LippText, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        if (showBar) {
            Spacer(Modifier.height(10.dp))
            Box(Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(50)).background(Color(0xFF2A2A31))) {
                Box(Modifier.fillMaxWidth(barPct.coerceIn(0f, 1f)).height(4.dp).clip(RoundedCornerShape(50)).background(LippBlue))
            }
        }
    }
}
}

@Composable
private fun CpuGraph(history: List<Float>, mod: Modifier) {
    Canvas(mod) {
        val w = size.width
        val h = size.height
        // grid horizontal
        for (i in 0..4) {
            val y = h * i / 4f
            drawLine(Color(0x22FFFFFF), Offset(0f, y), Offset(w, y), 1f)
        }
        // grid vertikal
        for (i in 0..6) {
            val x = w * i / 6f
            drawLine(Color(0x22FFFFFF), Offset(x, 0f), Offset(x, h), 1f)
        }
        val path = Path()
        val fillPath = Path()
        history.forEachIndexed { i, v ->
            val x = w * i / (history.size - 1).coerceAtLeast(1)
            val y = h - (v.coerceIn(0f, 1f) * h)
            if (i == 0) { path.moveTo(x, y); fillPath.moveTo(x, h); fillPath.lineTo(x, y) }
            else { path.lineTo(x, y); fillPath.lineTo(x, y) }
        }
        fillPath.lineTo(w, h); fillPath.close()
        drawPath(fillPath, Brush.verticalGradient(listOf(LippBlue.copy(0.35f), Color.Transparent)))
        drawPath(path, LippBlue, style = Stroke(width = 3f))
    }
}

private fun readCpuStat(): Pair<Long, Long> {
    // Coba /proc/stat (bisa gagal di Android 10+)
    try {
        val lines = File("/proc/stat").readLines()
        val first = lines.firstOrNull { it.startsWith("cpu ") }
        if (first != null) {
            val nums = first.trim().split("\\s+".toRegex()).drop(1).mapNotNull { it.toLongOrNull() }
            val idle = (nums.getOrNull(3) ?: 0L) + (nums.getOrNull(4) ?: 0L)
            val total = nums.sum()
            if (total > 0) return total to idle
        }
    } catch (_: Throwable) {}
    // Fallback: baca via Shizuku (kalau granted)
    try {
        val out = com.novax.pro.shizuku.ShizukuManager.exec("cat /proc/stat")
        val first = out.lines().firstOrNull { it.startsWith("cpu ") }
        if (first != null) {
            val nums = first.trim().split("\\s+".toRegex()).drop(1).mapNotNull { it.toLongOrNull() }
            val idle = (nums.getOrNull(3) ?: 0L) + (nums.getOrNull(4) ?: 0L)
            val total = nums.sum()
            if (total > 0) return total to idle
        }
    } catch (_: Throwable) {}
    return 0L to 0L
}

private fun readCpuTemp(): String {
    val paths = listOf(
        "/sys/class/thermal/thermal_zone0/temp",
        "/sys/class/thermal/thermal_zone1/temp",
        "/sys/devices/virtual/thermal/thermal_zone0/temp"
    )
    for (p in paths) {
        try {
            val f = File(p)
            if (f.exists()) {
                val v = f.readText().trim().toLongOrNull() ?: continue
                val c = if (v > 1000) v / 1000.0 else v.toDouble()
                if (c in 10.0..120.0) return String.format("%.0f°C", c)
            }
        } catch (_: Throwable) {}
    }
    return "N/A"
}

private fun readRam(): Pair<Long, Long> {
    var total = 0L; var avail = 0L
    try {
        File("/proc/meminfo").forEachLine { line ->
            if (line.startsWith("MemTotal:")) total = line.filter { it.isDigit() }.toLongOrNull() ?: 0L
            if (line.startsWith("MemAvailable:")) avail = line.filter { it.isDigit() }.toLongOrNull() ?: 0L
        }
    } catch (_: Throwable) {}
    return (total - avail).coerceAtLeast(0) * 1024 to total * 1024
}

private fun readPing(): String {
    return try {
        val start = System.currentTimeMillis()
        val addr = InetAddress.getByName("8.8.8.8")
        val sock = java.net.Socket()
        sock.connect(java.net.InetSocketAddress(addr, 53), 1500)
        sock.close()
        "${System.currentTimeMillis() - start} ms"
    } catch (_: Throwable) { "Timeout" }
}

@Composable
private fun ConsoleShell() {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    var cmd by remember { mutableStateOf("") }
    var output by remember { mutableStateOf(listOf<String>()) }
    var granted by remember { mutableStateOf(com.novax.pro.shizuku.ShizukuManager.isGranted()) }
    var running by remember { mutableStateOf(false) }
    val scrollState = androidx.compose.foundation.rememberScrollState()

    LaunchedEffect(Unit) {
        while (true) {
            granted = com.novax.pro.shizuku.ShizukuManager.isGranted()
            delay(1000)
        }
    }
    // Auto-scroll ke bawah tiap ada output baru
    LaunchedEffect(output.size) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp)
        .clip(RoundedCornerShape(16.dp))
        .background(Color(0xFF0A0B0F))
        .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(16.dp))) {

        // ===== HEADER =====
        Row(Modifier.fillMaxWidth().background(Color(0xFF14161C))
            .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(8.dp).clip(RoundedCornerShape(50))
                .background(if (granted) Color(0xFF4CAF50) else Color(0xFFFF5252)))
            Spacer(Modifier.width(8.dp))
            Text("Console Shell", color = LippText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(8.dp))
            Text(if (granted) "root@shizuku" else "no access",
                color = LippDim, fontSize = 10.sp,
                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
            Spacer(Modifier.weight(1f))
            // Tombol Clear
            Box(Modifier.clip(RoundedCornerShape(50)).background(Color(0xFF2A2A31))
                .clickable { output = emptyList() }
                .padding(horizontal = 10.dp, vertical = 4.dp)) {
                Text("CLEAR", color = LippText, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(6.dp))
            // Tombol Grant / status
            if (!granted) {
                Box(Modifier.clip(RoundedCornerShape(50)).background(LippBlue)
                    .clickable { com.novax.pro.shizuku.ShizukuManager.requestPermission() }
                    .padding(horizontal = 10.dp, vertical = 4.dp)) {
                    Text("GRANT", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // ===== OUTPUT AREA =====
        Column(Modifier.fillMaxWidth().height(200.dp)
            .verticalScroll(scrollState).padding(12.dp)) {
            if (output.isEmpty()) {
                Text("$ ketik perintah di bawah...",
                    color = LippDim, fontSize = 11.sp,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
            } else {
                output.forEach { line ->
                    val isCmd = line.startsWith("$ ")
                    val isErr = line.startsWith("! ")
                    Text(line,
                        color = when {
                            isCmd -> LippBlue
                            isErr -> Color(0xFFFF5252)
                            else -> LippText
                        },
                        fontSize = 11.sp,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                        lineHeight = 16.sp)
                }
            }
        }

        // ===== INPUT ROW =====
        Row(Modifier.fillMaxWidth().background(Color(0xFF14161C))
            .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text("$", color = LippBlue, fontSize = 14.sp,
                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(8.dp))
            androidx.compose.foundation.text.BasicTextField(
                value = cmd,
                onValueChange = { cmd = it },
                singleLine = true,
                modifier = Modifier.weight(1f),
                textStyle = androidx.compose.ui.text.TextStyle(
                    color = LippText, fontSize = 12.sp,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                ),
                cursorBrush = androidx.compose.ui.graphics.SolidColor(LippBlue),
                decorationBox = { inner ->
                    if (cmd.isEmpty()) {
                        Text("ls /sdcard", color = LippDim, fontSize = 12.sp,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
                    }
                    inner()
                }
            )
            Spacer(Modifier.width(8.dp))
            Box(Modifier.size(36.dp).clip(RoundedCornerShape(50))
                .background(if (running) Color(0xFF2A2A31) else LippBlue)
                .clickable(enabled = !running) {
                    if (!com.novax.pro.shizuku.ShizukuManager.isGranted()) {
                        output = output + "! Shizuku permission needed"
                        return@clickable
                    }
                    if (cmd.isBlank()) return@clickable
                    val c = cmd.trim()
                    cmd = ""
                    running = true
                    output = output + "$ $c"
                    val res = try {
                        com.novax.pro.shizuku.ShizukuManager.exec(c)
                    } catch (e: Throwable) {
                        "! Error: ${e.message}"
                    }
                    output = output + res.trim().lines()
                    running = false
                }, contentAlignment = Alignment.Center) {
                if (running) {
                    androidx.compose.material3.CircularProgressIndicator(
                        color = LippBlue, strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp)
                    )
                } else {
                    Icon(Icons.Default.PlayArrow, null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun TampilanPicker(ctx: android.content.Context, prefs: com.novax.pro.util.Prefs) {
    var accent by remember { mutableStateOf(prefs.uiAccentColor) }
    var bgUri by remember { mutableStateOf(prefs.backgroundUri) }
    val picker: androidx.activity.result.ActivityResultLauncher<String> =
        androidx.activity.compose.rememberLauncherForActivityResult(
            androidx.activity.result.contract.ActivityResultContracts.GetContent()
        ) { uri: android.net.Uri? ->
            if (uri != null) {
                prefs.backgroundUri = uri.toString()
                bgUri = uri.toString()
            }
        }

    Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp)
        .clip(RoundedCornerShape(16.dp)).background(Color(0xFF14161C))
        .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(16.dp)).padding(14.dp)) {

        Text("TAMPILAN", color = LippBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Spacer(Modifier.height(10.dp))

        Text("Warna aksen UI", color = LippDim, fontSize = 11.sp)
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            accentPresets.forEach { c ->
                val sel = accent == c.value.toInt()
                Box(Modifier.size(32.dp).clip(RoundedCornerShape(50)).background(c)
                    .border(if (sel) 2.dp else 0.dp, Color.White, RoundedCornerShape(50))
                    .clickable {
                        prefs.uiAccentColor = c.value.toInt()
                        accent = c.value.toInt()
                        (ctx as? android.app.Activity)?.recreate()
                    })
            }
        }

        Spacer(Modifier.height(14.dp))
        Text("Background", color = LippDim, fontSize = 11.sp)
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(1f).height(44.dp).clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF232329))
                .clickable { picker.launch("image/*") },
                contentAlignment = Alignment.Center) {
                Text("PILIH DARI GALERI", color = LippText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            if (bgUri.isNotEmpty()) {
                Box(Modifier.height(44.dp).clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF2A1414))
                    .clickable {
                        prefs.backgroundUri = ""
                        bgUri = ""
                        (ctx as? android.app.Activity)?.recreate()
                    }.padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center) {
                    Text("RESET", color = Color.Red, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
