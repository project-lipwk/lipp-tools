package com.lipp.tools.ui
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.lipp.tools.monitor.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
@Composable
fun PerformanceScreen(nav: NavController) {
    val ctx = LocalContext.current
    var cpu by remember { mutableStateOf(0f) }
    var mem by remember { mutableStateOf(0f) }
    var temp by remember { mutableStateOf(0f) }
    var fps by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            cpu = withContext(Dispatchers.IO) { CpuMonitor.readUsage() }
            mem = MemMonitor.readUsagePct(ctx)
            temp = ThermalMonitor.readCpuTemp()
            fps = FpsMonitor.lastFps
            delay(1000)
        }
    }
    Column(Modifier.fillMaxSize().background(LippDark).verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text("PERFORMANCE", color = LippRed, fontSize = 12.sp, letterSpacing = 3.sp)
        Spacer(Modifier.height(16.dp))
        StatCard("CPU", "${"%.1f".format(cpu)} %")
        StatCard("MEM", "${"%.1f".format(mem)} %")
        StatCard("TEMP", if (temp > 0) "${"%.1f".format(temp)} °C" else "n/a")
        StatCard("FPS", fps.toString())
        Spacer(Modifier.height(12.dp))
        Button(onClick = { nav.popBackStack() }, colors = ButtonDefaults.buttonColors(containerColor = LippRed)) { Text("BACK") }
    }
}
@Composable
fun StatCard(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp).background(LippSurface, androidx.compose.foundation.shape.RoundedCornerShape(10.dp)).padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = LippText.copy(0.6f), fontSize = 13.sp, letterSpacing = 2.sp)
        Text(value, color = LippRed, fontSize = 20.sp)
    }
}
