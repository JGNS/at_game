package com.gamexigua.watermelon

object Configuration {
    const val compileSdk = 33
    const val targetSdk = 33
    const val minSdk = 24

    // 修改App版本只需要修改下面的三个就行了
    const val majorVersion = 1
    const val minorVersion = 0
    const val patchVersion = 8

    const val versionName = "$majorVersion.$minorVersion.$patchVersion"

    const val versionCode = majorVersion * 10000 + minorVersion * 100 + patchVersion
}