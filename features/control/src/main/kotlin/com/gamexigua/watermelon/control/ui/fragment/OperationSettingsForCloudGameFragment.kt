package com.gamexigua.watermelon.control.ui.fragment

import android.os.Bundle
import android.view.View
import android.widget.SeekBar
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import com.gamexigua.watermelon.control.R
import com.gamexigua.watermelon.control.adapter.EquipmentOperationModeForCloudGameAdapter
import com.gamexigua.watermelon.control.adapter.GameOperationModeForCloudGameAdapter
import com.gamexigua.watermelon.control.data.event.GameSettingEvent
import com.gamexigua.watermelon.control.data.event.KeyTransparencyEvent
import com.gamexigua.watermelon.control.data.event.MouseSensitivityEvent
import com.gamexigua.watermelon.control.data.event.MouseTypeEvent
import com.gamexigua.watermelon.control.databinding.FragmentOperationSettingsForCloudGameBinding
import com.gamexigua.watermelon.control.utils.GridSpacingItemDecoration
import com.gamexigua.watermelon.control.utils.KeybordControlUtils
import com.gamexigua.watermelon.control.viewmodel.KaoPuYunActivityViewModel
import com.gamexigua.watermelon.control.viewmodel.OperationSettingsViewModel
import com.gamexigua.watermelon.core.base.ui.fragment.BaseBindingFragment
import com.gamexigua.watermelon.core.base.utils.AnTongSdk
import com.gamexigua.watermelon.core.common.manage.KeyTransparencyManage
import com.gamexigua.watermelon.core.common.manage.MouseSensitivityManage
import com.hjq.toast.Toaster
import com.tencent.mmkv.MMKV
import dagger.hilt.android.AndroidEntryPoint
import me.jessyan.autosize.internal.CustomAdapt
import me.jessyan.autosize.utils.AutoSizeUtils
import org.greenrobot.eventbus.EventBus

@AndroidEntryPoint
class OperationSettingsForCloudGameFragment :
    BaseBindingFragment<FragmentOperationSettingsForCloudGameBinding>(), CustomAdapt {

    private val viewModel by viewModels<OperationSettingsViewModel>()
    private val kaoPuActivityViewModel: KaoPuYunActivityViewModel by activityViewModels()
    private val HIDE_KB = "HIDE_KB"
    private val gameID = AnTongSdk.gameBean!!.gameID

    companion object {
        fun newInstance(): OperationSettingsForCloudGameFragment {
            return OperationSettingsForCloudGameFragment()
        }
    }

    override fun initView(view: View, savedInstanceState: Bundle?) {
        initGameOperationMode()
        initEquipmentOperation()
        initKeyTransparency()
        initMouseSensitivity()
//        binding.hideKeyboardSwitch.isChecked = !KeybordControlUtils.isKeyboardOpen(gameID)
        binding.hideKeyboardSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                // 隐藏按键
//                KeybordControlUtils.setKeyboardOpen(gameID, false)
                kaoPuActivityViewModel.setGameSettingEvent(GameSettingEvent.EVENT_HIDE_GAME_PAD)
                // 关闭上面的键盘按键选择
                val adapter: GameOperationModeForCloudGameAdapter =
                    binding.gameOperationModeList.adapter as GameOperationModeForCloudGameAdapter
                adapter.select(-1)
                kaoPuActivityViewModel.keyKind = -1
            } else {
                // 显示按键
//                KeybordControlUtils.setKeyboardOpen(gameID, true)
                kaoPuActivityViewModel.setGameSettingEvent(GameSettingEvent.EVENT_SHOW_GAME_PAD)
            }
        }
    }

    private fun initGameOperationMode() {
        val keyKind = kaoPuActivityViewModel.keyKind
        val list = viewModel.getGameOperationModeList()
        val adapter = GameOperationModeForCloudGameAdapter(keyKind)
        adapter.setOnItemClickListener { _, _, position ->
            if (position == 0) {
                KeybordControlUtils.setKeyboardOpen(gameID, true)
            } else if (position == 1) {
                KeybordControlUtils.setKeyboardOpen(gameID, false)
            }
            if (position == 2) {
                // 点击的是自定义键盘, 先判断是否有自定义键盘
                if (kaoPuActivityViewModel.customGamePadExists()) {
                    kaoPuActivityViewModel.setCustomGamepad()
                    adapter.select(position)
                } else {
                    Toaster.show("当前游戏还没有配置自定义键盘,请先点击设置按钮为当前游戏去配置")
                }

                return@setOnItemClickListener
            }
            adapter.select(position)
            // 鼠标或者键盘
//            kaoPuActivityViewModel.setKeyboard(position)
            kaoPuActivityViewModel.setKeyBoardAndType(position)

            if (binding.hideKeyboardSwitch.isChecked) {
                binding.hideKeyboardSwitch.isChecked = false
            }
        }

        adapter.addOnItemChildClickListener(R.id.equipment_operation_mode_setting) { _, _, position ->
            kaoPuActivityViewModel.setGameSettingEvent(GameSettingEvent.EVENT_KEYBOARD_EDIT)
            (parentFragment as? OperationSettingsFragment)?.dismiss()
        }

        binding.gameOperationModeList.addItemDecoration(
            GridSpacingItemDecoration(
                list.size,
                AutoSizeUtils.dp2px(context, 11f),
                false
            )
        )
        binding.gameOperationModeList.setHasFixedSize(true)
        binding.gameOperationModeList.adapter = adapter
        adapter.submitList(list)
    }

    private fun initEquipmentOperation() {
        val list = viewModel.getEquipmentOperationList()

        val mouseType = kaoPuActivityViewModel.mouseType
        val adapter = EquipmentOperationModeForCloudGameAdapter(mouseType)

        adapter.setOnItemClickListener { _, _, position ->
            adapter.setSelect(position)

            if (position == 0) {
                // 触屏
                val mouseTypeEvent = MouseTypeEvent(MouseTypeEvent.Event.TOUCH_CLICK)
                EventBus.getDefault().post(mouseTypeEvent)
            } else if (position == 1) {
                // 触屏
                val mouseTypeEvent = MouseTypeEvent(MouseTypeEvent.Event.MOUSE_CLICK)
                EventBus.getDefault().post(mouseTypeEvent)
            } else if (position == 2) {
                // 触屏
                val mouseTypeEvent = MouseTypeEvent(MouseTypeEvent.Event.TOUCH_MODE_SCREEN_SLIDE)
                EventBus.getDefault().post(mouseTypeEvent)
            }
            kaoPuActivityViewModel.mouseType = position
        }

        binding.equipmentOperationModeList.addItemDecoration(
            GridSpacingItemDecoration(
                list.size,
                AutoSizeUtils.dp2px(context, 11f),
                false
            )
        )
        binding.equipmentOperationModeList.setHasFixedSize(true)
        binding.equipmentOperationModeList.adapter = adapter
        adapter.submitList(list)
    }

    private fun initKeyTransparency() {
        // 从 MMKV 中读取之前设置的

        val transparencyCache = KeyTransparencyManage.getKeyTransparency()
        binding.keyTransparencyAdjust.progress = transparencyCache
        binding.transparencyPercentage.text = "${transparencyCache}%"

        binding.keyTransparencyAdjust.setOnSeekBarChangeListener(object :
            SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                binding.transparencyPercentage.text = "${progress}%"
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                if (seekBar != null) {
                    val transparency = seekBar.progress
                    EventBus.getDefault().post(KeyTransparencyEvent(transparency))
                    KeyTransparencyManage.saveKeyTransparency(transparency)
                }
            }
        })
    }

    private fun initMouseSensitivity() {
        // 获取鼠标偏移量
        val mouseSensitivityGear = MouseSensitivityManage.getMouseSensitivityGear()

        binding.mouseSensitivityAdjust.max = 60
        binding.mouseSensitivityAdjust.progress = mouseSensitivityGear
        binding.mouseSensitivityPercentage.text = "${mouseSensitivityGear / 10.0f}"

        binding.mouseSensitivityAdjust.setOnSeekBarChangeListener(object :
            SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val sensitivity = progress / 10.0f
                binding.mouseSensitivityPercentage.text = "$sensitivity"
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                val sensitivityGear =
                    seekBar?.progress ?: MouseSensitivityManage.DEFAULT_SENSITIVE_GEAR
                MouseSensitivityManage.saveMouseSensitivityGear(sensitivityGear)
                val mouseSensitivityEvent = MouseSensitivityEvent()
                val sensitivity = sensitivityGear / 10.0f
                mouseSensitivityEvent.newMouseSensitivity = sensitivity
                EventBus.getDefault().post(mouseSensitivityEvent)
            }
        })
    }

    override fun isBaseOnWidth(): Boolean {
        return false
    }

    override fun getSizeInDp(): Float {
        return 667.0f
    }
}