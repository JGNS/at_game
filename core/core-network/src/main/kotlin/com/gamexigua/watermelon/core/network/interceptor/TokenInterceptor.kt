package com.gamexigua.watermelon.core.network.interceptor

import com.gamexigua.watermelon.channel.Channel
import com.gamexigua.watermelon.core.common.constant.AppConstant
import com.gamexigua.watermelon.core.common.manage.TokenManager
import com.gamexigua.watermelon.core.network.service.LePlayClient
import com.gamexigua.watermelon.core.network.service.LePlayService
import com.gamexigua.watermelon.core.network.toRequestBody
import com.gamexigua.watermelon.core.res.R
import com.hjq.toast.Toaster
import com.orhanobut.logger.Logger
import com.skydoves.sandwich.ApiResponse
import com.skydoves.sandwich.adapters.ApiResponseCallAdapterFactory
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import org.json.JSONObject
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.getValue

@Singleton
class TokenInterceptor @Inject constructor() : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        var request = chain.request()
        var response = chain.proceed(request)

        // 拿到响应 body 的文本内容
        val responseBody = response.body
        var content = responseBody?.string().orEmpty()
        var contentType = responseBody?.contentType()

        // 尝试解析 JSON，读取 code
        val code = try {
            JSONObject(content).optInt("code", -1)
        } catch (e: Exception) {
            -1
        }

        val logPrefix = getLogPrefix()
//        Logger.i("${logPrefix}TokenInterceptor: response code = $code, content = $content")

        // 判断是否 token 过期
        if (code == 10103) {
            synchronized(this) {
                Logger.i("${logPrefix}TokenInterceptor: token过期，开始重新获取")
                val newToken = refreshTokenSync()
                if (!newToken.isNullOrEmpty()) {
                    // 重新构建请求并重试
                    TokenManager.saveToken(newToken)
                    val newRequest = request.newBuilder()
                        .header("Authorization", "Bearer $newToken")
                        .build()
                    response.close()
                    response = chain.proceed(newRequest)

                    // 重试后，使用新响应的内容
                    val newResponseBody = response.body
                    content = newResponseBody?.string().orEmpty()
                    contentType = newResponseBody?.contentType()
                } else {
                    // 刷新失败，返回原响应
                    Toaster.show("登录已过期，请重新登录")
                }
            }
        }

        // 把字符串重新转回 ResponseBody
        return response.newBuilder()
            .body(content.toByteArray().toResponseBody(contentType))
            .build()
    }

    /**
     * 获取日志前缀（包含请求ID）
     */
    private fun getLogPrefix(): String {
        val requestId = RequestIdInterceptor.getCurrentRequestId()
        return if (requestId != null) "[$requestId] " else ""
    }

    /**
     * 同步刷新 Token
     */
    private fun refreshTokenSync(): String? {
        return try {
            val refreshToken = TokenManager.getRefreshToken() ?: return null

            val body = JSONObject().apply {
                put("refreshToken", refreshToken)
            }.toString().toRequestBody("application/json".toMediaTypeOrNull())

            val service = lazyRefreshRetrofit.create(LePlayService::class.java)
            val response = runBlocking {
                when (AppConstant.FLAVOR) {
                    "at", "gh" -> service.refreshTokenWithApi(body)
                    "hl" -> service.refreshToken(body)
                    else -> service.refreshToken(body)
                }
            }
            val logPrefix = getLogPrefix()
            Logger.i("${logPrefix}TokenInterceptor: 获取新token的response：$response")
            //[ApiResponse.Success](data=BaseResultV1(code=10103, message=Token 过期, info=null, data={}))
            if (response is ApiResponse.Success) {
                val result =
                    response.data//BaseResultV1(code=10103, message=Token 过期, info=null, data={})
                if (result.data?.containsKey("accessToken") == true) {
                    val newToken = result.data!!["accessToken"]
                    Logger.i("${logPrefix}TokenInterceptor: 刷新成功，新 token = $newToken")
                    newToken
                } else {
                    Logger.e("${logPrefix}TokenInterceptor: 刷新失败，code=${result.code}, msg=${result.message}")
                    null
                }
            } else {
//                Toaster.show("登录已过期，请重新登录")
                Logger.e("${logPrefix}TokenInterceptor: 刷新失败，响应=$response")
                null
            }
        } catch (e: Exception) {
            val logPrefix = getLogPrefix()
            Logger.e("${logPrefix}TokenInterceptor: 刷新异常=${e.message}")
            null
        }
    }


    companion object {
        private val lazyRefreshRetrofit by lazy {
            val requestIdInterceptor = RequestIdInterceptor()
            // ✅ 添加统一 Header 的拦截器
            val headerInterceptor = Interceptor { chain ->
                val original = chain.request()
                val newRequest = original.newBuilder()
                    .addHeader("X-App-Key", AppConstant.APP_KEY_OPEN)
                    .addHeader("X-Device-Id", Channel.getDefault().oaid)
                    .build()
                chain.proceed(newRequest)
            }

            Retrofit.Builder()
                .baseUrl("${AppConstant.DOMIN_OPEN}/") // ⚠️ 确保这里结尾带 "/"
                .addConverterFactory(MoshiConverterFactory.create())
                .addCallAdapterFactory(ApiResponseCallAdapterFactory.create()) // ✅ 必加这一行
                .client(
                    OkHttpClient.Builder()
                        .connectTimeout(10, TimeUnit.SECONDS)
                        .readTimeout(10, TimeUnit.SECONDS)
                        // RequestIdInterceptor 必须在最前面
                        .addInterceptor(requestIdInterceptor)
                        .addInterceptor(headerInterceptor)
                        .addNetworkInterceptor(CorrelatedSummaryInterceptor())
                        // 使用统一的 HttpLogging + 自定义 Logger
                        .addInterceptor(
                            HttpLoggingInterceptor(CoalescingHttpLogger()).apply {
                                level =
                                    if (com.gamexigua.watermelon.core.network.BuildConfig.HTTP_LOG_ENABLE)
                                        HttpLoggingInterceptor.Level.BODY
                                    else HttpLoggingInterceptor.Level.NONE
                            }
                        )

                        .build()
                )
                .build()
        }
    }
}
