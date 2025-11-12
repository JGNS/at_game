package com.gamexigua.watermelon.core.network.di

import com.gamexigua.watermelon.core.common.constant.AppConstant
import com.gamexigua.watermelon.core.common.constant.DomainName
import com.gamexigua.watermelon.core.common.manage.TokenManager
import com.gamexigua.watermelon.core.network.BuildConfig
import com.gamexigua.watermelon.core.network.interceptor.HeaderInterceptor
import com.gamexigua.watermelon.core.network.interceptor.RequestIdInterceptor
import com.gamexigua.watermelon.core.network.interceptor.TokenInterceptor
import com.gamexigua.watermelon.core.network.service.LePlayClient
import com.gamexigua.watermelon.core.network.service.LePlayService
import com.skydoves.sandwich.adapters.ApiResponseCallAdapterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import me.jessyan.retrofiturlmanager.RetrofitUrlManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton
import com.gamexigua.watermelon.core.network.interceptor.CoalescingHttpLogger
import com.gamexigua.watermelon.core.network.interceptor.CorrelatedSummaryInterceptor

@Module
@InstallIn(SingletonComponent::class)
internal object NetworkModule {

    private const val DEFAULT_READ_TIMEOUT_MILLIS = (15 * 1000).toLong()
    private const val DEFAULT_WRITE_TIMEOUT_MILLIS = (20 * 1000).toLong()
    private const val DEFAULT_CONNECT_TIMEOUT_MILLIS = (20 * 1000).toLong()
    private const val HTTP_RESPONSE_DISK_CACHE_MAX_SIZE = (10 * 1024 * 1024).toLong()

    @Provides
    @Singleton
    fun provideHeaderInterceptor(tokenManager: TokenManager): HeaderInterceptor {
        return HeaderInterceptor(tokenManager)
    }

    @Provides
    @Singleton
    fun provideRequestIdInterceptor(): RequestIdInterceptor {
        return RequestIdInterceptor()
    }

    @Provides
    @Singleton
    fun provideCorrelatedSummaryInterceptor(): CorrelatedSummaryInterceptor {
        return CorrelatedSummaryInterceptor()
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
            requestIdInterceptor: RequestIdInterceptor,
            headerInterceptor: HeaderInterceptor,
            tokenInterceptor: TokenInterceptor,
            correlatedSummaryInterceptor: CorrelatedSummaryInterceptor
    ): OkHttpClient {
        // 日志拦截器（使用自定义 Logger）
        val httpLogging = HttpLoggingInterceptor(CoalescingHttpLogger()).apply {
            level = if (BuildConfig.HTTP_LOG_ENABLE) HttpLoggingInterceptor.Level.BODY
            else HttpLoggingInterceptor.Level.NONE
        }

        val okHttpClient = OkHttpClient.Builder()
                .readTimeout(DEFAULT_READ_TIMEOUT_MILLIS, TimeUnit.MILLISECONDS)
                .writeTimeout(DEFAULT_WRITE_TIMEOUT_MILLIS, TimeUnit.MILLISECONDS)
                .connectTimeout(DEFAULT_CONNECT_TIMEOUT_MILLIS, TimeUnit.MILLISECONDS)
                // RequestIdInterceptor 必须在最前面，这样后续的拦截器才能获取到请求ID
                .addInterceptor(requestIdInterceptor)
                // HeaderInterceptor 和 TokenInterceptor 先执行，添加请求头
                .addInterceptor(headerInterceptor)
                .addInterceptor(tokenInterceptor)
                // 使用网络拦截器，保证在 URL 重写（RetrofitUrlManager 等）之后再打印最终请求
                .addNetworkInterceptor(correlatedSummaryInterceptor)
                .addNetworkInterceptor(httpLogging)
                .retryOnConnectionFailure(true)

        RetrofitUrlManager.getInstance().setDebug(BuildConfig.DEBUG)
        RetrofitUrlManager.getInstance().putDomain(DomainName.W_M_OPEN, AppConstant.DOMIN_OPEN)

        return RetrofitUrlManager
                .getInstance()
                .with(okHttpClient)
                .build()
    }

    @Provides
    @Singleton
    fun providerRetrofit(okHttpClient: OkHttpClient): Retrofit {
        // Retrofit 要求 baseUrl 必须以 "/" 结尾，这里做一次标准化
        val rawBase = AppConstant.DOMIN_OPEN
        val safeBase = if (rawBase.endsWith("/")) rawBase else "$rawBase/"
        return Retrofit.Builder()
                .client(okHttpClient)
                .baseUrl(safeBase)
                .addConverterFactory(MoshiConverterFactory.create())
                .addCallAdapterFactory(ApiResponseCallAdapterFactory.create())
                .build()
    }

    @Provides
    @Singleton
    fun providerLePlayService(retrofit: Retrofit): LePlayService {
        return retrofit.create(LePlayService::class.java)
    }

    @Provides
    @Singleton
    fun providerLePlayClient(lePlayService: LePlayService): LePlayClient {
        return LePlayClient(lePlayService)
    }
}