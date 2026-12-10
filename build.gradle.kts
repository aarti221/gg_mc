plugins {
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false

    // NEXOS update channel configuration
    val UPDATE_MANIFEST_URL = "https://raw.githubusercontent.com/aarti221/gamespace/nexos-2.0.0-beta.18-ref/docs/update-release/beta.json"
}

android {
    namespace = "com.nexos.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.nexos.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 30
        versionName = "2.0.0-beta.18"

        // Update manifest URL baked into the APK
        buildConfigField("String", "UPDATE_MANIFEST_URL", ""$UPDATE_MANIFEST_URL"")
    }

    compose {
        kotlinCompilerExtensionVersion = "1.5.1"
    }

    // Signing config - using the JKS file from ~/.antigem/keys/
    signingConfigs {
        create("release") {
            storeFile = file("${System.getProperty("user.home")}/.antigem/keys/nexos-release.jks")
            storePassword = ""
            keyAlias = "nexos"
            keyPassword = ""
        }
    }
    release {
        signingConfig = signingConfigs.getByName("release")
    }
}
