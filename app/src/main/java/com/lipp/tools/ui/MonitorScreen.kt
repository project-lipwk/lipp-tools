package com.lipp.tools.ui
import android.os.Build
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.lipp.tools.monitor.*
@Composable
fun MonitorScreen() {
    val ctx = LocalContext.current
    var cpu by remember { mutableStateOf(0f) }
    var mem by remember { mutableStateOf(0f) }
    var temp by remember { mutableStateOf(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            cpu = CpuMonitor.readUsage(); mem = MemMonitor.readUsagePct(ctx); temp = ThermalMonitor.readCpuTemp()
            kotlinx.coroutines.delay(1000)
        }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        TopHeader()
        InfoRow("CPU", "${"%.1f".format(cpu)} %", Icons.Default.Memory)
        InfoRow("RAM", "${"%.1f".format(mem)} %", Icons.Default.Storage)
        InfoRow("TEMP", if (temp > 0) "${"%.1f".format(temp)} °C" else "n/a", Icons.Default.Thermostat)
        InfoRow("FPS", FpsMonitor.lastFps.toString(), Icons.Default.Speed)
        InfoRow("Device", "${Build.MANUFACTURER} ${Build.MODEL}", Icons.Default.PhoneAndroid)
        InfoRow("Android", "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})", Icons.Default.Android)
        InfoRow("ABI", Build.SUPPORTED_ABIS.firstOrNull() ?: "—", Icons.Default.Memory)
    }
}
