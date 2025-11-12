package com.gamexigua.watermelon.core.database.entity.mapper

import com.gamexigua.watermelon.core.database.entity.DispatchQueueEntity
import com.gamexigua.watermelon.core.model.dispatch.DispatchQueueInfo

object DispatchQueueEntityMapper : EntityMapper<DispatchQueueInfo, DispatchQueueEntity> {
    override fun asEntity(domain: DispatchQueueInfo): DispatchQueueEntity {
        return DispatchQueueEntity(
            isUseFastQueueProp = domain.isUseFastQueueProp,
            lastUserWaitSecond = domain.lastUserWaitSecond,
            totalNum = domain.totalNum,
            waitFastQueueNum = domain.waitFastQueueNum,
            waitNum = domain.waitNum,
            waitSecond = domain.waitSecond,
            waitVipNum = domain.waitVipNum
        )
    }
}