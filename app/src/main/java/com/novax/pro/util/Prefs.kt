package com.novax.pro.util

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

    var targetHz: Int
        get() = sp.getInt("target_hz", 60)
        set(v) { sp.edit().putInt("target_hz", v).apply() }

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
    var chPosX: Int
        get() = sp.getInt("ch_px", 0)
        set(v) { sp.edit().putInt("ch_px", v).apply() }
    var chPosY: Int
        get() = sp.getInt("ch_py", 0)
        set(v) { sp.edit().putInt("ch_py", v).apply() }
    var chPosSet: Boolean
        get() = sp.getBoolean("ch_pos_set", false)
        set(v) { sp.edit().putBoolean("ch_pos_set", v).apply() }
    var chMoveMode: Boolean
        get() = sp.getBoolean("ch_move", false)
        set(v) { sp.edit().putBoolean("ch_move", v).apply() }

    var fakeFps: Boolean
        get() = sp.getBoolean("v_fps", false)
        set(v) { sp.edit().putBoolean("v_fps", v).apply() }
    var fakeFpsTarget: Int
        get() = sp.getInt("v_fps_target", 180)
        set(v) { sp.edit().putInt("v_fps_target", v).apply() }
    var fakeFpsSize: Int
        get() = sp.getInt("v_fps_size", 10)
        set(v) { sp.edit().putInt("v_fps_size", v).apply() }

    var rogMonitor: Boolean
        get() = sp.getBoolean("v_rog", false)
        set(v) { sp.edit().putBoolean("v_rog", v).apply() }
    var rogPosX: Int
        get() = sp.getInt("rog_px", 30)
        set(v) { sp.edit().putInt("rog_px", v).apply() }
    var rogPosY: Int
        get() = sp.getInt("rog_py", 180)
        set(v) { sp.edit().putInt("rog_py", v).apply() }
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

    var resW: Int
        get() = sp.getInt("res_w", 720)
        set(v) { sp.edit().putInt("res_w", v).apply() }
    var resH: Int
        get() = sp.getInt("res_h", 1604)
        set(v) { sp.edit().putInt("res_h", v).apply() }
    var resDpi: Int
        get() = sp.getInt("res_dpi", 230)
        set(v) { sp.edit().putInt("res_dpi", v).apply() }

    var libraryPackages: Set<String>
        get() = HashSet(sp.getStringSet("lib_pkgs", setOf("com.dts.freefireth", "com.dts.freefiremax")) ?: emptySet())
        set(v) { sp.edit().putStringSet("lib_pkgs", HashSet(v)).apply() }


    var boundDevice: String
        get() = sp.getString("bound_device", "") ?: ""
        set(v) { sp.edit().putString("bound_device", v).apply() }

    var licenseValid: Boolean
        get() = sp.getBoolean("license_valid", false)
        set(v) { sp.edit().putBoolean("license_valid", v).apply() }
    var licenseKey: String
        get() = sp.getString("license_key", "") ?: ""
        set(v) { sp.edit().putString("license_key", v).apply() }
    var licenseId: String
        get() = sp.getString("license_id", "") ?: ""
        set(v) { sp.edit().putString("license_id", v).apply() }
    var licenseExpiry: Long
        get() = sp.getLong("license_expiry", Long.MAX_VALUE)
        set(v) { sp.edit().putLong("license_expiry", v).apply() }
    var licenseRole: String
        get() = sp.getString("license_role", "MEMBER") ?: "MEMBER"
        set(v) { sp.edit().putString("license_role", v).apply() }
    var isAdmin: Boolean
        get() = sp.getBoolean("is_admin", false)
        set(v) { sp.edit().putBoolean("is_admin", v).apply() }
    var rememberMe: Boolean
        get() = sp.getBoolean("remember_me", false)
        set(v) { sp.edit().putBoolean("remember_me", v).apply() }
    var generatedKeys: Set<String>
        get() = HashSet(sp.getStringSet("gen_keys", emptySet()) ?: emptySet())
        set(v) { sp.edit().putStringSet("gen_keys", HashSet(v)).apply() }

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

    var panelX: Int
        get() = sp.getInt("panelX", 0)
        set(v) = sp.edit().putInt("panelX", v).apply()

    var panelY: Int
        get() = sp.getInt("panelY", 0)
        set(v) = sp.edit().putInt("panelY", v).apply()

    var panelExpanded: Boolean
        get() = sp.getBoolean("panelExpanded", false)
        set(v) = sp.edit().putBoolean("panelExpanded", v).apply()

    var sensitivityX: Int
        get() = sp.getInt("sensitivityX", 0)
        set(v) = sp.edit().putInt("sensitivityX", v).apply()

    var sensitivityY: Int
        get() = sp.getInt("sensitivityY", 0)
        set(v) = sp.edit().putInt("sensitivityY", v).apply()

    var grafikMc: Boolean
        get() = sp.getBoolean("grafikMc", false)
        set(v) = sp.edit().putBoolean("grafikMc", v).apply()

    var origW: Int
        get() = sp.getInt("origW", 0)
        set(v) = sp.edit().putInt("origW", v).apply()

    var origH: Int
        get() = sp.getInt("origH", 0)
        set(v) = sp.edit().putInt("origH", v).apply()

    var origDpi: Int
        get() = sp.getInt("origDpi", 0)
        set(v) = sp.edit().putInt("origDpi", v).apply()

    var crosshairSizeAlt: Int
        get() = sp.getInt("crosshairSizeAlt", 50)
        set(v) = sp.edit().putInt("crosshairSizeAlt", v).apply()

    var grafikMcLevel: Int
        get() = sp.getInt("grafikMcLevel", 1)
        set(v) = sp.edit().putInt("grafikMcLevel", v).apply()

    var uiAccentColor: Int
        get() = sp.getInt("uiAccentColor", 0xFF2196F3.toInt())
        set(v) = sp.edit().putInt("uiAccentColor", v).apply()

    var backgroundUri: String
        get() = sp.getString("backgroundUri", "") ?: ""
        set(v) = sp.edit().putString("backgroundUri", v).apply()

    var accessMode: String
        get() = sp.getString("accessMode", "shizuku") ?: "shizuku"
        set(v) = sp.edit().putString("accessMode", v).apply()
}
