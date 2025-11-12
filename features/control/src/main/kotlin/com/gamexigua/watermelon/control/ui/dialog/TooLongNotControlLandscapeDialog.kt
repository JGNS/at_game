package com.gamexigua.watermelon.control.ui.dialog

import android.content.Context
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.blankj.utilcode.util.SpanUtils
import com.blankj.utilcode.util.ThreadUtils
import com.lxj.xpopup.XPopup
import com.lxj.xpopup.core.CenterPopupView
import com.lxj.xpopup.enums.PopupAnimation
import com.lxj.xpopup.util.XPopupUtils
import com.gamexigua.watermelon.control.R
import com.orhanobut.logger.Logger
import java.util.Timer
import java.util.TimerTask
import com.gamexigua.watermelon.core.res.R as ResR

class TooLongNotControlLandscapeDialog(
    context: Context,
    private val timeout: () -> Unit,
    private val userClick: () -> Unit,
) : CenterPopupView(context) {

    private lateinit var messageTextView: TextView

    private var time = 0
    private var MAX_TIME = 60

    private val timer by lazy { Timer() }
    private val timeTask by lazy {
        object : TimerTask() {
            override fun run() {
                time++
                if (time < MAX_TIME) {
                    ThreadUtils.getMainHandler().post {
                        SpanUtils.with(messageTextView)
                            .appendLine("系统检测您长时间没有操作")
                            .setForegroundColor(ContextCompat.getColor(context, ResR.color.white))
                            .append("${MAX_TIME - time}")
                            .setForegroundColor(ContextCompat.getColor(context, ResR.color.color_f9dd4a))
                            .append("秒后自动为您下机").setForegroundColor(ContextCompat.getColor(context, ResR.color.white))
                            .create()
                    }
                } else {
                    timer.cancel()
                    timeout()
                }
            }
        }
    }

    override fun getImplLayoutId(): Int {
        return R.layout.dialog_too_long_not_control
    }

    override fun onCreate() {
        messageTextView = findViewById(R.id.tv_content)
        findViewById<TextView>(R.id.btn_sure).setOnClickListener {
            dismissWith {
                userClick()
            }
        }
    }

    override fun getMaxWidth(): Int {
        return (XPopupUtils.getAppWidth(context) * 0.45).toInt()
    }

    override fun onShow() {
        super.onShow()
        // 开始计时器
        timer.schedule(timeTask, 0, 1000)
    }

    override fun onDismiss() {
        super.onDismiss()
        timeTask.cancel()
        timer.cancel()
    }

    companion object {
        fun show(
            context: Context,
            timeout: () -> Unit,
            userClick: () -> Unit
        ): TooLongNotControlLandscapeDialog {
            return XPopup.Builder(context)
                .popupAnimation(PopupAnimation.NoAnimation)
                .keepScreenOn(true)
                .hasStatusBar(false)
                .hasNavigationBar(false)
                .dismissOnTouchOutside(false)
                .dismissOnBackPressed(false)
                .asCustom(TooLongNotControlLandscapeDialog(context, timeout, userClick))
                .show() as TooLongNotControlLandscapeDialog
        }
    }
}
