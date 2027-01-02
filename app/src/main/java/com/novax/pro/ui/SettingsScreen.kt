package com.novax.pro.ui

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novax.pro.util.License
import com.novax.pro.util.Prefs

@Composable
fun SettingsScreen(onLogout: () -> Unit = {}) {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }

    val keyData = remember(prefs.licenseKey) {
        if (prefs.licenseKey.isNotEmpty()) License.lookup(ctx, prefs.licenseKey) else null
    }
    val keyStr = prefs.licenseKey.ifEmpty { "—" }
    val idStr = keyData?.id?.ifEmpty { "—" } ?: "—"
    val expiryText = when {
        prefs.licenseKey.isEmpty() -> "—"
        prefs.licenseExpiry == Long.MAX_VALUE -> "Lifetime"
        else -> License.formatRemaining(prefs.licenseExpiry)
    }
    val licenseLabel = when {
        prefs.licenseKey.isEmpty() -> "—"
        prefs.licenseExpiry == Long.MAX_VALUE -> "PERMANEN"
        prefs.licenseExpiry <= System.currentTimeMillis() -> "EXPIRED"
        else -> "AKTIF"
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
        TopHeader()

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

        // Logout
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

        Text("NOVAX PRO 1.1", color = LippDim, fontSize = 11.sp, letterSpacing = 2.sp,
            modifier = Modifier.fillMaxWidth().padding(16.dp), textAlign = TextAlign.Center)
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
    Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = LippDim, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Column(horizontalAlignment = Alignment.End) {
            Text(value, color = valueColor, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                fontFamily = if (mono) FontFamily.Monospace else null)
            if (sub != null) Text(sub, color = LippDim, fontSize = 10.sp)
        }
    }
}

@Composable
private fun Divider2() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x22FFFFFF)))
}
