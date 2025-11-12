package com.gamexigua.watermelon.control.ui.fragment.antong

import android.os.Bundle
import android.os.CountDownTimer
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.Animation
import android.view.animation.TranslateAnimation
import androidx.core.content.ContextCompat
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import coil.load
import com.blankj.utilcode.util.SpanUtils
import com.gamexigua.watermelon.channel.Channel
import com.gamexigua.watermelon.control.R
import com.gamexigua.watermelon.control.data.event.GameSettingEvent
import com.gamexigua.watermelon.control.data.event.MouseSensitivityEvent
import com.gamexigua.watermelon.control.data.event.MouseTypeEvent
import com.gamexigua.watermelon.control.data.event.ScreenSettingEvent
import com.gamexigua.watermelon.control.databinding.FragmentAntongBinding
import com.gamexigua.watermelon.control.viewmodel.EVENT_PAY
import com.gamexigua.watermelon.control.viewmodel.EVENT_STOP_GAME_GET_OFF
import com.gamexigua.watermelon.control.viewmodel.KaoPuYunActivityViewModel
import com.gamexigua.watermelon.control.viewmodel.KaoPuYunFragmentViewModel
import com.gamexigua.watermelon.core.base.ui.activity.BaseControlActivity
import com.gamexigua.watermelon.core.base.ui.fragment.BaseControlFragment
import com.gamexigua.watermelon.core.base.utils.AnTongSdk
import com.gamexigua.watermelon.core.base.utils.OnFirstFrameRenderedSuccess
import com.gamexigua.watermelon.core.common.constant.MobileirdcAppCode
import com.gamexigua.watermelon.core.common.constant.RemoteConfig
import com.gamexigua.watermelon.core.common.constant.WebFrom
import com.gamexigua.watermelon.core.common.constant.toMemberPrivilegePage
import com.gamexigua.watermelon.core.common.manage.MouseSensitivityManage
import com.gamexigua.watermelon.core.model.config.UseDetailData
import com.media.atkit.Constants
import com.media.atkit.beans.VirtualOperateType
import com.media.atkit.enums.TouchMode
import com.media.atkit.listeners.AnTongPlayerListener
import com.media.atkit.utils.StatusCallbackUtil
import com.orhanobut.logger.Logger
import com.tencent.mmkv.MMKV
import dagger.hilt.android.AndroidEntryPoint
import me.jessyan.autosize.AutoSize
import me.jessyan.autosize.internal.CustomAdapt
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import org.json.JSONObject
import java.text.DecimalFormat
import java.util.Timer
import kotlin.concurrent.timer

@AndroidEntryPoint
class AnTongFragment : BaseControlFragment<FragmentAntongBinding>(), CustomAdapt,
    AnTongPlayerListener {

    private var timer: Timer? = null
    private val kaoPuActivityViewModel: KaoPuYunActivityViewModel by activityViewModels()
    private val kaoPuFragmentViewModel: KaoPuYunFragmentViewModel by viewModels()

    companion object {
        fun newInstance(): AnTongFragment {
            return AnTongFragment()
        }
    }

    override fun initView(view: View, savedInstanceState: Bundle?) {
        EventBus.getDefault().register(this)

        // 隐藏余额不足锁屏
        binding.viewRemainingGameDurationArea.remainingGameDurationArea.visibility = View.GONE
        binding.mobileirdcInsufficientBalanceLockView.insufficientBalanceLockView.visibility =
            View.GONE

        initAnTongView()
        startTimeTask()
//        AnTongSdk.anTongVideoView?.setVirtualDeviceType(VirtualOperateType.VIRTUAL_STICK_XBOX)
        kaoPuActivityViewModel.currentSelectKeyboard.observe(viewLifecycleOwner) { keyboard ->
//            Logger.e("键盘测试 AnTongFragment检测到键盘变化：$keyboard")
            if (keyboard == "xbox") {
                AnTongSdk.anTongVideoView?.setVirtualDeviceType(VirtualOperateType.VIRTUAL_STICK_XBOX)
            } else {
                AnTongSdk.anTongVideoView?.setVirtualDeviceType(
                    VirtualOperateType.VIRTUAL_KEYBOARD,
                    keyboard
                )
            }
        }

        kaoPuActivityViewModel.gameSettingEventLiveData.observe(viewLifecycleOwner) { gameSettingEvent ->
            when (gameSettingEvent) {
                GameSettingEvent.EVENT_HIDE_GAME_PAD -> {
                    AnTongSdk.anTongVideoView?.setVirtualDeviceType(VirtualOperateType.NONE)
                }
                GameSettingEvent.EVENT_SHOW_GAME_PAD -> {
                    AnTongSdk.anTongVideoView?.setVirtualDeviceType(VirtualOperateType.VIRTUAL_STICK_XBOX)
                }

                GameSettingEvent.EVENT_SHOW_INPUT_FULL_KEYBOARD -> {
                    AnTongSdk.anTongVideoView?.fullKeyboardState = true
                }

                else -> {}
            }
        }

        kaoPuFragmentViewModel.usedDetailLiveData.observe(viewLifecycleOwner) { useDetailData ->
            setUseDetailInfo(useDetailData)
        }

        binding.viewRemainingGameDurationArea.remainingGameDurationRecharge.setOnClickListener {
            kaoPuActivityViewModel.setStopGameEvent(EVENT_PAY)
            leaveTemporarily()
        }

        binding.viewRemainingGameDurationArea.remainingGameDurationClose.setOnClickListener {
            val translateAnimation = TranslateAnimation(
                Animation.RELATIVE_TO_SELF,
                0.0f,
                Animation.RELATIVE_TO_SELF,
                0.0f,
                Animation.RELATIVE_TO_SELF,
                0.0f,
                Animation.RELATIVE_TO_SELF,
                -2.0f
            )

            translateAnimation.duration = 1000

            translateAnimation.setAnimationListener(object : Animation.AnimationListener {
                override fun onAnimationRepeat(animation: Animation?) {

                }

                override fun onAnimationEnd(animation: Animation?) {
                    binding.viewRemainingGameDurationArea.remainingGameDurationArea.visibility =
                        View.GONE
                }

                override fun onAnimationStart(animation: Animation?) {
                }
            })

            binding.viewRemainingGameDurationArea.remainingGameDurationArea.startAnimation(
                translateAnimation
            )

            tenMinutesCountDownTimerStop()
        }
    }

//    private fun showGamepad(keyboardConfig: String) {
//        val controllerInfo = ControllerInfo()
//        if (keyboardConfig == "xbox") {
//            gameController?.apply {
//                val assets = AssetHelper.loadTextFromAssets(requireContext(), "hand.json")
//                val keyInfos = parseJsonCfg(assets)
//                controllerInfo.keyboard = keyInfos
//                controllerInfo.type = GameConstants.gamepadConfig
//                controllerType = AppVirtualOperateType.APP_STICK_XBOX
//                setControllerData(controllerInfo)
//            }
//        } else {
//            gameController?.apply {
//                val keyInfos = parseJsonCfg(keyboardConfig)
//                if (keyInfos.isNotEmpty()) {
//                    // 要测量耗时的代码
//                    controllerInfo.keyboard = keyInfos
//                    controllerInfo.type = GameConstants.keyboardConfig
//                    controllerType = AppVirtualOperateType.APP_KEYBOARD
//                    setControllerData(controllerInfo)
//                } else {
//                    ToastUtils.showShort("键盘配置异常")
//                    return
//                }
//            }
//        }
//
//        // 如果虚拟键盘是隐藏的状态下，就显示
//        if (gameController?.visibility != View.VISIBLE) {
//            gameController?.visibility = View.VISIBLE
//        }
//    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        AutoSize.autoConvertDensity(activity, 667.0f, false)
        return super.onCreateView(inflater, container, savedInstanceState)
    }

    private fun initAnTongView() {
        val anTongVideoView = AnTongSdk.anTongVideoView ?: return
        anTongVideoView.setHmcpPlayerListener(this)
        val lp = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        binding.hmcpView.addView(anTongVideoView, lp)
        (activity as? OnFirstFrameRenderedSuccess)?.onFirstFrameRenderedSuccess()

        // 获取存储中的鼠标偏移量
        val mouseSensitivityGear = MouseSensitivityManage.getMouseSensitivityGear()
        val sensitivity = mouseSensitivityGear / 10.0f
        anTongVideoView.setMouseSensitivity(sensitivity)
    }

    private fun startTimeTask() {
        timer = timer(initialDelay = 1000, period = 1000L) {
            AnTongSdk.anTongVideoView?.clockDiffVideoLatencyInfo?.let { videoDelayInfo ->
                val netDelay = videoDelayInfo.netDelay
                val videoFps = videoDelayInfo.videoFps
                val bitrate = videoDelayInfo.bitrate.toLong() * 1000
                (activity as? BaseControlActivity<*>)?.setRemoteInfo(videoFps.toString(), netDelay.toString(), bitrate)
            }
        }
    }

    override fun getUserControlInfo() {
        kaoPuFragmentViewModel.getUserControlInfo()
    }

    override fun sendMouseLeft(isDown: Boolean, xPercent: Float, yPercent: Float) {

    }

    override fun sendMouseRight(isDown: Boolean, xPercent: Float, yPercent: Float) {

    }

    override fun sendMouseScroll(isDown: Boolean, xPercent: Float, yPercent: Float) {

    }

    override fun sendMouseScroll(orientation: Int, isDown: Boolean) {

    }

    override fun isBaseOnWidth(): Boolean {
        return false
    }

    override fun getSizeInDp(): Float {
        return 667.0f
    }

    override fun antongPlayerStatusCallback(callback: String?) {
        Logger.i("antongPlayerStatusCallback callback: " + callback)
        if (TextUtils.isEmpty(callback)) {
            return
        }

        val jsonObject = JSONObject(callback)
        val status = jsonObject.getInt(StatusCallbackUtil.STATUS)
        when (status) {
            Constants.STATUS_STOP_PLAY -> {
                // 停止了，可以退出了
                activity?.apply {
                    setResult(MobileirdcAppCode.RESULT_ON_GET_OFF)
                    finish()
                }
            }

            Constants.STATUS_NO_INPUT -> {
                // 长时间未触摸，退出页面
                // 停止了，可以退出了
                activity?.apply {
                    setResult(MobileirdcAppCode.TOO_LONG_NOT_CONTROL)
                    finish()
                }
            }
        }
    }

    override fun onPlayerError(errorCode: Int, errorInfo: String) {
        if (TextUtils.isEmpty(errorInfo)) {
            return
        }
        activity?.apply {
            setResult(MobileirdcAppCode.RESULT_ABNORMAL_EXIT)
            finish()
        }
    }

    override fun onDestroyView() {
        AnTongSdk.removeView()
        timer?.cancel()
        super.onDestroyView()
        EventBus.getDefault().unregister(this)
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onScreenSettingEvent(screenSettingEvent: ScreenSettingEvent) {
        if (screenSettingEvent.event == ScreenSettingEvent.Event.CLARITY) {
            val eventMessage = screenSettingEvent.eventMessage
            when (eventMessage) {
                RemoteConfig.PICTURE_QUALITY_SD -> {
                    AnTongSdk.anTongVideoView?.onSwitchResolution(4)
                }

                RemoteConfig.PICTURE_QUALITY_HD -> {
                    AnTongSdk.anTongVideoView?.onSwitchResolution(3)
                }

                RemoteConfig.PICTURE_QUALITY_CD -> {
                    AnTongSdk.anTongVideoView?.onSwitchResolution(2)
                }

                RemoteConfig.PICTURE_QUALITY_BR -> {
                    AnTongSdk.anTongVideoView?.onSwitchResolution(1)
                }
            }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onMouseTypeEvent(mouseTypeEvent: MouseTypeEvent) {
        when (mouseTypeEvent.mouseTypeEvent) {
            MouseTypeEvent.Event.TOUCH_CLICK -> {
                AnTongSdk.anTongVideoView?.setTouchMode(TouchMode.TOUCH_MODE_SCREEN)
            }

            MouseTypeEvent.Event.MOUSE_CLICK -> {
                AnTongSdk.anTongVideoView?.setTouchMode(TouchMode.TOUCH_MODE_MOUSE)
            }

            MouseTypeEvent.Event.TOUCH_MODE_SCREEN_SLIDE -> {
                AnTongSdk.anTongVideoView?.setTouchMode(TouchMode.TOUCH_MODE_SCREEN_SLIDE)
            }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onMouseSensitivityEvent(mouseSensitivityEvent: MouseSensitivityEvent) {
        val newMouseSensitivity = mouseSensitivityEvent.newMouseSensitivity
        AnTongSdk.anTongVideoView?.setMouseSensitivity(newMouseSensitivity)
    }


    /**
     * 设置使用详情
     */
    private fun setUseDetailInfo(useDetailData: UseDetailData) {
        if (useDetailData.cardStatus > 0) {
            return
        }

        // 获取用户剩余的币
        val residueCoin = useDetailData.residueCoin

        // 用户使用的布卡比
        // val usedCoin = useDetailData.usedCoin

        // 获取用户剩余的畅游币
        val residueCyCoin = useDetailData.residueCyCoin

        // 用户使用的布卡币
        // val usedCyCoin = useDetailData.usedCyCoin

        val userAfterTime = (residueCoin + residueCyCoin) * 12
        val hourByMillis = userAfterTime / 3600
        if (hourByMillis > 0) {
            return
        }

        // 计算 45300秒的分钟数
        val minuteByMillis = (userAfterTime % 3600) / 60

        when (minuteByMillis) {
            in 3..11 -> {
                // 显示15分钟级别的弹窗
                show15LevelInsufficientBalanceView()
                tenMinutesCountDownTimerStart(minuteByMillis + 1)
            }

            in 0..2 -> {
                // 直接锁屏, 不让用户使用
                showMobileirdcInsufficientBalanceLockView()
            }
        }
    }

    private var insufficientBalanceLockCountDownTimer: CountDownTimer? = null
    private var isShow15LevelInsufficientBalanceView = false
    private var tenMinutesCountDownTimer: CountDownTimer? = null

    private fun show15LevelInsufficientBalanceView() {
        if (!isShow15LevelInsufficientBalanceView) {
            isShow15LevelInsufficientBalanceView = true
            val showAction = TranslateAnimation(
                Animation.RELATIVE_TO_SELF,
                0.0f,
                Animation.RELATIVE_TO_SELF,
                0.0f,
                Animation.RELATIVE_TO_SELF,
                -1.0f,
                Animation.RELATIVE_TO_SELF,
                0.0f
            )

            showAction.duration = 1000

            binding.viewRemainingGameDurationArea.remainingGameDurationArea.startAnimation(
                showAction
            )
            binding.viewRemainingGameDurationArea.remainingGameDurationArea.visibility =
                View.VISIBLE
        }
    }


    private fun tenMinutesCountDownTimerStart(remainingControlMinuteByMillis: Int) {
        if (tenMinutesCountDownTimer == null) {
            tenMinutesCountDownTimer =
                object : CountDownTimer(1000 * 60 * remainingControlMinuteByMillis.toLong(), 1000) {
                    override fun onTick(millisUntilFinished: Long) {
                        val time = millisUntilFinished / 1000
                        val decimalFormat = DecimalFormat("#00")

                        val minute = decimalFormat.format(time / 60)
                        val second = decimalFormat.format(time % 60)

                        binding.viewRemainingGameDurationArea.remainingGameDuration.text =
                            "${minute}:${second}"
                    }

                    override fun onFinish() {
                        tenMinutesCountDownTimerStop()
                        // 直接下机
                        // 调用下机结算
                        kaoPuActivityViewModel.setStopGameEvent(EVENT_STOP_GAME_GET_OFF)
                        kaoPuActivityViewModel.setStopGameState(true)
                    }
                }
            tenMinutesCountDownTimer?.start()
        }
    }

    private fun tenMinutesCountDownTimerStop() {
        tenMinutesCountDownTimer?.cancel()
        tenMinutesCountDownTimer = null
    }


    private fun showMobileirdcInsufficientBalanceLockView() {
        binding.mobileirdcInsufficientBalanceLockView.btnPay.setOnClickListener {
            // 前往支付中心页面
            // 但是也不能直接进去, 但是这里需要断开服务
            kaoPuActivityViewModel.setStopGameEvent(EVENT_PAY)
            leaveTemporarily()
        }

        binding.mobileirdcInsufficientBalanceLockView.btnGetOff.setOnClickListener {
            // 直接下机"
            kaoPuActivityViewModel.setStopGameEvent(EVENT_STOP_GAME_GET_OFF)
            kaoPuActivityViewModel.setStopGameState(true)
        }

        binding.mobileirdcInsufficientBalanceLockView.insufficientBalanceLockView.visibility =
            View.VISIBLE
        if (insufficientBalanceLockCountDownTimer == null) {
            // 获取当前游戏的 logo detail
            val currentCloudGame = kaoPuActivityViewModel.gameLiveData.value
            currentCloudGame ?: return

            binding.mobileirdcInsufficientBalanceLockView.imageViewBackground
                .load(currentCloudGame.logoDetail) {
                    error(R.drawable.webrtc_loading)
                }

            insufficientBalanceLockCountDownTimer = object : CountDownTimer(1000 * 60 * 2, 1000) {
                override fun onTick(millisUntilFinished: Long) {
                    if (lifecycle.currentState == Lifecycle.State.RESUMED) {
                        val time = millisUntilFinished / 1000
                        val decimalFormat = DecimalFormat("#00")

                        val minute = decimalFormat.format(time / 60)
                        val second = decimalFormat.format(time % 60)

                        SpanUtils.with(binding.mobileirdcInsufficientBalanceLockView.textViewCenterCountDown)
                            .append("存档保留时间:")
                            .setForegroundColor(
                                ContextCompat.getColor(
                                    requireContext(),
                                    com.gamexigua.watermelon.core.res.R.color.color_80_white
                                )
                            )
                            .appendSpace(dp2px(3f))
                            .append("${minute}:${second}")
                            .setForegroundColor(
                                ContextCompat.getColor(
                                    requireContext(),
                                    com.gamexigua.watermelon.core.res.R.color.white
                                )
                            )
                            .create()
                    }
                }

                override fun onFinish() {
                    stopInsufficientBalanceLockCountDownTimer()
                    // 直接下机
                    // 调用下机结算
                    kaoPuActivityViewModel.setStopGameEvent(EVENT_STOP_GAME_GET_OFF)
                    kaoPuActivityViewModel.setStopGameState(true)
                }
            }
            insufficientBalanceLockCountDownTimer?.start()
        }
    }

    private fun stopInsufficientBalanceLockCountDownTimer() {
        insufficientBalanceLockCountDownTimer?.cancel()
        insufficientBalanceLockCountDownTimer = null
    }

    private fun leaveTemporarily() {
        // 断开 irdc.
        toMemberPrivilegePage(
            Channel.getDefault().isFreeTimeChannel,
            webFrom = WebFrom.FROM_REMOTE_KAOPUYUN
        )
        activity?.apply {
            setResult(MobileirdcAppCode.RESULT_ON_LEAVE_TEMPORARILY)
            finish()
        }
    }
}