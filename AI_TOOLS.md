# NEXOS local tool registry

The local router and optional Needle 3 bridge use the same allow-listed tool surface.

Current tools:

- `launch_game(query)`
- `toggle_overlay()`
- `open_game_manager()`
- `go_home()`
- `device_info()`
- `battery_status()`
- `memory_status()`
- `thermal_status()`
- `save_note(text)`
- `calculate(expression)`

The registry returns a structured `ToolResult` with one of:

- SUCCESS
- UNAVAILABLE
- PERMISSION_REQUIRED
- FAILED

The AI layer never gets arbitrary shell, filesystem, or unrestricted Android access.
