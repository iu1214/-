package com.example.engine

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.util.DisplayMetrics
import android.view.WindowManager

data class DeviceSpecInfo(
    val deviceModel: String,
    val androidVersion: String,
    val cpuArchitecture: String,
    val cpuCores: Int,
    val screenResolutionPx: String,
    val screenDensityDpi: Int,
    val refreshRateHz: Int,
    val maxRefreshRateHz: Int,
    val refreshRateModeText: String,
    val totalMemoryMb: Long,
    val availableMemoryMb: Long
)

object DeviceInfoUtils {

    fun getDeviceSpecInfo(context: Context): DeviceSpecInfo {
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
        val displayMetrics = DisplayMetrics()
        
        @Suppress("DEPRECATION")
        val display = wm?.defaultDisplay
        @Suppress("DEPRECATION")
        display?.getMetrics(displayMetrics)

        val currentRefreshRate = display?.refreshRate?.toInt() ?: 60
        val maxSupportedRefreshRate = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val modes = display?.supportedModes
            modes?.maxOfOrNull { it.refreshRate }?.toInt() ?: currentRefreshRate
        } else {
            currentRefreshRate
        }

        val width = displayMetrics.widthPixels
        val height = displayMetrics.heightPixels
        val dpi = displayMetrics.densityDpi

        val cpuAbis = Build.SUPPORTED_ABIS.joinToString(", ").ifBlank { Build.CPU_ABI }
        val cpuCores = Runtime.getRuntime().availableProcessors()

        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memoryInfo = ActivityManager.MemoryInfo()
        if (activityManager != null) {
            activityManager.getMemoryInfo(memoryInfo)
        }

        val totalMb = memoryInfo.totalMem / (1024 * 1024)
        val availMb = memoryInfo.availMem / (1024 * 1024)

        val brand = Build.MANUFACTURER.replaceFirstChar { it.uppercase() }
        val model = Build.MODEL
        val fullModelName = if (model.startsWith(brand, ignoreCase = true)) model else "$brand $model"

        val modeText = if (maxSupportedRefreshRate > 60) {
            "自适应 60Hz - ${maxSupportedRefreshRate}Hz"
        } else {
            "动态自适应 60Hz"
        }

        return DeviceSpecInfo(
            deviceModel = fullModelName,
            androidVersion = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
            cpuArchitecture = cpuAbis,
            cpuCores = cpuCores,
            screenResolutionPx = "${width} x ${height} px",
            screenDensityDpi = dpi,
            refreshRateHz = if (currentRefreshRate > 0) currentRefreshRate else 60,
            maxRefreshRateHz = if (maxSupportedRefreshRate > 0) maxSupportedRefreshRate else 60,
            refreshRateModeText = modeText,
            totalMemoryMb = totalMb,
            availableMemoryMb = availMb
        )
    }
}
