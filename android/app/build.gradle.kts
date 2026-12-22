plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.ecoluxlink.tv"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.ecoluxlink.tv"
        minSdk = 28
        targetSdk = 28
        versionCode = 1
        versionName = "0.1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

// The receiver discovery shell intentionally uses Android platform APIs only.
// Add the WebRTC SDK in the media-transport milestone, when it is actually used.
dependencies {
}
