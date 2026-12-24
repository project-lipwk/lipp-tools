package com.lipp.tools.service

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.*
import android.widget.*
import com.lipp.tools.shizuku.ShizukuManager
import com.lipp.tools.ui.crosshairColors
import com.lipp.tools.util.Prefs

class FloatingCrosshairPanel(
    private val ctx: Context,
    private val prefs: Prefs
) {
    private val wm = ctx.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var root: LinearLayout? = null
    private var fpsText: TextView? = null
    private val handler = Handler(Looper.getMainLooper())

    private val fpsRunnable = object : Runnable {
        override fun run() {
            try {
                val fps = ShizukuManager.exec("dumpsys SurfaceFlinger --latency")
                    .lines()
                    .firstOrNull { it.trim().all { c -> c.isDigit() } && it.trim().length > 3 }
                    ?.trim()?.toLongOrNull() ?: 0L
                if (fps > 0) {
                    val ms = fps / 1_000_000.0
                    val cur = if (ms > 0) (1000.0 / ms).toInt() else 0
                    fpsText?.text = "$cur FPS"
                }
            } catch (_: Throwable) {}
            handler.postDelayed(this, 500)
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    fun show() {
        if (root != null) return
        val dp = ctx.resources.displayMetrics.density
        fun d(v: Int) = (v * dp).toInt()

        val container = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(d(12), d(8), d(12), d(8))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = d(22).toFloat()
                setColor(Color.parseColor("#CC14161C"))
                setStroke(d(1), Color.parseColor("#66FFFFFF"))
            }
            elevation = d(8).toFloat()
        }

        val topRow = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        fpsText = TextView(ctx).apply {
            text = "-- FPS"
            setTextColor(Color.parseColor("#2196F3"))
            textSize = 13f
        }
        val btnCfg = TextView(ctx).apply {
            text = "⚙"
            setTextColor(Color.WHITE)
            textSize = 16f
            setPadding(d(8), 0, d(8), 0)
        }
        val btnClose = TextView(ctx).apply {
            text = "✕"
            setTextColor(Color.parseColor("#FF5252"))
            textSize = 14f
            setPadding(d(8), 0, 0, 0)
        }
        val spacer = View(ctx).apply {
            layoutParams = LinearLayout.LayoutParams(d(24), d(20))
        }
        val dragGap = View(ctx).apply {
            layoutParams = LinearLayout.LayoutParams(d(40), d(24))
        }
        // Urutan: X | spacer | gear | dragGap | FPS
        topRow.addView(btnClose)
        topRow.addView(spacer)
        topRow.addView(btnCfg)
        topRow.addView(dragGap)
        topRow.addView(fpsText)

        val panel = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
            setPadding(0, d(8), 0, 0)
        }

        val typeRow = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL }
        val types = listOf("⊕","◱","·","⊙","+")
        types.forEachIndexed { i, glyph ->
            val tv = TextView(ctx).apply {
                text = glyph
                textSize = 18f
                setTextColor(Color.WHITE)
                setPadding(d(10), d(6), d(10), d(6))
                setOnClickListener {
                    prefs.crosshairType = i
                    OverlayService.refresh(ctx)
                }
            }
            typeRow.addView(tv)
        }

        val colorRow = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL }
        crosshairColors.forEach { c ->
            val v = View(ctx)
            v.layoutParams = LinearLayout.LayoutParams(d(20), d(20)).apply { marginEnd = d(6) }
            v.setBackgroundColor(c)
            v.setOnClickListener {
                prefs.crosshairColor = c
                OverlayService.refresh(ctx)
            }
            colorRow.addView(v)
        }

        panel.addView(typeRow)
        panel.addView(colorRow)
        container.addView(topRow)
        container.addView(panel)

        btnCfg.setOnClickListener {
            panel.visibility = if (panel.visibility == View.GONE) View.VISIBLE else View.GONE
        }
        btnClose.setOnClickListener {
            prefs.crosshairOn = false
            OverlayService.shutdown(ctx)
        }

        var startX = 0; var startY = 0
        var touchX = 0; var touchY = 0
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )
        lp.gravity = Gravity.TOP or Gravity.START
        val hasSaved = prefs.panelX != 0 || prefs.panelY != 0
        lp.x = if (hasSaved) prefs.panelX else d(16)
        lp.y = if (hasSaved) prefs.panelY else d(100)

        container.setOnTouchListener { _, ev ->
            when (ev.action) {
                MotionEvent.ACTION_DOWN -> {
                    startX = lp.x; startY = lp.y
                    touchX = ev.rawX.toInt(); touchY = ev.rawY.toInt()
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    lp.x = startX + (ev.rawX.toInt() - touchX)
                    lp.y = startY + (ev.rawY.toInt() - touchY)
                    wm.updateViewLayout(container, lp)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    prefs.panelX = lp.x
                    prefs.panelY = lp.y
                    false
                }
                else -> false
            }
        }

        wm.addView(container, lp)
        root = container
        handler.post(fpsRunnable)
    }

    fun hide() {
        handler.removeCallbacks(fpsRunnable)
        root?.let { try { wm.removeView(it) } catch (_: Throwable) {} }
        root = null
    }
}
