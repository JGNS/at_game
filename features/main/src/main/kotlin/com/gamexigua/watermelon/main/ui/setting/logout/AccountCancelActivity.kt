package com.gamexigua.watermelon.main.ui.setting.logout

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.hjq.toast.Toaster
import com.gamexigua.watermelon.core.base.ui.activity.BaseActivity
import com.gamexigua.watermelon.core.base.utils.BarUtils
import com.gamexigua.watermelon.core.common.constant.AppConstant
import com.gamexigua.watermelon.core.res.R
import com.gamexigua.watermelon.main.databinding.ActivityAccountCancelBinding
import com.gamexigua.watermelon.main.ui.setting.AccountCancelViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/**
 * 账号注销页面
 */
@AndroidEntryPoint
class AccountCancelActivity : BaseActivity<ActivityAccountCancelBinding>() {

    private val viewModel by viewModels<AccountCancelViewModel>()

    override fun initView(savedInstanceState: Bundle?) {
        BarUtils.addMarginTopEqualStatusBarHeight(this, binding.toolbar)
        BarUtils.setStatusBarLightMode(this, true)

        binding.toolbarBack.setOnClickListener {
            finish()
        }
        binding.cancelTitle.text = getString(R.string.cancel_account_submit_tips_first, AppConstant.AppName)
        binding.cancel.setOnClickListener {
            finish()
        }

        binding.confirmCancelAccount.setOnClickListener {
            lifecycleScope.launch {
                viewModel.cancellationSubmit().collect { result ->
                    if (result) {
                        // 代表注销成功
                        val intent = Intent(this@AccountCancelActivity, AccountCancelResultActivity::class.java)
                        startActivity(intent)
                        finish()
                    } else {
                        // 代表注销失败
                        Toaster.show("注销申请失败!")
                    }
                }
            }
        }
    }
}