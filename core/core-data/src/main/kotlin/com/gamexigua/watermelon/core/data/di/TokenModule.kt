package com.gamexigua.watermelon.core.data.di

import com.gamexigua.watermelon.core.common.manage.TokenManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object TokenModule {

    @Provides
    @Singleton
    fun provideTokenManager(): TokenManager {
        return TokenManager
    }

}