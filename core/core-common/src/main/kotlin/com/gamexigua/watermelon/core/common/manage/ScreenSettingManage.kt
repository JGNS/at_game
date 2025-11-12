package com.gamexigua.watermelon.core.common.manage

import com.gamexigua.watermelon.core.common.constant.RemoteConfig
import com.tencent.mmkv.MMKV

object ScreenSettingManage {

    private const val SCREEN_CLARITY = "screen_clarity"
    private const val SCREEN_FPS = "screen_fps"
    private const val SCREEN_RESOLUTION = "screen_resolution"
    private const val SCREEN_PICTURE_SIZE = "screen_picture_size"

    /**
     * 保存清晰度
     */
    fun saveClarity(pictureQualityValue: Int) {
        val mmkv = MMKV.defaultMMKV()
        mmkv.encode(SCREEN_CLARITY, pictureQualityValue)
    }

    /**
     * 获取清晰度
     */
    fun getClarity(): Int {
        val mmkv = MMKV.defaultMMKV()
        return mmkv.decodeInt(SCREEN_CLARITY, RemoteConfig.PICTURE_QUALITY_AUTO)
    }


    /**
     * 保存fps
     */
    fun saveFps(fps: Int) {
        val mmkv = MMKV.defaultMMKV()
        mmkv.encode(SCREEN_FPS, fps)
    }

    fun getFps(): Int {
        val mmkv = MMKV.defaultMMKV()
        return mmkv.decodeInt(SCREEN_FPS, RemoteConfig.FPS_30)
    }

    /**
     * 保存分辨率
     */
    fun saveResolution(resolution: Int) {
        val mmkv = MMKV.defaultMMKV()
        mmkv.encode(SCREEN_RESOLUTION, resolution)
    }

    fun getResolution(): Int {
        val mmkv = MMKV.defaultMMKV()
        return mmkv.decodeInt(SCREEN_RESOLUTION, RemoteConfig.RESOLUTION_1920)
    }

    /**
     * 画面尺寸
     */
    fun savePictureSize(resolution: Int) {
        val mmkv = MMKV.defaultMMKV()
        mmkv.encode(SCREEN_PICTURE_SIZE, resolution)
    }

    fun getPictureSize(): Int {
        val mmkv = MMKV.defaultMMKV()
        return mmkv.decodeInt(SCREEN_PICTURE_SIZE, RemoteConfig.PICTURE_ADAPTATION)
    }
}