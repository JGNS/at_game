package com.gamexigua.watermelon.control.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.blankj.utilcode.util.PathUtils
import com.gamexigua.watermelon.control.data.bean.EquipmentOperationModeBean
import com.gamexigua.watermelon.control.data.bean.GameOperationModeBean
import com.gamexigua.watermelon.control.utils.KeybordControlUtils
import com.gamexigua.watermelon.core.base.utils.AnTongSdk
import com.gamexigua.watermelon.core.data.repository.control.KaoPuYunRepository
import com.gamexigua.watermelon.core.data.repository.control.RemoteRepository
import com.orhanobut.logger.Logger
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.File
import java.lang.StringBuilder
import javax.inject.Inject
import com.gamexigua.watermelon.core.res.R as ResR

@HiltViewModel
class OperationSettingsViewModel @Inject constructor(
    private val remoteRepository: RemoteRepository,
    private val kaopuyunRepository: KaoPuYunRepository,
) : ViewModel() {

    fun getGameOperationModeList(): MutableList<GameOperationModeBean> {
        val list = mutableListOf<GameOperationModeBean>()
        list.add(
            GameOperationModeBean(
                ResR.drawable.selector_official_keyboard_icon,
                "键鼠模式",
                KeybordControlUtils.isKeyboardOpen(AnTongSdk.gameBean!!.gameID)
            )
        )
        list.add(
            GameOperationModeBean(
                ResR.drawable.selector_official_handle_icon,
                "手柄模式",
                !KeybordControlUtils.isKeyboardOpen(AnTongSdk.gameBean!!.gameID)
            )
        )
//        list.add(
//            GameOperationModeBean(
//                ResR.drawable.selector_official_handle_icon,
//                "自定义",
//                true
//            )
//        )
        return list
    }

    fun getEquipmentOperationList(): MutableList<EquipmentOperationModeBean> {
        val list = mutableListOf<EquipmentOperationModeBean>()
        list.add(
            EquipmentOperationModeBean(
                ResR.drawable.selector_touch_screen_click_icon,
                "触屏点击"
            )
        )

        list.add(
            EquipmentOperationModeBean(
                ResR.drawable.selector_mouse_click_icon,
                "鼠标点击"
            )
        )


        list.add(
            EquipmentOperationModeBean(
                ResR.drawable.selector_touch_attack,
                "触屏不攻击"
            )
        )

        return list
    }

    fun getUserDetail() = remoteRepository.getUserDetail()
    fun getUserInfo(token: String, onError: (String?) -> Unit) =
        remoteRepository.getUserInfo(token, onError)

    fun getServeTimestamp(): Flow<String> {
        return remoteRepository.getTimestamp()
    }

    /**
     * 获取用户实际扣费的时长，单位：秒
     */
    fun getUserChargebackTime(): Flow<JSONObject> {
        return remoteRepository.getUserChargebackTime()
    }

    /**
     * 获取自定义键盘路径
     */
    fun getCustomKeyboardPath(): String {
        return kaopuyunRepository.getCustomKeyboardPath()
    }
}