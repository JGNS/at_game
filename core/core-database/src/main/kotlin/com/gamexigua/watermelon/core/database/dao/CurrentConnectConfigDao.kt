package com.gamexigua.watermelon.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.gamexigua.watermelon.core.database.entity.CURRENT_CONNECT_CONFIG_ID
import com.gamexigua.watermelon.core.database.entity.CurrentConnectConfigEntity

@Dao
interface CurrentConnectConfigDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertCurrentConnectConfig(pokemonInfo: CurrentConnectConfigEntity)

    @Query("select * from CurrentConnectConfigEntity where id = $CURRENT_CONNECT_CONFIG_ID")
    fun getCurrentConnectConfig(): CurrentConnectConfigEntity

}