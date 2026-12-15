package com.lipp.tools.shizuku

import android.content.Context
import android.content.pm.PackageManager
import rikka.shizuku.Shizuku

object ShizukuManager {
    private const val REQ_CODE = 1001
    private var initialized = false
    private var granted = false
    private var listener: ((Boolean, String) -> Unit)? = null

    private val permissionListener = Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
        if (requestCode == REQ_CODE) {
            granted = grantResult == PackageManager.PERMISSION_GRANTED
            listener?.invoke(granted, if (granted) "Shizuku granted" else "Shizuku denied")
        }
    }

    private val binderListener = Shizuku.OnBinderReceivedListener {
        granted = isAlive() && checkPermission()
        listener?.invoke(granted, if (granted) "Shizuku connected" else "Shizuku permission needed")
    }

    private val deadListener = Shizuku.OnBinderDeadListener {
        granted = false
        listener?.invoke(false, "Shizuku dead")
    }

    fun init(ctx: Context) {
        if (initialized) return
        initialized = true
        Shizuku.addRequestPermissionResultListener(permissionListener)
        Shizuku.addBinderReceivedListener(binderListener)
        Shizuku.addBinderDeadListener(deadListener)
    }

    fun isAlive(): Boolean = try { Shizuku.pingBinder() } catch (_: Exception) { false }

    fun checkPermission(): Boolean {
        if (!isAlive()) return false
        return try { Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED } catch (_: Exception) { false }
    }

    fun requestPermission() {
        if (!isAlive()) return
        try {
            if (!checkPermission()) Shizuku.requestPermission(REQ_CODE)
        } catch (_: Exception) {}
    }

    fun isGranted(): Boolean = isAlive() && checkPermission()

    fun setListener(l: (Boolean, String) -> Unit) { listener = l }

    fun exec(command: String): String {
        if (!isGranted()) return "err: no permission"
        return try {
            val process = Shizuku.newProcess(arrayOf("sh", "-c", command), null, null)
            val out = process.inputStream.bufferedReader().readText()
            val err = process.errorStream.bufferedReader().readText()
            process.waitFor()
            if (err.isNotBlank()) err else out
        } catch (e: Exception) {
            "err: ${e.message}"
        }
    }

    fun execQuiet(command: String): Boolean {
        if (!isGranted()) return false
        return try {
            val p = Shizuku.newProcess(arrayOf("sh", "-c", command), null, null)
            p.waitFor() == 0
        } catch (_: Exception) { false }
    }
}
