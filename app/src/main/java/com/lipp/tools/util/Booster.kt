package com.lipp.tools.util
import android.app.ActivityManager
import android.content.Context
object Booster {
    fun killBackground(ctx: Context) {
        val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        ctx.packageManager.getInstalledApplications(0).map { it.packageName }.forEach { pkg ->
            if (pkg != ctx.packageName) runCatching { am.killBackgroundProcesses(pkg) }
        }
    }
}
