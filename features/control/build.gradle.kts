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
    namespace = "com.gamexigua.watermelon.control"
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

    // 键盘事件
    // implementation(projects.keyboard)

    implementation(libs.core.ktx)
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.constraintlayout)

    // androidx
    implementation(libs.androidx.fragment)
    implementation(libs.androidx.lifecycle)
    implementation(libs.lifecycle.livedata.ktx)
    implementation(libs.lifecycle.runtime.ktx)

    implementation(libs.coil)

    // coroutines
    implementation(libs.coroutines)

    // recyclerView
    implementation(libs.recyclerview)

    // arouter
    kapt(libs.arouter.compiler)

    // di
    implementation(libs.hilt)
    kapt(libs.hilt.compiler)

    implementation(projects.localAAR.haimaCloudGame)
    implementation(projects.localAAR.anTongSDK)
    compileOnly(libs.constraintlayout)
    implementation(libs.brvh)

    // implementation("com.blankj:utilcodex:1.31.1")
    implementation("com.github.li-xiaojun:XPopup:2.10.0")
}