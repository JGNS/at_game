package com.gamexigua.watermelon.control

import android.content.Context
import android.content.res.Resources
import android.os.Bundle
import android.os.Looper
import androidx.activity.viewModels
import androidx.fragment.app.commit
import androidx.lifecycle.lifecycleScope
import com.alibaba.android.arouter.facade.annotation.Route
import com.blankj.utilcode.util.ScreenUtils
import com.gamexigua.watermelon.control.data.event.GameSettingEvent
import com.gamexigua.watermelon.control.databinding.ActivityHaimayunBinding
import com.gamexigua.watermelon.control.ui.fragment.OffMachineSettlementFragment
import com.gamexigua.watermelon.control.ui.fragment.OperationSettingsFragment
import com.gamexigua.watermelon.control.ui.fragment.hmcp.HmcpFragment
import com.gamexigua.watermelon.control.utils.MobileirdcFloatViewUtils
import com.gamexigua.watermelon.control.viewmodel.KaoPuYunActivityViewModel
import com.gamexigua.watermelon.core.base.ui.activity.BaseControlActivity
import com.gamexigua.watermelon.core.base.utils.HmcpSdk
import com.gamexigua.watermelon.core.common.constant.ACTIVITY_URL_CONTROL_HAIMAYUN
import com.gamexigua.watermelon.core.common.constant.MobileirdcAppCode
import com.gamexigua.watermelon.core.model.Game
import com.orhanobut.logger.Logger
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import me.jessyan.autosize.AutoSizeCompat

@AndroidEntryPoint
@Route(path = ACTIVITY_URL_CONTROL_HAIMAYUN)
class HaimaActivity : BaseControlActivity<ActivityHaimayunBinding>() {

    private lateinit var hmcpFragment: HmcpFragment
    private val kaoPuActivityViewModel: KaoPuYunActivityViewModel by viewModels()
    private var mobileirdcFloatViewUtils: MobileirdcFloatViewUtils? = null

    override fun initView(savedInstanceState: Bundle?) {
        super.initView(savedInstanceState)
        hmcpFragment = HmcpFragment.newInstance()
        supportFragmentManager.commit {
            setReorderingAllowed(true)
            add(R.id.fragment_container_view, hmcpFragment)
        }

        kaoPuActivityViewModel.getCurrentGameInfo()
//        kaoPuActivityViewModel.addOftenGame()

        initFloatView()

        kaoPuActivityViewModel.gameLiveData.observe(this) { game ->
            setDefaultKeyboard(game)
        }
    }

    private fun setDefaultKeyboard(currentCloudGame: Game) {
        val keyBoardId = currentCloudGame.keyBoardId ?: 0
        val handleId = currentCloudGame.handleId ?: 0

        val keyKind = currentCloudGame.keyKind

        if (keyKind == 0) {
            kaoPuActivityViewModel.getCurrentCloudGameKeyboard(keyBoardId, keyKind)
        } else if (keyKind == 1) {
            kaoPuActivityViewModel.getCurrentCloudGameKeyboard(handleId, keyKind)
        }
    }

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
                            lifecycleScope.launch {
                                kaoPuActivityViewModel.logoutDevice(onError = { errorCode ->
                                    Logger.i("logoutDevice errorCode: $errorCode")
                                    runBlocking {
                                        setResult(MobileirdcAppCode.RESULT_ON_GET_OFF)
                                        finish()
                                    }
                                }).collectLatest { value ->
                                    Logger.i("logoutDevice code: ${value.code}")
                                }
                            }
                        }
                    })
                    fragment.show(supportFragmentManager, OffMachineSettlementFragment.TAG)
                }

                override fun setting() {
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

    override fun setRemoteInfo(fps: String, rtt: String, bytesReceivedOnLine: Long) {
        lifecycleScope.launch(Dispatchers.Main) {
            mobileirdcFloatViewUtils?.setFpsText(kotlin.runCatching {
                fps.toInt()
            }.getOrElse {
                0
            }, bytesReceivedOnLine * 1000)
            mobileirdcFloatViewUtils?.setCurrentNetworkDelayMs(
                kotlin.runCatching {
                    rtt.toInt()
                }.getOrElse { 0 }
            )
        }
    }

    override fun onFirstFrameRenderedSuccess() {
        mobileirdcFloatViewUtils?.setItemKeyboardVisible(true)
        mobileirdcFloatViewUtils?.setItemRepairVisible(true)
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

    override fun sendDevicesInputEvent(inputEvent: String, inputValue: String) {
        hmcpFragment.sendDevicesInputEvent(inputEvent, inputValue)
    }

    override fun onStart() {
        HmcpSdk.hmcpVideoVIew?.onStart()
        super.onStart()
    }

    override fun onRestart() {
        HmcpSdk.hmcpVideoVIew?.onRestart(1000)
        super.onRestart()
    }

    override fun onResume() {
        HmcpSdk.hmcpVideoVIew?.onResume()
        super.onResume()
    }

    override fun onPause() {
        HmcpSdk.hmcpVideoVIew?.onPause()
        super.onPause()
    }

    override fun onStop() {
        HmcpSdk.hmcpVideoVIew?.onStop()
        super.onStop()
    }
}