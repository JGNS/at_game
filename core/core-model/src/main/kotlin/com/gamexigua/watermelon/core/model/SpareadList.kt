package com.gamexigua.watermelon.core.model

import android.os.Parcelable
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import kotlinx.parcelize.Parcelize

@Parcelize
@JsonClass(generateAdapter = true)
data class SpareadList(
    @field:Json(name = "Spareads")
    var spareads: List<Sparead> = arrayListOf(),
    @field:Json(name = "Count")
    val count: Int
) : Parcelable {

    @Parcelize
    @JsonClass(generateAdapter = true)
    data class Sparead(
        @field:Json(name = "ID")
        val id: Int,
        @field:Json(name = "name")
        val name: String,
        @field:Json(name = "index")
        val index: Int
    ) : Parcelable
}


