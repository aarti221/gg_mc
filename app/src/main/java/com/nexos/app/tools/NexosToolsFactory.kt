package com.nexos.app.tools

import android.content.Context
import android.content.Intent
import android.provider.Settings
import com.nexos.app.ai.NexosTool
import com.nexos.app.data.GameRepository
import com.nexos.app.data.LocalStore
import com.nexos.app.model.ToolResult
import com.nexos.app.model.ToolResultKind
import com.nexos.app.overlay.OverlayService
import com.nexos.app.monitor.RealtimeMonitor

object NexosToolsFactory {
    fun create(context: Context): List<NexosTool> {
        val appContext = context.applicationContext
        val games = GameRepository(appContext)
        val store = LocalStore(appContext)
        val monitor = RealtimeMonitor(appContext)

        return listOf(
            object : NexosTool {
                override val name = "launch_game"
                override val description = "Launch a managed installed Android game by name."
                override fun execute(arguments: Map<String, String>): ToolResult {
                    val query = arguments["query"].orEmpty()
                    val game = games.games().firstOrNull { it.name.contains(query, ignoreCase = true) }
                        ?: return ToolResult(ToolResultKind.UNAVAILABLE, "No managed game matched: $query")
                    return if (games.launch(game.packageName)) {
                        ToolResult(ToolResultKind.SUCCESS, "Launching ${game.name}.")
                    } else {
                        ToolResult(ToolResultKind.FAILED, "Android could not launch ${game.name}.")
                    }
                }
            },
            object : NexosTool {
                override val name = "toggle_overlay"
                override val description = "Show or hide the NEXOS AURA FLOAT overlay."
                override fun execute(arguments: Map<String, String>): ToolResult {
                    return if (Settings.canDrawOverlays(appContext)) {
                        OverlayService.toggle(appContext)
                        ToolResult(ToolResultKind.SUCCESS, "NEXOS overlay toggle requested.")
                    } else {
                        ToolResult(ToolResultKind.PERMISSION_REQUIRED, "Display-over-other-apps permission is required.")
                    }
                }
            },
            object : NexosTool {
                override val name = "open_game_manager"
                override val description = "Open the NEXOS in-game Game Manager overlay."
                override fun execute(arguments: Map<String, String>): ToolResult {
                    return if (Settings.canDrawOverlays(appContext)) {
                        OverlayService.showPanel(appContext)
                        ToolResult(ToolResultKind.SUCCESS, "Game Manager requested.")
                    } else {
                        ToolResult(ToolResultKind.PERMISSION_REQUIRED, "Display-over-other-apps permission is required.")
                    }
                }
            },
            object : NexosTool {
                override val name = "go_home"
                override val description = "Return to the Android home screen."
                override fun execute(arguments: Map<String, String>): ToolResult {
                    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    appContext.startActivity(intent)
                    return ToolResult(ToolResultKind.SUCCESS, "Returned to the Android home screen.")
                }
            },
            object : NexosTool {
                override val name = "device_info"
                override val description = "Read current NEXOS device telemetry."
                override fun execute(arguments: Map<String, String>): ToolResult {
                    val t = monitor.sample()
                    return ToolResult(ToolResultKind.SUCCESS, "Device telemetry read.", mapOf(
                        "battery" to (t.batteryPercent?.toString() ?: "Unavailable"),
                        "memory_mb" to (t.availableMemoryMb?.toString() ?: "Unavailable"),
                        "refresh_hz" to (t.refreshRateHz?.toString() ?: "Unavailable"),
                        "network" to t.networkTransport
                    ))
                }
            },
            object : NexosTool {
                override val name = "battery_status"
                override val description = "Read current battery percentage and temperature."
                override fun execute(arguments: Map<String, String>): ToolResult {
                    val t = monitor.sample()
                    return ToolResult(ToolResultKind.SUCCESS, "Battery ${t.batteryPercent?.let { "$it%" } ?: "Unavailable"}, temperature ${t.batteryTemperatureC?.let { "$it°C" } ?: "Unavailable"}.")
                }
            },
            object : NexosTool {
                override val name = "memory_status"
                override val description = "Read available device memory."
                override fun execute(arguments: Map<String, String>): ToolResult {
                    val t = monitor.sample()
                    return ToolResult(ToolResultKind.SUCCESS, "Available memory: ${t.availableMemoryMb?.let { "$it MB" } ?: "Unavailable"}.")
                }
            },
            object : NexosTool {
                override val name = "thermal_status"
                override val description = "Read Android thermal status and battery temperature."
                override fun execute(arguments: Map<String, String>): ToolResult {
                    val t = monitor.sample()
                    return ToolResult(ToolResultKind.SUCCESS, "Thermal status: ${t.thermalStatus?.toString() ?: "Unavailable"}; battery temperature: ${t.batteryTemperatureC?.let { "$it°C" } ?: "Unavailable"}.")
                }
            },
            object : NexosTool {
                override val name = "save_note"
                override val description = "Append a note to NEXOS local notes."
                override fun execute(arguments: Map<String, String>): ToolResult {
                    val text = arguments["text"].orEmpty()
                    if (text.isBlank()) return ToolResult(ToolResultKind.FAILED, "Note text is empty.")
                    store.notes = (store.notes.trimEnd() + "\n" + text).trim()
                    return ToolResult(ToolResultKind.SUCCESS, "Note saved locally.")
                }
            },
            object : NexosTool {
                override val name = "calculate"
                override val description = "Safely calculate a basic arithmetic expression."
                override fun execute(arguments: Map<String, String>): ToolResult {
                    val expression = arguments["expression"].orEmpty()
                    val result = Calculator.evaluate(expression)
                    return if (result == "Error") ToolResult(ToolResultKind.FAILED, "Invalid expression.")
                    else ToolResult(ToolResultKind.SUCCESS, result)
                }
            }
        )
    }
}
