package com.gamexigua.watermelon.core.common.provider

import android.content.Context
import androidx.annotation.Keep
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.launcher.ARouter
import com.gamexigua.watermelon.core.common.constant.DIALOG_SERVICE
import com.gamexigua.watermelon.core.common.constant.MAIN_SERVICE_HOME
import com.gamexigua.watermelon.core.common.service.IDialogService
import com.gamexigua.watermelon.core.common.service.IMainService
import com.gamexigua.watermelon.core.model.dispatch.DispatchQueueInfo
import com.gamexigua.watermelon.core.model.pay.PayEntranceAppBean

@Keep
object DialogServiceProvider {

    @Autowired(name = DIALOG_SERVICE)
    lateinit var dialogService: IDialogService

    init {
        ARouter.getInstance().inject(this)
    }

    /**
     * 跳转主页
     * @param context
     * @param index tab位置
     */
    fun showQueueDialog(context: Context, dispatchQueueInfo: DispatchQueueInfo?) {
        dialogService.showQueueDialog(context, dispatchQueueInfo)
    }

    fun updateQueueData(dispatchQueueInfo: DispatchQueueInfo?) {
        dialogService.updateQueueData(dispatchQueueInfo)
    }

    fun dismissQueueDialog() {
        dialogService.dismissQueueDialog()
    }
}