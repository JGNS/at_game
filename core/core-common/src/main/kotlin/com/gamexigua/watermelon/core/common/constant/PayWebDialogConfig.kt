package com.gamexigua.watermelon.core.common.constant


const val EXTRA_URL = "extra_url"

/**
 * 动态设置弹窗的高度
 */
const val EXTRA_DIALOG_HEIGHT = "dialog_height"
const val USER_ID = "userid"
const val TOKEN = "token"
const val USER_TYPE = "user_type"
const val PRODUCT_ID = "id"
const val CARD_IDS = "card_ids"
const val USER = "user"
const val HEAD = "head"
const val TITLE = "title"
const val CHANNEL_ID = "channel_id"
const val PAY_ENTRANCE_APP_DATA = "PAY_ENTRANCE_APP_DATA"
const val POSITION = "position"
const val AD_ID = "adId"

const val AD_POSITION = "ad_position"

const val LOG_ACT_AD_CLICK = "ad_click"
const val LOG_ACT_AD_SHOW = "ad_show"
const val LOG_POSITION_ID = "position_id"
const val LOG_AD_ID = "ad_id"
const val LOG_GAME_ID = "game_id"
const val LOG_IS_CLOUD_GAME = "isCloudGame"
const val GAME_ID = "game_id"


open class PayWebDialogListener {
  open fun closeDialog() = Unit

  open fun buySuccess() = Unit

  open fun buyItemCardSuccess(kind: Int = 0) = Unit

  open fun info(info: String) = Unit
}


/**
 * 区分购买套餐的类型，主要是用于区分购买的是会员，还是畅玩会员
 */
enum class ProductType {
  UNKNOW, VIP, SVIP
}
