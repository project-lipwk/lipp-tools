package com.lipp.tools.ui
import android.content.Intent
import android.net.Uri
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MiddleScreen() {
    val ctx = LocalContext.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        TopHeader()
        Text("QUICK ACTIONS", color = LippDim, fontSize = 11.sp, letterSpacing = 2.sp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
        ActionCard("Open Free Fire", "Quick Launch", Icons.Default.SportsEsports) { openPkg(ctx, "com.dts.freefireth") }
        ActionCard("Open Free Fire MAX", "Quick Launch", Icons.Default.SportsMma) { openPkg(ctx, "com.dts.freefiremax") }
        ActionCard("Game Mode", "Boost RAM + DND", Icons.Default.Bolt) { com.lipp.tools.util.Booster.killBackground(ctx) }
        Spacer(Modifier.height(20.dp))
    }
}

fun openPkg(ctx: android.content.Context, pkg: String) {
    val i = ctx.packageManager.getLaunchIntentForPackage(pkg)
    if (i != null) { i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); ctx.startActivity(i) }
    else ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}

@Composable
fun ActionCard(title: String, sub: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
        .clip(RoundedCornerShape(16.dp)).background(LippCard).clickable(onClick = onClick).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(LippRed.copy(0.12f)),
            contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = LippRed, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = LippRed, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(sub, color = LippDim, fontSize = 11.sp)
        }
        Icon(Icons.Default.ChevronRight, null, tint = LippDim)
    }
}
