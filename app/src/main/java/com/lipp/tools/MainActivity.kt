package com.lipp.tools

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lipp.tools.shizuku.ShizukuManager
import com.lipp.tools.ui.*
import com.lipp.tools.util.Permissions
import com.lipp.tools.util.Prefs

enum class Tab(val label: String, val icon: ImageVector) {
    TWEAKS("Tweaks", Icons.Default.RocketLaunch),
    VISUAL("Visual", Icons.Default.Bolt),
    LIBRARY("Library", Icons.Default.SportsEsports),
    MONITOR("Monitor", Icons.Default.RemoveRedEye),
    SETTINGS("Settings", Icons.Default.Settings)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ShizukuManager.init(this)
        ShizukuManager.requestPermission()
        resetFeatureFlagsIfNoShizuku()
        setContent {
            LippTheme {
                var tab by remember { mutableStateOf(Tab.TWEAKS) }
                Column(Modifier.fillMaxSize().background(LippDark)) {
                    Box(Modifier.weight(1f)) {
                        when (tab) {
                            Tab.TWEAKS -> TweaksScreen()
                            Tab.VISUAL -> VisualScreen()
                            Tab.LIBRARY -> GameLibraryScreen()
                            Tab.MONITOR -> MonitorScreen()
                            Tab.SETTINGS -> SettingsScreen()
                        }
                    }
                    BottomBar(tab) { tab = it }
                }
            }
        }
        Permissions.requestNotification(this)
    }

    override fun onResume() {
        super.onResume()
        resetFeatureFlagsIfNoShizuku()
    }

    private fun resetFeatureFlagsIfNoShizuku() {
        if (!ShizukuManager.isGranted()) {
            val prefs = Prefs(this)
            prefs.mouseTweaks = false
            prefs.sensitivityDef = false
            prefs.renderingGfx = false
            prefs.touchManager = false
            prefs.surfaceFlinger = false
        }
    }
}

@Composable
fun BottomBar(current: Tab, onSelect: (Tab) -> Unit) {
    Row(Modifier.fillMaxWidth().background(Color(0xFF121216)).padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Tab.values().forEach { t ->
            val active = t == current
            Column(Modifier.weight(1f).clickable { onSelect(t) }.padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(t.icon, null, tint = if (active) LippRed else LippDim, modifier = Modifier.size(22.dp))
                Spacer(Modifier.height(2.dp))
                Text(t.label, color = if (active) LippRed else LippDim,
                    fontSize = 9.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
            }
        }
    }
}
