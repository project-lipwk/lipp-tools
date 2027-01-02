package com.novax.pro.ui

import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novax.pro.shizuku.ShizukuManager
import com.novax.pro.util.KeyRole
import com.novax.pro.util.License
import com.novax.pro.util.Prefs
import kotlinx.coroutines.delay

@Composable
fun SettingsScreen(onLogout: () -> Unit = {}) {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    var alive by remember { mutableStateOf(ShizukuManager.isAlive()) }
    var granted by remember { mutableStateOf(ShizukuManager.isGranted()) }
    var tick by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            alive = ShizukuManager.isAlive()
            granted = ShizukuManager.isGranted()
            tick++
            delay(1000)
        }
    }

    val keyData = remember(tick, prefs.licenseKey) {
        if (prefs.licenseKey.isNotEmpty()) License.lookup(ctx, prefs.licenseKey) else null
    }
    val keyStr = prefs.licenseKey.ifEmpty { "—" }
    val idStr = keyData?.id?.ifEmpty { "—" } ?: "—"
    val roleStr = (keyData?.role?.name ?: prefs.licenseRole.ifEmpty { "MEMBER" })
    val expiryText = remember(tick, prefs.licenseExpiry, prefs.licenseKey) {
        when {
            prefs.licenseKey.isEmpty() -> "—"
            prefs.licenseExpiry == Long.MAX_VALUE -> "Lifetime"
            else -> License.formatRemaining(prefs.licenseExpiry)
        }
    }
    val licenseLabel = when {
        prefs.licenseKey.isEmpty() -> "—"
        prefs.licenseExpiry == Long.MAX_VALUE -> "PERMANEN"
        prefs.licenseExpiry <= System.currentTimeMillis() -> "EXPIRED"
        else -> "AKTIF"
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {

                // Header ala Nova X (logo + nama + versi + chip ID)
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = com.novax.pro.R.drawable.ic_lipp),
                contentDescription = "Logo",
                modifier = Modifier.size(48.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("Nova X", color = LippText, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("V.1.1", color = LippDim, fontSize = 11.sp)
            }
            val idStr = (keyData?.id?.ifEmpty { "—" } ?: "—")
            Box(Modifier.clip(RoundedCornerShape(50)).background(Color(0xFF1E2028))
                .padding(horizontal = 12.dp, vertical = 6.dp)) {
                Text("ID: $idStr", color = LippText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        // ===== APLIKASI =====
        Text("Aplikasi", color = LippText, fontSize = 15.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
        ProfileBox {
            InfoRow2("Nama", "NOVAX PRO")
            Divider2()
            InfoRow2("Versi", "1.1")
            Divider2()
            InfoRow2("Paket", "com.novax.pro", mono = true)
            Divider2()
            InfoRow2("Developer", "NOVAX", sub = "Pembuat NovaX")
        }

        // ===== AKUN =====
        Text("Akun", color = LippText, fontSize = 15.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
        ProfileBox {
            InfoRow2("ID", idStr, mono = true)
            Divider2()
            InfoRow2("Key", if (keyStr.length > 10) keyStr.take(7) + "..." + keyStr.takeLast(4) else keyStr, mono = true)
            Divider2()
            InfoRow2("Expired", expiryText)
            Divider2()
            InfoRow2("License", licenseLabel, valueColor = if (licenseLabel == "PERMANEN") Color(0xFF4CAF50) else LippBlue)
        }

        // ===== LOGOUT =====
        Box(Modifier.fillMaxWidth().padding(16.dp, 12.dp)
            .clip(RoundedCornerShape(14.dp)).background(Color(0xFF2A1414))
            .clickable {
                prefs.licenseValid = false; prefs.licenseKey = ""; prefs.isAdmin = false
                prefs.rememberMe = false; prefs.licenseRole = "MEMBER"
                prefs.licenseExpiry = Long.MAX_VALUE
                onLogout()
            }.padding(14.dp), contentAlignment = Alignment.Center) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Logout, null, tint = Color.Red, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("LOGOUT / GANTI KEY", color = Color.Red, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }

        // ===== SHIZUKU =====
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(16.dp)).background(Color(0xFF14161C)).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp))
                .background(if (granted) Color(0xFF1B5E20) else if (alive) Color(0xFF3F51B5) else Color(0xFFB71C1C)),
                contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Android, null, tint = Color.White, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    when { granted -> "Shizuku is working"; alive -> "Shizuku permission not granted"; else -> "Shizuku is not running" },
                    color = LippText, fontSize = 14.sp, fontWeight = FontWeight.Bold
                )
                Text(
                    when { granted -> "All ADB features active"; alive -> "Tap GRANT"; else -> "Start Shizuku first" },
                    color = LippDim, fontSize = 11.sp
                )
            }
            if (alive && !granted) {
                Box(Modifier.clip(RoundedCornerShape(50)).background(LippBlue)
                    .clickable { ShizukuManager.requestPermission() }
                    .padding(horizontal = 14.dp, vertical = 8.dp)) {
                    Text("GRANT", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Text("NOVAX PRO 1.1", color = LippDim, fontSize = 11.sp, letterSpacing = 2.sp,
            modifier = Modifier.fillMaxWidth().padding(16.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

@Composable
private fun ProfileBox(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp)
        .clip(RoundedCornerShape(16.dp)).background(Color(0xFF14161C)).padding(vertical = 4.dp),
        content = content)
}

@Composable
private fun InfoRow2(label: String, value: String, sub: String? = null, mono: Boolean = false, valueColor: Color = LippText) {
    com.novax.pro.ui.BubbleAppear {
    Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = LippDim, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Column(horizontalAlignment = Alignment.End) {
            Text(value, color = valueColor, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                fontFamily = if (mono) FontFamily.Monospace else null)
            if (sub != null) Text(sub, color = LippDim, fontSize = 10.sp)
        }
    }
}
}

@Composable
private fun Divider2() {
    val LippBlue = LocalAccent.current
    Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x22FFFFFF)))
}
