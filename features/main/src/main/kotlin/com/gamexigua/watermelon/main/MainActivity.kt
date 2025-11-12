package com.gamexigua.watermelon.main

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import androidx.activity.viewModels
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.alibaba.android.arouter.facade.annotation.Route
import com.gamexigua.watermelon.channel.Channel
import com.gamexigua.watermelon.channel.ChannelConst
import com.gamexigua.watermelon.core.base.event.WebMessageEvent
import com.gamexigua.watermelon.core.base.ui.activity.BaseActivity
import com.gamexigua.watermelon.core.common.constant.MAIN_ACTIVITY_HOME
import com.gamexigua.watermelon.core.common.provider.LoginServiceProvider
import com.gamexigua.watermelon.core.model.config.MineRedBadgeStatus
import com.gamexigua.watermelon.main.databinding.ActivityMainBinding
import com.gamexigua.watermelon.main.ui.home.HomeFragment
import com.gamexigua.watermelon.main.ui.mall.GameMallFragment
import com.gamexigua.watermelon.main.ui.mine.MineFragment
import com.gamexigua.watermelon.main.viewmodel.MainViewModel
import com.google.android.material.bottomnavigation.BottomNavigationItemView
import com.google.android.material.bottomnavigation.BottomNavigationMenuView
import com.google.android.material.navigation.NavigationBarView
import com.orhanobut.logger.Logger
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

/**
 * 主页
 */
@Route(path = MAIN_ACTIVITY_HOME)
@AndroidEntryPoint
class MainActivity : BaseActivity<ActivityMainBinding>() {

    override fun initView(savedInstanceState: Bundle?) {
        initBottomNavigationView()
    }

    private fun initBottomNavigationView() {
        val viewPager = findViewById<ViewPager2>(R.id.view_page)
        viewPager.isUserInputEnabled = false
        viewPager.offscreenPageLimit = 1

        binding.navView.itemIconTintList = null
        binding.navView.setOnItemSelectedListener(NavigationBarView.OnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navi_home -> {
                    viewPager.setCurrentItem(0, false)
                }

                R.id.navi_mall -> {
                    // 判断是否已经登录
                    val checkLogin = checkLogin()
                    if (checkLogin) {
                        viewPager.setCurrentItem(1, false)
                    }
                    return@OnItemSelectedListener checkLogin
                }

                R.id.navi_mine -> {
                    // 判断是否已经登录
                    val checkLogin = checkLogin()
                    if (checkLogin) {
                        viewPager.setCurrentItem(2, false)
                    }
                    return@OnItemSelectedListener checkLogin
                }

                else -> {}
            }

            return@OnItemSelectedListener true
        })


        val fragments = arrayListOf<Fragment>()
        fragments.add(HomeFragment())
        fragments.add(GameMallFragment())
        fragments.add(MineFragment())
        viewPager.adapter = object : FragmentStateAdapter(this) {
            override fun getItemCount(): Int {
                return fragments.size
            }

            override fun createFragment(position: Int): Fragment {
                return fragments[position]
            }
        }

        // 判断抖音主包,隐藏商城
        if (Channel.getDefault().channel == ChannelConst.DOUYIN_XINGTU_PANGDAYUN || Channel.getDefault().closeGameMall()) {
            binding.navView.menu.findItem(R.id.navi_mall).isVisible = false
        }
    }

    private fun checkLogin(): Boolean {
        val isLogin = LoginServiceProvider.isLogin()
        if (!isLogin) {
            // 未登录的情况下，拦截底部导航栏事件直接跳转登录页面
            LoginServiceProvider.login(this@MainActivity)
            return false
        }
        return true
    }

    fun switchToHome() {
        binding.navView.selectedItemId = R.id.navi_home
    }

    /**
     * 显示小红点
     */
    private fun showRedBadge(position: Int) {
        val itemIconSize = binding.navView.itemIconSize
        if (position > itemIconSize || position < 0) {
            return
        }

        val menuView: BottomNavigationMenuView = binding.navView.getChildAt(0) as BottomNavigationMenuView
        val itemView = menuView.getChildAt(position) as BottomNavigationItemView

        var mBadge = itemView.getChildAt(2)
        if (mBadge == null) {
            mBadge = LayoutInflater.from(this).inflate(R.layout.bottom_bar_item_badge, menuView, false)
            itemView.addView(mBadge)
        }

        val viewBadge = mBadge.findViewById<View>(R.id.view_badge)
        viewBadge.visibility = View.VISIBLE
    }

    /**
     * 隐藏小红点
     */
    private fun hideRedBadge(position: Int) {
        val itemIconSize = binding.navView.itemIconSize
        if (position > itemIconSize || position < 0) {
            return
        }

        val menuView: BottomNavigationMenuView = binding.navView.getChildAt(0) as BottomNavigationMenuView
        val itemView = menuView.getChildAt(position) as BottomNavigationItemView

        val mBadge = itemView.getChildAt(2)

        if (mBadge != null) {
            val viewBadge = mBadge.findViewById<View>(R.id.view_badge)
            viewBadge.visibility = View.INVISIBLE
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onWebMessageEvent(event: WebMessageEvent) {
        val missionKind = event.missionKind
        if (missionKind == 1) {
            // 切换到首页
            switchToHome()
        } else if (missionKind == 3) {
            if (Channel.getDefault().channel != ChannelConst.DOUYIN_XINGTU_PANGDAYUN) {
                binding.navView.selectedItemId = R.id.navi_mall
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // 获取首页小红点状态
//        mainViewModel.getMineResBadgeStatus(::setMineResBadge)
    }

    private fun setMineResBadge(status: MineRedBadgeStatus) {
        val mainRedBadgeStatus = status.mainRedBadgeStatus()
        if (mainRedBadgeStatus) {
            showRedBadge(2)
        } else {
            hideRedBadge(2)
        }

        EventBus.getDefault().postSticky(status)
    }
}