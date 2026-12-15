package com.lipp.tools.util

import android.content.Context

class Prefs(ctx: Context) {
    private val sp = ctx.getSharedPreferences("lipp", Context.MODE_PRIVATE)

    var mouseTweaks: Boolean
        get() = sp.getBoolean("t_mouse", false)
        set(v) { sp.edit().putBoolean("t_mouse", v).apply() }
    var mouseLevel: Int
        get() = sp.getInt("t_mouse_lvl", 2)
        set(v) { sp.edit().putInt("t_mouse_lvl", v).apply() }
    var sensitivityDef: Boolean
        get() = sp.getBoolean("t_sens", false)
        set(v) { sp.edit().putBoolean("t_sens", v).apply() }
    var sensitivityLevel: Int
        get() = sp.getInt("t_sens_lvl", 2)
        set(v) { sp.edit().putInt("t_sens_lvl", v).apply() }
    var renderingGfx: Boolean
        get() = sp.getBoolean("t_gfx", false)
        set(v) { sp.edit().putBoolean("t_gfx", v).apply() }
    var renderingPreset: Int
        get() = sp.getInt("t_gfx_preset", 0)
        set(v) { sp.edit().putInt("t_gfx_preset", v).apply() }
    var touchManager: Boolean
        get() = sp.getBoolean("t_touch", false)
        set(v) { sp.edit().putBoolean("t_touch", v).apply() }
    var touchSingle: Int
        get() = sp.getInt("t_touch_s", 2)
        set(v) { sp.edit().putInt("t_touch_s", v).apply() }
    var touchMulti: Int
        get() = sp.getInt("t_touch_m", 2)
        set(v) { sp.edit().putInt("t_touch_m", v).apply() }
    var surfaceFlinger: Boolean
        get() = sp.getBoolean("t_sf", false)
        set(v) { sp.edit().putBoolean("t_sf", v).apply() }

    var lippPanel: Boolean
        get() = sp.getBoolean("lip_panel", false)
        set(v) { sp.edit().putBoolean("lip_panel", v).apply() }
    var lippMode: Int
        get() = sp.getInt("lip_mode", 1)
        set(v) { sp.edit().putInt("lip_mode", v).apply() }
    var lippPosX: Int
        get() = sp.getInt("lip_px", 0)
        set(v) { sp.edit().putInt("lip_px", v).apply() }
    var lippPosY: Int
        get() = sp.getInt("lip_py", 80)
        set(v) { sp.edit().putInt("lip_py", v).apply() }

    var targetHz: Int
        get() = sp.getInt("target_hz", 60)
        set(v) { sp.edit().putInt("target_hz", v).apply() }
    var autoBoost: Boolean
        get() = sp.getBoolean("auto_boost", false)
        set(v) { sp.edit().putBoolean("auto_boost", v).apply() }
    var masterTouch: Boolean
        get() = sp.getBoolean("master_touch", false)
        set(v) { sp.edit().putBoolean("master_touch", v).apply() }
    var floatingDisplay: Boolean
        get() = sp.getBoolean("float_disp", false)
        set(v) { sp.edit().putBoolean("float_disp", v).apply() }
    var networkOpt: Boolean
        get() = sp.getBoolean("net_opt", false)
        set(v) { sp.edit().putBoolean("net_opt", v).apply() }

    var crosshairOn: Boolean
        get() = sp.getBoolean("ch_on", false)
        set(v) { sp.edit().putBoolean("ch_on", v).apply() }
    var crosshairType: Int
        get() = sp.getInt("ch_type", 0)
        set(v) { sp.edit().putInt("ch_type", v).apply() }
    var crosshairColor: Int
        get() = sp.getInt("ch_color", 0xFFFF0000.toInt())
        set(v) { sp.edit().putInt("ch_color", v).apply() }
    var crosshairSize: Int
        get() = sp.getInt("ch_size", 40)
        set(v) { sp.edit().putInt("ch_size", v).apply() }
    var crosshairAlpha: Int
        get() = sp.getInt("ch_alpha", 100)
        set(v) { sp.edit().putInt("ch_alpha", v).apply() }

    var rogMonitor: Boolean
        get() = sp.getBoolean("v_rog", false)
        set(v) { sp.edit().putBoolean("v_rog", v).apply() }
    var monCpu: Boolean
        get() = sp.getBoolean("m_cpu", true)
        set(v) { sp.edit().putBoolean("m_cpu", v).apply() }
    var monGpu: Boolean
        get() = sp.getBoolean("m_gpu", false)
        set(v) { sp.edit().putBoolean("m_gpu", v).apply() }
    var monRam: Boolean
        get() = sp.getBoolean("m_ram", true)
        set(v) { sp.edit().putBoolean("m_ram", v).apply() }
    var monBattery: Boolean
        get() = sp.getBoolean("m_bat", true)
        set(v) { sp.edit().putBoolean("m_bat", v).apply() }
    var monTemp: Boolean
        get() = sp.getBoolean("m_temp", true)
        set(v) { sp.edit().putBoolean("m_temp", v).apply() }
    var monFps: Boolean
        get() = sp.getBoolean("m_fps", true)
        set(v) { sp.edit().putBoolean("m_fps", v).apply() }
    var monTime: Boolean
        get() = sp.getBoolean("m_time", false)
        set(v) { sp.edit().putBoolean("m_time", v).apply() }

    var fakeFps: Boolean
        get() = sp.getBoolean("v_fps", false)
        set(v) { sp.edit().putBoolean("v_fps", v).apply() }
    var fakeFpsSize: Int
        get() = sp.getInt("v_fps_size", 10)
        set(v) { sp.edit().putInt("v_fps_size", v).apply() }
    var fakeFpsTarget: Int
        get() = sp.getInt("v_fps_target", 180)
        set(v) { sp.edit().putInt("v_fps_target", v).apply() }

    var libraryPackages: Set<String>
        get() = sp.getStringSet("lib_pkgs", setOf("com.dts.freefireth", "com.dts.freefiremax"))!!
        set(v) { sp.edit().putStringSet("lib_pkgs", v).apply() }
    fun toggleLibrary(pkg: String): Boolean {
        val cur = libraryPackages.toMutableSet()
        val added = !cur.contains(pkg)
        if (added) cur.add(pkg) else cur.remove(pkg)
        libraryPackages = cur
        return added
    }
    fun playTimeMinutes(pkg: String): Int = sp.getInt("pt_$pkg", 0)
    fun addPlayTime(pkg: String, mins: Int) {
        sp.edit().putInt("pt_$pkg", playTimeMinutes(pkg) + mins).apply()
    }
}
