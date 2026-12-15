package com.lipp.tools.monitor
import android.app.ActivityManager
import android.content.Context
object MemMonitor {
    fun readUsagePct(ctx: Context): Float {
        val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val mi = ActivityManager.MemoryInfo(); am.getMemoryInfo(mi)
        return if (mi.totalMem == 0L) 0f else (100f * (mi.totalMem - mi.availMem) / mi.totalMem)
    }
}
