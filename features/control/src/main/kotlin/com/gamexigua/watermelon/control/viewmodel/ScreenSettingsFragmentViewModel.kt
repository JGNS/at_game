package com.gamexigua.watermelon.control.viewmodel

import androidx.lifecycle.ViewModel
import com.gamexigua.watermelon.control.data.bean.ResolutionBean
import com.gamexigua.watermelon.control.data.bean.ScreenSettingBean
import com.gamexigua.watermelon.control.data.bean.ScreenSettingForVipBean
import com.gamexigua.watermelon.core.common.constant.RemoteConfig

class ScreenSettingsFragmentViewModel : ViewModel() {

    fun getDefinitionModeList(): MutableList<ScreenSettingForVipBean> {

        val definitionModeList = mutableListOf<ScreenSettingForVipBean>()
//        definitionModeList.add(ScreenSettingForVipBean("自动", RemoteConfig.PICTURE_QUALITY_AUTO, 1))
        definitionModeList.add(ScreenSettingForVipBean("标清", RemoteConfig.PICTURE_QUALITY_SD, 1))
        definitionModeList.add(ScreenSettingForVipBean("高清", RemoteConfig.PICTURE_QUALITY_HD, 1))
        definitionModeList.add(ScreenSettingForVipBean("超清", RemoteConfig.PICTURE_QUALITY_CD, 1))
        definitionModeList.add(ScreenSettingForVipBean("蓝光", RemoteConfig.PICTURE_QUALITY_BR, 1))

        return definitionModeList
    }

    fun getFpsModeList(): MutableList<ScreenSettingForVipBean> {
        val fpsModeList = mutableListOf<ScreenSettingForVipBean>()
        fpsModeList.add(ScreenSettingForVipBean("30", RemoteConfig.FPS_30, 1))
        fpsModeList.add(ScreenSettingForVipBean("60", RemoteConfig.FPS_60, 1))
        return fpsModeList
    }

    fun getResolutionList(): MutableList<ResolutionBean> {
        val resolutionList = mutableListOf<ResolutionBean>()
        resolutionList.add(ResolutionBean("1920x1080", RemoteConfig.RESOLUTION_1920, 1920, 1080))
        resolutionList.add(ResolutionBean("1280x720", RemoteConfig.RESOLUTION_1280, 1280, 720))

        // 靠谱云没有，屏蔽 1600x900
//        val currentConnectConfig = AppDatabase.instance.currentConnectConfig1Dao().getCurrentConnectConfig()
//        val platformType = currentConnectConfig?.platformType ?: PlatformType.UN_KNOW
//        if (platformType != PlatformType.KAO_PU_PLAYER_CLOUD_GAME) {
//            mResolutionList.add(ResolutionBean("1600x900", 2, 1600, 900))
//        }

        return resolutionList
    }


    fun getPictureSizeList(): MutableList<ScreenSettingBean> {
        val pictureSizeList = mutableListOf<ScreenSettingBean>()
        pictureSizeList.add(ScreenSettingBean("适应", RemoteConfig.PICTURE_ADAPTATION))
        pictureSizeList.add(ScreenSettingBean("拉伸", RemoteConfig.PICTURE_STRETCH))
        return pictureSizeList
    }
}