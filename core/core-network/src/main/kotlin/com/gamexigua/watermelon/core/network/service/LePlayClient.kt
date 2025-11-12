package com.gamexigua.watermelon.core.network.service

import com.gamexigua.watermelon.core.model.BaseResultV1
import com.gamexigua.watermelon.core.model.BaseResultV2
import com.gamexigua.watermelon.core.model.Game
import com.gamexigua.watermelon.core.model.SpareadList
import com.gamexigua.watermelon.core.model.SpareadRecord
import com.gamexigua.watermelon.core.model.dispatch.CloudGameReconnectState
import com.gamexigua.watermelon.core.model.dispatch.DispatchList
import com.gamexigua.watermelon.core.model.game.ArchiveResResp
import com.gamexigua.watermelon.core.model.game.BannerBean
import com.gamexigua.watermelon.core.model.game.BannerListWrapper
import com.gamexigua.watermelon.core.model.game.ConfigResp
import com.gamexigua.watermelon.core.model.game.GameBean
import com.gamexigua.watermelon.core.model.game.GameListResponse
import com.gamexigua.watermelon.core.model.game.GameSignBean
import com.gamexigua.watermelon.core.model.game.HotGames
import com.gamexigua.watermelon.core.model.game.LastPlay
import com.gamexigua.watermelon.core.model.login.AppInfo
import com.gamexigua.watermelon.core.model.login.Login
import com.gamexigua.watermelon.core.model.login.LoginResponse
import com.gamexigua.watermelon.core.model.login.UserInfo
import com.gamexigua.watermelon.core.model.user.ContactResponse
//import com.gamexigua.watermelon.core.model.user.UserInfo
import com.skydoves.sandwich.ApiResponse
import okhttp3.RequestBody
import javax.inject.Inject

class LePlayClient @Inject constructor(private val service: LePlayService) {
    suspend fun getAppService(token: String): ApiResponse<BaseResultV1<ContactResponse>> =
        service.getAppService(getHeaderToken(token))

    suspend fun getUserLast(token: String): ApiResponse<BaseResultV1<LastPlay>> =
        service.getUserLast(getHeaderToken(token))

    suspend fun getHotGames(): ApiResponse<BaseResultV1<HotGames>> = service.getHotGames(1, 20)
    suspend fun getMoreGames(): ApiResponse<BaseResultV1<HotGames>> = service.getMoreGames(1, 20)
    suspend fun getNewGames(): ApiResponse<BaseResultV1<GameListResponse>> = service.getNewGames()
    suspend fun getNewBanner(): ApiResponse<BaseResultV1<BannerListWrapper>> =
        service.getNewBanner()

    suspend fun getSpareadList(
        channel: String,
        userKind: String
    ): ApiResponse<BaseResultV2<SpareadList>> = service.getSpareadList(channel, 1, userKind)

    suspend fun getHomeData(
        body: RequestBody
    ): ApiResponse<BaseResultV2<SpareadRecord>> = service.getHomeData(body)

    /**
     * 获取手机验证码
     */
    suspend fun getVerificationCode(
        body: RequestBody
    ): ApiResponse<BaseResultV1<Any?>> = service.getNewVerificationCode(body)

    suspend fun loginNew(body: RequestBody): ApiResponse<BaseResultV1<LoginResponse>> =
        service.loginNew(body)

    suspend fun bindPhone(
        token: String,
        body: RequestBody
    ): ApiResponse<BaseResultV1<Any?>> =
        service.bindPhone(getHeaderToken(token), body)

    // 登录
    suspend fun login(
        body: RequestBody
    ): ApiResponse<BaseResultV1<Login>> = service.login(body)

    suspend fun loginOut(token: String): ApiResponse<BaseResultV1<Any?>> =
        service.loginOut(getHeaderToken(token))

    // 登录
    suspend fun checkSmsCode(body: RequestBody): ApiResponse<BaseResultV1<Any>> =
        service.checkSmsCode(body)

    // 获取用户信息
    suspend fun userInfo(
        token: String
    ): ApiResponse<BaseResultV1<UserInfo>> = service.userInfo(getHeaderToken(token))

    // 获取app信息
    suspend fun appInfo(
        version: String, clientType: Int
    ): ApiResponse<BaseResultV1<AppInfo>> = service.getAppInfo(version, clientType)

    // 根据游戏 id 请求游戏信息
    suspend fun getGameByGameId(
        gameId: String
    ): ApiResponse<BaseResultV1<GameBean>> = service.getGameByGameId(gameId)

    suspend fun getConfig(): ApiResponse<BaseResultV1<ConfigResp>> = service.getConfig()

    suspend fun getGameSign(
        token: String,
        body: RequestBody
    ): ApiResponse<BaseResultV1<GameSignBean>> =
        service.getGameSign(getHeaderToken(token), body)

    suspend fun getArchive(
        token: String,
        body: RequestBody
    ): ApiResponse<BaseResultV1<ArchiveResResp>> =
        service.getArchive(getHeaderToken(token), body)

    suspend fun dispatchList(
        body: RequestBody
    ): ApiResponse<BaseResultV1<DispatchList>> = service.dispatchList(body)

    suspend fun findReconnectGame(
        body: RequestBody
    ): ApiResponse<BaseResultV2<CloudGameReconnectState?>> = service.findReconnectGame(body)

    suspend fun getMachineListByRoomId(body: RequestBody) = service.getMachineListByRoomId(body)

    suspend fun getMachineList(body: RequestBody) = service.getMachineList(body)

    suspend fun logoutRemote(body: RequestBody) = service.logoutRemote(body)

    suspend fun getSessionStr(body: RequestBody) = service.getSessionStr(body)

    suspend fun getUseDetail(body: RequestBody) = service.getUseDetail(body)

    /**
     * 获取最近常玩的游戏
     */
    suspend fun getGameOftenList(
        token: String,
        page: Int = 1,
        size: Int = 100,
    ) = service.getGameOftenList(getHeaderToken(token), page, size)

    /**
     * 添加到用户最近常玩的游戏中
     */
    suspend fun addOftenGame(
        userId: String,
        gameId: Int,
        channel: String,
        mode: String,
        source: Int,
    ) = service.addOftenGame(userId, gameId, channel, mode, source)

    suspend fun redeemCode(token: String, body: RequestBody) =
        service.redeemCode(getHeaderToken(token), body)

    //    suspend fun getAppList(body: RequestBody) = service.getAppList(body)
    suspend fun getAppUpdate(body: RequestBody) = service.getAppUpdate(body)

    /**
     * 查询订单状态
     */
    suspend fun queryOrderState(body: RequestBody) = service.queryOrderState(body)

    suspend fun getMessageNotifyListData() = service.getMessageNotifyListData()

    suspend fun checkCancellationState(body: RequestBody) = service.checkCancellationState(body)

    suspend fun cancellationSubmit(body: RequestBody) = service.cancellationSubmit(body)

    suspend fun cancellationCancel(body: RequestBody) = service.cancellationCancel(body)

    suspend fun authenticationInfo(body: RequestBody) = service.authenticationInfo(body)

    suspend fun getPayEntranceApp(body: RequestBody) = service.getPayEntranceApp(body)

    suspend fun getPayEntranceOrderStatus(body: RequestBody) =
        service.getPayEntranceOrderStatus(body)

    suspend fun verifier(token: String, body: RequestBody) =
        service.verifier(getHeaderToken(token), body)

//    suspend fun getPreventIndulgeApp(body: RequestBody) = service.getPreventIndulgeApp(body)
//
//    suspend fun getAdminParamsConfig(body: RequestBody) = service.getAdminParamsConfig(body)

    suspend fun checkUserExistsWhite(body: RequestBody) = service.checkUserExistsWhite(body)

    suspend fun getKeyboardCategoryList() = service.getKeyboardCategoryList()

    suspend fun getKeyboardByCategoryId(body: RequestBody) = service.getKeyboardByCategoryId(body)

    suspend fun uploadKeyboard(body: RequestBody) = service.uploadKeyboard(body)

    suspend fun getKeyboardById(body: RequestBody) = service.getKeyboardById(body)

    suspend fun getPlayTop(body: RequestBody) = service.playTop(body)

    suspend fun getGameList(pageCount: Int, pageSize: Int, type: String, keyword: String) =
        service.gameList(pageCount, pageSize, type, keyword)

    suspend fun getGameTypes() = service.gameTypes()

    suspend fun getProductByGameId(requestBody: RequestBody) =
        service.getProductByGameId(requestBody)

    suspend fun everyDaySign(requestBody: RequestBody) = service.everyDaySign(requestBody)

    suspend fun taskCenterOperate(requestBody: RequestBody) = service.taskCenterOperate(requestBody)

    suspend fun jPushMsgCount() = service.jPushMsgCount()

    suspend fun qqGroupConfig() = service.qqGroupConfig()

    suspend fun getChannelInfo(requestBody: RequestBody) = service.getChannelInfo(requestBody)

    suspend fun getServerTimestamp() = service.getServerTimestamp("mtop.common.getTimestamp")

    suspend fun appPay(requestBody: RequestBody) = service.appPay(requestBody)

    suspend fun listChargeOrder(requestBody: RequestBody) = service.listChargeOrder(requestBody)

    suspend fun gameHasRecord(requestBody: RequestBody) = service.gameHasRecord(requestBody)

    suspend fun get3AArchivesLast(requestBody: RequestBody) = service.get3AArchivesLast(requestBody)

    //    suspend fun wxOauth(requestBody: RequestBody) = service.wxOauth(requestBody)
    suspend fun wxNewOauth(requestBody: RequestBody) = service.wxNewOauth(requestBody)

    fun getHeaderToken(token: String): String = "Bearer $token"
}