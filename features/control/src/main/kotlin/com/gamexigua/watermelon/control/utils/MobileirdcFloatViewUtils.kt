package com.gamexigua.watermelon.control.utils

import android.annotation.SuppressLint
import android.content.Context
import android.util.DisplayMetrics
import android.view.*
import android.view.animation.DecelerateInterpolator
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import com.blankj.utilcode.constant.MemoryConstants
import com.blankj.utilcode.util.NetworkUtils
import com.blankj.utilcode.util.ScreenUtils
import com.blankj.utilcode.util.TouchUtils
import com.gamexigua.watermelon.control.R
import com.orhanobut.logger.Logger
import com.gamexigua.watermelon.core.res.R as ResR

/**
 * 游戏界面悬浮按钮容器
 */
@SuppressLint("NewApi")
class MobileirdcFloatViewUtils(
    private val context: Context,
    private val rootView: ViewGroup,
    private var mobileirdcFloatViewUtilsListener: MobileirdcFloatViewUtilsListener? = null,
) {

    private val floatView: View by lazy {
        LayoutInflater.from(context).inflate(R.layout.layout_float_view_mobileirdc, null)
    }

    private lateinit var controlButton: ViewGroup
    private lateinit var rightArea: ViewGroup
    private lateinit var rttShowArea: ViewGroup
    private lateinit var imageViewFloatView: ImageView

    private lateinit var tvFloatFps: TextView
    private lateinit var tvFloatTimeoutUtil: TextView
    private lateinit var tvFloatTimeout: TextView
    private lateinit var layoutFloatTimeout: View
    private lateinit var signalStrength: ImageView

    private lateinit var layoutSetting: View
    private lateinit var layoutKeyboard: View
    private lateinit var layoutArchive: View //存档按钮
    private lateinit var layoutRepair: View //修复按钮
    private lateinit var layoutHangUp: View // 挂机按钮
    private lateinit var textViewFps: TextView
    private lateinit var viewLine1: View
    private lateinit var viewLine2: View
    private lateinit var viewLine3: View
    private lateinit var viewLine4: View
    private lateinit var viewLine5: View
    private lateinit var viewLine6: View

    /**
     * 是否显示了悬浮窗的菜单按钮
     */
    private var showFloatViewMenu = true
    private var lastNetworkDelayMsLevel = 0

    private var onFloatViewInitSuccess = false

    /**
     * 添加View
     */
    fun init() {
        val layoutParams = ViewGroup.MarginLayoutParams(
            ConstraintLayout.LayoutParams.WRAP_CONTENT,
            ConstraintLayout.LayoutParams.WRAP_CONTENT
        )
        controlButton = floatView.findViewById(R.id.control_button)
        rightArea = floatView.findViewById(R.id.right_area)
        rttShowArea = floatView.findViewById(R.id.rtt_show_area)


        layoutFloatTimeout = floatView.findViewById(R.id.layout_delay)
        signalStrength = floatView.findViewById(R.id.signal_strength) //信号图标

        tvFloatFps = floatView.findViewById(R.id.tv_fps)
        tvFloatTimeout = floatView.findViewById(R.id.tv_float_timeout)
        tvFloatTimeoutUtil = floatView.findViewById(R.id.tv_float_timeout_util)

        imageViewFloatView = floatView.findViewById(R.id.control_button_icon)

        layoutSetting = floatView.findViewById(R.id.layout_setting)
        layoutKeyboard = floatView.findViewById(R.id.layout_float_view_keyboard)
        layoutArchive = floatView.findViewById(R.id.layout_archive)

        textViewFps = floatView.findViewById(R.id.text_view_fps)
        layoutRepair = floatView.findViewById(R.id.layout_repair)
        layoutHangUp = floatView.findViewById(R.id.layout_hang_up)

        viewLine1 = floatView.findViewById(R.id.view_line_1)
        viewLine2 = floatView.findViewById(R.id.view_line_2)
        viewLine3 = floatView.findViewById(R.id.view_line_3)
        viewLine4 = floatView.findViewById(R.id.view_line_4)
        viewLine5 = floatView.findViewById(R.id.view_line_5)
        viewLine6 = floatView.findViewById(R.id.view_line_6)

        setItemSettingVisible(true)
        setItemKeyboardVisible(false)
        setItemArchiveVisible(false)
        setItemRepairVisible(false)
        setItemHangUpVisible(false)

        rootView.addView(floatView, layoutParams)
        floatView.viewTreeObserver.addOnGlobalLayoutListener(mOnGlobalLayoutListener)

        // 默认隐藏除返回其余的按钮
        layoutArchive.visibility = View.GONE

        setChildViewTouch(controlButton)
        setChildViewTouch(rttShowArea)
        setChildViewTouch(rightArea)
        setChildViewTouch(floatView.findViewById(R.id.layout_back))

        setChildViewTouch(layoutSetting)
        setChildViewTouch(layoutKeyboard)
        setChildViewTouch(layoutArchive)
        setChildViewTouch(layoutRepair)
        setChildViewTouch(layoutHangUp)

        setFpsText(0, 0L)
        setCurrentNetworkDelayMs(0)
    }

    fun setItemRepairVisible(isVisible: Boolean) {
        layoutRepair.visibility = if (isVisible) {
            View.VISIBLE
        } else {
            View.GONE
        }
        viewLine1.visibility = if (isVisible) {
            View.VISIBLE
        } else {
            View.GONE
        }
    }

    fun setItemSettingVisible(isVisible: Boolean) {
        layoutSetting.visibility = if (isVisible) {
            View.VISIBLE
        } else {
            View.GONE
        }
        viewLine2.visibility = if (isVisible) {
            View.VISIBLE
        } else {
            View.GONE
        }
    }

    fun setItemKeyboardVisible(isVisible: Boolean) {
        layoutKeyboard.visibility = if (isVisible) {
            View.VISIBLE
        } else {
            View.GONE
        }
        viewLine3.visibility = if (isVisible) {
            View.VISIBLE
        } else {
            View.GONE
        }
    }

    fun setItemArchiveVisible(isVisible: Boolean) {
        layoutArchive.visibility = if (isVisible) {
            View.VISIBLE
        } else {
            View.GONE
        }
        viewLine4.visibility = if (isVisible) {
            View.VISIBLE
        } else {
            View.GONE
        }
    }

    fun setItemHangUpVisible(isVisible: Boolean) {
        if (isVisible) {
            layoutHangUp.visibility = View.VISIBLE
            viewLine6.visibility = View.VISIBLE
        } else {
            layoutHangUp.visibility = View.GONE
            viewLine6.visibility = View.GONE
        }
    }

    private val mOnGlobalLayoutListener = ViewTreeObserver.OnGlobalLayoutListener {
        onFloatViewInitSuccess = true
        val tag = floatView.tag
        val floatingTypeViewWidth = floatView.width
        if (tag == null) {
            floatView.x = getMaxX() - floatingTypeViewWidth
            floatView.y = getMaxY() * 0.15f
            // 说明是第一次
            floatView.tag = floatingTypeViewWidth
        } else {
            if (floatingTypeViewWidth != tag) {
                floatView.tag = floatingTypeViewWidth
                // 变化view
                stick2HorizontalSide(floatView, floatingTypeViewWidth, getMaxX().toInt())
            }
        }
    }

    private fun setChildViewTouch(view: View) {
        TouchUtils.setOnTouchListener(view, object : TouchUtils.OnTouchUtilsListener() {

            var floatingTypeViewWidth = 0
            var floatingTypeViewHeight = 0
            var downloadTime: Long = 0

            override fun onDown(view: View, x: Int, y: Int, event: MotionEvent?): Boolean {
                floatingTypeViewWidth = floatView.width
                floatingTypeViewHeight = floatView.height
                downloadTime = System.currentTimeMillis()

                return true
            }

            override fun onMove(
                view: View,
                direction: Int,
                x: Int,
                y: Int,
                dx: Int,
                dy: Int,
                totalX: Int,
                totalY: Int,
                event: MotionEvent?,
            ): Boolean {
                if (dx != 0 || dy != 0) {
                    /**
                     * 防止View x坐标会移出屏幕左右坐标点
                     */
                    floatView.x = getMinX().coerceAtLeast((floatView.x + dx))
                        .coerceAtMost((getMaxX() - floatingTypeViewWidth))
                    /**
                     * 防止View y坐标会移出屏幕上下坐标点
                     */
                    floatView.y = getMinY().coerceAtLeast(floatView.y + dy)
                        .coerceAtMost(getMaxY() - floatingTypeViewHeight)
                }
                return true
            }

            override fun onStop(
                view: View,
                direction: Int,
                x: Int,
                y: Int,
                totalX: Int,
                totalY: Int,
                vx: Int,
                vy: Int,
                event: MotionEvent?,
            ): Boolean {
                if (System.currentTimeMillis() - downloadTime <= 200) {
                    onClick(view)
                } else {
                    stick2HorizontalSide(floatView, floatingTypeViewWidth, getMaxX().toInt())
                }
                return true
            }
        })
    }

    private fun stick2HorizontalSide(view: View, viewWidth: Int, rootViewWidth: Int) {
        val landscape = ScreenUtils.isLandscape()

        /**
         * 修复跳转微信或者支付宝支付，会切换横竖屏的问题，所以在横屏的情况下，才允许执行
         */
        if (landscape) {
            val tox = if (view.x + viewWidth / 2 > rootViewWidth / 2f) {
                rootViewWidth - viewWidth
            } else {
                getMinX()
            }

            view.animate()
                .setInterpolator(DecelerateInterpolator())
                .translationX(tox.toFloat())
                .setDuration(100)
                .withEndAction {
                    if (showFloatViewMenu) {
                        setMenuCloseButtonState(tox == 0)
                    } else {
                    }
                }
                .start()
        }
    }

    fun release() {
        floatView.viewTreeObserver.removeOnGlobalLayoutListener(mOnGlobalLayoutListener)
    }

    private fun onClick(view: View) {
        when (view.id) {
            R.id.control_button -> {
                spreadFloatView()
            }

            R.id.rtt_show_area -> {
                spreadFloatView()
            }

            R.id.layout_back -> {
                mobileirdcFloatViewUtilsListener?.leaveTemporarily()
            }

            R.id.layout_setting -> {
                mobileirdcFloatViewUtilsListener?.setting()
                hideRightArea()
            }

            R.id.layout_float_view_keyboard -> {
                mobileirdcFloatViewUtilsListener?.keyboard()
                hideRightArea()
            }

            R.id.layout_archive -> {
                mobileirdcFloatViewUtilsListener?.archive()
                hideRightArea()
            }

            R.id.layout_repair -> {//修复游戏
                hideRightArea()
                mobileirdcFloatViewUtilsListener?.repair(context)
            }

            R.id.layout_hang_up -> {
                // 挂机按钮
                hideRightArea()
                mobileirdcFloatViewUtilsListener?.hangUp()
            }
        }
    }

    private fun hideRightArea() {
        showFloatViewMenu = true
        imageViewFloatView.setImageResource(ResR.mipmap.icon_suspension_open_bg)
        rightArea.visibility = View.GONE
    }

    private fun spreadFloatView() {
        if (showFloatViewMenu) {
            setMenuCloseButtonState(floatView.x <= 10)
            rightArea.visibility = View.VISIBLE
            imageViewFloatView.setImageResource(ResR.mipmap.icon_suspension_stop_bg)
            showFloatViewMenu = false
        } else {
            imageViewFloatView.setImageResource(ResR.mipmap.icon_suspension_open_bg)
            showFloatViewMenu = true
            rightArea.visibility = View.GONE
        }
    }

    /**
     * 是否是处于屏幕右边
     */
    private fun changeImageViewSource(isLeft: Boolean) {
        if (isLeft) {
            imageViewFloatView.setImageResource(ResR.mipmap.icon_suspension_open_bg)
        } else {
            imageViewFloatView.setImageResource(ResR.mipmap.icon_suspension_stop_bg)
        }
    }

    private fun setMenuCloseButtonState(currentPositionIsLeft: Boolean) {
        if (currentPositionIsLeft) {
            rightArea.visibility = View.VISIBLE
        } else {
            rightArea.visibility = View.GONE
        }
    }


    fun setCurrentNetworkDelayMs(googCurrentDelayMs: Int) {
        tvFloatTimeout.text = "$googCurrentDelayMs"
        val currentNetworkDelayMsLevel = when {
            googCurrentDelayMs in 0..30 -> {
                1
            }

            googCurrentDelayMs in 31..50 -> {
                2
            }

            googCurrentDelayMs in 51..100 -> {
                3
            }

            else -> {
                4
            }
        }

        if (lastNetworkDelayMsLevel != currentNetworkDelayMsLevel) {
            lastNetworkDelayMsLevel = currentNetworkDelayMsLevel
            when (currentNetworkDelayMsLevel) {
                1 -> {
                    tvFloatTimeout.setTextColor(ContextCompat.getColor(context, ResR.color.color_00D38E))
                    tvFloatTimeoutUtil.setTextColor(ContextCompat.getColor(context, ResR.color.color_00D38E))
                    if (isWifi()) {
                        signalStrength.setBackgroundResource(ResR.mipmap.wifi_signal_strength_third)
                    } else {
                        signalStrength.setBackgroundResource(ResR.mipmap.mobile_signal_strength_third)
                    }
                }

                2 -> {
                    tvFloatTimeout.setTextColor(ContextCompat.getColor(context, ResR.color.color_F7DC00))
                    tvFloatTimeoutUtil.setTextColor(ContextCompat.getColor(context, ResR.color.color_F7DC00))
                    if (isWifi()) {
                        signalStrength.setBackgroundResource(ResR.mipmap.wifi_signal_strength_second)
                    } else {
                        signalStrength.setBackgroundResource(ResR.mipmap.mobile_signal_strength_second)
                    }
                }

                3 -> {
                    tvFloatTimeout.setTextColor(ContextCompat.getColor(context, ResR.color.color_F7DC00))
                    tvFloatTimeoutUtil.setTextColor(ContextCompat.getColor(context, ResR.color.color_F7DC00))
                    if (isWifi()) {
                        signalStrength.setBackgroundResource(ResR.mipmap.wifi_signal_strength_second)
                    } else {
                        signalStrength.setBackgroundResource(ResR.mipmap.mobile_signal_strength_second)
                    }
                }

                4 -> {
                    tvFloatTimeout.setTextColor(ContextCompat.getColor(context, ResR.color.color_FF2D2D))
                    tvFloatTimeoutUtil.setTextColor(ContextCompat.getColor(context, ResR.color.color_FF2D2D))
                    if (isWifi()) {
                        signalStrength.setBackgroundResource(ResR.mipmap.wifi_signal_strength_first)
                    } else {
                        signalStrength.setBackgroundResource(ResR.mipmap.mobile_signal_strength_first)
                    }
                }
            }
        }
    }


    fun setFpsText(fps: Int, bytesReceivedOnLine: Long) {
        val memorySize = byte2FitMemorySize(bytesReceivedOnLine)
        textViewFps.text = "${fps}FPS\n${memorySize}"
    }

    interface MobileirdcFloatViewUtilsListener {
        fun leaveTemporarily()

        fun setting()

        fun keyboard()

        fun archive()

        fun hangUp()

        fun repair(context: Context)
    }

    /**
     * 获取 x 的初始值，写该方法是为了拓展存在刘海屏的问题
     */
    private fun getMinX(): Float {
        if (parentMinX == -1.0f) {
            parentMinX = 0.0f
        }
        return parentMinX
    }

    /**
     * 获取 x 的初始值，写该方法是为了拓展存在刘海屏的问题
     */
    private fun getMinY(): Float {
        if (parentMinY == -1.0f) {
            parentMinY = 0.0f
        }
        return parentMinY
    }

    /**
     * 获取 x 的最大值，写该方法是为了拓展存在刘海屏的问题
     */
    private fun getMaxX(): Float {
        if (parentMaxX == -1.0f) {
            val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            val defaultDisplay = windowManager.defaultDisplay
            val displayMetrics = DisplayMetrics()
            defaultDisplay.getRealMetrics(displayMetrics)
            val widthPixels = displayMetrics.widthPixels
            parentMaxX = widthPixels.toFloat()
        }
        return parentMaxX
    }

    /**
     * 获取 x 的最大值，写该方法是为了拓展存在刘海屏的问题
     */
    private fun getMaxY(): Float {
        if (parentMaxY == -1.0f) {
            val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            val defaultDisplay = windowManager.defaultDisplay
            val displayMetrics = DisplayMetrics()
            defaultDisplay.getRealMetrics(displayMetrics)
            val heightPixels = displayMetrics.heightPixels
            parentMaxY = heightPixels.toFloat()
        }
        return parentMaxY
    }

    var parentMaxX = -1.0f
    var parentMaxY = -1.0f
    var parentMinX = -1.0f
    var parentMinY = -1.0f

    fun setParentPoint(minX: Float, minY: Float, maxX: Float, maxY: Float) {
        parentMaxX = maxX
        parentMaxY = maxY
        parentMinX = minX
        parentMinY = minY
        stick2HorizontalSide(floatView, floatView.width, parentMaxX.toInt())
    }

    @SuppressLint("MissingPermission")
    private fun isWifi(): Boolean {
        val networkType = NetworkUtils.getNetworkType()
        return networkType == NetworkUtils.NetworkType.NETWORK_WIFI
    }

    private fun byte2FitMemorySize(byteSize: Long): String {
        return if (byteSize < 0) {
            "shouldn't be less than zero!"
        } else if (byteSize < MemoryConstants.KB) {
            String.format("%.1f B", byteSize.toDouble())
        } else if (byteSize < MemoryConstants.MB) {
            String.format("%.1f KB", byteSize.toDouble() / MemoryConstants.KB)
        } else if (byteSize < MemoryConstants.GB) {
            String.format("%.1f MB", byteSize.toDouble() / MemoryConstants.MB)
        } else {
            String.format("%.1f GB", byteSize.toDouble() / MemoryConstants.GB)
        }
    }
}