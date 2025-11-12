package com.gamexigua.watermelon.main.ui.setting.about

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.blankj.utilcode.util.SpanUtils
import com.gamexigua.watermelon.core.base.ext.getPackageInfo
import com.gamexigua.watermelon.core.base.ui.activity.BaseActivity
import com.gamexigua.watermelon.core.base.utils.BarUtils
import com.gamexigua.watermelon.core.common.constant.AppConstant
import com.gamexigua.watermelon.core.common.constant.toWebPage
import com.gamexigua.watermelon.main.databinding.ActivityAboutUsBinding
import com.gamexigua.watermelon.main.viewmodel.AboutUsViewModel
import com.hjq.toast.Toaster
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlin.getValue
import com.gamexigua.watermelon.core.res.R as ResR

/**
 * 关于我们
 */
@AndroidEntryPoint
class AboutUsActivity : BaseActivity<ActivityAboutUsBinding>() {
    private val viewModel by viewModels<AboutUsViewModel>()
    override fun initView(savedInstanceState: Bundle?) {
        BarUtils.addMarginTopEqualStatusBarHeight(this, binding.toolbar)
        BarUtils.setStatusBarLightMode(this, false)
        binding.toolbarBack.setOnClickListener {
            finish()
        }

        lifecycleScope.launch {
            viewModel.checkService(onError = { errorInfo ->
                runBlocking(Dispatchers.Main) {
                    android.util.Log.e("AboutUsActivity", "checkService error: $errorInfo")
                    Toaster.showShort(errorInfo)
                }
            }).collect { contactResponse ->
                contactResponse.data?.qq?.takeIf { it.isNotEmpty() }?.let { qq ->
                    binding.llQq.visibility = View.VISIBLE
                    binding.tvQq.text = getString(ResR.string.company_qq_title, qq)
                }
                contactResponse.data?.wechat?.takeIf { it.isNotEmpty() }?.let { wechat ->
                    binding.llWx.visibility = View.VISIBLE
                    binding.tvWx.text = getString(ResR.string.company_wx_title, wechat)
                }
                contactResponse.data?.tel?.takeIf { it.isNotEmpty() }?.let { tel ->
                    binding.llPhone.visibility = View.VISIBLE
                    binding.tvPhone.text = getString(ResR.string.company_tel_title, tel)
                }
                contactResponse.data?.beian?.takeIf { it.isNotEmpty() }?.let { tel ->
                    binding.tvAppRegisterNumber.text = "备案号：" + contactResponse.data?.beian
                }
                contactResponse.data?.company?.takeIf { it.isNotEmpty() }?.let { tel ->
                    binding.tvAppRegisterNumber1.text =
                        "" + contactResponse.data?.company + "版权所有"
                }

            }
        }

        val versionName = getPackageInfo().versionName
        binding.tvAppVersion.text = getString(ResR.string.app_version, versionName)

        val logoRes = when (AppConstant.FLAVOR) {
            "at" -> ResR.mipmap.ic_launcher_at
            "gh" -> ResR.mipmap.ic_launcher_gh
            "hl" -> ResR.mipmap.ic_launcher_hl
            else -> ResR.mipmap.ic_launcher_at
        }
        binding.ivLogo.setImageResource(logoRes)

        SpanUtils.with(binding.tvLoginServicePrivacy)
            .append("《${getString(ResR.string.game_service_agreement, AppConstant.AppName)}》")
            .setClickSpan(ContextCompat.getColor(this, ResR.color.white), false) {
                toWebPage(
                    AppConstant.WebUrl.USER_AGREEMENT,
                    showToolbar = true,
                    title = "用户协议"
                )
            }
            .append("&").setForegroundColor(ContextCompat.getColor(this, ResR.color.white))
            .append("《${getString(ResR.string.game_privacy_agreement)}》")
            .setForegroundColor(ContextCompat.getColor(this, ResR.color.white))
            .setClickSpan(
                ContextCompat.getColor(this, ResR.color.white), false
            ) {
                toWebPage(
                    AppConstant.WebUrl.PRIVACY_AGREEMENT,
                    showToolbar = true,
                    title = "隐私政策"
                )
            }
            .create()
    }

    companion object {
        fun start(context: Context) {
            val intent = Intent(context, AboutUsActivity::class.java)
            context.startActivity(intent)
        }
    }
}