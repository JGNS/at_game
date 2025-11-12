package com.gamexigua.watermelon.core.model.game

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi

@JsonClass(generateAdapter = true)
data class ProductByGameId(
    val id: Int,
    @field:Json(name = "product_name")
    val productName: String,
    @field:Json(name = "first_type")
    val firstType: Int,
    @field:Json(name = "shark_game_id")
    val sharkGameId: Int,
    @field:Json(name = "shark_product_kind")
    val sharkProductKind: String,
    @field:Json(name = "shark_product_desc")
    val sharkProductDesc: String,
    @field:Json(name = "shark_cdk_version_info")
    val sharkCdkVersionInfo: String,
    @field:Json(name = "shark_version_info")
    val sharkVersionInfo: String,
) {

    fun getSharkVersionInfo(): List<VersionInfoBean> {
        if (sharkVersionInfo.isEmpty()) {
            return emptyList()
        }

        val build = Moshi.Builder().build()
        val adapter = build.adapter(VersionList::class.java)
        return adapter.fromJson(sharkVersionInfo)?.versionList ?: emptyList()
    }
}

@JsonClass(generateAdapter = true)
data class VersionList(
    @field:Json(name = "version_list")
    val versionList: List<VersionInfoBean>,
)

@JsonClass(generateAdapter = true)
data class VersionInfoBean(
    val type: String,
    @field:Json(name = "shark_goods_id")
    val sharkGoodsId: Int,
    val platform: String,
    @field:Json(name = "shark_cost_price")
    val sharkCostPrice: Float,
    val price: String,
    // 原来的价格
    @field:Json(name = "original_price")
    val originalPrice: String,
    val supplier: Int,
)