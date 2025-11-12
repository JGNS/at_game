package com.gamexigua.watermelon.main.ui.mine

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import coil.dispose
import coil.load
import com.alibaba.android.arouter.launcher.ARouter
import com.blankj.utilcode.util.ToastUtils
import com.gamexigua.watermelon.channel.Channel
import com.gamexigua.watermelon.core.base.ui.fragment.BaseBindingFragment
import com.gamexigua.watermelon.core.base.utils.BarUtils
import com.gamexigua.watermelon.core.common.constant.ACTIVITY_URL_CONTROL_KAOPUYUN
import com.gamexigua.watermelon.core.common.constant.AppConstant
import com.gamexigua.watermelon.core.common.constant.MAIN_ACTIVITY_REDEMPTION_CODE
import com.gamexigua.watermelon.core.common.constant.MAIN_ACTIVITY_SYSTEM_SETTING
import com.gamexigua.watermelon.core.common.constant.MAIN_ACTIVITY_TEST
import com.gamexigua.watermelon.core.common.constant.MAIN_MESSAGE_CENTER
import com.gamexigua.watermelon.core.common.constant.toMemberPrivilegePage
import com.gamexigua.watermelon.core.common.constant.toWebPage
import com.gamexigua.watermelon.core.common.manage.TokenManager
import com.gamexigua.watermelon.core.common.manage.UserManager
import com.gamexigua.watermelon.core.common.provider.GameDetailServiceProvider
import com.gamexigua.watermelon.core.common.provider.MainServiceProvider
import com.gamexigua.watermelon.core.model.config.MineRedBadgeStatus
import com.gamexigua.watermelon.core.model.login.UserInfo
//import com.gamexigua.watermelon.core.model.user.UserInfo
import com.gamexigua.watermelon.main.MainActivity
import com.gamexigua.watermelon.main.databinding.FragmentMineBinding
import com.gamexigua.watermelon.main.ui.dialog.QQGroupDialog
import com.gamexigua.watermelon.main.ui.mine.adapter.MineItemAdapter
import com.gamexigua.watermelon.main.ui.mine.adapter.NewPlayAdapter
import com.gamexigua.watermelon.main.ui.mine.decoration.GridDividerItemDecoration
import com.gamexigua.watermelon.main.ui.mine.decoration.MoreServiceItemDecoration
import com.gamexigua.watermelon.main.ui.mine.decoration.SpaceItemDecoration
import com.gamexigua.watermelon.main.ui.mine.entity.MineItemEntity
import com.gamexigua.watermelon.main.ui.mine.viewmodel.MineFragmentViewModel
import com.hjq.toast.Toaster
import com.lxj.xpopup.util.SmartGlideImageLoader
import com.orhanobut.logger.Logger
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

@AndroidEntryPoint
class MineFragment : BaseBindingFragment<FragmentMineBinding>() {

    private val viewModel by viewModels<MineFragmentViewModel>()
    private lateinit var newPlayAdapter: NewPlayAdapter
    private lateinit var mineItemAdapter: MineItemAdapter

    override fun initView(view: View, savedInstanceState: Bundle?) {
        activity?.apply {
            BarUtils.addMarginTopEqualStatusBarHeight(this, binding.toolBar)
        }

        binding.buttonPay.setOnClickListener {
            // 前往充值页面
            toMemberPrivilegePage(Channel.getDefault().isFreeTimeChannel)
        }

        binding.ivSystemMessage.setOnClickListener {
            ARouter.getInstance()
                .build(MAIN_MESSAGE_CENTER)
                .navigation()
        }

        initMoreServiceRecyclerView()
        createObservable()
        EventBus.getDefault().register(this)
    }

    override fun initData() {
        UserManager.getUserInfo()?.let { userInfo ->
            refreshUserInfo(userInfo)
        }
    }

    fun minutesToHMCompact(minutes: Int): String {
        val hours = minutes / 60
        val mins = minutes % 60
        return when {
            hours > 0 && mins > 0 -> "${hours}小时${mins}分钟"
            hours > 0 -> "${hours}小时"
            else -> "${mins}分钟"
        }
    }

    fun formatExpire(expireMillis: Long): String {
        val now = System.currentTimeMillis()
        val diff = expireMillis - now
        if (diff <= 0) return "已过期"

        val days = diff / (1000 * 60 * 60 * 24)
        val hours = (diff % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60)

        return when {
            days >= 1 -> "还剩${days}天"
            hours >= 1 -> "还剩${hours}小时"
            else -> "不足1小时"
        }
    }

    override fun onResume() {
        Logger.i("MineFragment onResume")
        super.onResume()
        activity?.apply {
            BarUtils.setStatusBarLightMode(this, false)
        }
        TokenManager.getToken()?.let { token ->
            lifecycleScope.launch {
                viewModel.getUserInfo(token, onError = { e ->
                    Toaster.show(e)
                }).collect { userInfo ->
                    UserManager.saveUserInfo(userInfo)
                    Logger.i("MineFragment onResume.getUserInfo: $userInfo")
                }
            }
        }

        addOnBackPressed(viewLifecycleOwner) {
            // 切换到首页
            (activity as? MainActivity)?.switchToHome()
            return@addOnBackPressed true
        }
    }

    private fun initMoreServiceRecyclerView() {
        val mineItemEntitys = viewModel.getMineItemEntitys()
        mineItemAdapter = MineItemAdapter(mineItemEntitys)

        mineItemAdapter.setOnItemClickListener { _, _, position ->
            mineItemAdapter.getItem(position)?.let { entity ->
                when (entity.tag) {
                    MineItemEntity.TASK_CENTER -> {
                        val payUser = false
//                        val payUser = UserManager.getUserInfo()?.isPayUser() ?: false
                        if (payUser) {
                            // 还需要拼接 flavor
                            val taskCenterUrl = StringBuilder(AppConstant.WebUrl.TASK_CENTER)
                                .append("?flavor=")
                                .append(AppConstant.LOGIN_KIND)
                                .toString()
                            toWebPage(taskCenterUrl)
                        } else {
                            ToastUtils.showShort("付费后开启")
                        }
                    }

                    MineItemEntity.CARD_MALL -> {
                        toWebPage(AppConstant.WebUrl.CARD_MALL_URL)
                    }

                    MineItemEntity.REDEMPTION_CODE -> {
                        ARouter.getInstance()
                            .build(MAIN_ACTIVITY_REDEMPTION_CODE)
                            .navigation()
                    }

                    MineItemEntity.FEEDBACK -> {
//                        toFeedbackPage()
                    }

                    MineItemEntity.TAG_EXIT_LOGIN -> {
                        // 清空token
                        TokenManager.clearToken()
                        // 清空用户缓存数据
                        UserManager.clearUserInfo()

                        activity?.finish()

                        // 跳转首页
                        MainServiceProvider.toMain(requireContext())
                    }

                    MineItemEntity.CONTACT_CUSTOMER_SERVICE -> {
                        // 显示二维码弹窗
//                        viewModel.getQQGroupConfig { qqGroupConfig ->
//                            QQGroupDialog.show(requireContext(), qqGroupConfig)
//                        }
                        toWebPage(AppConstant.WebUrl.CUSTOMER_SERVICE)
                    }

                    MineItemEntity.TAG_SYSTEM_SETTING -> {
                        ARouter.getInstance()
                            .build(MAIN_ACTIVITY_SYSTEM_SETTING)
                            .navigation()
                    }

                    MineItemEntity.TAG_TEST -> {
                        ARouter.getInstance()
                            .build(MAIN_ACTIVITY_TEST)
                            .navigation()
                    }

                    MineItemEntity.TAG_PANGDA_COIN -> {
                        toWebPage(AppConstant.WebUrl.PANGDA_COIN_URL)
                    }

                    else -> {
                        ARouter.getInstance()
                            .build(ACTIVITY_URL_CONTROL_KAOPUYUN)
                            .navigation(activity, 123456)
                    }
                }
            }
        }

        val layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewMoreService.layoutManager = layoutManager
        binding.recyclerViewMoreService.setHasFixedSize(true)
        binding.recyclerViewMoreService.adapter = mineItemAdapter

        val moreServiceItemDecoration = MoreServiceItemDecoration(requireContext())
        binding.recyclerViewMoreService.addItemDecoration(moreServiceItemDecoration)
    }

    private fun createObservable() {
        UserManager.getUserLiveData().observe(viewLifecycleOwner) { userInfo ->
            userInfo?.apply {
                refreshUserInfo(this)
            }
        }
    }

    private fun refreshUserInfo(userInfo: UserInfo) {
        val phone = userInfo.phone
        // 将 phone 中间四位数改成*
        val phoneStr = phone.replace("(\\d{3})\\d{4}(\\d{4})".toRegex(), "$1****$2")
        binding.tvUserId.text = "ID: ${userInfo.userId}"
        binding.tvUserPhone.text = phoneStr

        binding.tvUserNickname.text = userInfo.nickname

        val cyCount = 100
//        val cyCount = userInfo.cy_count

        // 设置头像
//        binding.ivAvatar.load(userInfo.headImg)

        // 计算用户的剩余时长
//        val userPlayTime = (100 + cyCount) * 12
////        val userPlayTime = (userInfo.getUserRemainingCoin() + cyCount) * 12
//        if (userPlayTime == 0) {
//            binding.tvRemainingTime.text = "0小时0分钟"
//        } else {
//            val hours = userPlayTime / 3600
//            val minutes = (userPlayTime % 3600) / 60
//            if (hours > 0) {
//                binding.tvRemainingTime.text = "${hours}小时${minutes}分钟"
//            } else {
//                binding.tvRemainingTime.text = "${minutes}分钟"
//            }
//        }

        Logger.i("MineFragment refreshUserInfo: $userInfo")
        binding.tvRemainingTime.text = "剩余时长：${
            minutesToHMCompact(userInfo.duration)
        }"
        binding.tvDayCard.text = "天卡：${
            formatExpire(userInfo.expires)
        }"
        if (!userInfo.avatar.isNullOrEmpty()) {
            binding.ivAvatar.load(userInfo.avatar)
        }

    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.ivAvatar.dispose()
        binding.tvUserPhone.text = null
        binding.tvUserNickname.text = null

        binding.recyclerViewMoreService.adapter = null
        binding.recyclerViewNewPlay.adapter = null
        EventBus.getDefault().unregister(this)
    }

    /**
     * 接收小红点隐藏的消息
     */
    @Subscribe(threadMode = ThreadMode.MAIN, sticky = true)
    fun onMineRedBadgeStatus(event: MineRedBadgeStatus) {
        if (event.taskCenter) {
            // 隐藏小红点
            binding.viewBadge.visibility = View.INVISIBLE
        } else {
            // 显示小红点
            binding.viewBadge.visibility = View.VISIBLE
        }

        val systemMessageStatus = event.systemMessage

        val taskCenterIndex = mineItemAdapter.items.indexOfFirst { mineItemEntity ->
            return@indexOfFirst mineItemEntity.tag == MineItemEntity.TASK_CENTER
        }

        if (taskCenterIndex != -1) {
            val taskCenter = mineItemAdapter.items[taskCenterIndex]
            taskCenter.showRedBadge = !systemMessageStatus
            mineItemAdapter.notifyItemChanged(taskCenterIndex)
        }
    }
}