import com.android.build.gradle.api.ApkVariantOutput
import com.gamexigua.watermelon.Configuration
import java.text.SimpleDateFormat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Date

@Suppress("DSL_SCOPE_VIOLATION")
plugins {
    alias(libs.plugins.com.android.application)
    alias(libs.plugins.org.jetbrains.kotlin.android)
    kotlin("kapt")
    id("com.google.dagger.hilt.android")
}

apply {
    from("../channel/flavor_channel.gradle")
}

kotlin {
    jvmToolchain(11)
}

android {
    namespace = "com.gamexigua.open"
    compileSdk = Configuration.compileSdk

    defaultConfig {
//        applicationId = "com.gamexigua.open"
        minSdk = Configuration.minSdk
        targetSdk = Configuration.targetSdk
        versionCode = Configuration.versionCode
        versionName = Configuration.versionName

        vectorDrawables.useSupportLibrary = true

        ndk {
            //noinspection ChromeOsAbiSupport
            abiFilters += listOf("armeabi-v7a", "arm64-v8a")
        }
    }

    signingConfigs {
        //release 签名、测试签名、渠道签名等
        create("at") {
            storeFile = file("../key/at.jks")
            storePassword = "xg123456"
            keyAlias = "xigua"
            keyPassword = "xg123456"
        }
    }

    flavorDimensions += "channel"

    //每次修改检查：多渠道配置，LoginService，SplashActivity启动图，ic_launcher
    productFlavors {
        //定义产品渠道/版本差异.不同包名、域名、图标等
        create("at") {
            dimension = "channel"
            applicationId = "com.gamexigua.open.at"
            signingConfig = signingConfigs.getByName("at")//c932fd140a9e3479e808ac238a89b18e
            manifestPlaceholders.putAll(
                mapOf(
                    "appIcon" to "@mipmap/ic_launcher_at",
//                    "appRoundIcon" to "@mipmap/ic_launcher_gh_round"
                )
            )
            resValue("string", "app_name", "xxx")
            buildConfigField("String", "app_key", "\"xxx\"")
            buildConfigField("String", "BASE_URL", "\"https://xxx/api\"")
            buildConfigField("String", "wx_app_id", "\"xxx\"")
            buildConfigField("String", "wx_app_secret", "\"xxx\"")
            buildConfigField("String", "wx_referer", "\"https://xxx.com\"")
//            buildConfigField("String", "wx_referer", "\"http://192.168.2.110:5173\"")
        }
        create("gh") {
            dimension = "channel"
            applicationId = "com.gamexigua.open.gh"
            signingConfig = signingConfigs.getByName("gh")//12ce7d8a1c764448454947d150448171
            manifestPlaceholders.putAll(
                mapOf(
                    "appIcon" to "@mipmap/ic_launcher_gh",
//                    "appRoundIcon" to "@mipmap/ic_launcher_gh_round"
                )
            )
            resValue("string", "app_name", "xxx")
            buildConfigField("String", "app_key", "\"xxx\"")
            buildConfigField("String", "BASE_URL", "\"https://xxx/api\"")
            buildConfigField("String", "wx_app_id", "\"xxx\"")
            buildConfigField("String", "wx_app_secret", "\"xxx\"")
            buildConfigField("String", "wx_referer", "\"https://xxx.com\"")
//            buildConfigField("String", "wx_referer", "\"http://192.168.2.110:5173\"")
        }
        create("hl") {
            dimension = "channel"
            applicationId = "com.gamexigua.open.hl"
            signingConfig = signingConfigs.getByName("hl")//9937c049a8e6d668e311c5a2340185e6
            manifestPlaceholders.putAll(
                mapOf(
                    "appIcon" to "@mipmap/ic_launcher_hl",
//                    "appRoundIcon" to "@mipmap/ic_launcher_gh_round"
                )
            )
            resValue("string", "app_name", "xxx")
            buildConfigField("String", "app_key", "\"xxx\"")
            buildConfigField("String", "BASE_URL", "\"xxx\"")
            buildConfigField("String", "wx_app_id", "\"\"")
            buildConfigField("String", "wx_app_secret", "\"\"")
            buildConfigField("String", "wx_referer", "\"xxx\"")
//            buildConfigField("String", "wx_referer", "\"http://192.168.2.110:5173\"")
        }
    }
    //定义构建模式（Debug/Release）
    buildTypes {
        getByName("release") {
            isMinifyEnabled = true
            isShrinkResources = false
            isDebuggable = false
            isZipAlignEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android.txt"), "proguard-rules.pro")
        }
        getByName("debug") {
            isMinifyEnabled = false
            isDebuggable = true
        }
    }


//    androidComponents {
//        onVariants { variant ->
//            variant.outputs
//                .forEach { output ->
//                    if (output is ApkVariantOutput) {
//                        val flavorName = variant.productFlavors.firstOrNull() ?: "noFlavor"
//                        val buildType = variant.buildType
//                        val versionName = output.versionName.orElse("1.0.0").get()
//                        val date = SimpleDateFormat("yyyyMMdd_HHmmss").format(Date())
//                        val newName = "${flavorName}_v${versionName}_${buildType}_$date.apk"
//                        output.outputFileName = newName
//                    }
//                }
//        }
//    }
    android.applicationVariants.all {
        outputs.all {
            if (this is com.android.build.gradle.internal.api.ApkVariantOutputImpl) {
                val flavorName = productFlavors.firstOrNull()?.name ?: "noFlavor"
                val versionName = versionName ?: "1.0.0"
                val buildType = buildType?.name ?: "unknowType"
                val date = SimpleDateFormat("yyyyMMdd_HHmmss").format(Date())
                val newName = "${flavorName}_v${versionName}_${buildType}_$date.apk"
                outputFileName = newName
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    viewBinding.enable = true

    kotlinOptions {
        jvmTarget = JavaVersion.VERSION_11.toString()
    }

    kapt {
        correctErrorTypes = true
    }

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
    implementation(projects.core.coreModel)

    implementation(projects.features.main)
    implementation(projects.features.login)
    implementation(projects.features.gameDetail)
    implementation(projects.features.control)

    implementation(libs.core.ktx)
    implementation(libs.appcompat)

    // di
    implementation(libs.hilt)
    kapt(libs.hilt.compiler)

    implementation(libs.arouter.api)
    kapt(libs.arouter.compiler)

    implementation(libs.multidex)

    implementation("com.tencent.vasdolly:helper:3.0.6")

    // 穿山甲广告位
    implementation(projects.localAAR.pangleAds)

    implementation("com.tencent.mm.opensdk:wechat-sdk-android:6.8.26")
    implementation(libs.okhttp)
    implementation(libs.moshi)

    implementation("com.alibaba:fastjson:1.2.0")
    implementation("com.google.protobuf:protobuf-java:3.5.1")
    implementation("io.socket:socket.io-client:1.0.0") {
        exclude(group = "org.json", module = "json")
        exclude(group = "com.hihonor.mcs", module = "ads-identifier")
    }

    // 安通需要
    implementation("com.android.volley:volley:1.2.1")
}