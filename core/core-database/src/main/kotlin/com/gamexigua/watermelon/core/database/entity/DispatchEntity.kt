package com.gamexigua.watermelon.core.database.entity

import androidx.room.ColumnInfo
import com.gamexigua.watermelon.core.database.entity.mapper.DispatchEntityMapper
import com.gamexigua.watermelon.core.model.dispatch.Dispatch

class DispatchEntity(
    @ColumnInfo(name = "dispatch_name")
    val name: String,
    @ColumnInfo(name = "dispatch_address")
    val dispatchAddress: String,
    @ColumnInfo(name = "dispatch_address_bak")
    val dispatchAddressBackUp: String,
)

fun Dispatch.asEntity(): DispatchEntity {
    return DispatchEntityMapper.asEntity(this)
}