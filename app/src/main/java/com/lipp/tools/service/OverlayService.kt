package com.lipp.tools.service

import android.app.*
import android.content.*
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.lipp.tools.R
import com.lipp.tools.shizuku.AdbTweaks
import com.lipp.tools.shizuku.ShizukuManager
import com.lipp.tools.util.Prefs

class OverlayService : Service() {
    private var crosshair: CrosshairOverlay? = null
    private var rogMonitor: RogMonitorOverlay? = null
    private var fakeFps: FakeFpsOverlay? = null
    private lateinit var prefs: Prefs

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        prefs = Prefs(this)
        startForeground(101, buildNotif())
        refreshOverlays()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.getBooleanExtra("refresh", false) == true) refreshOverlays()
        if (intent?.getBooleanExtra("shutdown", false) == true) {
            shutdownAll()
            return START_NOT_STICKY
        }
        return START_STICKY
    }

    private fun refreshOverlays() {
        crosshair?.hide(); rogMonitor?.hide(); fakeFps?.hide()
        if (prefs.crosshairOn) crosshair = CrosshairOverlay(this, prefs).also {
            it.show(prefs.crosshairColor, prefs.crosshairSize, prefs.crosshairType, prefs.crosshairAlpha)
        }
        if (prefs.rogMonitor) rogMonitor = RogMonitorOverlay(this, prefs).also { it.show() }
        if (prefs.fakeFps) fakeFps = FakeFpsOverlay(this, prefs).also { it.show() }

        if (!prefs.crosshairOn && !prefs.rogMonitor && !prefs.fakeFps) {
            stopForeground(true)
            stopSelf()
        }
    }

    // Dipanggil saat user swipe app dari recents
    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        shutdownAll()
    }

    private fun shutdownAll() {
        // 1. Matikan semua overlay
        crosshair?.hide(); crosshair = null
        rogMonitor?.hide(); rogMonitor = null
        fakeFps?.hide(); fakeFps = null

        // 2. Revert semua tweak Shizuku yang lagi ON (kalau granted)
        if (ShizukuManager.isGranted()) {
            if (prefs.mouseTweaks) AdbTweaks.revertMouse()
            if (prefs.sensitivityDef) AdbTweaks.revertSensitivity()
            if (prefs.renderingGfx) AdbTweaks.revertRendering()
            if (prefs.touchManager) AdbTweaks.revertTouch()
            if (prefs.surfaceFlinger) AdbTweaks.applySurfaceFlinger(false)
            // Refresh rate → reset
            AdbTweaks.revertRefreshRate()
        }

        // 3. Reset semua flag di Prefs jadi false
        prefs.crosshairOn = false
        prefs.rogMonitor = false
        prefs.fakeFps = false
        prefs.mouseTweaks = false
        prefs.sensitivityDef = false
        prefs.renderingGfx = false
        prefs.touchManager = false
        prefs.surfaceFlinger = false
        prefs.chMoveMode = false

        // 4. Stop service
        stopForeground(true)
        stopSelf()
    }

    private fun buildNotif(): Notification {
        val ch = "lipp_overlay"
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            nm.createNotificationChannel(NotificationChannel(ch, "Lipp Overlay", NotificationManager.IMPORTANCE_LOW))
        return NotificationCompat.Builder(this, ch)
            .setSmallIcon(R.drawable.ic_lipp).setContentTitle("Lipp Tools")
            .setContentText("Overlay aktif").setOngoing(true).build()
    }

    override fun onDestroy() {
        super.onDestroy()
        crosshair?.hide(); rogMonitor?.hide(); fakeFps?.hide()
    }

    companion object {
        fun toggle(ctx: Context, on: Boolean) {
            val i = Intent(ctx, OverlayService::class.java)
            if (on) ctx.startForegroundService(i) else ctx.stopService(i)
        }
        fun refresh(ctx: Context) {
            ctx.startService(Intent(ctx, OverlayService::class.java).putExtra("refresh", true))
        }
        // Dipanggil MainActivity.onDestroy → force shutdown + revert
        fun shutdown(ctx: Context) {
            ctx.startService(Intent(ctx, OverlayService::class.java).putExtra("shutdown", true))
        }
    }
}
