package com.lipp.tools.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lipp.tools.util.KeyRole
import com.lipp.tools.util.License
import com.lipp.tools.util.Prefs

private const val WA_SELLER_NUMBER = "6288213825674"
private const val WA_SELLER_TEXT = "Halo, saya mau beli lisensi Nova X"

@Composable
fun LicenseScreen(onValid: (remember: Boolean) -> Unit) {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    var key by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var remember by remember { mutableStateOf(prefs.rememberMe) }
    var showKey by remember { mutableStateOf(false) }

    fun openWhatsApp() {
        val url = "https://wa.me/$WA_SELLER_NUMBER?text=" + Uri.encode(WA_SELLER_TEXT)
        try {
            ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
            Toast.makeText(ctx, "Gagal buka WhatsApp — install WhatsApp dulu", Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        Modifier.fillMaxSize().background(LippDark).padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("KEY LISENSI", color = LippBlue, fontSize = 22.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        
        // Device ID display + WA send
        Spacer(Modifier.height(12.dp))
        val devId = remember { com.lipp.tools.util.License.deviceId(ctx) }
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF14161C)).padding(12.dp)) {
            Text("DEVICE ID", color = LippDim, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text(devId, color = LippBlue, fontSize = 18.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Spacer(Modifier.height(8.dp))
            Box(Modifier.fillMaxWidth().height(40.dp).clip(RoundedCornerShape(50))
                .background(Color(0xFF232329)).clickable {
                    val wa = "https://wa.me/6288213825674?text=" + android.net.Uri.encode("Halo Developer, saya mau aktivasi lisensi Nova X.\nDevice ID saya: $devId")
                    ctx.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(wa)))
                }, contentAlignment = Alignment.Center) {
                Text("Kirim Device ID ke Developer", color = LippBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(20.dp))

        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF14161C))
                .border(1.dp, if (error != null) Color.Red else LippBlue.copy(0.4f), RoundedCornerShape(12.dp))
                .padding(horizontal = 14.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.weight(1f).padding(vertical = 10.dp)) {
                BasicTextField(
                    value = key,
                    onValueChange = { key = it.uppercase(); error = null },
                    singleLine = true,
                    visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                    textStyle = TextStyle(color = LippText, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
                    cursorBrush = SolidColor(LippBlue),
                    modifier = Modifier.fillMaxWidth(),
                    decorationBox = { inner ->
                        if (key.isEmpty()) Text("LIPPX-XXXX-XXXX-XXXX", color = LippDim, fontSize = 16.sp,
                            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                        inner()
                    }
                )
            }
            IconButton(onClick = { showKey = !showKey }, modifier = Modifier.size(40.dp)) {
                Icon(
                    imageVector = if (showKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    contentDescription = if (showKey) "Sembunyikan key" else "Tampilkan key",
                    tint = LippBlue
                )
            }
        }

        error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = Color.Red, fontSize = 12.sp)
        }
        Spacer(Modifier.height(16.dp))

        Box(
            Modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(50))
                .background(Brush.horizontalGradient(listOf(LippBlue, LippBlueDark)))
                .clickable {
                    val k = key.trim().uppercase()
                    if (k.isEmpty()) { error = "Key kosong"; return@clickable }
                    if (License.isValid(ctx, k) && License.isDeviceAllowed(ctx, k)) {
                        val role = License.roleOf(ctx, k) ?: KeyRole.MEMBER
                        val exp = License.expiryOf(ctx, k) ?: Long.MAX_VALUE
                        val keyId = License.lookup(ctx, k)?.id ?: ""
                        prefs.licenseKey = k
                        prefs.licenseId = keyId
                        prefs.licenseValid = remember
                        prefs.rememberMe = remember
                        prefs.licenseRole = role.name
                        prefs.licenseExpiry = exp
                        prefs.isAdmin = role != KeyRole.MEMBER
                        onValid(remember)
                    } else {
                        val role = License.roleOf(ctx, k)
                        error = if (role != null) "Key kadaluarsa" else "Key tidak valid"
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Text("LANJUTKAN", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp, letterSpacing = 1.sp)
        }

        Spacer(Modifier.height(12.dp))

        Box(
            Modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(50))
                .background(Color(0xFF232329))
                .border(1.dp, LippBlue.copy(0.5f), RoundedCornerShape(50))
                .clickable { openWhatsApp() },
            contentAlignment = Alignment.Center
        ) {
            Text("DAPATKAN LISENSI", color = LippBlue, fontWeight = FontWeight.Bold, fontSize = 15.sp, letterSpacing = 1.sp)
        }

        Spacer(Modifier.height(14.dp))

        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF14161C))
                .clickable { remember = !remember }
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(22.dp).clip(RoundedCornerShape(4.dp))
                    .background(if (remember) LippBlue else Color.Transparent)
                    .border(2.dp, LippBlue, RoundedCornerShape(4.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (remember) Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("Ingat Saya", color = LippText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text("Tidak perlu masukkan key lagi saat buka app", color = LippDim, fontSize = 10.sp)
            }
        }

        Spacer(Modifier.height(14.dp))
        Text(
            "Belum punya Token Lisensi? Tap DAPATKAN LISENSI untuk chat admin via WhatsApp di +62 882-1382-5674 dan beli key resmi Nova X.",
            color = LippDim, fontSize = 11.sp, lineHeight = 15.sp, textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(24.dp))
        Box(
            Modifier.size(120.dp).clip(RoundedCornerShape(24.dp))
                .background(Brush.verticalGradient(listOf(Color(0x22FFFFFF), Color(0x05FFFFFF))))
                .border(1.dp, LippBlue.copy(0.4f), RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("NX", color = LippBlue, fontSize = 48.sp, fontWeight = FontWeight.Black)
        }
    }
}
