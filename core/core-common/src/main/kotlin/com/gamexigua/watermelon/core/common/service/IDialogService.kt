package com.gamexigua.watermelon.core.common.service

import android.content.Context
import com.alibaba.android.arouter.facade.template.IProvider
import com.gamexigua.watermelon.core.model.dispatch.DispatchQueueInfo
import com.gamexigua.watermelon.core.model.pay.PayEntranceAppBean

interface IDialogService : IProvider {

    fun showQueueDialog(context: Context, dispatchQueueInfo: DispatchQueueInfo?)

    fun updateQueueData(dispatchQueueInfo: DispatchQueueInfo?)

    fun dismissQueueDialog()

}