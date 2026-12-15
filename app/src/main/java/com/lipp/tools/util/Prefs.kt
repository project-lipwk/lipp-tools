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
}
