package com.gamexigua.watermelon.core.model.game

import android.os.Parcelable
import com.squareup.moshi.JsonClass
import kotlinx.parcelize.Parcelize


@JsonClass(generateAdapter = true)
@Parcelize
data class GameBean(
    /**
     * 安通游戏ID
     */
    val atID: String,

    /**
     * 游戏封面图
     */
    val coverImage: String,

    /**
     * 游戏ID
     */
    val gameID: String,

    /**
     * 游戏类型
     * 1
     * 共享版
     * 2
     * steam
     * 3
     * Wegame
     */
    val gameType: Int,

    /**
     * 支持的输入
     */
    val inputMethods: List<String>?,

    /**
     * 虚拟键盘配置
     */
    val keyboard: String?,

    /**
     * 关键词
     */
    val keywords: String?,

    /**
     * 游戏logo
     */
    val logo: String,

    /**
     * 游戏名称
     */
    val name: String,

    /**
     * 状态
     */
    val status: Long,

    /**
     * 游戏标签
     */
    val tags: List<String>?,

    /**
     * 虚拟手柄配置
     */
    val xbox: String?,
    val content: String?
) : Parcelable