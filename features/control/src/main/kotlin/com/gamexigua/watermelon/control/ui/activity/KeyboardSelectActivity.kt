package com.gamexigua.watermelon.control.ui.activity

import android.content.Context
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView.OnItemClickListener
import android.widget.TextView
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.chad.library.adapter.base.BaseQuickAdapter
import com.chad.library.adapter.base.viewholder.QuickViewHolder
import com.hjq.toast.Toaster
import com.gamexigua.watermelon.control.databinding.ActivityKeyboardSelectBinding
import com.gamexigua.watermelon.control.viewmodel.KeyboardSelectViewModel
import com.gamexigua.watermelon.core.base.ui.activity.BaseActivity
import com.gamexigua.watermelon.core.base.utils.BarUtils
import com.gamexigua.watermelon.core.common.constant.ACTIVITY_KEYBOARD_EDIT
import com.gamexigua.watermelon.core.common.constant.ACTIVITY_KEYBOARD_SELECT
import com.gamexigua.watermelon.core.model.game.KeyboardCategory
import com.gamexigua.watermelon.core.model.game.KeyboardInfo
import com.orhanobut.logger.Logger
import com.gamexigua.watermelon.core.res.R as ResR
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import me.jessyan.autosize.utils.AutoSizeUtils

/**
 * 编辑键盘页面
 */
@AndroidEntryPoint
@Route(path = ACTIVITY_KEYBOARD_SELECT)
class KeyboardSelectActivity : BaseActivity<ActivityKeyboardSelectBinding>() {

    private val viewModel by viewModels<KeyboardSelectViewModel>()
    private lateinit var categoryAdapter: BaseQuickAdapter<KeyboardCategory, QuickViewHolder>
    private lateinit var keyboardAdapter: BaseQuickAdapter<KeyboardInfo, QuickViewHolder>

    override fun initView(savedInstanceState: Bundle?) {

        BarUtils.addMarginTopEqualStatusBarHeight(this, binding.toolbar)
        BarUtils.setStatusBarLightMode(this, true)

        binding.toolbarBack.setOnClickListener {
            finish()
        }

        // 请求游戏键盘
        initCategory()
        initKeyboardRecycle()
    }

    private fun initCategory() {
        categoryAdapter = object : BaseQuickAdapter<KeyboardCategory, QuickViewHolder>() {
            override fun onBindViewHolder(holder: QuickViewHolder, position: Int, item: KeyboardCategory?) {
                (holder.itemView as TextView).text = item?.name
            }

            override fun onCreateViewHolder(context: Context, parent: ViewGroup, viewType: Int): QuickViewHolder {
                val textView = TextView(context)
                textView.setTextColor(ContextCompat.getColor(context, ResR.color.black))
                textView.gravity = Gravity.CENTER
                val height = AutoSizeUtils.dp2px(context, 45f)
                textView.layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, height)
                return QuickViewHolder(textView)
            }
        }

        binding.recyclerViewLeft.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewLeft.adapter = categoryAdapter

        categoryAdapter.setOnItemClickListener { adapter, view, position ->
            adapter.getItem(position)?.let { keyboardCategory ->
                getKeyboardList(keyboardCategory.id)
            }
        }

        lifecycleScope.launch {
            viewModel.getKeyboardCategoryList().collectLatest { keyboardCategoryList ->
                categoryAdapter.submitList(keyboardCategoryList)
                keyboardCategoryList.firstOrNull()?.let { keyboardCategory ->
                    getKeyboardList(keyboardCategory.id)
                }
            }
        }
    }

    private fun initKeyboardRecycle() {
        keyboardAdapter = object : BaseQuickAdapter<KeyboardInfo, QuickViewHolder>() {
            override fun onBindViewHolder(holder: QuickViewHolder, position: Int, item: KeyboardInfo?) {
                (holder.itemView as TextView).text = item?.hotkeyName
            }

            override fun onCreateViewHolder(context: Context, parent: ViewGroup, viewType: Int): QuickViewHolder {
                val textView = TextView(context)
                textView.setTextColor(ContextCompat.getColor(context, ResR.color.black))
                textView.gravity = Gravity.CENTER
                val height = AutoSizeUtils.dp2px(context, 45f)
                textView.layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, height)
                return QuickViewHolder(textView)
            }
        }

        keyboardAdapter.setOnItemClickListener { adapter, view, position ->
            adapter.getItem(position)?.let { keyboardInfo ->
                // 跳转编辑页面
                val keyboard = keyboardInfo.keyboard
//                val keyboard = keyboardInfo.getKeyboard()?.keyboard ?: ""
//                if (keyboard.isNotEmpty()) {
                ARouter.getInstance().build(ACTIVITY_KEYBOARD_EDIT)
                    .withString("keyboard", keyboard)
                    .withString("keyboard_name", keyboardInfo.hotkeyName)
                    .navigation()
//                } else {
//                    Toaster.show("此按键无法编辑异常,请联系开发")
//                }
            }
        }

        binding.recyclerViewRight.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewRight.adapter = keyboardAdapter
    }

    private fun getKeyboardList(categoryId: Int) {
        lifecycleScope.launch {
            viewModel.getKeyboardByCategoryId(categoryId).collectLatest { result ->
                keyboardAdapter.submitList(result)
            }
        }
    }
}