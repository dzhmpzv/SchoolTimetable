plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "kz.schooltimetable"
    compileSdk = 35
    defaultConfig {
        applicationId = "kz.schooltimetable"
        minSdk = 26
        targetSdk = 35
        versionCode = 2
        versionName = "2.0"
    }
}
