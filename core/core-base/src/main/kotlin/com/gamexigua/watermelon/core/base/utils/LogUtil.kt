package com.gamexigua.watermelon.core.base.utils

import com.blankj.utilcode.util.PathUtils
import com.gamexigua.watermelon.core.base.BuildConfig
import com.orhanobut.logger.AndroidLogAdapter
import com.orhanobut.logger.Logger
import com.orhanobut.logger.PrettyFormatStrategy
import java.io.File

object LogUtil {
    fun init() {
        val strategy = PrettyFormatStrategy.newBuilder()
            .showThreadInfo(false)
            .methodCount(0)
            .methodOffset(0)
            .tag("xigua")
            .build()

        Logger.addLogAdapter(object : AndroidLogAdapter(strategy) {
            override fun isLoggable(priority: Int, tag: String?): Boolean {
                return true
            }
        })

        // 将日志存储到本地文件夹中
        val externalAppFilesPath = PathUtils.getExternalAppFilesPath() + File.separator + "log"
        val diskLogAdapter = DiskLogAdapter(File(externalAppFilesPath))
        Logger.addLogAdapter(diskLogAdapter)
    }
}