package com.gamexigua.watermelon.core.base.event

/**
 * 多指触控的时候, 单个手指的坐标
 */
class MotionEventPoint {
  // 按下的坐标
  var actionDownPointX = 0.0f
  var actionDownPointY = 0.0f

  // 抬起的坐标
  var actionUpPointX = 0.0f
  var actionUpPointY = 0.0f

  var actionDownTime = 0L
  var actionUpTime = 0L

  fun setActionDownPoint(actionDownPointX: Float, actionDownPointY: Float) {
    this.actionDownPointX = actionDownPointX
    this.actionDownPointY = actionDownPointY
    actionDownTime = System.currentTimeMillis()
  }

  fun setActionUPPoint(actionUpPointX: Float, actionUpPointY: Float) {
    this.actionUpPointX = actionUpPointX
    this.actionUpPointY = actionUpPointY
    actionUpTime = System.currentTimeMillis()
  }
}
