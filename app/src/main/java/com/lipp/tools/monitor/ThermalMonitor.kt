package com.lipp.tools.monitor
object ThermalMonitor {
    fun readCpuTemp(): Float {
        for (p in listOf("/sys/class/thermal/thermal_zone0/temp","/sys/class/thermal/thermal_zone1/temp")) {
            runCatching {
                val f = java.io.File(p)
                if (f.canRead()) {
                    val v = f.readText().trim().toFloat()
                    return if (v > 1000) v / 1000f else v
                }
            }
        }
        return 0f
    }
}
