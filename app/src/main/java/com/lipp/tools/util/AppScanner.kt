package com.lipp.tools.util
import android.content.Context
import android.content.pm.PackageManager
data class InstalledApp(val name: String, val packageName: String, val isGame: Boolean)
object AppScanner {
    fun scanAll(ctx: Context): List<InstalledApp> {
        val pm = ctx.packageManager
        val apps = pm.getInstalledApplications(PackageManager.GET_META_DATA)
        val result = mutableListOf<InstalledApp>()
        for (info in apps) {
            if (pm.getLaunchIntentForPackage(info.packageName) == null) continue
            if (info.packageName == ctx.packageName) continue
            val label = try { pm.getApplicationLabel(info).toString() } catch (_: Exception) { info.packageName }
            val isGame = (info.flags and android.content.pm.ApplicationInfo.FLAG_IS_GAME) != 0 ||
                         (info.category == android.content.pm.ApplicationInfo.CATEGORY_GAME)
            result.add(InstalledApp(label, info.packageName, isGame))
        }
        return result.sortedWith(compareByDescending<InstalledApp> { it.isGame }.thenBy { it.name.lowercase() })
    }
}
