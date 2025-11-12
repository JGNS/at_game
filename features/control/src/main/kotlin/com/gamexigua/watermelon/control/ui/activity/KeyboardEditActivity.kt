package com.gamexigua.watermelon.control.ui.activity

import android.content.res.Resources
import android.os.Bundle
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.LinearLayout.LayoutParams
import android.widget.RelativeLayout
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.antong.keyboard.sa.GameController
import com.blankj.utilcode.util.ScreenUtils
import com.gamexigua.watermelon.control.databinding.ActivityKeyboardEditBinding
import com.gamexigua.watermelon.control.ui.dialog.SaveKeyboardConfigDialog
import com.gamexigua.watermelon.core.base.ui.activity.BaseControlActivity
import com.gamexigua.watermelon.core.common.constant.ACTIVITY_KEYBOARD_EDIT
import dagger.hilt.android.AndroidEntryPoint
import me.jessyan.autosize.AutoSizeCompat

/**
 * 编辑键盘页面
 */
@AndroidEntryPoint
@Route(path = ACTIVITY_KEYBOARD_EDIT)
class KeyboardEditActivity : BaseControlActivity<ActivityKeyboardEditBinding>() {

    /**
     * 虚拟按键配置json文件
     */
    @JvmField
    @Autowired(name = "keyboard")
    var keyboard = ""

    @JvmField
    @Autowired(name = "keyboard_name")
    var KeyboardName = ""

    private var customGamePadCfg = ""

    // Button选择列
    private lateinit var buttonList: LinearLayout
//    private lateinit var gamepadManager: GamepadManager

    // 键盘视图的父容器
    private lateinit var keyboardParent: RelativeLayout

    // 键盘视图
//    private lateinit var keyboardView: KeyboardView

    // 虚拟键盘视图的显示状态：true显示、false隐藏
    private var keyboardShowing = false

    // 虚拟按键视图的显示状态：true显示、false隐藏
    private var gamePadShowing = false

    // 虚拟按键视图的编辑状态：true编辑态、false非编辑态
    private var gamePadEditShowing = false

    override fun initView(savedInstanceState: Bundle?) {
        ARouter.getInstance().inject(this)
        initButtonList()
        initGamePad()
        initKeyboard()

//        if (keyboard.isNotEmpty()) {
//            customGamePadCfg = keyboard
//        } else {
//            customGamePadCfg = ResourceUtils.readAssets2String("xbox.cfg")
//        }

//        if (keyboard.isNotEmpty()) {
//            customGamePadCfg = formatGameadCfg(keyboard)
//        }
//        showCustomGamePad(true)
    }

    private fun formatGameadCfg(customGamePadCfg: String): String {
//        val listType = GsonUtils.getListType(BukayunKeyboardData::class.java)
//        val bukayunKeyboardData: List<BukayunKeyboardData> = GsonUtils.fromJson(customGamePadCfg, listType)
//        val list: List<BaseButtonModel> = VKToolFactory.bukayunKeyboardToTencentKeyboard(bukayunKeyboardData)
//        return GsonUtils.toJson(new arr)
        return "";
    }

    private fun initButtonList() {
        val lp = ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)

        buttonList = LinearLayout(this)
        buttonList.layoutParams = lp
        buttonList.orientation = LinearLayout.VERTICAL

        // 切换虚拟按键视图的编辑状态的按钮
        val mGamePadEditButton = Button(this)
        mGamePadEditButton.text = "编辑虚拟按键"
        mGamePadEditButton.setBackgroundColor(100)
        mGamePadEditButton.layoutParams = lp
        mGamePadEditButton.setOnClickListener { view: View? ->
            switchEditStatus(!gamePadEditShowing)
        }

        // 切换虚拟按键显示状态的按钮
        val mGamePadButton = Button(this)
        mGamePadButton.text = "虚拟按键"
        mGamePadButton.setBackgroundColor(100)
        mGamePadButton.layoutParams = lp
        mGamePadButton.setOnClickListener { view: View? ->
            showCustomGamePad(!gamePadShowing)
        }

        // 切换虚拟按键显示状态的按钮
        val saveButton = Button(this)
        saveButton.text = "保存"
        saveButton.setBackgroundColor(100)
        saveButton.layoutParams = lp
        saveButton.setOnClickListener { view: View? ->
            SaveKeyboardConfigDialog.show(this, KeyboardName, "测试占用，请勿使用！！")
        }

        val finishButton = Button(this)
        finishButton.text = "退出页面"
        finishButton.setBackgroundColor(100)
        finishButton.layoutParams = lp
        finishButton.setOnClickListener { view: View? ->
            finish()
        }

        // 切换虚拟键盘显示状态的按钮
//        val mKeyboardButton = Button(this)
//        mKeyboardButton.text = "虚拟键盘"
//        mKeyboardButton.setBackgroundColor(100)
//        mKeyboardButton.layoutParams = lp
//        mKeyboardButton.setOnClickListener { view: View? ->
//            showKeyboard(!keyboardShowing)
//        }
        buttonList.addView(mGamePadEditButton)
        buttonList.addView(mGamePadButton)
        buttonList.addView(saveButton)
        buttonList.addView(finishButton)
//        buttonList.addView(mKeyboardButton)

        // 添加到游戏视图上
        binding.renderViewParent.addView(buttonList)
    }

    private fun initGamePad() {
//        gamepadManager = GamepadManager(this)
//        gamepadManager.setEditListener { isChanged, config ->
//            if (isChanged) {
//                customGamePadCfg = config
//                val bukayunConfig = GsonUtils.toJson(VKToolFactory.tencentToBukayun(config))
//                SaveKeyboardConfigDialog.show(this, KeyboardName, bukayunConfig)
//            }
//            switchEditStatus(false)
//        }
//        val lp = ViewGroup.LayoutParams(
//            ViewGroup.LayoutParams.MATCH_PARENT,
//            ViewGroup.LayoutParams.MATCH_PARENT
//        )
//        addContentView(gamepadManager, lp)

        val gameController = GameController(this)
        gameController.layoutParams = LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        binding.renderViewParent.addView(gameController, 0)

//        // 显示虚拟手柄，从assets获取手柄数据
//        val assets = AssetHelper.loadTextFromAssets(this, "hand.json")
//        val controllerInfo = ControllerInfo()
//        val keyInfos = gameController.parseJsonCfg(assets)
//        controllerInfo.keyboard = keyInfos
//        controllerInfo.type = GameConstants.gamepadConfig
//        gameController.controllerType = AppVirtualOperateType.APP_STICK_XBOX
//        gameController.setControllerData(controllerInfo)
    }

    private fun initKeyboard() {
//        keyboardParent = RelativeLayout(this)
//        val lp = RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
//        addContentView(keyboardParent, lp)
//        keyboardView = KeyboardView(this)
//        val kbLp = RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
//        kbLp.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM)
//        keyboardView.layoutParams = kbLp
//        keyboardParent.addView(keyboardView)
//        keyboardParent.visibility = View.INVISIBLE
    }

    override fun setRemoteInfo(fps: String, rtt: String, bytesReceivedOnLine: Long) = Unit

    private fun switchEditStatus(enable: Boolean) {
        if (!gamePadShowing) {
            return
        }

//        if (enable) {
//            gamepadManager.editGamepad(customGamePadCfg)
//            buttonList.visibility = View.GONE
//        } else {
//            buttonList.visibility = View.VISIBLE
//            gamepadManager.showGamepad(customGamePadCfg) // 退出编辑态后加载布局
//        }
        gamePadEditShowing = enable
    }

    private fun showCustomGamePad(enable: Boolean) {
//        if (enable) {
//            keyboardParent.visibility = View.GONE
//            keyboardShowing = false
//            gamepadManager.visibility = View.VISIBLE
//
//            gamepadManager.showGamepad(customGamePadCfg)
//        } else {
//            gamepadManager.visibility = View.GONE
//        }
        gamePadShowing = enable
    }

    private fun showKeyboard(enable: Boolean) {
//        if (enable) {
//            gamepadManager.visibility = View.GONE;
//            gamePadShowing = false;
//            keyboardParent.visibility = View.VISIBLE;
//            keyboardView.resetKeyboard();
//        } else {
//            keyboardParent.visibility = View.GONE;
//        }
        keyboardShowing = enable;
    }

    override fun showFlotBallAd(): Boolean {
        return false
    }

    override fun onFirstFrameRenderedSuccess() = Unit

    override fun getResources(): Resources {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            if (ScreenUtils.isLandscape()) {
                AutoSizeCompat.autoConvertDensity(super.getResources(), 667.0f, true)
            } else {
                AutoSizeCompat.autoConvertDensity(super.getResources(), 360.0f, true)
            }
        }
        return super.getResources()
    }

}