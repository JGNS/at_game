package com.gamexigua.watermelon.core.data.di

import com.gamexigua.watermelon.core.common.manage.TokenManager
import com.gamexigua.watermelon.core.common.manage.UserManager
import com.gamexigua.watermelon.core.data.websocket.dispatch.DisPatchCenterManage
import com.gamexigua.watermelon.core.data.websocket.irdc.ServerRoomManage
import com.gamexigua.watermelon.core.database.dao.CurrentConnectConfigDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
internal object ManageModule {

    @Provides
    @Singleton
    fun provideServerRoomManage(
        tokenManager: TokenManager,
        userManager: UserManager,
        configDao: CurrentConnectConfigDao
    ): ServerRoomManage {
        return ServerRoomManage(tokenManager, userManager, configDao)
    }

    @Provides
    @Singleton
    fun provideDisPatchCenterManage(
        tokenManager: TokenManager,
        configDao: CurrentConnectConfigDao,
        serverRoomManage: ServerRoomManage,
    ): DisPatchCenterManage {
        return DisPatchCenterManage(tokenManager, configDao, serverRoomManage)
    }
}