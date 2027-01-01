package com.novax.pro.service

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
import com.novax.pro.shizuku.ShizukuManager
import com.novax.pro.util.Prefs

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
            handler.postDelayed(this, 1200)
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    fun show() {
        if (root != null) return
        val dp = ctx.resources.displayMetrics.density
        fun d(v: Int) = (v * dp).toInt()

        val glass = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = d(22).toFloat()
            colors = intArrayOf(
                Color.parseColor("#E614151C"),
                Color.parseColor("#D90B0C11")
            )
            orientation = GradientDrawable.Orientation.TL_BR
            setStroke(d(1), Color.parseColor("#55FFFFFF"))
        }

        val container = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(d(12), d(6), d(12), d(6))
            minimumWidth = d(130)
            background = glass
            elevation = d(10).toFloat()
        }

        val topRow = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(d(2), d(2), d(2), d(2))
            minimumHeight = d(30)
        }
        val btnCfg = object : View(ctx) {
            override fun onDraw(canvas: Canvas) {
                super.onDraw(canvas)
                val cx = width / 2f
                val cy = height / 2f
                val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#E53935")
                    style = Paint.Style.STROKE
                    strokeWidth = 2.4f * dp
                }
                val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#E53935")
                    style = Paint.Style.FILL
                }
                val r = 6f * dp
                // Lingkaran tipis
                canvas.drawCircle(cx, cy, r, stroke)
                // Dot tengah
                canvas.drawCircle(cx, cy, 1.6f * dp, fill)
                // 4 garis silang menembus lingkaran
                canvas.drawLine(cx - r - 3f * dp, cy, cx - r * 0.3f, cy, stroke)
                canvas.drawLine(cx + r * 0.3f, cy, cx + r + 3f * dp, cy, stroke)
                canvas.drawLine(cx, cy - r - 3f * dp, cx, cy - r * 0.3f, stroke)
                canvas.drawLine(cx, cy + r * 0.3f, cx, cy + r + 3f * dp, stroke)
            }
        }.apply {
            layoutParams = LinearLayout.LayoutParams(d(26), d(26)).apply { setPadding(d(4), 0, d(4), 0) }
        }
        val fpsText = TextView(ctx).apply {
            text = "-- FPS"
            setTextColor(Color.WHITE)
            textSize = 12f
            setPadding(d(8), d(2), d(8), d(2))
        }
        topRow.addView(View(ctx).apply { layoutParams = LinearLayout.LayoutParams(0, 1).apply { weight = 1f } })
        topRow.addView(btnCfg)
        topRow.addView(fpsText)
        topRow.addView(View(ctx).apply { layoutParams = LinearLayout.LayoutParams(0, 1).apply { weight = 1f } })

        // ===== PANEL CROSSHAIR SETTINGS =====
        val panel = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            visibility = if (prefs.panelExpanded) View.VISIBLE else View.GONE
            setPadding(d(12), d(10), d(12), d(8))
        }

        // Header
        val headerRow = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, d(8))
        }
        val icon = TextView(ctx).apply {
            text = ""
            setTextColor(Color.WHITE)
            textSize = 20f
            setPadding(0, 0, d(6), 0)
        }
        val title = TextView(ctx).apply {
            text = ""
            setTextColor(Color.WHITE)
            textSize = 15f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }
        headerRow.addView(icon)
        headerRow.addView(title)
        panel.addView(headerRow)

        // Ukuran (SeekBar standar, mulus)
        val sizeLabel = TextView(ctx).apply {
            text = "Ukuran: ${prefs.crosshairSize.coerceIn(0, 100)}%"
            setTextColor(Color.parseColor("#B0B3C0"))
            textSize = 12f
        }
        panel.addView(sizeLabel)
        val sizeSeek = SeekBar(ctx).apply {
            max = 100
            progress = prefs.crosshairSize.coerceIn(0, 100)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                    if (!fromUser) return
                    sizeLabel.text = "Ukuran: $p%"
                    prefs.crosshairSize = p
                    OverlayService.updateCrosshairSize(ctx, p)
                    // sync ke overlay langsung
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
            setOnTouchListener { v, ev ->
                val sb = v as? SeekBar ?: return@setOnTouchListener false
                when (ev.action) {
                    MotionEvent.ACTION_DOWN -> {
                        v.parent?.requestDisallowInterceptTouchEvent(true)
                        val frac = (ev.x / v.width.toFloat()).coerceIn(0f, 1f)
                        sb.progress = (frac * 100f).toInt()
                        sizeLabel.text = "Ukuran: ${sb.progress}%"
                        prefs.crosshairSize = sb.progress
                        OverlayService.updateCrosshairSize(ctx, sb.progress)
                        true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        val frac = (ev.x / v.width.toFloat()).coerceIn(0f, 1f)
                        sb.progress = (frac * 100f).toInt()
                        sizeLabel.text = "Ukuran: ${sb.progress}%"
                        prefs.crosshairSize = sb.progress
                        OverlayService.updateCrosshairSize(ctx, sb.progress)
                        true
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        v.parent?.requestDisallowInterceptTouchEvent(false)
                        true
                    }
                    else -> false
                }
            }
        }
        panel.addView(sizeSeek)

        // Warna
        val warnaLabel = TextView(ctx).apply {
            text = "Warna"
            setTextColor(Color.parseColor("#B0B3C0"))
            textSize = 12f
            setPadding(0, d(6), 0, d(4))
        }
        panel.addView(warnaLabel)
        val colorRow = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.START
        }
        colors.forEach { c ->
            val v = View(ctx)
            v.layoutParams = LinearLayout.LayoutParams(d(26), d(26)).apply { marginEnd = d(6) }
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
        val bentukLabel = TextView(ctx).apply {
            text = "Bentuk"
            setTextColor(Color.parseColor("#B0B3C0"))
            textSize = 12f
            setPadding(0, d(8), 0, d(4))
        }
        panel.addView(bentukLabel)
        val typeRow = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.START or Gravity.CENTER_VERTICAL
        }
        val typeCount = 5
        for (i in 0 until typeCount) {
            val view = object : View(ctx) {
                override fun onDraw(canvas: Canvas) {
                    super.onDraw(canvas)
                    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = if (prefs.crosshairType == i) Color.WHITE else Color.parseColor("#B0B3C0")
                        style = Paint.Style.STROKE
                        strokeWidth = 2.8f * dp
                    }
                    val cx = width / 2f
                    val cy = height / 2f
                    val r = 5f * dp
                    when (i) {
                        0 -> { // Circle-Plus (debug-3 type 0)
                            canvas.drawCircle(cx, cy, r, paint)
                            canvas.drawLine(cx - r - 3f * dp, cy, cx + r + 3f * dp, cy, paint)
                            canvas.drawLine(cx, cy - r - 3f * dp, cx, cy + r + 3f * dp, paint)
                        }
                        1 -> { // Bracket (debug-3 type 1)
                            val s = r * 0.75f
                            val len = 4.5f * dp
                            canvas.drawLine(cx - s, cy - s, cx - s + len, cy - s, paint)
                            canvas.drawLine(cx - s, cy - s, cx - s, cy - s + len, paint)
                            canvas.drawLine(cx + s, cy - s, cx + s - len, cy - s, paint)
                            canvas.drawLine(cx + s, cy - s, cx + s, cy - s + len, paint)
                            canvas.drawLine(cx - s, cy + s, cx - s + len, cy + s, paint)
                            canvas.drawLine(cx - s, cy + s, cx - s, cy + s - len, paint)
                            canvas.drawLine(cx + s, cy + s, cx + s - len, cy + s, paint)
                            canvas.drawLine(cx + s, cy + s, cx + s, cy + s - len, paint)
                        }
                        2 -> { // Dot (debug-3 type 2)
                            paint.style = Paint.Style.FILL
                            canvas.drawCircle(cx, cy, 2.5f * dp, paint)
                        }
                        3 -> { // Circle-Dot (debug-3 type 3)
                            canvas.drawCircle(cx, cy, r, paint)
                            paint.style = Paint.Style.FILL
                            canvas.drawCircle(cx, cy, 2f * dp, paint)
                        }
                        4 -> { // Plus (debug-3 type 4)
                            canvas.drawLine(cx - r, cy, cx + r, cy, paint)
                            canvas.drawLine(cx, cy - r, cx, cy + r, paint)
                        }
                    }
                }
            }.apply {
                layoutParams = LinearLayout.LayoutParams(d(36), d(36)).apply { marginEnd = d(4) }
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

        var startX = 0; var startY = 0
        var touchX = 0; var touchY = 0
        var lastDragUpdate = 0L
        val lp = WindowManager.LayoutParams(
            if (prefs.panelExpanded) d(300) else d(130),
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )
        lp.gravity = Gravity.TOP or Gravity.START
        val hasSaved = prefs.panelX != 0 || prefs.panelY != 0
        lp.x = if (hasSaved) prefs.panelX else d(16)
        lp.y = if (hasSaved) prefs.panelY else d(100)

        fun resize(expanded: Boolean) {
            val oldW = lp.width
            lp.width = if (expanded) d(300) else d(130)
            lp.x -= (lp.width - oldW) / 2
            wm.updateViewLayout(container, lp)
        }

        btnCfg.setOnClickListener {
            container.animate().scaleX(0.95f).scaleY(0.95f).setDuration(80)
                .withEndAction {
                    container.animate().scaleX(1f).scaleY(1f).setDuration(280)
                        .setInterpolator(OvershootInterpolator(1.6f)).start()
                    val expanding = panel.visibility == View.GONE
                    prefs.panelExpanded = expanding
                    if (expanding) {
                        panel.visibility = View.VISIBLE
                        panel.alpha = 0f
                        panel.translationY = -d(8).toFloat()
                        resize(true)
                        panel.animate().alpha(1f).translationY(0f)
                            .setDuration(200)
                            .setInterpolator(DecelerateInterpolator()).start()
                    } else {
                        panel.animate().alpha(0f).translationY(-d(8).toFloat())
                            .setDuration(150)
                            .setInterpolator(AccelerateInterpolator())
                            .withEndAction {
                                panel.visibility = View.GONE
                                resize(false)
                            }.start()
                    }
                }.start()
        }

        container.setOnTouchListener { _, ev ->
            when (ev.action) {
                MotionEvent.ACTION_DOWN -> {
                    startX = lp.x; startY = lp.y
                    touchX = ev.rawX.toInt(); touchY = ev.rawY.toInt()
                    container.animate().scaleX(0.97f).scaleY(0.97f).setDuration(60).start()
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val nx = startX + (ev.rawX.toInt() - touchX)
                    val ny = startY + (ev.rawY.toInt() - touchY)
                    val now = System.currentTimeMillis()
                    if ((nx != lp.x || ny != lp.y) && now - lastDragUpdate >= 16) {
                        lp.x = nx; lp.y = ny
                        wm.updateViewLayout(container, lp)
                        lastDragUpdate = now
                    }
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
