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
    var cpuTemp by remember { mutableStateOf("—") }
    var ping by remember { mutableStateOf("—") }
    var ramUsed by remember { mutableStateOf(0L) }
    var ramTotal by remember { mutableStateOf(0L) }
    var cpuHistory by remember { mutableStateOf(List(40) { 0f }) }

    LaunchedEffect(Unit) {
        while (true) {
            cpuTemp = readCpuTemp()
            ping = readPing()
            val (u, t) = readRam()
            ramUsed = u; ramTotal = t
            val cpuLoad = readCpuLoad()
            cpuHistory = (cpuHistory.drop(1) + cpuLoad)
            delay(1000)
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp)) {
        TopHeader()
        Spacer(Modifier.height(8.dp))
        Text("REAL-TIME MONITOR", color = LippBlue, fontSize = 11.sp, letterSpacing = 2.sp,
            fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MonitorCard("SUHU CPU", cpuTemp, Icons.Default.Thermostat, Modifier.weight(1f))
            MonitorCard("PING", ping, Icons.Default.Wifi, Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        MonitorCard(
            "RAM",
            if (ramTotal > 0) "${ramUsed / 1024 / 1024} / ${ramTotal / 1024 / 1024} MB" else "—",
            Icons.Default.Memory, Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(14.dp))
        Text("CPU LOAD", color = LippBlue, fontSize = 11.sp, letterSpacing = 2.sp,
            fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        CpuGraph(cpuHistory, Modifier.fillMaxWidth().height(140.dp))

        Spacer(Modifier.height(10.dp))
        Text("Device: ${Build.MANUFACTURER} ${Build.MODEL}", color = LippDim, fontSize = 11.sp)
    }
}

@Composable
private fun MonitorCard(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, mod: Modifier) {
    Row(mod.clip(RoundedCornerShape(16.dp)).background(Color(0xFF14161C)).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(LippBlue.copy(0.15f)),
            contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = LippBlue, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text(label, color = LippDim, fontSize = 10.sp, letterSpacing = 1.sp)
            Text(value, color = LippText, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun CpuGraph(history: List<Float>, mod: Modifier) {
    Box(mod.clip(RoundedCornerShape(16.dp)).background(Color(0xFF14161C)).padding(12.dp)) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // grid
            for (i in 0..4) {
                val y = h * i / 4f
                drawLine(Color(0x22FFFFFF), Offset(0f, y), Offset(w, y), 1f)
            }
            // line
            val path = Path()
            val fillPath = Path()
            history.forEachIndexed { i, v ->
                val x = w * i / (history.size - 1).coerceAtLeast(1)
                val y = h - (v * h)
                if (i == 0) { path.moveTo(x, y); fillPath.moveTo(x, h); fillPath.lineTo(x, y) }
                else { path.lineTo(x, y); fillPath.lineTo(x, y) }
            }
            fillPath.lineTo(w, h); fillPath.close()
            drawPath(fillPath, Brush.verticalGradient(listOf(LippBlue.copy(0.35f), Color.Transparent)))
            drawPath(path, LippBlue, style = Stroke(width = 3f))
        }
    }
}

private fun readCpuTemp(): String {
    // Coba beberapa path thermal umum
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
                if (c in 10.0..120.0) return String.format("%.1f°C", c)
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
    val usedKb = (total - avail).coerceAtLeast(0) * 1024
    return usedKb to total * 1024
}

private fun readCpuLoad(): Float {
    try {
        val lines = File("/proc/stat").readLines()
        val first = lines.firstOrNull { it.startsWith("cpu ") } ?: return 0f
        val nums = first.trim().split("\\s+".toRegex()).drop(1).mapNotNull { it.toLongOrNull() }
        val idle = nums.getOrNull(3) ?: 0L
        val total = nums.sum()
        return ((total - idle).toFloat() / total.coerceAtLeast(1)).coerceIn(0f, 1f)
    } catch (_: Throwable) { return 0f }
}

private fun readPing(): String {
    // Ping ringan (bukan ICMP privileged) — pakai TCP connect ke 8.8.8.8:53
    return try {
        val start = System.currentTimeMillis()
        val addr = InetAddress.getByName("8.8.8.8")
        val sock = java.net.Socket()
        sock.connect(java.net.InetSocketAddress(addr, 53), 1000)
        sock.close()
        "${System.currentTimeMillis() - start} ms"
    } catch (_: Throwable) { "Timeout" }
}
