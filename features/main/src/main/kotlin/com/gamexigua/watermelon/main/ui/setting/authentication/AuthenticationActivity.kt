package com.gamexigua.watermelon.main.ui.setting.authentication

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.InputFilter
import androidx.activity.viewModels
import androidx.core.widget.doOnTextChanged
import androidx.lifecycle.lifecycleScope
import com.hjq.toast.Toaster
import com.gamexigua.watermelon.core.base.ui.activity.BaseActivity
import com.gamexigua.watermelon.core.base.utils.BarUtils
import com.gamexigua.watermelon.core.base.utils.SpaceFilter
import com.gamexigua.watermelon.core.common.constant.AppConstant
import com.gamexigua.watermelon.core.res.R
import com.gamexigua.watermelon.main.databinding.ActivitySettingAuthenticationBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

/**
 * 实名认证页面
 */
@AndroidEntryPoint
class AuthenticationActivity : BaseActivity<ActivitySettingAuthenticationBinding>() {

    private val viewModel by viewModels<AuthenticationViewModel>()

    override fun initView(savedInstanceState: Bundle?) {
        BarUtils.addMarginTopEqualStatusBarHeight(this, binding.toolbar)
        BarUtils.setStatusBarLightMode(this, false)

        binding.toolbarBack.setOnClickListener {
            finish()
        }

        initTextEdit()

        binding.authenticationSubmitCd.setOnClickListener {
            showLoading("实名中...")
            checkAuthentication()
        }
        binding.authContent.text =
            getString(R.string.authentication_content_text, AppConstant.AppName)
    }

    private fun initTextEdit() {
        binding.authenticationInputNameEt.filters = arrayOf(SpaceFilter())

        val lengthFilter = InputFilter.LengthFilter(18)
        binding.authenticationInputCardEt.filters = arrayOf(SpaceFilter(), lengthFilter)

        binding.authenticationInputNameEt.doOnTextChanged { text, _, _, _ ->
            val idCardText = binding.authenticationInputCardEt.text.toString()
            binding.authenticationSubmitCd.isEnabled =
                !text.isNullOrEmpty() && idCardText.isNotEmpty()
        }

        binding.authenticationInputCardEt.doOnTextChanged { text, _, _, _ ->
            val idCardText = binding.authenticationInputNameEt.text.toString()
            binding.authenticationSubmitCd.isEnabled =
                !text.isNullOrEmpty() && idCardText.isNotEmpty()
        }
    }

    /**
     * 绑定
     */
    private fun checkAuthentication() {
        val name = binding.authenticationInputNameEt.text.toString().trim()
        val idCard = binding.authenticationInputCardEt.text.toString().trim()

        lifecycleScope.launch {
            viewModel.checkAuthentication(name, idCard, onError = { errorInfo ->
                runBlocking(Dispatchers.Main) {
                    dismissLoading()
                    Toaster.show(errorInfo)
                }
            }).collect {
                // 实名认证成功, 刷新用户信息
                viewModel.refreshUserInfo()

                // 绑定成功
                showTripsDialog()
            }
        }
    }

    private fun showTripsDialog() {
        dismissLoading()
        AuthenticationResultDialog.show(this, onDismiss = {
            val name = binding.authenticationInputNameEt.text.toString()
            val idCard = binding.authenticationInputCardEt.text.toString()
            // 将 card 1-17替换成 *
            val cardReplace = if (idCard.length >= 8) {
                idCard.replaceRange(3, idCard.length - 4, "*".repeat(idCard.length - 7))
            } else {
                idCard
            }

//            val cardReplace = idCard.replaceRange(1, 17, "***************")
            AuthenticationInfoActivity.start(this, name, cardReplace)
            finish()
        })
    }

    override fun showFlotBallAd() = false

    companion object {
        fun start(context: Context) {
            val intent = Intent(context, AuthenticationActivity::class.java)
            context.startActivity(intent)
        }
    }
}