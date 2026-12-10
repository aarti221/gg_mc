package com.nexos.app.overlay

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.nexos.app.MainActivity
import com.nexos.app.monitor.RealtimeMonitor
import com.nexos.app.ui.NexosTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class OverlayService : Service() {
    companion object {
        private const val CHANNEL_ID = "nexos_overlay"
        private const val NOTIFICATION_ID = 4101
        private const val ACTION_SHOW = "com.nexos.app.overlay.SHOW"
        private const val ACTION_TOGGLE = "com.nexos.app.overlay.TOGGLE"
        private var instance: OverlayService? = null

        fun start(context: Context?) {
            val ctx = context ?: return
            if (!Settings.canDrawOverlays(ctx)) return
            val intent = Intent(ctx, OverlayService::class.java)
            if (Build.VERSION.SDK_INT >= 26) ctx.startForegroundService(intent) else ctx.startService(intent)
        }

        fun stop(context: Context?) {
            val ctx = context ?: return
            ctx.stopService(Intent(ctx, OverlayService::class.java))
        }

        fun toggle(context: Context?) {
            val ctx = context ?: return
            if (!Settings.canDrawOverlays(ctx)) return
            val current = instance
            if (current == null) {
                val intent = Intent(ctx, OverlayService::class.java).setAction(ACTION_TOGGLE)
                if (Build.VERSION.SDK_INT >= 26) ctx.startForegroundService(intent) else ctx.startService(intent)
            } else current.togglePanel()
        }

        fun showPanel(context: Context?) {
            val ctx = context ?: return
            if (!Settings.canDrawOverlays(ctx)) return
            val current = instance
            if (current == null) {
                val intent = Intent(ctx, OverlayService::class.java).setAction(ACTION_SHOW)
                if (Build.VERSION.SDK_INT >= 26) ctx.startForegroundService(intent) else ctx.startService(intent)
            } else current.showPanel()
        }
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var wm: WindowManager
    private lateinit var overlayContext: Context
    private var handleView: ComposeView? = null
    private var panelView: ComposeView? = null
    private var panelShown = false
    private var currentTelemetry by mutableStateOf(com.nexos.app.model.TelemetryState())

    override fun onCreate() {
        super.onCreate()
        instance = this
        createChannel()
        startForeground(NOTIFICATION_ID, notification())
        wm = getSystemService(WindowManager::class.java)
        overlayContext = if (Build.VERSION.SDK_INT >= 30) {
            createWindowContext(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, null)
        } else {
            this
        }
        addHandle()
        serviceScope.launch {
            while (true) {
                currentTelemetry = RealtimeMonitor(overlayContext).sample()
                delay(1000)
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_SHOW -> showPanel()
            ACTION_TOGGLE -> togglePanel()
        }
        return START_STICKY
    }

    override fun onDestroy() {
        panelView?.let { runCatching { wm.removeView(it) } }
        handleView?.let { runCatching { wm.removeView(it) } }
        panelView = null
        handleView = null
        serviceScope.cancel()
        instance = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun addHandle() {
        if (handleView != null) return
        val view = ComposeView(overlayContext).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                NexosTheme {
                    var dragging by remember { mutableStateOf(false) }
                    Box(
                        modifier = Modifier.fillMaxSize().background(Color.Transparent).pointerInput(Unit) {
                            detectHorizontalDragGestures(
                                onHorizontalDrag = { _, dragAmount -> if (dragAmount > 6f) dragging = true },
                                onDragEnd = { if (dragging) showPanel(); dragging = false }
                            )
                        },
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(shape = RoundedCornerShape(topEnd = 18.dp, bottomEnd = 18.dp), color = Color(0xFF0B1F3D).copy(alpha = 0.88f), border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF00D8FF).copy(alpha = 0.45f))) {
                            Spacer(Modifier.width(12.dp).height(74.dp))
                        }
                    }
                }
            }
            setOnClickListener { togglePanel() }
        }
        val p = baseParams(width = 30, height = 110).apply {
            gravity = Gravity.START or Gravity.CENTER_VERTICAL
            x = 0
            y = 0
        }
        wm.addView(view, p)
        handleView = view
    }

    private fun baseParams(width: Int, height: Int) = WindowManager.LayoutParams(
        width.dp(overlayContext),
        height.dp(overlayContext),
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
        PixelFormat.TRANSLUCENT
    )

    private fun Int.dp(context: Context): Int = (this * context.resources.displayMetrics.density).toInt()

    private fun showPanel() {
        if (panelShown) return
        panelShown = true
        val view = ComposeView(overlayContext).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent { NexosTheme { GameManagerOverlay(telemetry = currentTelemetry, onClose = ::hidePanel, onHome = ::goHome) } }
        }
        val p = baseParams(width = 340, height = 500).apply {
            gravity = Gravity.TOP or Gravity.END
            x = 12.dp(overlayContext)
            y = 84.dp(overlayContext)
        }
        wm.addView(view, p)
        panelView = view
    }

    private fun hidePanel() {
        panelShown = false
        panelView?.let { runCatching { wm.removeView(it) } }
        panelView = null
    }

    private fun togglePanel() {
        if (panelShown) hidePanel() else showPanel()
    }

    private fun goHome() {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
        hidePanel()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(NotificationChannel(CHANNEL_ID, "NEXOS Overlay", NotificationManager.IMPORTANCE_LOW))
        }
    }

    private fun notification(): Notification {
        val builder = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, CHANNEL_ID) else Notification.Builder(this)
        return builder
            .setContentTitle("NEXOS overlay active")
            .setContentText("Game Manager and real-time monitoring are running.")
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .setOngoing(true)
            .build()
    }
}

@androidx.compose.runtime.Composable
private fun GameManagerOverlay(
    telemetry: com.nexos.app.model.TelemetryState,
    onClose: () -> Unit,
    onHome: () -> Unit
) {
    var tab by remember { mutableStateOf("performance") }
    Surface(shape = RoundedCornerShape(24.dp), color = Color(0xFF07182F).copy(alpha = 0.95f), border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF00D8FF).copy(alpha = 0.34f)), shadowElevation = 18.dp) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Gamepad, null, tint = Color(0xFF00D8FF))
                    Spacer(Modifier.width(7.dp))
                    Column {
                        Text("NEXOS GAME MANAGER", color = Color.White)
                        Text("Live control layer", color = Color(0xFF9EC5E8), style = androidx.compose.material3.MaterialTheme.typography.labelSmall)
                    }
                }
                IconButton(onClick = onClose) { Icon(Icons.Default.Close, null, tint = Color.White) }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("performance", "tools", "me").forEach { item ->
                    Text(
                        item.uppercase(),
                        color = if (tab == item) Color(0xFF00D8FF) else Color(0xFF9EC5E8),
                        modifier = Modifier.clickable { tab = item }.padding(6.dp),
                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            when (tab) {
                "performance" -> OverlayPerformance(telemetry)
                "tools" -> OverlayTools(onHome)
                else -> OverlayMe(telemetry, onHome)
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun OverlayPerformance(t: com.nexos.app.model.TelemetryState) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OverlayMetric("Battery", t.batteryPercent?.let { "$it%" } ?: "Unavailable")
        OverlayMetric("RAM", t.availableMemoryMb?.let { "$it MB free" } ?: "Unavailable")
        OverlayMetric("Display", t.refreshRateHz?.let { "%.0f Hz".format(it) } ?: "Unavailable")
        OverlayMetric("Thermal", if (t.thermalStatus == null) "Unavailable" else "Status ${t.thermalStatus}")
        OverlayMetric("Game FPS", "Unavailable")
        OverlayMetric("GPU", "Unavailable")
    }
}

@androidx.compose.runtime.Composable
private fun OverlayTools(onHome: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = onHome, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00A5FF), contentColor = Color(0xFF031024)), modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Home, null)
            Spacer(Modifier.width(5.dp))
            Text("Return to Home")
        }
        Text("Screenshot/recording requires a user-approved MediaProjection session and is intentionally not faked here.", color = Color(0xFFFFC86B), style = androidx.compose.material3.MaterialTheme.typography.labelSmall)
    }
}

@androidx.compose.runtime.Composable
private fun OverlayMe(t: com.nexos.app.model.TelemetryState, onHome: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("NEXOS session monitor", color = Color.White)
        Text("Network: ${t.networkTransport}", color = Color(0xFF9EC5E8))
        Text("CPU cores: ${t.cpuCores}", color = Color(0xFF9EC5E8))
        Button(onClick = onHome, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF725BFF), contentColor = Color.White)) { Text("Exit to Home") }
    }
}

@androidx.compose.runtime.Composable
private fun OverlayMetric(name: String, value: String) {
    Surface(shape = RoundedCornerShape(14.dp), color = Color(0xFF0B1F3D).copy(alpha = 0.76f), border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF00D8FF).copy(alpha = 0.16f))) {
        Row(modifier = Modifier.fillMaxWidth().padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(name, color = Color(0xFF9EC5E8))
            Text(value, color = if (value == "Unavailable") Color(0xFFFFC86B) else Color.White)
        }
    }
}
