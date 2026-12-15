package com.lipp.tools.ui
import android.content.Context
import android.media.AudioManager
import android.net.wifi.WifiManager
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
import com.lipp.tools.util.Booster
import com.lipp.tools.util.Prefs
@Composable
fun GameModeScreen(nav: NavController) {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    var gameMode by remember { mutableStateOf(prefs.gameMode) }
    var dnd by remember { mutableStateOf(false) }
    var wifiLock by remember { mutableStateOf(false) }
    var wifiLockRef = remember { mutableStateOf<WifiManager.WifiLock?>(null) }
    Column(Modifier.fillMaxSize().background(LippDark).verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text("GAME MODE", color = LippRed, fontSize = 12.sp, letterSpacing = 3.sp)
        Spacer(Modifier.height(16.dp))
        ToggleRow("Master Game Mode", gameMode) { gameMode = it; prefs.gameMode = it; if (it) Booster.killBackground(ctx) }
        ToggleRow("Do Not Disturb", dnd) { dnd = it; val am = ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager; am.ringerMode = if (it) AudioManager.RINGER_MODE_SILENT else AudioManager.RINGER_MODE_NORMAL }
        ToggleRow("Wi-Fi High Performance", wifiLock) {
            wifiLock = it
            val wm = ctx.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
            if (it) { val lock = wm.createWifiLock(WifiManager.WIFI_MODE_FULL_HIGH_PERF, "LippTools:Game"); lock.acquire(); wifiLockRef.value = lock }
            else { wifiLockRef.value?.release(); wifiLockRef.value = null }
        }
        Spacer(Modifier.height(12.dp))
        Button(onClick = { nav.popBackStack() }, colors = ButtonDefaults.buttonColors(containerColor = LippRed)) { Text("BACK") }
    }
}
@Composable
fun ToggleRow(label: String, initial: Boolean, onChange: (Boolean) -> Unit) {
    var checked by remember { mutableStateOf(initial) }
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp).background(LippSurface, androidx.compose.foundation.shape.RoundedCornerShape(10.dp)).padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = LippText, fontSize = 14.sp)
        Switch(checked = checked, onCheckedChange = { checked = it; onChange(it) }, colors = SwitchDefaults.colors(checkedThumbColor = LippRed, checkedTrackColor = LippRed.copy(0.4f)))
    }
}
