package com.gamexigua.watermelon.control

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Resources
import android.os.Bundle
import android.os.Looper
import android.view.View
import androidx.activity.viewModels
import androidx.fragment.app.commit
import androidx.lifecycle.lifecycleScope
import coil.load
import coil.size.ViewSizeResolver
import com.alibaba.android.arouter.facade.annotation.Route
import com.blankj.utilcode.util.ScreenUtils
import com.gamexigua.watermelon.channel.Channel
import com.gamexigua.watermelon.control.data.event.GameSettingEvent
import com.gamexigua.watermelon.control.databinding.ActivityKaopuyunBinding
import com.gamexigua.watermelon.control.ui.dialog.ReconnectTipsHorizontalDialog
import com.gamexigua.watermelon.control.ui.fragment.KaoPuYunFragment
import com.gamexigua.watermelon.control.ui.fragment.OffMachineSettlementFragment
import com.gamexigua.watermelon.control.ui.fragment.OperationSettingsFragment
import com.gamexigua.watermelon.control.utils.MobileirdcFloatViewUtils
import com.gamexigua.watermelon.control.viewmodel.EVENT_CHECK_USER_ONLINE
import com.gamexigua.watermelon.control.viewmodel.EVENT_GAME_START_FAILED
import com.gamexigua.watermelon.control.viewmodel.EVENT_PAY
import com.gamexigua.watermelon.control.viewmodel.EVENT_SDK_INIT_FAILED
import com.gamexigua.watermelon.control.viewmodel.EVENT_STOP_GAME_GET_OFF
import com.gamexigua.watermelon.control.viewmodel.EVENT_STOP_GAME_HANGUP_SUCCESS
import com.gamexigua.watermelon.control.viewmodel.KaoPuYunActivityViewModel
import com.gamexigua.watermelon.core.base.ui.activity.BaseControlActivity
import com.gamexigua.watermelon.core.common.constant.ACTIVITY_URL_CONTROL_KAOPUYUN
import com.gamexigua.watermelon.core.common.constant.MobileirdcAppCode
import com.gamexigua.watermelon.core.common.constant.WebFrom
import com.gamexigua.watermelon.core.common.constant.toMemberPrivilegePage
import com.lxj.xpopup.core.BasePopupView
import com.orhanobut.logger.Logger
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import me.jessyan.autosize.AutoSizeCompat
import org.json.JSONObject

@AndroidEntryPoint
@Route(path = ACTIVITY_URL_CONTROL_KAOPUYUN)
class KaoPuYunActivity : BaseControlActivity<ActivityKaopuyunBinding>() {

    private val kaoPuActivityViewModel: KaoPuYunActivityViewModel by viewModels()
    private lateinit var kaoPuYunFragment: KaoPuYunFragment
    private var mobileirdcFloatViewUtils: MobileirdcFloatViewUtils? = null
    private var reconnectTipsHorizontalDialog: BasePopupView? = null

    override fun initView(savedInstanceState: Bundle?) {
        super.initView(savedInstanceState)
        kaoPuYunFragment = KaoPuYunFragment.newInstance()
        supportFragmentManager.commit {
            setReorderingAllowed(true)
            add(R.id.fragment_container_view, kaoPuYunFragment)
        }

        // 获取当前游戏的信息
        kaoPuActivityViewModel.getCurrentGameInfo()
//        kaoPuActivityViewModel.addOftenGame()

        kaoPuActivityViewModel.gameLiveData.observe(this) { game ->
            binding.imageViewGameBg.load(game.logoDetail) {
                size(ViewSizeResolver(binding.imageViewGameBg))
                error(R.drawable.webrtc_loading)
            }
        }

        kaoPuActivityViewModel.stopGameStateLiveData.observe(this) { stopGameState ->
            stopGame(stopGameState)
        }

        initFloatView()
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
                    rtt.toInt()
                }.getOrElse { 0 }
            )
        }
    }

    override fun showTooLongNotControlDialog() {
//        TooLongNotControlLandscapeDialog.show(this, timeout = {
//            kaoPuActivityViewModel.setStopGameEvent(EVENT_STOP_GAME_GET_OFF)
//            WhaleCloud.getInstance().stopGame("下机结算")
//        }, userClick = {
//            // 重新开始计时
//            resetInactivityTimer()
//        })
    }

    override fun onFirstFrameRenderedSuccess() {
        isFirstFrameRenderedSuccess = true
        binding.imageViewGameBg.visibility = View.GONE
        setDefaultKeyboard()
        mobileirdcFloatViewUtils?.setItemKeyboardVisible(true)
        mobileirdcFloatViewUtils?.setItemRepairVisible(true)
        resetInactivityTimer()
    }

    private fun setDefaultKeyboard() {
        val currentCloudGame = kaoPuActivityViewModel.gameLiveData.value
        currentCloudGame ?: return
        val gameId = currentCloudGame.ID
        val keyBoardId = currentCloudGame.keyBoardId ?: 0
        val handleId = currentCloudGame.handleId ?: 0

        // 0: 默认键盘 1: 手柄
        val keyKind = currentCloudGame.keyKind

        Logger.i("gameId: $gameId keyBoardId: $keyBoardId handleId: $handleId keyKind: $keyKind")

        if (keyKind == 0) {
            kaoPuActivityViewModel.getCurrentCloudGameKeyboard(keyBoardId, keyKind)
        } else if (keyKind == 1) {
            kaoPuActivityViewModel.getCurrentCloudGameKeyboard(handleId, keyKind)
        }
    }

    @SuppressLint("NewApi")
    private fun initFloatView() {
        mobileirdcFloatViewUtils =
            MobileirdcFloatViewUtils(this, binding.content, object : MobileirdcFloatViewUtils.MobileirdcFloatViewUtilsListener {
                /**
                 * 下机结算
                 */
                override fun leaveTemporarily() {
                    val fragment = OffMachineSettlementFragment.newInstance()
                    fragment.setListener(object : OffMachineSettlementFragment.DialogListener {
                        override fun getOff() {
                            kaoPuActivityViewModel.setStopGameEvent(EVENT_STOP_GAME_GET_OFF)
                            stopGame(true)
                        }
                    })
                    fragment.show(supportFragmentManager, OffMachineSettlementFragment.TAG)
                }

                override fun setting() {
                    binding.imageViewGameBg.visibility = View.GONE
                    val operationSettingsFragment = OperationSettingsFragment.newInstance()
                    operationSettingsFragment.show(supportFragmentManager, OperationSettingsFragment::class.java.simpleName)
                }

                override fun keyboard() {
                    kaoPuActivityViewModel.setGameSettingEvent(GameSettingEvent.EVENT_SHOW_INPUT_FULL_KEYBOARD)
                }

                override fun archive() {
                }

                override fun repair(context: Context) {
                    kaoPuActivityViewModel.sendRestartGame()
                }

                override fun hangUp() {

                }
            })
        mobileirdcFloatViewUtils?.init()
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
        super.onDestroy()
        mobileirdcFloatViewUtils?.release()
    }

    private fun stopGame(stopGameState: Boolean) {
        if (stopGameState) {
            when (kaoPuActivityViewModel.stopGameEventLiveData.value ?: "") {
                EVENT_STOP_GAME_HANGUP_SUCCESS -> {
                    setResult(1000)
                    finish()
                }

                EVENT_STOP_GAME_GET_OFF -> {
                    setResult(MobileirdcAppCode.RESULT_ON_GET_OFF)
                    finish()
                }

                EVENT_SDK_INIT_FAILED -> {
                    showReconnectTipsDialog("游戏加载失败，请重新连接", true)
                }

                EVENT_GAME_START_FAILED -> {
                    showReconnectTipsDialog("游戏启动失败，请尝试修复，如修复后依旧无法启动，请重新连接", true)
                }

                EVENT_CHECK_USER_ONLINE -> {
                    // finishRemoteActivity(MobileirdcAppCode.TOO_LONG_NOT_CONTROL)
                }

                EVENT_PAY -> {
                    // 断开 irdc.
                    toMemberPrivilegePage(Channel.getDefault().isFreeTimeChannel, webFrom = WebFrom.FROM_REMOTE_KAOPUYUN)
                    setResult(MobileirdcAppCode.RESULT_ON_LEAVE_TEMPORARILY)
                    finish()
                }

                else -> {
//                    showReconnectTipsHorizontalDialog(
//                            R.string.game_loading_failed,
//                            ConnectErrorCode.STARTUP_TIMEOUT
//                    )
                }
            }
        }
    }

    private fun showReconnectTipsDialog(errorTips: String, showRestart: Boolean = false) {
        reconnectTipsHorizontalDialog =
            ReconnectTipsHorizontalDialog.show(this, errorTips, showRestart, object : ReconnectTipsHorizontalDialog.DialogListener {
                override fun cancel() {
                    // 直接退出
                    setResult(MobileirdcAppCode.RESULT_ABNORMAL_EXIT)
                    finish()
                }

                override fun reconnect() {
                    // 退出重连
                    setResult(MobileirdcAppCode.RESULT_RE_TRY_FAILED)
                    finish()
                }

                override fun restartGame() {
                    // 重启游戏
                    kaoPuActivityViewModel.sendRestartGame()
                }
            })
    }

    fun dismissReconnectTipsHorizontalDialog() {
        reconnectTipsHorizontalDialog?.dismiss()
        reconnectTipsHorizontalDialog = null
    }

    override fun sendDevicesInputEvent(inputEvent: String, inputValue: String) {
        kaoPuYunFragment.sendDevicesInputEvent(inputEvent, inputValue)
    }
}