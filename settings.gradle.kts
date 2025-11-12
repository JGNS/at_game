enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    repositories {
        maven(url = "https://jitpack.io")
        maven(url = "https://artifact.bytedance.com/repository/Volcengine/")
        maven(url = "https://developer.hihonor.com/repo")
        maven(url = "https://developer.huawei.com/repo/")
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version ("0.4.0")
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        maven(url = "https://jitpack.io")
        maven(url = "https://artifact.bytedance.com/repository/Volcengine/")
        maven(url = "https://developer.hihonor.com/repo")
        maven(url = "https://developer.huawei.com/repo/")
        google()
        mavenCentral()
    }
}

rootProject.name = "XIGUA_GAME"
include(":app")
include(":core:core-network")
include(":core:core-database")
include(":core:core-data")
include(":core:core-model")
include(":core:core-base")
include(":core:core-res")
include(":core:core-common")

include(":features:main")
include(":features:login")
include(":features:game_detail")

include(":LocalAAR:NetConnectClient")
//include(":LocalAAR:KaoPuCloudGame")
include(":LocalAAR:KuaiShouPackage")
include(":LocalAAR:PangleAds")
include(":LocalAAR:ShanYan")
include(":LocalAAR:QQLogin")
include(":LocalAAR:HaimaCloudGame")
include(":LocalAAR:AnTongSDK")

include(":features:control")
include(":keyboard")
include(":core:core-channel")
