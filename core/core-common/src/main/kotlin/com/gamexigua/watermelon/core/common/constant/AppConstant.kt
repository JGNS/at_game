package com.gamexigua.watermelon.core.common.constant


object AppConstant {
    //开源版本配置↓↓↓,连带修改：jks，包名，

    var DOMIN_OPEN = ""
    var WX_APP_ID_OPEN = ""
    var WX_SECRET_OPEN = ""
    var APP_KEY_OPEN = "" //管理后台需要key,与WX_APP_ID_OPEN，WX_SECRET_OPEN 一一对应
    var WEIXIN_REFERER = ""
    var AppName: String = ""
    var FLAVOR = ""

    //开源版本配置↑↑↑

    const val HTTP_URL = ""
    const val HTTP_DL_TLHCXM_TOP_URL = ""
    const val HTTP_M_TAOBAO_URL = ""

    // 3A 存档api
    const val HTTP_3A_ARCHIVES = ""

    const val WEB_BASE_URL_SHOP = ""
    const val WEB_BASE_URL_H5 = ""



    const val BASE_PATH_V1 = "/api/v1/cloud_pc"
    const val BASE_PATH_V2 = "/api/v2/cloud_pc"

    const val LOGIN_KIND = 1

    // 代表布卡云机房暂时屏蔽
    const val BKY_CLOSE = true

    const val kefu_qq = "3948139173"

    object WebUrl {
        // 会员中心->时长版

        //微信支付
        val MEMBER_PRIVILEGE_URL_OPEN =
            "$WEIXIN_REFERER/#/pages/recharge/recharge?source=android"
        const val MEMBER_PRIVILEGE_URL = "$WEB_BASE_URL_SHOP/appH5/index.html#/"

        const val MEMBER_PRIVILEGE_URL_RECHARGE_V2 =
            "$WEB_BASE_URL_SHOP/appH5/index.html#/recharge_v2"

        // 道具商城Url
        const val CARD_MALL_URL = "$WEB_BASE_URL_SHOP/h5Android/index.html#/shopCard"

        // 隐私协议
        val PRIVACY_AGREEMENT = "$WEIXIN_REFERER/#/pages/agreement/privacy-policy"

        //联系客服
        val CUSTOMER_SERVICE = "$WEIXIN_REFERER/#/pages/contact/contact"

        // 用户协议
        val USER_AGREEMENT = "$WEIXIN_REFERER/#/pages/agreement/user-agreement"

        const val FIRST_PAY_URL = "${WEB_BASE_URL_SHOP}/appH5/index.html#/first?adId=18&position=10"

        const val TASK_CENTER = "${WEB_BASE_URL_SHOP}/appH5/index.html#/mission"

        // 胖哒币 Url
        const val PANGDA_COIN_URL = "${WEB_BASE_URL_SHOP}/appH5/index.html#/coinGoods"
    }
}