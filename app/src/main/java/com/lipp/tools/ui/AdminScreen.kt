package com.lipp.tools.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lipp.tools.util.License
import com.lipp.tools.util.Prefs

@Composable
fun AdminScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    var keys by remember { mutableStateOf(prefs.generatedKeys.toList().sorted()) }
    var latest by remember { mutableStateOf<String?>(null) }

    fun copy(text: String) {
        val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("key", text))
        Toast.makeText(ctx, "Key copied: $text", Toast.LENGTH_SHORT).show()
    }

    Column(Modifier.fillMaxSize().background(LippDark).verticalScroll(rememberScrollState()).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, null, tint = LippText)
            }
            Column {
                Text("ADMIN PANEL", color = LippBlue, fontSize = 12.sp, letterSpacing = 3.sp)
                Text("License Generator", color = LippText, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(16.dp))

        // info
        Column(Modifier.fillMaxWidth().glassCard().padding(14.dp)) {
            Text("Admin key: aktif", color = LippBlue, fontWeight = FontWeight.Bold)
            Text("Total key ter-generate: ${keys.size}", color = LippDim, fontSize = 12.sp)
            Text("Key yang di-generate berlaku di HP ini (offline). Share ke pembeli.",
                color = LippDim, fontSize = 11.sp, lineHeight = 15.sp)
        }

        Spacer(Modifier.height(14.dp))

        // generate button
        Box(
            Modifier.fillMaxWidth().height(54.dp).clip(RoundedCornerShape(50)).background(LippBlue)
                .clickable {
                    val k = License.generateKey()
                    License.addGeneratedKey(ctx, k)
                    keys = prefs.generatedKeys.toList().sorted()
                    latest = k
                    copy(k)
                },
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Add, null, tint = Color.White)
                Spacer(Modifier.width(8.dp))
                Text("GENERATE KEY", color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
        }

        latest?.let {
            Spacer(Modifier.height(12.dp))
            Column(Modifier.fillMaxWidth().glassSoft().padding(14.dp)) {
                Text("Key baru:", color = LippDim, fontSize = 11.sp)
                Spacer(Modifier.height(4.dp))
                Text(it, color = LippBlue, fontSize = 18.sp, fontWeight = FontWeight.Black)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.clip(RoundedCornerShape(50)).background(Color(0xFF232329))
                        .clickable { copy(it) }.padding(horizontal = 14.dp, vertical = 8.dp)) {
                        Text("Copy", color = LippText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(Modifier.clip(RoundedCornerShape(50)).background(LippBlue)
                        .clickable {
                            val share = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "License Lipp Tools: $it")
                            }
                            ctx.startActivity(Intent.createChooser(share, "Share key"))
                        }.padding(horizontal = 14.dp, vertical = 8.dp)) {
                        Text("Share", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        Text("GENERATED KEYS (${keys.size})", color = LippDim, fontSize = 11.sp, letterSpacing = 2.sp)
        Spacer(Modifier.height(8.dp))

        if (keys.isEmpty()) {
            Text("Belum ada key yang di-generate", color = LippDim, fontSize = 12.sp)
        } else {
            keys.forEach { k ->
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(10.dp)).background(Color(0xFF14161C))
                        .clickable { copy(k) }.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(k, color = LippText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("Tap buat copy", color = LippDim, fontSize = 10.sp)
                    }
                    Box(Modifier.clip(RoundedCornerShape(50)).background(Color(0x33FF0000))
                        .clickable {
                            License.removeGeneratedKey(ctx, k)
                            keys = prefs.generatedKeys.toList().sorted()
                        }.padding(horizontal = 10.dp, vertical = 6.dp)) {
                        Icon(Icons.Default.Delete, null, tint = Color.Red, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
