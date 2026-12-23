package com.lipp.tools.util

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo

data class InstalledApp(
    val name: String,
    val packageName: String,
    val isGame: Boolean
)

object AppScanner {
    private var cached: List<InstalledApp>? = null
    private var cachedAt = 0L
    private const val CACHE_TTL = 5 * 60 * 1000L // 5 menit

    fun scanAll(ctx: Context): List<InstalledApp> {
        val now = System.currentTimeMillis()
        cached?.let {
            if (now - cachedAt < CACHE_TTL) return it
        }
        val pm = ctx.packageManager

        // Cepet: pake queryIntentActivities untuk launcher apps doang
        // (100x lebih cepat dari getInstalledApplications + filter)
        val mainIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolved: List<ResolveInfo> = pm.queryIntentActivities(mainIntent, 0)

        val seen = HashSet<String>()
        val result = ArrayList<InstalledApp>(resolved.size)
        for (ri in resolved) {
            val pkg = ri.activityInfo?.packageName ?: continue
            if (pkg == ctx.packageName) continue
            if (!seen.add(pkg)) continue
            val label = try {
                ri.loadLabel(pm).toString()
            } catch (_: Exception) { pkg }
            val appInfo = ri.activityInfo?.applicationInfo
            val isGame = appInfo != null &&
                ((appInfo.flags and android.content.pm.ApplicationInfo.FLAG_IS_GAME) != 0 ||
                 appInfo.category == android.content.pm.ApplicationInfo.CATEGORY_GAME)
            result.add(InstalledApp(label, pkg, isGame))
        }
        val sorted = result.sortedWith(
            compareByDescending<InstalledApp> { it.isGame }.thenBy { it.name.lowercase() }
        )
        cached = sorted
        cachedAt = now
        return sorted
    }

    fun invalidate() { cached = null; cachedAt = 0L }
}
