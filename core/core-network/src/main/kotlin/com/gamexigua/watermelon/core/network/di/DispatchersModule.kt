package com.gamexigua.watermelon.core.network.di

import com.gamexigua.watermelon.core.network.Dispatcher
import com.gamexigua.watermelon.core.network.LePlayAppDispatchers
import com.gamexigua.watermelon.core.network.service.LePlayClient
import com.gamexigua.watermelon.core.network.service.LePlayService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DispatchersModule {

    @Provides
    @Dispatcher(LePlayAppDispatchers.IO)
    fun providesIODispatcher(): CoroutineDispatcher = Dispatchers.IO
}
