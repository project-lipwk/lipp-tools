package com.lipp.tools.service

import android.content.Context
import android.graphics.*
import android.os.Build
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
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

        // flags: NOT_FOCUSABLE selalu + LAYOUT_IN_SCREEN
        // NOT_TOUCHABLE cuma saat BUKAN mode pindah → sentuhan crosshair diteruskan ke game
        // Saat mode pindah aktif (chMoveMode = true) → touchable → crosshair bisa di-drag
        var flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
        if (!prefs.chMoveMode) {
            flags = flags or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            windowType,
            flags,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            if (!prefs.chPosSet) gravity = Gravity.CENTER
            else { x = prefs.chPosX; y = prefs.chPosY }
        }
        lp = params

        val base = 18f + (sizePct.coerceIn(10, 100) / 100f) * 30f
        val cv = CrosshairCanvas(ctx, color, base, type, alphaPct)
        cv.setupDrag(wm, params, prefs)
        view = cv
        wm.addView(cv, params)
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
    private val r = radius
    private val t = type

    private var dragStartX = 0; private var dragStartY = 0
    private var baseX = 0; private var baseY = 0
    private var wmRef: WindowManager? = null
    private var lpRef: WindowManager.LayoutParams? = null
    private var prefsRef: Prefs? = null

    fun setupDrag(wm: WindowManager, lp: WindowManager.LayoutParams, prefs: Prefs) {
        wmRef = wm; lpRef = lp; prefsRef = prefs
    }

    override fun onMeasure(w: Int, h: Int) {
        val s = (r * 2 + 8).toInt(); setMeasuredDimension(s, s)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val wm = wmRef ?: return false
        val lp = lpRef ?: return false
        val prefs = prefsRef ?: return false
        // Kalau bukan mode pindah → tolak semua sentuhan (seharusnya FLAG_NOT_TOUCHABLE udah handle, tapi guard double)
        if (!prefs.chMoveMode) return false
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                dragStartX = event.rawX.toInt(); dragStartY = event.rawY.toInt()
                baseX = lp.x; baseY = lp.y
            }
            MotionEvent.ACTION_MOVE -> {
                lp.x = baseX + (event.rawX.toInt() - dragStartX)
                lp.y = baseY + (event.rawY.toInt() - dragStartY)
                runCatching { wm.updateViewLayout(this, lp) }
            }
            MotionEvent.ACTION_UP -> {
                prefs.chPosX = lp.x; prefs.chPosY = lp.y; prefs.chPosSet = true
            }
        }
        return true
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
