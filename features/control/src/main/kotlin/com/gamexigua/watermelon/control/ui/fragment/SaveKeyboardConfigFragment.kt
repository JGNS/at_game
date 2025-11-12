package com.gamexigua.watermelon.control.ui.fragment

import android.content.Context
import android.graphics.Rect
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.blankj.utilcode.util.FileIOUtils
import com.blankj.utilcode.util.FileUtils
import com.blankj.utilcode.util.PathUtils
import com.blankj.utilcode.util.ToastUtils
import com.chad.library.adapter.base.BaseQuickAdapter
import com.chad.library.adapter.base.viewholder.QuickViewHolder
import com.hjq.toast.Toaster
import com.lxj.xpopup.XPopup
import com.lxj.xpopup.enums.PopupAnimation
import com.lxj.xpopup.enums.PopupPosition
import com.gamexigua.watermelon.control.R
import com.gamexigua.watermelon.control.databinding.DialogSaveKeyboardDialogBinding
import com.gamexigua.watermelon.control.ui.dialog.SaveKeyboardConfigDialog
import com.gamexigua.watermelon.control.viewmodel.SaveKeyboardConfigViewModel
import com.gamexigua.watermelon.core.base.ui.fragment.BaseBindingFragment
import com.gamexigua.watermelon.core.model.game.KeyboardCategory
import com.orhanobut.logger.Logger
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import me.jessyan.autosize.utils.AutoSizeUtils
import org.json.JSONObject
import java.io.File
import com.gamexigua.watermelon.core.res.R as ResR

@AndroidEntryPoint
class SaveKeyboardConfigFragment : BaseBindingFragment<DialogSaveKeyboardDialogBinding>() {

    private var dialogListener: SaveKeyboardConfigDialog.DialogListener? = null
    private val viewModel by viewModels<SaveKeyboardConfigViewModel>()
    private val keyboardCategoryList = mutableListOf<KeyboardCategory>()
    private var keyboardCategoryArray = arrayOf<String>()

    private var categoryIndex = 0
    private var keyboardType = TYPE_KEYBOARD

    companion object {
        const val TYPE_KEYBOARD = 1369890
        const val TYPE_VIRTUAL_HANDLE_KEY = 2

        private const val EXTRA_CONFIG_NAME = "extra_config_name"
        private const val EXTRA_CONFIG = "extra_config"

        fun newInstance(KeyboardName: String, keyboardConfig: String): SaveKeyboardConfigFragment {
            val bundle = Bundle()
            bundle.putString(EXTRA_CONFIG_NAME, KeyboardName)
            bundle.putString(EXTRA_CONFIG, keyboardConfig)
            val fragment = SaveKeyboardConfigFragment()
            fragment.arguments = bundle
            return fragment
        }
    }

    override fun initView(view: View, savedInstanceState: Bundle?) {
        binding.ivCloseDialog.setOnClickListener {
            dialogListener?.dialogDismiss()
        }

        binding.layoutEditCategory.setOnClickListener { categoryView ->
            showAsAttachListDialog(categoryView)
        }

        val keyboardConfigName = arguments?.getString(EXTRA_CONFIG_NAME, "") ?: ""
        binding.editKeyboardName.setText(keyboardConfigName)

        binding.tvDefine.setOnClickListener {
            var keyboardName = binding.editKeyboardName.text.toString()
            if (keyboardName.isNotEmpty()) {
                if (keyboardType == TYPE_VIRTUAL_HANDLE_KEY) {
                    if (!keyboardName.endsWith("(手柄)")) {
                        keyboardName += "(手柄)"
                    }
                }

                val keyboardConfig = arguments?.getString(EXTRA_CONFIG, "") ?: ""
                val result = saveCustomKeyboardConfig2File(keyboardConfig, keyboardName)
                if (result) {
                    ToastUtils.showShort(ResR.string.save_success)
                    this.dialogListener?.dialogDismiss()
                } else {
                    ToastUtils.showShort(ResR.string.save_failed)
                }
            } else {
                Toaster.show(ResR.string.input_config_name)
            }
        }

        binding.tvUpload.setOnClickListener {
            var keyboardName = binding.editKeyboardName.text.toString()
            if (keyboardName.isNotEmpty()) {
                if (keyboardType == TYPE_VIRTUAL_HANDLE_KEY) {
                    if (!keyboardName.endsWith("(手柄)")) {
                        keyboardName += "(手柄)"
                    }
                }

                val keyboardConfig = arguments?.getString(EXTRA_CONFIG, "") ?: ""
                val result = saveCustomKeyboardConfig2File(keyboardConfig, keyboardName)

                if (result) {
                    val categoryId = keyboardCategoryList[categoryIndex].id

//                    val keyConfig = JSONObject().apply {
//                        put("keyboard", keyboardConfig)
//                        put("keyboardType", 1)
//                    }.toString()

                    lifecycleScope.launch {
                        viewModel.uploadKeyboard(categoryId, keyboardConfig, keyboardName).collect { result ->
                            if (result) {
                                dialogListener?.dialogDismiss()
                                Toaster.show(ResR.string.upload_success)
                            } else {
                                Toaster.show(ResR.string.upload_failed)
                            }
                        }
                    }
                }
            } else {
                Toaster.show(ResR.string.input_config_name)
            }
        }

        initKeyboardRecyclerView()

        lifecycleScope.launch {
            checkUserExistsWhite()
            getKeyboardCategoryList()
        }
    }

    private suspend fun checkUserExistsWhite() {
        viewModel.checkUserExistsWhite().collect { exists ->
            if (exists) {
                binding.groupUpload.visibility = View.VISIBLE
            }
        }
    }

    /**
     * 初始化我的配置
     */
    private fun initKeyboardRecyclerView() {
        val saveKeyboardConfigAdapter = object : BaseQuickAdapter<File, QuickViewHolder>() {
            override fun onBindViewHolder(holder: QuickViewHolder, position: Int, item: File?) {
                holder.setText(R.id.tv_keyboard_name, item?.name)
            }

            override fun onCreateViewHolder(context: Context, parent: ViewGroup, viewType: Int): QuickViewHolder {
                return QuickViewHolder(R.layout.item_save_local_keyboard_name, parent)
            }
        }

        saveKeyboardConfigAdapter.setOnItemLongClickListener { adapter, view, position ->
            val item = adapter.getItem(position)
            FileUtils.delete(item)
            adapter.removeAt(position)
            return@setOnItemLongClickListener true
        }

        saveKeyboardConfigAdapter.setOnItemClickListener { adapter, view, position ->
            val item = adapter.getItem(position)
            val fileName = item?.name
            if (fileName?.isNotEmpty() == true) {
                binding.editKeyboardName.setText(fileName)
                binding.editKeyboardName.setSelection(fileName.length)
            }
        }

        binding.recyclerViewKeyboard.addItemDecoration(object : RecyclerView.ItemDecoration() {
            override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
                outRect.left = AutoSizeUtils.dp2px(context, 16f)
                outRect.right = AutoSizeUtils.dp2px(context, 16f)
                outRect.bottom = AutoSizeUtils.dp2px(context, 16f)
            }
        })

        binding.recyclerViewKeyboard.adapter = saveKeyboardConfigAdapter

        val cacheKeyboardPath = getCacheKeyboardPath()
        val listFilesInDir = FileUtils.listFilesInDir(cacheKeyboardPath) { o1, o2 ->
            ((o2?.lastModified() ?: 0) - (o1?.lastModified() ?: 0)).toInt()
        }
        saveKeyboardConfigAdapter.submitList(listFilesInDir)
    }

    private suspend fun getKeyboardCategoryList() {
        viewModel.getKeyboardCategoryList().collect { keyboardCategoryList ->
            keyboardCategoryList.forEach { keyboardCategory ->
                keyboardCategoryArray += keyboardCategory.name
            }

            this.keyboardCategoryList.clear()

            if (keyboardCategoryArray.isNotEmpty()) {
                this.keyboardCategoryList.addAll(keyboardCategoryList)
                binding.groupUpload.visibility = View.VISIBLE
                binding.layoutEditCategoryName.text = keyboardCategoryArray.firstOrNull()
            } else {
                binding.groupUpload.visibility = View.GONE
            }
        }
    }

    private fun showAsAttachListDialog(view: View) {
        XPopup.Builder(context)
            .hasShadowBg(false)
            .popupPosition(PopupPosition.Bottom)
            .isDarkTheme(true)
            .isViewMode(true)
            .popupAnimation(PopupAnimation.NoAnimation)
            .isCenterHorizontal(true)
            .atView(view)
            .asAttachList(keyboardCategoryArray, intArrayOf(), { position, text ->
                categoryIndex = position
                binding.layoutEditCategoryName.text = text
            }, 0, R.layout.item_upload_keyboard_category)
            .show()
    }

    private fun saveCustomKeyboardConfig2File(config: String, configName: String): Boolean {
        if (config.isEmpty() || configName.isEmpty()) {
            return false
        }

        val cacheKeyboardPath = getCacheKeyboardPath()
        FileUtils.createFileByDeleteOldFile(cacheKeyboardPath + configName)
        return FileIOUtils.writeFileFromString(
            cacheKeyboardPath + configName,
            config
        )
    }

    private fun getCacheKeyboardPath(): String {
        return "${PathUtils.getInternalAppDataPath()}/customKeyboard/"
    }

    fun setListener(dialogListener: SaveKeyboardConfigDialog.DialogListener) {
        this.dialogListener = dialogListener
    }

    override fun onDestroyView() {
        binding.recyclerViewKeyboard.adapter = null
        super.onDestroyView()
        this.dialogListener = null
    }
}
