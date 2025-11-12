package com.gamexigua.watermelon.main.ui.activity.message

import android.graphics.Rect
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Route
import com.gamexigua.watermelon.core.base.ui.activity.BaseActivity
import com.gamexigua.watermelon.core.base.utils.BarUtils
import com.gamexigua.watermelon.core.common.constant.MAIN_MESSAGE_CENTER
import com.gamexigua.watermelon.main.databinding.ActivityMessageCenterBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import me.jessyan.autosize.utils.AutoSizeUtils

/**
 * 消息中心
 */
@Route(path = MAIN_MESSAGE_CENTER)
@AndroidEntryPoint
class MessageCenterActivity : BaseActivity<ActivityMessageCenterBinding>() {

    private val viewModel by viewModels<MessageCenterViewModel>()
    private lateinit var systemMessageAdapter: SystemMessageAdapter

    override fun initView(savedInstanceState: Bundle?) {
        BarUtils.addMarginTopEqualStatusBarHeight(this, binding.toolbar)
        BarUtils.setStatusBarLightMode(this, true)

        binding.toolbarBack.setOnClickListener {
            finish()
        }

        lifecycleScope.launch {
            viewModel.getMessageNotifyListData().collect { systemMessage ->
                systemMessageAdapter.submitList(systemMessage)
            }
        }

        systemMessageAdapter = SystemMessageAdapter(mutableListOf())
        binding.recyclerViewMessage.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewMessage.adapter = systemMessageAdapter
        binding.recyclerViewMessage.addItemDecoration(object : RecyclerView.ItemDecoration() {
            override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
                val top = AutoSizeUtils.dp2px(this@MessageCenterActivity, 14f)
                val bottom = AutoSizeUtils.dp2px(this@MessageCenterActivity, 10f)
                outRect.set(0, top, 0, bottom)
            }
        })
    }
}