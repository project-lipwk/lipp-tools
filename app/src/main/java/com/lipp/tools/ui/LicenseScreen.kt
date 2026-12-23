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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lipp.tools.util.License
import com.lipp.tools.util.Prefs

@Composable
fun LicenseScreen(onValid: () -> Unit) {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    var key by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier.fillMaxSize().background(LippDark).padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("KEY LISENSI", color = LippBlue, fontSize = 22.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Spacer(Modifier.height(20.dp))

        Box(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF14161C))
                .border(1.dp, if (error != null) Color.Red else LippBlue.copy(0.4f), RoundedCornerShape(12.dp))
                .padding(horizontal = 14.dp, vertical = 14.dp)
        ) {
            BasicTextField(
                value = key,
                onValueChange = { key = it.uppercase(); error = null },
                singleLine = true,
                textStyle = TextStyle(color = LippText, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
                cursorBrush = SolidColor(LippBlue),
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { inner ->
                    if (key.isEmpty()) Text("LIPP-XXXX-XXXX-XXXX", color = LippDim, fontSize = 16.sp,
                        textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    inner()
                }
            )
        }
        error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = Color.Red, fontSize = 12.sp)
        }
        Spacer(Modifier.height(16.dp))

        // LANJUTKAN
        Box(
            Modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(50))
                .background(Brush.horizontalGradient(listOf(LippBlue, LippBlueDark)))
                .clickable {
                    val k = key.trim().uppercase()
                    if (k.isEmpty()) { error = "Key kosong"; return@clickable }
                    if (License.isValid(ctx, k)) {
                        prefs.licenseKey = k
                        prefs.licenseValid = true
                        if (License.isAdmin(k)) prefs.isAdmin = true
                        onValid()
                    } else {
                        error = "Key tidak valid"
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Text("LANJUTKAN", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp, letterSpacing = 1.sp)
        }

        Spacer(Modifier.height(12.dp))

        // DAPATKAN LISENSI
        Box(
            Modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(50))
                .background(Color(0xFF232329))
                .border(1.dp, LippBlue.copy(0.5f), RoundedCornerShape(50))
                .clickable {
                    try {
                        ctx.startActivity(Intent(Intent.ACTION_VIEW,
                            Uri.parse("https://whatsapp.com/channel/0029VbEBvG40gcfGA4uPnM2U"))
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    } catch (_: Exception) {
                        Toast.makeText(ctx, "Gagal buka channel", Toast.LENGTH_SHORT).show()
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Text("DAPATKAN LISENSI", color = LippBlue, fontWeight = FontWeight.Bold, fontSize = 15.sp, letterSpacing = 1.sp)
        }

        Spacer(Modifier.height(16.dp))
        Text(
            "Belum punya Token Lisensi? Dapatkan Token Lisensi resmi melalui website DX GET KEY atau hubungi admin di channel WhatsApp.",
            color = LippDim, fontSize = 11.sp, lineHeight = 15.sp, textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(24.dp))
        Box(
            Modifier.size(120.dp).clip(RoundedCornerShape(24.dp))
                .background(Brush.verticalGradient(listOf(Color(0x22FFFFFF), Color(0x05FFFFFF))))
                .border(1.dp, LippBlue.copy(0.4f), RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("LP", color = LippBlue, fontSize = 48.sp, fontWeight = FontWeight.Black)
        }
    }
}
