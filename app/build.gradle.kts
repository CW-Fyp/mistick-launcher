plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.emran.mistick"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.emran.mistick"
        minSdk = 26          // Mi TV Stick = Android 10 (API 29)
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    // Kunci tetap (dalam repo) supaya APK baru boleh "update" atas yang lama.
    signingConfigs {
        create("mistick") {
            storeFile = file("mistick.keystore")
            storePassword = "android"
            keyAlias = "mistick"
            keyPassword = "android"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("mistick")
        }
        debug {
            signingConfig = signingConfigs.getByName("mistick")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
}
