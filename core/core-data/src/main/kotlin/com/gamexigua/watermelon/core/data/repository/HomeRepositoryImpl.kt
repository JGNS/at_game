package com.gamexigua.watermelon.core.data.repository

import com.blankj.utilcode.util.CacheDiskUtils
import com.gamexigua.watermelon.channel.Channel
import com.gamexigua.watermelon.core.common.constant.PayEntrancePosition
import com.gamexigua.watermelon.core.common.manage.TokenManager
import com.gamexigua.watermelon.core.common.manage.UserManager
import com.gamexigua.watermelon.core.data.home.HomeEntity
import com.gamexigua.watermelon.core.data.home.HomeGameData
import com.gamexigua.watermelon.core.model.SpareadList
import com.gamexigua.watermelon.core.model.SpareadModule
import com.gamexigua.watermelon.core.model.SpareadRecords
import com.gamexigua.watermelon.core.model.config.MineRedBadgeStatus
import com.gamexigua.watermelon.core.model.game.BannerBean
import com.gamexigua.watermelon.core.model.game.GameItem
import com.gamexigua.watermelon.core.model.game.HotGameBean
import com.gamexigua.watermelon.core.model.pay.PayEntranceAppBean
//import com.gamexigua.watermelon.core.model.user.UserKind
import com.gamexigua.watermelon.core.network.Dispatcher
import com.gamexigua.watermelon.core.network.LePlayAppDispatchers
import com.gamexigua.watermelon.core.network.service.LePlayClient
import com.gamexigua.watermelon.core.network.toRequestBody
import com.orhanobut.logger.Logger
import com.skydoves.sandwich.getOrNull
import com.skydoves.sandwich.message
import com.skydoves.sandwich.onFailure
import com.skydoves.sandwich.suspendOnSuccess
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import javax.inject.Inject

const val CACHE_SPAREAD_LIST = "cache_sparead_list"
const val CACHE_SPAREAD_RECORD_LIST = "cache_sparead_record_list"

class HomeRepositoryImpl @Inject constructor(
    private val client: LePlayClient,
    @Dispatcher(LePlayAppDispatchers.IO)
    private val ioDispatcher: CoroutineDispatcher
) : HomeRepository {
    override fun getNew(onError: (String?) -> Unit): Flow<List<GameItem>> = flow {
        val response = client.getNewGames()
        response.suspendOnSuccess {
            if (data.code == 200) {
                val bannerList = data.data?.list ?: emptyList()
                emit(bannerList)
            } else {
                onError(data.message)
            }

        }.onFailure {
            onError(message())
        }

    }.flowOn(ioDispatcher)

    override fun getMore(onError: (String?) -> Unit): Flow<List<HotGameBean>> = flow {
        val response = client.getMoreGames()
        response.suspendOnSuccess {
            if (data.code == 200) {
                val bannerList = data.data?.list ?: emptyList()
                emit(bannerList)
            } else {
                onError(data.message)
            }

        }.onFailure {
            onError(message())
        }

    }.flowOn(ioDispatcher)

    override fun getHot(onError: (String?) -> Unit): Flow<List<HotGameBean>> = flow {
        val response = client.getHotGames()
        response.suspendOnSuccess {
            if (data.code == 200) {
                val bannerList = data.data?.list ?: emptyList()
                emit(bannerList)
            } else {
                onError(data.message)
            }

        }.onFailure {
            onError(message())
        }

    }.flowOn(ioDispatcher)

    override fun getBanner(onError: (String?) -> Unit): Flow<List<BannerBean>> = flow {
        val response = client.getNewBanner()
        response.suspendOnSuccess {
            if (data.code == 200) {
                val bannerList = data.data?.list ?: emptyList()
                emit(bannerList)
            } else {
                onError(data.message)
            }

        }.onFailure {
            onError(message())
        }
    }.flowOn(ioDispatcher)

//    override fun getSpareadList(onError: (String?) -> Unit) = flow {
//        // 首先, 先获取缓存数据
//        val moshi: Moshi = Moshi.Builder().build()
//        val type = Types.newParameterizedType(List::class.java, SpareadList.Sparead::class.java)
//        val adapter: JsonAdapter<List<SpareadList.Sparead>> = moshi.adapter(type)
//
//        val cacheData = CacheDiskUtils.getInstance().getString(CACHE_SPAREAD_LIST)
//
//        if (!cacheData.isNullOrEmpty()) {
//            adapter.fromJson(cacheData)?.let { cacheList ->
//                emit(cacheList)
//            }
//        }
//
//        val channel = Channel.getDefault().channel
//        val userKind = ""
////        val userKind = UserManager.getUserInfo()?.getUserKind() ?: UserKind.NORMAL
//        val response = client.getSpareadList(channel, userKind)
//        response.suspendOnSuccess {
//            if (data.code == 0 && data.data != null) {
//                val spareadList = data.data?.spareads ?: emptyList()
//                emit(spareadList)
//                val spareadsJson = adapter.toJson(spareadList)
//                CacheDiskUtils.getInstance().put(CACHE_SPAREAD_LIST, spareadsJson)
//            } else {
//                onError(data.message)
//            }
//        }.onFailure {
//            onError(message())
//        }
//    }.flowOn(ioDispatcher)

    /**
     * 获取云游戏列表
     */
//    override fun fetchHomeList(
//        spareadId: Int,
//        position: Int,
//        onError: (String?) -> Unit
//    ) = flow {
//        val homeDataList = if (position == 0) {
//            getHomeDataList()
//        } else {
//            mutableListOf()
//        }
//        Logger.i("fetchHomeList:$homeDataList")
//        val moshi: Moshi = Moshi.Builder().build()
//        val type = Types.newParameterizedType(List::class.java, SpareadRecords::class.java)
//        val adapter: JsonAdapter<List<SpareadRecords>> = moshi.adapter(type)
//
//        val cacheData =
//            CacheDiskUtils.getInstance().getString("${CACHE_SPAREAD_RECORD_LIST}_${spareadId}")
//        if (!cacheData.isNullOrEmpty()) {
//            adapter.fromJson(cacheData)?.let { cacheList ->
//                val sortHomeData = sortHomeData(cacheList)
//                val homeEntitys = parseHomeEntity(sortHomeData, homeDataList)
//                emit(homeEntitys)
//            }
//        }
//
//        val requestBody = homeDataRequestBody(spareadId)
//        client.getHomeData(requestBody).suspendOnSuccess {
//            if (data.code != 0) {
//                onError(data.message)
//            } else {
//                val spareadRecords = data
//                    .data
//                    ?.spareadRecords?.filter {
//                        HomeEntity.containType(it.spareadModule?.moduleType ?: 0)
//                    } ?: arrayListOf()
//
//                val sortHomeData = sortHomeData(spareadRecords)
//                val homeEntitys = parseHomeEntity(sortHomeData, homeDataList)
//                emit(homeEntitys)
//
//                val homeEntityCacheJson = adapter.toJson(spareadRecords)
//                CacheDiskUtils.getInstance()
//                    .put("${CACHE_SPAREAD_RECORD_LIST}_${spareadId}", homeEntityCacheJson)
//            }
//        }.onFailure {
//            onError(message())
//        }
//    }
//        .flowOn(ioDispatcher)

    private fun homeDataRequestBody(spareadId: Int): RequestBody {
        val userKind = ""
//        val userKind = UserManager.getUserInfo()?.getUserKind() ?: UserKind.NORMAL
        val requestBody = JSONObject().apply {
            put("count", 1000)
            put("page", 0)
            put("sparead_id", spareadId)
            put("platform_android", 1)
            put("user_kind", userKind)
        }.toString().toRequestBody("application/json".toMediaTypeOrNull())
        return requestBody
    }

    /**
     * 对首页的数据进行排序
     */
    private fun sortHomeData(spareadRecords: List<SpareadRecords>): ArrayList<HomeGameData> {

        // 排序
        val map = hashMapOf<SpareadModule, List<SpareadRecords>>()

        for (spareadRecord in spareadRecords) {
            val spareadModule = spareadRecord.spareadModule
            if (spareadModule != null) {
                if (map[spareadModule] == null) {
                    map[spareadModule] = arrayListOf(spareadRecord)
                } else {
                    if (spareadModule.moduleType == 9) {
                        // !!!!!!! 2023年08月24日 需求: 热游推荐展示游戏缩减至6个
                        if ((map[spareadModule]?.size ?: 0) >= 6) {
                            continue
                        }
                    }

                    map[spareadModule] = map[spareadModule]!! + spareadRecord
                }
            }
        }

        val sortMap = map.toSortedMap { o1, o2 ->
            val o1Index = o1.index ?: 0
            val o2Index = o2.index ?: 0
            val o1ModuleType = o1.moduleType ?: 0
            val o2ModuleType = o2.moduleType ?: 0
            val o1Id = o1.id
            val o2Id = o2.id
            when {
                o1Index != o2Index -> (o2Index - o1Index)
                o1ModuleType != o2ModuleType -> (o1ModuleType - o2ModuleType)
                else -> (o1Id - o2Id)
            }
        }

        val arrayList = arrayListOf<HomeGameData>()

        for (entry in sortMap.entries) {
            val key = entry.key
            val value = entry.value
            arrayList.add(HomeGameData(key, value))
        }

        return arrayList
    }

    /**
     * 数据转化成 HomeEntity
     */
    private fun parseHomeEntity(
        result: List<HomeGameData>,
        payEntranceAppBeans: MutableList<PayEntranceAppBean>
    ): List<HomeEntity> {
        val homeEntities = mutableListOf<HomeEntity>()

        for (homeGameData in result) {
            val spareadModule = homeGameData.spareadModule

            val isType10Or11 =
                spareadModule.moduleType == HomeEntity.ITEM_TYPE10 || spareadModule.moduleType == HomeEntity.ITEM_TYPE11

            if (spareadModule.moduleType != HomeEntity.ITEM_TYPE8) {
                homeEntities.add(HomeEntity(spareadModule))
                if (isType10Or11) {
                    homeEntities.add(
                        HomeEntity(
                            spareadRecords = homeGameData.spareadRecords,
                            moduleType = spareadModule.moduleType
                        )
                    )
                } else {
                    homeEntities.addAll(homeGameData.spareadRecords.map { spareadRecord ->
                        HomeEntity(
                            spareadRecord = spareadRecord,
                            moduleType = spareadModule.moduleType
                        )
                    })
                }
            } else {
                homeEntities.add(
                    HomeEntity(
                        spareadRecords = homeGameData.spareadRecords,
                        moduleType = spareadModule.moduleType,
                        payEntranceAppBean = payEntranceAppBeans
                    )
                )
            }
        }

        return homeEntities.toList()
    }

//    override fun mineRedBadgeStatus(): Flow<MineRedBadgeStatus> {
//        return flow {
//            val token = TokenManager.getToken()
//
//            val mineRedBadgeStatus = MineRedBadgeStatus(taskCenter = false, systemMessage = false)
//            if (token.isNullOrEmpty()) {
//                emit(mineRedBadgeStatus)
//                return@flow
//            }
//
//            // 先获取任务中心的小红点状态
//            val taskCenterRequestBody = JSONObject().apply {
//                put("operate", 1)
//            }.toRequestBody("application/json".toMediaTypeOrNull())
//
//            val taskCenterIsFinish =
//                client.taskCenterOperate(taskCenterRequestBody).getOrNull()?.data?.isFinish ?: 0
//            mineRedBadgeStatus.taskCenter = taskCenterIsFinish != 1
//
//            val noReadMsgCount = client.jPushMsgCount().getOrNull()?.data?.noReadCount ?: -1
//
//            mineRedBadgeStatus.taskCenter = noReadMsgCount != 1
//
//            emit(mineRedBadgeStatus)
//        }.flowOn(ioDispatcher)
//    }

    /**
     * 获取首页 banner 数据
     */
    private suspend fun getHomeDataList(): MutableList<PayEntranceAppBean> {
        return withContext(Dispatchers.IO) {
            val beans = mutableListOf<PayEntranceAppBean>()

//            val deferred1 = async {
//                getPayEntranceApp(PayEntrancePosition.HOME_BANNER_1)
//            }
//
//            val deferred2 = async {
//                getPayEntranceApp(PayEntrancePosition.HOME_BANNER_2)
//            }
//
//            val deferred3 = async {
//                getPayEntranceApp(PayEntrancePosition.HOME_BANNER_3)
//            }
//
//            deferred1.await()?.let {
//                beans.add(it)
//            }
//
//            deferred2.await()?.let {
//                beans.add(it)
//            }
//
//            deferred3.await()?.let {
//                beans.add(it)
//            }
            return@withContext beans
        }
    }

//    override suspend fun getPayEntranceApp(payEntrancePosition: Int): PayEntranceAppBean? {
//        val userInfo = UserManager.getUserInfo() ?: return null
//        val userType = ""
////        val userType = userInfo.userType.toString()
//        val channel = Channel.getDefault().channel
//        val userKind = ""
////        val userKind = userInfo.getUserKind()
//
//        val requestBody = JSONObject().apply {
//            put("position", payEntrancePosition)
//            put("user_type", userType)
//            put("channel_id", channel)
//            put("user_kind", userKind)
//            put("platform", "android")
//        }.toRequestBody("application/json".toMediaTypeOrNull())
//
//        return client.getPayEntranceApp(requestBody).getOrNull()?.data
//    }

    /**
     * 获取首页套餐数据，有三档
     */
//    override fun checkHomeProduct() = flow {
//        // 检测第一档是否购买，要写死套餐id，不能写位置id
//        var levelPositionId = PayEntrancePosition.FIRST_PAY_1
//
//        // 如果悬浮球61也购买了，就不获取第一个首充
//        val payEntranceOrderStatus = client.getPayEntranceOrderStatus(JSONObject().apply {
//            put("position_id", PayEntrancePosition.SUSPENSION_WINDOW)
//        }.toRequestBody("application/json".toMediaTypeOrNull())).getOrNull()?.data?.isPaidOrder ?: false
//        var levelProductData: PayEntranceAppBean?
//        if (!payEntranceOrderStatus) {
//            levelProductData = getLevelProductData(levelPositionId)
//            if (levelProductData != null) {
//                emit(levelProductData)
//                return@flow
//            }
//        }
//
//
//        // 检测第二档是否购买
//        levelPositionId = PayEntrancePosition.FIRST_PAY_2
//        levelProductData = getLevelProductData(levelPositionId)
//        if (levelProductData != null) {
//            emit(levelProductData)
//            return@flow
//        }
//
//        // 检测第三档是否购买
//        levelPositionId = PayEntrancePosition.FIRST_PAY_3
//        levelProductData = getLevelProductData(levelPositionId)
//        if (levelProductData != null) {
//            emit(levelProductData)
//            return@flow
//        }
//    }.flowOn(ioDispatcher)

//    private suspend fun getLevelProductData(positionId: Int): PayEntranceAppBean? {
//        val payEntranceOrderStatus = client.getPayEntranceOrderStatus(JSONObject().apply {
//            put("position_id", positionId)
//        }.toRequestBody("application/json".toMediaTypeOrNull())).getOrNull()?.data?.isPaidOrder ?: false
//
//        if (!payEntranceOrderStatus) {
//            // 因为第一档没购买，所以获取第一档的广告位
//            val payEntranceApp = getPayEntranceApp(positionId)
//            return payEntranceApp
//        }
//
//        return null
//    }
}

