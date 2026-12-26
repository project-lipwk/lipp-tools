package com.lipp.tools.service

import android.annotation.SuppressLint
import kotlin.math.roundToInt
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
            setPadding(d(10), d(6), d(10), d(6))
            minimumWidth = d(145)
            background = glass
            elevation = d(10).toFloat()
        }

        val topRow = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(d(6), d(4), d(6), d(4))
            minimumHeight = d(28)
        }
        val btnCfg = TextView(ctx).apply {
            text = "⚙"
            setTextColor(Color.WHITE)
            textSize = 20f
            setPadding(d(6), 0, d(6), 0)
        }
        fpsText = TextView(ctx).apply {
            text = "-- FPS"
            setTextColor(Color.parseColor("#2196F3"))
            textSize = 11f
            setPadding(d(4), d(2), d(4), d(2))
        }
        val pushRight = View(ctx).apply {
            layoutParams = LinearLayout.LayoutParams(0, 1).apply { weight = 1f }
        }
        topRow.addView(btnCfg)
        topRow.addView(pushRight)
        topRow.addView(fpsText)

        // ===== PANEL CROSSHAIR SETTINGS =====
        val panel = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            visibility = if (prefs.panelExpanded) View.VISIBLE else View.GONE
            setPadding(0, d(8), 0, d(6))
        }

        // Header
        val headerRow = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, d(6))
        }
        val icon = TextView(ctx).apply {
            text = "◎"
            setTextColor(Color.parseColor("#2196F3"))
            textSize = 18f
            setPadding(0, 0, d(6), 0)
        }
        val title = TextView(ctx).apply {
            text = "Crosshair Settings"
            setTextColor(Color.WHITE)
            textSize = 14f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }
        headerRow.addView(icon)
        headerRow.addView(title)
        panel.addView(headerRow)

        // Ukuran
        val sizeLabel = TextView(ctx).apply {
            text = "Ukuran: ${prefs.crosshairSize}%"
            setTextColor(Color.parseColor("#B0B3C0"))
            textSize = 11f
        }
        panel.addView(sizeLabel)
        var seekingSize = false
        val sizeSeek = SeekBar(ctx).apply {
            max = 100
            progress = prefs.crosshairSize
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                    if (!fromUser) return
                    sizeLabel.text = "Ukuran: $p%"
                    prefs.crosshairSize = p
                    OverlayService.refresh(ctx, keepPanel = true)
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {
                    seekingSize = true
                }
                override fun onStopTrackingTouch(sb: SeekBar?) {
                    seekingSize = false
                }
            })
        }
        // Tracking penuh: geser di mana aja selama mulai dari slider
        sizeSeek.setOnTouchListener { v, ev ->
            when (ev.action) {
                MotionEvent.ACTION_DOWN -> {
                    seekingSize = true
                    v.parent.requestDisallowInterceptTouchEvent(true)
                }
                MotionEvent.ACTION_MOVE -> {
                    val sb = v as? SeekBar ?: return@setOnTouchListener false
                    val w = v.width.toFloat()
                    val frac = (ev.x / w).coerceIn(0f, 1f)
                    val p = (frac * 100f).roundToInt()
                    if (p != sb.progress) {
                        sb.progress = p
                    }
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    seekingSize = false
                    v.parent.requestDisallowInterceptTouchEvent(false)
                }
            }
            false
        }
        panel.addView(sizeSeek)

        // Warna
        val warnaLabel = TextView(ctx).apply {
            text = "Warna"
            setTextColor(Color.parseColor("#B0B3C0"))
            textSize = 11f
            setPadding(0, d(4), 0, d(4))
        }
        panel.addView(warnaLabel)
        val colorRow = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.START
        }
        colors.forEach { c ->
            val v = View(ctx)
            v.layoutParams = LinearLayout.LayoutParams(d(20), d(20)).apply { marginEnd = d(5) }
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
            textSize = 11f
            setPadding(0, d(6), 0, d(4))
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
                        strokeWidth = 2f * dp
                    }
                    val cx = width / 2f
                    val cy = height / 2f
                    val r = 6.5f * dp
                    when (i) {
                        0 -> { // Plus
                            canvas.drawLine(cx - r, cy, cx + r, cy, paint)
                            canvas.drawLine(cx, cy - r, cx, cy + r, paint)
                        }
                        1 -> { // Circle-Plus
                            canvas.drawCircle(cx, cy, r, paint)
                            canvas.drawLine(cx - r - 3f * dp, cy, cx + r + 3f * dp, cy, paint)
                            canvas.drawLine(cx, cy - r - 3f * dp, cx, cy + r + 3f * dp, paint)
                        }
                        2 -> { // Dot
                            paint.style = Paint.Style.FILL
                            canvas.drawCircle(cx, cy, 2.2f * dp, paint)
                        }
                        3 -> { // Circle-Dot
                            canvas.drawCircle(cx, cy, r, paint)
                            paint.style = Paint.Style.FILL
                            canvas.drawCircle(cx, cy, 2f * dp, paint)
                        }
                        4 -> { // Bracket
                            val s = r * 0.75f
                            val len = 4f * dp
                            canvas.drawLine(cx - s, cy - s, cx - s + len, cy - s, paint)
                            canvas.drawLine(cx - s, cy - s, cx - s, cy - s + len, paint)
                            canvas.drawLine(cx + s, cy - s, cx + s - len, cy - s, paint)
                            canvas.drawLine(cx + s, cy - s, cx + s, cy - s + len, paint)
                            canvas.drawLine(cx - s, cy + s, cx - s + len, cy + s, paint)
                            canvas.drawLine(cx - s, cy + s, cx - s, cy + s - len, paint)
                            canvas.drawLine(cx + s, cy + s, cx + s - len, cy + s, paint)
                            canvas.drawLine(cx + s, cy + s, cx + s, cy + s - len, paint)
                        }
                    }
                }
            }.apply {
                layoutParams = LinearLayout.LayoutParams(d(34), d(34)).apply { marginEnd = d(3) }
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
            if (prefs.panelExpanded) d(230) else d(145),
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
            lp.width = if (expanded) d(230) else d(145)
            wm.updateViewLayout(container, lp)
        }

        btnCfg.setOnClickListener {
            container.animate().scaleX(0.95f).scaleY(0.95f).setDuration(80)
                .withEndAction {
                    container.animate().scaleX(1f).scaleY(1f).setDuration(200)
                        .setInterpolator(OvershootInterpolator(1.4f)).start()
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
                    if (seekingSize) return@setOnTouchListener false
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
