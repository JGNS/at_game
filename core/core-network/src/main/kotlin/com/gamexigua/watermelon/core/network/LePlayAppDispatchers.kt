package com.gamexigua.watermelon.core.network

import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class Dispatcher(val lpAppDispatchers: LePlayAppDispatchers)

enum class LePlayAppDispatchers {
    IO
}
