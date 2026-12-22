import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "app.abhaydr.clipx"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "app.abhaydr.clipx"
        minSdk = 23
        targetSdk = 36
        versionCode = 10
        versionName = "1.2.1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            val keystoreFile = System.getenv("KEYSTORE_FILE")
            if (!keystoreFile.isNullOrBlank()) {
                val ksPassword = System.getenv("KEYSTORE_PASSWORD")
                val kPassword = System.getenv("KEY_PASSWORD")?.takeIf { it.isNotBlank() } ?: ksPassword
                storeFile = file(keystoreFile)
                if (keystoreFile.endsWith(".p12", ignoreCase = true) || keystoreFile.endsWith(".pfx", ignoreCase = true)) {
                    storeType = "PKCS12"
                }
                storePassword = ksPassword
                keyAlias = System.getenv("KEY_ALIAS")
                keyPassword = kPassword
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                    getDefaultProguardFile("proguard-android-optimize.txt"),
                    "proguard-rules.pro"
            )
            if (!System.getenv("KEYSTORE_FILE").isNullOrBlank()) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
    }
    dependenciesInfo {
        // Disables dependency metadata when building APKs and AABs (for F-Droid / IzzyOnDroid).
        includeInApk = false
        includeInBundle = false
    }
    lint {
        disable.add("MissingTranslation")
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}