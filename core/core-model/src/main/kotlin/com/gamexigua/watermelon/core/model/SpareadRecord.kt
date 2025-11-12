package com.gamexigua.watermelon.core.model

import android.os.Parcelable
import com.squareup.moshi.Json
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import kotlinx.parcelize.Parcelize
import kotlinx.parcelize.RawValue

@Parcelize
@JsonClass(generateAdapter = true)
data class SpareadRecord(
    @field:Json(name = "SpareadRecords")
    var spareadRecords: List<SpareadRecords>?,
    @field:Json(name = "Count")
    val count: Int
) : Parcelable

@Parcelize
@JsonClass(generateAdapter = true)
data class Sparead(

    @field:Json(name = "ID")
    var ID: Int? = null,
    @field:Json(name = "CreatedAt")
    var CreatedAt: String? = null,
    @field:Json(name = "UpdatedAt")
    var UpdatedAt: String? = null,
    @field:Json(name = "DeletedAt")
    var DeletedAt: String? = null,
    @field:Json(name = "name")
    var name: String? = null,
    @field:Json(name = "index")
    var index: Int? = null,
    @field:Json(name = "status")
    var status: Int? = null,
    @field:Json(name = "channel")
    var channel: String? = null,
    @field:Json(name = "platform_win")
    var platformWin: Int? = null,
    @field:Json(name = "platform_android")
    var platformAndroid: Int? = null,
    @field:Json(name = "platform_mac")
    var platformMac: Int? = null,
    @field:Json(name = "platform_ott")
    var platformOtt: Int? = null,
    @field:Json(name = "platform_web")
    var platformWeb: Int? = null,
    @field:Json(name = "platform_ios")
    var platformIos: Int? = null,
    @field:Json(name = "svip")
    var svip: String? = null
) : Parcelable

@Parcelize
@JsonClass(generateAdapter = true)
data class SpareadModule(
    @field:Json(name = "ID")
    val id: Int,
    @field:Json(name = "name")
    var name: String,
    @field:Json(name = "is_top")
    var isTop: Int? = null,
    @field:Json(name = "mark_url")
    var markUrl: String,
    @field:Json(name = "module_type")
    var moduleType: Int? = null,
    @field:Json(name = "index")
    var index: Int? = null,
    @field:Json(name = "name_switch")
    var nameSwitch: Int? = null,
) : Parcelable {

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as SpareadModule

        if (id != other.id) return false

        return true
    }

    override fun hashCode(): Int {
        return id
    }
}

@Parcelize
@JsonClass(generateAdapter = true)
data class Game(

    @field:Json(name = "ID")
    var ID: Int? = null,
    @field:Json(name = "CreatedAt")
    var CreatedAt: String? = null,
    @field:Json(name = "UpdatedAt")
    var UpdatedAt: String? = null,
    @field:Json(name = "DeletedAt")
    var DeletedAt: String? = null,
    @field:Json(name = "config_id")
    var configId: Int? = null,
    @field:Json(name = "logo")
    var logo: String? = null,
    @field:Json(name = "name")
    var name: String? = null,
    @field:Json(name = "status")
    var status: Int? = null,
    @field:Json(name = "channel")
    var channel: String? = null,
    @field:Json(name = "tecent_game_id")
    var tecentGameId: String? = null,
    @field:Json(name = "tecent_switch")
    var tecentSwitch: Int? = null,
    @field:Json(name = "config_type")
    var configType: Int? = null,
    @field:Json(name = "game_introduction1")
    var gameIntroduction1: String? = null,
    @field:Json(name = "game_introduction2")
    var gameIntroduction2: String? = null,
    @field:Json(name = "game_archive_paths")
    var gameArchivePaths: String? = null,
    @field:Json(name = "logo_detail")
    var logoDetail: String? = null,
    @field:Json(name = "logo_detail2")
    var logoDetail2: String? = null,
    @field:Json(name = "logo_detail3")
    var logoDetail3: String? = null,
    @field:Json(name = "key_word")
    var keyWord: String? = null,
    @field:Json(name = "game_path")
    var gamePath: String? = null,
    @field:Json(name = "index")
    var index: Int? = null,
    @field:Json(name = "key_board_id")
    var keyBoardId: Int? = null,
    @field:Json(name = "handle_id")
    var handleId: Int? = null,
    @field:Json(name = "key_kind")
    var keyKind: Int? = null,
    @field:Json(name = "GameTags")
    var gameTags: @RawValue List<GameTag>? = null,
    @field:Json(name = "android_qq_number")
    var androidQqNumber: String? = null,
    @field:Json(name = "android_qq_link")
    var androidQqLink: String? = null,
    @field:Json(name = "high_config_area_flag")
    var highConfigAreaFlag: Int? = null,
    @field:Json(name = "display_model")
    var displayModel: Int? = null,
    @field:Json(name = "android_apk_download_url")
    var androidApkDownloadUrl: String? = null,
    @field:Json(name = "android_apk_name")
    var androidApkName: String? = null,
    @field:Json(name = "platform_win")
    var platformWin: Int? = null,
    @field:Json(name = "platform_android")
    var platformAndroid: Int? = null,
    @field:Json(name = "game_platform_type")
    var gamePlatformType: Int? = null,
    @field:Json(name = "vpn_server_list")
    var vpnServerList: String? = null,
    @field:Json(name = "vpn_switch")
    var vpnSwitch: Boolean? = null,
    @field:Json(name = "vpn_auto_switch")
    var vpnAutoSwitch: Boolean? = null,
    @field:Json(name = "correlate_game_one")
    var correlateGameOne: Int? = null,
    @field:Json(name = "correlate_game_two")
    var correlateGameTwo: Int? = null,
    @field:Json(name = "bounce_switch")
    var bounceSwitch: Int? = null,
    @field:Json(name = "bounce_title")
    var bounceTitle: String? = null,
    @field:Json(name = "bounce_text")
    var bounceText: String? = null,
    @field:Json(name = "score")
    var score: String? = null,
    @field:Json(name = "assistant_switch")
    var assistantSwitch: Int? = null,
    @field:Json(name = "no_account_switch")
    var noAccountSwitch: Int? = null,
    @field:Json(name = "account_switch")
    var accountSwitch: Int? = null,
    @field:Json(name = "no_account_path")
    var noAccountPath: String? = null,
    @field:Json(name = "account_path")
    var accountPath: String? = null,
    @field:Json(name = "assistant_path")
    var assistantPath: String? = null,
    @field:Json(name = "no_account_sort")
    var noAccountSort: Int? = null,
    @field:Json(name = "account_sort")
    var accountSort: Int? = null,
    @field:Json(name = "assistant_sort")
    var assistantSort: Int? = null,
    @field:Json(name = "is_cloud_pc")
    var isCloudPc: Int? = null,
    @field:Json(name = "pic_vertical")
    var picVertical: String? = null,
    @field:Json(name = "screen_width")
    var screenWidth: Int? = null,
    @field:Json(name = "screen_height")
    var screenHeight: Int? = null,
    @field:Json(name = "open_assistant_archive")
    var openAssistantArchive: Int? = null,
    @field:Json(name = "open_account_archive")
    var openAccountArchive: Int? = null,
    @field:Json(name = "open_no_account_archive")
    var openNoAccountArchive: Int? = null,
    @field:Json(name = "awards_image_url")
    var awardsImageUrl: String? = null,
    @field:Json(name = "recommand_rate")
    var recommandRate: String? = null,
    @field:Json(name = "score_num")
    var scoreNum: Int? = null,
    @field:Json(name = "svip")
    var svip: String? = null,
    @field:Json(name = "app_channel")
    var appChannel: String? = null,
    @field:Json(name = "pusher_name")
    var pusherName: String? = null,
    @field:Json(name = "pusher_image")
    var pusherImage: String? = null,
    @field:Json(name = "no_reboot_dev")
    var noRebootDev: Int? = null,
    @field:Json(name = "close_game_shell")
    var closeGameShell: String? = null,
    @field:Json(name = "config_url")
    var configUrl: String? = null,
    @field:Json(name = "peration")
    var peration: String? = null,
    @field:Json(name = "handle_id_arr")
    var handleIdArr: String? = null,
    @field:Json(name = "storage")
    var storage: Int? = null,
    @field:Json(name = "storag_enter")
    var storagEnter: Int? = null,
    @field:Json(name = "storage_url")
    var storageUrl: String? = null,
    @field:Json(name = "easyplayer_game_id")
    var easyplayerGameId: String? = null,
    @field:Json(name = "easyplayer_switch")
    var easyplayerSwitch: Int? = null,
    @field:Json(name = "belong_platform")
    var belongPlatform: String? = null,
    @field:Json(name = "support_virtual")
    var supportVirtual: Int? = null,
    @field:Json(name = "delay_switch")
    var delaySwitch: Int? = null,
    @field:Json(name = "delay_min")
    var delayMin: Int? = null,
    @field:Json(name = "delay_max")
    var delayMax: Int? = null,
    @field:Json(name = "kao_pu_swith")
    var kaoPuSwith: Int? = null,
    @field:Json(name = "kao_pu_id")
    var kaoPuId: String? = null,
    @field:Json(name = "tx_param")
    var txParam: String? = null,
    @field:Json(name = "yidian_param")
    var yidianParam: String? = null,
    @field:Json(name = "kaopu_param")
    var kaopuParam: String? = null,
    @field:Json(name = "setup_path")
    var setupPath: String? = null,
    @field:Json(name = "clear_switch")
    var clearSwitch: Int? = null,
    @field:Json(name = "remark")
    var remark: String? = null,
    @field:Json(name = "clear_dir")
    var clearDir: String? = null,
    @field:Json(name = "clear_script")
    var clearScript: String? = null,
    @field:Json(name = "youyun_switch")
    var youyunSwitch: Int? = null,
    @field:Json(name = "save_switch")
    var saveSwitch: Int? = null,
    @field:Json(name = "save_dir")
    var saveDir: String? = null,
    @field:Json(name = "put_mode")
    var putMode: Int? = null,
    @field:Json(name = "is_new")
    var isNew: Int? = null,
    @field:Json(name = "clear_time")
    var clearTime: String? = null,
    @field:Json(name = "game_cost")
    var gameCost: Float? = null,
    @field:Json(name = "housekeeper_id")
    var housekeeperId: String? = null,
    @field:Json(name = "housekeeper_switch")
    var housekeeperSwitch: Int? = null,
    @field:Json(name = "antong_switch")
    var anTongSwitch: Int? = null,
    @field:Json(name = "antong_game_id")
    var anTongGameID: String = "",
    @field:Json(name = "antong_param")
    var anTongParam: String = ""
) : Parcelable {

    fun getLogoDetail2List(): List<LogoDetail2> {
        return runCatching {
            val moshi: Moshi = Moshi.Builder().build()
            val type = Types.newParameterizedType(List::class.java, LogoDetail2::class.java)
            val adapter: JsonAdapter<List<LogoDetail2>> = moshi.adapter(type)
            adapter.fromJson(logoDetail2 ?: "") ?: arrayListOf()
        }.getOrElse { emptyList() }
    }
}

@Parcelize
@JsonClass(generateAdapter = true)
data class SpareadRecords(
    @field:Json(name = "ID")
    var ID: Int? = null,
    @field:Json(name = "CreatedAt")
    var CreatedAt: String? = null,
    @field:Json(name = "UpdatedAt")
    var UpdatedAt: String? = null,
    @field:Json(name = "DeletedAt")
    var DeletedAt: String? = null,
    @field:Json(name = "sparead_id")
    var spareadId: Int? = null,
    @field:Json(name = "Sparead")
    var Sparead: Sparead? = Sparead(),
    @field:Json(name = "sparead_model_id")
    var spareadModelId: Int? = null,
    @field:Json(name = "SpareadModule")
    var spareadModule: SpareadModule?,
    @field:Json(name = "game_id")
    var gameId: Int? = null,
    @field:Json(name = "Game")
    var game: Game? = Game(),
    @field:Json(name = "show_kind")
    var showKind: Int? = null,
    @field:Json(name = "show_h5_url")
    var showH5Url: String? = null,
    @field:Json(name = "tag")
    var tag: String? = null,
    @field:Json(name = "index")
    var index: Int? = null,
    @field:Json(name = "game_info")
    var gameInfo: String? = null,
    @field:Json(name = "game_pic")
    var gamePic: String? = null,
    @field:Json(name = "status")
    var status: Int? = null,
    @field:Json(name = "channel")
    var channel: String? = null,
    @field:Json(name = "degree_heat")
    var degreeHeat: Int? = null,
    @field:Json(name = "module_type")
    var moduleType: Int? = null,
    @field:Json(name = "on_line_time")
    var onLineTime: String? = null,
    @field:Json(name = "pic_vertical")
    var picVertical: String? = null,
    @field:Json(name = "on_time")
    var onTime: String? = null,
    @field:Json(name = "off_time")
    var offTime: String? = null,
    @field:Json(name = "platform_win")
    var platformWin: Int? = null,
    @field:Json(name = "platform_android")
    var platformAndroid: Int? = null,
    @field:Json(name = "platform_mac")
    var platformMac: Int? = null,
    @field:Json(name = "platform_ott")
    var platformOtt: Int? = null,
    @field:Json(name = "platform_web")
    var platformWeb: Int? = null,
    @field:Json(name = "platform_ios")
    var platformIos: Int? = null,
    @field:Json(name = "compilation_id")
    var compilationId: Int? = null,
    @field:Json(name = "kinds")
    var kinds: String? = null,
    @field:Json(name = "channels")
    var channels: String? = null,
    @field:Json(name = "channel_ids")
    var channelIds: String? = null,
    @field:Json(name = "channel_switch")
    var channelSwitch: Int? = null
) : Parcelable

@JsonClass(generateAdapter = true)
data class LogoDetail2(
    val uid: Long,
    val url: String,
    val status: String,
)

@JsonClass(generateAdapter = true)
data class GameTag(
    @field:Json(name = "ID")
    val id: Int,
    @field:Json(name = "Name")
    val name: String,
)