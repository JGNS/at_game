import com.gamexigua.watermelon.Configuration

@Suppress("DSL_SCOPE_VIOLATION")
plugins {
    alias(libs.plugins.com.android.library)
    alias(libs.plugins.org.jetbrains.kotlin.android)
    kotlin("kapt")
    id("com.google.dagger.hilt.android")
}

kotlin {
    jvmToolchain(11)
}

android {
    namespace = "com.gamexigua.watermelon.detail"
    compileSdk = Configuration.compileSdk

    defaultConfig {
        minSdk = Configuration.minSdk
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11

    }

    kotlinOptions {
        jvmTarget = JavaVersion.VERSION_11.toString()
    }

    kapt {
        correctErrorTypes = true
    }

    viewBinding.enable = true

    sourceSets["main"].java.srcDir("src/main/kotlin")
}

kapt {
    arguments {
        arg("AROUTER_MODULE_NAME", project.name)
    }
}

dependencies {
    implementation(projects.core.coreData)
    implementation(projects.core.coreBase)
    implementation(projects.core.coreRes)
    implementation(projects.core.coreCommon)

    implementation(libs.core.ktx)
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.constraintlayout)

    implementation(libs.androidx.lifecycle)
    compileOnly(libs.backgroundLibrary)

    // arouter
    implementation(libs.arouter.api)
    kapt(libs.arouter.compiler)

    // di
    implementation(libs.hilt)
    kapt(libs.hilt.compiler)

    implementation(libs.coil)
    implementation(libs.bannerviewpager)

    implementation(libs.moshi)

    val activity_version = "1.7.1"

    // Java language implementation
    implementation("androidx.activity:activity:$activity_version")
    // Kotlin
    implementation("androidx.activity:activity-ktx:$activity_version")
    implementation(libs.brvh)
    implementation("com.blankj:utilcodex:1.31.1")

    // 穿山甲广告位
    implementation(projects.localAAR.pangleAds)
}