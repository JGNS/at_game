package com.gamexigua.watermelon.main.ui

import android.os.Bundle
import com.alibaba.android.arouter.facade.annotation.Route
import com.blankj.utilcode.util.ClipboardUtils
import com.blankj.utilcode.util.ToastUtils
import com.gamexigua.watermelon.core.base.ui.activity.BaseActivity
import com.gamexigua.watermelon.core.base.utils.BarUtils
import com.gamexigua.watermelon.core.common.constant.MAIN_ACTIVITY_TEST
import com.gamexigua.watermelon.core.common.constant.toWebPage
import com.gamexigua.watermelon.core.common.manage.TokenManager
import com.gamexigua.watermelon.main.databinding.ActivityTestBinding
import dagger.hilt.android.AndroidEntryPoint

@Route(path = MAIN_ACTIVITY_TEST)
@AndroidEntryPoint
class TestActivity : BaseActivity<ActivityTestBinding>() {

    override fun initView(savedInstanceState: Bundle?) {
        BarUtils.addMarginTopEqualStatusBarHeight(this, binding.toolbar)
        BarUtils.setStatusBarLightMode(this, true)
        binding.toolbarBack.setOnClickListener {
            finish()
        }

        binding.toolbarTitle.text = "测试页面"

        binding.btnJumpWebActivity.setOnClickListener {
            val webUrl = binding.etTestUrl.text.toString().trim()
            if (webUrl.isNotEmpty()) {
                toWebPage(webUrl)
            }
        }

        binding.btnCopyToken.setOnClickListener {
            ClipboardUtils.copyText(TokenManager.getToken())
            ToastUtils.showShort("已复制到剪切板")
        }
    }

    override fun showFlotBallAd(): Boolean {
        return false
    }
}