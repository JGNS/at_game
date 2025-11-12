package com.gamexigua.watermelon.control.ui.fragment.hmcp

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.widget.FrameLayout.LayoutParams
import android.widget.LinearLayout
import androidx.fragment.app.activityViewModels
import com.antong.keyboard.DLKeyboardView
import com.antong.keyboard.sa.GameController
import com.antong.keyboard.sa.constants.AppVirtualOperateType
import com.antong.keyboard.sa.constants.GameConstants
import com.antong.keyboard.sa.model.ControllerInfo
import com.antong.keyboard.sa.utils.AssetHelper
import com.antong.keyboard.textkeyboard.DLKeyboardViewListener
import com.blankj.utilcode.util.ToastUtils
import com.gamexigua.watermelon.control.data.event.GameSettingEvent
import com.gamexigua.watermelon.control.data.event.MouseSensitivityEvent
import com.gamexigua.watermelon.control.data.event.MouseTypeEvent
import com.gamexigua.watermelon.control.data.event.ScreenSettingEvent
import com.gamexigua.watermelon.control.databinding.FragmentHmcpBinding
import com.gamexigua.watermelon.control.viewmodel.KaoPuYunActivityViewModel
import com.gamexigua.watermelon.core.base.ui.activity.BaseControlActivity
import com.gamexigua.watermelon.core.base.ui.fragment.BaseControlFragment
import com.gamexigua.watermelon.core.base.ui.fragment.MOUSE_MODEL_ABSOLUTE
import com.gamexigua.watermelon.core.base.ui.fragment.MOUSE_MODEL_RELATIVE
import com.gamexigua.watermelon.core.base.ui.fragment.MOUSE_SCROLL_DOWN
import com.gamexigua.watermelon.core.base.ui.fragment.MOUSE_SCROLL_UP
import com.gamexigua.watermelon.core.base.utils.HmcpSdk
import com.gamexigua.watermelon.core.base.utils.OnFirstFrameRenderedSuccess
import com.gamexigua.watermelon.core.common.constant.MobileirdcAppCode
import com.gamexigua.watermelon.core.common.constant.RemoteConfig
import com.gamexigua.watermelon.core.common.manage.MouseSensitivityManage
import com.haima.hmcp.Constants
import com.haima.hmcp.beans.HMInputOpData
import com.haima.hmcp.enums.CloudPlayerKeyboardStatus
import com.haima.hmcp.enums.ErrorType
import com.haima.hmcp.enums.NetWorkState
import com.haima.hmcp.enums.TouchMode
import com.haima.hmcp.listeners.HmcpPlayerListener
import com.haima.hmcp.utils.StatusCallbackUtil
import com.haima.hmcp.widgets.beans.VirtualOperateType
import com.media.atkit.key.HmToVirtualKey
import com.media.atkit.listeners.CmdToCloudListener
import com.media.atkit.listeners.OnKeyEventListenerImp
import com.media.atkit.listeners.OnRockerOperationListenerImp
import com.orhanobut.logger.Logger
import dagger.hilt.android.AndroidEntryPoint
import me.jessyan.autosize.internal.CustomAdapt
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import org.json.JSONObject
import java.util.Timer
import kotlin.concurrent.timer

@AndroidEntryPoint
class HmcpFragment : BaseControlFragment<FragmentHmcpBinding>(), CustomAdapt, HmcpPlayerListener, CmdToCloudListener {

    private var timer: Timer? = null
    private val kaoPuActivityViewModel: KaoPuYunActivityViewModel by activityViewModels()
    private var dlKeyboardView: DLKeyboardView? = null
    private var gameController: GameController? = null

    companion object {
        fun newInstance(): HmcpFragment {
            return HmcpFragment()
        }
    }

    override fun initView(view: View, savedInstanceState: Bundle?) {
        EventBus.getDefault().register(this)
        initHmcpView()
        initGameController()
        startTimeTask()
        kaoPuActivityViewModel.currentSelectKeyboard.observe(viewLifecycleOwner) { keyboard ->
            showGamepad(keyboard)
        }

        kaoPuActivityViewModel.gameSettingEventLiveData.observe(viewLifecycleOwner) { gameSettingEvent ->
            when (gameSettingEvent) {
                GameSettingEvent.EVENT_HIDE_GAME_PAD -> {
                    gameController?.visibility = View.GONE
                }

                GameSettingEvent.EVENT_SHOW_GAME_PAD -> {
                    gameController?.visibility = View.VISIBLE
                }

                GameSettingEvent.EVENT_SHOW_INPUT_FULL_KEYBOARD -> {
                    showFullInputKeyboard()
                }

                GameSettingEvent.EVENT_KEYBOARD_EDIT -> {
                    // 编辑键盘
                }
            }
        }
    }

    private fun initGameController() {
        gameController = GameController(requireContext())
        gameController?.setGamePadTouchDelegate { _, motionEvent ->
            HmcpSdk.hmcpVideoVIew?.dispatchTouchEvent(motionEvent)
            return@setGamePadTouchDelegate true
        }
        gameController?.layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        binding.layoutKeyboard.addView(gameController, 0)

        val onKeyEventListenerImp = OnKeyEventListenerImp(this)
        gameController?.setKeyEventListener(onKeyEventListenerImp)
        val onRockerOperationListenerImp = OnRockerOperationListenerImp(this)
        gameController?.setOnRockerListener(onRockerOperationListenerImp)
    }

    private fun showFullInputKeyboard() {
        if (dlKeyboardView == null) {
            dlKeyboardView = DLKeyboardView(requireContext()).apply {
                setDLKeyboardListener(object : DLKeyboardViewListener {
                    override fun onKeyDown(keyCode: Int) {
                        if (keyCode == DLKeyboardView.HIDE_KEYBOARD_CODE) {
                            // 隐藏键盘
                            dlKeyboardView?.visibility = View.GONE
                        } else {
                            val hmcpCode = HmToVirtualKey.anTongToHmcp(keyCode)
                            sendCustomKeycode(hmcpCode, true)
                        }
                    }

                    override fun onKeyUp(keyCode: Int) {
                        val hmcpCode = HmToVirtualKey.anTongToHmcp(keyCode)
                        sendCustomKeycode(hmcpCode, false)
                    }
                })
                setLayoutParams(LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
            }
            binding.layoutKeyboard.addView(dlKeyboardView)
        } else {
            dlKeyboardView?.visibility = View.VISIBLE
        }
    }

    private fun startTimeTask() {
        timer = timer(initialDelay = 1000, period = 1000L) {
            HmcpSdk.hmcpVideoVIew?.clockDiffVideoLatencyInfo?.let { videoDelayInfo ->
                val netDelay = videoDelayInfo.netDelay
                val videoFps = videoDelayInfo.videoFps
                val receivedBitrate = videoDelayInfo.receivedBitrate
                (activity as? BaseControlActivity<*>)?.setRemoteInfo(videoFps.toString(), netDelay.toString(), receivedBitrate)
            }
        }
    }

    private fun initHmcpView() {
        // 将海马云的视图添加进来
        val hmcpVideoVIew = HmcpSdk.hmcpVideoVIew ?: return
        // 关闭海马云自带的键盘或者手柄
        hmcpVideoVIew.hmcpPlayerListener = this
        val lp = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        binding.hmcpView.addView(hmcpVideoVIew, lp)

        hmcpVideoVIew.setTouchMode(TouchMode.TOUCH_MODE_MOUSE)
        kaoPuActivityViewModel.mouseType = 1
        // 这里使用这个的原因是因为直屏排队的，后面跳转横屏如果没有这个会导致坐标不准
        hmcpVideoVIew.onRestart(1000)

        hmcpVideoVIew.viewTreeObserver.addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                val virtualDeviceType = hmcpVideoVIew.virtualDeviceType
                if (virtualDeviceType != VirtualOperateType.NONE) {
                    hmcpVideoVIew.virtualDeviceType = VirtualOperateType.NONE
                    hmcpVideoVIew.viewTreeObserver.removeOnGlobalLayoutListener(this)
                }
            }
        })

        (activity as? OnFirstFrameRenderedSuccess)?.onFirstFrameRenderedSuccess()
    }

    override fun getUserControlInfo() {
    }

    override fun sendMouseLeft(isDown: Boolean, xPercent: Float, yPercent: Float) {
        val hmInputOpData = HMInputOpData()
        val hmOneInputOPData = HMInputOpData.HMOneInputOPData()
        hmOneInputOPData.inputOp = HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpMouseButtonLeft
        if (isDown) {
            hmOneInputOPData.inputState = HMInputOpData.HMOneInputOPData_InputState.HMOneInputOPData_InputState_OpStateDown
        } else {
            hmOneInputOPData.inputState = HMInputOpData.HMOneInputOPData_InputState.HMOneInputOPData_InputState_OpStateUp
        }
        hmInputOpData.opListArray.add(hmOneInputOPData)
        HmcpSdk.hmcpVideoVIew?.sendCustomKeycode(hmInputOpData)
    }

    override fun sendMouseRight(isDown: Boolean, xPercent: Float, yPercent: Float) {
        val hmInputOpData = HMInputOpData()
        val hmOneInputOPData = HMInputOpData.HMOneInputOPData()
        hmOneInputOPData.inputOp = HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpMouseButtonRight
        if (isDown) {
            hmOneInputOPData.inputState = HMInputOpData.HMOneInputOPData_InputState.HMOneInputOPData_InputState_OpStateDown
        } else {
            hmOneInputOPData.inputState = HMInputOpData.HMOneInputOPData_InputState.HMOneInputOPData_InputState_OpStateUp
        }
        hmInputOpData.opListArray.add(hmOneInputOPData)
        HmcpSdk.hmcpVideoVIew?.sendCustomKeycode(hmInputOpData)
    }

    override fun sendMouseScroll(isDown: Boolean, xPercent: Float, yPercent: Float) {
//        val hmInputOpData = HMInputOpData()
//        val hmOneInputOPData = HMInputOpData.HMOneInputOPData()
//        hmOneInputOPData.inputOp = HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpMouseWheel
//        hmOneInputOPData.value = 1
//        hmInputOpData.opListArray.add(hmOneInputOPData)
    }

    override fun sendMouseScroll(orientation: Int, isDown: Boolean) {
        val hmInputOpData = HMInputOpData()
        val hmOneInputOPData = HMInputOpData.HMOneInputOPData()
        hmOneInputOPData.inputOp = HMInputOpData.HMOneInputOPData_InputOP.HMOneInputOPData_InputOP_OpMouseWheel
        if (orientation == MOUSE_SCROLL_UP) {
            hmOneInputOPData.value = 1
        } else if (orientation == MOUSE_SCROLL_DOWN) {
            hmOneInputOPData.value = -1
        }
        hmInputOpData.opListArray.add(hmOneInputOPData)
        HmcpSdk.hmcpVideoVIew?.sendCustomKeycode(hmInputOpData)
    }

    override fun isBaseOnWidth(): Boolean {
        return false
    }

    override fun getSizeInDp(): Float {
        return 667.0f
    }

    override fun onCloudDeviceStatus(message: String) {
        Logger.i("onCloudDeviceStatus: ${message}")
    }

    override fun onInterceptIntent(intentData: String) {
        Logger.i("onInterceptIntent: ${intentData}")
    }

    // 云端键盘状态
    override fun onCloudPlayerKeyboardStatusChanged(status: CloudPlayerKeyboardStatus?) {
        Logger.i("onCloudPlayerKeyboardStatusChanged: ${status}")
    }

    override fun onError(errorType: ErrorType, errorInfo: String) {
        Logger.i("onError errorType: $errorType errorInfo: $errorInfo")
    }

    // 启动游戏成功
    override fun onSuccess() {
        Logger.i("HmcpPlayerListener onSuccess")
    }

    // 游戏退出
    // 需要在该回调调用finish，退出 activity
    override fun onExitQueue() {
        Logger.i("onExitQueue")
    }

    // SDK内消息通知，包括⽀付消息等
    override fun onMessage(message: String?) {
        Logger.i("onMessage message: $message")
    }

    /**
     * SDK游戏过程中各状态发⽣变化时的回调
     */
    override fun onSceneChanged(sceneMessage: String?) {
        Logger.i("onSceneChanged sceneMessage: $sceneMessage")
    }

    override fun onNetworkChanged(networkState: NetWorkState?) {
        Logger.i("onNetworkChanged networkState: $networkState")
    }

    /**
     * @param status：状态值，可为 0、1、2
     * @param value：
     * status=0，value是采样周期内接受到的视频帧的总⼤⼩，单位：Byte；
     * status=1，value是采样周期内，渲染帧的总数；
     * status=2，value是采样周期内，平均解码耗时，单位是ms； *
     * @param data：附加信息，status=0，data为采样周期内最⼤的N帧⼤⼩，单位为Byte；status=其他，
    data⽆数据；
     */
    override fun onPlayStatus(status: Int, value: Long, data: String) {
        Logger.i("onPlayStatus status: $status value: $value data: $data")
    }

    /**
     * 使⽤状态回调接⼝
     * @param callback 状态信息
     */
    override fun HmcpPlayerStatusCallback(callback: String) {
        val jsonObject = JSONObject(callback)
        val status = jsonObject.getInt(StatusCallbackUtil.STATUS)
        when (status) {
            Constants.STATUS_PLAY_INTERNAL -> {
                HmcpSdk.hmcpVideoVIew?.play()
            }

            Constants.STATUS_START_PLAY -> {
                // 开始播流
            }

            Constants.STATUS_SWITCH_RESOLUTION -> {

            }

            Constants.STATUS_STOP_PLAY -> {
                // 停止了，可以退出了
                activity?.apply {
                    setResult(MobileirdcAppCode.RESULT_ON_GET_OFF)
                    finish()
                }
            }

            Constants.STATUS_WAIT_CHOOSE -> {
                HmcpSdk.hmcpVideoVIew?.entryQueue()
            }

            Constants.STATUS_SWITCH_RESOLUTION -> {
                // {"status":20,"data":"{\"switchResolution\":false,\"defaultChoiceId\":\"3\",\"resolutionList\":true}"}
            }

            Constants.STATUS_START_RECONNECTION -> {
                // {"status":8,"data":""}
            }

            Constants.STATUS_OPERATION_STREAM_URL -> {
                // {"status":14,"data":"{\"currentNetType\":0,\"currentApkType\":0}"}
            }

            Constants.STATUS_OPERATION_HMCP_ERROR -> {

            }

            Constants.STATUS_OPERATION_INTERVAL_TIME -> {
                // {"status":13,"data":"{\"message\":\"排队中，您前面还有1 人, 预计还需要5分钟\",\"time\":300,\"index\":1,\"waitTotalNum\":0,\"queues\":\"[]\"}"}
            }

            Constants.STATUS_RECEIVE_META_INFOS -> {
                // {"status":33,"data":""}
                // 获取到 serve 配置信息
            }

            Constants.STATUS_SWITCH_RESOLUTION_LIST -> {
                // {"status":43,"data":"{\"switchResolutionList\":true,\"defaultChoiceId\":\"3\"}"}
            }

            Constants.STATUS_FIRST_FRAME_ARRIVAL -> {
                // 跳转远程页面
            }
        }
//        Logger.i("HmcpFragment HmcpPlayerStatusCallback: ${callback}")
    }

    /**
     * Rom端下发Input相关的各种消息通知
     * ⽐如：
     * ⽂本框获取焦点:"startIM:xxxxxxxxxx"
     * ⽂本框失去焦点:"stopIM"
     *
     * @param message 消息内容
     */
    override fun onPlayerError(errorCode: String?, errorMsg: String?) {
        Logger.i("onPlayerError: ${errorCode} errorMsg: $errorMsg")
    }

    /**
     * Rom端下发Input相关的各种消息通知
     * ⽐如：
     * ⽂本框获取焦点:"startIM:xxxxxxxxxx"
     * ⽂本框失去焦点:"stopIM"
     *
     * @param message 消息内容
     */
    override fun onInputMessage(message: String) {

    }

    /**
     * 监听到输⼊设备变化的通知
     *
     * @param device 设备类型
     * @param operationType 键盘类型
     */
    override fun onInputDevice(p0: Int, p1: Int) {
    }

    override fun onPermissionNotGranted(p0: String?) {
    }

    override fun onMiscResponse(p0: String?) {
    }

    fun sendDevicesInputEvent(inputEvent: String, inputValue: String) {

    }

    override fun onDestroyView() {
        HmcpSdk.removeView()
        timer?.cancel()
        EventBus.getDefault().unregister(this)
        super.onDestroyView()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onScreenSettingEvent(screenSettingEvent: ScreenSettingEvent) {
        // 从 mvvm 中拿出配置的清晰度R
        when (screenSettingEvent.event) {
            ScreenSettingEvent.Event.CLARITY -> {
                val eventMessage = screenSettingEvent.eventMessage
                val resolutionList = HmcpSdk.hmcpVideoVIew?.resolutionList ?: emptyList()
                for (resolutionInfo in resolutionList) {
                    val name = resolutionInfo.name
                    if (eventMessage == RemoteConfig.PICTURE_QUALITY_SD && name == "流畅") {
                        Logger.i("流畅")
                        HmcpSdk.hmcpVideoVIew?.onSwitchResolution(0, resolutionInfo, 0)
                    } else if (eventMessage == RemoteConfig.PICTURE_QUALITY_HD && name == "标清") {
                        Logger.i("标清")
                        HmcpSdk.hmcpVideoVIew?.onSwitchResolution(0, resolutionInfo, 0)
                    } else if (eventMessage == RemoteConfig.PICTURE_QUALITY_CD && name == "高清") {
                        Logger.i("高清")
                        HmcpSdk.hmcpVideoVIew?.onSwitchResolution(0, resolutionInfo, 0)
                    } else if (eventMessage == RemoteConfig.PICTURE_QUALITY_BR && name == "超清") {
                        Logger.i("超清")
                        HmcpSdk.hmcpVideoVIew?.onSwitchResolution(0, resolutionInfo, 0)
                    }
                }
            }

            ScreenSettingEvent.Event.FPS -> {
            }

            ScreenSettingEvent.Event.RESOLUTION -> {
            }

            ScreenSettingEvent.Event.PICTURE_SIZE -> {

            }
        }
    }

    private fun showGamepad(keyboardConfig: String) {
        val controllerInfo = ControllerInfo()
        if (keyboardConfig == "xbox") {
            gameController?.apply {
                val assets = AssetHelper.loadTextFromAssets(requireContext(), "hand.json")
                val keyInfos = parseJsonCfg(assets)
                controllerInfo.keyboard = keyInfos
                controllerInfo.type = GameConstants.gamepadConfig
                controllerType = AppVirtualOperateType.APP_STICK_XBOX
                setControllerData(controllerInfo)
            }
        } else {
            gameController?.apply {
                val keyInfos = parseJsonCfg(keyboardConfig)
                if (keyInfos.isNotEmpty()) {
                    // 要测量耗时的代码
                    controllerInfo.keyboard = keyInfos
                    controllerInfo.type = GameConstants.keyboardConfig
                    controllerType = AppVirtualOperateType.APP_KEYBOARD
                    setControllerData(controllerInfo)
                } else {
                    ToastUtils.showShort("键盘配置异常")
                    return
                }
            }
        }

        // 如果虚拟键盘是隐藏的状态下，就显示
        if (gameController?.visibility != View.VISIBLE) {
            gameController?.visibility = View.VISIBLE
        }
    }

    private fun sendCustomKeycode(keyValue: Int, isDown: Boolean) {
        val hmoneinputopdataInputop = HMInputOpData.HMOneInputOPData_InputOP.values().firstOrNull {
            it.value == keyValue
        }

        val hmInputOpData = HMInputOpData()
        val hmOneInputOPData = HMInputOpData.HMOneInputOPData()
        if (hmoneinputopdataInputop != null) {
            hmOneInputOPData.inputOp = hmoneinputopdataInputop
        }

        if (isDown) {
            hmOneInputOPData.inputState = HMInputOpData.HMOneInputOPData_InputState.HMOneInputOPData_InputState_OpStateDown
        } else {
            hmOneInputOPData.inputState = HMInputOpData.HMOneInputOPData_InputState.HMOneInputOPData_InputState_OpStateUp
        }

        hmInputOpData.opListArray.add(hmOneInputOPData)
        HmcpSdk.hmcpVideoVIew?.sendCustomKeycode(hmInputOpData)
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onMouseTypeEvent(mouseTypeEvent: MouseTypeEvent) {
        when (mouseTypeEvent.mouseTypeEvent) {
            MouseTypeEvent.Event.TOUCH_CLICK -> {
                // 触屏点击
                currentMouseModel = MOUSE_MODEL_RELATIVE
                kaoPuActivityViewModel.mouseType = 0
                HmcpSdk.hmcpVideoVIew?.setTouchMode(TouchMode.TOUCH_MODE_SCREEN)
            }

            MouseTypeEvent.Event.MOUSE_CLICK -> {
                // 鼠标点击
                currentMouseModel = MOUSE_MODEL_ABSOLUTE
                kaoPuActivityViewModel.mouseType = 1
                HmcpSdk.hmcpVideoVIew?.setTouchMode(TouchMode.TOUCH_MODE_MOUSE)
            }

            MouseTypeEvent.Event.TOUCH_MODE_SCREEN_SLIDE -> {

            }
        }
    }

    /**
     * 虚拟手柄和虚拟键盘，所以需要安通的转成海马的
     */
    override fun cmdToCloud(antongInputOpData: com.antong.keyboard.sa.constants.HMInputOpData) {
        val hmInputOpData = HMInputOpData()

        var hmOneInputOPData: HMInputOpData.HMOneInputOPData?
        for (anTongOpData in antongInputOpData.opListArray) {
            hmOneInputOPData = HMInputOpData.HMOneInputOPData()

            if (anTongOpData.inputOp != null) {
                val anTongInputOpValue = anTongOpData.inputOp.value
                HMInputOpData.HMOneInputOPData_InputOP.values().firstOrNull {
                    it.value == anTongInputOpValue
                }?.let { hmcpInputOp ->
                    hmOneInputOPData.inputOp = hmcpInputOp
                }
            }

            if (anTongOpData.inputState != null) {
                val anTongInputState = anTongOpData.inputState.sate
                HMInputOpData.HMOneInputOPData_InputState.values().firstOrNull {
                    it.sate == anTongInputState
                }?.let { hmcpInputState ->
                    hmOneInputOPData.inputState = hmcpInputState
                }
            }

            hmOneInputOPData.value = anTongOpData.value
            hmInputOpData.opListArray.add(hmOneInputOPData)
        }

        HmcpSdk.hmcpVideoVIew?.sendCustomKeycode(hmInputOpData)
    }

    override fun cmdToCloud2(p0: com.antong.keyboard.sa.constants.HMInputOpData?) {
        TODO("Not yet implemented")
    }


    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onMouseSensitivityEvent(mouseSensitivityEvent: MouseSensitivityEvent) {
        var newMouseSensitivity = mouseSensitivityEvent.newMouseSensitivity
        if (newMouseSensitivity < 0.0f) {
            newMouseSensitivity = 0.0f
        }

        if (newMouseSensitivity > 2.0f) {
            newMouseSensitivity = 2.0f
        }
        HmcpSdk.hmcpVideoVIew?.mouseSensitivity = newMouseSensitivity
        MouseSensitivityManage.saveMouseSensitivityGear((newMouseSensitivity * 10).toInt())
    }
}