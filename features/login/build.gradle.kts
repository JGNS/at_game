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
    namespace = "com.gamexigua.watermelon.login"
    compileSdk = Configuration.compileSdk

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    kotlinOptions {
        jvmTarget = "11"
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
    compileOnly(libs.backgroundLibrary)

    // arouter
    implementation(libs.arouter.api)
    kapt(libs.arouter.compiler)

    // di
    implementation(libs.hilt)
    kapt(libs.hilt.compiler)

    implementation("androidx.activity:activity-ktx:1.7.1")

    implementation(projects.localAAR.qqLogin)
    implementation(projects.localAAR.pangleAds)

    implementation("com.tencent.mm.opensdk:wechat-sdk-android:6.8.26")
    implementation(libs.moshi)

    // 微信登录
    implementation("com.tencent.mm.opensdk:wechat-sdk-android:6.8.26")
    implementation("com.github.bumptech.glide:glide:4.15.1")
}