package com.nexos.app.ai

import com.nexos.app.model.ToolResult

class NexosToolRegistry(private val tools: List<NexosTool>) {
    fun toolNames(): List<String> = tools.map { it.name }

    fun execute(name: String, arguments: Map<String, String> = emptyMap()): ToolResult {
        val tool = tools.firstOrNull { it.name == name }
            ?: return ToolResult(com.nexos.app.model.ToolResultKind.UNAVAILABLE, "Unknown NEXOS tool: $name")
        return tool.execute(arguments)
    }
}
