package com.gamexigua.watermelon.core.model.game

import android.os.Parcelable
import com.squareup.moshi.JsonClass
import kotlinx.android.parcel.Parcelize

@JsonClass(generateAdapter = true)
@Parcelize
data class LastPlay(
    val playToken: String,
    val deviceID: String,
    val status: Int,
    //-1 待核销
    //0  排队中
    //1  游戏中
    //2  已结束待释放
    //3  退出排队
    //4  已释放
    val gameID: String,
    val remoteID: String
): Parcelable
