package com.gamexigua.watermelon.core.common.constant

/**
 * @desc   路由路径
 * 命名规则：/开头并且必须大于两级，/模块/分类/具体名称
 * 比如: /模块名称/组件[activity]/组件名称
 *       /模块名称/服务[service]/服务名称
 */
//**********************跳转相关**********************

/**
 * 登录模块
 */
//登录页面
const val LOGIN_ACTIVITY_LOGIN = "/login/activity/login"

// 微信登录页面
const val LOGIN_ACTIVITY_LOGIN_WX = "/login/activity/loginWx"

// 输入验证码
const val LOGIN_ACTIVITY_INPUT_CODE = "/login/activity/input_code"

//注册页面
const val LOGIN_ACTIVITY_REGISTER = "/login/activity/register"

//隐私协议界面
const val Login_ACTIVITY_POLICY = "/login/activity/policy"

/**
 * 首页模块
 */
//首页
const val MAIN_ACTIVITY_HOME = "/main/activity/home"

// 搜索页面
const val MAIN_ACTIVITY_SEARCH = "/main/activity/search"

/**
 * 游戏详情页模块
 */
const val GAME_DETAIL_ACTIVITY_HOME = "/game_detail/activity/home"

/**
 * 远程控制页面
 */
const val ACTIVITY_URL_CONTROL_KAOPUYUN = "/control/kaopuyun"

/**
 * 海马云远程控制页面
 */
const val ACTIVITY_URL_CONTROL_HAIMAYUN = "/control/haimayun"

/**
 * 安通远程控制页面
 */
const val ACTIVITY_URL_CONTROL_ANTONG = "/control/antong"

/**
 * 键盘编辑页面
 */
const val ACTIVITY_KEYBOARD_EDIT = "/control/keyboard_edit"

/**
 * 服务器键盘选择页面
 */
const val ACTIVITY_KEYBOARD_SELECT = "/control/keyboard_select"

/**
 * 首页模块->兑换码
 */
const val MAIN_ACTIVITY_REDEMPTION_CODE = "/main/activity/redemption_code"

/**
 * 首页模块->公共的web页面
 */
const val MAIN_ACTIVITY_WEB = "/main/activity/web"

/**
 * 消息中心
 */
const val MAIN_MESSAGE_CENTER = "/main/activity/message_center"

/**
 * 首页模块->系统设置
 */
const val MAIN_ACTIVITY_SYSTEM_SETTING = "/main/activity/system_setting"

/**
 * 首页模块->测试模块页
 */
const val MAIN_ACTIVITY_TEST = "/main/activity/test"

//**********************服务相关**********************
/**
 * 主页模块-主页
 */
const val MAIN_SERVICE_HOME = "/main/service/home"

/**
 * 登录模块-登录服务
 */
const val LOGIN_SERVICE_LOGIN = "/login/service/login"

/**
 * 游戏详情页模块-主页
 */
const val GAME_DETAIL_SERVICE_HOME = "/game_detail/service/home"

/**
 * 调度信息模块
 */
const val CORE_DATA_SERVICE_DISPATCH = "/core_data/service/dispatch"

/**
 * 机房连接信息模块
 */
const val CORE_DATA_SERVICE_SERVER_ROOM = "/core_data/service/server_room"

/**
 * 远程控制模块
 */
const val REMOTE_CONTROL_SERVICE_CONTROL = "/remote_control/service/control"

/**
 * 弹窗模块
 */
const val DIALOG_SERVICE = "/main/service/dialog"