package com.lipp.tools.service

import android.content.Context
import android.graphics.*
import android.os.BatteryManager
import android.os.Build
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import com.lipp.tools.monitor.CpuMonitor
import com.lipp.tools.monitor.FpsMonitor
import com.lipp.tools.monitor.MemMonitor
import com.lipp.tools.monitor.ThermalMonitor
import com.lipp.tools.util.Prefs
import java.text.SimpleDateFormat
import java.util.*

class RogMonitorOverlay(private val ctx: Context, private val prefs: Prefs) {
    private val wm = ctx.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var view: RogWidgetView? = null

    fun show() {
        hide()
        if (!Settings.canDrawOverlays(ctx)) return
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
            type, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = prefs.rogPosX; y = prefs.rogPosY
        }
        val v = RogWidgetView(ctx, prefs, wm, lp)
        view = v
        wm.addView(v, lp)
        v.start()
    }

    fun hide() { view?.stop(); view?.let { runCatching { wm.removeView(it) } }; view = null }
}

class RogWidgetView(
    private val ctx: Context, private val prefs: Prefs,
    private val wm: WindowManager, private val lp: WindowManager.LayoutParams
) : View(ctx) {
    private val density = resources.displayMetrics.density
    private val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#EE0B0B0D"); style = Paint.Style.FILL }
    private val border = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#552196F3"); style = Paint.Style.STROKE; strokeWidth = 1.5f * density }
    private val accent = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#2196F3"); style = Paint.Style.FILL }
    private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; typeface = Typeface.DEFAULT_BOLD }
    private val dim = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#99FFFFFF"); typeface = Typeface.DEFAULT }
    private val iconP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#2196F3"); style = Paint.Style.STROKE; strokeWidth = 1.6f * density }
    private val iconFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#2196F3"); style = Paint.Style.FILL }
    private val graphLine = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#64B5F6"); style = Paint.Style.STROKE; strokeWidth = 1.5f * density }
    private val graphBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#22FFFFFF"); style = Paint.Style.FILL }

    private var cpu = 0; private var ram = 0; private var temp = 0f
    private var bat = 0; private var fps = 0; private var hz = 60; private var time = ""
    private val cpuHist = ArrayDeque<Int>()
    private val fpsHist = ArrayDeque<Int>()
    private val maxHist = 60

    private val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
    private val tick = object : Runnable {
        override fun run() {
            cpu = CpuMonitor.readUsage().toInt()
            ram = MemMonitor.readUsagePct(ctx).toInt()
            temp = ThermalMonitor.readCpuTemp()
            val bm = ctx.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
            bat = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
            fps = FpsMonitor.lastFps
            hz = prefs.targetHz
            time = sdf.format(Date())
            cpuHist.addLast(cpu); if (cpuHist.size > maxHist) cpuHist.removeFirst()
            fpsHist.addLast(fps); if (fpsHist.size > maxHist) fpsHist.removeFirst()
            requestLayout(); invalidate()
            postDelayed(this, 1000)
        }
    }
    fun start() { post(tick) }
    fun stop() { removeCallbacks(tick) }

    private data class Cell(val label: String, val value: String, val kind: Int)
    private fun cells(): List<Cell> {
        val list = mutableListOf<Cell>()
        if (prefs.monCpu) list.add(Cell("CPU", "$cpu%", 0))
        if (prefs.monRam) list.add(Cell("RAM", "$ram%", 1))
        if (prefs.monTemp) list.add(Cell("TMP", if (temp > 0) "${"%.0f".format(temp)}°" else "—", 2))
        if (prefs.monBattery) list.add(Cell("BAT", "$bat%", 3))
        if (prefs.monFps) list.add(Cell("FPS", "$fps", 4))
        if (prefs.monGpu) list.add(Cell("GPU", "—", 5))
        if (prefs.monTime) list.add(Cell("TIME", time, 6))
        if (list.isEmpty()) list.add(Cell("LIPP", "$hz Hz", 4))
        return list
    }

    override fun onMeasure(w: Int, h: Int) {
        val c = cells()
        val cellW = 46f * density
        val width = (16f + cellW * c.size + 10f * density).toInt()
        val height = (38f * density + 34f * density).toInt()
        setMeasuredDimension(width, height)
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat(); val h = height.toFloat()
        val r = 10f * density
        canvas.drawRoundRect(RectF(0f, 0f, w, h), r, r, bg)
        canvas.drawRoundRect(RectF(0f, 0f, w, h), r, r, border)
        canvas.drawRoundRect(RectF(0f, 6f * density, 3.5f * density, h - 6f * density), 2f, 2f, accent)

        val list = cells()
        val cellW = 46f * density
        var x = 12f * density
        for (c in list) {
            val cx = x + 10f * density
            val cy = 14f * density
            drawIcon(canvas, c.kind, cx, cy, 4.6f * density)
            text.textSize = 10.5f * density; text.textAlign = Paint.Align.LEFT
            canvas.drawText(c.value, x + 18f * density, 17f * density, text)
            dim.textSize = 7.5f * density; dim.textAlign = Paint.Align.LEFT
            canvas.drawText(c.label, x + 18f * density, 28f * density, dim)
            x += cellW
        }

        // mini graph bar (CPU + FPS line)
        val gTop = 38f * density
        val gH = 30f * density
        val gLeft = 12f * density
        val gRight = w - 12f * density
        canvas.drawRoundRect(RectF(gLeft, gTop, gRight, gTop + gH), 4f * density, 4f * density, graphBg)
        drawLineGraph(canvas, cpuHist, gLeft, gTop, gRight, gTop + gH, 100f)
        drawLineGraph(canvas, fpsHist, gLeft, gTop, gRight, gTop + gH, 144f)
    }

    private fun drawLineGraph(canvas: Canvas, hist: ArrayDeque<Int>, l: Float, t: Float, r: Float, b: Float, maxV: Float) {
        if (hist.size < 2) return
        val stepX = (r - l) / (maxHist - 1)
        val path = Path()
        hist.forEachIndexed { i, v ->
            val px = l + stepX * i
            val py = b - (v.coerceIn(0, maxV.toInt()) / maxV) * (b - t)
            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        canvas.drawPath(path, graphLine)
    }

    private fun drawIcon(canvas: Canvas, kind: Int, cx: Float, cy: Float, r: Float) {
        when (kind) {
            0 -> { canvas.drawRect(cx - r * 0.7f, cy - r * 0.7f, cx + r * 0.7f, cy + r * 0.7f, iconP)
                canvas.drawLine(cx - r, cy - r * 0.3f, cx - r * 0.7f, cy - r * 0.3f, iconP)
                canvas.drawLine(cx + r * 0.7f, cy - r * 0.3f, cx + r, cy - r * 0.3f, iconP)
                canvas.drawLine(cx - r, cy + r * 0.3f, cx - r * 0.7f, cy + r * 0.3f, iconP)
                canvas.drawLine(cx + r * 0.7f, cy + r * 0.3f, cx + r, cy + r * 0.3f, iconP) }
            1 -> { for (i in 0..2) canvas.drawLine(cx - r, cy - r * 0.6f + i * r * 0.55f, cx + r, cy - r * 0.6f + i * r * 0.55f, iconP) }
            2 -> { canvas.drawRoundRect(RectF(cx - r * 0.25f, cy - r, cx + r * 0.25f, cy + r * 0.3f), 2f, 2f, iconP); canvas.drawCircle(cx, cy + r * 0.55f, r * 0.45f, iconFill) }
            3 -> { canvas.drawRoundRect(RectF(cx - r, cy - r * 0.55f, cx + r * 0.8f, cy + r * 0.55f), 2f, 2f, iconP); canvas.drawRect(cx + r * 0.8f, cy - r * 0.25f, cx + r, cy + r * 0.25f, iconFill) }
            4 -> { canvas.drawArc(RectF(cx - r, cy - r, cx + r, cy + r), -135f, 270f, false, iconP); canvas.drawLine(cx, cy, cx + r * 0.5f, cy - r * 0.4f, iconP) }
            5 -> { val p = Path().apply { moveTo(cx, cy - r); lineTo(cx + r, cy); lineTo(cx, cy + r); lineTo(cx - r, cy); close() }; canvas.drawPath(p, iconP) }
            6 -> { canvas.drawCircle(cx, cy, r * 0.85f, iconP); canvas.drawLine(cx, cy, cx, cy - r * 0.5f, iconP); canvas.drawLine(cx, cy, cx + r * 0.4f, cy, iconP) }
        }
    }

    private var startX = 0; private var startY = 0; private var baseX = 0; private var baseY = 0
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> { startX = event.rawX.toInt(); startY = event.rawY.toInt(); baseX = lp.x; baseY = lp.y }
            MotionEvent.ACTION_MOVE -> { lp.x = baseX + (event.rawX.toInt() - startX); lp.y = baseY + (event.rawY.toInt() - startY); runCatching { wm.updateViewLayout(this, lp) } }
            MotionEvent.ACTION_UP -> { prefs.rogPosX = lp.x; prefs.rogPosY = lp.y }
        }
        return true
    }
}
