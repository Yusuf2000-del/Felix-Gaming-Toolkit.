package com.felix.gamingtoolkit

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.Debug
import android.os.PowerManager

data class DeviceStats(
    val appMemoryMb: Int,
    val availableRamMb: Int,
    val totalRamMb: Int,
    val thermalStatus: String
)

class DeviceMonitor(private val context: Context) {
    fun collect(): DeviceStats {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memoryInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memoryInfo)

        val appMemoryMb = Debug.getPss() / 1024
        val availableRamMb = (memoryInfo.availMem / (1024L * 1024L)).toInt()
        val totalRamMb = (memoryInfo.totalMem / (1024L * 1024L)).toInt()

        val thermal = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
            when (powerManager.currentThermalStatus) {
                PowerManager.THERMAL_STATUS_NONE -> "Normal"
                PowerManager.THERMAL_STATUS_LIGHT -> "Light"
                PowerManager.THERMAL_STATUS_MODERATE -> "Moderate"
                PowerManager.THERMAL_STATUS_SEVERE -> "Severe"
                PowerManager.THERMAL_STATUS_CRITICAL -> "Critical"
                PowerManager.THERMAL_STATUS_EMERGENCY -> "Emergency"
                PowerManager.THERMAL_STATUS_SHUTDOWN -> "Shutdown"
                else -> "Unknown"
            }
        } else {
            "Not supported"
        }

        return DeviceStats(appMemoryMb, availableRamMb, totalRamMb, thermal)
    }
}
