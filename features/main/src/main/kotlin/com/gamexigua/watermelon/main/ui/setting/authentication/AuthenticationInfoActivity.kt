package com.gamexigua.watermelon.main.ui.setting.authentication

import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.gamexigua.watermelon.core.base.ui.activity.BaseActivity
import com.gamexigua.watermelon.core.base.utils.BarUtils
import com.gamexigua.watermelon.main.databinding.ActivityAuthenticationInfoBinding

/**
 * 实名认证后的信息页面
 */
class AuthenticationInfoActivity : BaseActivity<ActivityAuthenticationInfoBinding>() {

    override fun initView(savedInstanceState: Bundle?) {
        BarUtils.addMarginTopEqualStatusBarHeight(this, binding.toolbar)
        BarUtils.setStatusBarLightMode(this, false)

        binding.toolbarBack.setOnClickListener {
            finish()
        }

        binding.authenticationUpdateInfoTv.setOnClickListener {
            AuthenticationPhoneActivity.start(this)
            finish()
        }

        binding.authenticationInfoNameTv.text = intent?.getStringExtra(EXTRA_NAME)
        binding.authenticationInfoCardTv.text = intent?.getStringExtra(EXTRA_ID_CARD)
    }

    override fun showFlotBallAd() = false

    companion object {

        private const val EXTRA_NAME = "extra_name"
        private const val EXTRA_ID_CARD = "idCard"

        fun start(context: Context, name: String, idCard: String) {
            val intent = Intent(context, AuthenticationInfoActivity::class.java)
            intent.putExtra(EXTRA_NAME, name)
            intent.putExtra(EXTRA_ID_CARD, idCard)
            context.startActivity(intent)
        }
    }
}