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

    fun show(color: Int, sizePct: Int, type: Int, alphaPct: Int) {
        hide()
        if (!Settings.canDrawOverlays(ctx)) return
        val windowType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT, windowType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.CENTER }

        val base = 18f + (sizePct.coerceIn(10, 100) / 100f) * 30f
        val cv = CrosshairCanvas(ctx, color, base, type, alphaPct)
        view = cv
        wm.addView(cv, lp)
    }

    fun hide() { view?.let { runCatching { wm.removeView(it) } }; view = null }
}

class CrosshairCanvas(
    ctx: Context,
    color: Int,
    radius: Float,
    type: Int,
    alphaPct: Int
) : View(ctx) {
    private val a = alphaPct.coerceIn(0, 100) * 255 / 100
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = Color.argb(a, Color.red(color), Color.green(color), Color.blue(color))
        strokeWidth = 2f
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = Color.argb(a, Color.red(color), Color.green(color), Color.blue(color))
        style = Paint.Style.FILL
    }
    private val r = radius
    private val t = type

    override fun onMeasure(w: Int, h: Int) {
        val s = (r * 2 + 8).toInt()
        setMeasuredDimension(s, s)
    }

    override fun onDraw(canvas: Canvas) {
        val cx = width / 2f
        val cy = height / 2f
        val r = r
        val ring = r * 0.58f   // bunderan seimbang
        val gap = r * 0.18f
        val arm = r * 0.60f    // arm agak panjang dikit
        val dot = maxOf(r * 0.08f, 1.4f)
        when (t) {
            0 -> {
                canvas.drawCircle(cx, cy, ring, stroke)
                canvas.drawLine(cx, cy - gap - arm, cx, cy - gap, stroke)
                canvas.drawLine(cx, cy + gap, cx, cy + gap + arm, stroke)
                canvas.drawLine(cx - gap - arm, cy, cx - gap, cy, stroke)
                canvas.drawLine(cx + gap, cy, cx + gap + arm, cy, stroke)
                canvas.drawCircle(cx, cy, dot, fill)
            }
            1 -> {
                val b = r * 0.55f
                canvas.drawLine(cx - b, cy - b, cx - b * 0.45f, cy - b, stroke)
                canvas.drawLine(cx - b, cy - b, cx - b, cy - b * 0.45f, stroke)
                canvas.drawLine(cx + b, cy - b, cx + b * 0.45f, cy - b, stroke)
                canvas.drawLine(cx + b, cy - b, cx + b, cy - b * 0.45f, stroke)
                canvas.drawLine(cx - b, cy + b, cx - b * 0.45f, cy + b, stroke)
                canvas.drawLine(cx - b, cy + b, cx - b, cy + b * 0.45f, stroke)
                canvas.drawLine(cx + b, cy + b, cx + b * 0.45f, cy + b, stroke)
                canvas.drawLine(cx + b, cy + b, cx + b, cy + b * 0.45f, stroke)
                canvas.drawCircle(cx, cy, dot, fill)
            }
            2 -> canvas.drawCircle(cx, cy, maxOf(dot, 1.8f), fill)
            3 -> {
                canvas.drawCircle(cx, cy, ring, stroke)
                canvas.drawCircle(cx, cy, dot, fill)
            }
            4 -> {
                canvas.drawLine(cx, cy - gap - arm, cx, cy - gap, stroke)
                canvas.drawLine(cx, cy + gap, cx, cy + gap + arm, stroke)
                canvas.drawLine(cx - gap - arm, cy, cx - gap, cy, stroke)
                canvas.drawLine(cx + gap, cy, cx + gap + arm, cy, stroke)
                canvas.drawCircle(cx, cy, dot, fill)
            }
            5 -> {
                for (i in 1..3) {
                    val off = gap + arm * (i / 3f)
                    canvas.drawLine(cx, cy - off - 2f, cx, cy - off + 2f, stroke)
                    canvas.drawLine(cx, cy + off - 2f, cx, cy + off + 2f, stroke)
                    canvas.drawLine(cx - off - 2f, cy, cx - off + 2f, cy, stroke)
                    canvas.drawLine(cx + off - 2f, cy, cx + off + 2f, cy, stroke)
                }
                canvas.drawCircle(cx, cy, dot, fill)
            }
            else -> {
                canvas.drawCircle(cx, cy, ring, stroke)
                canvas.drawCircle(cx, cy, dot, fill)
            }
        }
    }
}
