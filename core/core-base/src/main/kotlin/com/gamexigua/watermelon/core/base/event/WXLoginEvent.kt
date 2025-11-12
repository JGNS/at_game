package com.gamexigua.watermelon.core.base.event

data class WXLoginEvent(
    val isSuccess: Boolean,
    val errorCode: Int = 0,
    val openId: String = "",
    val unionId: String = "",
    val wxResultCode: String = ""
) {

    constructor(isSuccess: Boolean) : this(isSuccess, errorCode = 1)

    constructor(errorCode: Int) : this(false, errorCode = errorCode)

    constructor(wxResultCode: String) : this(true, wxResultCode = wxResultCode)

    constructor(openId: String, unionId: String) : this(true, openId = openId, unionId = unionId)
}
