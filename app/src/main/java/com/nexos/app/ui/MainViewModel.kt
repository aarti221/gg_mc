package com.nexos.app.ui

import android.app.Application
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nexos.app.ai.LocalCommandRouter
import com.nexos.app.ai.Needle3Bridge
import com.nexos.app.ai.NexosToolRegistry
import com.nexos.app.data.GameRepository
import com.nexos.app.data.LocalStore
import com.nexos.app.model.NexosGame
import com.nexos.app.model.TelemetryState
import com.nexos.app.tools.NexosToolsFactory
import com.nexos.app.monitor.RealtimeMonitor
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val context = app.applicationContext
    private val gamesRepo = GameRepository(context)
    private val monitor = RealtimeMonitor(context)
    private val store = LocalStore(context)
    private val registry = NexosToolRegistry(NexosToolsFactory.create(context))
    private val commandRouter = LocalCommandRouter(registry)
    private val needle = Needle3Bridge(context)

    private val _games = MutableStateFlow<List<NexosGame>>(emptyList())
    val games: StateFlow<List<NexosGame>> = _games.asStateFlow()

    private val _telemetry = MutableStateFlow(TelemetryState())
    val telemetry: StateFlow<TelemetryState> = _telemetry.asStateFlow()

    private val _selectedPackage = MutableStateFlow<String?>(null)
    val selectedPackage: StateFlow<String?> = _selectedPackage.asStateFlow()

    private val _notes = MutableStateFlow(store.notes)
    val notes: StateFlow<String> = _notes.asStateFlow()

    private val _aiMessage = MutableStateFlow("")
    val aiMessage: StateFlow<String> = _aiMessage.asStateFlow()

    private val _aiNeedleAvailable = MutableStateFlow(needle.isAvailable())
    val aiNeedleAvailable: StateFlow<Boolean> = _aiNeedleAvailable.asStateFlow()

    init {
        refreshGames()
        viewModelScope.launch {
            while (true) {
                _telemetry.value = monitor.sample()
                delay(1000)
            }
        }
    }

    fun refreshGames() { _games.value = gamesRepo.games() }
    fun allLaunchableApps(): List<NexosGame> = gamesRepo.launchableApps()
    fun setGameManaged(packageName: String, managed: Boolean) { gamesRepo.setManaged(packageName, managed); refreshGames() }

    fun selectGame(game: NexosGame) { _selectedPackage.value = game.packageName }

    fun setNotes(value: String) {
        _notes.value = value
        store.notes = value
    }

    fun selectPowerMode(value: String) { store.powerMode = value }
    fun currentPowerMode(): String = store.powerMode
    fun soundEffectsEnabled(): Boolean = store.soundEffects
    fun setSoundEffects(value: Boolean) { store.soundEffects = value }

    fun overlayPermissionGranted(): Boolean = Settings.canDrawOverlays(context)
    fun localCommand(text: String) {
        _aiMessage.value = commandRouter.route(text).message
        refreshGames()
    }
}
