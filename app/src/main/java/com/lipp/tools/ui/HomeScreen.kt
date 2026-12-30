package com.lipp.tools.ui

import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
        Text("PEMANTAUAN REAL-TIME", color = LippBlue, fontSize = 11.sp, letterSpacing = 2.sp,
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
                Text("$cpuPct%", color = LippBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            CpuGraph(cpuHistory, Modifier.fillMaxWidth().height(140.dp))
        }

        Spacer(Modifier.height(16.dp))
        ConsoleShell()
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun MonitorCard(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector,
                        mod: Modifier, showBar: Boolean = false, barPct: Float = 0f) {
    Column(mod.clip(RoundedCornerShape(16.dp)).background(Color(0xFF14161C))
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

@Composable
private fun CpuGraph(history: List<Float>, mod: Modifier) {
    Canvas(mod) {
        val w = size.width
        val h = size.height
        for (i in 0..4) {
            val y = h * i / 4f
            drawLine(Color(0x22FFFFFF), Offset(0f, y), Offset(w, y), 1f)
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
    try {
        val first = File("/proc/stat").readLines().firstOrNull { it.startsWith("cpu ") } ?: return 0L to 0L
        val nums = first.trim().split("\\s+".toRegex()).drop(1).mapNotNull { it.toLongOrNull() }
        val idle = (nums.getOrNull(3) ?: 0L) + (nums.getOrNull(4) ?: 0L)
        val total = nums.sum()
        return total to idle
    } catch (_: Throwable) { return 0L to 0L }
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
    var output by remember { mutableStateOf("") }
    var granted by remember { mutableStateOf(com.lipp.tools.shizuku.ShizukuManager.isGranted()) }
    LaunchedEffect(Unit) {
        while (true) {
            granted = com.lipp.tools.shizuku.ShizukuManager.isGranted()
            delay(1000)
        }
    }
    Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp).clip(RoundedCornerShape(16.dp))
        .background(Color(0xFF14161C)).border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(16.dp)).padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Terminal, null, tint = LippBlue, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Console Shell", color = LippText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            if (!granted) {
                Box(Modifier.clip(RoundedCornerShape(50)).background(LippBlue)
                    .clickable { com.lipp.tools.shizuku.ShizukuManager.requestPermission() }
                    .padding(horizontal = 10.dp, vertical = 4.dp)) {
                    Text("GRANT", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                Text("Shizuku OK", color = Color(0xFF4CAF50), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(value = cmd, onValueChange = { cmd = it }, singleLine = true,
                modifier = Modifier.weight(1f),
                placeholder = { Text("command...", color = LippDim, fontSize = 12.sp) },
                textStyle = androidx.compose.ui.text.TextStyle(color = LippText, fontSize = 12.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LippBlue, unfocusedBorderColor = Color(0x33FFFFFF), cursorColor = LippBlue))
            Spacer(Modifier.width(8.dp))
            Box(Modifier.height(48.dp).clip(RoundedCornerShape(12.dp)).background(LippBlue).clickable {
                if (!com.lipp.tools.shizuku.ShizukuManager.isGranted()) return@clickable
                if (cmd.isBlank()) return@clickable
                val c = cmd.trim()
                val res = try { com.lipp.tools.shizuku.ShizukuManager.exec(c) } catch (e: Throwable) { "Error: ${e.message}" }
                output = if (output.isEmpty()) "$ $c\n$res" else "$output\n\n$ $c\n$res"
                cmd = ""
            }.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                Text("RUN", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(10.dp))
        Box(Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFF0A0B0F)).padding(10.dp)) {
            Text(output.ifEmpty { "Output muncul di sini..." }, color = if (output.isEmpty()) LippDim else LippText,
                fontSize = 11.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace, lineHeight = 16.sp)
        }
    }
}
