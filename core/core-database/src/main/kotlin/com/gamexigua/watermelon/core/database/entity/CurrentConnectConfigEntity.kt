package com.gamexigua.watermelon.core.database.entity

import androidx.annotation.Keep
import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.gamexigua.watermelon.core.common.dispatch.DispatchBusiness
import com.gamexigua.watermelon.core.common.dispatch.PlatformType
import com.gamexigua.watermelon.core.model.game.Archives

const val CURRENT_CONNECT_CONFIG_ID = 0

const val CLOUD_UNKNOW = -1
const val CLOUD_PC = 0
const val CLOUD_GAME = 1
const val TENCENT_CLOUD_GAME = 2
const val HAI_MA_CLOUD_PHONE_GAME = 3
const val TENCENT_ANDROID_GAME = 4

@Entity
class CurrentConnectConfigEntity {
    @PrimaryKey(autoGenerate = false)
    var id: Int = CURRENT_CONNECT_CONFIG_ID


    /**
     * 平台类型
     * 1. 布卡云电脑
     * 2. 布卡云游戏
     * 3. 腾讯云游戏
     * 4. 腾讯云手游
     * 5. 易点玩云游戏
     * ...
     */
    @ColumnInfo(name = "platform_type")
    var platformType = PlatformType.UN_KNOW

    @ColumnInfo(name = "game_id")
    var gameId = 0

    // 配置 id，比如游戏区 id，内部测试 id
    @ColumnInfo(name = "server_config_id")
    var serverConfigId = 0

    // 地区id，比如华东D区，华东E区
    @ColumnInfo(name = "server_room_id")
    var serverRoomId = 0

    // 当前连接是否是重连
    @ColumnInfo(name = "is_reconnect")
    var isReconnect = false

    // 当前连接是否有排队
    @ColumnInfo(name = "is_queue")
    var isQueue = false

    // 开始排队的时间
    @ColumnInfo(name = "start_queue_time")
    var startQueueTime: Long = 0

    // 开始排队的时间
    @ColumnInfo(name = "finish_queue_time")
    var finishQueueTime: Long = 0

    // 调度信息
    @Embedded
    var dispatchEntity: DispatchEntity? = null

    // 排队的信息
    @Embedded
    var dispatchQueueEntity: DispatchQueueEntity? = null

    @ColumnInfo(name = "coturn")
    var coturn: String = ""

    /**
     * 1. CLOUD_GAME
     * 2. CLOUD_PC
     */
    var business = 0

    @ColumnInfo(name = "device_host_name")
    var deviceHostName = ""

    @ColumnInfo(name = "webrtc_address")
    var webrtcAddress = ""

    @ColumnInfo(name = "webrtc_address_backup")
    var webrtcAddressBackup = ""

    @ColumnInfo(name = "irdc_ws_address")
    var irdcWSAddress = ""

    @ColumnInfo(name = "irdc_ws_address_backup")
    var irdcWSAddressBackup = ""

    @ColumnInfo(name = "ping_value")
    var pingValue = 0f

    // 易点玩用来定位用户机器问题和信息的，只有在易点玩机房才会用到
    @ColumnInfo(name = "cluster_id")
    var clusterId = 0

    @ColumnInfo(name = "tencent_game_local_session")
    var tencentGameLocalSession = ""

    @ColumnInfo(name = "tencent_game_server_session")
    var tencentGameServerSession = ""

    // 靠谱云
    @Embedded
    var KaoPuGameExtra: KaoPuCloudExtra? = null

    // 海马云游戏名称
    @Embedded
    var hmcpExtra: HmcpExtra? = null

    // 海马云游戏名称
    @Embedded
    var anTongExtra: AnTongExtra? = null

    // 后台控制要连接的机房
    @ColumnInfo(name = "target")
    var target = ""

    // 附带的存档信息配置
    @Embedded
    var archives: Archives? = null

    val isCloudGame: Boolean
        get() = business == DispatchBusiness.CLOUD_GAME || business == DispatchBusiness.CLOUD_PHONE_GAME
}

@Keep
class KaoPuCloudExtra {
    @ColumnInfo(name = "kao_pu_session")
    var kaoPuSession: String = ""

    @ColumnInfo(name = "kao_pu_token")
    var KaoPuToken: String = ""
}

@Keep
class HmcpExtra {
    @ColumnInfo(name = "package_name")
    var packageName: String = ""
}

@Keep
class AnTongExtra {
    @ColumnInfo(name = "antong_package_name")
    var packageName: String = ""

    @ColumnInfo(name = "antong_param")
    var param: String = ""
}