package com.gamexigua.watermelon.core.data.di

import com.gamexigua.watermelon.core.common.manage.UserManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object UserManageModule {

    @Provides
    @Singleton
    fun provideUserManager(): UserManager {
        return UserManager
    }

}