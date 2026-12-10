package com.nexos.app.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class NexosGame(
    val packageName: String,
    val name: String,
    val isGame: Boolean,
    val lastPlayedMs: Long = 0L
) : Parcelable

data class TelemetryState(
    val batteryPercent: Int? = null,
    val isCharging: Boolean = false,
    val batteryTemperatureC: Float? = null,
    val availableMemoryMb: Long? = null,
    val totalMemoryMb: Long? = null,
    val networkTransport: String = "Unavailable",
    val networkRttMs: Int? = null,
    val refreshRateHz: Float? = null,
    val thermalStatus: Int? = null,
    val cpuCores: Int = Runtime.getRuntime().availableProcessors(),
    val gameFps: Int? = null,
    val sampledAtMs: Long = System.currentTimeMillis()
)

enum class ToolResultKind { SUCCESS, UNAVAILABLE, PERMISSION_REQUIRED, FAILED }

data class ToolResult(
    val kind: ToolResultKind,
    val message: String,
    val data: Map<String, String> = emptyMap()
)
