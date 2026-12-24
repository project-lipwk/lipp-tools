package com.lipp.tools.ui

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.lipp.tools.service.CubikService
import com.lipp.tools.util.OverlayPerm

@Composable
fun CubikCard() {
    val ctx = LocalContext.current
    var on by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { res ->
        if (res.resultCode == Activity.RESULT_OK && res.data != null) {
            val i = Intent(ctx, CubikService::class.java).apply {
                putExtra("code", res.resultCode)
                putExtra("data", res.data)
            }
            ctx.startForegroundService(i)
            on = true
        } else {
            on = false
            Toast.makeText(ctx, "Izin rekam layar ditolak", Toast.LENGTH_SHORT).show()
        }
    }

    TweakCard(
        "Grafik Cubik (Low Pixel)",
        "Efek kotak-kotak pakai overlay + MediaProjection. Ada delay, agak berat.",
        Icons.Default.BrokenImage, on
    ) { enabled ->
        if (enabled) {
            if (!OverlayPerm.canDraw(ctx)) {
                Toast.makeText(ctx, "Aktifkan izin Overlay dulu", Toast.LENGTH_LONG).show()
                OverlayPerm.request(ctx)
                on = false
                return@TweakCard
            }
            val mpm = ctx.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
            launcher.launch(mpm.createScreenCaptureIntent())
        } else {
            ctx.startService(Intent(ctx, CubikService::class.java).setAction("STOP"))
            on = false
            Toast.makeText(ctx, "Grafik Cubik OFF", Toast.LENGTH_SHORT).show()
        }
    }
}
