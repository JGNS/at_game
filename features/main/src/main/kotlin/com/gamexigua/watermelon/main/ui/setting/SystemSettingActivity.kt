package com.gamexigua.watermelon.main.ui.setting

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gamexigua.watermelon.core.base.ui.activity.BaseActivity
import com.gamexigua.watermelon.core.base.utils.BarUtils
import com.gamexigua.watermelon.core.base.utils.SuspensionWindowConfig
import com.gamexigua.watermelon.core.common.constant.ACTIVITY_KEYBOARD_EDIT
import com.gamexigua.watermelon.core.common.constant.ACTIVITY_KEYBOARD_SELECT
import com.gamexigua.watermelon.core.common.constant.AppConstant
import com.gamexigua.watermelon.core.common.constant.MAIN_ACTIVITY_SYSTEM_SETTING
import com.gamexigua.watermelon.core.common.constant.MMKVTag
import com.gamexigua.watermelon.core.common.constant.NetworkConstant
import com.gamexigua.watermelon.core.common.constant.toWebPage
import com.gamexigua.watermelon.core.common.manage.TokenManager
import com.gamexigua.watermelon.core.common.manage.UserManager
import com.gamexigua.watermelon.core.common.provider.MainServiceProvider
import com.gamexigua.watermelon.main.R
import com.gamexigua.watermelon.main.databinding.ActivitySystemSettingBinding
import com.gamexigua.watermelon.main.ui.setting.about.AboutUsActivity
import com.gamexigua.watermelon.main.ui.setting.adapter.SettingItemAdapter
import com.gamexigua.watermelon.main.ui.setting.authentication.AuthenticationActivity
import com.gamexigua.watermelon.main.ui.setting.authentication.AuthenticationInfoActivity
import com.gamexigua.watermelon.main.ui.setting.entity.SettingItemEntity
import com.gamexigua.watermelon.main.ui.setting.logout.AccountCancelActivity
import com.gamexigua.watermelon.main.ui.setting.logout.AccountCancelResultActivity
import com.gamexigua.watermelon.main.ui.setting.personalized.PersonalizedContentRecommendationActivity
import com.hjq.toast.Toaster
import com.orhanobut.logger.Logger
import com.tencent.mmkv.MMKV
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import com.gamexigua.watermelon.core.res.R as ResR

@Route(path = MAIN_ACTIVITY_SYSTEM_SETTING)
@AndroidEntryPoint
class SystemSettingActivity : BaseActivity<ActivitySystemSettingBinding>() {

    private val viewModel by viewModels<AccountCancelViewModel>()
    private lateinit var settingItemAdapter: SettingItemAdapter

    override fun initView(savedInstanceState: Bundle?) {
        BarUtils.addMarginTopEqualStatusBarHeight(this, binding.toolbar)
        BarUtils.setStatusBarLightMode(this, false)

        binding.toolbarBack.setOnClickListener {
            finish()
        }

        binding.btnLogout.setOnClickListener {
            lifecycleScope.launch {
                runCatching {
                    viewModel.loginOut().collect { data ->
                        TokenManager.clearToken()
                        UserManager.clearUserInfo()
                        MMKV.defaultMMKV().removeValuesForKeys(MMKVTag.CLEAR_TAG)
                        MainServiceProvider.toMain(this@SystemSettingActivity)
                        Logger.i("退出登录成功")
                    }
                }.onFailure { e ->
                    Logger.e(e, "退出登录出错：${e.message}")
                    MainServiceProvider.toMain(this@SystemSettingActivity)
                }
            }
        }

        initSettingAdapter()

//        lifecycleScope.launch {
//            viewModel.checkUserExistsWhite().collect { result ->
//                if (result) {
//                    addKeyBoardEditItem()
//                }
//            }
//        }
    }

    private fun initSettingAdapter() {
        val systemSettingItemEntitys = getSystemSettingItemEntitys()
        settingItemAdapter = SettingItemAdapter(systemSettingItemEntitys)

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = settingItemAdapter

        settingItemAdapter.setOnItemClickListener { adapter, _, position ->
            when (adapter.getItem(position)?.tag) {

                SettingItemEntity.PRIVACY -> {
                    toWebPage(
                        AppConstant.WebUrl.PRIVACY_AGREEMENT,
                        showToolbar = true,
                        title = "隐私政策"
                    )
                }

                SettingItemEntity.PERSONALIZED -> {
                    PersonalizedContentRecommendationActivity.start(this)
                }

                SettingItemEntity.AUTHENTICATION -> {
                    // 校验用户是否已经绑定了身份证号
//                    val userInfo = UserManager.getUserInfo()
//                    val name = userInfo?.name
//                    val idCard = userInfo?.idCardClient
//                    if (!name.isNullOrEmpty() && !idCard.isNullOrEmpty()) {
//                        val cardReplace = idCard.replaceRange(2, 16, "*************")
//                        AuthenticationInfoActivity.start(this, name, cardReplace)
//                    } else {
//                        AuthenticationActivity.start(this)
//                    }
                }

                SettingItemEntity.ACCOUNT_CANCEL -> {
                    checkCancellationState()
                }

                SettingItemEntity.KEYBOARD_EDIT -> {
                    ARouter.getInstance().build(ACTIVITY_KEYBOARD_EDIT)
                        .navigation()
                }

                SettingItemEntity.KEYBOARD_SELECT -> {
                    ARouter.getInstance().build(ACTIVITY_KEYBOARD_SELECT)
                        .navigation()
                }

                SettingItemEntity.ABOUT_US -> {
                    AboutUsActivity.start(this)
                }
            }
        }
    }

    private fun getSystemSettingItemEntitys(): MutableList<SettingItemEntity> {
        val itemEntitys = mutableListOf<SettingItemEntity>()
        itemEntitys.add(
            SettingItemEntity(
                R.mipmap.img_setting_privacy,
                "隐私政策",
                SettingItemEntity.PRIVACY
            )
        )
//        itemEntitys.add(
//            SettingItemEntity(
//                R.mipmap.img_setting_refresh_home,
//                "个性化内容推荐",
//                SettingItemEntity.PERSONALIZED
//            )
//        )
//        itemEntitys.add(
//            SettingItemEntity(
//                R.mipmap.img_setting_account_cancel,
//                "注销账号",
//                SettingItemEntity.ACCOUNT_CANCEL
//            )
//        )
//        itemEntitys.add(
//            SettingItemEntity(
//                R.mipmap.img_setting_authentication,
//                "实名认证",
//                SettingItemEntity.AUTHENTICATION
//            )
//        )
        itemEntitys.add(
            SettingItemEntity(
                ResR.drawable.svg_about_us,
                "关于我们",
                SettingItemEntity.ABOUT_US
            )
        )
        return itemEntitys
    }

    private fun addKeyBoardEditItem() {
        val itemEdit = SettingItemEntity(
            R.mipmap.img_setting_keyboard_config,
            "编辑键盘",
            SettingItemEntity.KEYBOARD_EDIT
        )
        val itemSelect = SettingItemEntity(
            R.mipmap.img_setting_keyboard_config,
            "选择键盘",
            SettingItemEntity.KEYBOARD_SELECT
        )
        settingItemAdapter.addAll(arrayListOf(itemEdit, itemSelect))
    }

    private fun checkCancellationState() {
        showLoading()
        // 查询当前用户的注销情况, 例如是否已经申请了注销
        lifecycleScope.launch {
            viewModel.checkCancellationState(onError = {
                runBlocking(Dispatchers.Main) {
                    dismissLoading()
                    Toaster.show(NetworkConstant.NETWORK_ERROR)
                }
            }).collect { result ->
                dismissLoading()

                val context = this@SystemSettingActivity
                val intent = if (result) {
                    Intent(context, AccountCancelResultActivity::class.java)
                } else {
                    Intent(context, AccountCancelActivity::class.java)
                }
                startActivity(intent)
            }
        }
    }
}