package com.gamexigua.watermelon.control.ui.fragment

import android.graphics.BitmapFactory
import android.os.Build
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.Animation
import android.view.animation.TranslateAnimation
import android.widget.RelativeLayout
import androidx.core.content.ContextCompat
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import coil.load
import com.blankj.utilcode.util.SpanUtils
import com.gamexigua.watermelon.control.KaoPuSdk
import com.gamexigua.watermelon.control.R
import com.gamexigua.watermelon.control.data.event.GameSettingEvent
import com.gamexigua.watermelon.control.data.event.KeyTransparencyEvent
import com.gamexigua.watermelon.control.data.event.MouseSensitivityEvent
import com.gamexigua.watermelon.control.data.event.MouseTypeEvent
import com.gamexigua.watermelon.control.data.event.ScreenSettingEvent
import com.gamexigua.watermelon.control.databinding.FragmentKaopuyunBinding
import com.gamexigua.watermelon.control.key.KaopuyunKey
import com.gamexigua.watermelon.control.key.KeyFactory
import com.gamexigua.watermelon.control.viewmodel.EVENT_PAY
import com.gamexigua.watermelon.control.viewmodel.EVENT_SDK_INIT_FAILED
import com.gamexigua.watermelon.control.viewmodel.EVENT_STOP_GAME_GET_OFF
import com.gamexigua.watermelon.control.viewmodel.KaoPuYunActivityViewModel
import com.gamexigua.watermelon.control.viewmodel.KaoPuYunFragmentViewModel
import com.gamexigua.watermelon.core.base.event.KpyIrdcEvent
import com.gamexigua.watermelon.core.base.mobileirdc.manage.MobileirdcWebSocketData
import com.gamexigua.watermelon.core.base.ui.activity.INPUT_EVENT_DEVICES_BUTTON
import com.gamexigua.watermelon.core.base.ui.activity.INPUT_EVENT_DEVICES_MOUSE
import com.gamexigua.watermelon.core.base.ui.activity.KEY_CODE
import com.gamexigua.watermelon.core.base.ui.activity.KEY_IS_DOWN
import com.gamexigua.watermelon.core.base.ui.activity.MOUSE_LEFT
import com.gamexigua.watermelon.core.base.ui.activity.MOUSE_MOVE
import com.gamexigua.watermelon.core.base.ui.activity.MOUSE_RIGHT
import com.gamexigua.watermelon.core.base.ui.activity.MOUSE_SCROLL_BOTTOM
import com.gamexigua.watermelon.core.base.ui.activity.MOUSE_SCROLL_TOP
import com.gamexigua.watermelon.core.base.ui.fragment.BaseControlFragment
import com.gamexigua.watermelon.core.base.ui.fragment.MOUSE_MODEL_ABSOLUTE
import com.gamexigua.watermelon.core.base.ui.fragment.MOUSE_MODEL_RELATIVE
import com.gamexigua.watermelon.core.base.ui.fragment.MouseMoveEvent
import com.gamexigua.watermelon.core.base.utils.keyboard.USBKeyBoardMapping
import com.gamexigua.watermelon.core.model.config.UseDetailData
import com.orhanobut.logger.Logger
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import me.jessyan.autosize.AutoSize
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import org.json.JSONObject
import java.text.DecimalFormat
import com.gamexigua.watermelon.core.res.R as ResR

@AndroidEntryPoint
class KaoPuYunFragment : BaseControlFragment<FragmentKaopuyunBinding>() {

    private val TAG = KaoPuYunFragment::class.simpleName

    private val kaoPuFragmentViewModel: KaoPuYunFragmentViewModel by viewModels()
    private val kaoPuActivityViewModel: KaoPuYunActivityViewModel by activityViewModels()

    //    private lateinit var gamepadManager: GamepadManager
    private var inputKeyboardParent: RelativeLayout? = null

    private var gamePadShowing = false
    private var inputKeyboardShowing = false
    private var lastGamePadShowState = false

    private var lastGamePadConfig = ""

    // 虚拟按键视图的编辑状态：true编辑态、false非编辑态
    private var gamePadEditShowing = false

    private var firstFrameSuccess = false

    private var bytesReceived = 0L
    private var bytesReceivedOnLine = 0L

    private var insufficientBalanceLockCountDownTimer: CountDownTimer? = null
    private var isShow15LevelInsufficientBalanceView = false
    private var tenMinutesCountDownTimer: CountDownTimer? = null

//    // 鼠标状态信息
//    private val mouseEvent = MouseEvent()

//    // 手柄操作
//    private val tController = tController(0)

    companion object {
        fun newInstance(): KaoPuYunFragment {
            return KaoPuYunFragment()
        }
    }

    override fun initView(view: View, savedInstanceState: Bundle?) {
        EventBus.getDefault().register(this)

        // 隐藏余额不足锁屏
        binding.viewRemainingGameDurationArea.remainingGameDurationArea.visibility = View.GONE
        binding.mobileirdcInsufficientBalanceLockView.insufficientBalanceLockView.visibility = View.GONE

        kaoPuActivityViewModel.currentSelectKeyboard.observe(viewLifecycleOwner) { keyboard ->
            showGamepad(keyboard)
        }

        kaoPuActivityViewModel.gameSettingEventLiveData.observe(viewLifecycleOwner) { gameSettingEvent ->
            when (gameSettingEvent) {
                GameSettingEvent.EVENT_HIDE_GAME_PAD -> {
                    showCustomGamePad(false)
                }

                GameSettingEvent.EVENT_SHOW_GAME_PAD -> {
                    showCustomGamePad(true)
                }

                GameSettingEvent.EVENT_SHOW_INPUT_FULL_KEYBOARD -> {
                    showFullInputKeyboard(!inputKeyboardShowing)
                }

                GameSettingEvent.EVENT_KEYBOARD_EDIT -> {
                    // 编辑键盘
                    switchEditStatus(!gamePadEditShowing)
                }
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

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        AutoSize.autoConvertDensity(activity, 667.0f, false)
        return super.onCreateView(inflater, container, savedInstanceState)
    }

    private val onLayoutChangeListener = View.OnLayoutChangeListener { _, left, top, right, bottom, _, _, _, _ ->
        setGameRect(left, top, right, bottom)
    }

    override fun initData() {
        super.initData()
        // 获取当前的信息
        // binding.videoRender.addOnLayoutChangeListener(onLayoutChangeListener)
        // WhaleCloud.getInstance().initVideoView(binding.videoRender)
        initViewTouch(binding.viewTouch)

        // 获取当前的机房信息
        lifecycleScope.launch {
            kaoPuFragmentViewModel.getKaoPuYunChannelId(onError = { errorInfo ->
                Logger.i("getKaoPuYunChannelId error: $errorInfo")
                kaoPuActivityViewModel.setStopGameEvent(EVENT_SDK_INIT_FAILED)
                kaoPuActivityViewModel.setStopGameState(true)
            }).collect { kaopuyunChannelId ->
                initSdk(kaopuyunChannelId)
            }
        }
    }

    private fun initSdk(channelID: String) {
        // 获取靠谱云的 current config
        val kaoPuToken = kaoPuFragmentViewModel.getKaoPuToken()
        val sn = kaoPuFragmentViewModel.getUserId()

//        activity?.application?.let { application ->
//            KaoPuSdk.sdkLoading(application, channelID, kaoPuToken, sn, object : WhaleCloud.OnSdkListener {
//                override fun onSdkFail(errCode: Int, errMessage: String) {
//                    kaoPuActivityViewModel.setStopGameEvent(EVENT_SDK_INIT_FAILED)
//                    // 这里直接断开.停止游戏没有意义
//                    kaoPuActivityViewModel.setStopGameState(true)
//                }
//
//                override fun onSdkSucc() {
//                    // 判断是否是重连
//                    val isReconnect = kaoPuFragmentViewModel.isReconnect()
//                    val kaoPuSession = kaoPuFragmentViewModel.getKaoPuSession()
//                    if (isReconnect) {
//                        WhaleCloud.getInstance().reconPlayGame(kaoPuSession, mJyGameStatusListener)
//                    } else {
//                        WhaleCloud.getInstance().start(kaoPuSession, mJyGameStatusListener)
//                    }
//                }
//            })
//        }
    }

    override fun getUserControlInfo() {
        kaoPuFragmentViewModel.getUserControlInfo()
    }

    override fun sendMouseLeft(isDown: Boolean, xPercent: Float, yPercent: Float) {
//        mouseEvent.x_rel = 0f
//        mouseEvent.y_rel = 0f
//        mouseEvent.x = localMousePointX
//        mouseEvent.y = localMousePointY
//
//        mouseEvent.set_leftButton(isDown)
//        WhaleCloud.getInstance().sendMouseStatus(mouseEvent)
    }

    override fun sendMouseRight(isDown: Boolean, xPercent: Float, yPercent: Float) {
//        mouseEvent.x_rel = 0f
//        mouseEvent.y_rel = 0f
//        mouseEvent.x = localMousePointX
//        mouseEvent.y = localMousePointY
//
//        mouseEvent.set_RightButton(isDown)
//        WhaleCloud.getInstance().sendMouseStatus(mouseEvent)
    }

    override fun sendMouseScroll(isDown: Boolean, xPercent: Float, yPercent: Float) {
//        mouseEvent.x_rel = 0f
//        mouseEvent.y_rel = 0f
//        mouseEvent.x = localMousePointX
//        mouseEvent.y = localMousePointY
//        mouseEvent.set_ScrollButton(isDown)
//        WhaleCloud.getInstance().sendMouseStatus(mouseEvent)
    }

    override fun sendMouseScroll(orientation: Int, isDown: Boolean) {
//        mouseEvent.x_rel = 0f
//        mouseEvent.y_rel = 0f
//        mouseEvent.x = localMousePointX
//        mouseEvent.y = localMousePointY

//        if (isDown) {
//            if (orientation == MOUSE_SCROLL_UP) {
//                mouseEvent.set_scroll(1)
//            } else if (orientation == MOUSE_SCROLL_DOWN) {
//                mouseEvent.set_scroll(-1)
//            }
//        } else {
//            mouseEvent.set_scroll(0)
//        }
//
//        WhaleCloud.getInstance().sendMouseStatus(mouseEvent)
    }

    override fun updateCursorPos(mouseMoveEvent: MouseMoveEvent, mouseButton: Int, isDown: Boolean) {

    }

    override fun updateCursorPosAbsolute(absoluteX: Float, absoluteY: Float, mouseButton: Int, isDown: Boolean) {
//        mouseEvent.x_rel = 0f
//        mouseEvent.y_rel = 0f
//        mouseEvent.x = absoluteX
//        mouseEvent.y = absoluteY
//
//        when (mouseButton) {
//            MOUSE_LEFT_BUTTON -> {
//                mouseEvent.set_leftButton(isDown)
//            }
//
//            MOUSE_RIGHT_BUTTON -> {
//                mouseEvent.set_RightButton(isDown)
//            }
//        }
//
//        WhaleCloud.getInstance().sendMouseStatus(mouseEvent)
//        updateCursorPosition()
    }

    override fun updateCursorPosPercent(xPercent: Float, yPercent: Float) {
//        mouseEvent.x_rel = 0f
//        mouseEvent.y_rel = 0f
//        mouseEvent.x = localMousePointX
//        mouseEvent.y = localMousePointY
//
//        WhaleCloud.getInstance().sendMouseStatus(mouseEvent)
//        updateCursorPosition()
    }

    /**
     * 更新鼠标位置
     */
    private fun updateCursorPosition() {
        binding.ivMouse.translationX = localMousePointX
        binding.ivMouse.translationY = localMousePointY
    }

    /**
     * 更新鼠标位置
     */
    private fun updateCursorPosition(localMousePointX: Float, localMousePointY: Float) {
        binding.ivMouse.translationX = localMousePointX
        binding.ivMouse.translationY = localMousePointY
    }

//    override fun isBaseOnWidth(): Boolean {
//        return false
//    }
//
//    override fun getSizeInDp(): Float {
//        return 667.0f
//    }

    override fun onDestroyView() {
        super.onDestroyView()
        handler.removeCallbacksAndMessages(null)
        tenMinutesCountDownTimerStop()
        stopInsufficientBalanceLockCountDownTimer()
        EventBus.getDefault().unregister(this)
        KaoPuSdk.removeWhaleCloudOnSdkListener()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onScreenSettingEvent(screenSettingEvent: ScreenSettingEvent) {
        // 从 mvvm 中拿出配置的清晰度
        when (screenSettingEvent.event) {
            ScreenSettingEvent.Event.CLARITY -> {

            }

            ScreenSettingEvent.Event.FPS -> {
                kaoPuFragmentViewModel.changeFps(screenSettingEvent.eventMessage)
            }

            ScreenSettingEvent.Event.RESOLUTION -> {
                kaoPuFragmentViewModel.changeResolution(screenSettingEvent.eventMessage)
            }

            ScreenSettingEvent.Event.PICTURE_SIZE -> {

            }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onMouseTypeEvent(mouseTypeEvent: MouseTypeEvent) {
        when (mouseTypeEvent.mouseTypeEvent) {
            MouseTypeEvent.Event.TOUCH_CLICK -> {
                // 触屏点击
                currentMouseModel = MOUSE_MODEL_RELATIVE
            }

            MouseTypeEvent.Event.MOUSE_CLICK -> {
                // 鼠标点击
                currentMouseModel = MOUSE_MODEL_ABSOLUTE
            }

            MouseTypeEvent.Event.TOUCH_MODE_SCREEN_SLIDE -> {

            }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onKpyIrdcEvent(kpyIrdcEvent: KpyIrdcEvent) {
        val event = kpyIrdcEvent.event
        val eventMessage = kpyIrdcEvent.eventMessage
        Logger.i("eventMessage: $eventMessage")
        if (event == MobileirdcWebSocketData.CHANGE_BITRATE) {
            val levelConfig = JSONObject(eventMessage).getString("level_config")
        } else if (event == MobileirdcWebSocketData.HANGUP) {
            val hangupConfig = JSONObject(eventMessage).getString("hangup_config")
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onKeyTransparencyEvent(keyTransparencyEvent: KeyTransparencyEvent) {
        // 透明度
        val transparency = keyTransparencyEvent.transparency
    }


    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onMouseSensitivityEvent(mouseSensitivityEvent: MouseSensitivityEvent) {
        mouseSpeed = mouseSensitivityEvent.mouseSensitivity
    }

    /**
     * 设置键盘和鼠标
     */
    private fun showGamepad(gamePadConfig: String) {

    }

    private fun showCustomGamePad(enable: Boolean) {

        gamePadShowing = enable
    }

    override fun setGameRect(left: Int, top: Int, right: Int, bottom: Int) {
        super.setGameRect(left, top, right, bottom)
    }

    /**
     * 显示输入键盘
     * 逻辑, 当输入键盘隐藏的时候, 如果显示的时候, 手柄或者游戏键盘是显示的, 则需要重新显示出来
     * 当输入键盘显示的时候, 并没有显示手柄或者游戏键盘,则无需显示
     */
    private fun showFullInputKeyboard(enable: Boolean) {

        inputKeyboardShowing = enable
    }

    override fun showTextKeyboard() {
        showFullInputKeyboard(!inputKeyboardShowing)
    }

    private fun switchEditStatus(enable: Boolean) {
        if (!gamePadShowing) {
            return
        }

        // 获取当前游缓存的虚拟按键
        val customGamePadCfg = kaoPuFragmentViewModel.getCustomGamePadCfg()

        gamePadEditShowing = enable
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
            binding.viewRemainingGameDurationArea.remainingGameDurationArea.visibility = View.VISIBLE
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

                        binding.viewRemainingGameDurationArea.remainingGameDuration.text = "${minute}:${second}"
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

        binding.mobileirdcInsufficientBalanceLockView.insufficientBalanceLockView.visibility = View.VISIBLE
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
                            .setForegroundColor(ContextCompat.getColor(requireContext(), ResR.color.color_80_white))
                            .appendSpace(dp2px(3f))
                            .append("${minute}:${second}")
                            .setForegroundColor(ContextCompat.getColor(requireContext(), ResR.color.white))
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
        kaoPuFragmentViewModel.leaveTemporarily(5 * 60)
    }

    private fun updateCursorIcon(cursorIcon: ByteArray, xOffset: Byte, yOffset: Byte) {
        val bmp = BitmapFactory.decodeByteArray(cursorIcon, 0, cursorIcon.size)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && lifecycle.currentState == Lifecycle.State.RESUMED) {
            lifecycleScope.launch(Dispatchers.Main) {
                if (bmp != null) {
                    binding.ivMouse.setImageBitmap(bmp)
                } else {
                    binding.ivMouse.setImageResource(ResR.drawable.cursor)
                }
            }
        }
    }

    fun sendDevicesInputEvent(inputEvent: String, inputValue: String) {
        when (inputEvent) {
            INPUT_EVENT_DEVICES_MOUSE -> {
                val jsonObject = JSONObject(inputValue)
                val mouseButton = jsonObject.getInt("mouseButton")
                val isDown = jsonObject.getBoolean("isDown")
                when (mouseButton) {
                    MOUSE_LEFT -> {
                        sendMouseLeft(isDown, null)
                    }

                    MOUSE_RIGHT -> {
                        sendMouseRight(isDown, null)
                    }

                    MOUSE_SCROLL_TOP -> {
                        sendMouseScroll(1, false)
                    }

                    MOUSE_SCROLL_BOTTOM -> {
                        sendMouseScroll(2, false)
                    }

                    MOUSE_MOVE -> {
                        val moveX = jsonObject.getDouble("moveX")
                        val moveY = jsonObject.getDouble("moveY")
                        cursorMovePosition(moveX.toFloat(), moveY.toFloat())
                    }
                }
            }

            INPUT_EVENT_DEVICES_BUTTON -> {
                val jsonObject = JSONObject(inputValue)
                val keyCode = jsonObject.getInt(KEY_CODE)
                val isDown = jsonObject.getBoolean(KEY_IS_DOWN)
                USBKeyBoardMapping.kaopuyunKeyCommand.get(keyCode)?.let { code ->
                    val keyValue = KeyFactory.getKeyboard(KaopuyunKey.Key).getKeyCode(code.toString())
                    kaoPuFragmentViewModel.distinguishKey(keyValue, isDown)
                }
            }
        }
    }

    // 3s
    private val CHECK_INTERVAL: Long = 1000 * 3
    private val handler: Handler = Handler(Looper.getMainLooper())
    private val hideMouseCallback = Runnable {
        // 隐藏鼠标
        binding.ivMouse.visibility = View.GONE
    }

    // 说明一直在移动，则不进行检验
    override fun checkMouseNeedHide() {
        val keyKind = kaoPuActivityViewModel.keyKind
        // 如果画面没有出来,则不进行超时检测

        if (binding.ivMouse.visibility == View.GONE) {
            binding.ivMouse.visibility = View.VISIBLE
        }

        handler.removeCallbacks(hideMouseCallback)

        if (keyKind == 1) {
            handler.postDelayed(hideMouseCallback, CHECK_INTERVAL)
        }
    }
}