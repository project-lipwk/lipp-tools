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
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.*
import com.lipp.tools.shizuku.ShizukuManager
import com.lipp.tools.util.Prefs

class FloatingCrosshairPanel(
    private val ctx: Context,
    private val prefs: Prefs
) {
    private val wm = ctx.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var root: LinearLayout? = null
    private var fpsText: TextView? = null
    private val handler = Handler(Looper.getMainLooper())

    private val colors = listOf(
        Color.parseColor("#FF3B30"),
        Color.parseColor("#34C759"),
        Color.parseColor("#007AFF"),
        Color.parseColor("#FFD60A"),
        Color.parseColor("#FF2D92"),
        Color.parseColor("#32ADE6"),
        Color.parseColor("#FFFFFF")
    )

    private val fpsRunnable = object : Runnable {
        override fun run() {
            val tv = fpsText ?: return
            try {
                val out = ShizukuManager.exec("dumpsys SurfaceFlinger --latency")
                val lines = out.lines().map { it.trim() }.filter { it.isNotEmpty() }
                if (lines.size >= 2) {
                    val refreshNs = lines[0].toLongOrNull() ?: 0L
                    if (refreshNs > 0) {
                        val hz = (1_000_000_000.0 / refreshNs).toInt()
                        if (hz in 30..240) tv.text = "$hz FPS"
                    }
                }
            } catch (_: Throwable) {}
            handler.postDelayed(this, 1000)
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    fun show() {
        if (root != null) return
        val dp = ctx.resources.displayMetrics.density
        fun d(v: Int) = (v * dp).toInt()

        val bg = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = d(40).toFloat()
            setColor(Color.parseColor("#FF1A1A1F"))
            setStroke(d(1), Color.parseColor("#22FFFFFF"))
        }

        val container = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            background = bg
            elevation = d(8).toFloat()
            setPadding(d(22), d(12), d(22), d(12))
        }

        // ===== TOP ROW =====
        val topRow = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        // Ikon crosshair merah (klik → buka/tutup panel)
        val iconCrosshair = object : View(ctx) {
            override fun onDraw(canvas: Canvas) {
                super.onDraw(canvas)
                val cx = width / 2f
                val cy = height / 2f
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#E53935")
                    style = Paint.Style.STROKE
                    strokeWidth = 2.5f * dp
                }
                val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#E53935")
                    style = Paint.Style.FILL
                }
                val r = 8f * dp
                canvas.drawCircle(cx, cy, r, paint)
                canvas.drawCircle(cx, cy, r * 0.55f, fill)
                canvas.drawLine(cx - r - 3f * dp, cy, cx - r * 0.6f, cy, paint)
                canvas.drawLine(cx + r * 0.6f, cy, cx + r + 3f * dp, cy, paint)
                canvas.drawLine(cx, cy - r - 3f * dp, cx, cy - r * 0.6f, paint)
                canvas.drawLine(cx, cy + r * 0.6f, cx, cy + r + 3f * dp, paint)
            }
        }.apply {
            layoutParams = LinearLayout.LayoutParams(d(36), d(36)).apply {
                marginEnd = d(16)
            }
        }

        // FPS text (realtime)
        fpsText = TextView(ctx).apply {
            text = "-- FPS"
            setTextColor(Color.parseColor("#2196F3"))
            textSize = 14f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(d(4), 0, d(4), 0)
        }

        topRow.addView(iconCrosshair)
        topRow.addView(fpsText)

        // ===== PANEL CROSSHAIR SETTINGS =====
        val panel = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
            setPadding(0, d(10), 0, 4)
        }

        // Header "Crosshair Settings"
        val headerRow = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, d(8))
        }
        val headerIcon = TextView(ctx).apply {
            text = "◎"
            setTextColor(Color.parseColor("#E53935"))
            textSize = 16f
            setPadding(0, 0, d(6), 0)
        }
        val headerTitle = TextView(ctx).apply {
            text = "Crosshair Settings"
            setTextColor(Color.WHITE)
            textSize = 14f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }
        headerRow.addView(headerIcon)
        headerRow.addView(headerTitle)
        panel.addView(headerRow)

        // Ukuran slider
        val sizeLabel = TextView(ctx).apply {
            text = "Ukuran: ${prefs.crosshairSize}%"
            setTextColor(Color.parseColor("#B0B3C0"))
            textSize = 12f
        }
        panel.addView(sizeLabel)
        val sizeSeek = SeekBar(ctx).apply {
            max = 100
            progress = prefs.crosshairSize
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                    if (!fromUser) return
                    sizeLabel.text = "Ukuran: $p%"
                    prefs.crosshairSize = p
                    OverlayService.updateCrosshairSize(ctx, p)
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }
        panel.addView(sizeSeek)

        // Warna
        val colorLabel = TextView(ctx).apply {
            text = "Warna"
            setTextColor(Color.parseColor("#B0B3C0"))
            textSize = 12f
            setPadding(0, d(4), 0, d(4))
        }
        panel.addView(colorLabel)
        val colorRow = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        colors.forEach { c ->
            val v = View(ctx)
            v.layoutParams = LinearLayout.LayoutParams(d(22), d(22)).apply { marginEnd = d(6) }
            v.background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(c)
                if (prefs.crosshairColor == c) setStroke(d(2), Color.WHITE)
            }
            v.setOnClickListener {
                prefs.crosshairColor = c
                OverlayService.refresh(ctx, keepPanel = true)
            }
            colorRow.addView(v)
        }
        panel.addView(colorRow)

        // Bentuk
        val shapeLabel = TextView(ctx).apply {
            text = "Bentuk"
            setTextColor(Color.parseColor("#B0B3C0"))
            textSize = 12f
            setPadding(0, d(6), 0, d(4))
        }
        panel.addView(shapeLabel)
        val typeRow = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.START or Gravity.CENTER_VERTICAL
        }
        for (i in 0..4) {
            val view = object : View(ctx) {
                override fun onDraw(canvas: Canvas) {
                    super.onDraw(canvas)
                    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = if (prefs.crosshairType == i) Color.WHITE else Color.parseColor("#B0B3C0")
                        style = Paint.Style.STROKE
                        strokeWidth = 2.2f * dp
                    }
                    val cx = width / 2f
                    val cy = height / 2f
                    val r = 7f * dp
                    when (i) {
                        0 -> { // Circle-Plus
                            canvas.drawCircle(cx, cy, r, paint)
                            canvas.drawLine(cx - r - 3f * dp, cy, cx + r + 3f * dp, cy, paint)
                            canvas.drawLine(cx, cy - r - 3f * dp, cx, cy + r + 3f * dp, paint)
                        }
                        1 -> { // Bracket
                            val s = r * 0.75f; val len = 4.5f * dp
                            canvas.drawLine(cx - s, cy - s, cx - s + len, cy - s, paint)
                            canvas.drawLine(cx - s, cy - s, cx - s, cy - s + len, paint)
                            canvas.drawLine(cx + s, cy - s, cx + s - len, cy - s, paint)
                            canvas.drawLine(cx + s, cy - s, cx + s, cy - s + len, paint)
                            canvas.drawLine(cx - s, cy + s, cx - s + len, cy + s, paint)
                            canvas.drawLine(cx - s, cy + s, cx - s, cy + s - len, paint)
                            canvas.drawLine(cx + s, cy + s, cx + s - len, cy + s, paint)
                            canvas.drawLine(cx + s, cy + s, cx + s, cy + s - len, paint)
                        }
                        2 -> { // Dot
                            paint.style = Paint.Style.FILL
                            canvas.drawCircle(cx, cy, 2.5f * dp, paint)
                        }
                        3 -> { // Circle-Dot
                            canvas.drawCircle(cx, cy, r, paint)
                            paint.style = Paint.Style.FILL
                            canvas.drawCircle(cx, cy, 2f * dp, paint)
                        }
                        4 -> { // Plus
                            canvas.drawLine(cx - r, cy, cx + r, cy, paint)
                            canvas.drawLine(cx, cy - r, cx, cy + r, paint)
                        }
                    }
                }
            }.apply {
                layoutParams = LinearLayout.LayoutParams(d(34), d(34)).apply { marginEnd = d(4) }
                setOnClickListener {
                    prefs.crosshairType = i
                    OverlayService.refresh(ctx, keepPanel = true)
                }
            }
            typeRow.addView(view)
        }
        panel.addView(typeRow)

        container.addView(topRow)
        container.addView(panel)

        // Drag + click icon
        var startX = 0; var startY = 0
        var touchX = 0; var touchY = 0
        var lastDrag = 0L
        var moved = false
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

        // Toggle panel (fungsi)
        fun togglePanel() {
            val expanding = panel.visibility == View.GONE
            prefs.panelExpanded = expanding
            if (expanding) {
                panel.visibility = View.VISIBLE
                panel.alpha = 0f
                panel.scaleY = 0.6f
                panel.translationY = -d(10).toFloat()
                panel.pivotY = 0f
                panel.animate()
                    .alpha(1f)
                    .scaleY(1f)
                    .translationY(0f)
                    .setDuration(220)
                    .setInterpolator(DecelerateInterpolator())
                    .start()
            } else {
                panel.animate()
                    .alpha(0f)
                    .scaleY(0.6f)
                    .translationY(-d(10).toFloat())
                    .setDuration(180)
                    .setInterpolator(AccelerateInterpolator())
                    .withEndAction { panel.visibility = View.GONE }
                    .start()
            }
        }

        container.setOnTouchListener { _, ev ->
            when (ev.action) {
                MotionEvent.ACTION_DOWN -> {
                    startX = lp.x; startY = lp.y
                    touchX = ev.rawX.toInt(); touchY = ev.rawY.toInt()
                    moved = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val nx = startX + (ev.rawX.toInt() - touchX)
                    val ny = startY + (ev.rawY.toInt() - touchY)
                    if (Math.abs(nx - startX) > 5 || Math.abs(ny - startY) > 5) moved = true
                    val now = System.currentTimeMillis()
                    if ((nx != lp.x || ny != lp.y) && now - lastDrag >= 16) {
                        lp.x = nx; lp.y = ny
                        wm.updateViewLayout(container, lp)
                        lastDrag = now
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    prefs.panelX = lp.x
                    prefs.panelY = lp.y
                    if (!moved) {
                        val containerLeft = container.x
                        val midX = containerLeft + container.width / 2f
                        if (ev.rawX < midX) togglePanel()
                    }
                    true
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
