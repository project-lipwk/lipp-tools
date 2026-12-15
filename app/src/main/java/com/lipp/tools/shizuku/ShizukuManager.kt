package com.lipp.tools.shizuku

import android.content.Context
import android.content.pm.PackageManager
import rikka.shizuku.Shizuku
import java.lang.reflect.Method

object ShizukuManager {
    private const val REQ_CODE = 1001
    private var initialized = false
    private var listener: ((Boolean, String) -> Unit)? = null
    private var newProcessMethod: Method? = null

    private val permissionListener = Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
        if (requestCode == REQ_CODE) {
            listener?.invoke(
                grantResult == PackageManager.PERMISSION_GRANTED,
                if (grantResult == 0) "Shizuku granted" else "Shizuku denied"
            )
        }
    }

    private val binderListener = Shizuku.OnBinderReceivedListener {
        listener?.invoke(isGranted(), if (isGranted()) "Shizuku connected" else "Shizuku permission needed")
    }

    private val deadListener = Shizuku.OnBinderDeadListener {
        listener?.invoke(false, "Shizuku dead")
    }

    fun init(ctx: Context) {
        if (initialized) return
        initialized = true
        Shizuku.addRequestPermissionResultListener(permissionListener)
        Shizuku.addBinderReceivedListener(binderListener)
        Shizuku.addBinderDeadListener(deadListener)
        try {
            newProcessMethod = Shizuku::class.java.getDeclaredMethod(
                "newProcess",
                Array<String>::class.java,
                Array<String>::class.java,
                String::class.java
            ).apply { isAccessible = true }
        } catch (_: Exception) {
            try {
                newProcessMethod = Shizuku::class.java.getDeclaredMethod(
                    "newProcess",
                    Array<String>::class.java,
                    Array<String>::class.java,
                    String::class.java,
                    Array<String>::class.java
                ).apply { isAccessible = true }
            } catch (_: Exception) {}
        }
    }

    fun isAlive(): Boolean = try { Shizuku.pingBinder() } catch (_: Exception) { false }

    fun checkPermission(): Boolean {
        if (!isAlive()) return false
        return try {
            Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        } catch (_: Exception) { false }
    }

    fun requestPermission() {
        if (isAlive() && !checkPermission()) {
            try { Shizuku.requestPermission(REQ_CODE) } catch (_: Exception) {}
        }
    }

    fun isGranted(): Boolean = isAlive() && checkPermission()

    fun setListener(l: (Boolean, String) -> Unit) { listener = l }

    private fun runShell(cmd: Array<String>): Process? {
        if (!isGranted()) return null
        val method = newProcessMethod ?: return null
        return try {
            @Suppress("UNCHECKED_CAST")
            method.invoke(null, cmd, null, null) as? Process
        } catch (_: Exception) { null }
    }

    fun exec(command: String): String {
        if (!isGranted()) return "err: no permission"
        return try {
            val p = runShell(arrayOf("sh", "-c", command)) ?: return "err: no process"
            val out = p.inputStream.bufferedReader().readText()
            val err = p.errorStream.bufferedReader().readText()
            p.waitFor()
            if (err.isNotBlank()) err else out
        } catch (e: Exception) {
            "err: ${e.message}"
        }
    }

    fun execQuiet(command: String): Boolean {
        if (!isGranted()) return false
        return try {
            val p = runShell(arrayOf("sh", "-c", command)) ?: return false
            p.waitFor() == 0
        } catch (_: Exception) { false }
    }
}
