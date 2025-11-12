package com.gamexigua.watermelon.core.base.utils

interface RequestDeviceSuccess {
    fun onRequestDeviceSuccess()

    fun onRequestDeviceFailed(errorMessage: String)

    fun onStopPlay()
}