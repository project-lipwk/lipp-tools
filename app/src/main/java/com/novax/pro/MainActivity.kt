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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novax.pro.service.OverlayService
import com.novax.pro.shizuku.ShizukuManager
import com.novax.pro.ui.*
import com.novax.pro.util.Permissions
import com.novax.pro.util.Prefs
import com.novax.pro.util.UpdateManager
import kotlin.math.absoluteValue
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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
        setContent {
            var updateInfo by remember { mutableStateOf<com.novax.pro.util.UpdateInfo?>(null) }
            var checked by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                updateInfo = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    UpdateManager.fetch()
                }
                checked = true
            }
            if (!checked) {
                Surface(Modifier.fillMaxSize(), color = Color.Black) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFF2196F3))
                    }
                }
                return@setContent
            }
            val prefs = Prefs(this)
            val isDev = prefs.licenseRole == "DEVELOPER" || com.novax.pro.util.License.isDeveloper(prefs.licenseKey)
            val info = updateInfo
            if (info != null && info.maintenance && !isDev) {
                Surface(Modifier.fillMaxSize(), color = Color.Black) {
                    Column(Modifier.fillMaxSize().padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("MAINTENANCE", color = Color(0xFF2196F3), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        Text(info.message.ifBlank { "Server maintenance." }, color = Color.White)
                    }
                }
                return@setContent
            }
            val currentVer = try { packageManager.getPackageInfo(packageName, 0).versionCode } catch (_: Throwable) { 0 }
            if (info != null && info.latestVersion > currentVer) {
                Surface(Modifier.fillMaxSize(), color = Color.Black) {
                    Column(Modifier.fillMaxSize().padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("UPDATE TERSEDIA", color = Color(0xFF2196F3), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        Text(info.message.ifBlank { "Versi baru tersedia." }, color = Color.White)
                        Spacer(Modifier.height(20.dp))
                        Button(onClick = { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(info.apkUrl))) }) {
                            Text("DOWNLOAD UPDATE")
                        }
                    }
                }
                return@setContent
            }
            LippTheme {
                var licensed by remember {
                    mutableStateOf(prefs.licenseValid && System.currentTimeMillis() <= prefs.licenseExpiry)
                }
                var isAdmin by remember { mutableStateOf(prefs.isAdmin) }
                LaunchedEffect(licensed) {
                    if (!licensed) return@LaunchedEffect
                    while (true) {
                        delay(30_000)
                        if (System.currentTimeMillis() > prefs.licenseExpiry) {
                            prefs.licenseValid = false; prefs.rememberMe = false; prefs.isAdmin = false
                            licensed = false; break
                        }
                    }
                }
                if (!licensed) {
                    LicenseScreen(onValid = { _ -> licensed = true; isAdmin = prefs.isAdmin })
                } else {
                    var tab by remember { mutableStateOf(Tab.HOME) }
                    var showConsole by remember { mutableStateOf(false) }
                    val tabs = if (isAdmin) Tab.values().toList() else Tab.values().filter { it != Tab.ADMIN }
                    val pagerState = rememberPagerState(
                        initialPage = tabs.indexOf(tab).coerceAtLeast(0),
                        pageCount = { tabs.size }
                    )
                    val scope = rememberCoroutineScope()
                    val goToTab: (Tab) -> Unit = { newTab ->
                        val idx = tabs.indexOf(newTab)
                        if (idx >= 0) {
                            tab = newTab
                            scope.launch { pagerState.animateScrollToPage(idx, animationSpec = spring(dampingRatio = 0.92f, stiffness = 180f)) }
                        }
                    }
                    Column(Modifier.fillMaxSize().background(Color.Transparent)) {
                        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f), userScrollEnabled = false) { page ->
                            val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue
                            val slideX by animateFloatAsState(pageOffset * 100f * (if (pagerState.currentPage > page) 1f else -1f), tween(260), label = "slideX")
                            val pageAlpha by animateFloatAsState((1f - pageOffset * 0.5f).coerceIn(0.4f, 1f), tween(260), label = "pageAlpha")
                            Box(Modifier.fillMaxSize().graphicsLayer { translationX = slideX.dp.toPx(); alpha = pageAlpha }) {
                                when (tabs[page]) {
                                    Tab.HOME -> HomeScreen()
                                    Tab.TWEAKS -> TweaksScreen()
                                    Tab.LIBRARY -> GameLibraryScreen()
                                    Tab.SETTINGS -> SettingsScreen(onLogout = { licensed = false; isAdmin = false; tab = Tab.TWEAKS })
                                    Tab.ADMIN -> AdminScreen()
                                }
                            }
                        }
                        BottomBar(tab, tabs) { newTab -> goToTab(newTab) }
                    }
                    if (showConsole) {
                        com.novax.pro.ui.ConsoleDialog(onDismiss = { showConsole = false })
                    }
                    ConsoleFab(onClick = { showConsole = true })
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
            prefs.mouseTweaks = false; prefs.sensitivityDef = false; prefs.renderingGfx = false
            prefs.touchManager = false; prefs.surfaceFlinger = false
        }
    }
}

@Composable
fun BottomBar(current: Tab, tabs: List<Tab>, onSelect: (Tab) -> Unit) {
    val currentIdx = tabs.indexOf(current).coerceAtLeast(0)
    val accent = LocalAccent.current

    BoxWithConstraints(
        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        val tabWidth = maxWidth / tabs.size
        val pillX by androidx.compose.animation.core.animateDpAsState(
            targetValue = tabWidth * currentIdx,
            animationSpec = androidx.compose.animation.core.spring(
                dampingRatio = 0.85f, stiffness = 320f
            ),
            label = "pillX"
        )

        Box(
            Modifier.fillMaxWidth().height(56.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xCC0E1016))
                .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(20.dp))
        ) {
            // Pill indikator (glide)
            Box(
                Modifier.offset(x = pillX).width(tabWidth).height(56.dp)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(accent)
            )
            // Tab items
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                tabs.forEachIndexed { idx, t ->
                    val active = idx == currentIdx
                    val fg by animateColorAsState(
                        targetValue = if (active) Color(0xFF0E1016) else Color(0xFFB0B3C0),
                        animationSpec = tween(220), label = "fg"
                    )
                    var pressed by remember { mutableStateOf(false) }
                    val squish by animateFloatAsState(
                        targetValue = if (pressed) 0.88f else 1f,
                        animationSpec = spring(dampingRatio = 0.5f, stiffness = 800f),
                        label = "squish"
                    )
                    Box(
                        Modifier.weight(1f).fillMaxHeight()
                            .graphicsLayer { scaleX = squish; scaleY = squish }
                            .pointerInput(t) {
                                androidx.compose.foundation.gestures.detectTapGestures(
                                    onPress = { pressed = true; tryAwaitRelease(); pressed = false },
                                    onTap = { onSelect(t) }
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(t.icon, null, tint = fg, modifier = Modifier.size(20.dp))
                            if (active) {
                                Spacer(Modifier.width(4.dp))
                                Text(t.label, color = fg, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun ConsoleFab(onClick: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomEnd) {
        Box(Modifier.padding(end = 16.dp, bottom = 100.dp).size(52.dp).clip(RoundedCornerShape(50))
            .background(LocalAccent.current).clickable { onClick() }, contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Keyboard, null, tint = Color.White, modifier = Modifier.size(26.dp))
        }
    }
}
