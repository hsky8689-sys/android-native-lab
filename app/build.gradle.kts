plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

// Adresa backend-ului se citeste din app/.env la build si ajunge in BuildConfig
val env: Map<String, String> = providers.fileContents(layout.projectDirectory.file(".env"))
    .asText.getOrElse("")
    .lines()
    .map { it.trim() }
    .filter { it.contains("=") && !it.startsWith("#") }
    .associate { it.substringBefore("=").trim() to it.substringAfter("=").trim() }

android {
    namespace = "com.example.comenzi"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.comenzi"
        minSdk = 24
        // 37 blocheaza accesul la reteaua locala (10.0.2.2) fara permisiunea ACCESS_LOCAL_NETWORK
        targetSdk = 36
        versionCode = 2
        versionName = "2.0"

        // 10.0.2.2 = localhost-ul calculatorului, vazut din emulator
        buildConfigField("String", "BASE_URL", "\"${env["BASE_URL"] ?: "10.0.2.2"}\"")
        buildConfigField("String", "BASE_PORT", "\"${env["BASE_PORT"] ?: "8080"}\"")
        buildConfigField("String", "LOGGED_IN_USER_KEY", "\"${env["LOGGED_IN_USER_KEY"] ?: "?"}\"")
        buildConfigField("String", "TOKEN_KEY", "\"${env["TOKEN_KEY"] ?: "?"}\"")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.runtime)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.common)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
    implementation(libs.retrofit)
    implementation(libs.converter.gson)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(libs.osmdroid.android)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.datastore.preferences)
    ksp(libs.androidx.room.compiler)
    implementation(libs.koin.androidx.compose)
    implementation(libs.androidx.work.runtime.ktx)
}