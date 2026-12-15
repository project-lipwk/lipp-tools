package com.lipp.tools.util
import android.content.Context
class Prefs(ctx: Context) {
    private val sp = ctx.getSharedPreferences("lipp", Context.MODE_PRIVATE)
    var mouseTweaks: Boolean
        get() = sp.getBoolean("t_mouse", false)
        set(v) { sp.edit().putBoolean("t_mouse", v).apply() }
    var sensitivityDef: Boolean
        get() = sp.getBoolean("t_sens", false)
        set(v) { sp.edit().putBoolean("t_sens", v).apply() }
    var renderingGfx: Boolean
        get() = sp.getBoolean("t_gfx", false)
        set(v) { sp.edit().putBoolean("t_gfx", v).apply() }
    var touchManager: Boolean
        get() = sp.getBoolean("t_touch", false)
        set(v) { sp.edit().putBoolean("t_touch", v).apply() }
    var surfaceFlinger: Boolean
        get() = sp.getBoolean("t_sf", false)
        set(v) { sp.edit().putBoolean("t_sf", v).apply() }
    var fakeFps: Boolean
        get() = sp.getBoolean("v_fps", false)
        set(v) { sp.edit().putBoolean("v_fps", v).apply() }
    var fakeFpsSize: Int
        get() = sp.getInt("v_fps_size", 10)
        set(v) { sp.edit().putInt("v_fps_size", v).apply() }
    var fakeFpsStretch: Float
        get() = sp.getFloat("v_fps_stretch", 0.7f)
        set(v) { sp.edit().putFloat("v_fps_stretch", v).apply() }
    var fakeFpsTarget: Int
        get() = sp.getInt("v_fps_target", 180)
        set(v) { sp.edit().putInt("v_fps_target", v).apply() }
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
}
