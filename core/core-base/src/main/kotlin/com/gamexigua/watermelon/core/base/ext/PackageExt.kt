package com.gamexigua.watermelon.core.base.ext

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build

@Suppress("DEPRECATION")
fun Context.getPackageInfo(): PackageInfo {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        packageManager.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
    } else {
        packageManager.getPackageInfo(packageName, 0)
    }
}

@Suppress("DEPRECATION")
fun PackageInfo.getVersionCode(): Long {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        longVersionCode
    } else {
        versionCode.toLong()
    }
}

fun Activity.isTopActivity(): Boolean {
    val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val taskInfoList = am.getRunningTasks(1)
    if (!taskInfoList.isNullOrEmpty()) {
        val topActivity = taskInfoList[0].topActivity
        if (topActivity != null && topActivity.className == this.javaClass.name) {
            return true
        }
    }

    return false
}