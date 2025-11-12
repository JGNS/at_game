package com.gamexigua.watermelon.main.ui.home

import android.animation.ArgbEvaluator
import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.alibaba.android.arouter.launcher.ARouter
import com.google.android.material.tabs.TabLayout
import com.hjq.toast.Toaster
import com.gamexigua.watermelon.core.base.ui.activity.BaseActivity
import com.gamexigua.watermelon.core.base.ui.fragment.BaseBindingFragment
import com.gamexigua.watermelon.core.base.utils.BarUtils
import com.gamexigua.watermelon.core.base.utils.action.QueueAction
import com.gamexigua.watermelon.core.base.utils.setOverScrollNever
import com.gamexigua.watermelon.core.common.constant.ARouterNavigation
import com.gamexigua.watermelon.core.common.constant.MAIN_MESSAGE_CENTER
import com.gamexigua.watermelon.core.common.manage.SkipVersionManage
import com.gamexigua.watermelon.core.model.SpareadList
import com.gamexigua.watermelon.main.databinding.FragmentHomeBinding
import com.gamexigua.watermelon.main.ui.dialog.PrivacyAuthorizationDialog
import com.gamexigua.watermelon.main.ui.dialog.action.AppUpdateDialogAction
import com.gamexigua.watermelon.main.ui.dialog.action.AuthenticationDialogAction
import com.gamexigua.watermelon.main.ui.dialog.action.FirstPayDialogAction
import com.gamexigua.watermelon.main.ui.dialog.action.PrivacyAuthorizationDialogAction
import com.gamexigua.watermelon.main.ui.home.adapter.HomeViewPageAdapter
import com.gamexigua.watermelon.main.ui.home.viewmodel.DialogAction
import com.gamexigua.watermelon.main.ui.home.viewmodel.HomeViewModel
import com.noober.background.drawable.DrawableCreator
import dagger.hilt.android.AndroidEntryPoint
import jonathanfinerty.once.Once
import kotlinx.coroutines.launch
import kotlin.system.exitProcess
import com.gamexigua.watermelon.core.res.R as ResR

@AndroidEntryPoint
class HomeFragment : BaseBindingFragment<FragmentHomeBinding>() {

    private val viewModel by viewModels<HomeViewModel>()
    private lateinit var adapter: HomeViewPageAdapter
    private var lastVerticalOffset = 0.0f
    private val actionList = mutableListOf<QueueAction>()
    private var firstBackPressedTime = 0L

    // 表示当前状态栏显示的是黑色还是白色
    private var statusBarTheme = StatusBarTheme.LIGHT

    override fun initView(view: View, savedInstanceState: Bundle?) {
        adapter = HomeViewPageAdapter(this)
        binding.viewPage.adapter = adapter
        binding.viewPage.isUserInputEnabled = false
        binding.viewPage.setOverScrollNever()

        binding.layoutSearch.setOnClickListener {
            ARouterNavigation.toSearch()
        }

        binding.viewTop.layoutParams = binding.viewTop.layoutParams.apply {
            activity?.let { act ->
                height = BarUtils.getStatusBarHeight(act)
            }
        }

        lifecycleScope.launch {
            viewModel.homeDialogAction.collect { action ->
                setDialogAction(action)
            }
        }

        val privacyStatus = viewModel.getPrivacyStatus()
        if (privacyStatus) {
            Once.markDone(PrivacyAuthorizationDialog.SHOW_NEW_SESSION_DIALOG)
            val dialogAction = PrivacyAuthorizationDialogAction(requireContext())
            dialogAction.start()
        }

        binding.ivMessage.setOnClickListener {
            ARouter.getInstance()
                .build(MAIN_MESSAGE_CENTER)
                .navigation()
        }
    }

    /**
     * 设置首页弹窗的排队逻辑
     */
    private fun setDialogAction(action: String) {
        when (action) {
            DialogAction.ACTION_APP_UPDATE -> {
                viewModel.updateInfo?.let { updateInfo ->
                    if (SkipVersionManage.getSkipVersionSet().contains(updateInfo.version)) {
                        return
                    }
                    val dialogAction = AppUpdateDialogAction(requireContext(), updateInfo)
                    activity?.apply {
                        val dialogAction = AppUpdateDialogAction(requireContext(), updateInfo)
                        addAction(dialogAction)
                    }
                }
            }

//            DialogAction.ACTION_FIRST_PAY -> {
//                viewModel.firstPayEntrance?.let { payEntranceAppBean ->
//                    val dialogAction = FirstPayDialogAction(requireContext(), payEntranceAppBean)
//                    addAction(dialogAction)
//                }
//            }

//            DialogAction.ACTION_AUTHENTICATION -> {
//                val dialogAction = AuthenticationDialogAction(requireContext())
//                addAction(dialogAction)
//            }

            DialogAction.ACTION_FINISH -> {
                actionList.firstOrNull()?.start()
            }
        }
    }
    data class Spars(val id: Int, val text: String)
    override fun initData() {
        val spareads: List<Spars> = listOf(
            Spars(id = 1, text = "推荐"),
            Spars(id = 2, text = "游戏库"),
            Spars(id = 3, text = "玩过")
        )

        dynamicAddTab(spareads)
        adapter.refreshData(spareads)
//        viewModel.spareadLiveData.observe(viewLifecycleOwner) { spareads ->
//            dynamicAddTab(spareads)
//            adapter.refreshData(spareads)
//        }

//        viewModel.floatBallAd.observe(viewLifecycleOwner) { payEntranceAppBean ->
//            (activity as? BaseActivity<*>)?.setFlotBallAd(payEntranceAppBean)
//        }

        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                val position = tab?.position
                binding.viewPage.currentItem = position ?: 0
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) = Unit
            override fun onTabReselected(tab: TabLayout.Tab?) = Unit
        })
    }

    /**
     * 动态添加tab
     */
    private fun dynamicAddTab(spareads: List<Spars>) {
        val tabLayout = binding.tabLayout

        tabLayout.removeAllTabs()

        spareads.forEach { sparead ->
            val tab = tabLayout.newTab().setText(sparead.text)
            tabLayout.addTab(tab)
        }
    }

    /**
     * 修改状态栏颜色
     */
    fun changeToolbarColor(percentage: Float, change: Boolean = false) {
        if (lastVerticalOffset != percentage || change) {
            lastVerticalOffset = percentage
            val transparent = Color.parseColor("#00000000")
            val white = Color.parseColor("#FFFFFFFF")

            val color = ArgbEvaluator().evaluate(percentage, transparent, white) as Int
            binding.llTop.setBackgroundColor(color)

            // 动态设置状态栏的颜色
            activity?.apply {
                val statusBarLightMode = BarUtils.isStatusBarLightMode(this)
                if (percentage > 0.5f) {
                    if (!statusBarLightMode) {
                        BarUtils.setStatusBarLightMode(this, true)
                    }
                } else {
                    if (statusBarLightMode) {
                        BarUtils.setStatusBarLightMode(this, false)
                    }
                }
            }

            // 动态修改 tabLayout 的字体颜色为白色或者黑色
            val tabLayout = binding.tabLayout
            if (percentage > 0.5f) {
                if (statusBarTheme != StatusBarTheme.DARK) {
                    val tabSelectColor = Color.parseColor("#000000")
                    val tabDefaultColor = Color.parseColor("#80000000")
                    tabLayout.setTabTextColors(tabDefaultColor, tabSelectColor)

                    setSearViewDarkTheme()
                    statusBarTheme = StatusBarTheme.DARK
                }

            } else {
                if (statusBarTheme != StatusBarTheme.LIGHT) {
                    val tabSelectColor = Color.parseColor("#FFFFFFFF")
                    val tabDefaultColor = Color.parseColor("#80FFFFFF")
                    tabLayout.setTabTextColors(tabDefaultColor, tabSelectColor)

                    setSearViewLightTheme()

                    // 因为状态栏是白色，所以需要将 tablayou 的颜色修改为白色 还有搜索栏
                    statusBarTheme = StatusBarTheme.LIGHT
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        addOnBackPressed(viewLifecycleOwner) {
            if (firstBackPressedTime == 0L || System.currentTimeMillis() - firstBackPressedTime > 3000) {
                firstBackPressedTime = System.currentTimeMillis()
                Toaster.showShort(ResR.string.exit_app_again_press)
                return@addOnBackPressed true
            }
            android.os.Process.killProcess(android.os.Process.myPid())
            exitProcess(0)
        }
    }

    private fun addAction(action: QueueAction) {
        if (actionList.isNotEmpty()) {
            actionList.last().setNext(action)
        }
        actionList.add(action)
    }

    /**
     * 设置搜索框为白色主题
     */
    private fun setSearViewLightTheme() {
        activity?.let { act ->
            val drawable = DrawableCreator.Builder()
                .setCornersRadius(dp2px(14f).toFloat())
                .setSolidColor(ContextCompat.getColor(act, ResR.color.color_32_white))
                .build()
            binding.layoutSearch.background = drawable

            // 修改搜索图标
//            binding.ivSearch.setImageResource(R.mipmap.img_home_search_light)

            // 修改字体颜色
//            binding.tvSearch.setTextColor(ContextCompat.getColor(act, ResR.color.white))
        }
    }

    /**
     * 设置搜索框为黑色
     */
    private fun setSearViewDarkTheme() {
//        activity?.let { act ->
//            val drawable = DrawableCreator.Builder()
//                .setCornersRadius(dp2px(14f).toFloat())
//                .setSolidColor(ContextCompat.getColor(act, ResR.color.transparent))
//                .setStrokeColor(ContextCompat.getColor(act, ResR.color.black))
//                .setStrokeWidth(dp2px(1f).toFloat())
//                .build()
//            binding.layoutSearch.background = drawable
//
//            // 修改搜索图标
//            binding.ivSearch.setImageResource(R.mipmap.img_home_search_dark)
//
//            // 修改字体颜色
//            binding.tvSearch.setTextColor(ContextCompat.getColor(act, ResR.color.black))
//        }
    }

    /**
     * 获取toolbar底部
     */
    fun getToolbarBottom(): Int {
        return binding.llTop.bottom
    }
}

enum class StatusBarTheme {
    LIGHT, DARK
}