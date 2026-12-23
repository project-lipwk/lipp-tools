package com.lipp.tools.ui

import android.content.Intent
import android.net.Uri
import android.os.Build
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lipp.tools.shizuku.ShizukuManager
import com.lipp.tools.util.Prefs

@Composable
fun SettingsScreen() {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    var alive by remember { mutableStateOf(ShizukuManager.isAlive()) }
    var granted by remember { mutableStateOf(ShizukuManager.isGranted()) }
    var showAdmin by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            alive = ShizukuManager.isAlive()
            granted = ShizukuManager.isGranted()
            kotlinx.coroutines.delay(2000)
        }
    }

    if (showAdmin) {
        AdminScreen(onBack = { showAdmin = false })
        return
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

        // Admin panel button
        if (prefs.isAdmin) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
                .glassCard().clickable { showAdmin = true }.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(LippBlue.copy(0.2f)),
                    contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.AdminPanelSettings, null, tint = LippBlue, modifier = Modifier.size(24.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Admin Panel", color = LippBlue, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("Generate & kelola license key", color = LippDim, fontSize = 11.sp)
                }
                Icon(Icons.Default.ChevronRight, null, tint = LippDim)
            }
        }

        SectionTitle("Profile")
        InfoRow("Lisensi:", if (prefs.isAdmin) "ADMIN" else if (prefs.licenseValid) "Aktif" else "Belum", Icons.Default.Key)
        InfoRow("Key:", prefs.licenseKey.ifEmpty { "-" }, Icons.Default.VpnKey)

        SectionTitle("Device Specification")
        InfoRow("Phone:", "${Build.MANUFACTURER} ${Build.MODEL}", Icons.Default.PhoneAndroid)
        InfoRow("Android:", "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})", Icons.Default.Android)
        InfoRow("Resolution:", "${ctx.resources.displayMetrics.widthPixels} x ${ctx.resources.displayMetrics.heightPixels} @ ${ctx.resources.displayMetrics.densityDpi}dpi", Icons.Default.AspectRatio)
        InfoRow("ABI & Kernel:", "${Build.SUPPORTED_ABIS.firstOrNull() ?: "—"}", Icons.Default.Memory)

        SectionTitle("Social media")
        SocialCard("Join WhatsApp Channel", "Dapatkan update, berita, dan pengumuman terbaru.", Icons.Default.Chat) {
            ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://whatsapp.com/channel/0029VbEBvG40gcfGA4uPnM2U")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
        SocialCard("Follow Tiktok", "Ikuti tiktok resmi kami untuk update terbaru.", Icons.Default.MusicNote) {
            ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://tiktok.com/")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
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
