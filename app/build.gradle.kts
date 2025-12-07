plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("org.jetbrains.kotlin.plugin.compose")

    id("kotlin-kapt")
}

android {
    namespace = "com.example.animeapi"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.animeapi"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
    buildFeatures {
        compose = true
    }

    packaging {
        // Necesario para evitar errores de duplicados con algunas dependencias
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation("androidx.compose.material:material-icons-extended")

    // ---- NAVEGACIÓN EN COMPOSE ----
    implementation("androidx.navigation:navigation-compose:2.7.7")

    // ---- VIEWMODEL Y LIFECYCLE (Versiones unificadas) ----
    // Se unifica a la versión 2.7.0 para evitar conflictos.
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")

    // ---- RED (RETROFIT) ----
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")

    // ---- BASE DE DATOS (ROOM) ----
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    kapt("androidx.room:room-compiler:2.6.1")

    // ---- CARGA DE IMÁGENES (COIL para Compose) ----
    implementation("io.coil-kt:coil-compose:2.6.0")

    // ---- TRADUCCIÓN (ML KIT) ----
    implementation("com.google.mlkit:translate:17.0.2")

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.7.1")

    implementation("androidx.core:core-splashscreen:1.0.1")

    // ---- DEPENDENCIAS DE TEST Y DEBUG ----
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
    implementation(libs.androidx.core.ktx) // Versión de catálogo de libs
    implementation(libs.androidx.activity.compose) // Versión de catálogo de libs
    implementation(platform(libs.androidx.compose.bom)) // BOM gestiona versiones de Compose
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
}
