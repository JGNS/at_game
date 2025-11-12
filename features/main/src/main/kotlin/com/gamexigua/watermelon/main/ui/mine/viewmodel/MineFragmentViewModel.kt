package com.gamexigua.watermelon.main.ui.mine.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gamexigua.watermelon.core.data.repository.UserRepository
import com.gamexigua.watermelon.core.data.repository.main.MineRepository
import com.gamexigua.watermelon.core.model.config.QQGroupConfig
import com.gamexigua.watermelon.core.model.user.UserRecentlyGame
import com.gamexigua.watermelon.main.R
import com.gamexigua.watermelon.main.ui.mine.entity.MineItemEntity
import com.gamexigua.watermelon.channel.Channel
import com.gamexigua.watermelon.core.common.manage.TokenManager
import com.gamexigua.watermelon.core.model.game.GameRecord
import com.gamexigua.watermelon.core.model.login.UserInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MineFragmentViewModel @Inject constructor(
    private val homeRepository: MineRepository,
    private val userRepository: UserRepository,
) : ViewModel() {

    var qqGroupConfig: QQGroupConfig? = null

    fun getGameOftenList(onError: (String) -> Unit = {}): Flow<List<GameRecord>> {
        return homeRepository.getGameOftenList(onError)
    }

    fun getUserInfo(token: String, onError: (String?) -> Unit = {}): Flow<UserInfo> {
        return homeRepository.getUserInfo(token, onError)
    }

    fun getMineItemEntitys(): MutableList<MineItemEntity> {
        val mineItemEntitys = mutableListOf<MineItemEntity>()

        val hideTaskCenter = false

        // 华为渠道不显示任务中心
//        if (!Channel.getDefault().isHUAWEI && !hideTaskCenter) {
//            mineItemEntitys.add(MineItemEntity(R.mipmap.img_mine_center_task_center, "任务中心", MineItemEntity.TASK_CENTER))
//        }

//        mineItemEntitys.add(MineItemEntity(R.mipmap.img_mine_card_mall, "道具商城", MineItemEntity.CARD_MALL))
        mineItemEntitys.add(
            MineItemEntity(
                R.mipmap.img_mine_redemption_code,
                "兑换码",
                MineItemEntity.REDEMPTION_CODE
            )
        )

        if (!Channel.getDefault().closeFeedback()) {
//            mineItemEntitys.add(MineItemEntity(R.mipmap.image_user_center_help, "意见反馈", MineItemEntity.FEEDBACK))
        }

        // mineItemEntitys.add(MineItemEntity(R.mipmap.img_mine_about_us, "关于我们", MineItemEntity.TAG_ABOUT_ME))
        // mineItemEntitys.add(MineItemEntity(R.mipmap.img_mine_kf, "专属客服", MineItemEntity.TAG_ABOUT_ME))
        // mineItemEntitys.add(MineItemEntity(R.mipmap.img_mine_logout, "注销账号", MineItemEntity.TAG_ABOUT_ME))
        mineItemEntitys.add(
            MineItemEntity(
                R.mipmap.img_mine_system_setting,
                "系统设置",
                MineItemEntity.TAG_SYSTEM_SETTING
            )
        )

        mineItemEntitys.add(MineItemEntity(R.mipmap.img_contact_customer_service, "联系客服", MineItemEntity.CONTACT_CUSTOMER_SERVICE))

//        mineItemEntitys.add(MineItemEntity(R.mipmap.img_mine_pangda_coin, "云币", MineItemEntity.TAG_PANGDA_COIN))

//        if (Channel.getDefault().isTEST) {
//            mineItemEntitys.add(MineItemEntity(R.mipmap.ic_launcher, "测试!", MineItemEntity.TAG_TEST))
//        }

        return mineItemEntitys
    }

    fun getQQGroupConfig(qqGroupConfigCallback: (config: QQGroupConfig) -> Unit) {
        if (this.qqGroupConfig != null) {
            qqGroupConfigCallback.invoke(this.qqGroupConfig!!)
        } else {
            viewModelScope.launch {
                userRepository.getQQGroupInfo().collect { config ->
                    this@MineFragmentViewModel.qqGroupConfig = config
                    qqGroupConfigCallback.invoke(config)
                }
            }
        }
    }
}