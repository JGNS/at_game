package com.gamexigua.watermelon.core.common.constant

import com.gamexigua.watermelon.core.common.dispatch.PlatformType

object RemoteConfig {

    /**
     * 标清
     */
    const val PICTURE_QUALITY_SD = 500

    fun getPictureQualitySdValue(fps: Int): Int {
        if (fps == 30) {
            return 1500
        }
        return 2000
    }

    /**
     * 高清
     */
    const val PICTURE_QUALITY_HD = 1500

    fun getPictureQualityHdValue(fps: Int): Int {
        if (fps == 30) {
            return 2000
        }
        return 3000
    }

    /**
     * 超清
     */
    const val PICTURE_QUALITY_CD = 3000

    fun getPictureQualityCdValue(fps: Int): Int {
        if (fps == 30) {
            return 3000
        }
        return 5000
    }

    /**
     * 蓝光
     */
    const val PICTURE_QUALITY_BR = 8000

    fun getPictureQualityBRValue(fps: Int, platformType: PlatformType = PlatformType.UN_KNOW): Int {
        if (fps == 30 || platformType == PlatformType.EASY_PLAYER_CLOUD_GAME) {
            return 5000
        }
        return 8000
    }

    /**
     * 自动调整码率
     */
    const val PICTURE_QUALITY_AUTO = 10000

    fun getPictureQualityAutoValue(fps: Int, platformType: PlatformType = PlatformType.UN_KNOW): Int {
        /**
         * 2022/10/11 针对易点玩码率设置 自动码率最高只能5M。
         * 1、自动码率最高只能5M。
         * 2、标清、高清、超清、蓝光码率最大只能设置5M。
         */

        if (fps == 30 || platformType == PlatformType.EASY_PLAYER_CLOUD_GAME) {
            return 5000
        }

        return 8000
    }

    const val FPS_30 = 30
    const val FPS_60 = 60

    const val RESOLUTION_1920 = 1920_1080
    const val RESOLUTION_1280 = 1280_720

    // 画面适应
    const val PICTURE_ADAPTATION = 0x801

    // 画面拉伸
    const val PICTURE_STRETCH = 0x802
}