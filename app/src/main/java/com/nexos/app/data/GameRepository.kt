package com.nexos.app.data

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import com.nexos.app.model.NexosGame

class GameRepository(private val context: Context) {
    private val prefs = context.getSharedPreferences("nexos_games", Context.MODE_PRIVATE)

    fun games(): List<NexosGame> {
        val pm = context.packageManager
        val launchIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return pm.queryIntentActivities(launchIntent, 0)
            .asSequence()
            .mapNotNull { info ->
                val appInfo = info.activityInfo?.applicationInfo ?: return@mapNotNull null
                if (appInfo.packageName == context.packageName) return@mapNotNull null
                val label = appInfo.loadLabel(pm)?.toString()?.trim().orEmpty()
                if (label.isBlank()) return@mapNotNull null
                val detectedGame = appInfo.category == ApplicationInfo.CATEGORY_GAME
                val manuallyManaged = prefs.getBoolean("managed:${appInfo.packageName}", detectedGame)
                if (!manuallyManaged) return@mapNotNull null
                NexosGame(
                    packageName = appInfo.packageName,
                    name = label,
                    isGame = detectedGame || manuallyManaged,
                    lastPlayedMs = prefs.getLong("last:${appInfo.packageName}", 0L)
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.name.lowercase() }
            .toList()
    }


    fun launchableApps(): List<NexosGame> {
        val pm = context.packageManager
        val launchIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return pm.queryIntentActivities(launchIntent, 0)
            .asSequence()
            .mapNotNull { info ->
                val appInfo = info.activityInfo?.applicationInfo ?: return@mapNotNull null
                if (appInfo.packageName == context.packageName) return@mapNotNull null
                val label = appInfo.loadLabel(pm)?.toString()?.trim().orEmpty()
                if (label.isBlank()) return@mapNotNull null
                NexosGame(
                    packageName = appInfo.packageName,
                    name = label,
                    isGame = appInfo.category == ApplicationInfo.CATEGORY_GAME,
                    lastPlayedMs = prefs.getLong("last:${appInfo.packageName}", 0L)
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.name.lowercase() }
            .toList()
    }

    fun markPlayed(packageName: String) {
        prefs.edit().putLong("last:$packageName", System.currentTimeMillis()).apply()
    }

    fun setManaged(packageName: String, managed: Boolean) {
        prefs.edit().putBoolean("managed:$packageName", managed).apply()
    }

    fun launch(packageName: String): Boolean {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        markPlayed(packageName)
        return true
    }
}
