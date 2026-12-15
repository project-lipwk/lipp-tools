package com.lipp.tools.service
import android.content.Context
import android.graphics.*
import android.os.BatteryManager
import android.os.Build
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import com.lipp.tools.monitor.CpuMonitor
import com.lipp.tools.monitor.MemMonitor
import com.lipp.tools.monitor.ThermalMonitor
import com.lipp.tools.util.Prefs
import java.text.SimpleDateFormat
import java.util.*
class RogMonitorOverlay(private val ctx: Context, private val prefs: Prefs) {
    private val wm = ctx.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var view: MonitorView? = null
    fun show() {
        hide()
        if (!Settings.canDrawOverlays(ctx)) return
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT, type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL; y = 12 }
        val v = MonitorView(ctx, prefs); view = v; wm.addView(v, lp); v.start()
    }
    fun hide() { view?.stop(); view?.let { runCatching { wm.removeView(it) } }; view = null }
}
class MonitorView(private val ctx: Context, private val prefs: Prefs) : View(ctx) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 24f; typeface = Typeface.DEFAULT_BOLD }
    private val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#CC0E0E10"); style = Paint.Style.FILL }
    private val dot = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E60012"); style = Paint.Style.FILL }
    private var text = "LIPP"
    private val fmt = SimpleDateFormat("HH:mm", Locale.getDefault())
    private val runnable = object : Runnable { override fun run() { refresh(); postDelayed(this, 1000) } }
    fun start() { post(runnable) }
    fun stop() { removeCallbacks(runnable) }
    private fun refresh() {
        val sb = StringBuilder()
        if (prefs.monCpu) sb.append("CPU ${"%.0f".format(CpuMonitor.readUsage())}% ")
        if (prefs.monRam) sb.append("RAM ${"%.0f".format(MemMonitor.readUsagePct(ctx))}% ")
        if (prefs.monBattery) { val bm = ctx.getSystemService(Context.BATTERY_SERVICE) as BatteryManager; sb.append("BAT ${bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)}% ") }
        if (prefs.monTemp) { val t = ThermalMonitor.readCpuTemp(); if (t > 0) sb.append("TEMP ${"%.0f".format(t)}°C ") }
        if (prefs.monFps) sb.append("FPS ${com.lipp.tools.monitor.FpsMonitor.lastFps} ")
        if (prefs.monGpu) sb.append("GPU — ")
        if (prefs.monTime) sb.append(fmt.format(Date()) + " ")
        text = sb.toString().trim()
        requestLayout(); invalidate()
    }
    override fun onMeasure(w: Int, h: Int) { paint.textSize = 24f; val tw = paint.measureText(text) + 54f; setMeasuredDimension(maxOf(tw.toInt(), 160), 44) }
    override fun onDraw(canvas: Canvas) {
        canvas.drawRoundRect(RectF(0f, 0f, width.toFloat(), height.toFloat()), 10f, 10f, bg)
        canvas.drawCircle(16f, height / 2f, 5f, dot)
        val fm = paint.fontMetrics; val ty = height / 2f - (fm.ascent + fm.descent) / 2f
        canvas.drawText(text, 28f, ty, paint)
    }
}
