@file:Suppress("MemberVisibilityCanBePrivate")

package com.gamexigua.watermelon.core.base.mobileirdc.manage

import com.gamexigua.watermelon.core.base.utils.EncodeUtils
import org.json.JSONObject

object MobileirdcWebSocketData {

    const val CMD = "cmd"
    const val CMD_ID = "cmd_id"
    const val BODY = "body"
    const val UID = "uid"
    const val LOGIN = "login"
    const val TYPE = "type"
    const val HANDSHAKE = "handshake"
    const val HEARTBEAT = "heartbeat"
    const val REQUEST_DEV = "request_dev"
    const val HOSTNAME = "hostname"
    const val NEW_WEBRTC = "new_webrtc"
    const val ONTRIAL = "ontrial"
    const val REQUEST_LAST_DEV = "request_last_dev"
    const val CREATE_DESKTOP = "create_desktop"
    const val START_FC_GAME = "start_fc_game"
    const val REPORT_DEV_TYPE = "report_dev_type"
    const val MOUSE_STATUS = "mouse_status"
    const val MOUSE_ABS_EVENT_2 = "mouse_abs_event_2"
    const val IS_LEFT = "is_left"
    const val IS_KEY_DOWN = "is_key_down"
    const val POS_X = "pos_x"
    const val POS_Y = "pos_y"
    const val REPORT_USER_INFO = "report_user_info"
    const val CHANGE_OSS_ARCHIVE_STATUS = "change_oss_archive_status"
    const val SET_DEV_FREE_TIMEOUT = "set_dev_free_timeout"

    // 获取腾讯云重连历史设备
    const val TX_GET_HISTORY_SESSION = "tx_get_history_session"

    const val IS_LEFT_KEY_DOWN = "is_left_keydown"
    const val IS_MIDDLE_KEY_DOWN = "is_middle_keydown"
    const val IS_RIGHT_KEY_DOWN = "is_right_keydown"
    const val MOUSE_ABS_EVENT = "mouse_abs_event"
    const val MOUSE_WHEEL = "mouse_wheel"
    const val KEY_EVENT = "key_event"
    const val COMMAND_LINE = "command_line"
    const val WHEEL_VALUE = "wheel_value"
    const val COMMAND = "command"
    const val TELL_ME = "tell_me"
    const val PHONE = "phone"
    const val WIDTH = "width"
    const val HEIGHT = "height"
    const val FPS = "fps"
    const val BPS = "bps"
    const val LOGOUT = "logout"
    const val CHANGE_RESOLUTION = "change_resolution"
    const val CHANGE_BITRATE = "change_bitrate"
    const val GET_SESSION_INFO = "get_session_info"
    const val START_CLOUD_GAME = "start_cloud_game"
    const val FROZEN_QUEUE_STATUS = "frozen_queue_status"
    const val GAME_ID = "game_id"
    const val IS_FROZEN_QUEUE = "is_frozen_queue"
    const val TX_GAME_ID = "tx_game_id"
    const val RUN_OUT_OF_TIME = "run_out_of_time"
    const val DYNAMIC_RATE = "dynamic_rate"
    const val FROM_CHANNEL = "from_channel"
    const val CHANNEL = "channel"
    const val GAME_PAD_CONTROL = "game_pad_control"
    const val BUTTONS = "buttons"
    const val KEYBOARD = "keyboard"
    const val JOYPAD_KEYBOARD = "JOYPAD_keyboard"
    const val REBOOT_AND_RELEASE = "reboot_and_release"
    const val UNEXPECT = "unexpect"
    const val ON_QUEUE = "on_queue"
    const val GOODBYE = "goodbye"
    const val DEV_SUCCESS = "dev_success"
    const val TX_GROUP_ID = "tx_group_id"
    const val DC_ID = "dc_id"
    const val USER_CHARGE2_USE_COIN = "user_charge2_use_coin"

    const val USERNAME = "username"
    const val PASSWORD = "password"
    const val MODE_PATH = "mode_path"
    const val CLIENT_SESSION = "client_session"
    const val GAME_PLATFORM = "game_platform"
    const val OSS_BEGIN_UPLOAD = "oss_begin_upload"

    const val LEVEL = "level"

    // 取值 0-255
    const val LEFT_TRIGGER = "left_trigger"

    // 取值 0-255
    const val RIGHT_TRIGGER = "right_trigger"

    // 左指杆x轴值 取值范围 -32768 到 32767
    const val THUMB_LX = "thumb_LX"

    //左指杆y轴值 取值范围 -32768 到 32767
    const val THUMB_LY = "thumb_LY"

    // 右指杆x轴值 取值范围 -32768 到 32767
    const val THUMB_RX = "thumb_RX"

    // 右指杆y轴值 取值范围 -32768 到 32767
    const val THUMB_RY = "thumb_RY"

    const val GAME_NOTIFICATION = "game_notification"

    const val UPLOAD_FILE_ACTION = "oss_upload_file"

    const val CLOUDPC_LOADING = "cloudpc_loading"

    const val CREATE_SESSION = "create_session"
    const val RELEASE_SESSION = "release_session"
    const val OSS_CHECK_CHANGE_FILE = "oss_check_change_file"
    const val SPEED_SWITCH = "speed_switch"
    const val CODE = "code"

    const val CHECK_DC_LIST = "check_dc_list"
    const val DC_LIST = "dc_list"
    const val TOO_LONG_NOT_CONTROL = "too_long_not_control"

    const val TENCENT_type = "type"
    const val TENCENT_GAME_PAD_CONNECT = "gamepadconnect"
    const val TENCENT_GAME_PAD_DIS_CONNECT = "gamepaddisconnect"
    const val TENCENT_GAME_PAD_KEY = "gamepadkey"
    const val TENCENT_AXIS_LEFT = "axisleft"
    const val TENCENT_AXIS_RIGHT = "axisright"
    const val TENCENT_LT = "lt"
    const val TENCENT_RT = "rt"

    const val TENCENT_KEY = "key"
    const val TENCENT_DOWN = "down"
    const val TENCENT_X = "x"
    const val TENCENT_Y = "y"
    const val DESKTOP_LOST = "desktop_lost"
    const val USE_FAST_QUEUE_PROP = "use_fast_queue_prop"
    const val TOKEN = "token"
    const val USER_ID = "user_id"

    //修复或者重启游戏
    const val RESTART_GAME = "restart_cloud_game"
    const val GET_THIRD_PARTY_TOKEN = "get_third_party_token"
    const val HANGUP = "hangup"

    //游戏账号，用于腾讯云上号助手
    const val GAME_USER = "game_user"

    //游戏密码，用于腾讯云上号助手
    const val GAME_PWD = "game_pwd"

    fun getHeartBeatMessage(cmdId: Int = 9999): String = JSONObject().apply {
        put(CMD, HEARTBEAT)
        put(CMD_ID, cmdId)
    }.toString()

    fun getLoginMessage(token: String, userId: String): String = JSONObject().apply {
        put(CMD, LOGIN)

        put(BODY, JSONObject().apply {
            put("token", token)
            put("user_id", userId)
        })
    }.toString()

    /**
     * @param isClodPc 只有确认是云游戏的情况下才为true，其他情况下，云电脑，云手游则都为false
     */
    fun getHandshakeMessage(
        isClodPc: Boolean,
        gameId: Int = 0,
        modelName: String,
        sn: String,
        cpuName: String
    ): String = JSONObject().apply {
        put(CMD, HANDSHAKE)
        put(BODY, JSONObject().apply {
            put("dev", "android")
            put("type", 1)
            put("is_cloud_game", !isClodPc)
            if (!isClodPc) {
                put("game_id", gameId)
            }
            put("dev_info_json", JSONObject().apply {
                put("model_name", modelName)
                put("sn", sn)
                put("cpu", cpuName)
            }.toString())
        })
    }.toString()

    fun getHandshakeMessageByDispatch(
        token: String,
        userId: String,
        platform: String = "android",
        business: Int,
        cmdId: Int = 9999,
        modelName: String,
        sn: String,
        cpuName: String,
    ): String = JSONObject().apply {
        put(CMD, HANDSHAKE)
        put(CMD_ID, cmdId)
        put(BODY, JSONObject().apply {
            put("token", token)
            put("user_id", userId)
            put("platform", platform)
            put("business", business)
            put("dev_info_json", JSONObject().apply {
                put("model_name", modelName)
                put("sn", sn)
                put("cpu", cpuName)
            }.toString())
        })
    }.toString()

    fun getRequestDevMessage(uid: Long, hostName: String): String = JSONObject().apply {
        put(CMD, REQUEST_DEV)
        put(BODY, JSONObject().apply {
            put(UID, uid)
            put(HOSTNAME, hostName)
        })
    }.toString()

    fun getRequestLastDevMessage(uid: Long): String = JSONObject().apply {
        put(CMD, REQUEST_LAST_DEV)
        put(BODY, JSONObject().apply {
            put(UID, uid)
        })
    }.toString()

    @Suppress("unused")
    fun getOntrialEvent(): String {
        return JSONObject().apply {
            put(CMD, ONTRIAL)
        }.toString()
    }

    fun getCreateDesktopMessage(uid: Long, newWebRTCState: Boolean = false): String =
        JSONObject().apply {
            put(CMD, CREATE_DESKTOP)
            put(BODY, JSONObject().apply {
                put(UID, uid)
                put(NEW_WEBRTC, newWebRTCState)
            })
        }.toString()

    fun getTencentCreateSessionMessage(
        txGameId: String,
        gameId: String,
        clintSession: String,
        gameUser: String,
        gamePwd: String
    ): String = JSONObject().apply {
        put(CMD, CREATE_SESSION)
        put(BODY, JSONObject().apply {
            put(TX_GAME_ID, txGameId)
            put(GAME_ID, gameId)
            put(CLIENT_SESSION, clintSession)
            put(GAME_USER, gameUser)
            put(GAME_PWD, gamePwd)
        })
    }.toString()

    /**
     * 易点玩 create_session
     */
    fun getCreateSessionMessage(): String = JSONObject().apply {
        put(CMD, CREATE_SESSION)
    }.toString()

    fun getTencentReleaseSessionMessage(): String = JSONObject().apply {
        put(CMD, RELEASE_SESSION)
    }.toString()

    fun startFcGame(phone: String, gameName: String): String = JSONObject().apply {
        put(CMD, START_FC_GAME)
        put(BODY, JSONObject().apply {
            put(PHONE, phone)
            put("game_name", gameName)
            put("video_codec", "VP8")
        })
    }.toString()

    fun getReportDevTypeMessage(
        channel: String,
        userId: String,
        registerDay: Long,
        registerChannel: String,
        registerPlatform: String,
    ): String = JSONObject().apply {
        put(CMD, REPORT_DEV_TYPE)
        put(BODY, JSONObject().apply {
            put(TYPE, "android")
            put("user_id", userId)
            put("channel", channel)
            put("register_day", registerDay)
            put("register_channel", registerChannel)
            put("register_platform", registerPlatform)
        })
    }.toString()

    /**
     * 上报用户信息
     */
    fun getReportUserInfoMessage(
        channel: String,
        phone: String,
        user_id: String,
        vip_level: Int,
        register_day: Int,
        register_channel: String,
        register_platform: String,
        isCloudGame: Boolean
    ): String = JSONObject().apply {
        put(CMD, REPORT_USER_INFO)
        put(BODY, JSONObject().apply {
            put(TYPE, "android")
            put("phone", phone)
            put("user_id", user_id)
            put("vip_level", vip_level)
            put("register_day", register_day)
            put("register_channel", register_channel)
            put("register_platform", register_platform)
            put("channel", channel)
            put("is_cloud_game", isCloudGame)
        })
    }.toString()

    /**
     * 设置待机时间
     */
    fun getSetDevFreeTimeoutMessage(
        token: String,
        vip_level: Int,
        duration: Int,
    ): String = JSONObject().apply {
        put(CMD, SET_DEV_FREE_TIMEOUT)
        put(BODY, JSONObject().apply {
            put("token", token)
            put("vip_level", vip_level)
            put("duration", duration)
        })
    }.toString()

    /**
     * 存档开启关闭指令
     */
    fun getChangeOssArchiveStatusMessage(token: String, is_open: Boolean): String = JSONObject().apply {
        put(CMD, CHANGE_OSS_ARCHIVE_STATUS)
        put(BODY, JSONObject().apply {
            put("token", token)
            put("is_open", is_open)
        })
    }.toString()

    /**
     * 发送鼠标事件相对坐标
     */
    fun getMouseAbsEvent2(
        isLeftKeyDown: Boolean,
        isRightKeyDown: Boolean,
        isMiddleKeyDown: Boolean,
        posX: Int,
        posY: Int,
        is_x_relative: Boolean = false,
        is_y_relative: Boolean = false,
    ) = JSONObject().apply {
        put(CMD, MOUSE_ABS_EVENT_2)
        put(BODY, JSONObject().apply {
            put(IS_LEFT_KEY_DOWN, isLeftKeyDown)
            put(IS_RIGHT_KEY_DOWN, isRightKeyDown)
            put(IS_MIDDLE_KEY_DOWN, isMiddleKeyDown)
            put(POS_X, posX)
            put(POS_Y, posY)
            put("is_x_relative", is_x_relative)
            put("is_y_relative", is_y_relative)
        })
    }.toString()

    /**
     * 发送鼠标滚轮事件
     */
    fun getMouseWheelEvent(wheelValue: Int) = JSONObject().apply {
        put(CMD, MOUSE_WHEEL)
        put(BODY, JSONObject().apply {
            put(WHEEL_VALUE, wheelValue)
        })
    }.toString()

    /**
     * 发送键盘事件
     */
    fun getKeyboardEvent(keyboardEventJsonObject: JSONObject) = JSONObject().apply {
        put(CMD, KEY_EVENT)
        put(BODY, keyboardEventJsonObject)
    }.toString()

    /**
     * 任务管理器
     */
    fun getTaskManagerEvent(): String = JSONObject().apply {
        put(CMD, COMMAND_LINE)
        put(BODY, JSONObject().apply {
            put(COMMAND, "taskmgr.exe")
        })
    }.toString()

    /**
     * 发送手机号码
     */
    fun getSendUserNumberEvent(phone: String): String = JSONObject().apply {
        put(CMD, TELL_ME)
        put(BODY, JSONObject().apply {
            put(PHONE, phone)
        })
    }.toString()

    /**
     * 修改pc端分辨率
     */
    fun getChangeResolutionEvent(width: Int, height: Int): String = JSONObject().apply {
        put(CMD, CHANGE_RESOLUTION)
        put(BODY, JSONObject().apply {
            put(WIDTH, width)
            put(HEIGHT, height)
        })
    }.toString()

    /**
     * 修改 WebRTC fps 和 bps
     */
    fun getChangeBitrateEvent(fps: Int, bps: Int): String = JSONObject().apply {
        put(CMD, CHANGE_BITRATE)
        put(BODY, JSONObject().apply {
            put(FPS, fps)
            put(BPS, bps * 1000)
        })
    }.toString()

    /**
     * 修改靠谱云视频等级
     */
    fun getChangeBitrateEventByKaoPu(level: Int): String = JSONObject().apply {
        put(CMD, CHANGE_BITRATE)
        put(BODY, JSONObject().apply {
            put(LEVEL, level)
        })
    }.toString()

    /**
     * 修改 WebRTC fps 和 bps
     */
    fun getChangeBitrateEvent(width: Int, height: Int, fps: Int, bps: Int, dynamicRate: Int): String =
        JSONObject().apply {
            put(CMD, CHANGE_BITRATE)
            put(BODY, JSONObject().apply {
                put(WIDTH, width)
                put(HEIGHT, height)
                put(FPS, fps)
                put(BPS, bps * 1000)
                put(DYNAMIC_RATE, dynamicRate)
            })
        }.toString()

    /**
     * 动态设置，比如单独设置某一个
     */
    fun getChangeBitrateEvent(jsonObject: JSONObject): String = JSONObject().apply {
        put(CMD, CHANGE_BITRATE)
        put(BODY, jsonObject)
    }.toString()

    /**
     * 修改 WebRTC fps 和 bps
     */
    fun getLogoutEvent(): String = JSONObject().apply {
        put(CMD, LOGOUT)
    }.toString()

    fun getGoodByteEvent(cmdId: Int = 9999): String = JSONObject().apply {
        put(CMD, GOODBYE)
        put(CMD_ID, cmdId)
    }.toString()

    /**
     * 获取session信息请求 get_session_info 用于评价接口
     */
    fun getSessionInfo(): String = JSONObject().apply {
        put(CMD, GET_SESSION_INFO)
    }.toString()

    fun base64Encode2String(message: String): String = base64Encode2String(message.toByteArray())

    fun base64Encode2String(byteArray: ByteArray): String = EncodeUtils.base64Encode2String(byteArray)

    /**
     * 默认的方式启动游戏
     */
    fun getStartCloudGameEvent(gameId: Int): String = JSONObject().apply {
        put(CMD, START_CLOUD_GAME)
        put(BODY, JSONObject().apply {
            put(GAME_ID, gameId.toString())
        })
    }.toString()

    /**
     * 客户端通知调度冻结排队 请求
     * @param isForzen  true表示冻结排队 false表示不冻结。冻结排队必须由客户端解冻结
     */
    fun getForzenQueueStatusEvent(isForzen: Boolean): String = JSONObject().apply {
        put(CMD, FROZEN_QUEUE_STATUS)
        put(BODY, JSONObject().apply {
            put(IS_FROZEN_QUEUE, isForzen)
        })
    }.toString()

    /**
     * 通过帐号助手启动游戏
     */
    fun startCloudGameEvent(
        gameId: String,
        username: String,
        password: String,
        modePath: String,
        gamePlatform: String
    ): String = JSONObject().apply {
        put(CMD, START_CLOUD_GAME)
        put(BODY, JSONObject().apply {
            put(GAME_ID, gameId)
            put(USERNAME, username)
            put(PASSWORD, password)
            put(MODE_PATH, modePath)
            put(GAME_PLATFORM, gamePlatform)
        })
    }.toString()

    /**
     * 客户端通知上传存档
     */
    fun uploadFileEvent(): String = JSONObject().apply {
        put(CMD, UPLOAD_FILE_ACTION)
    }.toString()

    /**
     * 客户端通知调度用户使用了秒进卡 请求
     */
    fun useFastQueueProp(token: String, userId: String): String {
        return JSONObject().apply {
            put(CMD, USE_FAST_QUEUE_PROP)
            put(BODY, JSONObject().apply {
                put(TOKEN, token)
                put(USER_ID, userId)
            })
        }.toString()
    }

    /**
     * 腾讯云重连历史设备
     */
    fun getTencentHistorySession(
        txGameId: String,
        clintSession: String,
        gameUser: String,
        gamePwd: String
    ) = JSONObject().apply {
        put(CMD, TX_GET_HISTORY_SESSION)
        put(BODY, JSONObject().apply {
            put(TX_GAME_ID, txGameId)
            put(CLIENT_SESSION, clintSession)
            put(GAME_USER, gameUser)
            put(GAME_PWD, gamePwd)
        })
    }.toString()

    const val XINPUT_GAMEPAD_A = 0x1000
    const val XINPUT_GAMEPAD_B = 0x2000
    const val XINPUT_GAMEPAD_X = 0x4000
    const val XINPUT_GAMEPAD_Y = 0x8000

    const val XINPUT_GAMEPAD_DPAD_UP = 0x0001
    const val XINPUT_GAMEPAD_DPAD_DOWN = 0x0002
    const val XINPUT_GAMEPAD_DPAD_LEFT = 0x0004
    const val XINPUT_GAMEPAD_DPAD_RIGHT = 0x0008

    const val XINPUT_GAMEPAD_START = 0x0010
    const val XINPUT_GAMEPAD_BACK = 0x0020

    const val XINPUT_GAMEPAD_LEFT_THUMB = 0x0040
    const val XINPUT_GAMEPAD_RIGHT_THUMB = 0x0080
    const val XINPUT_GAMEPAD_LEFT_SHOULDER = 0x0100

    const val XINPUT_GAMEPAD_RIGHT_SHOULDER = 0x0200

    //腾讯的键位
    const val TENCENT_KEY_CODE_A = 0x1000 // A 键值
    const val TENCENT_KEY_CODE_B = 0x2000 //B 键值
    const val TENCENT_KEY_CODE_X = 0x4000 // X 键值
    const val TENCENT_KEY_CODE_Y = 0x8000 // Y 键值
    const val TENCENT_KEY_CODE_START = 0x0010  //start 事件值
    const val TENCENT_KEY_CODE_SELECT = 0x20  //select 事件值

    const val TENCENT_KEY_CODE_LS = 0x40  //LS   左摇杆按下事件  对应腾讯手柄左摇杆垂直按下（L3）
    const val TENCENT_KEY_CODE_RS = 0x80  //RS   右摇杆按下事件   对应腾讯手柄右摇杆垂直按下（R3）

    const val TENCENT_KEY_CODE_L1 = 0x100  //手柄左触发键（L1）
    const val TENCENT_KEY_CODE_R1 = 0x200  //手柄右触发键（R1）

    const val TENCENT_KEY_CODE_UP = 0x01  //方向键事件值：向上键值
    const val TENCENT_KEY_CODE_DOWN = 0x02  //方向键事件值：向下键值
    const val TENCENT_KEY_CODE_LEFT = 0x04  //方向键事件值：向左键值
    const val TENCENT_KEY_CODE_RIGHT = 0x08  //方向键事件值：向右键值

    /**
     * 获取手柄的值
     */
    open fun getGamePadControlEvent(
        buttons: Int = 0,
        leftTrigger: Int = 0,
        rightTrigger: Int = 0,
        thumbLX: Int = 0,
        thumbLY: Int = 0,
        thumbRX: Int = 0,
        thumbRY: Int = 0,
    ): String {
        return JSONObject().apply {
            put(CMD, GAME_PAD_CONTROL)
            put(BODY, JSONObject().apply {
                put(BUTTONS, buttons)
                put(LEFT_TRIGGER, leftTrigger)
                put(RIGHT_TRIGGER, rightTrigger)
                put(THUMB_LX, thumbLX)
                put(THUMB_LY, thumbLY)
                put(THUMB_RX, thumbRX)
                put(THUMB_RY, thumbRY)
            })
        }.toString()
    }


    /**
     * 获取手柄的值
     */
    fun getFCGameKeyControlEvent(
        keyboard: Int = 0,
    ): String {
        return JSONObject().apply {
            put(CMD, JOYPAD_KEYBOARD)
            put(BODY, JSONObject().apply {
                put(KEYBOARD, keyboard)
            })
        }.toString()
    }

    /**
     * 检测存档文件是否更新
     */
    fun getOssCheckChangeFile(): String {
        return JSONObject().apply {
            put(CMD, OSS_CHECK_CHANGE_FILE)
        }.toString()
    }

    fun getCheckDcList(cmdId: Int = 9999, gameId: Int = 0): String {
        return JSONObject().apply {
            put(CMD, CHECK_DC_LIST)
            put(CMD_ID, cmdId)
            put(BODY, JSONObject().apply {
                put(GAME_ID, gameId)
            })
        }.toString()
    }

    /**
     * 云电脑的 DC list
     */
    fun getCheckDcListByCloudPc(
        cmdId: Int = 9999,
        dcId: Int,
        txGroupId: String,
        tvGameId: String,
    ): String {
        return JSONObject().apply {
            put(CMD, CHECK_DC_LIST)
            put(CMD_ID, cmdId)
            put(BODY, JSONObject().apply {
                put(GAME_ID, 0)
                put(DC_ID, dcId)
                put(TX_GROUP_ID, txGroupId)
                put(TX_GAME_ID, tvGameId)
            })
        }.toString()
    }

    /**
     * 腾讯虚拟手柄连接事件
     */
    fun tencentGamePadConnect(): String {
        return JSONObject().apply {
            put(TENCENT_type, TENCENT_GAME_PAD_CONNECT)
        }.toString()
        // Logger.i("tencentGamePadConnect: $event")
        // tencentSdk.sendRawEvent(event, call)
    }

    /**
     * 腾讯虚拟手柄断开连接事件
     */
    fun tencentGamePadDisConnect(): String {
        return JSONObject().apply {
            put(TENCENT_type, TENCENT_GAME_PAD_DIS_CONNECT)
        }.toString()
        // Logger.i("tencentGamePadDisConnect: $event")
        // tencentSdk.sendRawEvent(event)
    }

    /**
     * 腾讯云的键码转换
     */
    open fun getScanCodeForTencentCloudComputing(scanCode: Int): Int? {
        return when (scanCode) {
            25 -> TENCENT_KEY_CODE_A
            24 -> TENCENT_KEY_CODE_B
            22 -> TENCENT_KEY_CODE_X
            23 -> TENCENT_KEY_CODE_Y

            26 -> TENCENT_KEY_CODE_START
            27 -> TENCENT_KEY_CODE_SELECT

            21 -> TENCENT_KEY_CODE_LS  // LS
            20 -> TENCENT_KEY_CODE_RS // RS


            30 -> TENCENT_KEY_CODE_L1
            32 -> TENCENT_KEY_CODE_R1
            else -> -1
        }
    }

    /**
     * 腾讯按键事件  key 键值  down 为按下状态 ,true 为按下,false为弹起
     */
    fun getTencentGamePadButtonEvent(key: Int, down: Boolean): String {
        return JSONObject().apply {
            put(TENCENT_type, TENCENT_GAME_PAD_KEY)
            put(TENCENT_KEY, key)
            put(TENCENT_DOWN, down)
        }.toString()
    }

    /**
     * 手柄左摇杆事件
     */
    fun getTencentGamePadAxisLeft(x: Int, y: Int): String {
        return JSONObject().apply {
            put(TENCENT_type, TENCENT_AXIS_LEFT)
            put(TENCENT_X, x)
            put(TENCENT_Y, y)
        }.toString()
    }

    /**
     * 手柄右摇杆事件
     */
    fun getTencentGamePadAxisRight(x: Int, y: Int): String {
        return JSONObject().apply {
            put(TENCENT_type, TENCENT_AXIS_RIGHT)
            put(TENCENT_X, x)
            put(TENCENT_Y, y)
        }.toString()
    }

    /**
     * 手柄左触发键（L2）事件
     */
    fun getTencentGamePadL2(x: Int, down: Boolean): String {
        return JSONObject().apply {
            put(TENCENT_type, TENCENT_LT)
            put(TENCENT_X, x)
            put(TENCENT_DOWN, down)
        }.toString()
    }

    /**
     * 手柄右触发键（R2）事件
     */
    fun getTencentGamePadR2(x: Int, down: Boolean): String {
        return JSONObject().apply {
            put(TENCENT_type, TENCENT_RT)
            put(TENCENT_X, x)
            put(TENCENT_DOWN, down)
        }.toString()
    }

    fun restartGame(): String = JSONObject().apply {
        put(CMD, RESTART_GAME)
    }.toString()

    fun getThirdPartyToken(): String = JSONObject().apply {
        put(CMD, GET_THIRD_PARTY_TOKEN)
    }.toString()

    /**
     * 获取挂机配置
     * @param 单位 秒
     */
    fun getHangupMessage(hangupTime: Long): String = JSONObject().apply {
        put(CMD, HANGUP)
        put(BODY, JSONObject().apply {
            put("hangup_second", hangupTime)
        })
    }.toString()

    fun getPlayGame(cmdId: Int = 9999, token: String, userId: String) = JSONObject().apply {
        put(CMD, USER_CHARGE2_USE_COIN)
        put(CMD_ID, cmdId)
        put(BODY, JSONObject().apply {
            put(TOKEN, token)
            put(USER_ID, userId)
        })
    }.toString()
}

const val REASON_LOGIN_ERROR = "login_error"
const val REASON_REQUEST_LAST_DEV_ERROR = "request_last_dev_error"
const val REASON_REQUEST_DEV_ERROR = "request_dev_error"
const val REASON_CREATE_SESSION_ERROR = "create_session_error"
const val REASON_CREATE_DESKTOP_ERROR = "create_desktop_error"
const val REASON_CREATE_DESKTOP_TIMEOUT = "create_desktop_timeout"
const val REASON_GET_THIRD_PARTY_TOKEN_ERROR = "get_third_party_token_error"

// 获取 session 超时
const val REASON_CREATE_SESSION_TIMEOUT_LOGOUT = "create_session_timeout_logout"

const val REASON_DESKTOP_LOST = "reason_desktop_lost"

const val REASON_RUN_OUT_OF_TIME = "run_out_of_time"

// DL_LIST 为空
const val REASON_EMPTY_DC_LIST = "empty_dc_list"