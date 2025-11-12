package com.gamexigua.watermelon.core.data.di

import com.gamexigua.watermelon.core.data.repository.DispatchRepository
import com.gamexigua.watermelon.core.data.repository.DispatchRepositoryIml
import com.gamexigua.watermelon.core.data.repository.GameDetailRepository
import com.gamexigua.watermelon.core.data.repository.GameDetailRepositoryImpl
import com.gamexigua.watermelon.core.data.repository.HomeRepository
import com.gamexigua.watermelon.core.data.repository.HomeRepositoryImpl
import com.gamexigua.watermelon.core.data.repository.LoginRepository
import com.gamexigua.watermelon.core.data.repository.LoginRepositoryIml
import com.gamexigua.watermelon.core.data.repository.UserRepository
import com.gamexigua.watermelon.core.data.repository.UserRepositoryIml
import com.gamexigua.watermelon.core.data.repository.control.KaoPuYunRepository
import com.gamexigua.watermelon.core.data.repository.control.KaoPuYunRepositoryIml
import com.gamexigua.watermelon.core.data.repository.control.RemoteRepository
import com.gamexigua.watermelon.core.data.repository.control.RemoteRepositoryIml
import com.gamexigua.watermelon.core.data.repository.main.MineRepository
import com.gamexigua.watermelon.core.data.repository.main.MineRepositoryIml
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface DataModule {

    @Binds
    fun bindsHomeRepository(
        homeRepositoryImpl: HomeRepositoryImpl
    ): HomeRepository

    @Binds
    fun bindsMineRepository(
        mineRepositoryIml: MineRepositoryIml
    ): MineRepository

    @Binds
    fun bindsLoginRepository(
        loginRepositoryIml: LoginRepositoryIml
    ): LoginRepository

    @Binds
    fun bindsUserRepository(
        userRepositoryIml: UserRepositoryIml
    ): UserRepository

    @Binds
    fun bindsGameDetailRepository(
        gameDetailRepositoryImpl: GameDetailRepositoryImpl
    ): GameDetailRepository

    @Binds
    fun bindsDispatchRepository(
        dispatchRepositoryIml: DispatchRepositoryIml
    ): DispatchRepository

    @Binds
    fun bindsKaoPuYunRepository(
        kaoPuYunRepositoryIml: KaoPuYunRepositoryIml
    ): KaoPuYunRepository

    @Binds
    fun bindsRemoteRepository(
        remoteRepositoryIml: RemoteRepositoryIml
    ): RemoteRepository
}