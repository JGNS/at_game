package com.gamexigua.watermelon.core.base.utils

import com.blankj.utilcode.util.TimeUtils
import com.gamexigua.watermelon.core.model.login.UserInfo

//import com.gamexigua.watermelon.core.model.user.UserInfo

/**
 * 是否有秒进卡
 */
fun UserInfo.hasFastPlay(): Boolean {
    return false
//    return card.any { card ->
//        if (card.kind == 3) {
//            // 校验卡的有效期
//            val timeMillis = TimeUtils.string2Millis(card.validTime, "yyyy-MM-dd'T'HH:mm:ss")
//            if (timeMillis < System.currentTimeMillis()) {
//                return false
//            }
//            return@any true
//        } else if (card.kind == 6) {
//            val timeMillis = TimeUtils.string2Millis(card.validTime, "yyyy-MM-dd'T'HH:mm:ss")
//            if (timeMillis < System.currentTimeMillis()) {
//                return false
//            }
//            if (card.usedSecondInNum < card.secondInNum) {
//                return@any true
//            }
//        }
//        return@any false
//    }

}