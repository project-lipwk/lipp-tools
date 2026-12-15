package com.lipp.tools.monitor
object CpuMonitor {
    fun readUsage(): Float = try {
        val a = readProcStat(); Thread.sleep(300); val b = readProcStat()
        val dTotal = (b[0]+b[1]+b[2]+b[3]+b[4]+b[5]+b[6]) - (a[0]+a[1]+a[2]+a[3]+a[4]+a[5]+a[6])
        val dIdle = (b[3]+b[4]) - (a[3]+a[4])
        if (dTotal == 0L) 0f else (100f * (dTotal - dIdle) / dTotal)
    } catch (_: Exception) { 0f }
    private fun readProcStat(): LongArray =
        java.io.File("/proc/stat").readLines().first().split(" ").drop(1)
            .map { it.trim().toLongOrNull() ?: 0L }.toLongArray()
}
