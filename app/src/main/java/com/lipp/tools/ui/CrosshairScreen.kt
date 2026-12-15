package com.lipp.tools.ui

import android.content.Context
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
import androidx.navigation.NavController
import com.lipp.tools.service.OverlayService
import com.lipp.tools.util.Prefs

val crosshairColors = listOf(
    0xFFE60012.toInt() to "RED",
    0xFFFFFFFF.toInt() to "WHITE",
    0xFF00E676.toInt() to "GREEN",
    0xFF00B0FF.toInt() to "CYAN",
    0xFFFFD600.toInt() to "YELLOW",
    0xFFFF00E5.toInt() to "MAGENTA"
)
val crosshairStyles = listOf("DOT", "CROSS", "CIRCLE", "T-SHAPE")
val crosshairSizes = listOf("SMALL", "MEDIUM", "LARGE")

@Composable
fun CrosshairScreen(nav: NavController) {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    var enabled by remember { mutableStateOf(prefs.crosshairOn) }
    var color by remember { mutableStateOf(prefs.crosshairColor) }
    var style by remember { mutableStateOf(prefs.crosshairStyle) }
    var size by remember { mutableStateOf(prefs.crosshairSize) }

    Column(Modifier.fillMaxSize().background(LippDark).verticalScroll(rememberScrollState()).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { nav.popBackStack() }) {
                Icon(Icons.Default.ArrowBack, null, tint = LippText)
            }
            Column {
                Text("CROSSHAIR", color = LippRed, fontSize = 12.sp, letterSpacing = 3.sp)
                Text("Overlay Config", color = LippText, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(16.dp))

        ToggleRow("Enable Crosshair", enabled) {
            enabled = it; prefs.crosshairOn = it
            if (it) OverlayService.toggle(ctx, true)
        }

        Spacer(Modifier.height(18.dp))
        Text("COLOR", color = LippText.copy(0.5f), fontSize = 11.sp, letterSpacing = 2.sp)
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            crosshairColors.forEach { (c, name) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Box(
                        Modifier.size(38.dp).clip(RoundedCornerShape(50))
                            .background(Color(c))
                            .border(
                                width = if (color == c) 3.dp else 0.dp,
                                color = Color.White,
                                shape = RoundedCornerShape(50)
                            )
                            .clickable { color = c; prefs.crosshairColor = c }
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(name, color = LippText.copy(0.5f), fontSize = 8.sp)
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        Text("STYLE", color = LippText.copy(0.5f), fontSize = 11.sp, letterSpacing = 2.sp)
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            crosshairStyles.forEachIndexed { i, s ->
                Box(
                    Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                        .background(if (style == i) LippRed.copy(0.25f) else LippSurface)
                        .border(1.dp, if (style == i) LippRed else Color.Transparent, RoundedCornerShape(10.dp))
                        .clickable { style = i; prefs.crosshairStyle = i }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(s, color = if (style == i) LippRed else LippText.copy(0.7f),
                        fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        Text("SIZE", color = LippText.copy(0.5f), fontSize = 11.sp, letterSpacing = 2.sp)
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            crosshairSizes.forEachIndexed { i, s ->
                Box(
                    Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                        .background(if (size == i) LippRed.copy(0.25f) else LippSurface)
                        .border(1.dp, if (size == i) LippRed else Color.Transparent, RoundedCornerShape(10.dp))
                        .clickable { size = i; prefs.crosshairSize = i }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(s, color = if (size == i) LippRed else LippText.copy(0.7f),
                        fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        Button(
            onClick = {
                prefs.crosshairOn = true
                OverlayService.toggle(ctx, false)
                OverlayService.toggle(ctx, true)
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = LippRed)
        ) {
            Icon(Icons.Default.Refresh, null, tint = Color.White)
            Spacer(Modifier.width(8.dp))
            Text("APPLY & RESTART OVERLAY", color = Color.White, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(12.dp))
        Text("Crosshair muncul di tengah layar, di atas semua app termasuk game. Non-touch, non-root. Kalau game pakai anti-cheat agresif, matikan dulu overlay monitor atau tes dengan akun alt.",
            color = LippText.copy(0.4f), fontSize = 11.sp, lineHeight = 16.sp)
    }
}
