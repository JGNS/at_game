package com.gamexigua.watermelon.control.ui.fragment

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import com.gamexigua.watermelon.control.adapter.ResolutionSettingAdapter
import com.gamexigua.watermelon.control.adapter.ScreenSettingAdapter
import com.gamexigua.watermelon.control.adapter.ScreenSettingForVipAdapter
import com.gamexigua.watermelon.control.data.event.ScreenSettingEvent
import com.gamexigua.watermelon.control.databinding.FragmentScreenSettingsBinding
import com.gamexigua.watermelon.control.viewmodel.ScreenSettingsFragmentViewModel
import com.gamexigua.watermelon.core.base.ui.fragment.BaseBindingFragment
import com.gamexigua.watermelon.core.common.constant.RemoteConfig
import com.gamexigua.watermelon.core.common.manage.ScreenSettingManage
import com.orhanobut.logger.Logger
import me.jessyan.autosize.internal.CustomAdapt
import org.greenrobot.eventbus.EventBus

class ScreenSettingsFragment : BaseBindingFragment<FragmentScreenSettingsBinding>(), CustomAdapt {

    private val viewModel by viewModels<ScreenSettingsFragmentViewModel>()

    companion object {
        fun newInstance(): ScreenSettingsFragment {
            return ScreenSettingsFragment()
        }
    }

    override fun initView(view: View, savedInstanceState: Bundle?) {
        initClarity()
//        initFpsMode()
//        initResolution()
//        initPictureSize()
    }

    /**
     * 清晰度设置
     * 靠谱云不支持清晰度修改,所以需要屏蔽
     */
    private fun initClarity() {
        // 判断是否是靠谱云的机器,如果是靠谱云的机器,则断开,并且隐藏title
        val isKpy = true
        if (isKpy) {
            val definitionModeList = viewModel.getDefinitionModeList()
            val screenSettingForVipAdapter = ScreenSettingForVipAdapter()
            screenSettingForVipAdapter.setOnItemClickListener { _, _, position ->
                ScreenSettingManage.saveClarity(definitionModeList[position].type)
                val eventClarity = ScreenSettingEvent.Event.CLARITY
                val item = screenSettingForVipAdapter.getItem(position)
                val event = ScreenSettingEvent(
                    eventClarity, item?.type ?: RemoteConfig.PICTURE_QUALITY_SD
                )
                EventBus.getDefault().post(event)
                screenSettingForVipAdapter.setItemSelect(position)
            }
            binding.definitionModeList.adapter = screenSettingForVipAdapter
            screenSettingForVipAdapter.submitList(definitionModeList)

            // 获取缓存中的fps
            val clarity = ScreenSettingManage.getClarity()
            val index = definitionModeList.indexOfFirst { it.type == clarity }
            screenSettingForVipAdapter.setItemSelect(index)
        } else {
            binding.definitionTitleArea.visibility = View.GONE
            binding.definitionModeList.visibility = View.GONE
        }
    }

    private fun initFpsMode() {
        val fpsModeList = viewModel.getFpsModeList()
        val fpsModeAdapter = ScreenSettingForVipAdapter()
        fpsModeAdapter.setOnItemClickListener { _, _, position ->
            val eventFps = ScreenSettingEvent.Event.FPS
            if (position == 0) {
                val event = ScreenSettingEvent(eventFps, RemoteConfig.FPS_30)
                EventBus.getDefault().post(event)
                ScreenSettingManage.saveFps(RemoteConfig.FPS_30)
            } else if (position == 1) {
                val event = ScreenSettingEvent(eventFps, RemoteConfig.FPS_60)
                EventBus.getDefault().post(event)
                ScreenSettingManage.saveFps(RemoteConfig.FPS_60)
            }
            fpsModeAdapter.setItemSelect(position)
        }

        // 获取缓存中的fps
        val fps = ScreenSettingManage.getFps()
        val index = fpsModeList.indexOfFirst { it.type == fps }
        fpsModeAdapter.setItemSelect(index)

        binding.fpsModeList.adapter = fpsModeAdapter
        fpsModeAdapter.submitList(fpsModeList)
    }

    // 清晰度
    private fun initResolution() {
        val resolutionList = viewModel.getResolutionList()
        val resolutionAdapter = ResolutionSettingAdapter()
        resolutionAdapter.setOnItemClickListener { _, _, position ->
            val eventResolution = ScreenSettingEvent.Event.RESOLUTION
            if (position == 0) {
                val event = ScreenSettingEvent(eventResolution, RemoteConfig.RESOLUTION_1920)
                EventBus.getDefault().post(event)
                ScreenSettingManage.saveResolution(RemoteConfig.RESOLUTION_1920)
            } else if (position == 1) {
                val event = ScreenSettingEvent(eventResolution, RemoteConfig.RESOLUTION_1280)
                EventBus.getDefault().post(event)
                ScreenSettingManage.saveResolution(RemoteConfig.RESOLUTION_1280)
            }

            resolutionAdapter.setItemSelect(position)
        }

        // 获取缓存中的清晰度
        val resolution = ScreenSettingManage.getResolution()
        val index = resolutionList.indexOfFirst { it.type == resolution }
        resolutionAdapter.selPosition = index

        binding.resolutionList.adapter = resolutionAdapter
        resolutionAdapter.submitList(resolutionList)

    }

    // 画面尺寸
    private fun initPictureSize() {
        val pictureSizeList = viewModel.getPictureSizeList()
        val screenSettingAdapter = ScreenSettingAdapter()
        screenSettingAdapter.setOnItemClickListener { _, _, position ->
            val eventPictureSize = ScreenSettingEvent.Event.PICTURE_SIZE
            if (position == 0) {
                val event = ScreenSettingEvent(eventPictureSize, RemoteConfig.PICTURE_ADAPTATION)
                EventBus.getDefault().post(event)
                ScreenSettingManage.savePictureSize(RemoteConfig.PICTURE_ADAPTATION)
            } else if (position == 1) {
                val event = ScreenSettingEvent(eventPictureSize, RemoteConfig.PICTURE_STRETCH)
                EventBus.getDefault().post(event)
                ScreenSettingManage.savePictureSize(RemoteConfig.PICTURE_STRETCH)
            }
            screenSettingAdapter.setItemSelect(position)
        }

        // 获取缓存中的画面尺寸
        val pictureSize = ScreenSettingManage.getPictureSize()
        val index = pictureSizeList.indexOfFirst {
            it.type == pictureSize
        }
        screenSettingAdapter.setItemSelect(index)

        binding.pictureSizeList.adapter = screenSettingAdapter
        screenSettingAdapter.submitList(pictureSizeList)
    }

    override fun isBaseOnWidth(): Boolean {
        return false
    }

    override fun getSizeInDp(): Float {
        return 667.0f
    }
}