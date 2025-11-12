package com.gamexigua.watermelon.control

import android.content.Context
import android.content.res.Resources
import android.os.Bundle
import android.os.Looper
import android.view.View
import androidx.activity.viewModels
import androidx.fragment.app.commit
import androidx.lifecycle.lifecycleScope
import com.alibaba.android.arouter.facade.annotation.Route
import com.antong.keyboard.sa.constants.AppVirtualOperateType
import com.antong.keyboard.sa.constants.GameConstants
import com.antong.keyboard.sa.model.ControllerInfo
import com.antong.keyboard.sa.utils.AssetHelper
import com.blankj.utilcode.util.ScreenUtils
import com.blankj.utilcode.util.ToastUtils
import com.gamexigua.watermelon.control.data.event.GameSettingEvent
import com.gamexigua.watermelon.control.databinding.ActivityAntongBinding
import com.gamexigua.watermelon.control.ui.fragment.OffMachineSettlementFragment
import com.gamexigua.watermelon.control.ui.fragment.OperationSettingsFragment
import com.gamexigua.watermelon.control.ui.fragment.antong.AnTongFragment
import com.gamexigua.watermelon.control.utils.KeybordControlUtils
import com.gamexigua.watermelon.control.utils.MobileirdcFloatViewUtils
import com.gamexigua.watermelon.control.viewmodel.KaoPuYunActivityViewModel
import com.gamexigua.watermelon.core.base.ui.activity.BaseControlActivity
import com.gamexigua.watermelon.core.base.utils.AnTongSdk
import com.gamexigua.watermelon.core.common.constant.ACTIVITY_URL_CONTROL_ANTONG
import com.gamexigua.watermelon.core.model.game.GameBean
import com.orhanobut.logger.Logger
//import com.gamexigua.watermelon.core.model.Game
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import me.jessyan.autosize.AutoSizeCompat
import kotlin.math.roundToInt

@AndroidEntryPoint
@Route(path = ACTIVITY_URL_CONTROL_ANTONG)
class AnTongActivity : BaseControlActivity<ActivityAntongBinding>() {

    private lateinit var anTongFragment: AnTongFragment
    private val kaoPuActivityViewModel: KaoPuYunActivityViewModel by viewModels()
    private var mobileirdcFloatViewUtils: MobileirdcFloatViewUtils? = null

    override fun initView(savedInstanceState: Bundle?) {
        super.initView(savedInstanceState)
        anTongFragment = AnTongFragment.newInstance()
        supportFragmentManager.commit {
            setReorderingAllowed(true)
            add(R.id.fragment_container_view, anTongFragment)
        }
//        kaoPuActivityViewModel.getCurrentGameInfo()
//        kaoPuActivityViewModel.addOftenGame()最近游玩的游戏

        initFloatView()

//        kaoPuActivityViewModel.gameLiveData.observe(this) { game ->
//            setDefaultKeyboard(game)
//        }
//        setDefaultKeyboard(AnTongSdk.gameBean!!)
        var showKb = KeybordControlUtils.isKeyboardOpen(AnTongSdk.gameBean!!.gameID)
        kaoPuActivityViewModel.setKeyBoardAndType(if (showKb) 0 else 1)
    }

    private fun initFloatView() {
        mobileirdcFloatViewUtils =
            MobileirdcFloatViewUtils(
                this,
                binding.content,
                object : MobileirdcFloatViewUtils.MobileirdcFloatViewUtilsListener {
                    /**
                     * 下机结算
                     */
                    override fun leaveTemporarily() {
                        val fragment = OffMachineSettlementFragment.newInstance()
                        fragment.setListener(object : OffMachineSettlementFragment.DialogListener {
                            override fun getOff() {
                                showLoading("正在下机")
                                AnTongSdk.anTongVideoView?.stopGame()
                            }
                        })
                        fragment.show(supportFragmentManager, OffMachineSettlementFragment.TAG)
                    }

                    override fun setting() {
                        val operationSettingsFragment = OperationSettingsFragment.newInstance()
                        operationSettingsFragment.show(
                            supportFragmentManager,
                            OperationSettingsFragment::class.java.simpleName
                        )
                    }

                    override fun keyboard() {
                        kaoPuActivityViewModel.setGameSettingEvent(GameSettingEvent.EVENT_SHOW_INPUT_FULL_KEYBOARD)
                    }

                    override fun archive() {
                    }

                    override fun repair(context: Context) {
                        // kaoPuActivityViewModel.sendRestartGame()
                    }

                    override fun hangUp() {

                    }
                })
        mobileirdcFloatViewUtils?.init()
    }

    override fun setRemoteInfo(fps: String, rtt: String, bytesReceivedOnLine: Long) {
        lifecycleScope.launch(Dispatchers.Main) {
            mobileirdcFloatViewUtils?.setFpsText(kotlin.runCatching {
                fps.toInt()
            }.getOrElse {
                0
            }, bytesReceivedOnLine)
            mobileirdcFloatViewUtils?.setCurrentNetworkDelayMs(
                kotlin.runCatching {
                    rtt.toFloat().roundToInt()
                }.getOrElse { 0 }
            )
        }
    }

    override fun onFirstFrameRenderedSuccess() {
        mobileirdcFloatViewUtils?.setItemKeyboardVisible(true)
        // mobileirdcFloatViewUtils?.setItemRepairVisible(true)
    }

    override fun getResources(): Resources {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            if (ScreenUtils.isLandscape()) {
                AutoSizeCompat.autoConvertDensity(super.getResources(), 667.0f, true)
            } else {
                AutoSizeCompat.autoConvertDensity(super.getResources(), 360.0f, true)
            }
        }
        return super.getResources()
    }

    override fun onDestroy() {
        dismissLoading()
        super.onDestroy()
        AnTongSdk.onDestroy()
        mobileirdcFloatViewUtils?.release()
    }
//
//    override fun onStart() {
//        AnTongSdk.anTongVideoView?.onStart()
//        super.onStart()
//    }
//
//    override fun onResume() {
//        AnTongSdk.anTongVideoView?.onResume()
//        super.onResume()
//    }
//
//    override fun onPause() {
//        AnTongSdk.anTongVideoView?.onPause()
//        super.onPause()
//    }
//
//    override fun onStop() {
//        AnTongSdk.anTongVideoView?.onStop()
//        super.onStop()
//    }
}