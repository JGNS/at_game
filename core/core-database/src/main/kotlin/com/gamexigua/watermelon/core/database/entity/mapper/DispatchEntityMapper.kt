package com.gamexigua.watermelon.core.database.entity.mapper

import com.gamexigua.watermelon.core.database.entity.DispatchEntity
import com.gamexigua.watermelon.core.model.dispatch.Dispatch

object DispatchEntityMapper : EntityMapper<Dispatch, DispatchEntity> {
    override fun asEntity(domain: Dispatch): DispatchEntity {
        return DispatchEntity(
            name = domain.name,
            dispatchAddress = domain.dispatchAddr,
            dispatchAddressBackUp = domain.dispatchAddrBak
        )
    }
}