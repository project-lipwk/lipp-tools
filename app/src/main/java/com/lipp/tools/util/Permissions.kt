package com.lipp.tools.util
import android.Manifest
import android.app.Activity
import android.os.Build
object Permissions {
    fun requestNotification(activity: Activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            activity.requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 100)
    }
}
