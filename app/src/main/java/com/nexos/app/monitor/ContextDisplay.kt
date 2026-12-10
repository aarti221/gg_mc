package com.nexos.app.monitor

import android.content.Context
import android.hardware.display.DisplayManager
import android.view.Display

object ContextDisplay {
    fun defaultDisplay(context: Context): Display? {
        val displayManager = context.getSystemService(DisplayManager::class.java) ?: return null
        return displayManager.getDisplay(Display.DEFAULT_DISPLAY)
    }
}
