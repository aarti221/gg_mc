# NEXOS architecture

```text
MainActivity / Compose UI
        |
        +-- MainViewModel
        |      |
        |      +-- GameRepository -> PackageManager
        |      +-- RealtimeMonitor -> BatteryManager / ActivityManager /
        |      |                      ConnectivityManager / DisplayManager /
        |      |                      PowerManager
        |      +-- LocalStore -> SharedPreferences
        |      +-- NexosToolRegistry
        |             |
        |             +-- LocalCommandRouter
        |             +-- Needle3Bridge (optional native engine)
        |
        +-- OverlayService
               |
               +-- WindowManager / TYPE_APPLICATION_OVERLAY
               +-- left-edge handle
               +-- Game Manager panel
               +-- shared RealtimeMonitor
```

## Important crash-safety rule

Never read `Context.display` from a service/application context. NEXOS uses `DisplayManager.getDisplay(Display.DEFAULT_DISPLAY)` for telemetry and a `createWindowContext(TYPE_APPLICATION_OVERLAY, ...)` visual context for overlay Compose views.

## Capability rules

Every provider returns a nullable/unavailable value when Android does not expose the capability. The UI must never convert unavailable values into fake numbers.
