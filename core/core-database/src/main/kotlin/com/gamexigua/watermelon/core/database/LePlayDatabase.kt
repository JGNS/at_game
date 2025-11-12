package com.gamexigua.watermelon.core.database


import androidx.room.Database
import androidx.room.RoomDatabase
import com.gamexigua.watermelon.core.database.dao.CurrentConnectConfigDao
import com.gamexigua.watermelon.core.database.entity.CurrentConnectConfigEntity

@Database(
    entities = [
        CurrentConnectConfigEntity::class
    ],
    version = 10,
    exportSchema = true
)
abstract class LePlayDatabase : RoomDatabase() {

    abstract fun currentConnectConfigDao(): CurrentConnectConfigDao

}