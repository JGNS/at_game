package com.gamexigua.watermelon.core.base.ui.fragment

import android.os.Looper
import android.view.MotionEvent
import android.view.View
import androidx.lifecycle.lifecycleScope
import androidx.viewbinding.ViewBinding
import com.gamexigua.watermelon.core.base.event.MotionEventPoint
import com.gamexigua.watermelon.core.base.utils.OnWebRTCGestureDetectorListener
import com.gamexigua.watermelon.core.base.utils.RemoteDesktopManage
import com.gamexigua.watermelon.core.base.utils.WebRTCGestureDetectorUtil
import com.gamexigua.watermelon.core.common.constant.RemoteConfig
import com.gamexigua.watermelon.core.common.manage.MouseSensitivityManage
import com.orhanobut.logger.Logger
import com.tencent.mmkv.MMKV
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit
import kotlin.math.sign

// 鼠标相对位置
const val MOUSE_MODEL_ABSOLUTE = 256

// 鼠标绝对位置
const val MOUSE_MODEL_RELATIVE = 257

// 鼠标左键
const val MOUSE_LEFT_BUTTON = 1

// 鼠标右键
const val MOUSE_RIGHT_BUTTON = 2

const val MOUSE_SCROLL_UP = 1
const val MOUSE_SCROLL_DOWN = 2

abstract class BaseControlFragment<DB : ViewBinding> : BaseBindingFragment<DB>() {

    var localMousePointX: Float = 0.0f
    var localMousePointY: Float = 0.0f

    var currentMouseModel = MOUSE_MODEL_ABSOLUTE

    lateinit var gameRect: GameRect
    lateinit var mouseMoveEvent: MouseMoveEvent

    var mouseSpeed = 1.0f

    override fun initData() {
        // 获取屏幕宽高
        gameRect = GameRect(0, 0, 0, 0)
//        startGetUseDetailInfo()
        // 应该设计实际的view的宽高
        mouseMoveEvent = MouseMoveEvent(0f, 0f, 0f, 0f, 0f, 0f)
    }

    fun initViewTouch(viewTouch: View) {
        WebRTCGestureDetectorUtil(viewTouch, onWebRTCGestureDetectorListener)
    }

    /**
     * webrtc 手指事件处理
     */
    private val onWebRTCGestureDetectorListener = object : OnWebRTCGestureDetectorListener() {

        override fun onPoint1Move(x: Int, y: Int, dx: Int, dy: Int) {
            if (currentMouseModel == MOUSE_MODEL_ABSOLUTE) {
                cursorMovePosition(dx.toFloat(), dy.toFloat())
            }
        }

        override fun onSingleTapUp(e: MotionEvent) {
            if (currentMouseModel == MOUSE_MODEL_ABSOLUTE) {
                lifecycleScope.launch {
                    sendMouseLeft(true)
                    delay(10)
                    sendMouseLeft(false)
                }
            } else if (currentMouseModel == MOUSE_MODEL_RELATIVE) {
                // 需要先移动到这个位置, 再进行点击操作
                // 直接取当前屏幕坐标点击
                lifecycleScope.launch {
                    localMousePointX = e.x
                    localMousePointY = e.y
                    updateCursorPosPercent(localMousePointX, localMousePointX)
                    delay(10)
                    sendMouseLeft(true, e)
                    delay(10)
                    sendMouseLeft(false, e)
                }
            }

            checkMouseNeedHide()
        }

        override fun onDoubleTapUp(e: MotionEvent) {
            lifecycleScope.launch {
                onSingleTapUp(e)
                delay(20)
                onSingleTapUp(e)
            }

            checkMouseNeedHide()
        }

        override fun onPoint2Move(dx: Int, dy: Int) {
            when {
                dy.sign > 0 -> {
                    lifecycleScope.launch {
                        sendMouseScroll(MOUSE_SCROLL_DOWN, true)
                        delay(10)
                        sendMouseScroll(MOUSE_SCROLL_DOWN, false)
                    }
                }

                dy.sign < 0 -> {
                    lifecycleScope.launch {
                        sendMouseScroll(MOUSE_SCROLL_UP, true)
                        delay(10)
                        sendMouseScroll(MOUSE_SCROLL_UP, false)
                    }
                }

                else -> {
                    // println("$dy 是零")
                }
            }
        }

        override fun onPoint1LongPressMove(x: Int, y: Int, dx: Int, dy: Int, isPress: Boolean) {
            RemoteDesktopManage.get().changeMouseLeftKeyState(isPress)
            if (currentMouseModel == MOUSE_MODEL_ABSOLUTE) {
                cursorMovePosition(dx.toFloat(), dy.toFloat(), mouseButton = MOUSE_LEFT_BUTTON, isDown = isPress)
            } else if (currentMouseModel == MOUSE_MODEL_RELATIVE) {
                localMousePointX = x.toFloat()
                localMousePointY = y.toFloat()

                updateCursorPosAbsolute(localMousePointX, localMousePointY, MOUSE_LEFT_BUTTON, isPress)
            }
        }

        override fun onPoint2Click(
            motionEventPoint1: MotionEventPoint,
            motionEventPoint2: MotionEventPoint,
        ) {
            val actionDownPoint1X = motionEventPoint1.actionDownPointX
            val actionDownPoint1Y = motionEventPoint1.actionDownPointY

            val actionDownPoint2X = motionEventPoint2.actionDownPointX
            val actionDownPoint2Y = motionEventPoint2.actionDownPointY

            val eventX: Float = (actionDownPoint1X + actionDownPoint2X) / 2
            val eventY: Float = (actionDownPoint1Y + actionDownPoint2Y) / 2

            val gameRectLeft = gameRect.left
            val gameRectTop = gameRect.top
            val gameRectRight = gameRect.right
            val gameRectBottom = gameRect.bottom

            val xPercent = (eventX - gameRectLeft) / (gameRectRight - gameRectLeft)
            val yPercent = (eventY - gameRectTop) / (gameRectBottom - gameRectTop)

            lifecycleScope.launch {
                sendMouseRight(true, xPercent, yPercent)
                delay(10)
                sendMouseRight(false, xPercent, yPercent)
            }
        }

        override fun onMouseLeftKeyDown(x: Int, y: Int) {
            // 再当前手指按下
            if (currentMouseModel == MOUSE_MODEL_ABSOLUTE) {
                cursorMovePosition(0f, 0f, MOUSE_LEFT_BUTTON, true)
            } else if (currentMouseModel == MOUSE_MODEL_RELATIVE) {
                // 因为是按下, 所以先移动到这个位置
                localMousePointX = x.toFloat()
                localMousePointY = y.toFloat()

                //建议先移动过来, 再按下
                lifecycleScope.launch {
                    updateCursorPosAbsolute(localMousePointX, localMousePointY, MOUSE_LEFT_BUTTON, false)
                    delay(10)
                    updateCursorPosAbsolute(localMousePointX, localMousePointY, MOUSE_LEFT_BUTTON, true)
                }
            }
        }

        override fun onPoint3Click() {
            showTextKeyboard()
        }
    }

    /**
     * 显示全键盘
     */
    open fun showTextKeyboard() = Unit

    /**
     * 移动鼠标处理, while 循环用于判断是否在于 -128 ~ 127 之间
     *
     * 因为每次移动不能超过这个范围
     *
     * @param mouseButton
     *    0 无按键
     *    1 鼠标左键
     *    2 鼠标右键
     */
    fun cursorMovePosition(moveX: Float, moveY: Float, mouseButton: Int = 0, isDown: Boolean = false) {
        val dx = moveX * mouseSpeed
        val dy = moveY * mouseSpeed

        localMousePointX += dx
        localMousePointY += dy

        val gameRectLeft = gameRect.left
        val gameRectTop = gameRect.top
        val gameRectRight = gameRect.right
        val gameRectBottom = gameRect.bottom

        // 防止鼠标移出屏幕外
        this.localMousePointX = (gameRectLeft.toFloat().coerceAtLeast(localMousePointX)).coerceAtMost(gameRectRight.toFloat())
        this.localMousePointY = (gameRectTop.toFloat().coerceAtLeast(localMousePointY)).coerceAtMost(gameRectBottom.toFloat())

        val gameViewShowWidth = gameRectRight - gameRectLeft
        val gameViewShowHeight = gameRectBottom - gameRectTop
        if (Looper.myLooper() == Looper.getMainLooper()) {
            mouseMoveEvent.localMousePointX = this.localMousePointX
            mouseMoveEvent.localMousePointY = this.localMousePointY
            mouseMoveEvent.absoluteX = dx
            mouseMoveEvent.absoluteY = dy

            if (currentMouseModel == MOUSE_MODEL_ABSOLUTE) {
                mouseMoveEvent.xPercent = (this.localMousePointX - gameRectLeft) / gameViewShowWidth
                mouseMoveEvent.yPercent = (this.localMousePointY - gameRectTop) / gameViewShowHeight
            } else if (currentMouseModel == MOUSE_MODEL_RELATIVE) {
                mouseMoveEvent.xPercent = 0f
                mouseMoveEvent.yPercent = 0f

                mouseMoveEvent.absoluteX = 0f
                mouseMoveEvent.absoluteY = 0f
            }
            updateCursorPos(mouseMoveEvent, mouseButton, isDown)
        } else {
            activity?.runOnUiThread {
                if (currentMouseModel == MOUSE_MODEL_ABSOLUTE) {
                    updateCursorPos(mouseMoveEvent, mouseButton, isDown)
                } else if (currentMouseModel == MOUSE_MODEL_RELATIVE) {

                }
            }
        }

        checkMouseNeedHide()
    }

    open fun updateCursorPosAbsolute(absoluteX: Float, absoluteY: Float, mouseButton: Int, isDown: Boolean) = Unit

    open fun updateCursorPos(mouseMoveEvent: MouseMoveEvent, mouseButton: Int, isDown: Boolean) = Unit

    /**
     * 鼠标在当前屏幕中的百分比
     */
    open fun updateCursorPosPercent(xPercent: Float, yPercent: Float) = Unit

    open fun setMoseModel(mouseMode: Int) {
        currentMouseModel = mouseMode
    }

    /**
     * 鼠标单击事件
     * @param x，y 需要点击的坐标（当前屏幕中）
     */
    open fun onSingleTapUp(x: Float, y: Float) = Unit

    /**
     * 鼠标单击事件
     * @param x，y 需要点击的坐标（当前屏幕中）
     */
    open fun onSingleTapUpByPercent(xPercent: Float, yPercent: Float) = Unit

    /**
     * 移动鼠标到屏幕中心
     */
    fun moveMouseToScreenCenter() {


        localMousePointX = (gameRect.right - gameRect.left) / 2f
        localMousePointY = (gameRect.bottom - gameRect.top) / 2f

        updateCursorPosPercent(0.5f, 0.5f)
    }

    private var userControlInfoThreadPool: ScheduledExecutorService? =
        Executors.newScheduledThreadPool(1)

    /**
     * 用一个定时器去定时查询当前使用时间和金币余额
     */
    private fun startGetUseDetailInfo() {
        if (userControlInfoThreadPool != null) {
            userControlInfoThreadPool?.scheduleAtFixedRate({
                getUserControlInfo()
            }, 0, 1, TimeUnit.MINUTES)
        }
    }

    private fun stopGetUseDetailInfo() {
        if (userControlInfoThreadPool != null) {
            userControlInfoThreadPool?.shutdownNow()
            userControlInfoThreadPool = null
        }
    }

    /**
     * 获取用户信息
     */
    abstract fun getUserControlInfo()

    override fun onDestroyView() {
        super.onDestroyView()
        stopGetUseDetailInfo()
    }

    /**
     * 显示的区域
     */
    open fun setGameRect(left: Int, top: Int, right: Int, bottom: Int) {
        val isChange = gameRect.left != left || gameRect.top != top || gameRect.right != right || gameRect.bottom != bottom
        if (isChange) {
            gameRect.setGameRect(left, top, right, bottom)
            moveMouseToScreenCenter()
        }
    }

    fun sendMouseLeft(isDown: Boolean, motionEvent: MotionEvent? = null) {
        val gameRectLeft = gameRect.left
        val gameRectTop = gameRect.top
        val gameRectRight = gameRect.right
        val gameRectBottom = gameRect.bottom

        if (motionEvent == null) {
            val xPercent = (this.localMousePointX - gameRectLeft) / (gameRectRight - gameRectLeft)
            val yPercent = (this.localMousePointY - gameRectTop) / (gameRectBottom - gameRectTop)

            sendMouseLeft(isDown, xPercent, yPercent)
        } else {
            /**
             * 校验点击的区域是否在显示的区域
             */
            if ((motionEvent.x >= gameRectLeft && motionEvent.x <= gameRectRight) &&
                (motionEvent.y >= gameRectTop && motionEvent.y <= gameRectBottom)
            ) {
                sendMouseLeft(isDown, 0f, 0f)
            }
        }
    }

    fun sendMouseRight(isDown: Boolean, motionEvent: MotionEvent? = null) {
        val gameRectLeft = gameRect.left
        val gameRectTop = gameRect.top
        val gameRectRight = gameRect.right
        val gameRectBottom = gameRect.bottom

        if (motionEvent == null) {
            val xPercent = (this.localMousePointX - gameRectLeft) / (gameRectRight - gameRectLeft)
            val yPercent = (this.localMousePointY - gameRectTop) / (gameRectBottom - gameRectTop)

            sendMouseRight(isDown, xPercent, yPercent)
        } else {
            /**
             * 校验点击的区域是否在显示的区域
             */
            if ((motionEvent.x >= gameRectLeft && motionEvent.x <= gameRectRight) &&
                (motionEvent.y >= gameRectTop && motionEvent.y <= gameRectBottom)
            ) {
                val xPercent = (motionEvent.x - gameRectLeft) / (gameRectRight - gameRectLeft)
                val yPercent = (motionEvent.y - gameRectTop) / (gameRectBottom - gameRectTop)
                sendMouseRight(isDown, xPercent, yPercent)
            }
        }
    }

    fun sendMouseScroll(isDown: Boolean) {
        val gameRectLeft = gameRect.left
        val gameRectTop = gameRect.top
        val gameRectRight = gameRect.right
        val gameRectBottom = gameRect.bottom

        val xPercent = (this.localMousePointX - gameRectLeft) / (gameRectRight - gameRectLeft)
        val yPercent = (this.localMousePointY - gameRectTop) / (gameRectBottom - gameRectTop)

        sendMouseScroll(isDown, xPercent, yPercent)
    }

    abstract fun sendMouseLeft(isDown: Boolean, xPercent: Float, yPercent: Float)

    abstract fun sendMouseRight(isDown: Boolean, xPercent: Float, yPercent: Float)

    abstract fun sendMouseScroll(isDown: Boolean, xPercent: Float, yPercent: Float)

    /**
     * 发送鼠标滚动事件
     *
     * orientation 1 向上滚动   2 向下滚动
     */
    abstract fun sendMouseScroll(orientation: Int, isDown: Boolean)

    /**
     * 2023-12-07 17:13
     * 手柄模式，光标点击屏幕后在显示，在3秒没有点击屏幕时取消光标显示
     */
    open fun checkMouseNeedHide() = Unit

}

data class GameRect(
    var left: Int,
    var top: Int,
    var right: Int,
    var bottom: Int
) {
    fun setGameRect(left: Int, top: Int, right: Int, bottom: Int) {
        this.left = left
        this.top = top
        this.right = right
        this.bottom = bottom
    }
}

data class MouseMoveEvent(
    var localMousePointX: Float,
    var localMousePointY: Float,
    var absoluteX: Float,
    var absoluteY: Float,
    var xPercent: Float,
    var yPercent: Float
)
