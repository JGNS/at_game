package com.gamexigua.watermelon.main.ui.dialog

import android.content.Context
import android.view.Gravity
import androidx.core.content.ContextCompat
import com.lxj.xpopup.XPopup
import com.lxj.xpopup.core.CenterPopupView
import com.lxj.xpopup.enums.PopupAnimation
import com.gamexigua.watermelon.core.base.utils.SizeUtils
import com.gamexigua.watermelon.main.R
import com.gamexigua.watermelon.main.databinding.DialogQueueQuitStayBinding
import com.noober.background.drawable.DrawableCreator
import com.gamexigua.watermelon.core.res.R as ResR

/**
 * 排队退出挽留弹窗
 */
class QueueQuitStayDialog(context: Context) : CenterPopupView(context) {

    private lateinit var binding: DialogQueueQuitStayBinding
    private var quitQueue: (() -> Unit)? = null
    private var userFastQueue: (() -> Unit?)? = null

    override fun getImplLayoutId(): Int {
        return R.layout.dialog_queue_quit_stay
    }

    override fun onCreate() {
        binding = DialogQueueQuitStayBinding.bind(popupImplView)

        binding.dialogRootLayout.apply {
            val radius = SizeUtils.dp2Px(context, 12)
            val solidColor = ContextCompat.getColor(context, ResR.color.white)
            background = DrawableCreator.Builder()
                .setCornersRadius(radius.toFloat())
                .setSolidColor(solidColor)
                .build()
        }

        binding.ivCloseDialog.setOnClickListener {
            dismiss()
        }

        binding.tvTitle.apply {
            text = "使用秒进卡可以更快进入游戏哦"
            setTextColor(ContextCompat.getColor(context, ResR.color.color_3c))
            textSize = 17f
            gravity = Gravity.CENTER
        }

        binding.tvMessage.apply {
            text = "平台游戏24小时无限使用"
            setTextColor(ContextCompat.getColor(context, ResR.color.color_87))
            textSize = 12f
            gravity = Gravity.CENTER
        }

        binding.btnCancel.apply {
            val radius = SizeUtils.dp2Px(context, 19)
            val strokeWidth = SizeUtils.dp2Px(context, 1)
            val solidColor = ContextCompat.getColor(context, ResR.color.white)
            val strokeColor = ContextCompat.getColor(context, ResR.color.color_9e)
            background = DrawableCreator.Builder()
                .setCornersRadius(radius.toFloat())
                .setSolidColor(solidColor)
                .setStrokeColor(strokeColor)
                .setStrokeWidth(strokeWidth.toFloat())
                .build()

            text = "退出排队"
            textSize = 12f
            setTextColor(ContextCompat.getColor(context, ResR.color.color_35))
            gravity = Gravity.CENTER

            setOnClickListener {
                dismissWith {
                    quitQueue?.invoke()
                }
            }
        }

        binding.btnUserCard.apply {
            val radius = SizeUtils.dp2Px(context, 19)
            val solidColor = ContextCompat.getColor(context, ResR.color.color_f9dd4a)
            background = DrawableCreator.Builder()
                .setCornersRadius(radius.toFloat())
                .setSolidColor(solidColor)
                .build()

            setTextColor(ContextCompat.getColor(context, ResR.color.color_0d))
            text = "立即使用"
            textSize = 12f
            gravity = Gravity.CENTER

            setOnClickListener {
                dismissWith {
                    userFastQueue?.invoke()
                }
            }
        }
    }

    fun setButtonClickListener(quitQueue: () -> Unit, userFastQueue: () -> Unit) {
        this.quitQueue = quitQueue
        this.userFastQueue = userFastQueue
    }

    companion object {
        fun show(context: Context): QueueQuitStayDialog {
            return XPopup.Builder(context)
                .popupAnimation(PopupAnimation.NoAnimation)
                .dismissOnTouchOutside(false)
                .dismissOnBackPressed(false)
                .hasNavigationBar(true)
                .isLightNavigationBar(false)
                .asCustom(QueueQuitStayDialog(context))
                .show() as QueueQuitStayDialog
        }
    }
}