package com.gamexigua.watermelon.core.model.game

import androidx.annotation.Keep
import java.io.Serializable

@Keep
class SpecificArchive : Serializable {
    var uploadArchive: Boolean = false
    var isThirdParty: Boolean = false
    var gameId: String = ""
    var downloadUrl: String = ""
    var md5: String = ""
    var cid: Long = 0
    var format: String = ""
}