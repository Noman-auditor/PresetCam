plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.example.presetcam"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.presetcam"

        minSdk = 26
        targetSdk = 35

        versionCode = 2
        versionName = "2.0.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }

        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {

    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.10.1")

    implementation(
        platform("androidx.compose:compose-bom:2025.04.01")
    )

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.material3:material3")

    implementation(
        "androidx.compose.material:material-icons-extended"
    )

    implementation("androidx.compose.ui:ui-tooling-preview")

    debugImplementation("androidx.compose.ui:ui-tooling")

    val lifecycle = "2.8.7"

    implementation(
        "androidx.lifecycle:lifecycle-runtime-ktx:$lifecycle"
    )

    implementation(
        "androidx.lifecycle:lifecycle-runtime-compose:$lifecycle"
    )

    implementation(
        "androidx.lifecycle:lifecycle-viewmodel-ktx:$lifecycle"
    )

    implementation(
        "androidx.lifecycle:lifecycle-viewmodel-compose:$lifecycle"
    )

    val media3 = "1.6.1"

    implementation(
        "androidx.media3:media3-exoplayer:$media3"
    )

    implementation(
        "androidx.media3:media3-session:$media3"
    )

    implementation(
        "androidx.media3:media3-ui:$media3"
    )

    val cameraX = "1.4.2"

    implementation("androidx.camera:camera-core:$cameraX")
    implementation("androidx.camera:camera-camera2:$cameraX")
    implementation("androidx.camera:camera-lifecycle:$cameraX")
    implementation("androidx.camera:camera-view:$cameraX")

    implementation(
        "org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.1"
    )

    implementation(
        "org.jetbrains.kotlinx:kotlinx-coroutines-guava:1.10.1"
    )

    implementation(
        "com.google.guava:guava:33.4.0-android"
    )
}
