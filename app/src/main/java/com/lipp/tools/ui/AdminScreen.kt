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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lipp.tools.util.KeyData
import com.lipp.tools.util.KeyRole
import com.lipp.tools.util.License
import com.lipp.tools.util.Prefs
import java.security.SecureRandom
import androidx.compose.foundation.layout.Spacer


fun roleLabel(role: KeyRole): String =
    if (role == KeyRole.ADMIN) "ADMIN" else role.name

@Composable
fun AdminScreen() {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    val myKey = remember { prefs.licenseKey }
    val selfRole = remember { License.roleOf(ctx, myKey) ?: KeyRole.MEMBER }
    val isDev = selfRole == KeyRole.DEVELOPER
    val isOwner = selfRole == KeyRole.OWNER
    val isAdmin = selfRole == KeyRole.ADMIN

    val allowedRoles: List<Pair<KeyRole, String>> = remember(selfRole) {
        KeyRole.values().filter { License.canGenerate(selfRole, it) }
            .map { r ->
                r to when (r) {
                    KeyRole.MEMBER -> "LIPPX-XXXX-XXXX-XXXX"
                    KeyRole.ADMIN -> "LIPPX-ADMIN-XXXX-XXXX"
                    KeyRole.OWNER -> "LIPPX-OWNER-XXXX-XXXX"
                    KeyRole.DEVELOPER -> "LIPPX-DEV-XXXX-XXXX"
                }
            }
    }

    var keys by remember { mutableStateOf(License.allGeneratedByOwner(ctx, myKey)) }
    var latest by remember { mutableStateOf<Pair<String, String>?>(null) }
    var role by remember { mutableStateOf(allowedRoles.firstOrNull()?.first ?: KeyRole.MEMBER) }
    var duration by remember { mutableStateOf<Int?>(null) }
    var customKey by remember { mutableStateOf("") }
    var customDay by remember { mutableStateOf("") }
    var editingKd by remember { mutableStateOf<KeyData?>(null) }
    var editKeyText by remember { mutableStateOf("") }
    var editDayText by remember { mutableStateOf("") }

    LaunchedEffect(selfRole) {
        if (role !in allowedRoles.map { it.first }) {
            role = allowedRoles.firstOrNull()?.first ?: KeyRole.MEMBER
        }
    }

    fun copy(text: String) {
        val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("key", text))
        Toast.makeText(ctx, "Copied: ${text.take(50)}", Toast.LENGTH_SHORT).show()
    }

    fun refresh() { keys = License.allGeneratedByOwner(ctx, myKey) }

    fun randomId(): String {
        val rnd = SecureRandom()
        val sb = StringBuilder()
        for (i in 1..8) sb.append(rnd.nextInt(10))
        return sb.toString()
    }

    // Entry key = KEY|ROLE|EXPIRES|OWNER|ID
    fun buildEntry(keyStr: String, roleStr: String, expires: Long, owner: String, idStr: String): String {
        return "$keyStr|$roleStr|$expires|$owner|$idStr"
    }

    // Hapus entry by key (dari Prefs)
    fun removeEntry(kd: KeyData) {
        val entry = buildEntry(kd.key, kd.role.name, kd.expiresAt, kd.owner, kd.id)
        License.removeGeneratedKey(ctx, entry)
        License.blacklistKey(ctx, kd.key)
        if (prefs.licenseKey.equals(kd.key, true)) {
            prefs.licenseKey = ""
            prefs.licenseRole = ""
        }
        refresh()
    }

    // Edit entry → replace di Prefs
    fun replaceEntry(oldKd: KeyData, newKey: String, newRole: KeyRole, newExpires: Long, newId: String) {
        val oldEntry = "${oldKd.key}|${oldKd.role.name}|${oldKd.expiresAt}|${oldKd.owner}|${oldKd.id}"
        val newEntry = buildEntry(newKey, newRole.name, newExpires, oldKd.owner, newId)
        License.removeGeneratedKey(ctx, oldEntry)
        License.addGeneratedKey(ctx, newEntry)
        refresh()
    }

    Column(Modifier.fillMaxSize().background(LippDark).verticalScroll(rememberScrollState()).padding(16.dp)) {
        Column {
            Text("ADMIN PANEL", color = LippBlue, fontSize = 12.sp, letterSpacing = 3.sp)
            Text("License Generator", color = LippText, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(16.dp))

        Column(Modifier.fillMaxWidth().glassCard().padding(14.dp)) {
            Text(
                when {
                    isDev -> "Developer: akses penuh (lihat semua key)"
                    isOwner -> "Owner: lihat key milik sendiri"
                    isAdmin -> "Admin: lihat key milik sendiri"
                    else -> "Member"
                },
                color = LippBlue, fontWeight = FontWeight.Bold
            )
            Text("Total key terlihat: ${keys.size}", color = LippDim, fontSize = 12.sp)
            Text(
                when {
                    isDev -> "Generate key + custom key + custom day. Lihat semua key + ID acak."
                    isOwner -> "Generate MEMBER/ADMIN · custom key/day · lihat key + ID miliknya sendiri."
                    isAdmin -> "Generate MEMBER · custom key/day · lihat key + ID miliknya sendiri."
                    else -> "Role nggak diizinin generate key."
                },
                color = LippDim, fontSize = 11.sp, lineHeight = 15.sp
            )
        }

        Spacer(Modifier.height(14.dp))

        Text("ROLE (${allowedRoles.size} tersedia)", color = LippDim, fontSize = 11.sp, letterSpacing = 2.sp)
        Spacer(Modifier.height(10.dp))

        if (allowedRoles.isEmpty()) {
            Text("Role kamu nggak bisa generate key apa pun.", color = Color.Red, fontSize = 12.sp)
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                allowedRoles.forEach { (r, hint) ->
                    val sel = role == r
                    Box(
                        Modifier.weight(1f).height(56.dp).clip(RoundedCornerShape(12.dp))
                            .background(if (sel) LippBlue.copy(0.25f) else Color(0xFF14161C))
                            .border(1.5.dp, if (sel) LippBlue else Color(0x22FFFFFF), RoundedCornerShape(12.dp))
                            .clickable { role = r },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(r.name, color = if (sel) LippBlue else LippText, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(hint, color = LippDim, fontSize = 7.sp)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Custom key input
        Text("CUSTOM KEY (opsional — kosongin buat random)", color = LippDim, fontSize = 11.sp, letterSpacing = 1.sp)
        Spacer(Modifier.height(10.dp))
        Box(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF14161C))
                .border(1.dp, LippBlue.copy(0.3f), RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            BasicTextField(
                value = customKey,
                onValueChange = { customKey = it.uppercase() },
                singleLine = true,
                textStyle = TextStyle(color = LippText, fontSize = 13.sp, fontWeight = FontWeight.Bold),
                cursorBrush = SolidColor(LippBlue),
                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                decorationBox = { inner ->
                    if (customKey.isEmpty()) Text("LIPPX-XXXX-XXXX-XXXX",
                        color = LippDim, fontSize = 12.sp)
                    inner()
                }
            )
        }

        Spacer(Modifier.height(14.dp))

        // Duration selector (preset)
        Text("DURASI PRESET", color = LippDim, fontSize = 11.sp, letterSpacing = 2.sp)
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(
                null to "Permanen",
                1 to "1 hari",
                7 to "7 hari",
                30 to "30 hari",
                365 to "1 tahun"
            ).forEach { (d, label) ->
                val sel = duration == d && customDay.isEmpty()
                Box(
                    Modifier.weight(1f).height(48.dp).clip(RoundedCornerShape(10.dp))
                        .background(if (sel) LippBlue.copy(0.25f) else Color(0xFF14161C))
                        .border(1.5.dp, if (sel) LippBlue else Color(0x22FFFFFF), RoundedCornerShape(10.dp))
                        .clickable {
                            duration = d
                            customDay = ""
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, color = if (sel) LippBlue else LippText, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Custom day input
        Text("CUSTOM DAY (opsional — misal 25)", color = LippDim, fontSize = 11.sp, letterSpacing = 1.sp)
        Spacer(Modifier.height(10.dp))
        Box(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF14161C))
                .border(1.dp, LippBlue.copy(0.3f), RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            BasicTextField(
                value = customDay,
                onValueChange = { customDay = it.filter { c -> c.isDigit() } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = TextStyle(color = LippText, fontSize = 13.sp, fontWeight = FontWeight.Bold),
                cursorBrush = SolidColor(LippBlue),
                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                decorationBox = { inner ->
                    if (customDay.isEmpty()) Text("Kosongin = pakai preset durasi",
                        color = LippDim, fontSize = 12.sp)
                    inner()
                }
            )
        }

        Spacer(Modifier.height(16.dp))


        Spacer(Modifier.height(14.dp))
        Column {
            Text("DEVICE ID (OPSIONAL)", color = LippDim, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = deviceIdInput,
                onValueChange = { deviceIdInput = it.uppercase().filter { c -> c.isLetterOrDigit() }.take(16) },
                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                singleLine = true,
                placeholder = {
                    if (deviceIdInput.isEmpty()) Text("Kosongin = key biasa (semua HP)", color = LippDim, fontSize = 12.sp)
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = LippBlue,
                    unfocusedBorderColor = Color(0xFF2A2A31),
                    cursorColor = LippBlue,
                    focusedTextColor = LippText,
                    unfocusedTextColor = LippText
                )
            )
        Spacer(Modifier.height(14.dp))
        }

        Spacer(Modifier.height(18.dp))
        val canGen = allowedRoles.isNotEmpty()
        Box(
            Modifier.fillMaxWidth().height(54.dp).clip(RoundedCornerShape(50))
                .background(if (canGen) LippBlue else Color(0xFF232329))
                .clickable(enabled = canGen) {
                    if (!License.canGenerate(selfRole, role)) {
                        Toast.makeText(ctx, "Role kamu nggak bisa generate role ${(if (role == KeyRole.ADMIN) "ADMIN" else role.name)}", Toast.LENGTH_SHORT).show()
                        return@clickable
                    }
                    // Hitung expiry: customDay prioritas → preset
                    val expires: Long = if (customDay.isNotEmpty()) {
                        val d = customDay.toIntOrNull() ?: 0
                        if (d <= 0) Long.MAX_VALUE else System.currentTimeMillis() + d.toLong() * 86400_000L
                    } else {
                        if (duration == null) Long.MAX_VALUE
                        else System.currentTimeMillis() + duration!!.toLong() * 86400_000L
                    }
                    val keyStr: String = if (customKey.isNotBlank()) {
                        License.makeCustomKey(customKey, role, expires)
                    } else {
                        License.makeShortKey(role)
                    }
                    val idStr = randomId()
                    val devIndex = if (role == KeyRole.DEVELOPER) {
                        License.allGenerated(ctx).count { it.role == KeyRole.DEVELOPER } + 1
                    } else 0
                    val labelRole = if (role == KeyRole.DEVELOPER) "DEVELOPER #$devIndex" else (if (role == KeyRole.ADMIN) "ADMIN" else role.name)
                    val entry = buildEntry(keyStr, labelRole, expires, myKey, idStr)
                    License.addGeneratedKey(ctx, entry)
                    refresh()
                    latest = keyStr to entry
                    copy(keyStr)
                    customKey = ""
                    customDay = ""
                },
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Add, null, tint = Color.White)
                Spacer(Modifier.width(8.dp))
                val label = when {
                    !canGen -> "TIDAK BISA GENERATE"
                    customDay.isNotEmpty() -> "GENERATE ${(if (role == KeyRole.ADMIN) "ADMIN" else role.name)} · ${customDay}d (custom)"
                    customKey.isNotBlank() -> "GENERATE CUSTOM · ${if (duration != null) "${duration}d" else "PERMANENT"}"
                    else -> "GENERATE ${(if (role == KeyRole.ADMIN) "ADMIN" else role.name)} · ${if (duration != null) "${duration}d" else "PERMANENT"}"
                }
                Text(label, color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, fontSize = 12.sp)
            }
        }

        latest?.let { (rawKey, entry) ->
            Spacer(Modifier.height(14.dp))
            val data = entry.split("|")
            val idStr = if (data.size >= 5) data[4] else "—"
            Column(Modifier.fillMaxWidth().glassSoft().padding(14.dp)) {
                Text("Key baru:", color = LippDim, fontSize = 11.sp)
                Spacer(Modifier.height(4.dp))
                Text(rawKey, color = LippBlue, fontSize = 16.sp, fontWeight = FontWeight.Black)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("ID: ", color = LippDim, fontSize = 10.sp)
                    Text(idStr, color = LippBlue, fontSize = 14.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                }
                if (data.size >= 3) {
                    val roleStr = data[1]
                    val exp = data[2].toLongOrNull() ?: Long.MAX_VALUE
                    val expLabel = if (exp == Long.MAX_VALUE) "Permanen"
                        else "${((exp - System.currentTimeMillis()) / 86400000L).toInt().coerceAtLeast(0)} hari lagi"
                    val ownerShort = if (isDev) " · owner: ${if (data.size >= 4) data[3].take(18) else "?"}" else ""
                    Text("${roleStr} · $expLabel$ownerShort", color = LippDim, fontSize = 10.sp)
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.clip(RoundedCornerShape(50)).background(Color(0xFF232329))
                        .clickable { copy(rawKey) }.padding(horizontal = 14.dp, vertical = 8.dp)) {
                        Text("Copy Key", color = LippText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(Modifier.clip(RoundedCornerShape(50)).background(Color(0xFF232329))
                        .clickable { copy(idStr) }.padding(horizontal = 14.dp, vertical = 8.dp)) {
                        Text("Copy ID", color = LippBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(Modifier.clip(RoundedCornerShape(50)).background(LippBlue)
                        .clickable {
                            val share = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "License Nova X: $rawKey (ID: $idStr)")
                            }
                            ctx.startActivity(Intent.createChooser(share, "Share key"))
                        }.padding(horizontal = 14.dp, vertical = 8.dp)) {
                        Text("Share", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        
            // ===== SECTION_DEVICES =====
            Spacer(Modifier.height(16.dp))
            Text("DEVICES & USERS", color = LippBlue, fontSize = 11.sp, letterSpacing = 2.sp)
            Spacer(Modifier.height(10.dp))
            val allKeys = License.allGenerated(ctx)
            val devicesByKey = allKeys.groupBy { it.id.takeIf { id -> id.isNotEmpty() } ?: "—" }
            if (devicesByKey.isEmpty()) {
                Text("Belum ada device yang terdaftar.", color = LippDim, fontSize = 12.sp)
            } else {
                devicesByKey.forEach { (devId, list) ->
                    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(12.dp)).background(Color(0xFF0E0E12))
                        .border(1.dp, LippBlue.copy(0.3f), RoundedCornerShape(12.dp))
                        .padding(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.PhoneAndroid, null, tint = LippBlue, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(6.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Device: $devId", color = LippBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text("${list.size} key aktif", color = LippDim, fontSize = 9.sp)
                            }
                        }
                    }
                }
            }
            // ===== END SECTION_DEVICES =====
            Spacer(Modifier.height(16.dp))
            
            Text("GENERATED KEYS (${keys.size})", color = LippDim, fontSize = 11.sp, letterSpacing = 2.sp)
        Spacer(Modifier.height(10.dp))

        if (keys.isEmpty()) {
            Text(
                if (isDev) "Belum ada key" else "Belum ada key yang kamu buat sendiri",
                color = LippDim, fontSize = 12.sp
            )
        } else {
            // List semua key — bisa dikelompokkan per owner buat developer, atau list biasa buat owner/admin
            if (isDev) {
                val grouped = keys.groupBy { it.owner }
                val sortedOwners = grouped.keys.sortedWith(
                    compareBy<String> { owner ->
                        val selfRoleOfOwner = License.lookup(ctx, owner)?.role
                        when (selfRoleOfOwner) {
                            KeyRole.DEVELOPER -> 0
                            KeyRole.OWNER -> 1
                            KeyRole.ADMIN -> 2
                            else -> 3
                        }
                    }.thenBy { it }
                )
                sortedOwners.forEach { ownerKey ->
                    val ownerRole = License.lookup(ctx, ownerKey)?.role ?: KeyRole.MEMBER
                    val ownerName = when (ownerRole) {
                        KeyRole.DEVELOPER -> "DEVELOPER"
                        KeyRole.OWNER -> "OWNER"
                        KeyRole.ADMIN -> "ADMIN"
                        KeyRole.MEMBER -> "MEMBER"
                    }
                    val groupKeys = grouped[ownerKey] ?: emptyList()
                    Column(
                        Modifier.fillMaxWidth().padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(12.dp)).background(Color(0xFF0E0E12))
                            .border(1.dp, LippBlue.copy(0.3f), RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Person, null, tint = LippBlue, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(6.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Generated by $ownerName", color = LippBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text("${ownerKey.take(26)} · ${groupKeys.size} key", color = LippDim, fontSize = 9.sp)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        groupKeys.forEach { kd ->
                            KeyListRow(kd, true, onCopy = { copy(kd.key) }, onDelete = { removeEntry(kd) }, onEdit = {
                                editingKd = kd
                                editKeyText = kd.key
                                editDayText = if (kd.expiresAt == Long.MAX_VALUE) "" else
                                    ((kd.expiresAt - System.currentTimeMillis()) / 86400000L).toInt().coerceAtLeast(0).toString()
                            })
                        }
                    }
                }
            } else {
                keys.forEach { kd ->
                    KeyListRow(kd, true, onCopy = { copy(kd.key) }, onDelete = { removeEntry(kd) }, onEdit = {
                        editingKd = kd
                        editKeyText = kd.key
                        editDayText = if (kd.expiresAt == Long.MAX_VALUE) "" else
                            ((kd.expiresAt - System.currentTimeMillis()) / 86400000L).toInt().coerceAtLeast(0).toString()
                    })
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }

    // Dialog edit entry
    editingKd?.let { kd ->
        AlertDialog(
            onDismissRequest = { editingKd = null },
            containerColor = Color(0xFF14141A),
            title = { Text("Edit Key", color = LippText, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Key:", color = LippDim, fontSize = 11.sp)
                    Spacer(Modifier.height(4.dp))
                    Box(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF0E0E12)).padding(10.dp)
                    ) {
                        BasicTextField(
                            value = editKeyText,
                            onValueChange = { editKeyText = it.uppercase() },
                            singleLine = true,
                            textStyle = TextStyle(color = LippText, fontSize = 13.sp, fontWeight = FontWeight.Bold),
                            cursorBrush = SolidColor(LippBlue),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Sisa hari (kosongin = permanen):", color = LippDim, fontSize = 11.sp)
                    Spacer(Modifier.height(4.dp))
                    Box(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF0E0E12)).padding(10.dp)
                    ) {
                        BasicTextField(
                            value = editDayText,
                            onValueChange = { editDayText = it.filter { c -> c.isDigit() } },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            textStyle = TextStyle(color = LippText, fontSize = 13.sp, fontWeight = FontWeight.Bold),
                            cursorBrush = SolidColor(LippBlue),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                            decorationBox = { inner ->
                                if (editDayText.isEmpty()) Text("0 = permanen / kosongin",
                                    color = LippDim, fontSize = 12.sp)
                                inner()
                            }
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("ID: ${kd.id.ifEmpty { "—" }} · Role: ${roleLabel(kd.role)} · Owner: ${kd.owner.take(20)}",
                        color = LippDim, fontSize = 10.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val newKey = editKeyText.trim().uppercase()
                    if (newKey.isEmpty()) {
                        Toast.makeText(ctx, "Key nggak boleh kosong", Toast.LENGTH_SHORT).show()
                        return@TextButton
                    }
                    val newExp: Long = if (editDayText.isEmpty()) Long.MAX_VALUE
                        else System.currentTimeMillis() + (editDayText.toLongOrNull() ?: 0L) * 86400_000L
                    replaceEntry(kd, newKey, kd.role, newExp, kd.id.ifEmpty { randomId() })
                    editingKd = null
                    Toast.makeText(ctx, "Key di-update", Toast.LENGTH_SHORT).show()
                }) { Text("SAVE", color = LippBlue, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { editingKd = null }) { Text("CANCEL", color = LippDim) }
            }
        )
    }
}

@Composable
fun KeyListRow(
    kd: KeyData,
    isDev: Boolean,
    onCopy: () -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit
) {
    val days = License.daysRemaining(kd.expiresAt)
    val expLabel = if (days == null) "permanen" else "$days hari"
    Row(
        Modifier.fillMaxWidth().padding(vertical = 2.dp)
            .clip(RoundedCornerShape(8.dp)).background(Color(0xFF14161C))
            .clickable { onCopy() }.padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(kd.key, color = LippText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text("ID: ${kd.id.ifEmpty { "—" }} · ${roleLabel(kd.role)} · $expLabel", color = LippDim, fontSize = 9.sp)
        }
        Box(Modifier.clip(RoundedCornerShape(50)).background(LippBlue.copy(0.2f))
            .clickable { onEdit() }.padding(horizontal = 8.dp, vertical = 4.dp)) {
            Icon(Icons.Default.Edit, null, tint = LippBlue, modifier = Modifier.size(14.dp))
        }
        Spacer(Modifier.width(4.dp))
        Box(Modifier.clip(RoundedCornerShape(50)).background(Color(0x33FF0000))
            .clickable { onDelete() }.padding(horizontal = 8.dp, vertical = 4.dp)) {
            Icon(Icons.Default.Delete, null, tint = Color.Red, modifier = Modifier.size(14.dp))
        }
    }
}