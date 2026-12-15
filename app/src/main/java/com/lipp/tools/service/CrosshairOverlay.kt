package com.lipp.tools.service
import android.content.Context
import android.graphics.*
import android.os.Build
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
class CrosshairOverlay(private val ctx: Context) {
    private val wm = ctx.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var view: View? = null
    fun show(color: Int, sizePct: Int, type: Int) {
        hide()
        if (!Settings.canDrawOverlays(ctx)) return
        val windowType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT, windowType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.CENTER }
        val base = 40f + (sizePct / 100f) * 80f
        val cv = CrosshairCanvas(ctx, color, base, type)
        view = cv
        wm.addView(cv, lp)
    }
    fun hide() { view?.let { runCatching { wm.removeView(it) } }; view = null }
}
class CrosshairCanvas(ctx: Context, private val color: Int, private val radius: Float, private val type: Int) : View(ctx) {
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = this@CrosshairCanvas.color; strokeWidth = 3f; style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = this@CrosshairCanvas.color; style = Paint.Style.FILL }
    override fun onMeasure(w: Int, h: Int) { val s = (radius * 2 + 12).toInt(); setMeasuredDimension(s, s) }
    override fun onDraw(canvas: Canvas) {
        val cx = width / 2f; val cy = height / 2f; val r = radius; val gap = r * 0.18f; val dot = r * 0.08f
        when (type) {
            0 -> {
                canvas.drawCircle(cx, cy, r * 0.55f, stroke)
                canvas.drawLine(cx, cy - r, cx, cy - gap, stroke); canvas.drawLine(cx, cy + gap, cx, cy + r, stroke)
                canvas.drawLine(cx - r, cy, cx - gap, cy, stroke); canvas.drawLine(cx + gap, cy, cx + r, cy, stroke)
            }
            1 -> {
                val b = r * 0.6f
                canvas.drawLine(cx - b, cy - b, cx - b * 0.3f, cy - b, stroke); canvas.drawLine(cx - b, cy - b, cx - b, cy - b * 0.3f, stroke)
                canvas.drawLine(cx + b, cy - b, cx + b * 0.3f, cy - b, stroke); canvas.drawLine(cx + b, cy - b, cx + b, cy - b * 0.3f, stroke)
                canvas.drawLine(cx - b, cy + b, cx - b * 0.3f, cy + b, stroke); canvas.drawLine(cx - b, cy + b, cx - b, cy + b * 0.3f, stroke)
                canvas.drawLine(cx + b, cy + b, cx + b * 0.3f, cy + b, stroke); canvas.drawLine(cx + b, cy + b, cx + b, cy + b * 0.3f, stroke)
                canvas.drawCircle(cx, cy, dot, fill)
            }
            2 -> canvas.drawCircle(cx, cy, maxOf(dot, 3f), fill)
            3 -> { canvas.drawCircle(cx, cy, r * 0.5f, stroke); canvas.drawCircle(cx, cy, dot, fill) }
            4 -> { canvas.drawLine(cx, cy - r, cx, cy + r, stroke); canvas.drawLine(cx - r, cy, cx + r, cy, stroke) }
            5 -> {
                for (i in 1..4) {
                    val off = r * (i / 4f)
                    canvas.drawLine(cx, cy - off, cx, cy - off + r * 0.12f, stroke); canvas.drawLine(cx, cy + off - r * 0.12f, cx, cy + off, stroke)
                    canvas.drawLine(cx - off, cy, cx - off + r * 0.12f, cy, stroke); canvas.drawLine(cx + off - r * 0.12f, cy, cx + off, cy, stroke)
                }
            }
            6 -> {
                canvas.drawCircle(cx, cy, r * 0.7f, stroke)
                canvas.drawLine(cx, cy - r, cx, cy - r * 0.75f, stroke); canvas.drawLine(cx, cy + r * 0.75f, cx, cy + r, stroke)
                canvas.drawLine(cx - r, cy, cx - r * 0.75f, cy, stroke); canvas.drawLine(cx + r * 0.75f, cy, cx + r, cy, stroke)
            }
            else -> { canvas.drawCircle(cx, cy, r * 0.5f, stroke); canvas.drawCircle(cx, cy, dot, fill) }
        }
    }
}
