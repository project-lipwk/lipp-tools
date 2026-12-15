package com.lipp.tools.util

import android.content.Context

class Prefs(ctx: Context) {
    private val sp = ctx.getSharedPreferences("lipp", Context.MODE_PRIVATE)

    var gameMode: Boolean
        get() = sp.getBoolean("gm", false)
        set(v) { sp.edit().putBoolean("gm", v).apply() }

    var overlayOn: Boolean
        get() = sp.getBoolean("ov", false)
        set(v) { sp.edit().putBoolean("ov", v).apply() }

    var crosshairOn: Boolean
        get() = sp.getBoolean("ch_on", false)
        set(v) { sp.edit().putBoolean("ch_on", v).apply() }

    var crosshairColor: Int
        get() = sp.getInt("ch_color", 0xFFE60012.toInt())
        set(v) { sp.edit().putInt("ch_color", v).apply() }

    var crosshairSize: Int
        get() = sp.getInt("ch_size", 1) // 0 small, 1 medium, 2 large
        set(v) { sp.edit().putInt("ch_size", v).apply() }

    var crosshairStyle: Int
        get() = sp.getInt("ch_style", 0) // 0 dot, 1 cross, 2 circle, 3 tshape
        set(v) { sp.edit().putInt("ch_style", v).apply() }

    var autoGameMode: Boolean
        get() = sp.getBoolean("auto_gm", true)
        set(v) { sp.edit().putBoolean("auto_gm", v).apply() }
}
