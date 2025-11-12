package com.gamexigua.watermelon.channel

/**
 *
 *@date 2021/11/23
 *
 *@auth lizewen
 *
 *@desc 上报给服务器的事件用故意，主要用于确定用户的渠道来源
 *
 */
object ReportAction {

  //注册事件
  const val REGISTER = 1
  //消费事件
  const val PAY = 2

  //激活事件
  const val ACTIVATION = 3
}
