package com.gamexigua.watermelon.core.common.constant

/**
 * 支付入口运营位置ID
 */
object PayEntrancePosition {
    // 首页顶部右上角
    const val HOME_TOP = 1

    // 用户中心页
    const val USER_CENTER = 2

    // 排队弹窗秒进队列
    const val FAST_QUEUE = 3

    // 排队弹窗会员队列
    const val VIP_QUEUE = 4

    // 排队弹窗畅玩会员
    @Suppress("SpellCheckingInspection")
    const val SVIP_QUEUE = 5

    // 道具卡充值页金币
    const val ITEM_CARD_PAGE_GOLD_PAY = 6

    // 夜间活动
    const val NIGHT_ACTIVITY = 9

    // 首充弹窗 58、59、60
    const val FIRST_PAY = 58
    const val FIRST_PAY_1 = 58
    const val FIRST_PAY_2 = 59
    const val FIRST_PAY_3 = 60

    // 高配弹窗
    const val HIGH_CONFIG = 11

    // VIP 即将到期
    const val VIP_EXPIRING = 13

    // VIP 到期
    const val VIP_EXPIRES = 14

    // 远程页面余额不足弹窗/远程页面顶部余额不足浮窗
    const val REMOTE_PAGE_INSUFFICIENT_BALANCE = 16

    // 远程页面存档弹窗
    const val REMOTE_PAGE_GAME_ARCHIVE = 17

    // 远程页面会员充值弹窗
    const val REMOTE_PAGE_VIP_RECHARGE = 18

    // 远程页面游戏时长充值弹窗
    const val REMOTE_PAGE_GAME_DURATION_RECHARGE = 19

    // 远程页面挂机充值
    const val REMOTE_PAGE_HANG_UP_RECHARGE = 20

    // 远程页面待机时间选择充值
    const val REMOTE_PAGE_STANDBY_TIME = 21

    // 远程页面码率选择充值
    const val REMOTE_PAGE_BIT_RATE_RECHARGE = 22

    //远程页面待机10分钟会员充值（增值服务）
    const val STANDBY_DURATION_VIP = 21

    //远程页面高清选择会员充值（增值服务）
    const val HD_VIP = 22

    //下机后弹出弹窗（广告弹窗）
    const val AFTER_GETTING_OFF_THE_MACHINE = 23

    //连接使用30分钟以上弹出弹窗（广告弹窗）
    const val CONNECTED_FOR_MORE_THAN_30_MINUTES = 24

    //远程页面待机15分钟畅玩会员充值（增值服务）
    const val STANDBY_DURATION_S_VIP = 25

    //远程页面蓝光选择畅玩会员充值（增值服务）
    const val REMOTE_PAGE_BLU_RAY_SELECTION_S_VIP = 26

    //远程页面帧率选择60帧会员充值（增值服务）
    const val REMOTE_PAGE_FRAME_RATE_SELECTION_60_FRAMES_VIP = 27

    //游戏详情页右上方广告位（广告位）
    const val GAME_DETAILS_PAGE_TOP_RIGHT = 28

    //游戏详情页Banner广告位（广告位）
    const val GAME_DETAILS_PAGE_BANNER = 29

    //我的页面功能菜单广告位（广告位）
    const val MY_PAGE_FUNCTION_MENU = 30

    //悬浮窗广告位（广告位）
    const val SUSPENSION_WINDOW = 61

    //连接超时断开广告弹窗（广告弹窗）
    const val CONNECTION_TIMEOUT_DISCONNECT = 32

    //游戏连接中广告弹窗（广告弹窗）
    const val GAME_CONNECTION_IN_PROGRESS = 33

    //最近在玩广告弹窗（广告弹窗）
    const val PLAYING_RECENTLY = 34

    // 远程余额不足倒计时充值入口/远程锁屏页面
    const val REMOTE_PAGE_INSUFFICIENT_BALANCE_COUNTDOWN_TIME = 35

    //下机后弹出弹窗（广告弹窗）
    const val LOGIN_DIALOG = 37

    // 启动页广告
    const val SPLASH_AD = 38

    // 进入游戏排队广告位
    const val BEFORE_GAME_PLAY_ADVERT_QUEUE = 39

    // 进入游戏看视频增加10分钟时间广告位
    const val BEFORE_GAME_PLAY_ADVERT_TENMIN_TIME = 40

    // 余额不足看视频增加10分钟时间广告位
    const val INSUFFICIENT_BALANCE_ADVERT_TENMIN_TIME = 41

    // 首页 游戏条目中的夹杂广告位
    const val HOME_GAME_ITEM = 42

    //详情页广告
    const val ADVERTISEMENT_DISPLAY_COUNT_FOR_GAME_DETAIL = 43

    // 小熊云电脑 游戏详情页
    const val XIAO_XIONG_GAME_DETAIL = 47

    const val HOME_BANNER_1 = 48
    const val HOME_BANNER_2 = 49
    const val HOME_BANNER_3 = 50

    const val REMOTE_HANG_UP = 59

    /// 新版本时长包游戏详情页秒玩套餐信息
    const val NEW_DURATION_PACKAGE_PLAYER = 367

    /// 新版本时长包游戏详情页秒玩
    const val NEW_DURATION_PACKAGE_MAIN = 64

    // 余额不足
    const val INSUFFICIENT_BALANCE = 65

    // 用户中心页面，会员条目
    const val USER_CENTER_PAGE_MEMBER_PRIVILEGE_ITEM = 100001

    // 用户中心页面，充值中心
    const val USER_CENTER_PAGE_CLOUD_PAY_ITEM = 100002

    // 道具商城
    const val USER_CENTER_PAGE_ITEM_CARD_MALL_ITEM = 100003

    // 轮播图活动页
    const val CAROUSEL_MAP_ACTIVITY_PAGE_ITEM = 100004

    // 首页栏游戏商城
    const val HOME_SHOP_ITEM = 100005

    // 底部菜单栏游戏商城
    const val TAB_SHOP_ITEM = 100006

    // 我的里面游戏商城
    const val MINE_SHOP_ITEM = 100007

    // 一键开启游戏商城
    const val FILE_SETTING_SHOP_ITEM = 100008

    // 游戏详情页面标题入口的游戏商城
    const val GAME_DETAIL_SHOP_ITEM = 100009

    // steam存档开关游戏商城
    const val STEAM_FILE_SWITCH_SHOP_ITEM = 100010

    //使用此账号游戏商城
    const val GAME_USER_THE_ACCOUNT_SHOP_ITEM = 100011

    // 游戏详情展开页steam存档游戏商城
    const val GAME_DETAIL_STEAM_FILE_SHOP_ITEM = 100012

    // 游戏详情顶部游戏时长游戏商城
    const val GAME_DETAIL_TOP_SHOP_ITEM = 100013

    // 游戏详情DLC列表点击游戏商城
    const val GAME_DETAIL_DLC_CLICK_SHOP_ITEM = 100014

    // 我的里面金牌代练
    const val MINE_GAME_LEVELING = 100015
}

/**
 * 付费入口类型
 */
object PayEntranceType {

    // 跳转类型
    const val WEB = 1

    // 套餐类型
    const val PRODUCT = 2

    // 道具卡类型
    const val ITEM_CARD = 3

    //新增启动类型,目前仅需要展示“签到功能弹窗”
    const val NEW_STARTUP_TYPE = 6
}


/**
 * 用于 once ，上传 ad_show 日志
 */
object PayEntranceOnceTag {
    const val HOME_TOP_ADVERT_TAG = "homeTopAdvertTag"
    const val USER_CENTER_ADVERT_TAG = "userCenterAdvertTag"
    const val MY_PAGE_FUNCTION_MENU_TAG = "myPageFunctionMenuTag"
}
