package com.lipp.tools.service

import android.content.Context
import android.graphics.*
import android.os.Build
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import com.lipp.tools.util.Prefs

class FakeFpsOverlay(private val ctx: Context, private val prefs: Prefs) {
    private val wm = ctx.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var view: FpsView? = null

    fun show() {
        hide()
        if (!Settings.canDrawOverlays(ctx)) return
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT, type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.END; x = 24; y = 120 }
        val v = FpsView(ctx, prefs)
        view = v; wm.addView(v, lp); v.start()
    }

    fun hide() { view?.stop(); view?.let { runCatching { wm.removeView(it) } }; view = null }
}

class FpsView(private val ctx: Context, private val prefs: Prefs) : View(ctx) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2196F3"); textSize = 28f; typeface = Typeface.DEFAULT_BOLD
    }
    private val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#CC0B0D12"); style = Paint.Style.FILL
    }
    private var count = 0
    private var counter = 0
    private val tick = object : Runnable {
        override fun run() {
            counter += (prefs.fakeFpsTarget / 60).coerceAtLeast(1)
            requestLayout(); invalidate(); postDelayed(this, 16)
        }
    }
    private val sec = object : Runnable {
        override fun run() { count = counter; counter = 0; postDelayed(this, 1000) }
    }
    fun start() { post(tick); post(sec) }
    fun stop() { removeCallbacks(tick); removeCallbacks(sec) }
    override fun onMeasure(w: Int, h: Int) {
        val size = 18f + prefs.fakeFpsSize * 2f
        paint.textSize = size
        val tw = paint.measureText("FPS $count")
        setMeasuredDimension((tw + 30).toInt(), (size + 24).toInt())
    }
    override fun onDraw(canvas: Canvas) {
        canvas.drawRoundRect(RectF(0f, 0f, width.toFloat(), height.toFloat()), 8f, 8f, bg)
        val fm = paint.fontMetrics
        val ty = height / 2f - (fm.ascent + fm.descent) / 2f
        canvas.drawText("FPS $count", 15f, ty, paint)
    }
}
