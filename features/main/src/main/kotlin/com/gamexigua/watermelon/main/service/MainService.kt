package com.gamexigua.watermelon.main.service

import android.content.Context
import android.content.Intent
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gamexigua.watermelon.core.common.constant.MAIN_ACTIVITY_HOME
import com.gamexigua.watermelon.core.common.constant.MAIN_SERVICE_HOME
import com.gamexigua.watermelon.core.common.constant.PayWebDialogListener
import com.gamexigua.watermelon.core.common.service.IMainService
import com.gamexigua.watermelon.core.model.pay.PayEntranceAppBean
import com.gamexigua.watermelon.main.ui.dialog.AuthenticationDialog
import com.gamexigua.watermelon.main.ui.dialog.PayWebBottomDialog

@Route(path = MAIN_SERVICE_HOME)
class MainService : IMainService {

    private var payWebBottomDialog: PayWebBottomDialog? = null

    override fun toMain(context: Context) {
        ARouter.getInstance()
            .build(MAIN_ACTIVITY_HOME)
            .withFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
            .navigation(context)
    }

    override fun showPayWebBottomDialog(
        context: Context,
        payEntranceAppBean: PayEntranceAppBean,
        dismiss: () -> Unit,
        buySuccess: () -> Unit,
        infoCallback: (info: String) -> Unit,
    ) {
        payWebBottomDialog = PayWebBottomDialog.showPayDialog(context, payEntranceAppBean, object : PayWebDialogListener() {
            override fun closeDialog() {
                dismiss.invoke()
                payWebBottomDialog = null
            }

            override fun buySuccess() {
                buySuccess.invoke()
                payWebBottomDialog = null
            }

            override fun info(info: String) {
                infoCallback.invoke(info)
                payWebBottomDialog = null
            }
        })
    }

    override fun dismissPayWebBottomDialog() {
        payWebBottomDialog?.dismiss()
        payWebBottomDialog = null
    }

    override fun showAuthenticationDialog(context: Context) {
        AuthenticationDialog.show(context, onDismiss = {
        })
    }

    override fun init(context: Context?) {
    }
}