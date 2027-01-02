package com.novax.pro.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenu
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novax.pro.R
import com.novax.pro.util.Prefs

fun Modifier.glassCard(shape: RoundedCornerShape = RoundedCornerShape(16.dp)): Modifier =
    this.clip(shape)
        .background(Color(0xFF14161C))
        .border(1.dp, Color(0x22FFFFFF), shape)

fun Modifier.glassSoft(shape: RoundedCornerShape = RoundedCornerShape(12.dp)): Modifier =
    this.clip(shape)
        .background(Color(0xFF14161C))
        .border(1.dp, Color(0x22FFFFFF), shape)

@Composable
fun TopHeader() {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    val licenseId = prefs.licenseId.ifEmpty { "—" }

    var shizukuOn by remember { mutableStateOf(com.novax.pro.shizuku.ShizukuManager.isGranted()) }
    var rootOk by remember { mutableStateOf(com.novax.pro.util.RootManager.isRootAvailable()) }
    var accessMode by remember { mutableStateOf(prefs.accessMode) }
    var showMenu by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            shizukuOn = com.novax.pro.shizuku.ShizukuManager.isGranted()
            delay(1000)
        }
    }

    // Status chip berdasarkan accessMode
    val (statusText, statusColor) = when (accessMode) {
        "root" -> "Pilih Akses" to if (rootOk) Color(0xFF4CAF50) else Color(0xFFE53935)
        "wireless" -> "Pilih Akses" to Color(0xFFFFB300)
        else -> "Pilih Akses" to if (shizukuOn) Color(0xFF4CAF50) else Color(0xFFE53935)
    }

    Box {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_lipp_logo),
                contentDescription = "Nova X Logo",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(10.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Nova X", color = LippText, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                Text("V.1.1", color = LippDim, fontSize = 11.sp)
            }
            // Chip status akses (klik → dropdown)
            Box(
                Modifier.clip(RoundedCornerShape(50))
                    .background(Color(0xFF1E2028))
                    .border(1.dp, statusColor.copy(0.5f), RoundedCornerShape(50))
                    .clickable { showMenu = !showMenu }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(8.dp).clip(RoundedCornerShape(50)).background(statusColor))
                    Spacer(Modifier.width(6.dp))
                    Text(statusText, color = LippText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        // Dropdown menu mode akses
        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }, offset = androidx.compose.ui.unit.DpOffset((-120).dp, 0.dp)) {
            DropdownMenuItem(
                text = { Text("Via Shizuku", color = LippText) },
                onClick = {
                    prefs.accessMode = "shizuku"
                    accessMode = "shizuku"
                    showMenu = false
                    try {
                        val i = ctx.packageManager.getLaunchIntentForPackage("moe.shizuku.privileged.api")
                        if (i != null) ctx.startActivity(i.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK))
                        else ctx.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW,
                            android.net.Uri.parse("https://play.google.com/store/apps/details?id=moe.shizuku.privileged.api")).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK))
                    } catch (_: Throwable) {}
                }
            )
            DropdownMenuItem(
                text = { Text("Via Root", color = LippText) },
                onClick = {
                    showMenu = false
                    if (com.novax.pro.util.RootManager.isRootAvailable()) {
                        prefs.accessMode = "root"
                        accessMode = "root"
                    } else {
                        android.widget.Toast.makeText(ctx, "Root access not available", android.widget.Toast.LENGTH_SHORT).show()
                    }
                }
            )
            DropdownMenuItem(
                text = { Text("Via Wireless Debugging", color = LippText) },
                onClick = {
                    prefs.accessMode = "wireless"
                    accessMode = "wireless"
                    showMenu = false
                    try {
                        ctx.startActivity(android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK))
                    } catch (_: Throwable) {
                        try {
                            ctx.startActivity(android.content.Intent(android.provider.Settings.ACTION_SETTINGS).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK))
                        } catch (_: Throwable) {}
                    }
                }
            )
        }
    }
}

@Composable
fun TweakCard(
    title: String,
    checked: Boolean,
    onChecked: (Boolean) -> Unit
) {
    val cardBg = if (checked) Color(0xFF14161C) else Color(0xFF14161C)
    val borderCol = if (checked) LippBlue.copy(0.55f) else Color(0x22FFFFFF)
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(cardBg)
            .border(1.dp, borderCol, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = LippBlue, fontSize = 15.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f))
            Spacer(Modifier.width(10.dp))
            Switch(
                checked = checked,
                onCheckedChange = onChecked,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White, checkedTrackColor = LippBlue,
                    uncheckedTrackColor = Color(0xFF2A2A31), uncheckedThumbColor = LippBlue
                )
            )
        }
    }
}

@Composable
fun InfoRow(label: String, value: String, icon: ImageVector) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 2.dp)
            .clip(RoundedCornerShape(14.dp)).background(Color(0xFF14161C))
            .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = LippDim, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Text(value, color = LippText, fontSize = 13.sp, fontWeight = FontWeight.Bold,
            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
    }
}

@Composable
fun BubbleAppear(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val scale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (visible) 1f else 0.92f,
        animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.6f, stiffness = 500f),
        label = "bScale"
    )
    val bAlpha by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = androidx.compose.animation.core.tween(280),
        label = "bAlpha"
    )
    Box(modifier.graphicsLayer { scaleX = scale; scaleY = scale; alpha = bAlpha }) {
        content()
    }
}

@Composable
fun ConsoleDialog(onDismiss: () -> Unit) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) {
                Text("Close", color = LippText)
            }
        },
        text = {
            // Panggil ConsoleShell yang ada di HomeScreen (private — pake versi reusable)
            com.novax.pro.ui.ConsoleShellContent()
        }
    )
}
