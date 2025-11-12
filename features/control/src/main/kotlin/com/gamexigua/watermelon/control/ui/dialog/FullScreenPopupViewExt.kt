package com.gamexigua.watermelon.control.ui.dialog

import android.content.Context
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import com.lxj.xpopup.impl.FullScreenPopupView
import com.orhanobut.logger.Logger

open class FullScreenPopupViewExt(context: Context) : FullScreenPopupView(context), ViewModelStoreOwner {

    override val viewModelStore: ViewModelStore = ViewModelStore()

    init {
        lifecycle.addObserver(object : LifecycleEventObserver {
            override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
                if (event == Lifecycle.Event.ON_DESTROY) {
                    viewModelStore.clear()
                    lifecycle.removeObserver(this)
                }
            }
        })
    }
}