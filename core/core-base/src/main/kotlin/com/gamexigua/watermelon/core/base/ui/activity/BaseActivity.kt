package com.gamexigua.watermelon.core.base.ui.activity

import android.content.res.Configuration
import android.content.res.Resources
import android.os.Bundle
import android.view.Gravity
import android.widget.ImageView
import androidx.lifecycle.Lifecycle
import androidx.viewbinding.ViewBinding
import com.bumptech.glide.Glide
import com.hjq.window.EasyWindow
import com.hjq.window.draggable.SpringBackDraggable
import com.gamexigua.watermelon.core.base.utils.SuspensionWindowConfig
import com.gamexigua.watermelon.core.common.constant.PayEntranceType
import com.gamexigua.watermelon.core.common.constant.toWebPage
import com.gamexigua.watermelon.core.model.pay.PayEntranceAppBean
import com.gamexigua.watermelon.core.res.R
import dagger.hilt.android.internal.ThreadUtil
import me.jessyan.autosize.AutoSizeCompat
import me.jessyan.autosize.utils.AutoSizeUtils

abstract class BaseActivity<VB : ViewBinding> : BaseEventActivity<VB>() {

    override fun getResources(): Resources {
        if (ThreadUtil.isMainThread()) {
            if (super.getResources().configuration.orientation == Configuration.ORIENTATION_PORTRAIT) {
                AutoSizeCompat.autoConvertDensityOfGlobal(super.getResources())
            }
        }
        return super.getResources()
    }

    fun dp2px(dpValue: Float): Int {
        return AutoSizeUtils.dp2px(this, dpValue)
    }

    fun px2dp(pxValue: Float): Int {
        // px 转 dp
        val scale = resources.displayMetrics.density
        return (pxValue / scale + 0.5f).toInt()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 设置广告位悬浮球

//        setFlotBallAd(SuspensionWindowConfig.payEntranceAppBean)
    }

    /**
     * 设置悬浮球
     */
    fun setFlotBallAd(payEntranceAppBean: PayEntranceAppBean?) {
        if (payEntranceAppBean == null) {
            return
        }

        if (!showFlotBallAd()) {
            return
        }

        if (!SuspensionWindowConfig.showActivityFloatAd) {
            return
        }

        SuspensionWindowConfig.payEntranceAppBean = payEntranceAppBean

        val springBackDraggable = SpringBackDraggable(SpringBackDraggable.ORIENTATION_HORIZONTAL)


        EasyWindow.with(this)
            .setTag(SuspensionWindowConfig.TAG)
            .setContentView(R.layout.view_floating_toast)
            .setGravity(Gravity.END or Gravity.BOTTOM)
            .setYOffset(dp2px(100f))
            .setDraggable(springBackDraggable)
            .setOnClickListener(R.id.float_close) { _, _ ->
                EasyWindow.cancelByTag(SuspensionWindowConfig.TAG)
                SuspensionWindowConfig.showActivityFloatAd = false
            }
            .setOnClickListener(R.id.image_view) { _, _ ->
                // 跳转支付页面

                when (payEntranceAppBean.payKind) {
                    PayEntranceType.WEB -> {
                        toWebPage(payEntranceAppBean)
                    }
                }
            }
            .setOnWindowLifecycle(object : EasyWindow.OnWindowLifecycle {
                override fun onWindowShow(window: EasyWindow<*>) {
                    val imageView = window.findViewById<ImageView>(R.id.image_view)
                    Glide.with(imageView)
                        .load(payEntranceAppBean.url)
                        .into(imageView)
                }

                override fun onWindowCancel(window: EasyWindow<*>) {
                    super.onWindowCancel(window)
                    val currentState = lifecycle.currentState
                    if (currentState != Lifecycle.State.DESTROYED) {
                        val imageView = window.findViewById<ImageView>(R.id.image_view)
                        Glide.with(imageView).clear(imageView)
                    }
                }
            })
            .show()
    }

    /**
     * 当前activity是否显示悬浮球
     */
    open fun showFlotBallAd(): Boolean {
        return true
    }
}