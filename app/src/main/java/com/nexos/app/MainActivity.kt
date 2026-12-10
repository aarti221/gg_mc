package com.nexos.app

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DeviceThermostat
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Note
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nexos.app.model.NexosGame
import com.nexos.app.model.TelemetryState
import com.nexos.app.overlay.OverlayService
import com.nexos.app.ui.MainViewModel
import com.nexos.app.ui.NexosTheme
import java.text.DateFormat
import java.util.Date
import kotlin.math.max

private val Abyss = androidx.compose.ui.graphics.Color(0xFF061329)
private val Deep = androidx.compose.ui.graphics.Color(0xFF07182F)
private val Card = androidx.compose.ui.graphics.Color(0xFF0B1F3D)
private val Blue = androidx.compose.ui.graphics.Color(0xFF087CFF)
private val Electric = androidx.compose.ui.graphics.Color(0xFF00A5FF)
private val Cyan = androidx.compose.ui.graphics.Color(0xFF00D8FF)
private val Violet = androidx.compose.ui.graphics.Color(0xFF725BFF)
private val TextPrimary = androidx.compose.ui.graphics.Color(0xFFF0F7FF)
private val TextMuted = androidx.compose.ui.graphics.Color(0xFF9EC5E8)

class MainActivity : ComponentActivity() {
    private val notificationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        setContent {
            NexosTheme {
                NexosRoot(
                    onOverlayPermission = {
                        startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                    }
                )
            }
        }
    }
}

@Composable
private fun NexosRoot(
    onOverlayPermission: () -> Unit,
    vm: MainViewModel = viewModel()
) {
    val games by vm.games.collectAsState()
    val telemetry by vm.telemetry.collectAsState()
    val selectedPkg by vm.selectedPackage.collectAsState()
    val notes by vm.notes.collectAsState()
    val aiMessage by vm.aiMessage.collectAsState()
    val needleAvailable by vm.aiNeedleAvailable.collectAsState()
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf("games") }
    var showDrawer by remember { mutableStateOf(false) }
    var showBoot by remember { mutableStateOf(true) }
    var showPerf by remember { mutableStateOf(false) }
    var showNotes by remember { mutableStateOf(false) }
    var showAi by remember { mutableStateOf(false) }
    var showDiagnostics by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showManageGames by remember { mutableStateOf(false) }
    var calculator by remember { mutableStateOf(false) }
    var timer by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (vm.soundEffectsEnabled()) com.nexos.app.tools.NexosSounds.play(context, R.raw.nexos_boot)
        kotlinx.coroutines.delay(1100)
        showBoot = false
    }

    Box(modifier = androidx.compose.ui.Modifier.fillMaxSize().background(Abyss)) {
        Column(modifier = androidx.compose.ui.Modifier.fillMaxSize()) {
            NexosHeader(onMenu = { showDrawer = true }, telemetry = telemetry)
            when (selectedTab) {
                "games" -> GameHub(
                    games = games,
                    selectedPkg = selectedPkg,
                    telemetry = telemetry,
                    onSelect = vm::selectGame,
                    onLaunch = { game ->
                        val hasOverlay = vm.overlayPermissionGranted()
                        if (hasOverlay) OverlayService.start(context)
                        if (vm.soundEffectsEnabled()) com.nexos.app.tools.NexosSounds.play(context, R.raw.nexos_whoosh)
                        vm.localCommand("launch ${game.name}")
                    },
                    onPerformance = { showPerf = true },
                    onNotes = { showNotes = true },
                    onAi = { showAi = true },
                    onDiagnostics = { showDiagnostics = true },
                    onManageGames = { showManageGames = true }
                )
                "performance" -> PerformanceScreen(telemetry = telemetry, powerMode = vm.currentPowerMode(), onMode = vm::selectPowerMode)
                "diagnostics" -> DiagnosticsScreen(telemetry = telemetry, overlayGranted = vm.overlayPermissionGranted(), needleAvailable = needleAvailable)
                "settings" -> SettingsScreen(onOverlayPermission = onOverlayPermission, soundEnabled = vm.soundEffectsEnabled(), onSoundChanged = vm::setSoundEffects)
            }
        }

        if (showDrawer) {
            Drawer(
                onClose = { showDrawer = false },
                onGames = { showDrawer = false; selectedTab = "games" },
                onPerformance = { showDrawer = false; selectedTab = "performance" },
                onDiagnostics = { showDrawer = false; selectedTab = "diagnostics" },
                onSettings = { showDrawer = false; selectedTab = "settings" },
                onNotes = { showDrawer = false; showNotes = true },
                onCalculator = { showDrawer = false; calculator = true },
                onTimer = { showDrawer = false; timer = true },
                onAi = { showDrawer = false; showAi = true },
                overlayGranted = vm.overlayPermissionGranted(),
                onToggleOverlay = {
                    if (vm.overlayPermissionGranted()) OverlayService.toggle(context)
                    else onOverlayPermission()
                }
            )
        }

        AnimatedVisibility(visible = showBoot, enter = fadeIn(tween(200))) {
            BootOverlay()
        }

        if (showPerf) ModalCard(title = "My gaming performance", onClose = { showPerf = false }) {
            PerformanceScreen(telemetry, vm.currentPowerMode(), vm::selectPowerMode)
        }
        if (showDiagnostics) ModalCard(title = "Diagnostics", onClose = { showDiagnostics = false }) {
            DiagnosticsScreen(telemetry, vm.overlayPermissionGranted(), needleAvailable)
        }
        if (showNotes) ModalCard(title = "Quick Notes", onClose = { showNotes = false }) {
            NotesScreen(notes = notes, onChange = vm::setNotes)
        }
        if (showAi) ModalCard(title = "NEXOS Local AI", onClose = { showAi = false }) {
            AiScreen(message = aiMessage, onExecute = vm::localCommand)
        }
        if (showManageGames) ModalCard(title = "Game Library", onClose = { showManageGames = false }) {
            ManageGamesScreen(apps = vm.allLaunchableApps(), onSetManaged = vm::setGameManaged)
        }
        if (calculator) ModalCard(title = "Calculator", onClose = { calculator = false }) { CalculatorScreen() }
        if (timer) ModalCard(title = "Timer", onClose = { timer = false }) { TimerScreen() }
    }
}

@Composable
private fun NexosHeader(onMenu: () -> Unit, telemetry: TelemetryState) {
    Row(
        modifier = androidx.compose.ui.Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
    ) {
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            IconButton(onClick = onMenu) { Icon(Icons.Default.Menu, "Menu", tint = TextPrimary) }
            Spacer(androidx.compose.ui.Modifier.width(6.dp))
            Column {
                Text("NEXOS", color = TextPrimary, style = androidx.compose.material3.MaterialTheme.typography.titleLarge)
                Text("GAME SPACE", color = Cyan, style = androidx.compose.material3.MaterialTheme.typography.labelSmall)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Chip(text = "${telemetry.refreshRateHz?.let { "%.0f".format(it) } ?: "—"} Hz")
            Chip(text = telemetry.batteryPercent?.let { "$it%" } ?: "N/A")
        }
    }
}

@Composable
private fun GameHub(
    games: List<NexosGame>,
    selectedPkg: String?,
    telemetry: TelemetryState,
    onSelect: (NexosGame) -> Unit,
    onLaunch: (NexosGame) -> Unit,
    onPerformance: () -> Unit,
    onNotes: () -> Unit,
    onAi: () -> Unit,
    onDiagnostics: () -> Unit,
    onManageGames: () -> Unit
) {
    val selected = games.firstOrNull { it.packageName == selectedPkg } ?: games.firstOrNull()
    Column(modifier = androidx.compose.ui.Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp)) {
        if (games.isEmpty()) {
            GlassCard {
                Icon(Icons.Default.Gamepad, null, tint = Cyan, modifier = androidx.compose.ui.Modifier.size(36.dp))
                Text("No managed games detected", color = TextPrimary, style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
                Text("NEXOS uses Android's installed-app catalog. Mark supported games as managed from the game library.", color = TextMuted)
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = androidx.compose.ui.Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                games.take(8).forEach { game ->
                    GameChip(game, active = game.packageName == selected?.packageName, onClick = { onSelect(game) })
                }
            }
            Spacer(androidx.compose.ui.Modifier.height(12.dp))
            GlassCard {
                Row(modifier = androidx.compose.ui.Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = androidx.compose.ui.Modifier.weight(1f)) {
                        Text(selected?.name ?: "NEXOS", color = TextPrimary, style = androidx.compose.material3.MaterialTheme.typography.headlineSmall)
                        Spacer(androidx.compose.ui.Modifier.height(4.dp))
                        Text("Game profile • ${if (selected != null) "Managed" else "Select a game"}", color = Cyan, style = androidx.compose.material3.MaterialTheme.typography.labelMedium)
                    }
                    Icon(Icons.Default.Gamepad, null, tint = Cyan, modifier = androidx.compose.ui.Modifier.size(40.dp))
                }
                Spacer(androidx.compose.ui.Modifier.height(18.dp))
                NexusCoreVisual()
                Spacer(androidx.compose.ui.Modifier.height(16.dp))
                TelemetryRow(telemetry)
                Spacer(androidx.compose.ui.Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = androidx.compose.ui.Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onPerformance, modifier = androidx.compose.ui.Modifier.weight(0.8f)) {
                        Icon(Icons.Default.Tune, null)
                        Spacer(androidx.compose.ui.Modifier.width(5.dp))
                        Text("Performance")
                    }
                    Button(
                        onClick = { selected?.let(onLaunch) },
                        enabled = selected != null,
                        colors = ButtonDefaults.buttonColors(containerColor = Electric, contentColor = Abyss),
                        modifier = androidx.compose.ui.Modifier.weight(1.2f)
                    ) {
                        Icon(Icons.Default.PlayArrow, null)
                        Spacer(androidx.compose.ui.Modifier.width(5.dp))
                        Text("Launch")
                    }
                }
            }
        }

        Spacer(androidx.compose.ui.Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = androidx.compose.ui.Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = onManageGames, modifier = androidx.compose.ui.Modifier.weight(1f)) {
                Icon(Icons.Default.Add, null); Spacer(androidx.compose.ui.Modifier.width(5.dp)); Text("Manage games")
            }
            OutlinedButton(onClick = onDiagnostics, modifier = androidx.compose.ui.Modifier.weight(1f)) {
                Icon(Icons.Default.Shield, null); Spacer(androidx.compose.ui.Modifier.width(5.dp)); Text("Diagnostics")
            }
        }
        Spacer(androidx.compose.ui.Modifier.height(8.dp))
        QuickActions(onNotes = onNotes, onAi = onAi, onDiagnostics = onDiagnostics)
        Spacer(androidx.compose.ui.Modifier.height(18.dp))
        Text("Real-time status", color = TextPrimary, style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
        Spacer(androidx.compose.ui.Modifier.height(8.dp))
        StatusGrid(telemetry)
        Spacer(androidx.compose.ui.Modifier.height(24.dp))
        Text("NEXOS does not fabricate unsupported telemetry.", color = TextMuted, style = androidx.compose.material3.MaterialTheme.typography.labelSmall, modifier = androidx.compose.ui.Modifier.navigationBarsPadding())
    }
}

@Composable
private fun NexusCoreVisual() {
    Box(modifier = androidx.compose.ui.Modifier.fillMaxWidth().height(170.dp), contentAlignment = androidx.compose.ui.Alignment.Center) {
        Box(modifier = androidx.compose.ui.Modifier.size(150.dp).background(Blue.copy(alpha = 0.15f), CircleShape))
        Surface(shape = RoundedCornerShape(34.dp), color = Deep.copy(alpha = 0.78f), shadowElevation = 14.dp, border = androidx.compose.foundation.BorderStroke(1.dp, Cyan.copy(alpha = 0.45f))) {
            Box(modifier = androidx.compose.ui.Modifier.size(132.dp), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                    Text("N", color = Cyan, style = androidx.compose.material3.MaterialTheme.typography.displayMedium)
                    Text("NEXOS", color = TextPrimary, style = androidx.compose.material3.MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun TelemetryRow(t: TelemetryState) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = androidx.compose.ui.Modifier.fillMaxWidth()) {
        TelemetryCard("Battery", t.batteryPercent?.let { "$it%" } ?: "Unavailable", ModifierWeight = 1f)
        TelemetryCard("Network", t.networkTransport, ModifierWeight = 1f)
        TelemetryCard("Display", t.refreshRateHz?.let { "%.0f Hz".format(it) } ?: "Unavailable", ModifierWeight = 1f)
    }
}

@Composable
private fun StatusGrid(t: TelemetryState) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = androidx.compose.ui.Modifier.fillMaxWidth()) {
            StatusCard("CPU Cores", t.cpuCores.toString(), 0.5f)
            StatusCard("RAM", t.availableMemoryMb?.let { "$it MB free" } ?: "Unavailable", 0.5f)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = androidx.compose.ui.Modifier.fillMaxWidth()) {
            StatusCard("Battery Temp", t.batteryTemperatureC?.let { "%.1f°C".format(it) } ?: "Unavailable", 0.5f)
            StatusCard("Game FPS", "Unavailable", 0.5f)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = androidx.compose.ui.Modifier.fillMaxWidth()) {
            StatusCard("Thermal", thermalLabel(t.thermalStatus), 1f)
            StatusCard("Ping", t.networkRttMs?.let { "$it ms" } ?: "Unavailable", 1f)
        }
    }
}

@Composable
private fun StatusCard(title: String, value: String, weight: Float) {
    GlassCard(modifier = androidx.compose.ui.Modifier.weight(weight)) {
        Text(title, color = TextMuted, style = androidx.compose.material3.MaterialTheme.typography.labelSmall)
        Spacer(androidx.compose.ui.Modifier.height(4.dp))
        Text(value, color = if (value == "Unavailable") androidx.compose.ui.graphics.Color(0xFFFFC86B) else TextPrimary, style = androidx.compose.material3.MaterialTheme.typography.titleSmall)
    }
}

@Composable
private fun TelemetryCard(title: String, value: String, ModifierWeight: Float) {
    Surface(modifier = androidx.compose.ui.Modifier.weight(ModifierWeight), shape = RoundedCornerShape(18.dp), color = Card.copy(alpha = 0.74f), border = androidx.compose.foundation.BorderStroke(1.dp, Cyan.copy(alpha = 0.16f))) {
        Column(modifier = androidx.compose.ui.Modifier.padding(10.dp)) {
            Text(title, color = TextMuted, style = androidx.compose.material3.MaterialTheme.typography.labelSmall)
            Text(value, color = TextPrimary, style = androidx.compose.material3.MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun GameChip(game: NexosGame, active: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = androidx.compose.ui.Modifier.size(58.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (active) Blue.copy(alpha = 0.35f) else Card.copy(alpha = 0.7f),
        border = androidx.compose.foundation.BorderStroke(1.dp, if (active) Cyan else Cyan.copy(alpha = 0.16f))
    ) {
        Box(contentAlignment = androidx.compose.ui.Alignment.Center) {
            Text(game.name.take(1).uppercase(), color = if (active) Cyan else TextPrimary, style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun QuickActions(onNotes: () -> Unit, onAi: () -> Unit, onDiagnostics: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Quick tools", color = TextPrimary, style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = androidx.compose.ui.Modifier.fillMaxWidth()) {
            ToolButton("Notes", Icons.Default.Note, onNotes, 1f)
            ToolButton("AI", Icons.Default.Dashboard, onAi, 1f)
            ToolButton("Diagnostics", Icons.Default.Shield, onDiagnostics, 1f)
        }
    }
}

@Composable
private fun ToolButton(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit, weight: Float) {
    Surface(modifier = androidx.compose.ui.Modifier.weight(weight).clickable(onClick = onClick), shape = RoundedCornerShape(16.dp), color = Card.copy(alpha = 0.72f), border = androidx.compose.foundation.BorderStroke(1.dp, Cyan.copy(alpha = 0.18f))) {
        Row(modifier = androidx.compose.ui.Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Icon(icon, null, tint = Cyan, modifier = androidx.compose.ui.Modifier.size(18.dp))
            Text(label, color = TextPrimary, style = androidx.compose.material3.MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun PerformanceScreen(telemetry: TelemetryState, powerMode: String, onMode: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = androidx.compose.ui.Modifier.verticalScroll(rememberScrollState())) {
        GlassCard {
            Text("Thermal safety priority", color = Cyan, style = androidx.compose.material3.MaterialTheme.typography.labelLarge)
            Spacer(androidx.compose.ui.Modifier.height(5.dp))
            Text("Performance modes adjust NEXOS background work and overlay behavior within Android limits. They do not overclock CPU/GPU hardware.", color = TextMuted)
        }
        listOf("Power-saving", "Balanced", "PRO").forEach { mode ->
            Surface(
                modifier = androidx.compose.ui.Modifier.fillMaxWidth().clickable { onMode(mode) },
                shape = RoundedCornerShape(18.dp),
                color = if (powerMode == mode) Blue.copy(alpha = 0.24f) else Card.copy(alpha = 0.72f),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (powerMode == mode) Cyan else Cyan.copy(alpha = 0.14f))
            ) {
                Column(modifier = androidx.compose.ui.Modifier.padding(14.dp)) {
                    Text(mode, color = if (powerMode == mode) Cyan else TextPrimary, style = androidx.compose.material3.MaterialTheme.typography.titleSmall)
                    Text(
                        when (mode) {
                            "Power-saving" -> "Reduces NEXOS polling and animation overhead."
                            "Balanced" -> "Normal gaming monitoring balance."
                            else -> "Prioritizes NEXOS overlay responsiveness within thermal guardrails."
                        },
                        color = TextMuted,
                        style = androidx.compose.material3.MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
        GlassCard {
            Text("Hardware capability", color = TextPrimary, style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
            Spacer(androidx.compose.ui.Modifier.height(8.dp))
            CapabilityRow("CPU logical cores", telemetry.cpuCores.toString())
            CapabilityRow("Display refresh", telemetry.refreshRateHz?.let { "%.1f Hz".format(it) } ?: "Unavailable")
            CapabilityRow("GPU clock / usage", "Unavailable on this device")
            CapabilityRow("Game FPS", "Unavailable on this device")
        }
    }
}

@Composable
private fun ManageGamesScreen(apps: List<NexosGame>, onSetManaged: (String, Boolean) -> Unit) {
    Column(modifier = androidx.compose.ui.Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Select which installed launchable apps NEXOS treats as managed games.", color = TextMuted)
        apps.forEach { app ->
            Surface(shape = RoundedCornerShape(16.dp), color = Card.copy(alpha = 0.68f), border = androidx.compose.foundation.BorderStroke(1.dp, Cyan.copy(alpha = 0.14f))) {
                Row(modifier = androidx.compose.ui.Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Column(modifier = androidx.compose.ui.Modifier.weight(1f)) {
                        Text(app.name, color = TextPrimary)
                        Text(app.packageName, color = TextMuted, style = androidx.compose.material3.MaterialTheme.typography.labelSmall)
                    }
                    Checkbox(checked = app.isGame, onCheckedChange = { onSetManaged(app.packageName, it) })
                }
            }
        }
    }
}

@Composable
private fun DiagnosticsScreen(telemetry: TelemetryState, overlayGranted: Boolean, needleAvailable: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = androidx.compose.ui.Modifier.verticalScroll(rememberScrollState())) {
        DiagnosticRow("BatteryManager", telemetry.batteryPercent != null, telemetry.batteryPercent?.let { "$it%" } ?: "Unavailable")
        DiagnosticRow("Memory", telemetry.availableMemoryMb != null, telemetry.availableMemoryMb?.let { "$it MB free" } ?: "Unavailable")
        DiagnosticRow("Display", telemetry.refreshRateHz != null, telemetry.refreshRateHz?.let { "%.1f Hz".format(it) } ?: "Unavailable")
        DiagnosticRow("Thermal API", telemetry.thermalStatus != null, telemetry.thermalStatus?.let(::thermalLabel) ?: "Unavailable")
        DiagnosticRow("Overlay permission", overlayGranted, if (overlayGranted) "Granted" else "Permission required")
        DiagnosticRow("Needle 3 native engine", needleAvailable, if (needleAvailable) "Loaded" else "Not vendored in this build")
        DiagnosticRow("Game FPS", false, "Unavailable on this device")
        DiagnosticRow("GPU controls", false, "Unavailable on this device")
    }
}

@Composable
private fun SettingsScreen(onOverlayPermission: () -> Unit, soundEnabled: Boolean, onSoundChanged: (Boolean) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = androidx.compose.ui.Modifier.verticalScroll(rememberScrollState())) {
        GlassCard {
            Text("AURA FLOAT", color = TextPrimary, style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
            Text("Enable display-over-other-apps permission for the in-game handle and Game Manager.", color = TextMuted)
            Spacer(androidx.compose.ui.Modifier.height(8.dp))
            Button(onClick = onOverlayPermission, colors = ButtonDefaults.buttonColors(containerColor = Electric, contentColor = Abyss)) {
                Text("Manage Overlay Permission")
            }
        }
        GlassCard {
            Row(modifier = androidx.compose.ui.Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Column(modifier = androidx.compose.ui.Modifier.weight(1f)) {
                    Text("Launch sound effects", color = TextPrimary)
                    Text("NEXOS boot chime / launch whoosh.", color = TextMuted, style = androidx.compose.material3.MaterialTheme.typography.bodySmall)
                }
                androidx.compose.material3.Switch(checked = soundEnabled, onCheckedChange = onSoundChanged)
            }
        }
    }
}

@Composable
private fun NotesScreen(notes: String, onChange: (String) -> Unit) {
    androidx.compose.material3.OutlinedTextField(
        value = notes,
        onValueChange = onChange,
        modifier = androidx.compose.ui.Modifier.fillMaxWidth().height(260.dp),
        label = { Text("Local notes") }
    )
}

@Composable
private fun AiScreen(message: String, onExecute: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Local command router is active even without cloud AI.", color = TextMuted)
        androidx.compose.material3.OutlinedTextField(value = text, onValueChange = { text = it }, modifier = androidx.compose.ui.Modifier.fillMaxWidth(), label = { Text("Try: launch <game>, show overlay, battery, memory, note ...") })
        Button(onClick = { onExecute(text) }, enabled = text.isNotBlank(), colors = ButtonDefaults.buttonColors(containerColor = Electric, contentColor = Abyss), modifier = androidx.compose.ui.Modifier.fillMaxWidth()) {
            Text("Run locally")
        }
        if (message.isNotBlank()) {
            GlassCard { Text(message, color = TextPrimary) }
        }
    }
}

@Composable
private fun CalculatorScreen() {
    var expression by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("0") }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        androidx.compose.material3.OutlinedTextField(expression, { expression = it }, modifier = androidx.compose.ui.Modifier.fillMaxWidth(), label = { Text("Expression") })
        Button(onClick = { result = com.nexos.app.tools.Calculator.evaluate(expression) }, modifier = androidx.compose.ui.Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Electric, contentColor = Abyss)) { Text("Calculate") }
        GlassCard { Text(result, color = Cyan, style = androidx.compose.material3.MaterialTheme.typography.headlineSmall) }
    }
}

@Composable
private fun TimerScreen() {
    var seconds by remember { mutableLongStateOf(300) }
    var running by remember { mutableStateOf(false) }
    LaunchedEffect(running) {
        while (running && seconds > 0) {
            kotlinx.coroutines.delay(1000)
            seconds -= 1
            if (seconds <= 0) running = false
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        GlassCard {
            Text(String.format("%02d:%02d", seconds / 60, seconds % 60), color = Cyan, style = androidx.compose.material3.MaterialTheme.typography.displaySmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { running = !running }, colors = ButtonDefaults.buttonColors(containerColor = Electric, contentColor = Abyss)) { Text(if (running) "Pause" else "Start") }
                OutlinedButton(onClick = { running = false; seconds = 300 }) { Text("Reset") }
            }
        }
    }
}

@Composable
private fun Drawer(
    onClose: () -> Unit,
    onGames: () -> Unit,
    onPerformance: () -> Unit,
    onDiagnostics: () -> Unit,
    onSettings: () -> Unit,
    onNotes: () -> Unit,
    onCalculator: () -> Unit,
    onTimer: () -> Unit,
    onAi: () -> Unit,
    overlayGranted: Boolean,
    onToggleOverlay: () -> Unit
) {
    Box(modifier = androidx.compose.ui.Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.62f))) {
        Column(modifier = androidx.compose.ui.Modifier.fillMaxSize().width(310.dp).background(Deep).padding(16.dp)) {
            Row(modifier = androidx.compose.ui.Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Text("NEXOS", color = TextPrimary, style = androidx.compose.material3.MaterialTheme.typography.titleLarge)
                IconButton(onClick = onClose) { Icon(Icons.Default.Close, null, tint = TextPrimary) }
            }
            Spacer(androidx.compose.ui.Modifier.height(10.dp))
            DrawerItem("Games", Icons.Default.Gamepad, onGames)
            DrawerItem("Performance", Icons.Default.Tune, onPerformance)
            DrawerItem("AI Assistant", Icons.Default.Dashboard, onAi)
            DrawerItem("Thermal Guard", Icons.Default.DeviceThermostat, onDiagnostics)
            DrawerItem("Smart RAM Guard", Icons.Default.Shield, onDiagnostics)
            DrawerItem("Quick Notes", Icons.Default.Note, onNotes)
            DrawerItem("Calculator", Icons.Default.Calculate, onCalculator)
            DrawerItem("Timer", Icons.Default.Timer, onTimer)
            DrawerItem("Diagnostics", Icons.Default.Shield, onDiagnostics)
            DrawerItem("Settings", Icons.Default.Settings, onSettings)
            Spacer(androidx.compose.ui.Modifier.height(10.dp))
            OutlinedButton(onClick = onToggleOverlay, modifier = androidx.compose.ui.Modifier.fillMaxWidth()) {
                Text(if (overlayGranted) "Toggle AURA FLOAT" else "Enable AURA FLOAT")
            }
            Spacer(androidx.compose.ui.Modifier.height(8.dp))
            Text("Local-first • zero fake telemetry", color = TextMuted, style = androidx.compose.material3.MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun DrawerItem(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Row(modifier = androidx.compose.ui.Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 12.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
        Icon(icon, null, tint = Cyan, modifier = androidx.compose.ui.Modifier.size(20.dp))
        Spacer(androidx.compose.ui.Modifier.width(10.dp))
        Text(label, color = TextPrimary)
    }
}

@Composable
private fun BootOverlay() {
    Box(modifier = androidx.compose.ui.Modifier.fillMaxSize().background(Abyss.copy(alpha = 0.98f)), contentAlignment = androidx.compose.ui.Alignment.Center) {
        Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(shape = RoundedCornerShape(28.dp), color = Deep, border = androidx.compose.foundation.BorderStroke(1.dp, Cyan.copy(alpha = 0.5f))) {
                Box(modifier = androidx.compose.ui.Modifier.size(120.dp), contentAlignment = androidx.compose.ui.Alignment.Center) { Text("N", color = Cyan, style = androidx.compose.material3.MaterialTheme.typography.displayLarge) }
            }
            Text("NEXOS", color = TextPrimary, style = androidx.compose.material3.MaterialTheme.typography.headlineMedium)
            Text("ASSEMBLING LIQUID GLASS CORE…", color = Cyan, style = androidx.compose.material3.MaterialTheme.typography.labelSmall)
            LinearProgressIndicator(progress = { 0.85f }, modifier = androidx.compose.ui.Modifier.width(180.dp), color = Cyan, trackColor = Card)
        }
    }
}

@Composable
private fun ModalCard(title: String, onClose: () -> Unit, content: @Composable () -> Unit) {
    Box(modifier = androidx.compose.ui.Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.58f)).padding(18.dp), contentAlignment = androidx.compose.ui.Alignment.Center) {
        Surface(modifier = androidx.compose.ui.Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp), color = Deep, border = androidx.compose.foundation.BorderStroke(1.dp, Cyan.copy(alpha = 0.22f))) {
            Column(modifier = androidx.compose.ui.Modifier.padding(16.dp)) {
                Row(modifier = androidx.compose.ui.Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        IconButton(onClick = onClose) { Icon(Icons.Default.ArrowBack, null, tint = TextPrimary) }
                        Text(title, color = TextPrimary, style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
                    }
                    IconButton(onClick = onClose) { Icon(Icons.Default.Close, null, tint = TextMuted) }
                }
                Spacer(androidx.compose.ui.Modifier.height(6.dp))
                content()
            }
        }
    }
}

@Composable
private fun GlassCard(modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier, content: @Composable () -> Unit) {
    Surface(modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = Card.copy(alpha = 0.72f), border = androidx.compose.foundation.BorderStroke(1.dp, Cyan.copy(alpha = 0.18f)), shadowElevation = 10.dp) {
        Column(modifier = androidx.compose.ui.Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) { content() }
    }
}

@Composable
private fun Chip(text: String) {
    Surface(shape = RoundedCornerShape(999.dp), color = Card.copy(alpha = 0.76f), border = androidx.compose.foundation.BorderStroke(1.dp, Cyan.copy(alpha = 0.2f))) {
        Text(text, color = Cyan, style = androidx.compose.material3.MaterialTheme.typography.labelSmall, modifier = androidx.compose.ui.Modifier.padding(horizontal = 9.dp, vertical = 5.dp))
    }
}

@Composable
private fun CapabilityRow(title: String, value: String) {
    Row(modifier = androidx.compose.ui.Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(title, color = TextMuted)
        Text(value, color = if (value.contains("Unavailable")) androidx.compose.ui.graphics.Color(0xFFFFC86B) else TextPrimary)
    }
}

@Composable
private fun DiagnosticRow(name: String, ok: Boolean, value: String) {
    Surface(modifier = androidx.compose.ui.Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = Card.copy(alpha = 0.68f), border = androidx.compose.foundation.BorderStroke(1.dp, if (ok) androidx.compose.ui.graphics.Color(0xFF2DDE8A).copy(alpha = 0.3f) else androidx.compose.ui.graphics.Color(0xFFFFC86B).copy(alpha = 0.25f))) {
        Row(modifier = androidx.compose.ui.Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Column(modifier = androidx.compose.ui.Modifier.weight(1f)) {
                Text(name, color = TextPrimary)
                Text(value, color = TextMuted, style = androidx.compose.material3.MaterialTheme.typography.labelSmall)
            }
            Text(if (ok) "PASS" else "UNAVAILABLE", color = if (ok) androidx.compose.ui.graphics.Color(0xFF2DDE8A) else androidx.compose.ui.graphics.Color(0xFFFFC86B), style = androidx.compose.material3.MaterialTheme.typography.labelSmall)
        }
    }
}

private fun thermalLabel(status: Int?): String = when (status) {
    null -> "Unavailable"
    0 -> "None"
    1 -> "Light"
    2 -> "Moderate"
    3 -> "Severe"
    4 -> "Critical"
    5 -> "Emergency"
    6 -> "Shutdown"
    else -> "Unknown"
}
