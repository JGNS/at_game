package com.cloudpc.keyboard.model

import com.google.gson.Gson

data class BukayunKeyboardData(
  var continuousFrequency: Float = 0.0f,
  var height: Float = 0.0f,
  var isContinuous: Boolean = false,
  var isFling: Boolean = false,
  var isLongPress: Boolean = false,
  var isRound: Boolean = false,
  var keyType: Int = 0,
  var leftMargin: Float = 0.0f,
  var rockType: Int = 0,
  var scanCode: Int = 0,
  var size: Int = 0,
  var topMargin: Float = 0.0f,
  var width: Float = 0.0f,
  var keyboardDescription: String = ""
) {
  override fun toString(): String {
    return Gson().toJson(this)
  }
}