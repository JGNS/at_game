package com.gamexigua.watermelon.core.common.provider

import android.content.Context
import androidx.annotation.Keep
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.launcher.ARouter
import com.gamexigua.watermelon.core.common.constant.MAIN_SERVICE_HOME
import com.gamexigua.watermelon.core.common.service.IMainService
import com.gamexigua.watermelon.core.model.pay.PayEntranceAppBean

@Keep
object MainServiceProvider {

    @Autowired(name = MAIN_SERVICE_HOME)
    lateinit var mainService: IMainService

    init {
        ARouter.getInstance().inject(this)
    }

    /**
     * 跳转主页
     * @param context
     * @param index tab位置
     */
    fun toMain(context: Context) {
        mainService.toMain(context)
    }

    fun showPayWebBottomDialog(
        context: Context,
        payEntranceAppBean: PayEntranceAppBean,
        dismiss: () -> Unit,
        buySuccess: () -> Unit,
        infoCallback: (info: String) -> Unit
    ) {
        mainService.showPayWebBottomDialog(context, payEntranceAppBean, dismiss, buySuccess, infoCallback)
    }

    fun dismissPayWebBottomDialog() {
        mainService.dismissPayWebBottomDialog()
    }

    fun showAuthenticationDialog(context: Context) {
        mainService.showAuthenticationDialog(context)
    }
}