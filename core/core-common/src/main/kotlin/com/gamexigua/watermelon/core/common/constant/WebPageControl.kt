package com.gamexigua.watermelon.core.common.constant

import android.util.Log
import com.alibaba.android.arouter.launcher.ARouter
import com.gamexigua.watermelon.core.common.manage.UserManager
import com.gamexigua.watermelon.core.model.pay.PayEntranceAppBean

const val KEY_WEB_URL = "web_url"
const val KEY_PAY_ENTRANCE_APP_DATA = "pay_entrance_app_data"
const val KEY_SHOW_TOOLBAR = "show_toolbar"
const val KEY_TITLE = "title"
const val KEY_PARAMS = "params"
const val KEY_WEB_FROM = "web_from"


object WebFrom {
    /**
     * 来自于远程页面
     */
    const val FROM_REMOTE_KAOPUYUN = 1
}

/**
 * 跳转公共的 H5 页面
 * @param webUrl url
 * @param showToolbar 是否显示 toolbar
 * @from 从哪个页面跳转过来的
 */
fun toWebPage(
    webUrl: String,
    showToolbar: Boolean = false,
    title: String = "",
    params: String = "",
    webFrom: Int = -1,
) {
    Log.i("toWebPage", "webUrl: $webUrl")
    ARouter.getInstance().build(MAIN_ACTIVITY_WEB)
        .withString(KEY_WEB_URL, webUrl)
        .withBoolean(KEY_SHOW_TOOLBAR, showToolbar)
        .withString(KEY_TITLE, title)
        .withString(KEY_PARAMS, params)
        .withInt(KEY_WEB_FROM, webFrom)
        .navigation()
}

fun toWebPage(
    payEntranceAppBean: PayEntranceAppBean,
    showToolbar: Boolean = false,
) {
    ARouter.getInstance().build(MAIN_ACTIVITY_WEB)
        .withParcelable(KEY_PAY_ENTRANCE_APP_DATA, payEntranceAppBean)
        .withBoolean(KEY_SHOW_TOOLBAR, showToolbar)
        .navigation()
}


fun toFeedbackPage() {
//    val headImgUrl = if (UserManager.getUserInfo()?.headImg.isNullOrEmpty()) {
//        "https://dl.dongyue66.cn/img/icon_one.png"
//    } else {
//        UserManager.getUserInfo()?.headImg
//    }
//    val helpCenterUrl = "https://support.qq.com/product/603715"
//    val nickName = UserManager.getUserInfo()?.nickName
//    val openid = UserManager.getUserInfo()?.userId
//    val params = "nickname=$nickName&avatar=$headImgUrl&openid=$openid"
//
//    toWebPage(
//        helpCenterUrl,
//        showToolbar = true,
//        title = "意见反馈",
//        params = params
//    )
}

fun toMemberPrivilegePage(isFreeTimeChannel: Boolean, webFrom: Int = -1) {
//    if (isFreeTimeChannel) {
//        //免费渠道
//        toWebPage(AppConstant.WebUrl.MEMBER_PRIVILEGE_URL_RECHARGE_V2, webFrom = webFrom)
//    } else {
//        toWebPage(AppConstant.WebUrl.MEMBER_PRIVILEGE_URL, webFrom = webFrom)
//    }
    toWebPage(AppConstant.WebUrl.MEMBER_PRIVILEGE_URL_OPEN, webFrom = webFrom)
}