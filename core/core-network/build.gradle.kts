import com.gamexigua.watermelon.Configuration

@Suppress("DSL_SCOPE_VIOLATION")
plugins {
    alias(libs.plugins.com.android.library)
    alias(libs.plugins.org.jetbrains.kotlin.android)
    alias(libs.plugins.ksp)
    kotlin("kapt")
    id("com.google.dagger.hilt.android")
}

kotlin {
    jvmToolchain(11)
}

android {
    namespace = "com.gamexigua.watermelon.core.network"
    compileSdk = Configuration.compileSdk

    defaultConfig {
        minSdk = Configuration.minSdk
        targetSdk = Configuration.targetSdk

        // 是否开启 http log 打印
        buildConfigField("boolean", "HTTP_LOG_ENABLE", "true")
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
    api(projects.core.coreCommon)
    api(projects.core.coreBase)

    // coroutines
    implementation(libs.coroutines)

    implementation(libs.core.ktx)
    implementation(libs.material)

    // network
    implementation(libs.sandwich)
    implementation(libs.retrofit)
    implementation(libs.retrofit.moshi)
    implementation(libs.okhttp)
    implementation(libs.okhttp.interceptor)

    // json parsing
    implementation(libs.moshi)
    ksp(libs.moshi.codegen)

    // di
    implementation(libs.hilt)
    kapt(libs.hilt.compiler)

    implementation("com.github.JessYanCoding:RetrofitUrlManager:1.4.0")
}