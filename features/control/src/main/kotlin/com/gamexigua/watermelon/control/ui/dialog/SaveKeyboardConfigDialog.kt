package com.gamexigua.watermelon.control.ui.dialog

import android.annotation.SuppressLint
import android.content.Context
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.commit
import com.lxj.xpopup.XPopup
import com.lxj.xpopup.enums.PopupAnimation
import com.lxj.xpopup.impl.FullScreenPopupView
import com.gamexigua.watermelon.control.ui.fragment.SaveKeyboardConfigFragment
import com.gamexigua.watermelon.core.res.R as ResR

@SuppressLint("ViewConstructor")
class SaveKeyboardConfigDialog(context: Context, private val KeyboardName: String, private val keyboardConfig: String) :
    FullScreenPopupView(context) {

    private lateinit var fragment: SaveKeyboardConfigFragment

    override fun getImplLayoutId(): Int {
        return ResR.layout.dialog_frame_layout
    }

    override fun onCreate() {
        fragment = SaveKeyboardConfigFragment.newInstance(KeyboardName, keyboardConfig)
        fragment.setListener(object : DialogListener {
            override fun dialogDismiss() {
                dismiss()
            }
        })

        (context as FragmentActivity).supportFragmentManager.commit {
            replace(ResR.id.frame_layout, fragment)
            setReorderingAllowed(true)
            addToBackStack(SaveKeyboardConfigFragment::class.java.simpleName)
        }
    }

    override fun onDismiss() {
        (context as FragmentActivity)
            .supportFragmentManager
            .beginTransaction()
            .remove(fragment)
            .commitAllowingStateLoss()
    }

    companion object {
        fun show(context: Context, KeyboardName: String, keyboardConfig: String) {
            XPopup.Builder(context)
                .popupAnimation(PopupAnimation.NoAnimation)
                .dismissOnTouchOutside(false)
                .dismissOnBackPressed(false)
                .isViewMode(true)
                .hasNavigationBar(false)
                .hasStatusBar(true)
                .asCustom(SaveKeyboardConfigDialog(context, KeyboardName, keyboardConfig))
                .show()
        }
    }

    interface DialogListener {
        fun dialogDismiss()
    }
}