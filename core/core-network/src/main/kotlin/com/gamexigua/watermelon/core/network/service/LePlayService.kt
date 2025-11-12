package com.gamexigua.watermelon.core.network.service


import com.gamexigua.watermelon.core.common.constant.AppConstant
import com.gamexigua.watermelon.core.common.constant.DomainName
import com.gamexigua.watermelon.core.model.BaseResultV1
import com.gamexigua.watermelon.core.model.BaseResultV2
import com.gamexigua.watermelon.core.model.Game
import com.gamexigua.watermelon.core.model.login.RefreshTokenResponse
import com.gamexigua.watermelon.core.model.SpareadList
import com.gamexigua.watermelon.core.model.SpareadRecord
import com.gamexigua.watermelon.core.model.config.AppList
import com.gamexigua.watermelon.core.model.config.JPushMsgCount
import com.gamexigua.watermelon.core.model.config.MachineDataBean
import com.gamexigua.watermelon.core.model.config.QQGroupConfig
import com.gamexigua.watermelon.core.model.config.ServerTimestamp
import com.gamexigua.watermelon.core.model.config.SessionInfo
import com.gamexigua.watermelon.core.model.config.TaskCenterOperate
import com.gamexigua.watermelon.core.model.config.UseDetailData
import com.gamexigua.watermelon.core.model.dispatch.CloudGameReconnectState
import com.gamexigua.watermelon.core.model.dispatch.DispatchList
import com.gamexigua.watermelon.core.model.dispatch.LogoutRemoteBean
import com.gamexigua.watermelon.core.model.game.AppGameList
import com.gamexigua.watermelon.core.model.game.AppUpgrade
import com.gamexigua.watermelon.core.model.game.ArchiveResResp
import com.gamexigua.watermelon.core.model.game.ArchivesResult
import com.gamexigua.watermelon.core.model.game.BannerBean
import com.gamexigua.watermelon.core.model.game.BannerListWrapper
import com.gamexigua.watermelon.core.model.game.ConfigResp
import com.gamexigua.watermelon.core.model.game.GameBean
import com.gamexigua.watermelon.core.model.game.GameLibListResponse
import com.gamexigua.watermelon.core.model.game.GameListResponse
import com.gamexigua.watermelon.core.model.game.GameRecordResponse
import com.gamexigua.watermelon.core.model.game.GameSignBean
import com.gamexigua.watermelon.core.model.game.GameType
import com.gamexigua.watermelon.core.model.game.HotGames
import com.gamexigua.watermelon.core.model.game.KeyboardCategory
import com.gamexigua.watermelon.core.model.game.KeyboardInfo
import com.gamexigua.watermelon.core.model.game.LastPlay
import com.gamexigua.watermelon.core.model.game.PlayTop
import com.gamexigua.watermelon.core.model.game.ProductByGameId
import com.gamexigua.watermelon.core.model.login.AppInfo
import com.gamexigua.watermelon.core.model.login.Login
import com.gamexigua.watermelon.core.model.login.LoginResponse
import com.gamexigua.watermelon.core.model.login.UserInfo
import com.gamexigua.watermelon.core.model.pay.ListChargeOrderState
import com.gamexigua.watermelon.core.model.pay.PayDto
import com.gamexigua.watermelon.core.model.pay.PayEntranceAppBean
import com.gamexigua.watermelon.core.model.pay.PayEntranceOrderState
import com.gamexigua.watermelon.core.model.pay.PayOrderInfo
import com.gamexigua.watermelon.core.model.user.AdminParamsConfig
import com.gamexigua.watermelon.core.model.user.CancellationRetrieve
import com.gamexigua.watermelon.core.model.user.ChannelInfo
import com.gamexigua.watermelon.core.model.user.ContactResponse
import com.gamexigua.watermelon.core.model.user.GameHasRecord
import com.gamexigua.watermelon.core.model.user.PreventIndulgeInfo
import com.gamexigua.watermelon.core.model.user.SystemMessage
import com.gamexigua.watermelon.core.model.user.UserCard
//import com.gamexigua.watermelon.core.model.user.UserInfo
import com.gamexigua.watermelon.core.model.user.UserRecentlyGame
import com.skydoves.sandwich.ApiResponse
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface LePlayService {
    @Headers("Content-Type: application/json", "Domain-Name: wm_open")
    @POST("/v1/user/service")
    suspend fun getAppService(
        @Header("Authorization") token: String,
    ): ApiResponse<BaseResultV1<ContactResponse>>

    @Headers("Content-Type: application/json", "Domain-Name: wm_open")
    @GET("/v1/base/appinfo")
    suspend fun getAppInfo(
        @Header("X-Client-Version") version: String,
        @Header("X-Client-Type") type: Int,
    ): ApiResponse<BaseResultV1<AppInfo>>

    @Headers("Content-Type: application/json", "Domain-Name: wm_open")
    @POST("/v1/version/upgrade")
    suspend fun getAppUpdate(
        @Body body: RequestBody
    ): ApiResponse<BaseResultV1<AppUpgrade>>

    @Headers("Content-Type: application/json", "Domain-Name: wm_open")
    @POST("/v1/play/userLast")
    suspend fun getUserLast(
        @Header("Authorization") token: String,
//        @Body body: RequestBody
    ): ApiResponse<BaseResultV1<LastPlay>>

    @Headers("Content-Type: application/json", "Domain-Name: wm_open")
    @POST("/v1/play/archive")
    suspend fun getArchive(
        @Header("Authorization") token: String,
        @Body body: RequestBody
    ): ApiResponse<BaseResultV1<ArchiveResResp>>

    @Headers("Content-Type: application/json", "Domain-Name: wm_open")
    @POST("/v1/base/refresh")
    suspend fun refreshToken(
        @Body body: RequestBody
    ): ApiResponse<BaseResultV1<Map<String, String>>>

    @Headers("Content-Type: application/json", "Domain-Name: wm_open")
    @POST("/api/v1/base/refresh")
    suspend fun refreshTokenWithApi(
        @Body body: RequestBody
    ): ApiResponse<BaseResultV1<Map<String, String>>>

    @Headers("Content-Type: application/json", "Domain-Name: wm_open")
    @POST("/v1/play/sign")
    suspend fun getGameSign(
        @Header("Authorization") token: String,
        @Body body: RequestBody
    ): ApiResponse<BaseResultV1<GameSignBean>>

    @Headers("Content-Type: application/json", "Domain-Name: wm_open")
    @GET("/v1/base/config")
    suspend fun getConfig(
    ): ApiResponse<BaseResultV1<ConfigResp>>

    @Headers("Content-Type: application/json", "Domain-Name: wm_open")
    @POST("/v1/user/verifier")
    suspend fun verifier(
        @Header("Authorization") token: String,
        @Body body: RequestBody
    ): ApiResponse<BaseResultV1<Any?>>

    @Headers("Content-Type: application/json", "Domain-Name: wm_open")
    @POST("/v1/base/loginout")
    suspend fun loginOut(@Header("Authorization") token: String): ApiResponse<BaseResultV1<Any?>>

    @GET("/v1/game/info")
    @Headers("Content-Type: application/json", "Domain-Name: wm_open")
    suspend fun getGameByGameId(@Query("id") gameId: String): ApiResponse<BaseResultV1<GameBean>>

    @GET("/v1/user/info")
    @Headers("Content-Type: application/json", "Domain-Name: wm_open")
    suspend fun userInfo(@Header("Authorization") token: String): ApiResponse<BaseResultV1<UserInfo>>

    @Headers("Content-Type: application/json", "Domain-Name: wm_open")
    @POST("/v1/base/login")
    suspend fun loginNew(@Body body: RequestBody): ApiResponse<BaseResultV1<LoginResponse>>

    @Headers("Content-Type: application/json", "Domain-Name: wm_open")
    @POST("/v1/user/bind/phone")
    suspend fun bindPhone(
        @Header("Authorization") token: String,
        @Body body: RequestBody
    ): ApiResponse<BaseResultV1<Any?>>

    @Headers("Content-Type: application/json", "Domain-Name: wm_open")
    @POST("/v1/base/sms/send")
    suspend fun getNewVerificationCode(@Body body: RequestBody): ApiResponse<BaseResultV1<Any?>>

    @Headers("Content-Type: application/json", "Domain-Name: wm_open")
    @POST("/v1/base/login/auth")
    suspend fun wxNewOauth(@Body requestBody: RequestBody): ApiResponse<BaseResultV1<LoginResponse>>

    @Headers("Content-Type: application/json", "Domain-Name: wm_open")
    @GET("/v1/operation/game/new")
    suspend fun getNewGames(): ApiResponse<BaseResultV1<GameListResponse>>

    @Headers("Content-Type: application/json", "Domain-Name: wm_open")
    @GET("/v1/game/more")
    suspend fun getMoreGames(
        @Query("page") page: Int,
        @Query("pageSize") pageSize: Int
    ): ApiResponse<BaseResultV1<HotGames>>

    @Headers("Content-Type: application/json", "Domain-Name: wm_open")
    @GET("/v1/game/hot")
    suspend fun getHotGames(
        @Query("page") page: Int,
        @Query("pageSize") pageSize: Int
    ): ApiResponse<BaseResultV1<HotGames>>

    @Headers("Content-Type: application/json", "Domain-Name: wm_open")
    @GET("/v1/operation/banners")
    suspend fun getNewBanner(): ApiResponse<BaseResultV1<BannerListWrapper>>

    /**
     * 兑换验证码
     */
    @Headers("Content-Type: application/json", "Domain-Name: wm_open")
    @POST("/v1/user/exchange")
    suspend fun redeemCode(
        @Header("Authorization") token: String,
        @Body body: RequestBody
    ): ApiResponse<BaseResultV1<Any>>

    /**
     * 获取用户最近常玩的游戏
     */
    @GET("/v1/user/history")
    @Headers("Content-Type: application/json", "Domain-Name: wm_open")
    suspend fun getGameOftenList(
        @Header("Authorization") token: String,
        @Query("page") page: Int,
        @Query("pageSize") pageSize: Int,
    ): ApiResponse<BaseResultV1<GameRecordResponse>>

    @GET("/v1/game/tags")
    @Headers("Content-Type: application/json", "Domain-Name: wm_open")
    suspend fun gameTypes(): ApiResponse<BaseResultV1<GameType>>

    @GET("/v1/game/list")
    @Headers("Content-Type: application/json", "Domain-Name: wm_open")
    suspend fun gameList(
        @Query("page") page: Int,
        @Query("pageSize") pageSize: Int,
        @Query("tags") tags: String,
        @Query("keyword") keyword: String,

        ): ApiResponse<BaseResultV1<GameLibListResponse>>


    @Headers("Content-Type: application/json")
    @GET("${AppConstant.BASE_PATH_V2}/app/sparead_list")
    suspend fun getSpareadList(
        @Query("channel") channel: String,
        @Query("platform_android") platform: Int,
        @Query("user_kind") userKind: String,
    ): ApiResponse<BaseResultV2<SpareadList>>

    @Headers("Content-Type: application/json")
    @POST("${AppConstant.BASE_PATH_V2}/app/sparead_record_list")
    suspend fun getHomeData(@Body body: RequestBody): ApiResponse<BaseResultV2<SpareadRecord>>

    // 获取短信验证码
    @Headers("Content-Type: application/json")
    @POST("${AppConstant.BASE_PATH_V1}/sms_send_v2")
    suspend fun getVerificationCode(@Body body: RequestBody): ApiResponse<BaseResultV1<Any?>>

    // 登录
    @Headers("Content-Type: application/json")
    @POST("${AppConstant.BASE_PATH_V1}/app/login_phone")
    suspend fun login(@Body body: RequestBody): ApiResponse<BaseResultV1<Login>>

    /**
     * 校验短信验证码
     */
    @Headers("Content-Type: application/json")
    @POST("${AppConstant.BASE_PATH_V1}/check_sms_code_v2")
    suspend fun checkSmsCode(@Body body: RequestBody): ApiResponse<BaseResultV1<Any>>

    // 获取用户信息
//    @POST("${AppConstant.BASE_PATH_V1}/app/user_info")
//    suspend fun userInfo(@Header("token") token: String): ApiResponse<BaseResultV1<UserInfo>>
    // 获取用户信息

//    @GET("${AppConstant.BASE_PATH_V2}/app/game/{gameId}")
//    suspend fun getGameByGameId(@Path("gameId") gameId: Int): ApiResponse<BaseResultV2<Game>>

    @POST("${AppConstant.BASE_PATH_V1}/dispatch_list")
    suspend fun dispatchList(@Body body: RequestBody): ApiResponse<BaseResultV1<DispatchList>>

    /**
     * 获取用户是否有正在连接的机器
     */
    @POST("${AppConstant.BASE_PATH_V2}/server/game/findgame")
    suspend fun findReconnectGame(@Body body: RequestBody): ApiResponse<BaseResultV2<CloudGameReconnectState?>>

    /**
     * 根据机房id获取机房配置
     */
    @POST("${AppConstant.BASE_PATH_V1}/app/machine_list")
    suspend fun getMachineListByRoomId(@Body body: RequestBody): ApiResponse<BaseResultV1<List<MachineDataBean>>>

    /**
     * 获取所有的机房配置
     */
    @POST("${AppConstant.BASE_PATH_V1}/app/machine_list")
    suspend fun getMachineList(@Body body: RequestBody): ApiResponse<BaseResultV1<List<MachineDataBean>>>

    /**
     * 使用http方式释放机器
     */
    @Headers("Domain-Name: LogoutRemote")
    @POST("/irdc/query/logout?from=cloudpc.cn")
    suspend fun logoutRemote(@Body body: RequestBody): ApiResponse<LogoutRemoteBean>

    /**
     * 获取远程连接时的 session
     */
    @Headers("Domain-Name: LogoutRemote")
    @POST("/irdc/query/get_session_str?from=cloudpc.cn")
    suspend fun getSessionStr(@Body body: RequestBody): ApiResponse<SessionInfo>

    /**
     * 远程的时候获取用户已经使用的金币信息
     */
    @POST("${AppConstant.BASE_PATH_V1}/app/use_detail")
    suspend fun getUseDetail(@Body body: RequestBody): ApiResponse<BaseResultV1<UseDetailData>>

//    /**
//     * 获取用户最近常玩的游戏
//     */
//    @GET("${AppConstant.BASE_PATH_V2}/app/game/game_often_list/{userId}")
//    suspend fun getGameOftenList(
//        @Path("userId") userId: String,
//        @Query("channel") channel: String,
//        @Query("user_kind") userKind: String,
//        @Query("source") source: Int,
//    ): ApiResponse<BaseResultV2<MutableList<UserRecentlyGame>>>

    /**
     * 添加到用户最近常玩的游戏中
     */
    @GET("${AppConstant.BASE_PATH_V2}/app/game/game_add_often/{userId}/{gameId}")
    suspend fun addOftenGame(
        @Path("userId") userId: String,
        @Path("gameId") gameId: Int,
        @Query("channel") channel: String,
        @Query("mode") mode: String,
        @Query("source") source: Int,
    ): ApiResponse<BaseResultV2<String?>>

//    /**
//     * 兑换验证码
//     */
//    @POST("${AppConstant.BASE_PATH_V1}/app/convert_cdkey")
//    suspend fun redeemCode(@Body body: RequestBody): ApiResponse<BaseResultV1<Any>>

    /**
     * 获取App版本更新
     */
//    @POST("${AppConstant.BASE_PATH_V1}/app/app_list")
//    suspend fun getAppList(@Body body: RequestBody): ApiResponse<BaseResultV1<AppList>>

    /**
     * 查询订单支付状态
     */
    @POST("${AppConstant.BASE_PATH_V1}/app/order_info")
    suspend fun queryOrderState(@Body body: RequestBody): ApiResponse<BaseResultV1<PayOrderInfo>>

    /**
     * 获取用户系统消息
     */
    @POST("${AppConstant.BASE_PATH_V1}/app/jpush_msg_list")
    suspend fun getMessageNotifyListData(): ApiResponse<BaseResultV1<List<SystemMessage>>>

    /**
     * 查询是否申请注销
     */
    @POST("${AppConstant.BASE_PATH_V1}/app/cancellation_retrieve")
    suspend fun checkCancellationState(@Body body: RequestBody): ApiResponse<BaseResultV1<CancellationRetrieve>>

    /**
     * 确定注销用户账号
     */
    @POST("${AppConstant.BASE_PATH_V1}/app/cancellation_submit")
    suspend fun cancellationSubmit(@Body body: RequestBody): ApiResponse<BaseResultV1<Any>>

    /**
     * 撤回账号注销申请
     */
    @POST("${AppConstant.BASE_PATH_V1}/app/cancellation_cancel")
    suspend fun cancellationCancel(@Body body: RequestBody): ApiResponse<BaseResultV1<Any>>

    /**
     * 绑定用户身份证信息
     */
    @POST("${AppConstant.BASE_PATH_V1}/app/auth_idcard_req")
    suspend fun authenticationInfo(@Body body: RequestBody): ApiResponse<BaseResultV1<Any>>

    /**
     * 获取支付入口运营信息
     *
     * user_kind 1-普通用户;2-普通会员;3-畅玩会员;
     * user_type 1-新手;2-成长;3-成熟
     */
    @POST("${AppConstant.BASE_PATH_V1}/app/pay_entrance_app")
    suspend fun getPayEntranceApp(@Body body: RequestBody): ApiResponse<BaseResultV1<PayEntranceAppBean>>

    @POST("${AppConstant.BASE_PATH_V1}/app/pay_entrance_order_status")
    suspend fun getPayEntranceOrderStatus(@Body body: RequestBody): ApiResponse<BaseResultV1<PayEntranceOrderState>>

    /**
     * 获取后台管理设置的防沉迷开关
     */
//    @POST("${AppConstant.BASE_PATH_V1}/app/prevent_indulge_app")
//    suspend fun getPreventIndulgeApp(@Body body: RequestBody): ApiResponse<BaseResultV1<List<PreventIndulgeInfo>>>


    /**
     * 获取应用宝实名配置
     * 备注: 暂时不知道干嘛用的
     */
    @POST("${AppConstant.BASE_PATH_V1}/admin/get_params")
    suspend fun getAdminParamsConfig(@Body body: RequestBody): ApiResponse<BaseResultV1<AdminParamsConfig>>

    /**
     * 键盘设置白名单
     * 在后台管理设置
     * 内容管理 -> 键盘管理 -> 白名单
     */
    @POST("${AppConstant.BASE_PATH_V1}/app/check_user_exists_white")
    suspend fun checkUserExistsWhite(@Body body: RequestBody): ApiResponse<BaseResultV1<Any>>

    /**
     * 获取键盘分类信息
     */
    @POST("${AppConstant.BASE_PATH_V1}/app/hot_key/list")
    suspend fun getKeyboardCategoryList(): ApiResponse<BaseResultV1<List<KeyboardCategory>>>

    /**
     * 获取单个键盘分类下的所有键盘
     */
    @POST("${AppConstant.BASE_PATH_V1}/app/hot_key_detail/list")
    suspend fun getKeyboardByCategoryId(@Body body: RequestBody): ApiResponse<BaseResultV1<List<KeyboardInfo>>>

    /**
     * 上传键盘
     */
    @POST("${AppConstant.BASE_PATH_V1}/app/hot_key/upload")
    suspend fun uploadKeyboard(@Body body: RequestBody): ApiResponse<BaseResultV1<Any>>

    /**
     * 获取键盘数据
     */
    @POST("${AppConstant.BASE_PATH_V1}/app/hot_key_detail/get")
    suspend fun getKeyboardById(@Body body: RequestBody): ApiResponse<BaseResultV1<KeyboardInfo>>

    /**
     * 搜索页面->大家都在玩
     */
    @POST("${AppConstant.BASE_PATH_V2}/app/game/playtop")
    suspend fun playTop(@Body body: RequestBody): ApiResponse<BaseResultV2<PlayTop>>

    /**
     * 获取游戏列表
     * -> 搜索游戏
     */

    @POST("${AppConstant.BASE_PATH_V1}/get_product_by_game_id")
    suspend fun getProductByGameId(@Body body: RequestBody): ApiResponse<BaseResultV1<List<ProductByGameId>>>

    /**
     * 新版本签到
     * 1=查询
     * 2=签到
     * 3=获取奖品道具卡列表
     */
    @POST("${AppConstant.BASE_PATH_V1}/app/every_day_sign")
    suspend fun everyDaySign(@Body body: RequestBody): ApiResponse<BaseResultV1<String>>

    /**
     * 查询任务中心任务状态
     */
    @POST("${AppConstant.BASE_PATH_V1}/app/task_center_operate")
    suspend fun taskCenterOperate(@Body body: RequestBody): ApiResponse<BaseResultV1<TaskCenterOperate>>

    /**
     * 查询系统消息数量
     */
    @POST("${AppConstant.BASE_PATH_V1}/app/jpush_msg_count")
    suspend fun jPushMsgCount(): ApiResponse<BaseResultV1<JPushMsgCount>>

    /**
     * QQ群消息
     */
    @Headers(DomainName.DL_TLHCXM_TOP_HEADER)
    @GET("/Android/config/qq_group_config")
    suspend fun qqGroupConfig(): ApiResponse<QQGroupConfig>

    /**
     * 获取渠道信息（根据渠道号）
     */
    @POST("${AppConstant.BASE_PATH_V1}/app/get_channel_info")
    suspend fun getChannelInfo(@Body body: RequestBody): ApiResponse<ChannelInfo>

    /**
     * 获取服务器时间
     */
    @Headers(DomainName.M_TAOBAO_HEADER, "Accept-Encoding:gzip")
    @GET("/rest/api3.do")
    suspend fun getServerTimestamp(@Query("api") api: String): ApiResponse<ServerTimestamp>

    /**
     * 下单接口
     */
    @POST("${AppConstant.BASE_PATH_V1}/app/pay")
    suspend fun appPay(@Body body: RequestBody): ApiResponse<BaseResultV1<PayDto>>

    @POST("${AppConstant.BASE_PATH_V1}/app/list_charge_order")
    suspend fun listChargeOrder(@Body requestBody: RequestBody): ApiResponse<BaseResultV1<ListChargeOrderState>>

    /**
     * 获取用户的道具卡
     * kind：1加时卡;2时段卡;3秒进卡;4cdkey卡;5游戏卡6秒进次卡;7挂机卡
     *
     */
    @POST("${AppConstant.BASE_PATH_V1}/app/user_card_list")
    suspend fun userCardList(): ApiResponse<BaseResultV1<List<UserCard>>>

    /**
     * 获取用户是否玩过某个游戏
     * 配合海马云和安通切换用
     */
    @POST("${AppConstant.BASE_PATH_V1}/app/has_record")
    suspend fun gameHasRecord(@Body requestBody: RequestBody): ApiResponse<BaseResultV1<GameHasRecord>>

    /**
     * 获取3A最近存档
     */
    @Headers(DomainName.M_3A_ARCHIVES_HEADER)
    @POST("/getLast")
    suspend fun get3AArchivesLast(@Body requestBody: RequestBody): ApiResponse<ArchivesResult>

    /**
     * 微信新版登录
     */
    @POST("${AppConstant.BASE_PATH_V1}/app/wx_oauth")
    suspend fun wxOauth(@Body requestBody: RequestBody): ApiResponse<BaseResultV1<Login>>
}