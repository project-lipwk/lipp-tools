package com.lipp.tools.service

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.*
import android.view.animation.OvershootInterpolator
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
    private var lastFrameCount = 0L
    private var lastFrameTime = 0L

    private val fpsRunnable = object : Runnable {
        override fun run() {
            val tv = fpsText ?: return
            try {
                val fps = readRealtimeFps()
                if (fps > 0) tv.text = "$fps FPS"
            } catch (_: Throwable) {}
            handler.postDelayed(this, 500)
        }
    }

    private fun readRealtimeFps(): Int {
        try {
            val now = System.currentTimeMillis()
            val out = ShizukuManager.exec("dumpsys SurfaceFlinger --latency")
            val lines = out.lines().map { it.trim() }.filter { it.isNotEmpty() }
            if (lines.size >= 2) {
                val refreshNs = lines[0].toLongOrNull() ?: 0L
                if (refreshNs > 0) {
                    val hz = (1_000_000_000.0 / refreshNs).toInt()
                    if (hz in 30..240) return hz
                }
            }
            val gfx = ShizukuManager.exec("dumpsys gfxinfo | grep 'Total frames rendered'")
            val total = Regex("Total frames rendered:\\s*(\\d+)").find(gfx)?.groupValues?.get(1)?.toLongOrNull() ?: 0L
            if (lastFrameTime > 0 && total > lastFrameCount) {
                val dt = (now - lastFrameTime) / 1000.0
                val fps = ((total - lastFrameCount) / dt).toInt()
                lastFrameCount = total
                lastFrameTime = now
                if (fps in 1..240) return fps
            }
            lastFrameCount = total
            lastFrameTime = now
        } catch (_: Throwable) {}
        return 0
    }

    @SuppressLint("ClickableViewAccessibility")
    fun show() {
        if (root != null) return
        val dp = ctx.resources.displayMetrics.density
        fun d(v: Int) = (v * dp).toInt()

        val container = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(d(6), d(7), d(6), d(7))
            minimumWidth = d(160)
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
        val btnCfg = TextView(ctx).apply {
            text = "⚙"
            setTextColor(Color.WHITE)
            textSize = 14f
            setPadding(d(14), 0, d(8), 0)
        }
        fpsText = TextView(ctx).apply {
            text = "-- FPS"
            setTextColor(Color.parseColor("#2196F3"))
            textSize = 12f
            setPadding(d(8), 4, d(8), 4)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { marginEnd = d(10) }
        }
        val spacer = View(ctx).apply {
            layoutParams = LinearLayout.LayoutParams(d(24), d(20))
        }
        val pushRight = View(ctx).apply {
            layoutParams = LinearLayout.LayoutParams(0, 1).apply { weight = 1f }
        }
        topRow.addView(spacer)
        val btnTune = object : View(ctx) {
            override fun onDraw(canvas: Canvas) {
                super.onDraw(canvas)
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE
                    style = Paint.Style.STROKE
                    strokeWidth = 1.8f * dp
                }
                val w = width.toFloat()
                val h = height.toFloat()
                val r = 3.2f * dp
                val y1 = h * 0.33f
                canvas.drawLine(w * 0.12f, y1, w * 0.88f, y1, paint)
                canvas.drawCircle(w * 0.68f, y1, r, paint)
                val y2 = h * 0.67f
                canvas.drawLine(w * 0.12f, y2, w * 0.88f, y2, paint)
                canvas.drawCircle(w * 0.34f, y2, r, paint)
            }
        }.apply {
            layoutParams = LinearLayout.LayoutParams(d(26), d(26)).apply { marginEnd = d(4) }
            setOnClickListener {
                container.animate().scaleX(0.95f).scaleY(0.95f).setDuration(80)
                    .withEndAction {
                        container.animate().scaleX(1f).scaleY(1f).setDuration(200)
                            .setInterpolator(OvershootInterpolator(1.4f)).start()
                    }.start()
            }
        }
        topRow.addView(btnCfg)
        topRow.addView(btnTune)
        topRow.addView(pushRight)
        topRow.addView(fpsText)

        val panel = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            visibility = if (prefs.panelExpanded) View.VISIBLE else View.GONE
            setPadding(0, d(7), 0, 0)
        }

        val typeRow = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val types = listOf("", "⊞", "•", "◎", "＋")
        val typeSizes = listOf(18f, 18f, 14f, 22f, 18f)
        types.forEachIndexed { i, glyph ->
            val view: View = if (i == 0 || i == 1) {
                object : View(ctx) {
                    override fun onDraw(canvas: Canvas) {
                        super.onDraw(canvas)
                        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = Color.WHITE
                            style = Paint.Style.STROKE
                            strokeWidth = 2f * dp
                        }
                        val cx = width / 2f
                        val cy = height / 2f
                        val r = 7f * dp
                        if (i == 0) {
                            canvas.drawCircle(cx, cy, r, paint)
                        } else {
                            canvas.drawRect(cx - r, cy - r, cx + r, cy + r, paint)
                        }
                        canvas.drawLine(cx - r - 3f * dp, cy, cx + r + 3f * dp, cy, paint)
                        canvas.drawLine(cx, cy - r - 3f * dp, cx, cy + r + 3f * dp, paint)
                    }
                }.apply {
                    layoutParams = LinearLayout.LayoutParams(d(34), d(34)).apply {
                        marginEnd = d(4)
                    }
                    setOnClickListener {
                        prefs.crosshairType = i
                        OverlayService.refresh(ctx, keepPanel = true)
                    }
                }
            } else {
                TextView(ctx).apply {
                    text = glyph
                    textSize = typeSizes[i]
                    setTextColor(Color.WHITE)
                    setPadding(d(6), d(6), d(6), d(6))
                    setOnClickListener {
                        prefs.crosshairType = i
                        OverlayService.refresh(ctx, keepPanel = true)
                    }
                }
            }
            typeRow.addView(view)
        }

        val colorRow = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL }
        crosshairColors.forEach { c ->
            val v = View(ctx)
            v.layoutParams = LinearLayout.LayoutParams(d(20), d(20)).apply { marginEnd = d(6) }
            v.setBackgroundColor(c)
            v.setOnClickListener {
                prefs.crosshairColor = c
                OverlayService.refresh(ctx, keepPanel = true)
            }
            colorRow.addView(v)
        }

        panel.addView(typeRow)
        panel.addView(colorRow)
        container.addView(topRow)
        container.addView(panel)

        btnCfg.setOnClickListener {
            btnCfg.animate()
                .scaleX(0.8f).scaleY(0.8f)
                .setDuration(90)
                .withEndAction {
                    btnCfg.animate()
                        .scaleX(1f).scaleY(1f)
                        .setDuration(160)
                        .setInterpolator(OvershootInterpolator(1.6f))
                        .start()
                }
                .start()
            val vis = if (panel.visibility == View.GONE) View.VISIBLE else View.GONE
            panel.visibility = vis
            prefs.panelExpanded = vis == View.VISIBLE
        }

        var dragAllowed = true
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
                    container.animate().scaleX(1.04f).scaleY(1.04f).setDuration(120).start()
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
                    container.animate().scaleX(1f).scaleY(1f).setDuration(120).start()
                    true
                }
                else -> false
            }
        }

        container.post {
            container.pivotX = container.width / 2f
            container.pivotY = container.height / 2f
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
