package com.gamexigua.watermelon.core.base.utils

import android.app.ActivityManager
import android.content.Context
import android.os.Process

object ProcessUtils {

    fun isMainProcess(context: Context): Boolean {
        val pid = Process.myPid()
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        for (appProcess in activityManager.runningAppProcesses) {
            if (appProcess.pid == pid) {
                return context.packageName.equals(appProcess.processName)
            }
        }
        return false
    }
}