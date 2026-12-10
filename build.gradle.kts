plugins {
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false

    // NEXOS update channel configuration
    val UPDATE_MANIFEST_URL = "https://raw.githubusercontent.com/aarti221/gamespace/nexos-2.0.0-beta.18-ref/docs/update-release/beta.json"
}