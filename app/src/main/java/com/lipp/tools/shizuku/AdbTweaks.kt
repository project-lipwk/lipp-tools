package com.lipp.tools.shizuku

object AdbTweaks {

    // Touch Manager: 0=Slow .. 4=Ultra
    // Slow (0) = tidak responsif, Normal (1) = default, Balanced (2) = mayan,
    // High (3) = responsif banget, Ultra (4) = sangat responsif.
    fun setTouchLevel(single: Int, multi: Int) {
        val s = single.coerceIn(0, 4)
        val m = multi.coerceIn(0, 4)
        // blocking period: slow -> tinggi (lag), ultra -> 0 (instan)
        val sBlock = when (s) {
            0 -> 250
            1 -> 120
            2 -> 60
            3 -> 20
            else -> 0
        }
        val mBlock = when (m) {
            0 -> 600
            1 -> 300
            2 -> 150
            3 -> 60
            else -> 0
        }
        val pointer = 0.35f + s * 0.15f   // 0.35 .. 0.95
        ShizukuManager.execQuiet("settings put secure touch_blocking_period $sBlock")
        ShizukuManager.execQuiet("settings put secure multi_press_timeout $mBlock")
        ShizukuManager.execQuiet("settings put system pointer_speed $pointer")
        ShizukuManager.execQuiet("settings put system touch_major_min ${5 + m}")
    }
    fun revertTouch() {
        ShizukuManager.execQuiet("settings delete secure touch_blocking_period")
        ShizukuManager.execQuiet("settings delete secure multi_press_timeout")
        ShizukuManager.execQuiet("settings delete system pointer_speed")
        ShizukuManager.execQuiet("settings delete system touch_major_min")
    }

    fun setMouseLevel(level: Int) {
        ShizukuManager.execQuiet("settings put system pointer_speed ${0.35f + level * 0.15f}")
    }
    fun revertMouse() {
        ShizukuManager.execQuiet("settings delete system pointer_speed")
    }

    // Sensitivity 1..10: 1..5 licin banget, 5..10 ultra max licin.
    // Level 1 sudah licin, naik ke 10 makin ekstrem.
    fun setSensitivityLevel(level: Int) {
        val lv = level.coerceIn(1, 10)
        // Level 1 = licin banget (blocking 60) ; level 10 = ultra max (blocking 0, pointer tinggi)
        val blocking = when {
            lv <= 5 -> 60 - (lv - 1) * 10     // 60,50,40,30,20
            else -> 20 - (lv - 5) * 4          // 16,12,8,4,0
        }.coerceAtLeast(0)
        val pointer = 0.7f + lv * 0.08f       // 0.78 .. 1.50
        val major = 4 + (lv / 2)              // 4 .. 9
        ShizukuManager.execQuiet("settings put secure touch_blocking_period $blocking")
        ShizukuManager.execQuiet("settings put system pointer_speed $pointer")
        ShizukuManager.execQuiet("settings put system touch_major_min $major")
    }
    fun revertSensitivity() {
        ShizukuManager.execQuiet("settings delete secure touch_blocking_period")
        ShizukuManager.execQuiet("settings delete system pointer_speed")
        ShizukuManager.execQuiet("settings delete system touch_major_min")
    }

    fun applyRendering(preset: Int): String {
        val out = StringBuilder()
        if (preset == 0) {
            out.append(ShizukuManager.exec("setprop debug.hwui.renderer opengl"))
            out.append(ShizukuManager.exec("settings put global angle_gl_driver_selection_pkgs com.dts.freefireth,com.dts.freefiremax"))
            out.append(ShizukuManager.exec("settings put global angle_gl_driver_selection_values angle"))
        } else {
            out.append(ShizukuManager.exec("setprop debug.hwui.renderer skiavk"))
            out.append(ShizukuManager.exec("settings delete global angle_gl_driver_selection_pkgs"))
            out.append(ShizukuManager.exec("settings delete global angle_gl_driver_selection_values"))
        }
        ShizukuManager.execQuiet("pkill -f surfaceflinger")
        return out.toString().trim()
    }
    fun revertRendering(): String {
        val out = StringBuilder()
        out.append(ShizukuManager.exec("setprop debug.hwui.renderer null"))
        out.append(ShizukuManager.exec("settings delete global angle_gl_driver_selection_pkgs"))
        out.append(ShizukuManager.exec("settings delete global angle_gl_driver_selection_values"))
        ShizukuManager.execQuiet("pkill -f surfaceflinger")
        return out.toString().trim()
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
