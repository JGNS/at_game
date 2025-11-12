package com.gamexigua.watermelon.core.data.home

import com.gamexigua.watermelon.core.model.SpareadModule
import com.gamexigua.watermelon.core.model.SpareadRecords

data class HomeGameData(
    val spareadModule: SpareadModule,
    val spareadRecords: List<SpareadRecords>,
)