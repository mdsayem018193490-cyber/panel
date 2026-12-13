package com.example.util

import android.app.ActivityManager
import android.content.Context
import android.hardware.display.DisplayManager
import android.os.BatteryManager
import android.os.Build
import android.util.DisplayMetrics
import android.view.Display
import android.view.WindowManager
import com.example.model.DeviceDetails
import java.util.Locale
import kotlin.math.roundToInt

object DeviceInfoReader {
    fun read(context: Context): DeviceDetails {
        val manufacturer = Build.MANUFACTURER.replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
        }
        val model = Build.MODEL
        val manufacturerModel = if (model.startsWith(manufacturer, ignoreCase = true)) {
            model
        } else {
            "$manufacturer $model"
        }

        val androidVersion = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"
        val abi = Build.SUPPORTED_ABIS.firstOrNull() ?: "arm64-v8a"
        val cores = Runtime.getRuntime().availableProcessors()

        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        activityManager?.getMemoryInfo(memInfo)
        val totalRamGb = memInfo.totalMem / (1024.0 * 1024.0 * 1024.0)
        val availRamGb = memInfo.availMem / (1024.0 * 1024.0 * 1024.0)
        val ramSummary = String.format(Locale.US, "%.1f / %.1f GB Free", availRamGb, totalRamGb)

        val screenSummary = readScreenSummary(context)

        val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val battery = batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
            ?.takeIf { it in 0..100 } ?: 100

        return DeviceDetails(
            manufacturerModel = manufacturerModel,
            androidVersion = androidVersion,
            cpuAbi = abi,
            cpuCores = cores,
            ramSummary = ramSummary,
            screenSummary = screenSummary,
            batteryPercent = battery,
        )
    }

    @Suppress("DEPRECATION")
    private fun readScreenSummary(context: Context): String {
        val displayManager = context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
        val display = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)
        val refreshHz = display?.refreshRate?.roundToInt() ?: 60

        val metrics = DisplayMetrics()
        val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && windowManager != null) {
            val bounds = windowManager.currentWindowMetrics.bounds
            return "${bounds.width()}x${bounds.height()} • ${refreshHz}Hz"
        } else if (display != null) {
            display.getRealMetrics(metrics)
            return "${metrics.widthPixels}x${metrics.heightPixels} • ${refreshHz}Hz"
        }
        val resMetrics = context.resources.displayMetrics
        return "${resMetrics.widthPixels}x${resMetrics.heightPixels} • ${refreshHz}Hz"
    }
}
