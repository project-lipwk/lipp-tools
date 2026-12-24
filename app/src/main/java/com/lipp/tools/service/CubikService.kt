package com.lipp.tools.service

import android.app.*
import android.content.*
import android.graphics.*
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.IBinder
import android.view.*
import androidx.core.app.NotificationCompat
import java.nio.ByteBuffer

class CubikService : Service() {
    private var projection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var imageReader: ImageReader? = null
    private var overlayView: View? = null
    private var wm: WindowManager? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == "STOP") {
            stopSelf()
            return START_NOT_STICKY
        }
        val resultCode = intent?.getIntExtra("code", 0) ?: 0
        val data: Intent? = intent?.getParcelableExtra("data")
        if (data == null) { stopSelf(); return START_NOT_STICKY }

        val mpm = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        projection = mpm.getMediaProjection(resultCode, data)
        startForeground(9911, buildNotif())
        setupOverlay()
        return START_STICKY
    }

    private fun buildNotif(): Notification {
        val ch = if (Build.VERSION.SDK_INT >= 26) {
            val c = NotificationChannel("cubik", "Cubik", NotificationManager.IMPORTANCE_LOW)
            (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(c)
            "cubik"
        } else "cubik"
        return NotificationCompat.Builder(this, ch)
            .setContentTitle("Grafik Cubik aktif")
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .build()
    }

    private fun setupOverlay() {
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val dm = resources.displayMetrics
        val w = dm.widthPixels
        val h = dm.heightPixels

        // ImageReader resolusi kecil -> pixelate
        val smallW = w / 4
        val smallH = h / 4
        imageReader = ImageReader.newInstance(smallW, smallH, PixelFormat.RGBA_8888, 2)

        val view = object : View(this) {
            private val paint = Paint().apply { isFilterBitmap = false }
            private var bmp: Bitmap? = null
            override fun onDraw(canvas: Canvas) {
                super.onDraw(canvas)
                val img = imageReader?.acquireLatestImage()
                if (img != null) {
                    val plane = img.planes[0]
                    val buf: ByteBuffer = plane.buffer
                    val b = Bitmap.createBitmap(smallW, smallH, Bitmap.Config.ARGB_8888)
                    b.copyPixelsFromBuffer(buf)
                    bmp?.recycle()
                    bmp = b
                    img.close()
                }
                bmp?.let {
                    canvas.drawBitmap(it, null, Rect(0, 0, width, height), paint)
                }
                invalidate()
            }
        }

        val lp = WindowManager.LayoutParams(
            w, h,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        wm?.addView(view, lp)
        overlayView = view

        virtualDisplay = projection?.createVirtualDisplay(
            "cubik", smallW, smallH, dm.densityDpi,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            imageReader?.surface, null, null
        )
    }

    override fun onDestroy() {
        virtualDisplay?.release()
        imageReader?.close()
        overlayView?.let { wm?.removeView(it) }
        projection?.stop()
        super.onDestroy()
    }
}
