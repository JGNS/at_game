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
    namespace = "com.gamexigua.watermelon.main"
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

    // androidx
    implementation(libs.androidx.fragment)
    implementation(libs.androidx.lifecycle)

    // coroutines
    implementation(libs.coroutines)

    // recyclerView
    implementation(libs.recyclerview)

    // di
    implementation(libs.hilt)
    kapt(libs.hilt.compiler)

    // arouter
    implementation(libs.arouter.api)
    kapt(libs.arouter.compiler)

    implementation(libs.brvh)
    implementation(libs.coil)
    implementation(libs.bannerviewpager)

    compileOnly(libs.backgroundLibrary)

    implementation(libs.moshi)
    ksp(libs.moshi.codegen)

    implementation("com.liulishuo.filedownloader:library:1.7.7")
    implementation("androidx.cardview:cardview:1.0.0")
    implementation("com.google.code.gson:gson:2.10.1")

    // 穿山甲广告位
    implementation(projects.localAAR.pangleAds)
}