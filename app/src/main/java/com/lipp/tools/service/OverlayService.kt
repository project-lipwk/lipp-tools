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
    private var floatingPanel: FloatingCrosshairPanel? = null
    private var rogMonitor: RogMonitorOverlay? = null
    private lateinit var prefs: Prefs

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        instance = this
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
        crosshair?.hide(); rogMonitor?.hide(); floatingPanel?.hide()
        if (prefs.crosshairOn) {
            floatingPanel = FloatingCrosshairPanel(this, prefs).also { it.show() }
            crosshair = CrosshairOverlay(this, prefs).also {
                it.show(prefs.crosshairColor, prefs.crosshairSize, prefs.crosshairType, prefs.crosshairAlpha)
            }
        }
        if (prefs.rogMonitor) rogMonitor = RogMonitorOverlay(this, prefs).also { it.show() }
        if (!prefs.crosshairOn && !prefs.rogMonitor) {
            stopForeground(true); stopSelf()
        }
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        shutdownAll()
    }

    private fun shutdownAll() {
        crosshair?.hide(); crosshair = null
        floatingPanel?.hide(); floatingPanel = null
        rogMonitor?.hide(); rogMonitor = null
        if (ShizukuManager.isGranted()) {
            if (prefs.mouseTweaks) AdbTweaks.revertMouse()
            if (prefs.sensitivityDef) AdbTweaks.revertSensitivity()
            if (prefs.renderingGfx) AdbTweaks.revertRendering()
            if (prefs.touchManager) AdbTweaks.revertTouch()
            if (prefs.surfaceFlinger) AdbTweaks.applySurfaceFlinger(false)
            AdbTweaks.revertRefreshRate()
        }
        prefs.crosshairOn = false
        prefs.rogMonitor = false
        prefs.mouseTweaks = false
        prefs.sensitivityDef = false
        prefs.renderingGfx = false
        prefs.touchManager = false
        prefs.surfaceFlinger = false
        prefs.chMoveMode = false
        stopForeground(true)
        stopSelf()
    }

    private fun buildNotif(): Notification {
        val ch = "lipp_overlay"
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            nm.createNotificationChannel(NotificationChannel(ch, "Lipp Overlay", NotificationManager.IMPORTANCE_LOW))
        return NotificationCompat.Builder(this, ch)
            .setSmallIcon(R.drawable.ic_lipp).setContentTitle("Nova X")
            .setContentText("Overlay aktif").setOngoing(true).build()
    }

    override fun onDestroy() {
        super.onDestroy()
        instance = null
        crosshair?.hide(); rogMonitor?.hide(); floatingPanel?.hide()
    }

    companion object {
        var instance: OverlayService? = null

        fun updateCrosshairSize(ctx: Context, sizePct: Int) {
            val p = Prefs(ctx)
            val ow = p.origW; val oh = p.origH; val od = p.origDpi
            val changed = ow > 0 && oh > 0 && od > 0 && (p.resW != ow || p.resH != oh || p.resDpi != od)
            val use = if (changed) p.crosshairSizeAlt else sizePct
            instance?.crosshair?.updateSize(use)
        }

        fun refresh(ctx: Context, keepPanel: Boolean = false) {
            ctx.startService(Intent(ctx, OverlayService::class.java).putExtra("refresh", true))
        }

        fun toggle(ctx: Context, on: Boolean) {
            val p = Prefs(ctx)
            p.crosshairOn = on
            if (on) ctx.startService(Intent(ctx, OverlayService::class.java).putExtra("refresh", true))
            else ctx.startService(Intent(ctx, OverlayService::class.java).putExtra("shutdown", true))
        }

        fun shutdown(ctx: Context) {
            ctx.startService(Intent(ctx, OverlayService::class.java).putExtra("shutdown", true))
        }
    }
}
