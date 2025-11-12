package com.gamexigua.watermelon.core.base.ui.activity

import androidx.viewbinding.ViewBinding
import com.gamexigua.watermelon.core.common.provider.DialogServiceProvider
import com.gamexigua.watermelon.core.model.dispatch.DispatchQueueInfo

/**
 * 用来显示dialog的通用
 */
abstract class BaseDialogActivity<VB : ViewBinding> : BaseBindingActivity<VB>() {

    fun showQueueDialog(dispatchQueueInfo: DispatchQueueInfo?) {
        DialogServiceProvider.showQueueDialog(this, dispatchQueueInfo)
    }
}