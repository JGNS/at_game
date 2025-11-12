package com.gamexigua.watermelon.core.common.service

import android.app.Activity
import com.alibaba.android.arouter.facade.template.IProvider

/**
 * @desc 远程控制
 */
interface IControlService : IProvider {

    /**
     * 前往靠谱云页面
     */
    fun toKaoPuYun(activity: Activity)

    /**
     * 前往海马云
     */
    fun toHaimayun()
}