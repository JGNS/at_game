package com.gamexigua.watermelon.core.base.ui.activity

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.KeyCharacterMap
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import androidx.core.view.WindowInsetsControllerCompat
import androidx.viewbinding.ViewBinding
import com.gamexigua.watermelon.core.base.utils.BarUtils
import com.gamexigua.watermelon.core.base.utils.OnFirstFrameRenderedSuccess
import com.gamexigua.watermelon.core.base.utils.handler.KeyboardTranslator
import com.gamexigua.watermelon.core.base.utils.keyboard.ExcludeUsbKey
import org.json.JSONObject
import com.gamexigua.watermelon.core.res.R as ResR

abstract class BaseControlActivity<VB : ViewBinding> : BaseActivity<VB>(), OnFirstFrameRenderedSuccess {

    private var controller: WindowInsetsControllerCompat? = null
    var isFirstFrameRenderedSuccess = false

    override fun initView(savedInstanceState: Bundle?) {
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION

        // 此行将防止屏幕自动关闭
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        initControl()
    }

    /**
     * 初始化控制器, 比如键盘和鼠标,手柄
     */
    private fun initControl() {
        onCapturedPointer()
    }

    private fun onCapturedPointer() {
        val contentView = findViewById<View>(ResR.id.content) ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            contentView.isFocusable = true
            contentView.defaultFocusHighlightEnabled = false
            contentView.setOnCapturedPointerListener { _, event ->
                val actionButton = event.actionButton
                when (event.action) {
                    MotionEvent.ACTION_BUTTON_PRESS -> {
                        when (actionButton) {
                            MotionEvent.BUTTON_SECONDARY, MotionEvent.BUTTON_BACK -> {
                                // 鼠标右键
                                sendDevicesMouseEvent(MOUSE_RIGHT, true)
                            }

                            MotionEvent.BUTTON_PRIMARY -> {
                                // 鼠标左键
                                sendDevicesMouseEvent(MOUSE_LEFT, true)
                            }

                            MotionEvent.BUTTON_TERTIARY, 0x00000080 -> {
                                // 鼠标中键
                                sendDevicesMouseEvent(MOUSE_MIDDLE, true)
                            }
                        }
                    }

                    MotionEvent.ACTION_BUTTON_RELEASE -> {
                        when (actionButton) {
                            MotionEvent.BUTTON_SECONDARY, MotionEvent.BUTTON_BACK -> {
                                // 鼠标右键
                                sendDevicesMouseEvent(MOUSE_RIGHT, false)
                            }

                            MotionEvent.BUTTON_PRIMARY -> {
                                // 鼠标左键
                                sendDevicesMouseEvent(MOUSE_LEFT, false)
                            }

                            MotionEvent.BUTTON_TERTIARY, 0x00000080 -> {
                                // 鼠标中键
                                sendDevicesMouseEvent(MOUSE_MIDDLE, false)
                            }
                        }
                    }

                    MotionEvent.ACTION_SCROLL -> {
                        val axisValue = event.getAxisValue(MotionEvent.AXIS_VSCROLL)
                        if (axisValue > 0) {
                            sendDevicesMouseEvent(MOUSE_SCROLL_TOP, false)
                        } else if (axisValue < 0) {
                            sendDevicesMouseEvent(MOUSE_SCROLL_BOTTOM, false)
                        }
                    }

                    MotionEvent.ACTION_MOVE -> {
                        val moveX = event.x
                        val moveY = event.y
                        sendDevicesMouseEvent(MOUSE_MOVE, moveX = moveX, moveY = moveY)
                    }
                }
                true
            }
        }
    }

    private fun requestPointerCapture() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val contentView = findViewById<View>(ResR.id.content) ?: return
            contentView.requestPointerCapture()
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            // 设置状态栏透明
            hideSystemUI()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                handler.postDelayed({
                    requestPointerCapture()
                }, 500)
            }
        }
    }

    /**
     * 隐藏系统栏
     */
    private fun hideSystemUI() {
        BarUtils.setStatusBarVisibility(this, false)
        BarUtils.setNavBarVisibility(this, false)
    }

    abstract fun setRemoteInfo(fps: String, rtt: String, bytesReceivedOnLine: Long)

    override fun showFlotBallAd(): Boolean {
        return false
    }

    // 五分钟时间
    private val CHECK_INTERVAL: Long = 1000 * 60 * 5
    private val handler: Handler = Handler(Looper.getMainLooper())
    private val checkForInactivity = Runnable {
        // 显示长时间未操作检测弹窗
        showTooLongNotControlDialog()
    }

    // 长时间未操作弹窗
    open fun showTooLongNotControlDialog() = Unit

    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        resetInactivityTimer()
        return super.dispatchTouchEvent(ev)
    }

    fun resetInactivityTimer() {
        // 如果画面没有出来,则不进行超时检测
        if (!isFirstFrameRenderedSuccess) {
            return
        }

        handler.removeCallbacks(checkForInactivity)
        handler.postDelayed(checkForInactivity, CHECK_INTERVAL)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(checkForInactivity)
    }

    override fun onResume() {
        super.onResume()
        resetInactivityTimer()
    }

    override fun onBackPressed() {
         super.onBackPressed()
    }

    override fun onGenericMotionEvent(event: MotionEvent?): Boolean {
        return super.onGenericMotionEvent(event)
    }

    private fun sendDevicesMouseEvent(mouseButton: Int, isDown: Boolean = false, moveX: Float = 0f, moveY: Float = 0f) {
        val inputValue = JSONObject().apply {
            put("mouseButton", mouseButton)
            put("isDown", isDown)
            put("moveX", moveX)
            put("moveY", moveY)
        }.toString()

        sendDevicesInputEvent(INPUT_EVENT_DEVICES_MOUSE, inputValue)
        resetInactivityTimer()
    }

    /**
     * 发送控制器输入事件
     */
    open fun sendDevicesInputEvent(inputEvent: String, inputValue: String) {
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (event.keyCode == KeyEvent.KEYCODE_VOLUME_UP || event.keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) {
            return super.onKeyDown(keyCode, event)
        }

        if (event.deviceId == KeyCharacterMap.VIRTUAL_KEYBOARD) {
            //如果是虚拟键盘则不截获输入事件
            return false
        }

        return handleKeyDown(keyCode, event) || super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent): Boolean {
        if (event.keyCode == KeyEvent.KEYCODE_VOLUME_UP || event.keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) {
            return super.onKeyDown(keyCode, event)
        }

        return handleKeyUp(keyCode, event) || super.onKeyUp(keyCode, event)
    }

    private fun handleKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (event.flags and KeyEvent.FLAG_VIRTUAL_HARD_KEY != 0) {
            return false
        }
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            if (event.scanCode == 273) {
                // 鼠标右键按下
                sendDevicesMouseEvent(MOUSE_RIGHT, true)
                return true
            }
        } else if (ExcludeUsbKey.excludeUsbKeyByScanCode(event.keyCode, event.scanCode)) {
            // 通过 keyCode 找到
            sendDevicesKeyEvent(keyCode, true)
        }

        val handled = false
        if (!handled) {
            val translated: Short = KeyboardTranslator.translate(event.keyCode)
            if (translated.toInt() == 0) {
                return false
            }

            if (event.repeatCount > 0) {
                return true
            }
        }

        return true
    }

    private fun handleKeyUp(keyCode: Int, event: KeyEvent): Boolean {
        // Pass-through virtual navigation keys
        if (event.flags and KeyEvent.FLAG_VIRTUAL_HARD_KEY != 0) {
            return false
        }

        if (keyCode == KeyEvent.KEYCODE_BACK) {
            if (event.scanCode == 273) {
                // 鼠标右键抬起
                sendDevicesMouseEvent(MOUSE_RIGHT, false)
                return true
            }

        } else if (ExcludeUsbKey.excludeUsbKeyByScanCode(event.keyCode, event.scanCode)) {
            sendDevicesKeyEvent(keyCode, false)
            return true
        }

        val handled = false
        if (!handled) {
            // Try the keyboard handler
            val translated: Short = KeyboardTranslator.translate(event.keyCode)
            if (translated.toInt() == 0) {
                return false
            }

            if (event.repeatCount > 0) {
                return true
            }
        }

        return true
    }

    /**
     * 发送外接设备的按键事件
     */
    private fun sendDevicesKeyEvent(keyCode: Int, keyIsDown: Boolean) {
        val inputValue = JSONObject().apply {
            put(KEY_CODE, keyCode)
            put(KEY_IS_DOWN, keyIsDown)
        }.toString()
        sendDevicesInputEvent(INPUT_EVENT_DEVICES_BUTTON, inputValue)
        resetInactivityTimer()
    }
}

const val MOUSE_LEFT = 1
const val MOUSE_RIGHT = 2
const val MOUSE_MIDDLE = 3
const val MOUSE_SCROLL_TOP = 4
const val MOUSE_SCROLL_BOTTOM = 5
const val MOUSE_MOVE = 6

const val KEY_CODE = "keyCode"
const val KEY_IS_DOWN = "keyIsDown"

const val INPUT_EVENT_DEVICES_MOUSE = "devices_mouse"
const val INPUT_EVENT_DEVICES_BUTTON = "devices_button"
const val INPUT_EVENT_DEVICES_VIRTUAL_HANDLE = "virtual_handle"
