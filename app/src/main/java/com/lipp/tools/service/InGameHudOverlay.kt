package com.lipp.tools.service

import android.content.Context
import android.graphics.*
import android.os.Build
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import com.lipp.tools.shizuku.AdbTweaks
import com.lipp.tools.util.Prefs

class InGameHudOverlay(private val ctx: Context, private val prefs: Prefs) {
    private val wm = ctx.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var view: HudView? = null
    private var minimized = false

    fun show() {
        hide()
        if (!Settings.canDrawOverlays(ctx)) return
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT, type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = prefs.rogPosX + 20
            y = prefs.rogPosY + 240
        }
        val v = HudView(ctx, prefs, wm, lp)
        view = v
        wm.addView(v, lp)
    }

    fun hide() {
        view?.let { runCatching { wm.removeView(it) } }
        view = null
    }

    inner class HudView(
        private val ctx: Context,
        private val prefs: Prefs,
        private val wm: WindowManager,
        private val lp: WindowManager.LayoutParams
    ) : View(ctx) {
        private val d = resources.displayMetrics.density
        private val panelW = 260f * d
        private val panelH = 320f * d
        private val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#EE0B0D12") }
        private val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#662196F3"); style = Paint.Style.STROKE; strokeWidth = 1.5f * d
        }
        private val accent = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#2196F3") }
        private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE; typeface = Typeface.DEFAULT_BOLD
        }
        private val dim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#99FFFFFF"); typeface = Typeface.DEFAULT
        }
        private val sliderBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#33FFFFFF") }
        private val sliderFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#2196F3") }

        // hit regions
        private var btnClose = RectF()
        private var btnMinimize = RectF()
        private var sliderSensH = RectF()
        private var sliderSensV = RectF()
        private var colorSwatches = mutableListOf<Pair<RectF, Int>>()
        private var typeTiles = mutableListOf<RectF>()

        private var dragX = 0; private var dragY = 0; private var baseX = 0; private var baseY = 0
        private var dragging = false

        init {
            rebuildHitRegions()
        }

        private fun rebuildHitRegions() {
            val left = 12f * d; val right = panelW - 12f * d
            btnClose.set(right - 24f * d, 8f * d, right, 32f * d)
            btnMinimize.set(right - 54f * d, 8f * d, right - 30f * d, 32f * d)

            var y = 130f * d
            sliderSensH.set(left, y, right, y + 12f * d); y += 44f * d
            sliderSensV.set(left, y, right, y + 12f * d); y += 44f * d

            // crosshair types 0..4
            typeTiles.clear()
            for (i in 0..4) {
                val x = left + i * ((right - left) / 5f)
                typeTiles.add(RectF(x, 80f * d, x + (right - left) / 5f - 4f * d, 110f * d))
            }

            // color swatches 6
            colorSwatches.clear()
            val colors = listOf(
                0xFF00E000.toInt(), 0xFFFFFFFF.toInt(), 0xFFFF0000.toInt(),
                0xFFFF9800.toInt(), 0xFFFFEB3B.toInt(), 0xFF2196F3.toInt()
            )
            val sw = (right - left) / 6f
            colors.forEachIndexed { i, c ->
                colorSwatches.add(RectF(left + i * sw, 240f * d, left + i * sw + sw - 4f * d, 268f * d) to c)
            }
        }

        override fun onMeasure(w: Int, h: Int) {
            setMeasuredDimension(panelW.toInt(), panelH.toInt())
        }

        override fun onDraw(canvas: Canvas) {
            val r = 14f * d
            canvas.drawRoundRect(RectF(0f, 0f, panelW, panelH), r, r, bg)
            canvas.drawRoundRect(RectF(0f, 0f, panelW, panelH), r, r, border)

            // title
            text.textSize = 13f * d; text.textAlign = Paint.Align.LEFT
            canvas.drawText("In-Game HUD · Lipp Tools", 12f * d, 24f * d, text)

            // minimize + close buttons
            accent.alpha = 255
            text.textAlign = Paint.Align.CENTER
            canvas.drawRoundRect(btnMinimize, 4f * d, 4f * d, accent)
            canvas.drawText("–", btnMinimize.centerX(), btnMinimize.centerY() + 5f * d, text)
            canvas.drawRoundRect(btnClose, 4f * d, 4f * d, accent)
            canvas.drawText("×", btnClose.centerX(), btnClose.centerY() + 6f * d, text)

            if (minimized) return

            // Crosshair section
            dim.textSize = 10f * d; dim.textAlign = Paint.Align.LEFT
            canvas.drawText("CROSSHAIR", 12f * d, 52f * d, dim)
            typeTiles.forEachIndexed { i, rect ->
                val active = prefs.crosshairType == i
                accent.alpha = if (active) 90 else 40
                canvas.drawRoundRect(rect, 6f * d, 6f * d, accent)
                text.textSize = 16f * d; text.textAlign = Paint.Align.CENTER
                canvas.drawText(crosshairGlyph(i), rect.centerX(), rect.centerY() + 6f * d, text)
            }

            // Color swatches
            dim.textSize = 10f * d; dim.textAlign = Paint.Align.LEFT
            canvas.drawText("COLOR", 12f * d, 230f * d, dim)
            colorSwatches.forEach { (rect, c) ->
                val active = prefs.crosshairColor == c
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c }
                canvas.drawRoundRect(rect, 6f * d, 6f * d, p)
                if (active) {
                    val b = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.WHITE; style = Paint.Style.STROKE; strokeWidth = 2f * d
                    }
                    canvas.drawRoundRect(rect, 6f * d, 6f * d, b)
                }
            }

            // Sensitivity Horizontal
            dim.textSize = 10f * d; dim.textAlign = Paint.Align.LEFT
            canvas.drawText("SENSITIVITY HORIZONTAL · ${prefs.sensH}%", 12f * d, 130f * d, dim)
            drawSlider(canvas, sliderSensH, prefs.sensH / 100f)
            // Sensitivity Vertical
            canvas.drawText("SENSITIVITY VERTICAL · ${prefs.sensV}%", 12f * d, 174f * d, dim)
            drawSlider(canvas, sliderSensV, prefs.sensV / 100f)
        }

        private fun drawSlider(canvas: Canvas, rect: RectF, pct: Float) {
            val p = pct.coerceIn(0f, 1f)
            canvas.drawRoundRect(rect, 6f * d, 6f * d, sliderBg)
            canvas.drawRoundRect(
                RectF(rect.left, rect.top, rect.left + rect.width() * p, rect.bottom),
                6f * d, 6f * d, sliderFill
            )
            val cx = rect.left + rect.width() * p
            val dot = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
            canvas.drawCircle(cx, rect.centerY(), 8f * d, dot)
        }

        private fun crosshairGlyph(i: Int): String = when (i) {
            0 -> "⊕"; 1 -> "◱"; 2 -> "·"; 3 -> "⊙"; 4 -> "+"; else -> "✛"
        }

        override fun onTouchEvent(event: MotionEvent): Boolean {
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    // close
                    if (btnClose.contains(event.x, event.y)) {
                        prefs.inGameHud = false
                        hide()
                        return true
                    }
                    // minimize
                    if (btnMinimize.contains(event.x, event.y)) {
                        minimized = !minimized
                        lp.height = if (minimized) (40f * d).toInt() else WindowManager.LayoutParams.WRAP_CONTENT
                        runCatching { wm.updateViewLayout(this, lp) }
                        invalidate()
                        return true
                    }
                    if (!minimized) {
                        // crosshair type tile
                        typeTiles.forEachIndexed { i, rect ->
                            if (rect.contains(event.x, event.y)) {
                                prefs.crosshairType = i
                                OverlayService.refresh(ctx)
                                invalidate(); return true
                            }
                        }
                        // color swatch
                        colorSwatches.forEach { (rect, c) ->
                            if (rect.contains(event.x, event.y)) {
                                prefs.crosshairColor = c
                                OverlayService.refresh(ctx)
                                invalidate(); return true
                            }
                        }
                        // sens H slider
                        if (event.y in sliderSensH.top..sliderSensH.bottom) {
                            val p = ((event.x - sliderSensH.left) / sliderSensH.width()).coerceIn(0f, 1f)
                            prefs.sensH = (p * 100).toInt()
                            AdbTweaks.setSensHV(prefs.sensH, prefs.sensV)
                            invalidate(); return true
                        }
                        // sens V slider
                        if (event.y in sliderSensV.top..sliderSensV.bottom) {
                            val p = ((event.x - sliderSensV.left) / sliderSensV.width()).coerceIn(0f, 1f)
                            prefs.sensV = (p * 100).toInt()
                            AdbTweaks.setSensHV(prefs.sensH, prefs.sensV)
                            invalidate(); return true
                        }
                    }
                    // drag
                    dragX = event.rawX.toInt(); dragY = event.rawY.toInt()
                    baseX = lp.x; baseY = lp.y
                    dragging = true
                }
                MotionEvent.ACTION_MOVE -> {
                    if (dragging) {
                        lp.x = baseX + (event.rawX.toInt() - dragX)
                        lp.y = baseY + (event.rawY.toInt() - dragY)
                        runCatching { wm.updateViewLayout(this, lp) }
                    } else if (!minimized) {
                        // slider drag live
                        if (event.y in sliderSensH.top..sliderSensH.bottom) {
                            val p = ((event.x - sliderSensH.left) / sliderSensH.width()).coerceIn(0f, 1f)
                            prefs.sensH = (p * 100).toInt()
                            AdbTweaks.setSensHV(prefs.sensH, prefs.sensV)
                            invalidate()
                        } else if (event.y in sliderSensV.top..sliderSensV.bottom) {
                            val p = ((event.x - sliderSensV.left) / sliderSensV.width()).coerceIn(0f, 1f)
                            prefs.sensV = (p * 100).toInt()
                            AdbTweaks.setSensHV(prefs.sensH, prefs.sensV)
                            invalidate()
                        }
                    }
                }
                MotionEvent.ACTION_UP -> dragging = false
            }
            return true
        }
    }
}
