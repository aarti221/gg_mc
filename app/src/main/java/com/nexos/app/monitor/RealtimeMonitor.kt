package com.nexos.app.monitor

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import android.app.ActivityManager
import com.nexos.app.model.TelemetryState

class RealtimeMonitor(private val context: Context) {
    private val appContext = context.applicationContext
    private val activityManager = appContext.getSystemService(ActivityManager::class.java)
    private val connectivityManager = appContext.getSystemService(ConnectivityManager::class.java)
    private val powerManager = appContext.getSystemService(PowerManager::class.java)

    fun sample(): TelemetryState {
        val batteryIntent = appContext.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val batteryPercent = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)?.takeIf { it >= 0 }
        val batteryScale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val pct = if (batteryPercent != null && batteryScale > 0) ((batteryPercent * 100f) / batteryScale).toInt() else null
        val chargingState = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = chargingState == BatteryManager.BATTERY_STATUS_CHARGING || chargingState == BatteryManager.BATTERY_STATUS_FULL
        val tempTenths = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE)
        val tempC = tempTenths?.takeIf { it != Int.MIN_VALUE }?.div(10f)

        val memInfo = ActivityManager.MemoryInfo()
        activityManager?.getMemoryInfo(memInfo)
        val availableMb = memInfo.availMem.takeIf { it > 0 }?.div(1024 * 1024)
        val totalMb = if (Build.VERSION.SDK_INT >= 16) memInfo.totalMem.takeIf { it > 0 }?.div(1024 * 1024) else null

        val network = connectivityManager?.activeNetwork
        val caps = network?.let { connectivityManager?.getNetworkCapabilities(it) }
        val transport = when {
            caps == null -> "Unavailable"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi‑Fi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Cellular"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            else -> "Connected"
        }

        // Android does not expose a universal app-level game RTT measurement.
        val rtt = null

        val display = ContextDisplay.defaultDisplay(appContext)
        val refresh = display?.refreshRate?.takeIf { it > 0f }

        val thermal = if (Build.VERSION.SDK_INT >= 29 && powerManager != null) {
            powerManager.currentThermalStatus
        } else null

        return TelemetryState(
            batteryPercent = pct,
            isCharging = charging,
            batteryTemperatureC = tempC,
            availableMemoryMb = availableMb,
            totalMemoryMb = totalMb,
            networkTransport = transport,
            networkRttMs = rtt,
            refreshRateHz = refresh,
            thermalStatus = thermal,
            cpuCores = Runtime.getRuntime().availableProcessors(),
            gameFps = null,
            sampledAtMs = System.currentTimeMillis()
        )
    }
}
