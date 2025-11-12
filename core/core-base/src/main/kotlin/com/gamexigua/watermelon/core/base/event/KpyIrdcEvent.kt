package com.gamexigua.watermelon.core.base.event

/**
 * 主要是用于靠谱云机房和irdc机房交互的事件
 *
 * 为什么需要这个
 * 比如靠谱云的修改分辨率或者fps,需要加密,但是加密的逻辑在irdc,需要需要发送给irdc,再由irdc将加密后的结果发送给我们
 */
class KpyIrdcEvent(
    val event: String,
    val eventMessage: String
)
