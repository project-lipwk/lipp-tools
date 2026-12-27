package com.lipp.tools.service

import android.content.Context
import android.graphics.*
import android.os.Build
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import com.lipp.tools.util.Prefs

class CrosshairOverlay(private val ctx: Context, private val prefs: Prefs) {
    private val wm = ctx.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var view: CrosshairCanvas? = null
    private var lp: WindowManager.LayoutParams? = null

    fun show(color: Int, sizePct: Int, type: Int, alphaPct: Int) {
        hide()
        if (!Settings.canDrawOverlays(ctx)) return
        val windowType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE

        val flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            windowType,
            flags,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
            x = prefs.chPosX
            y = prefs.chPosY
        }
        lp = params

        // Pilih ukuran: Normal vs SensiUp (auto 2x)
        val ow = prefs.origW; val oh = prefs.origH; val od = prefs.origDpi
        val isResChanged = ow > 0 && oh > 0 && od > 0 &&
                (prefs.resW != ow || prefs.resH != oh || prefs.resDpi != od)
        val useSize = if (isResChanged) prefs.crosshairSizeAlt else sizePct
        val base = 18f + (useSize.coerceIn(10, 100) / 100f) * 30f
        val cv = CrosshairCanvas(ctx, color, base, type, alphaPct)
        view = cv
        wm.addView(cv, params)
    }

    fun updateSize(sizePct: Int) {
        val v = view ?: return
        val ow = prefs.origW; val oh = prefs.origH; val od = prefs.origDpi
        val isResChanged = ow > 0 && oh > 0 && od > 0 &&
                (prefs.resW != ow || prefs.resH != oh || prefs.resDpi != od)
        val useSize = if (isResChanged) prefs.crosshairSizeAlt else sizePct
        val base = 18f + (useSize.coerceIn(10, 100) / 100f) * 30f
        v.setRadius(base)
    }

    fun hide() { view?.let { runCatching { wm.removeView(it) } }; view = null; lp = null }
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
    private var r = radius
    private val t = type

    fun setRadius(v: Float) {
        r = v
        requestLayout()
        invalidate()
    }

    override fun onMeasure(w: Int, h: Int) {
        val s = (r * 2 + 8).toInt(); setMeasuredDimension(s, s)
    }

    override fun onDraw(canvas: Canvas) {
        val cx = width / 2f; val cy = height / 2f
        val ring = r * 0.58f
        val gap = r * 0.21f
        val arm = r * 0.39f
        val dot = maxOf(r * 0.10f, 2f)
        when (t) {
            0 -> { // Circle-Plus
                canvas.drawCircle(cx, cy, ring, stroke)
                canvas.drawLine(cx - gap - arm, cy, cx - gap, cy, stroke)
                canvas.drawLine(cx + gap, cy, cx + gap + arm, cy, stroke)
                canvas.drawLine(cx, cy - gap - arm, cx, cy - gap, stroke)
                canvas.drawLine(cx, cy + gap, cx, cy + gap + arm, stroke)
                canvas.drawCircle(cx, cy, dot, fill)
            }
            1 -> { // Bracket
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
            2 -> { // Dot
                canvas.drawCircle(cx, cy, maxOf(dot, 2.2f), fill)
            }
            3 -> { // Circle-Dot
                canvas.drawCircle(cx, cy, ring, stroke)
                canvas.drawCircle(cx, cy, dot, fill)
            }
            4 -> { // Plus
                canvas.drawLine(cx - gap - arm, cy, cx - gap, cy, stroke)
                canvas.drawLine(cx + gap, cy, cx + gap + arm, cy, stroke)
                canvas.drawLine(cx, cy - gap - arm, cx, cy - gap, stroke)
                canvas.drawLine(cx, cy + gap, cx, cy + gap + arm, stroke)
            }
            else -> {
                canvas.drawCircle(cx, cy, ring, stroke)
                canvas.drawCircle(cx, cy, dot, fill)
            }
        }
    }
}
