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
import com.lipp.tools.util.KeyRole
import com.lipp.tools.util.License
import com.lipp.tools.util.Prefs

@Composable
fun AdminScreen() {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    var keys by remember { mutableStateOf(License.allGenerated(ctx)) }
    var latest by remember { mutableStateOf<Pair<String, String>?>(null) } // (raw key, entry)
    var role by remember { mutableStateOf(KeyRole.MEMBER) }
    var duration by remember { mutableStateOf<Int?>(null) } // null = permanen

    fun copy(text: String) {
        val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("key", text))
        Toast.makeText(ctx, "Key copied: $text", Toast.LENGTH_SHORT).show()
    }

    Column(Modifier.fillMaxSize().background(LippDark).verticalScroll(rememberScrollState()).padding(16.dp)) {
        Column {
            Text("ADMIN PANEL", color = LippBlue, fontSize = 12.sp, letterSpacing = 3.sp)
            Text("License Generator", color = LippText, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(16.dp))

        Column(Modifier.fillMaxWidth().glassCard().padding(14.dp)) {
            Text("Admin key: aktif", color = LippBlue, fontWeight = FontWeight.Bold)
            Text("Total key ter-generate: ${keys.size}", color = LippDim, fontSize = 12.sp)
            Text("Key disimpan offline di HP ini. Untuk jualan lintas HP, perlu online license.",
                color = LippDim, fontSize = 11.sp, lineHeight = 15.sp)
        }

        Spacer(Modifier.height(14.dp))

        // Role selector
        Text("ROLE", color = LippDim, fontSize = 11.sp, letterSpacing = 2.sp)
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(KeyRole.MEMBER to "Member", KeyRole.ADMIN to "Admin").forEach { (r, label) ->
                val sel = role == r
                Box(
                    Modifier.weight(1f).height(52.dp).clip(RoundedCornerShape(12.dp))
                        .background(if (sel) LippBlue.copy(0.25f) else Color(0xFF14161C))
                        .border(1.5.dp, if (sel) LippBlue else Color(0x22FFFFFF), RoundedCornerShape(12.dp))
                        .clickable { role = r },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(label, color = if (sel) LippBlue else LippText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(if (r == KeyRole.ADMIN) "reseller" else "user biasa", color = LippDim, fontSize = 9.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Duration selector
        Text("DURASI", color = LippDim, fontSize = 11.sp, letterSpacing = 2.sp)
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(
                null to "Permanen",
                1 to "1 hari",
                7 to "7 hari",
                30 to "30 hari"
            ).forEach { (d, label) ->
                val sel = duration == d
                Box(
                    Modifier.weight(1f).height(48.dp).clip(RoundedCornerShape(10.dp))
                        .background(if (sel) LippBlue.copy(0.25f) else Color(0xFF14161C))
                        .border(1.5.dp, if (sel) LippBlue else Color(0x22FFFFFF), RoundedCornerShape(10.dp))
                        .clickable { duration = d },
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, color = if (sel) LippBlue else LippText,
                        fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Generate button
        Box(
            Modifier.fillMaxWidth().height(54.dp).clip(RoundedCornerShape(50)).background(LippBlue)
                .clickable {
                    val entry = License.generateKey(role, duration)
                    License.addGeneratedKey(ctx, entry)
                    keys = License.allGenerated(ctx)
                    val rawKey = entry.substringBefore("|")
                    latest = rawKey to entry
                    copy(rawKey)
                },
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Add, null, tint = Color.White)
                Spacer(Modifier.width(8.dp))
                Text("GENERATE KEY (${role.name}${if (duration != null) " · ${duration}d" else " · PERMANENT"})",
                    color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, fontSize = 13.sp)
            }
        }

        latest?.let { (rawKey, entry) ->
            Spacer(Modifier.height(12.dp))
            Column(Modifier.fillMaxWidth().glassSoft().padding(14.dp)) {
                Text("Key baru:", color = LippDim, fontSize = 11.sp)
                Spacer(Modifier.height(4.dp))
                Text(rawKey, color = LippBlue, fontSize = 18.sp, fontWeight = FontWeight.Black)
                val data = entry.split("|")
                if (data.size == 3) {
                    val roleStr = data[1]
                    val exp = data[2].toLongOrNull() ?: Long.MAX_VALUE
                    val expLabel = if (exp == Long.MAX_VALUE) "Permanen"
                        else {
                            val d = ((exp - System.currentTimeMillis()) / 86400000L).toInt().coerceAtLeast(0)
                            "$d hari lagi"
                        }
                    Text("${roleStr} · $expLabel", color = LippDim, fontSize = 11.sp)
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.clip(RoundedCornerShape(50)).background(Color(0xFF232329))
                        .clickable { copy(rawKey) }.padding(horizontal = 14.dp, vertical = 8.dp)) {
                        Text("Copy", color = LippText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(Modifier.clip(RoundedCornerShape(50)).background(LippBlue)
                        .clickable {
                            val share = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "License Lipp Tools: $rawKey")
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
            keys.forEach { kd ->
                val entry = "${kd.key}|${kd.role.name}|${kd.expiresAt}"
                val days = License.daysRemaining(kd.expiresAt)
                val expLabel = if (days == null) "permanen" else "$days hari"
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(10.dp)).background(Color(0xFF14161C))
                        .clickable { copy(kd.key) }.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(kd.key, color = LippText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("${kd.role.name} · $expLabel · tap copy", color = LippDim, fontSize = 10.sp)
                    }
                    Box(Modifier.clip(RoundedCornerShape(50)).background(Color(0x33FF0000))
                        .clickable {
                            License.removeGeneratedKey(ctx, entry)
                            keys = License.allGenerated(ctx)
                        }.padding(horizontal = 10.dp, vertical = 6.dp)) {
                        Icon(Icons.Default.Delete, null, tint = Color.Red, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
