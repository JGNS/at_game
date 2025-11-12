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
    namespace = "com.gamexigua.watermelon.core.data"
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

    kapt {
        correctErrorTypes = true
    }
}

kapt {
    arguments {
        arg("AROUTER_MODULE_NAME", project.name)
    }
}

dependencies {
    implementation(projects.core.coreBase)
    implementation(projects.core.coreNetwork)
    implementation(projects.core.coreDatabase)

    // 测速
    implementation(projects.localAAR.netConnectClient)

    // coroutines
    implementation(libs.coroutines)

    implementation(libs.sandwich)

    // di
    implementation(libs.hilt)
    kapt(libs.hilt.compiler)

    implementation(libs.moshi)
    ksp(libs.moshi.codegen)

    implementation("com.neovisionaries:nv-websocket-client:2.14")
    implementation("com.blankj:utilcodex:1.31.1")

    implementation(libs.arouter.api)
    kapt(libs.arouter.compiler)

    implementation("com.github.JessYanCoding:RetrofitUrlManager:1.4.0")

    // 因为需要穿山甲广告, 所以才接入
    compileOnly(projects.localAAR.pangleAds)
}