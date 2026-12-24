package com.lipp.tools

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lipp.tools.service.OverlayService
import com.lipp.tools.shizuku.ShizukuManager
import com.lipp.tools.ui.*
import com.lipp.tools.util.Permissions
import com.lipp.tools.util.Prefs
import kotlinx.coroutines.delay

enum class Tab(val label: String, val icon: ImageVector) {
    TWEAKS("Feature", Icons.Default.RocketLaunch),
    VISUAL("Visual", Icons.Default.Bolt),
    LIBRARY("Library", Icons.Default.SportsEsports),
    MONITOR("SensiUp", Icons.Default.AspectRatio),
    SETTINGS("Settings", Icons.Default.Settings),
    ADMIN("Admin", Icons.Default.AdminPanelSettings)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ShizukuManager.init(this)
        ShizukuManager.requestPermission()
        resetFeatureFlagsIfNoShizuku()
        val prefs = Prefs(this)
        setContent {
            LippTheme {
                // Cek valid saat pertama buka: licenseValid && belum expired
                var licensed by remember {
                    mutableStateOf(
                        prefs.licenseValid && System.currentTimeMillis() <= prefs.licenseExpiry
                    )
                }
                var isAdmin by remember { mutableStateOf(prefs.isAdmin) }

                // Timer auto-logout: cek expiry tiap 30 detik
                LaunchedEffect(licensed) {
                    if (!licensed) return@LaunchedEffect
                    while (true) {
                        delay(30_000) // 30 detik
                        if (System.currentTimeMillis() > prefs.licenseExpiry) {
                            // expired → force logout
                            prefs.licenseValid = false
                            prefs.rememberMe = false
                            prefs.isAdmin = false
                            licensed = false
                            break
                        }
                    }
                }

                if (!licensed) {
                    LicenseScreen(onValid = { _ ->
                        licensed = true
                        isAdmin = prefs.isAdmin
                    })
                } else {
                    var tab by remember { mutableStateOf(Tab.TWEAKS) }
                    val tabs = if (isAdmin) Tab.values().toList() else Tab.values().filter { it != Tab.ADMIN }
                    Column(Modifier.fillMaxSize().background(LippDark)) {
                        Box(Modifier.weight(1f)) {
                            when (tab) {
                                Tab.TWEAKS -> TweaksScreen()
                                Tab.VISUAL -> VisualScreen()
                                Tab.LIBRARY -> GameLibraryScreen()
                                Tab.MONITOR -> SensiUpScreen()
                                Tab.SETTINGS -> SettingsScreen(onLogout = {
                                    licensed = false
                                    isAdmin = false
                                    tab = Tab.TWEAKS
                                })
                                Tab.ADMIN -> AdminScreen()
                            }
                        }
                        BottomBar(tab, tabs) { tab = it }
                    }
                }
            }
        }
        Permissions.requestNotification(this)
    }

    override fun onResume() {
        super.onResume()
        resetFeatureFlagsIfNoShizuku()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (!isChangingConfigurations) {
            runCatching { OverlayService.shutdown(this) }
        }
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
fun BottomBar(current: Tab, tabs: List<Tab>, onSelect: (Tab) -> Unit) {
    Box(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.verticalGradient(listOf(Color(0x33FFFFFF), Color(0x11FFFFFF), Color(0x05FFFFFF))))
            .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(22.dp))
            .background(Color(0xCC0E1016))
            .padding(vertical = 8.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            tabs.forEach { t ->
                val active = t == current
                Column(
                    Modifier.weight(1f).clickable { onSelect(t) }.padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(t.icon, null, tint = if (active) LippBlue else LippDim, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.height(2.dp))
                    Text(t.label, color = if (active) LippBlue else LippDim,
                        fontSize = 9.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
                }
            }
        }
    }
}
