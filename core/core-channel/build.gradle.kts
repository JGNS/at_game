import com.gamexigua.watermelon.Configuration

@Suppress("DSL_SCOPE_VIOLATION") // TODO: Remove once KTIJ-19369 is fixed
plugins {
    alias(libs.plugins.com.android.library)
    alias(libs.plugins.org.jetbrains.kotlin.android)
}

android {
    namespace = "com.gamexigua.watermelon.core.channel"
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
}

dependencies {
    // 抖音 Applog 上报组件
    implementation("com.bytedance.applog:RangersAppLog-Lite-cn:6.15.4")
    // 抖音商业化组件
    implementation("com.bytedance.applog:RangersAppLog-All-convert:6.15.4")

    // 快手分包sdk
    implementation(projects.localAAR.kuaiShouPackage)

    implementation(libs.okhttp)
    implementation(libs.moshi)

    implementation("com.blankj:utilcodex:1.31.1")

    implementation("com.github.gzu-liyujiang:Android_CN_OAID:4.2.8") {
        exclude(group = "com.huawei.hms", module = "ads-identifier")
        exclude(group = "com.hihonor.mcs", module = "ads-identifier")
    }

    implementation("com.huawei.hms:ads-identifier:3.4.62.300")
    implementation("com.huawei.hms:ads-installreferrer:3.4.62.300")
    implementation("com.hihonor.mcs:ads-identifier:1.0.3.300")
    implementation("com.google.android.gms:play-services-ads-identifier:18.1.0")
}