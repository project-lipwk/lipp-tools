package com.lipp.tools.shizuku

object AdbTweaks {

    fun setTouchLevel(single: Int, multi: Int) {
        ShizukuManager.execQuiet("settings put secure touch_blocking_period 0")
        ShizukuManager.execQuiet("settings put system pointer_speed ${0.5f + single * 0.1f}")
        ShizukuManager.execQuiet("settings put secure multi_press_timeout ${((0.5f + multi * 0.1f) * 1000).toInt()}")
    }
    fun revertTouch() {
        ShizukuManager.execQuiet("settings delete secure touch_blocking_period")
        ShizukuManager.execQuiet("settings delete system pointer_speed")
        ShizukuManager.execQuiet("settings delete secure multi_press_timeout")
    }

    fun setMouseLevel(level: Int) {
        ShizukuManager.execQuiet("settings put system pointer_speed ${0.5f + level * 0.15f}")
    }
    fun revertMouse() {
        ShizukuManager.execQuiet("settings delete system pointer_speed")
    }

    // Sensitivity 1..10 — kurva lambat biar level 4+ nggak kebablasan licin
    fun setSensitivityLevel(level: Int) {
        val lv = level.coerceIn(1, 10)
        val blocking = when {
            lv <= 3 -> lv * 18        // 18, 36, 54 — mayan
            lv <= 6 -> 54 + (lv - 3) * 22  // 76, 98, 120 — sedang
            else -> 120 + (lv - 6) * 18    // 138, 156, 174, 192 — licin tapi nggak ekstrem
        }
        val majorMin = 4 + lv              // 5..14, gradual
        ShizukuManager.execQuiet("settings put secure touch_blocking_period $blocking")
        ShizukuManager.execQuiet("settings put system touch_major_min $majorMin")
    }
    fun revertSensitivity() {
        ShizukuManager.execQuiet("settings delete secure touch_blocking_period")
        ShizukuManager.execQuiet("settings delete system touch_major_min")
    }

    fun applyRendering(preset: Int) {
        if (preset == 0) {
            ShizukuManager.execQuiet("setprop debug.hwui.renderer opengl")
            ShizukuManager.execQuiet("settings put global angle_gl_driver_selection_pkgs com.dts.freefireth,com.dts.freefiremax")
            ShizukuManager.execQuiet("settings put global angle_gl_driver_selection_values angle")
        } else {
            ShizukuManager.execQuiet("setprop debug.hwui.renderer skiavk")
            ShizukuManager.execQuiet("settings delete global angle_gl_driver_selection_pkgs")
        }
    }
    fun revertRendering() {
        ShizukuManager.execQuiet("setprop debug.hwui.renderer null")
        ShizukuManager.execQuiet("settings delete global angle_gl_driver_selection_pkgs")
        ShizukuManager.execQuiet("settings delete global angle_gl_driver_selection_values")
    }

    fun applySurfaceFlinger(on: Boolean) {
        if (on) {
            ShizukuManager.execQuiet("service call SurfaceFlinger 1008 i32 1")
            ShizukuManager.execQuiet("settings put global disable_window_blurs 1")
        } else {
            ShizukuManager.execQuiet("service call SurfaceFlinger 1008 i32 0")
            ShizukuManager.execQuiet("settings put global disable_window_blurs 0")
        }
    }

    fun autoBoost(on: Boolean) {
        if (on) {
            ShizukuManager.execQuiet("settings put global activity_manager_constants max_cached_processes=32")
            ShizukuManager.execQuiet("cmd power set-fixed-performance-mode-enabled true")
        } else {
            ShizukuManager.execQuiet("settings delete global activity_manager_constants")
            ShizukuManager.execQuiet("cmd power set-fixed-performance-mode-enabled false")
        }
    }

    fun masterTouch(on: Boolean) {
        if (on) {
            ShizukuManager.execQuiet("settings put secure touch_blocking_period 0")
            ShizukuManager.execQuiet("settings put global block_untrusted_touches 0")
        } else {
            ShizukuManager.execQuiet("settings delete secure touch_blocking_period")
            ShizukuManager.execQuiet("settings put global block_untrusted_touches 1")
        }
    }

    fun networkOptimize(on: Boolean) {
        if (on) {
            ShizukuManager.execQuiet("settings put global captive_portal_mode 0")
            ShizukuManager.execQuiet("settings put global private_dns_mode hostname")
            ShizukuManager.execQuiet("settings put global private_dns_specifier dns.google")
        } else {
            ShizukuManager.execQuiet("settings put global captive_portal_mode 1")
            ShizukuManager.execQuiet("settings delete global private_dns_mode")
            ShizukuManager.execQuiet("settings delete global private_dns_specifier")
        }
    }

    fun applyResolution(w: Int, h: Int, dpi: Int): String =
        ShizukuManager.exec("wm size ${w}x${h}; wm density $dpi")

    fun resetResolution(): String =
        ShizukuManager.exec("wm size reset; wm density reset")

    fun cleanCache(): String = ShizukuManager.exec("pm trim-caches 999G")

    fun setRefreshRate(hz: Int) {
        ShizukuManager.execQuiet("settings put global peak_refresh_rate $hz")
        ShizukuManager.execQuiet("settings put global min_refresh_rate $hz")
    }
    fun revertRefreshRate() {
        ShizukuManager.execQuiet("settings delete global peak_refresh_rate")
        ShizukuManager.execQuiet("settings delete global min_refresh_rate")
    }
}
