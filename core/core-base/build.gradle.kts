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
    namespace = "com.gamexigua.watermelon.core.base"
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

    sourceSets["main"].java.srcDir("src/main/kotlin")
}

kapt {
    arguments {
        arg("AROUTER_MODULE_NAME", project.name)
    }
}

dependencies {
    api(projects.core.coreRes)
    api(projects.core.coreCommon)
    api(projects.core.coreChannel)

    api(libs.core.ktx)
    api(libs.appcompat)
    api(libs.material)
    api(libs.multidex)

    api(libs.androidx.lifecycle)
    api(libs.lifecycle.livedata.ktx)
    api(libs.lifecycle.runtime.ktx)

    implementation(libs.androidx.fragment)

    api("com.orhanobut:logger:2.2.0")
    api("com.github.JessYanCoding:AndroidAutoSize:1.2.1")
    api("com.github.DylanCaiCoding.ViewBindingKTX:viewbinding-base:2.1.0")
    api("com.github.getActivity:Toaster:12.6")

    api(libs.mmkv)
    api(libs.backgroundLibrary)
    api("androidx.palette:palette:1.0.0")
    api("com.github.li-xiaojun:XPopup:2.10.0")
    api("org.greenrobot:eventbus:3.3.1")

    // di
    implementation(libs.hilt)
    kapt(libs.hilt.compiler)

    api(libs.arouter.api)
    kapt(libs.arouter.compiler)

    api("com.github.Justson.AgentWeb:agentweb-core:v5.0.6-androidx")
    api("com.alipay.sdk:alipaysdk-android:+@aar")
    api("com.blankj:utilcodex:1.31.1")

    api("com.jonathanfinerty.once:once:1.3.1")

    // 圆形头像
    api("de.hdodenhof:circleimageview:3.1.0")

    // 悬浮球
    api("com.github.getActivity:EasyWindow:10.6")

    implementation(libs.coil)
    implementation("com.github.bumptech.glide:glide:4.15.1")

    // 穿山甲广告位
    implementation(projects.localAAR.pangleAds)
    implementation(projects.localAAR.haimaCloudGame)
    implementation(projects.localAAR.anTongSDK)
}