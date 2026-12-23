plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "hu.xiaomifull.assistant"
    compileSdk = 35

    defaultConfig {
        applicationId = "hu.xiaomifull.assistant"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
    }
}
