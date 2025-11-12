package com.gamexigua.watermelon.control.ui.fragment

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.gamexigua.watermelon.control.adapter.SettingMenuAdapter
import com.gamexigua.watermelon.control.data.bean.SettingMenuBean
import com.gamexigua.watermelon.control.databinding.DialogOperationSettingsMenuBinding
import com.gamexigua.watermelon.control.viewmodel.OperationSettingsViewModel
import com.gamexigua.watermelon.core.base.ui.fragment.BaseBindingDialogFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class OperationSettingsFragment : BaseBindingDialogFragment<DialogOperationSettingsMenuBinding>() {

    private val viewModel by viewModels<OperationSettingsViewModel>()

    override fun initView(view: View, savedInstanceState: Bundle?) {
        dialog?.setCanceledOnTouchOutside(false)

        binding.settingClose.setOnClickListener {
            dismiss()
        }

        val settingMenuBean = createSettingMenuBean()
        val settingMenuAdapter = SettingMenuAdapter(settingMenuBean)
        binding.operationSettingsList.adapter = settingMenuAdapter

        settingMenuAdapter.setOnItemClickListener { _, itemView, position ->
            settingMenuAdapter.setItemSelect(itemView, position)
            binding.rightContent.setCurrentItem(position, false)
        }

        (binding.operationSettingsList.itemAnimator as DefaultItemAnimator).supportsChangeAnimations = false

        val fragments = arrayListOf<Fragment>()
        //操作设置
        fragments.add(OperationSettingsForCloudGameFragment.newInstance())
        fragments.add(ScreenSettingsFragment.newInstance())
        // fragments.add(ScreenSettingsFragment.newInstance())

        binding.rightContent.isUserInputEnabled = false
        binding.rightContent.orientation = ViewPager2.ORIENTATION_HORIZONTAL
        binding.rightContent.adapter = object : FragmentStateAdapter(childFragmentManager, lifecycle) {
            override fun getItemCount(): Int {
                return fragments.size
            }

            override fun createFragment(position: Int): Fragment {
                return fragments[position]
            }
        }
    }

    override fun initData() {
        lifecycleScope.launch {
            kotlin.runCatching {
                viewModel.getUserDetail().collect { usedDetailData ->
                    val remainingTime =
                        (usedDetailData.residueCoin + usedDetailData.residueCyCoin) * 12L
                    val hours = remainingTime / 3600
                    val minutes = (remainingTime % 3600) / 60
                    binding.remainDuration.text = "$hours 小时 $minutes 分"
                }
            }.onFailure {
                it.printStackTrace()
            }
        }
    }

    private fun createSettingMenuBean(): MutableList<SettingMenuBean> {
        val list = mutableListOf<SettingMenuBean>()
        list.add(SettingMenuBean("操作设置", 1))
        list.add(SettingMenuBean("画面设置", 2))
        // list.add(SettingMenuBean("游戏存档", 3))
        return list
    }


    companion object {
        fun newInstance(): OperationSettingsFragment {
            return OperationSettingsFragment()
        }
    }
}