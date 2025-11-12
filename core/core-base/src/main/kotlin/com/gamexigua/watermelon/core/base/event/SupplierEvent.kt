package com.gamexigua.watermelon.core.base.event

import com.gamexigua.watermelon.core.common.dispatch.PlatformType
import com.gamexigua.watermelon.core.model.game.Archives

class SupplierEvent {

    companion object {
        const val REQUEST_HAI_MA_DEVICE = 1
    }

    var platformType: PlatformType? = null
    var eventType = 0
    var gameId = 0
    var hmcpPackageName = ""
    var anTongPackageName = ""
    var anTongPackageParams = ""
    var archives: Archives? = null
}