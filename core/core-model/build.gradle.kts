import com.gamexigua.watermelon.Configuration

@Suppress("DSL_SCOPE_VIOLATION")
plugins {
    alias(libs.plugins.com.android.library)
    alias(libs.plugins.org.jetbrains.kotlin.android)
    alias(libs.plugins.ksp)
    id(libs.plugins.kotlin.parcelize.get().pluginId)
}

kotlin {
    jvmToolchain(11)
}

android {
    namespace = "com.gamexigua.watermelon.core.model"
    compileSdk = Configuration.compileSdk

    defaultConfig {
        minSdk = Configuration.minSdk
        targetSdk = Configuration.targetSdk
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    kotlinOptions {
        jvmTarget = JavaVersion.VERSION_11.toString()
    }
}

dependencies {
    implementation(libs.moshi)
    implementation(libs.androidx.annotation.jvm)
    ksp(libs.moshi.codegen)
}