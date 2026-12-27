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

        // GRAVITY = CENTER selalu — x/y = offset relatif dari tengah layar
        // (0,0) = tengah, +x = kanan, -x = kiri, +y = bawah, -y = atas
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

        val normalBase = 18f + (sizePct.coerceIn(10, 100) / 100f) * 30f
        // Kalau resolusi diubah lewat SensiUp (bukan original), crosshair ikut 2x
        val isResChanged = prefs.resW != 0 && prefs.resH != 0 &&
                (prefs.resW != prefs.origW || prefs.resH != prefs.origH || prefs.resDpi != prefs.origDpi)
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
        val lpNow = lp ?: return
        val normalBase = 18f + (sizePct.coerceIn(10, 100) / 100f) * 30f
        // Kalau resolusi diubah lewat SensiUp (bukan original), crosshair ikut 2x
        val isResChanged = prefs.resW != 0 && prefs.resH != 0 &&
                (prefs.resW != prefs.origW || prefs.resH != prefs.origH || prefs.resDpi != prefs.origDpi)
        val base = if (isResChanged) normalBase * 2f else normalBase
        v.setRadius(base)
        v.invalidate()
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
        strokeWidth = 2f; style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND
    }
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = Color.argb(a, Color.red(color), Color.green(color), Color.blue(color))
        style = Paint.Style.FILL
    }
    private var r = radius
    private val t = type

    fun setRadius(v: Float) { r = v; requestLayout(); invalidate() }

    override fun onMeasure(w: Int, h: Int) {
        val s = (r * 2 + 8).toInt(); setMeasuredDimension(s, s)
    }

    override fun onDraw(canvas: Canvas) {
        val cx = width / 2f; val cy = height / 2f
        val r = r; val ring = r * 0.58f; val gap = r * 0.28f
        val arm = r * 0.52f; val dot = maxOf(r * 0.10f, 2f)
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
            2 -> canvas.drawCircle(cx, cy, maxOf(dot, 2.2f), fill)
            3 -> { canvas.drawCircle(cx, cy, ring, stroke); canvas.drawCircle(cx, cy, dot, fill) }
            4 -> {
                canvas.drawLine(cx, cy - gap - arm, cx, cy - gap, stroke)
                canvas.drawLine(cx, cy + gap, cx, cy + gap + arm, stroke)
                canvas.drawLine(cx - gap - arm, cy, cx - gap, cy, stroke)
                canvas.drawLine(cx + gap, cy, cx + gap + arm, cy, stroke)
                canvas.drawCircle(cx, cy, dot, fill)
            }
            else -> { canvas.drawCircle(cx, cy, ring, stroke); canvas.drawCircle(cx, cy, dot, fill) }
        }
    }
}
