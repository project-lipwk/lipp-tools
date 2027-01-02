package com.novax.pro

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material3.Icon
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import kotlin.math.absoluteValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novax.pro.service.OverlayService
import com.novax.pro.shizuku.ShizukuManager
import com.novax.pro.ui.*
import com.novax.pro.util.Permissions
import com.novax.pro.util.KeyRole
import com.novax.pro.util.Prefs
import com.novax.pro.util.UpdateManager
import kotlinx.coroutines.delay



enum class Tab(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Default.Home),
    TWEAKS("Optimasi", Icons.Default.Tune),
    LIBRARY("Library", Icons.Default.SportsEsports),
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
        var updateInfo by remember { mutableStateOf<com.novax.pro.util.UpdateInfo?>(null) }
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
                    androidx.compose.material3.CircularProgressIndicator(color = LippBlue)
                }
            }
            return@setContent
        }
        val info = updateInfo
        val prefs = com.novax.pro.util.Prefs(this)
        val isDev = prefs.licenseRole == "DEVELOPER" || com.novax.pro.util.License.isDeveloper(prefs.licenseKey)
        if (info != null && info.maintenance && !isDev) {
            androidx.compose.material3.Surface(androidx.compose.ui.Modifier.fillMaxSize(), color = androidx.compose.ui.graphics.Color.Black) {
                androidx.compose.foundation.layout.Column(
                    androidx.compose.ui.Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                    horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
                ) {
                    androidx.compose.material3.Text("MAINTENANCE", color = LippBlue, fontSize = 22.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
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
                    androidx.compose.material3.Text("UPDATE TERSEDIA", color = LippBlue, fontSize = 22.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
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
                    var tab by remember { mutableStateOf(Tab.HOME) }
                    var showConsole by remember { mutableStateOf(false) }
                    val tabs = if (isAdmin) Tab.values().toList() else Tab.values().filter { it != Tab.ADMIN }
                    val pagerState = androidx.compose.foundation.pager.rememberPagerState(
                        initialPage = tabs.indexOf(tab).coerceAtLeast(0),
                        pageCount = { tabs.size }
                    )
                    val scope = rememberCoroutineScope()
                    // Sinkronisasi: pager → tab (saat swipe di konten)
                    LaunchedEffect(pagerState.currentPage) {
                        val idx = pagerState.currentPage
                        if (idx in tabs.indices && tabs[idx] != tab) {
                            tab = tabs[idx]
                        }
                    }
                    // Sinkronisasi: tab → pager (saat klik bottom nav)
                    LaunchedEffect(tab) {
                        val idx = tabs.indexOf(tab)
                        if (idx >= 0 && pagerState.currentPage != idx) {
                            pagerState.animateScrollToPage(
                            page = idx,
                            animationSpec = androidx.compose.animation.core.spring(
                                dampingRatio = 0.92f,
                                stiffness = 180f,
                                visibilityThreshold = null
                            )
                        )
                        }
                    }
                    fun goToTab(newTab: Tab) {
                        val idx = tabs.indexOf(newTab)
                        if (idx < 0) return
                        tab = newTab
                        scope.launch {
                            // Paksa animasi selalu jalan (bukan skip kalau page sama)
                            pagerState.animateScrollToPage(
                                page = idx,
                                animationSpec = androidx.compose.animation.core.spring(
                                    dampingRatio = 0.92f,
                                    stiffness = 180f
                                )
                            )
                        }
                    }
                    }
                    }
                    Column(Modifier.fillMaxSize().background(Color.Transparent)) {
                        androidx.compose.foundation.pager.HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.weight(1f),
                            userScrollEnabled = false
                        ) { page ->
                            val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue
                            val pageScale by androidx.compose.animation.core.animateFloatAsState(
                                targetValue = (1f - pageOffset * 0.08f).coerceIn(0.92f, 1f),
                                animationSpec = androidx.compose.animation.core.tween(280), label = "pageScale"
                            )
                            val pageAlpha by androidx.compose.animation.core.animateFloatAsState(
                                targetValue = (1f - pageOffset * 0.5f).coerceIn(0.5f, 1f),
                                animationSpec = androidx.compose.animation.core.tween(280), label = "pageAlpha"
                            )
                            androidx.compose.foundation.layout.Box(
                                Modifier.fillMaxSize()
                            ) {
                            // Slide dari kanan ke kiri
                            val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue
                            val slideX by androidx.compose.animation.core.animateFloatAsState(
                                targetValue = pageOffset * 100f * (if (pagerState.currentPage > page) 1f else -1f),
                                animationSpec = androidx.compose.animation.core.tween(260),
                                label = "slideX"
                            )
                            val pageAlpha by androidx.compose.animation.core.animateFloatAsState(
                                targetValue = (1f - pageOffset * 0.5f).coerceIn(0.4f, 1f),
                                animationSpec = androidx.compose.animation.core.tween(260), label = "pageAlpha"
                            )
                            androidx.compose.foundation.layout.Box(
                                Modifier.fillMaxSize().graphicsLayer {
                                    translationX = slideX.dp.toPx()
                                    alpha = pageAlpha
                                }
                            ) {
                            when (tabs[page]) {
                                Tab.HOME -> HomeScreen()
                                Tab.TWEAKS -> TweaksScreen()
                                Tab.LIBRARY -> GameLibraryScreen()
                                Tab.SETTINGS -> SettingsScreen(onLogout = {
                                    licensed = false
                                    isAdmin = false
                                    tab = Tab.TWEAKS
                                })
                                Tab.ADMIN -> AdminScreen()
                            }
                        }
                        BottomBar(tab, tabs) { newTab ->
                            goToTab(newTab)
                        }
                    }
                    // FAB Console Shell — bulat, pojok kanan bawah
                    if (true) {
                        Box(
                            Modifier.fillMaxSize(),
                            contentAlignment = Alignment.BottomEnd
                        ) {
                            Box(
                                Modifier.padding(end = 16.dp, bottom = 100.dp)
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(LocalAccent.current)
                                    .clickable { showConsole = true },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Keyboard, null, tint = Color.White, modifier = Modifier.size(26.dp))
                            }
                        }
                    }
                    if (showConsole) {
                        com.novax.pro.ui.ConsoleDialog(onDismiss = { showConsole = false })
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
    val currentIdx = tabs.indexOf(current).coerceAtLeast(0)
    val accent = com.novax.pro.ui.LocalAccent.current

    Box(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(50))
            .background(Color(0xCC0E1016))
            .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(50))
            .padding(6.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            tabs.forEachIndexed { idx, t ->
                val active = idx == currentIdx
                // Animasi smooth: scale + warna (weight tetap 1f biar gak lag)
                val bgColor by androidx.compose.animation.animateColorAsState(
                    targetValue = if (active) accent else Color.Transparent,
                    animationSpec = androidx.compose.animation.core.tween(320), label = "bg"
                )
                val fgColor by androidx.compose.animation.animateColorAsState(
                    targetValue = if (active) Color(0xFF0E1016) else Color(0xFFB0B3C0),
                    animationSpec = androidx.compose.animation.core.tween(320), label = "fg"
                )
                val scale by androidx.compose.animation.core.animateFloatAsState(
                    targetValue = if (active) 1.02f else 0.97f,
                    animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.95f, stiffness = 200f), label = "sc"
                )
                Box(
                    Modifier.weight(if (active) 1.35f else 1f)
                        .clip(RoundedCornerShape(50))
                        .background(bgColor)
                        .clickable { onSelect(t) }
                        .padding(horizontal = 6.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(Modifier.graphicsLayer { scaleX = scale; scaleY = scale }) {
                            Icon(t.icon, null, tint = fgColor,
                                modifier = Modifier.size(if (active) 20.dp else 18.dp))
                        }
                        if (active) {
                            Spacer(Modifier.width(6.dp))
                            Text(t.label, color = fgColor,
                                fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}
