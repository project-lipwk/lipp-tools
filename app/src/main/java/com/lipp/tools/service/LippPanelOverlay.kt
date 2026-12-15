package com.lipp.tools.service
import android.content.Context
import android.graphics.*
import android.media.AudioManager
import android.os.BatteryManager
import android.os.Build
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import com.lipp.tools.monitor.CpuMonitor
import com.lipp.tools.monitor.MemMonitor
import com.lipp.tools.monitor.ThermalMonitor
import com.lipp.tools.shizuku.AdbTweaks
import com.lipp.tools.shizuku.ShizukuManager
import com.lipp.tools.util.Prefs

class LippPanelOverlay(private val ctx: Context, private val prefs: Prefs) {
    private val wm = ctx.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var view: LippPanelView? = null
    private var bubble: ToggleBubble? = null
    fun show() {
        hide()
        if (!Settings.canDrawOverlays(ctx)) return
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT, type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN, PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP; x = prefs.lippPosX; y = prefs.lippPosY }
        val v = LippPanelView(ctx, prefs, wm, lp)
        view = v; wm.addView(v, lp); v.start()
        val b = ToggleBubble(ctx) { v.toggleVisibility() }
        bubble = b
        val lpB = WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT, type, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT).apply { gravity = Gravity.START or Gravity.CENTER_VERTICAL; x = 4; y = 0 }
        wm.addView(b, lpB)
    }
    fun hide() {
        view?.stop(); view?.let { runCatching { wm.removeView(it) } }; view = null
        bubble?.let { runCatching { wm.removeView(it) } }; bubble = null
    }
}

class ToggleBubble(ctx: Context, private val onTap: () -> Unit) : View(ctx) {
    private val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#CC0A66C2"); style = Paint.Style.FILL }
    private val arrow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; style = Paint.Style.STROKE; strokeWidth = 3f }
    override fun onMeasure(w: Int, h: Int) { setMeasuredDimension(60, 60) }
    override fun onDraw(canvas: Canvas) {
        canvas.drawRoundRect(RectF(0f, 0f, width.toFloat(), height.toFloat()), 14f, 14f, bg)
        canvas.drawLine(18f, 22f, 30f, 30f, arrow); canvas.drawLine(30f, 30f, 18f, 38f, arrow)
        canvas.drawLine(38f, 22f, 50f, 30f, arrow); canvas.drawLine(50f, 30f, 38f, 38f, arrow)
    }
    override fun onTouchEvent(event: MotionEvent): Boolean { if (event.action == MotionEvent.ACTION_UP) onTap(); return true }
}

class LippPanelView(private val ctx: Context, private val prefs: Prefs, private val wm: WindowManager, private val lp: WindowManager.LayoutParams) : View(ctx) {
    private val density = resources.displayMetrics.density
    private val panelH = 150f * density
    private val topBarH = 34f * density
    private val sliderH = 46f * density
    private val gap = 10f * density
    private var visible = true

    private val bgFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val bgStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 3f * density; color = Color.WHITE }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; typeface = Typeface.DEFAULT_BOLD }
    private val smallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; typeface = Typeface.DEFAULT; textSize = 9f * density }
    private val bigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; typeface = Typeface.DEFAULT_BOLD; textSize = 26f * density }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; typeface = Typeface.DEFAULT_BOLD; textSize = 9f * density }
    private val iconCirclePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val iconPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; style = Paint.Style.STROKE; strokeWidth = 2f * density }
    private val gaugeFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
    private val sliderTrack = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#44FFFFFF"); strokeWidth = 3f * density }
    private val sliderActive = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeWidth = 4f * density }

    private var cpuGhz = 1.9f; private var ramGb = 6.3f; private var tempC = 37.9f
    private var fpsNow = 60; private var batteryPct = 66; private var timeStr = "20:40"
    private var brightness = 0.5f; private var volume = 0.5f

    private val quickItems = listOf("Network\nOptimizer", "60Hz", "Floating\ndisplay", "Auto Boost", "Master Touch", "Crosshair")

    // Eco biru, Balance merah, Beast ungu
    private val modeColors = listOf(Color.parseColor("#0A66C2"), Color.parseColor("#C62828"), Color.parseColor("#6A1B9A"))
    private val modeNames = listOf("Eco Mode", "Balance Mode", "Beast Mode")
    private val modeTextColors = listOf(Color.parseColor("#4FC3F7"), Color.parseColor("#FF5252"), Color.parseColor("#E040FB"))

    private val tick = object : Runnable {
        override fun run() {
            if (!visible) { postDelayed(this, 1000); return }
            cpuGhz = 1.2f + (CpuMonitor.readUsage() / 100f) * 2.2f
            ramGb = MemMonitor.readUsagePct(ctx) / 100f * 8f
            tempC = ThermalMonitor.readCpuTemp().let { if (it > 0) it else 37.9f }
            val bm = ctx.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
            batteryPct = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
            timeStr = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date())
            fpsNow = prefs.targetHz
            val am = ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            volume = am.getStreamVolume(AudioManager.STREAM_MUSIC) / am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).toFloat()
            brightness = Settings.System.getInt(ctx.contentResolver, Settings.System.SCREEN_BRIGHTNESS, 128) / 255f
            requestLayout(); invalidate(); postDelayed(this, 1000)
        }
    }
    fun start() { post(tick) }
    fun stop() { removeCallbacks(tick) }
    fun toggleVisibility() {
        visible = !visible
        lp.height = if (visible) WindowManager.LayoutParams.WRAP_CONTENT else 1
        lp.width = if (visible) WindowManager.LayoutParams.MATCH_PARENT else 1
        runCatching { wm.updateViewLayout(this, lp) }
        invalidate()
    }
    override fun onMeasure(w: Int, h: Int) {
        if (!visible) { setMeasuredDimension(1, 1); return }
        setMeasuredDimension(w, (topBarH + panelH + gap + sliderH + 12f * density).toInt())
    }
    override fun onDraw(canvas: Canvas) {
        if (!visible) return
        val w = width.toFloat(); val cx = w / 2f; val color = modeColors[prefs.lippMode]
        textPaint.textSize = 11f * density; textPaint.textAlign = Paint.Align.LEFT
        canvas.drawText("${fpsNow}FPS (${prefs.targetHz}Hz)   ${"%.1f".format(tempC)}°C", 24f * density, 22f * density, textPaint)
        textPaint.textSize = 16f * density; textPaint.textAlign = Paint.Align.CENTER
        canvas.drawText("Lipp Tools", cx, 24f * density, textPaint)
        textPaint.textSize = 11f * density; textPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText("$batteryPct   $timeStr", w - 24f * density, 22f * density, textPaint)

        val top = topBarH; val bottom = top + panelH; val inset = 34f * density
        val path = Path().apply { moveTo(inset, top); lineTo(w - inset, top); lineTo(w - inset * 0.6f, bottom); lineTo(inset * 0.6f, bottom); close() }
        bgFill.color = color; canvas.drawPath(path, bgFill); canvas.drawPath(path, bgStroke)

        bigPaint.textSize = 28f * density; bigPaint.textAlign = Paint.Align.LEFT
        canvas.drawText("%.2f".format(cpuGhz), 56f * density, top + 68f * density, bigPaint)
        labelPaint.textSize = 10f * density; canvas.drawText("CPU/GHz", 56f * density, top + 88f * density, labelPaint)
        drawGauge(canvas, 150f * density, top + 38f * density, 16f * density, 70f * density, cpuGhz / 3f)

        bigPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText("%.1f".format(ramGb), w - 56f * density, top + 68f * density, bigPaint)
        labelPaint.textAlign = Paint.Align.RIGHT; canvas.drawText("RAM/GB", w - 56f * density, top + 88f * density, labelPaint)
        drawGauge(canvas, w - 150f * density, top + 38f * density, 16f * density, 70f * density, ramGb / 12f)

        val startX = 200f * density; val endX = w - 200f * density
        val step = (endX - startX) / (quickItems.size - 1)
        val iconY = top + 52f * density; val r = 18f * density
        for (i in 0 until quickItems.size) {
            val ix = startX + step * i
            val active = when (i) { 0 -> prefs.networkOpt; 1 -> true; 2 -> prefs.floatingDisplay; 3 -> prefs.autoBoost; 4 -> prefs.masterTouch; 5 -> prefs.crosshairOn; else -> false }
            iconCirclePaint.color = if (active) color else Color.parseColor("#55000000")
            canvas.drawCircle(ix, iconY, r, iconCirclePaint)
            drawSimpleIcon(canvas, i, ix, iconY, r * 0.55f)
            labelPaint.textAlign = Paint.Align.CENTER; labelPaint.textSize = 8.5f * density
            val lines = quickItems[i].split("\n")
            for ((li, line) in lines.withIndex()) canvas.drawText(line, ix, iconY + r + 14f * density + li * 10f * density, labelPaint)
        }

        val modeName = modeNames[prefs.lippMode]
        val pillW = 130f * density; val pillH = 26f * density; val pillY = bottom - 6f * density
        val pillRect = RectF(cx - pillW / 2f, pillY, cx + pillW / 2f, pillY + pillH)
        bgFill.color = Color.parseColor("#CC000000"); canvas.drawRoundRect(pillRect, 6f * density, 6f * density, bgFill)
        bgStroke.strokeWidth = 2f * density; bgStroke.color = modeTextColors[prefs.lippMode]
        canvas.drawRoundRect(pillRect, 6f * density, 6f * density, bgStroke)
        textPaint.textSize = 12f * density; textPaint.textAlign = Paint.Align.CENTER
        canvas.drawText(modeName, cx, pillY + pillH * 0.68f, textPaint)

        val sliderY = bottom + gap + sliderH / 2f
        sliderActive.color = modeTextColors[prefs.lippMode]; sliderTrack.color = Color.parseColor("#44FFFFFF")
        drawSlider(canvas, 60f * density, w / 2f - 30f * density, sliderY, brightness, true)
        drawSlider(canvas, w / 2f + 30f * density, w - 60f * density, sliderY, volume, false)
    }
    private fun drawGauge(canvas: Canvas, x: Float, y: Float, w: Float, h: Float, pct: Float) {
        val segments = 6; val segH = h / segments
        for (i in 0 until segments) {
            gaugeFill.color = if ((i.toFloat() / segments) < pct) Color.WHITE else Color.parseColor("#55FFFFFF")
            canvas.drawRect(x, y + i * segH, x + w, y + i * segH + segH - 3f * density, gaugeFill)
        }
    }
    private fun drawSimpleIcon(canvas: Canvas, index: Int, cx: Float, cy: Float, r: Float) {
        when (index) {
            0 -> { for (k in 0..2) { val rad = r * (0.4f + k * 0.35f); canvas.drawArc(RectF(cx - rad, cy - rad, cx + rad, cy + rad), -120f, 60f, false, iconPaint) }; canvas.drawCircle(cx, cy + r * 0.6f, 2f * density, iconPaint) }
            1 -> { canvas.drawRect(cx - r, cy - r, cx + r, cy + r, iconPaint); smallPaint.textAlign = Paint.Align.CENTER; smallPaint.color = Color.WHITE; smallPaint.textSize = 7f * density; canvas.drawText("FPS", cx, cy + 2.5f * density, smallPaint) }
            2 -> { val p = Path().apply { moveTo(cx - r, cy); lineTo(cx - r * 0.4f, cy); lineTo(cx - r * 0.1f, cy - r * 0.8f); lineTo(cx + r * 0.2f, cy + r * 0.6f); lineTo(cx + r * 0.5f, cy); lineTo(cx + r, cy) }; canvas.drawPath(p, iconPaint) }
            3 -> { canvas.drawRoundRect(RectF(cx - r * 0.7f, cy - r * 0.5f, cx + r * 0.7f, cy + r * 0.5f), 3f, 3f, iconPaint); canvas.drawLine(cx - r * 0.3f, cy, cx + r * 0.3f, cy, iconPaint) }
            4 -> { canvas.drawCircle(cx, cy, r * 0.35f, iconPaint); canvas.drawCircle(cx, cy, r * 0.75f, iconPaint) }
            5 -> { canvas.drawCircle(cx, cy, r * 0.7f, iconPaint); canvas.drawLine(cx - r, cy, cx - r * 0.2f, cy, iconPaint); canvas.drawLine(cx + r * 0.2f, cy, cx + r, cy, iconPaint); canvas.drawLine(cx, cy - r, cx, cy - r * 0.2f, iconPaint); canvas.drawLine(cx, cy + r * 0.2f, cx, cy + r, iconPaint) }
        }
    }
    private fun drawSlider(canvas: Canvas, x1: Float, x2: Float, y: Float, pct: Float, left: Boolean) {
        sliderTrack.color = Color.parseColor("#44FFFFFF"); canvas.drawLine(x1, y, x2, y, sliderTrack)
        val px = x1 + (x2 - x1) * pct
        sliderActive.color = modeTextColors[prefs.lippMode]; canvas.drawLine(x1, y, px, y, sliderActive)
        val p = Path().apply { moveTo(px, y - 6f * density); lineTo(px + 6f * density, y); lineTo(px, y + 6f * density); lineTo(px - 6f * density, y); close() }
        canvas.drawPath(p, sliderActive)
        smallPaint.textAlign = Paint.Align.CENTER; smallPaint.color = Color.WHITE; smallPaint.textSize = 12f * density
        if (left) canvas.drawText("☀", x1 - 20f * density, y + 4f * density, smallPaint) else canvas.drawText("🔊", x2 + 20f * density, y + 4f * density, smallPaint)
    }
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!visible) return false
        val w = width.toFloat(); val top = topBarH; val bottom = top + panelH; val cx = w / 2f
        val startX = 200f * density; val endX = w - 200f * density
        val step = (endX - startX) / (quickItems.size - 1)
        val iconY = top + 52f * density; val r = 26f * density
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                for (i in 0 until quickItems.size) {
                    val ix = startX + step * i
                    if (Math.hypot((event.x - ix).toDouble(), (event.y - iconY).toDouble()) < r) { handleQuick(i); return true }
                }
                val pillY = bottom - 6f * density
                if (event.y in pillY..(pillY + 26f * density) && Math.abs(event.x - cx) < 70f * density) {
                    prefs.lippMode = (prefs.lippMode + 1) % 3; invalidate(); return true
                }
                val sliderY = bottom + gap + sliderH / 2f
                if (event.y in (sliderY - 20f * density)..(sliderY + 20f * density)) {
                    if (event.x < cx) {
                        val pct = ((event.x - 60f * density) / (cx - 30f * density - 60f * density)).coerceIn(0f, 1f)
                        brightness = pct
                        try { Settings.System.putInt(ctx.contentResolver, Settings.System.SCREEN_BRIGHTNESS, (pct * 255).toInt()) } catch (_: Exception) {}
                        invalidate(); return true
                    } else {
                        val pct = ((event.x - (cx + 30f * density)) / (w - 60f * density - (cx + 30f * density))).coerceIn(0f, 1f)
                        volume = pct
                        try { val am = ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager; val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC); am.setStreamVolume(AudioManager.STREAM_MUSIC, (pct * max).toInt(), 0) } catch (_: Exception) {}
                        invalidate(); return true
                    }
                }
            }
        }
        return true
    }
    private fun handleQuick(i: Int) {
        when (i) {
            0 -> { prefs.networkOpt = !prefs.networkOpt; if (ShizukuManager.isGranted()) AdbTweaks.networkOptimize(prefs.networkOpt) }
            1 -> { prefs.targetHz = if (prefs.targetHz == 60) 90 else if (prefs.targetHz == 90) 120 else 60; if (ShizukuManager.isGranted()) AdbTweaks.setRefreshRate(prefs.targetHz) }
            2 -> prefs.floatingDisplay = !prefs.floatingDisplay
            3 -> { prefs.autoBoost = !prefs.autoBoost; if (ShizukuManager.isGranted()) AdbTweaks.autoBoost(prefs.autoBoost) }
            4 -> { prefs.masterTouch = !prefs.masterTouch; if (ShizukuManager.isGranted()) AdbTweaks.masterTouch(prefs.masterTouch) }
            5 -> { prefs.crosshairOn = !prefs.crosshairOn; OverlayService.refresh(ctx) }
        }
        invalidate()
    }
}
