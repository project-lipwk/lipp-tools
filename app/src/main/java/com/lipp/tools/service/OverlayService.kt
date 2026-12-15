package com.lipp.tools.service

import android.app.*
import android.content.*
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.*
import android.widget.TextView
import androidx.core.app.NotificationCompat
import com.lipp.tools.R
import com.lipp.tools.monitor.CpuMonitor
import com.lipp.tools.monitor.FpsMonitor
import com.lipp.tools.monitor.MemMonitor
import com.lipp.tools.util.Prefs
import kotlinx.coroutines.*

class OverlayService : Service() {
    private lateinit var wm: WindowManager
    private var bubble: View? = null
    private var label: TextView? = null
    private var crosshair: CrosshairOverlay? = null
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private lateinit var prefs: Prefs

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        prefs = Prefs(this)
        wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        startForeground(101, buildNotif())
        if (Settings.canDrawOverlays(this)) {
            showBubble()
            scope.launch {
                while (isActive) {
                    val cpu = withContext(Dispatchers.IO) { CpuMonitor.readUsage() }
                    label?.text = "FPS ${FpsMonitor.lastFps} · CPU ${"%.0f".format(cpu)}% · MEM ${"%.0f".format(MemMonitor.readUsagePct(this@OverlayService))}%"
                    delay(1000)
                }
            }
        }
        if (prefs.crosshairOn) {
            crosshair = CrosshairOverlay(this).also {
                it.show(prefs.crosshairColor, prefs.crosshairSize, prefs.crosshairStyle)
            }
        }
    }

    private fun showBubble() {
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT, type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.START; x = 20; y = 80 }

        val tv = TextView(this).apply {
            setTextColor(0xFFE60012.toInt()); textSize = 12f
            setBackgroundColor(0xAA000000.toInt()); setPadding(20, 12, 20, 12); text = "LIPP"
        }
        label = tv; bubble = tv; wm.addView(tv, lp)
        tv.setOnTouchListener(object : View.OnTouchListener {
            var initX = 0; var initY = 0; var initLpX = 0; var initLpY = 0
            override fun onTouch(v: View?, e: MotionEvent): Boolean {
                when (e.action) {
                    MotionEvent.ACTION_DOWN -> { initX = e.rawX.toInt(); initY = e.rawY.toInt(); initLpX = lp.x; initLpY = lp.y }
                    MotionEvent.ACTION_MOVE -> { lp.x = initLpX + (e.rawX.toInt()-initX); lp.y = initLpY + (e.rawY.toInt()-initY); wm.updateViewLayout(v, lp) }
                }
                return true
            }
        })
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
        super.onDestroy(); scope.cancel()
        bubble?.let { runCatching { wm.removeView(it) } }
        crosshair?.hide()
    }

    companion object {
        fun toggle(ctx: Context, on: Boolean) {
            val i = Intent(ctx, OverlayService::class.java)
            if (on) ctx.startForegroundService(i) else ctx.stopService(i)
        }
    }
}
