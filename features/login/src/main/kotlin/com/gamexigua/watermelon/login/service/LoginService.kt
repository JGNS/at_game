package com.gamexigua.watermelon.login.service

import android.content.Context
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.Observer
import com.alibaba.android.arouter.facade.annotation.Route
import com.gamexigua.watermelon.core.common.constant.AppConstant
import com.gamexigua.watermelon.core.common.manage.UserManager
import com.gamexigua.watermelon.core.common.constant.LOGIN_SERVICE_LOGIN
import com.gamexigua.watermelon.core.common.service.ILoginService
import com.gamexigua.watermelon.core.res.R
import com.gamexigua.watermelon.login.ui.InputCodeActivity
import com.gamexigua.watermelon.login.ui.LoginActivity
import com.gamexigua.watermelon.login.ui.WxLoginActivity

@Route(path = LOGIN_SERVICE_LOGIN)
class LoginService : ILoginService {
    override fun isLogin(): Boolean {
        return UserManager.getUserInfo() != null
    }

    override fun login(context: Context) {
//        LoginActivity.start(context)
//        WxLoginActivity.start(context)
        val flavor = AppConstant.FLAVOR
        when (flavor) {
            "gh" ->  WxLoginActivity.start(context)
            "at" ->  WxLoginActivity.start(context)
            "hl" ->  LoginActivity.start(context)
            else -> LoginActivity.start(context)
        }
    }

    override fun inputCode(context: Context, phone: String) {
        InputCodeActivity.start(context, phone)
    }

    override fun readPolicy(context: Context) {
    }

    override fun logout(context: Context, lifecycleOwner: LifecycleOwner?, observer: Observer<Boolean>) {
    }

    override fun init(context: Context?) {
    }
}