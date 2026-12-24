package com.lipp.tools.util

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku

object LowPixelManager {
    fun isReady(): Boolean =
        try { Shizuku.pingBinder() } catch (_: Throwable) { false }

    fun hasPerm(): Boolean =
        try { Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED } catch (_: Throwable) { false }

    fun requestPerm(code: Int) { try { Shizuku.requestPermission(code) } catch (_: Throwable) {} }

    private fun sh(cmd: String) {
        try {
            val p = Shizuku.newProcess(arrayOf("sh", "-c", cmd), null, null)
            p.waitFor()
        } catch (_: Throwable) {}
    }

    fun enable() {
        sh("wm size 540x960")
        sh("wm density 160")
    }

    fun disable() {
        sh("wm size reset")
        sh("wm density reset")
    }
}
