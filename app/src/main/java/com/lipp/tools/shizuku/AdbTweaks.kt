package com.lipp.tools.shizuku

object AdbTweaks {

    fun setTouchLevel(single: Int, multi: Int) {
        val s = single.coerceIn(0, 4)
        val m = multi.coerceIn(0, 4)
        val sBlock = when (s) { 0 -> 250; 1 -> 120; 2 -> 60; 3 -> 20; else -> 0 }
        val mBlock = when (m) { 0 -> 600; 1 -> 300; 2 -> 150; 3 -> 60; else -> 0 }
        val pointer = 0.35f + s * 0.15f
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
        val lv = level.coerceIn(0, 4)
        val pointer = when (lv) {
            0 -> 0.15f
            1 -> 0.60f
            2 -> 1.20f
            3 -> 2.20f
            else -> 4.00f
        }
        ShizukuManager.execQuiet("settings put system pointer_speed $pointer")
    }
    fun revertMouse() {
        ShizukuManager.execQuiet("settings delete system pointer_speed")
    }

    // Sensitivity 1..10: level 1-2 kalem, level 3-10 langsung licin maksimal
    fun setSensitivityLevel(level: Int) {
        val lv = level.coerceIn(1, 10)
        val blocking = when (lv) {
            1 -> 80
            2 -> 40
            else -> 0
        }
        // Level 3-10 ekstrem: 1.5 .. 6.0 (level 10 = 5x putaran lebih cepat)
        val pointer = when {
            lv == 1 -> 0.50f
            lv == 2 -> 1.00f
            else -> 1.50f + (lv - 3) * 0.65f
        }
        ShizukuManager.execQuiet("settings put secure touch_blocking_period $blocking")
        ShizukuManager.execQuiet("settings put system pointer_speed $pointer")
        ShizukuManager.execQuiet("settings put system touch_major_min 1")
    }
    fun revertSensitivity() {
        ShizukuManager.execQuiet("settings delete secure touch_blocking_period")
        ShizukuManager.execQuiet("settings delete system pointer_speed")
        ShizukuManager.execQuiet("settings delete system touch_major_min")
    }


    fun injectSmooth(on: Boolean) {
        if (on) {
            // Performa & FPS stabil + respons licin
            ShizukuManager.execQuiet("cmd power set-fixed-performance-mode-enabled true")
            ShizukuManager.execQuiet("settings put global activity_manager_constants max_cached_processes=64")
            ShizukuManager.execQuiet("settings put global window_animation_scale 0.0")
            ShizukuManager.execQuiet("settings put global transition_animation_scale 0.0")
            ShizukuManager.execQuiet("settings put global animator_duration_scale 0.0")
            ShizukuManager.execQuiet("settings put global disable_window_blurs 1")
            ShizukuManager.execQuiet("settings put secure touch_blocking_period 0")
            ShizukuManager.execQuiet("settings put system pointer_speed 2.5")
            ShizukuManager.execQuiet("service call SurfaceFlinger 1008 i32 1")
        } else {
            ShizukuManager.execQuiet("cmd power set-fixed-performance-mode-enabled false")
            ShizukuManager.execQuiet("settings delete global activity_manager_constants")
            ShizukuManager.execQuiet("settings put global window_animation_scale 1.0")
            ShizukuManager.execQuiet("settings put global transition_animation_scale 1.0")
            ShizukuManager.execQuiet("settings put global animator_duration_scale 1.0")
            ShizukuManager.execQuiet("settings put global disable_window_blurs 0")
            ShizukuManager.execQuiet("settings delete secure touch_blocking_period")
            ShizukuManager.execQuiet("settings delete system pointer_speed")
            ShizukuManager.execQuiet("service call SurfaceFlinger 1008 i32 0")
        }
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

    fun applySensitivity(x: Int, y: Int) {
        try {
            val avg = (x.coerceIn(0, 100) + y.coerceIn(0, 100)) / 2
            val v = avg * 8
            ShizukuManager.exec("settings put system pointer_speed $v")
        } catch (_: Throwable) {}
    }

    fun applyGrafikMc(level: Int = 2): String {
        return try {
            val features = if (level == 1)
                "forceNearestFiltering"
            else
                "forceNearestFiltering:disableAnisotropicFiltering:forceTextureLodOffset4"
            ShizukuManager.exec("""
                settings put global angle_gl_driver_selection_pkgs com.dts.freefireth,com.dts.freefiremax
                settings put global angle_gl_driver_selection_values angle,angle
                setprop debug.angle.feature_overrides_enabled $features
                am force-stop com.dts.freefireth
                am force-stop com.dts.freefiremax
            """.trimIndent())
            "Grafik Minicraft Aktif!"
        } catch (e: Throwable) {
            "Gagal Grafik MC: ${e.message}"
        }
    }

    fun revertGrafikMc(): String {
        return try {
            ShizukuManager.exec("""
                settings delete global angle_gl_driver_selection_pkgs
                settings delete global angle_gl_driver_selection_values
                setprop debug.angle.feature_overrides_enabled ""
            """.trimIndent())
            "Grafik MC OFF"
        } catch (e: Throwable) {
            "Gagal revert Grafik MC: ${e.message}"
        }
    }

    fun applyInjectSmooth(): String {
        return try {
            ShizukuManager.exec("""
                settings put secure touch_slop 0
                settings put secure touch_blocking_period 0
                settings put secure long_press_timeout 150
                settings put secure multi_press_timeout 100
                settings put system pointer_speed 7
            """.trimIndent())
            "Inject Smooth Berhasil!"
        } catch (e: Throwable) {
            "Gagal Inject Smooth: ${e.message}"
        }
    }

    fun resetAllTweakScripts(): String {
        return try {
            ShizukuManager.exec("""
                settings put secure touch_slop 8
                settings put secure touch_blocking_period 400
                settings put secure long_press_timeout 400
                settings put secure multi_press_timeout 300
                settings put system pointer_speed 0
                settings delete global angle_gl_driver_selection_pkgs
                settings delete global angle_gl_driver_selection_values
                setprop debug.angle.feature_overrides_enabled ""
            """.trimIndent())
            "Semua Fitur Telah Direset ke Normal!"
        } catch (e: Throwable) {
            "Gagal reset: ${e.message}"
        }
    }

    fun applyGrafikNvidia(): String {
        return try {
            ShizukuManager.exec("""
                settings put global angle_gl_driver_selection_pkgs com.dts.freefireth,com.dts.freefiremax
                settings put global angle_gl_driver_selection_values angle,angle
                setprop debug.angle.feature_overrides_enabled forceNearestFiltering
                am force-stop com.dts.freefireth
                am force-stop com.dts.freefiremax
            """.trimIndent())
            "Grafik NVIDIA ON"
        } catch (e: Throwable) { "Gagal Grafik NVIDIA: ${e.message}" }
    }

    fun revertGrafikNvidia(): String {
        return try {
            ShizukuManager.exec("""
                settings delete global angle_gl_driver_selection_pkgs
                settings delete global angle_gl_driver_selection_values
                setprop debug.angle.feature_overrides_enabled ""
            """.trimIndent())
            "Grafik NVIDIA OFF"
        } catch (e: Throwable) { "Gagal revert: ${e.message}" }
    }

    fun applyGrafikRog(): String {
        return try {
            ShizukuManager.exec("""
                settings put global angle_gl_driver_selection_pkgs com.dts.freefireth,com.dts.freefiremax
                settings put global angle_gl_driver_selection_values angle,angle
                setprop debug.angle.feature_overrides_enabled forceNearestFiltering:disableAnisotropicFiltering:forceTextureLodOffset4
                am force-stop com.dts.freefireth
                am force-stop com.dts.freefiremax
            """.trimIndent())
            "Grafik ROG ON"
        } catch (e: Throwable) { "Gagal Grafik ROG: ${e.message}" }
    }

    fun revertGrafikRog(): String = revertGrafikNvidia()

    fun applySensiSetting(enable: Boolean): String {
        return try {
            if (enable) {
                ShizukuManager.exec("""
                    settings put secure touch_slop 0
                    settings put secure touch_blocking_period 0
                    settings put secure long_press_timeout 150
                    settings put secure multi_press_timeout 100
                    settings put system pointer_speed 7
                    settings put global window_animation_scale 0
                    settings put global transition_animation_scale 0
                    settings put global animator_duration_scale 0
                """.trimIndent())
                "Sensi Setting ON"
            } else {
                ShizukuManager.exec("""
                    settings put secure touch_slop 8
                    settings put secure touch_blocking_period 400
                    settings put secure long_press_timeout 400
                    settings put secure multi_press_timeout 300
                    settings put system pointer_speed 0
                    settings put global window_animation_scale 1
                    settings put global transition_animation_scale 1
                    settings put global animator_duration_scale 1
                """.trimIndent())
                "Sensi Setting OFF"
            }
        } catch (e: Throwable) { "Gagal Sensi Setting: ${e.message}" }
    }

    fun applyBoostFps(enable: Boolean): String {
        return try {
            if (enable) {
                ShizukuManager.exec("""
                    settings put secure touch_slop 0
                    settings put secure touch_blocking_period 0
                    settings put secure long_press_timeout 150
                    settings put secure multi_press_timeout 100
                    settings put system pointer_speed 7
                    settings put global window_animation_scale 0
                    settings put global transition_animation_scale 0
                    settings put global animator_duration_scale 0
                    settings put global activity_manager_constants max_cached_processes=64
                """.trimIndent())
                "Boost FPS ON"
            } else {
                ShizukuManager.exec("""
                    settings put secure touch_slop 8
                    settings put secure touch_blocking_period 400
                    settings put secure long_press_timeout 400
                    settings put secure multi_press_timeout 300
                    settings put system pointer_speed 0
                    settings put global window_animation_scale 1
                    settings put global transition_animation_scale 1
                    settings put global animator_duration_scale 1
                    settings put global activity_manager_constants max_cached_processes=32
                """.trimIndent())
                "Boost FPS OFF"
            }
        } catch (e: Throwable) { "Gagal Boost FPS: ${e.message}" }
    }
}
