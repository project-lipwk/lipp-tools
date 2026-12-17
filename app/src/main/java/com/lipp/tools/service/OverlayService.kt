package com.lipp.tools.service

import android.app.*
import android.content.*
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.lipp.tools.R
import com.lipp.tools.util.Prefs

class OverlayService : Service() {
    private var crosshair: CrosshairOverlay? = null
    private var rogMonitor: RogMonitorOverlay? = null
    private var inGameHud: InGameHudOverlay? = null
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
        return START_STICKY
    }

    private fun refreshOverlays() {
        crosshair?.hide(); rogMonitor?.hide(); inGameHud?.hide()
        if (prefs.crosshairOn) crosshair = CrosshairOverlay(this).also {
            it.show(prefs.crosshairColor, prefs.crosshairSize, prefs.crosshairType, prefs.crosshairAlpha)
        }
        if (prefs.rogMonitor) rogMonitor = RogMonitorOverlay(this, prefs).also { it.show() }
        if (prefs.inGameHud) inGameHud = InGameHudOverlay(this, prefs).also { it.show() }

        if (!prefs.crosshairOn && !prefs.rogMonitor && !prefs.inGameHud) {
            stopForeground(true)
            stopSelf()
        }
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
        crosshair?.hide(); rogMonitor?.hide(); inGameHud?.hide()
    }

    companion object {
        fun toggle(ctx: Context, on: Boolean) {
            val i = Intent(ctx, OverlayService::class.java)
            if (on) ctx.startForegroundService(i) else ctx.stopService(i)
        }
        fun refresh(ctx: Context) {
            ctx.startService(Intent(ctx, OverlayService::class.java).putExtra("refresh", true))
        }
    }
}
