package com.lipp.tools.ui

import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.lipp.tools.shizuku.AdbTweaks
import com.lipp.tools.shizuku.ShizukuManager
import com.lipp.tools.util.Booster
import com.lipp.tools.util.Prefs

@Composable
fun TweaksScreen() {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }

    var mouse by remember { mutableStateOf(prefs.mouseTweaks) }
    var touch by remember { mutableStateOf(prefs.touchManager) }
    var mc_reset by remember { mutableStateOf(false) }

    fun requireShizuku(): Boolean {
        if (!ShizukuManager.isGranted()) {
            ShizukuManager.requestPermission()
            Toast.makeText(ctx, "Shizuku not active — enable it first", Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        TopHeader()

        ExpandCard(
            "Mouse Tweaks",
            mouse,
            { enabled ->
                if (enabled && !requireShizuku()) { mouse = false; prefs.mouseTweaks = false; return@ExpandCard }
                mouse = enabled; prefs.mouseTweaks = enabled
                val msg = AdbTweaks.applyMouseSmooth(enabled)
                Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()
            }
        ) {
            Text("Mouse smooth aktif saat toggle ON", color = LippDim, fontSize = 11.sp)
        }

        ExpandCard(
            "Touch Manager",
            touch,
            { enabled ->
                if (enabled && !requireShizuku()) { touch = false; prefs.touchManager = false; return@ExpandCard }
                touch = enabled; prefs.touchManager = enabled
                val msg = AdbTweaks.applyTouchResponsive(enabled)
                Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()
            }
        ) {
            Text("Layar responsif tanpa delay saat toggle ON", color = LippDim, fontSize = 11.sp)
        }

        ExpandCard(
            "Reset All",
            mc_reset,
            { enabled ->
                if (enabled && !requireShizuku()) { mc_reset = false; return@ExpandCard }
                if (enabled) {
                    mouse = false; prefs.mouseTweaks = false
                    touch = false; prefs.touchManager = false
                    if (ShizukuManager.isGranted()) {
                        AdbTweaks.revertMouse()
                        AdbTweaks.revertTouch()
                        AdbTweaks.cleanCache()
                    }
                    Booster.killBackground(ctx)
                    Toast.makeText(ctx, "Semua pengaturan direset", Toast.LENGTH_SHORT).show()
                }
                mc_reset = false
            }
        ) {
            Text("Reset semua pengaturan di tab ini ke default", color = LippDim, fontSize = 11.sp)
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun ExpandCard(
    title: String,
    checked: Boolean,
    onChecked: (Boolean) -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val cardBg by animateColorAsState(
        targetValue = if (checked) Color(0xCC18212D) else Color(0xFF14161C),
        animationSpec = tween(280), label = "cardBg"
    )
    val borderCol by animateColorAsState(
        targetValue = if (checked) LippBlue.copy(0.55f) else Color(0x22FFFFFF),
        animationSpec = tween(280), label = "borderCol"
    )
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
            AnimatedToggle(checked = checked, onChecked = onChecked)
        }
        if (checked) {
            Spacer(Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
fun AnimatedToggle(checked: Boolean, onChecked: (Boolean) -> Unit) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) LippBlue else Color(0xFF2A2A31),
        animationSpec = tween(220), label = "trackColor"
    )
    val thumbColor by animateColorAsState(
        targetValue = if (checked) Color.White else LippBlue,
        animationSpec = tween(220), label = "thumbColor"
    )
    Switch(
        checked = checked,
        onCheckedChange = onChecked,
        colors = SwitchDefaults.colors(
            checkedThumbColor = thumbColor,
            checkedTrackColor = trackColor,
            uncheckedThumbColor = thumbColor,
            uncheckedTrackColor = trackColor,
            uncheckedBorderColor = Color.Transparent,
            checkedBorderColor = Color.Transparent
        )
    )
}
