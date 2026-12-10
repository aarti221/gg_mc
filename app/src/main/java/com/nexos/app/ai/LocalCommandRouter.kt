package com.nexos.app.ai

import com.nexos.app.model.ToolResult

/**
 * Deterministic local fallback router. It is intentionally not presented as an LLM.
 * Needle 3 can be attached later through Needle3Bridge when the native runtime is vendored.
 */
class LocalCommandRouter(private val registry: NexosToolRegistry) {
    fun route(text: String): ToolResult {
        val q = text.trim().lowercase()
        return when {
            q.contains("open game manager") || q.contains("game manager") -> registry.execute("open_game_manager")
            q.contains("open overlay") || q.contains("show overlay") || q.contains("aura") -> registry.execute("toggle_overlay")
            q.contains("home") || q == "exit game" -> registry.execute("go_home")
            q.contains("device info") || q.contains("device information") -> registry.execute("device_info")
            q.contains("thermal") || q.contains("temperature") -> registry.execute("thermal_status")
            q.contains("battery") -> registry.execute("battery_status")
            q.contains("memory") || q.contains("ram") -> registry.execute("memory_status")
            q.contains("launch ") -> registry.execute("launch_game", mapOf("query" to q.removePrefix("launch ")))
            q.startsWith("note ") -> registry.execute("save_note", mapOf("text" to text.drop(5)))
            q.contains("calculate ") -> registry.execute("calculate", mapOf("expression" to text.substringAfter("calculate ", "")))
            else -> ToolResult(com.nexos.app.model.ToolResultKind.UNAVAILABLE, "No local NEXOS tool matched this command.")
        }
    }
}
