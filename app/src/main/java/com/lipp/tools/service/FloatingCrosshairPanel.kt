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
import com.lipp.tools.shizuku.AdbTweaks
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
            val tv = fpsText ?: return
            try {
                val fps = readRealtimeFps()
                if (fps > 0) tv.text = "$fps FPS"
            } catch (_: Throwable) {}
            handler.postDelayed(this, 1200)
        }
    }

    private fun readRealtimeFps(): Int {
        try {
            val out = ShizukuManager.exec("dumpsys SurfaceFlinger --latency")
            val lines = out.lines().map { it.trim() }.filter { it.isNotEmpty() }
            if (lines.size >= 2) {
                val refreshNs = lines[0].toLongOrNull() ?: 0L
                if (refreshNs > 0) {
                    val hz = (1_000_000_000.0 / refreshNs).toInt()
                    if (hz in 30..240) return hz
                }
            }
        } catch (_: Throwable) {}
        return 0
    }

    @SuppressLint("ClickableViewAccessibility")
    fun show() {
        if (root != null) return
        val dp = ctx.resources.displayMetrics.density
        fun d(v: Int) = (v * dp).toInt()

        val glass = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = d(24).toFloat()
            colors = intArrayOf(
                Color.parseColor("#E614151C"),
                Color.parseColor("#D90B0C11")
            )
            orientation = GradientDrawable.Orientation.TL_BR
            setStroke(d(1), Color.parseColor("#55FFFFFF"))
        }

        val container = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(d(4), d(3), d(4), d(3))
            minimumWidth = d(110)
            background = glass
            elevation = d(10).toFloat()
        }

        // ===== TOP ROW: ⚙ | ikon tune | FPS =====
        val topRow = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(d(4), d(3), d(4), d(3))
            minimumHeight = d(28)
        }
        val btnCfg = TextView(ctx).apply {
            text = "⚙"
            setTextColor(Color.WHITE)
            textSize = 20f
            setPadding(d(6), 0, d(6), 0)
        }
        // Tombol ikon tune (2 baris garis + bulatan, mirip gambar)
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
                val cx = w / 2f
                val r = 3.2f * dp
                // baris atas: knob kanan
                val y1 = h * 0.33f
                canvas.drawLine(w * 0.12f, y1, w * 0.88f, y1, paint)
                canvas.drawCircle(w * 0.68f, y1, r, paint)
                // baris bawah: knob kiri
                val y2 = h * 0.67f
                canvas.drawLine(w * 0.12f, y2, w * 0.88f, y2, paint)
                canvas.drawCircle(w * 0.34f, y2, r, paint)
            }
        }.apply {
            layoutParams = LinearLayout.LayoutParams(d(26), d(26)).apply { marginEnd = d(4) }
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
        topRow.addView(btnTune)
        topRow.addView(pushRight)
        topRow.addView(fpsText)

        // ===== PANEL GEAR (type + color crosshair) =====
        val panel = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            visibility = if (prefs.panelExpanded) View.VISIBLE else View.GONE
            setPadding(d(4), d(8), d(4), d(6))
        }
        val typeRow = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        val types = listOf("", "⊞", "•", "◎", "＋")
        val typeSizes = listOf(16f, 16f, 12f, 18f, 16f)
        types.forEachIndexed { i, glyph ->
            val view: View = if (i == 0 || i == 1) {
                object : View(ctx) {
                    override fun onDraw(canvas: Canvas) {
                        super.onDraw(canvas)
                        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = Color.WHITE
                            style = Paint.Style.STROKE
                            strokeWidth = 1.8f * dp
                        }
                        val cx = width / 2f
                        val cy = height / 2f
                        val r = 5f * dp
                        if (i == 0) canvas.drawCircle(cx, cy, r, paint)
                        else canvas.drawRect(cx - r, cy - r, cx + r, cy + r, paint)
                        canvas.drawLine(cx - r - 2.2f * dp, cy, cx + r + 2.2f * dp, cy, paint)
                        canvas.drawLine(cx, cy - r - 2.2f * dp, cx, cy + r + 2.2f * dp, paint)
                    }
                }.apply {
                    layoutParams = LinearLayout.LayoutParams(d(20), d(20)).apply { marginEnd = d(4) }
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
                    setPadding(d(4), d(4), d(4), d(4))
                    setOnClickListener {
                        prefs.crosshairType = i
                        OverlayService.refresh(ctx, keepPanel = true)
                    }
                }
            }
            typeRow.addView(view)
        }
        val colorRow = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, d(8), 0, 0)
        }
        crosshairColors.forEach { c ->
            val v = View(ctx)
            v.layoutParams = LinearLayout.LayoutParams(d(14), d(14)).apply { marginEnd = d(4) }
            v.setBackgroundColor(c)
            v.setOnClickListener {
                prefs.crosshairColor = c
                OverlayService.refresh(ctx, keepPanel = true)
            }
            colorRow.addView(v)
        }
        panel.addView(typeRow)
        panel.addView(colorRow)

        // ===== PANEL SENSI X/Y =====
        val sensiPanel = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
            setPadding(d(4), d(8), d(4), d(6))
        }
        fun sliderRow(label: String, get: () -> Int, set: (Int) -> Unit): LinearLayout {
            val row = LinearLayout(ctx).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, d(2), 0, d(2))
            }
            val tvLabel = TextView(ctx).apply {
                text = label
                setTextColor(Color.WHITE)
                textSize = 12f
                layoutParams = LinearLayout.LayoutParams(d(20), LinearLayout.LayoutParams.WRAP_CONTENT)
            }
            val tvVal = TextView(ctx).apply {
                text = "${get()}"
                setTextColor(Color.parseColor("#2196F3"))
                textSize = 12f
                layoutParams = LinearLayout.LayoutParams(d(30), LinearLayout.LayoutParams.WRAP_CONTENT)
                gravity = Gravity.END
            }
            val seek = SeekBar(ctx).apply {
                max = 100
                progress = get()
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                        if (!fromUser) return
                        tvVal.text = "$p"
                        set(p)
                    }
                    override fun onStartTrackingTouch(sb: SeekBar?) {}
                    override fun onStopTrackingTouch(sb: SeekBar?) {}
                })
            }
            row.addView(tvLabel)
            row.addView(seek)
            row.addView(tvVal)
            return row
        }
        sensiPanel.addView(sliderRow("X", { prefs.sensitivityX }, {
            prefs.sensitivityX = it
            AdbTweaks.applySensitivity(prefs.sensitivityX, prefs.sensitivityY)
        }))
        sensiPanel.addView(sliderRow("Y", { prefs.sensitivityY }, {
            prefs.sensitivityY = it
            AdbTweaks.applySensitivity(prefs.sensitivityX, prefs.sensitivityY)
        }))

        container.addView(topRow)
        container.addView(panel)
        container.addView(sensiPanel)

        var lastDragUpdate = 0L
        var startX = 0; var startY = 0
        var touchX = 0; var touchY = 0
        val lp = WindowManager.LayoutParams(
            if (prefs.panelExpanded) d(180) else d(110),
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
            lp.width = if (expanded) d(180) else d(110)
            wm.updateViewLayout(container, lp)
        }

        btnCfg.setOnClickListener {
            container.animate().scaleX(0.95f).scaleY(0.95f).setDuration(80)
                .withEndAction {
                    container.animate().scaleX(1f).scaleY(1f).setDuration(200)
                        .setInterpolator(OvershootInterpolator(1.4f)).start()
                    sensiPanel.visibility = View.GONE
                    val expanding = panel.visibility == View.GONE
                    prefs.panelExpanded = expanding
                    if (expanding) {
                        panel.visibility = View.VISIBLE
                        panel.alpha = 0f
                        panel.translationY = -d(10).toFloat()
                        resize(true)
                        panel.animate().alpha(1f).translationY(0f)
                            .setDuration(200)
                            .setInterpolator(DecelerateInterpolator()).start()
                    } else {
                        panel.animate().alpha(0f).translationY(-d(10).toFloat())
                            .setDuration(150)
                            .setInterpolator(AccelerateInterpolator())
                            .withEndAction {
                                panel.visibility = View.GONE
                                resize(false)
                            }.start()
                    }
                }.start()
        }

        btnTune.setOnClickListener {
            container.animate().scaleX(0.95f).scaleY(0.95f).setDuration(80)
                .withEndAction {
                    container.animate().scaleX(1f).scaleY(1f).setDuration(200)
                        .setInterpolator(OvershootInterpolator(1.4f)).start()
                    panel.visibility = View.GONE
                    val expanding = sensiPanel.visibility == View.GONE
                    if (expanding) {
                        sensiPanel.visibility = View.VISIBLE
                        sensiPanel.alpha = 0f
                        sensiPanel.translationY = -d(10).toFloat()
                        resize(true)
                        sensiPanel.animate().alpha(1f).translationY(0f)
                            .setDuration(200)
                            .setInterpolator(DecelerateInterpolator()).start()
                    } else {
                        sensiPanel.animate().alpha(0f).translationY(-d(10).toFloat())
                            .setDuration(150)
                            .setInterpolator(AccelerateInterpolator())
                            .withEndAction {
                                sensiPanel.visibility = View.GONE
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
