package com.gamexigua.watermelon.core.database.di

import android.app.Application
import androidx.room.Room
import com.gamexigua.watermelon.core.database.LePlayDatabase
import com.gamexigua.watermelon.core.database.dao.CurrentConnectConfigDao
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DatabaseModule {

    @Provides
    @Singleton
    fun provideMoshi(): Moshi {
        return Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    @Provides
    @Singleton
    fun provideAppDatabase(
        application: Application
    ): LePlayDatabase {
        return Room
            .databaseBuilder(application, LePlayDatabase::class.java, "LePlay.db")
            .allowMainThreadQueries()
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideCurrentConnectConfigDao(appDatabase: LePlayDatabase): CurrentConnectConfigDao {
        return appDatabase.currentConnectConfigDao()
    }
}