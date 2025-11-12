package com.gamexigua.watermelon.main.ui.dialog

import android.annotation.SuppressLint
import android.content.Context
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.commit
import com.lxj.xpopup.core.BottomPopupView
import com.gamexigua.watermelon.core.model.dispatch.DispatchQueueInfo
import com.gamexigua.watermelon.main.ui.queue.QueueFragment
import com.gamexigua.watermelon.core.res.R as ResR

@SuppressLint("ViewConstructor")
class QueueDialog(
    context: Context,
    private val dispatchQueueInfo: DispatchQueueInfo?
) : BottomPopupView(context) {

    private lateinit var queueFragment: QueueFragment

    override fun getImplLayoutId(): Int {
        return ResR.layout.dialog_frame_layout
    }

    override fun onCreate() {
        val layout = findViewById<FrameLayout>(ResR.id.frame_layout)
        layout.layoutParams = layout.layoutParams.apply {
            height = ViewGroup.LayoutParams.WRAP_CONTENT
        }

        queueFragment = QueueFragment.newInstance(dispatchQueueInfo)

        queueFragment.setDialogListener(object : QueueFragment.DialogListener {
            override fun dismissWith(dismissWith: () -> Unit) {
                this@QueueDialog.dismissWith(dismissWith)
            }
        })

        (context as FragmentActivity).supportFragmentManager.commit {
            replace(ResR.id.frame_layout, queueFragment)
            setReorderingAllowed(true)
            addToBackStack(QueueFragment::class.java.simpleName)
        }
    }

    fun updateQueueData(dispatchQueueInfo: DispatchQueueInfo?) {
        if (this::queueFragment.isInitialized) {
            queueFragment.updateQueueData(dispatchQueueInfo)
        }
    }

    override fun onDismiss() {
        // remove fragment
        (context as FragmentActivity)
            .supportFragmentManager
            .beginTransaction()
            .remove(queueFragment)
            .commitAllowingStateLoss()
    }
}