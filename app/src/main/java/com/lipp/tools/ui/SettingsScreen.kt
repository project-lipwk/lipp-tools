package com.lipp.tools.ui

import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.Image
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lipp.tools.R
import com.lipp.tools.shizuku.ShizukuManager
import com.lipp.tools.util.KeyRole
import com.lipp.tools.util.License
import com.lipp.tools.util.Prefs
import kotlinx.coroutines.delay

private const val WA_CHANNEL_URL = "https://whatsapp.com/channel/0029Vb9L9woEFeXu7d70b50X"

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

    val roleStr = prefs.licenseRole.ifEmpty {
        if (prefs.isAdmin) "ADMIN" else "MEMBER"
    }
    val roleIcon = when (roleStr.uppercase()) {
        "DEVELOPER" -> Icons.Default.Code
        "ADMIN" -> Icons.Default.AdminPanelSettings
        else -> Icons.Default.Person
    }
    val expiryText = remember(tick, prefs.licenseValid, prefs.licenseExpiry, prefs.licenseKey) {
        when {
            prefs.licenseKey.isEmpty() -> "—"
            prefs.licenseExpiry == Long.MAX_VALUE -> "Permanen"
            prefs.licenseExpiry - System.currentTimeMillis() <= 3600_000L -> License.formatRemaining(prefs.licenseExpiry) + " · EXPIRING"
            else -> License.formatRemaining(prefs.licenseExpiry)
        }
    }
    val expiryIcon = when {
        prefs.licenseKey.isEmpty() -> Icons.Default.HelpOutline
        prefs.licenseExpiry == Long.MAX_VALUE -> Icons.Default.AllInclusive
        prefs.licenseExpiry <= System.currentTimeMillis() -> Icons.Default.Warning
        else -> Icons.Default.Timer
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        TopHeader()

        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.verticalGradient(listOf(Color(0x22FFFFFF), Color(0x05FFFFFF))))
            .background(Color(0xCC16181F))
            .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp))
                .background(if (granted) Color(0xFF1B5E20) else if (alive) Color(0xFF3F51B5) else Color(0xFFB71C1C)),
                contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Android, null, tint = Color.White, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    when { granted -> "Shizuku berfungsi"; alive -> "Izin Shizuku belum"; else -> "Shizuku tidak jalan" },
                    color = LippText, fontSize = 16.sp, fontWeight = FontWeight.Bold
                )
                Text(
                    when { granted -> "Semua fitur ADB aktif"; alive -> "Tap IZIN"; else -> "Start Shizuku dulu" },
                    color = LippDim, fontSize = 11.sp
                )
            }
            if (alive && !granted) {
                Box(Modifier.clip(RoundedCornerShape(50)).background(LippBlue)
                    .clickable { ShizukuManager.requestPermission() }
                    .padding(horizontal = 14.dp, vertical = 8.dp)) {
                    Text("IZIN", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        SectionTitle("Profile")
        InfoRow("Role:", roleStr, roleIcon)
        InfoRow("Expired remaining:", expiryText, expiryIcon)
        InfoRow("Key:", prefs.licenseKey.ifEmpty { "-" }, Icons.Default.VpnKey)
        InfoRow("Key ID:", prefs.licenseId.ifEmpty { "—" }, Icons.Default.Tag)

        Box(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF2A1414))
                .clickable {
                    prefs.licenseValid = false
                    prefs.licenseKey = ""
                    prefs.isAdmin = false
                    prefs.rememberMe = false
                    prefs.licenseRole = "MEMBER"
                    prefs.licenseExpiry = Long.MAX_VALUE
                    onLogout()
                }.padding(14.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Logout, null, tint = Color.Red, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("LOGOUT / GANTI KEY", color = Color.Red, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }

        SectionTitle("Device Specification")
        InfoRow("Phone:", "${Build.MANUFACTURER} ${Build.MODEL}", Icons.Default.PhoneAndroid)
        InfoRow("Android:", "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})", Icons.Default.Android)
        InfoRow("Resolution:", "${ctx.resources.displayMetrics.widthPixels} x ${ctx.resources.displayMetrics.heightPixels} @ ${ctx.resources.displayMetrics.densityDpi}dpi", Icons.Default.AspectRatio)
        InfoRow("ABI & Kernel:", "${Build.SUPPORTED_ABIS.firstOrNull() ?: "—"}", Icons.Default.Memory)

        SectionTitle("Social media")
        SocialCardImage(
            title = "Join WhatsApp Channel",
            sub = "Dapatkan update, berita, dan pengumuman terbaru.",
            iconRes = R.drawable.ic_whatsapp
        ) {
            ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(WA_CHANNEL_URL))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
        SocialCard("Follow Tiktok", "Ikuti tiktok resmi kami untuk update terbaru.", Icons.Default.MusicNote) {
            ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://tiktok.com/"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable fun SectionTitle(t: String) {
    Text(t, color = LippText, fontSize = 15.sp, fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
}

@Composable fun SocialCard(title: String, sub: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
        .glassSoft().clickable(onClick = onClick).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFF0E0E12)),
            contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = LippBlue, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, color = LippText, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(sub, color = LippDim, fontSize = 11.sp, lineHeight = 15.sp)
        }
    }
}

@Composable fun SocialCardImage(title: String, sub: String, iconRes: Int, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
        .glassSoft().clickable(onClick = onClick).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFF0E0E12)),
            contentAlignment = Alignment.Center) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = "WhatsApp",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, color = LippText, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(sub, color = LippDim, fontSize = 11.sp, lineHeight = 15.sp)
        }
    }
}
