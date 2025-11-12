package com.gamexigua.watermelon.main.ui.activity

import android.os.Bundle
import android.text.InputFilter
import android.text.Spanned
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.alibaba.android.arouter.facade.annotation.Route
import com.hjq.toast.Toaster
import com.gamexigua.watermelon.core.base.ui.activity.BaseActivity
import com.gamexigua.watermelon.core.base.utils.BarUtils
import com.gamexigua.watermelon.core.base.utils.SpaceFilter
import com.gamexigua.watermelon.core.common.constant.MAIN_ACTIVITY_REDEMPTION_CODE
import com.gamexigua.watermelon.main.databinding.ActivityRedemptionCodeBinding
import com.orhanobut.logger.Logger
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.internal.ThreadUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext

@Route(path = MAIN_ACTIVITY_REDEMPTION_CODE)
@AndroidEntryPoint
class RedemptionCodeActivity : BaseActivity<ActivityRedemptionCodeBinding>() {

    private val viewModel by viewModels<RedemptionCodeViewModel>()

    override fun initView(savedInstanceState: Bundle?) {
        BarUtils.addMarginTopEqualStatusBarHeight(this, binding.toolbar)
        BarUtils.setStatusBarLightMode(this, false)

        binding.toolbarBack.setOnClickListener {
            finish()
        }

        binding.editRedemptionCode.filters = arrayOf(SpaceFilter())

        binding.btnSubmit.setOnClickListener {
            val redemptionCode = binding.editRedemptionCode.text.toString()
            if (redemptionCode.isNotEmpty()) {
                lifecycleScope.launch {
                    viewModel.redeemCode(redemptionCode) { errorInfo ->
                        runBlocking(Dispatchers.Main) {
                            Toaster.show(errorInfo)
                        }
                    }.collect { result ->
                        Toaster.show(result)
                    }
                }
            } else {
                // 提示兑换码不能为空
                Toaster.showShort("兑换码不能为空")
            }
        }
    }
}