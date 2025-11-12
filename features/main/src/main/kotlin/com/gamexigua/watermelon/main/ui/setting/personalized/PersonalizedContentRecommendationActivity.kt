package com.gamexigua.watermelon.main.ui.setting.personalized

import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.gamexigua.watermelon.core.base.ui.activity.BaseActivity
import com.gamexigua.watermelon.core.base.utils.BarUtils
import com.gamexigua.watermelon.main.databinding.ActivityPersonalizedContentRecommendationBinding
import com.tencent.mmkv.MMKV
import dagger.hilt.android.AndroidEntryPoint

/**
 * 个性化内容推荐页面
 */
@AndroidEntryPoint
class PersonalizedContentRecommendationActivity : BaseActivity<ActivityPersonalizedContentRecommendationBinding>() {

    override fun initView(savedInstanceState: Bundle?) {
        BarUtils.addMarginTopEqualStatusBarHeight(this, binding.toolbar)
        BarUtils.setStatusBarLightMode(this, true)

        binding.toolbarBack.setOnClickListener {
            finish()
        }

        val personalizedStatus = MMKV.defaultMMKV().getBoolean("key_personalized", false)
        binding.personalizedSwitch.isChecked = personalizedStatus
        binding.personalizedSwitch.setOnCheckedChangeListener { _, isChecked ->
            MMKV.defaultMMKV().putBoolean("key_personalized", isChecked)
        }
    }

    companion object {
        fun start(context: Context) {
            val intent = Intent(context, PersonalizedContentRecommendationActivity::class.java)
            context.startActivity(intent)
        }
    }
}