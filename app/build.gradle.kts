
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val geminiApiKey =
    (project.findProperty("GEMINI_API_KEY") as String?) ?: ""

android {
    namespace = "com.salmanai.jarvis"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.salmanai.jarvis"
        minSdk = 23
        targetSdk = 35
        versionCode = 2
        versionName = "2.0"

        buildConfigField(
            "String",
            "GEMINI_API_KEY",
            "\"$geminiApiKey\""
        )
    }

    buildFeatures {
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}
