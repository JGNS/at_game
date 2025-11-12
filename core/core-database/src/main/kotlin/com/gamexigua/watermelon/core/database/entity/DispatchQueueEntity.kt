package com.gamexigua.watermelon.core.database.entity

import androidx.room.ColumnInfo
import com.gamexigua.watermelon.core.database.entity.mapper.DispatchQueueEntityMapper
import com.gamexigua.watermelon.core.model.dispatch.DispatchQueueInfo

class DispatchQueueEntity(
    @ColumnInfo(name = "is_use_fast_queue_prop")
    val isUseFastQueueProp: Boolean,
    @ColumnInfo(name = "last_user_wait_second")
    val lastUserWaitSecond: Int,
    @ColumnInfo(name = "total_num")
    val totalNum: Int,
    @ColumnInfo(name = "wait_fast_queue_num")
    val waitFastQueueNum: Int,
    @ColumnInfo(name = "wait_num")
    val waitNum: Int,
    @ColumnInfo(name = "wait_second")
    val waitSecond: Int,
    @ColumnInfo(name = "wait_vip_num")
    val waitVipNum: Int
)

fun DispatchQueueInfo.asEntity(): DispatchQueueEntity {
    return DispatchQueueEntityMapper.asEntity(this)
}