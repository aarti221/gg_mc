package com.nexos.app.ai

import com.nexos.app.model.ToolResult

interface NexosTool {
    val name: String
    val description: String
    fun execute(arguments: Map<String, String>): ToolResult
}
