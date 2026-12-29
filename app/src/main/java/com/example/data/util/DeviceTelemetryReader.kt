package com.example.data.util

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.Environment
import android.os.PowerManager
import android.os.StatFs
import com.example.data.model.DeviceTelemetry

object DeviceTelemetryReader {
    fun read(context: Context): DeviceTelemetry {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memoryInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memoryInfo)

        val totalRamMb = memoryInfo.totalMem / (1024L * 1024L)
        val availRamMb = memoryInfo.availMem / (1024L * 1024L)
        val usedRamMb = (totalRamMb - availRamMb).coerceAtLeast(0L)

        val statFs = StatFs(Environment.getDataDirectory().path)
        val totalStorageGb = (statFs.blockCountLong * statFs.blockSizeLong) / (1024.0 * 1024.0 * 1024.0)
        val availStorageGb = (statFs.availableBlocksLong * statFs.blockSizeLong) / (1024.0 * 1024.0 * 1024.0)

        val thermalLabel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
            when (powerManager.currentThermalStatus) {
                PowerManager.THERMAL_STATUS_NONE -> "Óptimo"
                PowerManager.THERMAL_STATUS_LIGHT -> "Templado"
                PowerManager.THERMAL_STATUS_MODERATE -> "Moderado"
                PowerManager.THERMAL_STATUS_SEVERE -> "Elevado"
                PowerManager.THERMAL_STATUS_CRITICAL -> "Crítico"
                else -> "Normal"
            }
        } else {
            "Normal"
        }

        val manufacturer = Build.MANUFACTURER.replaceFirstChar { it.uppercase() }
        val model = "$manufacturer ${Build.MODEL}"

        return DeviceTelemetry(
            deviceModel = model,
            androidVersion = Build.VERSION.RELEASE ?: "Android",
            sdkInt = Build.VERSION.SDK_INT,
            cpuCores = Runtime.getRuntime().availableProcessors(),
            usedRamMb = usedRamMb,
            totalRamMb = totalRamMb,
            availableStorageGb = availStorageGb,
            totalStorageGb = totalStorageGb,
            thermalStatusLabel = thermalLabel,
            isLowMemory = memoryInfo.lowMemory
        )
    }
}
