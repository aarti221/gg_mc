package com.nexos.app.ai

import android.content.Context
import com.nexos.app.model.ToolResult
import com.nexos.app.model.ToolResultKind

/**
 * Optional native adapter for Cactus/Needle 3.
 *
 * No native library is assumed to exist. The app reports unavailable until the
 * vendor assets and JNI bridge are supplied. This prevents a false "AI ready" state.
 */
class Needle3Bridge(context: Context) {
    private val appContext = context.applicationContext
    private var loaded = false

    init {
        loaded = try {
            System.loadLibrary("nexos_cactus")
            true
        } catch (_: UnsatisfiedLinkError) {
            false
        }
    }

    fun isAvailable(): Boolean = loaded

    fun run(query: String, toolSchemaJson: String): ToolResult {
        if (!loaded) {
            return ToolResult(
                ToolResultKind.UNAVAILABLE,
                "Needle 3 native engine is not vendored in this build."
            )
        }
        return try {
            val result = nativeRun(query, toolSchemaJson)
            ToolResult(ToolResultKind.SUCCESS, result)
        } catch (t: Throwable) {
            ToolResult(ToolResultKind.FAILED, "Needle 3 failed: ${t.message ?: "native error"}")
        }
    }

    private external fun nativeRun(query: String, toolSchemaJson: String): String
}
