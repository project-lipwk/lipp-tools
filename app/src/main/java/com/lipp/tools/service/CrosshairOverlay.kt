package com.lipp.tools.service

import android.content.Context
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager

class CrosshairOverlay(private val ctx: Context) {
    private val wm = ctx.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var view: View? = null
    private var lp: WindowManager.LayoutParams? = null

    fun show(color: Int, size: Int, style: Int) {
        if (view != null) hide()
        if (!Settings.canDrawOverlays(ctx)) return

        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else WindowManager.LayoutParams.TYPE_PHONE

        lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
        }

        val px = when (size) { 0 -> 24f; 1 -> 40f; 2 -> 64f; else -> 40f }
        val cv = CrosshairView(ctx, color, px, style)
        view = cv
        wm.addView(cv, lp)
    }

    fun hide() {
        view?.let { runCatching { wm.removeView(it) } }
        view = null
    }
}

class CrosshairView(
    ctx: Context,
    private val color: Int,
    private val sizePx: Float,
    private val style: Int
) : View(ctx) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = this@CrosshairView.color
        strokeWidth = 3f
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = this@CrosshairView.color
        style = Paint.Style.FILL
    }

    override fun onMeasure(w: Int, h: Int) {
        setMeasuredDimension(sizePx.toInt() + 8, sizePx.toInt() + 8)
    }

    override fun onDraw(canvas: Canvas) {
        val cx = width / 2f
        val cy = height / 2f
        val r = sizePx / 2f

        when (style) {
            0 -> { // dot
                canvas.drawCircle(cx, cy, 4f, fill)
            }
            1 -> { // cross
                canvas.drawLine(cx, cy - r, cx, cy - 5f, paint)
                canvas.drawLine(cx, cy + 5f, cx, cy + r, paint)
                canvas.drawLine(cx - r, cy, cx - 5f, cy, paint)
                canvas.drawLine(cx + 5f, cy, cx + r, cy, paint)
                canvas.drawCircle(cx, cy, 2.5f, fill)
            }
            2 -> { // circle
                canvas.drawCircle(cx, cy, r * 0.7f, paint)
                canvas.drawCircle(cx, cy, 2.5f, fill)
            }
            else -> { // T-shape
                canvas.drawLine(cx - r, cy - r * 0.4f, cx + r, cy - r * 0.4f, paint)
                canvas.drawLine(cx, cy - r * 0.4f, cx, cy + r * 0.6f, paint)
                canvas.drawCircle(cx, cy, 2.5f, fill)
            }
        }
    }
}
