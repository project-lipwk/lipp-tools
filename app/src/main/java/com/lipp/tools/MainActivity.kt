package com.lipp.tools

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import com.lipp.tools.util.KeyRole
import com.lipp.tools.util.Prefs
import com.lipp.tools.util.UpdateManager
import kotlinx.coroutines.delay



enum class Tab(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Default.Home),
    TWEAKS("Feature", Icons.Default.RocketLaunch),
    VISUAL("Visual", Icons.Default.Bolt),
    LIBRARY("Library", Icons.Default.SportsEsports),
    MONITOR("SensiUp", Icons.Default.AspectRatio),
    SETTINGS("Profil", Icons.Default.Person),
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
        var updateInfo by remember { mutableStateOf<com.lipp.tools.util.UpdateInfo?>(null) }
        var checked by remember { mutableStateOf(false) }
        androidx.compose.runtime.LaunchedEffect(Unit) {
            updateInfo = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                UpdateManager.fetch()
            }
            checked = true
        }
        if (!checked) {
            androidx.compose.material3.Surface(androidx.compose.ui.Modifier.fillMaxSize(), color = androidx.compose.ui.graphics.Color.Black) {
                androidx.compose.foundation.layout.Box(androidx.compose.ui.Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                    androidx.compose.material3.CircularProgressIndicator(color = androidx.compose.ui.graphics.Color(0xFF2196F3))
                }
            }
            return@setContent
        }
        val info = updateInfo
        val prefs = com.lipp.tools.util.Prefs(this)
        val isDev = prefs.licenseRole == "DEVELOPER" || com.lipp.tools.util.License.isDeveloper(prefs.licenseKey)
        if (info != null && info.maintenance && !isDev) {
            androidx.compose.material3.Surface(androidx.compose.ui.Modifier.fillMaxSize(), color = androidx.compose.ui.graphics.Color.Black) {
                androidx.compose.foundation.layout.Column(
                    androidx.compose.ui.Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                    horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
                ) {
                    androidx.compose.material3.Text("MAINTENANCE", color = androidx.compose.ui.graphics.Color(0xFF2196F3), fontSize = 22.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                    androidx.compose.foundation.layout.Spacer(androidx.compose.ui.Modifier.height(12.dp))
                    androidx.compose.material3.Text(info.message.ifBlank { "Server sedang maintenance, coba lagi nanti." }, color = androidx.compose.ui.graphics.Color.White, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
            }
            return@setContent
        }
        val currentVer = try {
            packageManager.getPackageInfo(packageName, 0).versionCode
        } catch (_: Throwable) { 0 }
        if (info != null && info.latestVersion > currentVer) {
            androidx.compose.material3.Surface(androidx.compose.ui.Modifier.fillMaxSize(), color = androidx.compose.ui.graphics.Color.Black) {
                androidx.compose.foundation.layout.Column(
                    androidx.compose.ui.Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                    horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
                ) {
                    androidx.compose.material3.Text("UPDATE TERSEDIA", color = androidx.compose.ui.graphics.Color(0xFF2196F3), fontSize = 22.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                    androidx.compose.foundation.layout.Spacer(androidx.compose.ui.Modifier.height(12.dp))
                    androidx.compose.material3.Text(info.message.ifBlank { "Versi baru tersedia." }, color = androidx.compose.ui.graphics.Color.White, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    androidx.compose.foundation.layout.Spacer(androidx.compose.ui.Modifier.height(20.dp))
                    androidx.compose.material3.Button(onClick = {
                        val i = Intent(Intent.ACTION_VIEW, Uri.parse(info.apkUrl))
                        startActivity(i)
                    }) { androidx.compose.material3.Text("DOWNLOAD UPDATE") }
                }
            }
            return@setContent
        }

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
                                Tab.HOME -> HomeScreen()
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
        Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.verticalGradient(listOf(Color(0x33FFFFFF), Color(0x11FFFFFF), Color(0x05FFFFFF))))
            .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(24.dp))
            .background(Color(0xCC0E1016))
            .padding(vertical = 6.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            tabs.forEach { t ->
                val active = t == current
                val scale by androidx.compose.animation.core.animateFloatAsState(
                    if (active) 1.15f else 0.92f,
                    androidx.compose.animation.core.spring(dampingRatio = 0.55f, stiffness = 500f)
                )
                val bgAlpha by androidx.compose.animation.core.animateFloatAsState(if (active) 1f else 0f)
                Column(
                    Modifier.weight(1f)
                        .clickable { onSelect(t) }
                        .padding(vertical = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        Modifier.graphicsLayer {
                            scaleX = scale; scaleY = scale
                        }
                        .clip(RoundedCornerShape(50))
                        .background(LippBlue.copy(0.15f * bgAlpha))
                        .border(1.dp, LippBlue.copy(0.4f * bgAlpha), RoundedCornerShape(50))
                        .padding(horizontal = if (active) 10.dp else 6.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(t.icon, null, tint = if (active) LippBlue else LippDim,
                            modifier = Modifier.size(if (active) 24.dp else 20.dp))
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(t.label, color = if (active) LippBlue else LippDim,
                        fontSize = 8.5.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
                }
            }
        }
    }
}