package com.nexos.app.data

import android.content.Context

class LocalStore(context: Context) {
    private val prefs = context.getSharedPreferences("nexos_local", Context.MODE_PRIVATE)

    var notes: String
        get() = prefs.getString("notes", "NEXOS Tactical Notes\n\nKeep your game profile and session notes here.") ?: ""
        set(value) { prefs.edit().putString("notes", value).apply() }

    var powerMode: String
        get() = prefs.getString("power_mode", "Balanced") ?: "Balanced"
        set(value) { prefs.edit().putString("power_mode", value).apply() }

    var soundEffects: Boolean
        get() = prefs.getBoolean("sound_effects", true)
        set(value) { prefs.edit().putBoolean("sound_effects", value).apply() }

    var auraEnabled: Boolean
        get() = prefs.getBoolean("aura_enabled", false)
        set(value) { prefs.edit().putBoolean("aura_enabled", value).apply() }

    fun calculatorBuffer(): String = prefs.getString("calc", "") ?: ""
    fun setCalculatorBuffer(value: String) = prefs.edit().putString("calc", value).apply()
}
