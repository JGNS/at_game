package com.gamexigua.watermelon.main.ui.setting.logout

import android.graphics.Color
import android.os.Bundle
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.ForegroundColorSpan
import android.text.style.UnderlineSpan
import android.view.View
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.hjq.toast.Toaster
import com.gamexigua.watermelon.core.base.ui.activity.BaseActivity
import com.gamexigua.watermelon.core.base.utils.BarUtils
import com.gamexigua.watermelon.core.common.constant.toFeedbackPage
import com.gamexigua.watermelon.core.common.manage.UserManager
import com.gamexigua.watermelon.main.databinding.ActivityAccountCancelResultBinding
import com.gamexigua.watermelon.main.ui.setting.AccountCancelViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import com.gamexigua.watermelon.core.res.R as ResR

/**
 * 账号注销结果页面
 */
@AndroidEntryPoint
class AccountCancelResultActivity : BaseActivity<ActivityAccountCancelResultBinding>() {

    private val viewModel by viewModels<AccountCancelViewModel>()

    override fun initView(savedInstanceState: Bundle?) {
        BarUtils.addMarginTopEqualStatusBarHeight(this, binding.toolbar)
        BarUtils.setStatusBarLightMode(this, true)

        binding.toolbarBack.setOnClickListener {
            finish()
        }

        val style = SpannableStringBuilder()
        val s = "如需帮助？ 请联系客服"
        style.append(s)
        style.setSpan(
            MyClickableSpan(),
            s.length - 2,
            s.length,
            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        val foregroundColorSpan = ForegroundColorSpan(Color.parseColor("#5079F5"))
        style.setSpan(foregroundColorSpan, s.length - 2, s.length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        val underlineSpan = UnderlineSpan()
        style.setSpan(underlineSpan, s.length - 2, s.length, Spannable.SPAN_EXCLUSIVE_INCLUSIVE)
        binding.cancelAccountSubmittedTipsSecond.movementMethod = LinkMovementMethod.getInstance()
        binding.cancelAccountSubmittedTipsSecond.text = style

        val phone = UserManager.getUserInfo()?.phone
        binding.cancelAccountSubmittedTipsFirst.text = getString(ResR.string.cancel_account_submitted_tips_first, phone)

        binding.gotIt.setOnClickListener {
            finish()
        }

        binding.withdrawalOfApplication.setOnClickListener {
            showLoading()
            // 撤回申请
            lifecycleScope.launch {
                viewModel.cancellationCancel().collect { result ->
                    dismissLoading()
                    if (result) {
                        finish()
                    } else {
                        Toaster.show(getString(ResR.string.withdraw_cancellation_application_failed))
                    }
                }
            }
        }
    }

    inner class MyClickableSpan : ClickableSpan() {
        override fun onClick(widget: View) {
            toFeedbackPage()
        }

        override fun updateDrawState(ds: TextPaint) {
            ds.isUnderlineText = false
        }
    }
}