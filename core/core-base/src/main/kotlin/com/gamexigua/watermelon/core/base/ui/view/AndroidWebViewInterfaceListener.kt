package com.gamexigua.watermelon.core.base.ui.view

import com.orhanobut.logger.Logger

open class AndroidWebViewInterfaceListener {

    private val TAG = "AndroidWebViewInterfaceListener"

    open fun weiXinPay(payInfo: String) {
        Logger.i("$TAG weiXinPay")
    }

    open fun aliPay(payInfo: String) {
        Logger.i("$TAG aliPay")
    }

    open fun minorConsumptionProtection(type: Int) {
        Logger.i("$TAG minorConsumptionProtection")
    }

    open fun isTurnOnAntiAddiction(data: String): String {
        Logger.i("$TAG isTurnOnAntiAddiction")
        return ""
    }

    open fun payResult(resultCode: Int) {
        Logger.i("$TAG payResult1")
    }

    open fun payResult(resultCode: Int, productJson: String) {
        Logger.i("$TAG payResult2")
    }

    open fun copyText(copyText: String) {
        Logger.i("$TAG copyText: $copyText")
    }

    open fun toCloudPay() {
        Logger.i("toCloudPay")
    }

    open fun withdrawal() {
        Logger.i("$TAG withdrawal")
    }

    open fun openWechat() {
        Logger.i("$TAG openWechat")
    }

    open fun wechatAuthorization() {
        Logger.i("$TAG wechatAuthorization")
    }

    open fun getWechatOpenId(): String {
        return ""
    }

    open fun getUserData(data: String): String {
        return ""
    }

    open fun immediateWithdrawal() {
        Logger.i("$TAG immediateWithdrawal")
    }

    open fun toOtherPage(url: String, title: String, id: Int) {
        Logger.i("$TAG toOtherPage")
    }

    open fun back() {
        Logger.i("$TAG back")
    }

    open fun refreshUserInfo() {
        Logger.i("$TAG refreshUserInfo")
    }

    open fun instantPlay(gameId: String) {
        Logger.i("$TAG instantPlay")
    }

    open fun toMain() {
        Logger.i("$TAG toMain")
    }

    open fun share(json: String) {
        Logger.i("$TAG share")
    }

    open fun share() {
        Logger.i("$TAG share")
    }

    open fun tellAndroidBuryData(
        resultCode: Int,
        tellAndroidBuryData: String,
        productData: String
    ) {
        Logger.i("$TAG tellAndroidBuryData")
    }

    open fun isPayOrderResult(result: String) {
        Logger.i("$TAG isPayOrderResult")
    }

    open fun toMemberPrivilegeActivity() {
        Logger.i("$TAG toMemberPrivilegeActivity")
    }

    open fun toContactUsActivity() {
        Logger.i("$TAG toContactUsActivity")
    }

    open fun sendLog(act: String, logCode: Int, logJson: String) {

    }

    open fun setNavBarStyle(params: Int) {
        Logger.i("$TAG setNavBarStyle")
    }

    open fun checkNotificationPermission(): Boolean {
        Logger.i("$TAG checkNotificationPermission")
        return false
    }

    open fun applyNotificationPermission() {
        Logger.i("$TAG applyNotificationPermission")
    }

    open fun joinGroup(groupNum: String) {
        Logger.i("$TAG joinGroup")
    }

    open fun loadAdvertise() {
        Logger.i("$TAG loadAdvertise")
    }

    open fun jumpMoreGame() {
        Logger.i("$TAG jumpMoreGame")
    }

    open fun jumpGameDetail(gameId: String) {
        Logger.i("$TAG jumpGameDetail")
    }

    open fun bindAccount(info: String) {
        Logger.i("$TAG bindAccount")
    }

    open fun handle_keyboard(show: Boolean) {
        Logger.i("$TAG handle_keyboard")
    }

    open fun openHelpCenter() {
        Logger.i("$TAG openHelpCenter")
    }

    open fun captureQRCodeImage(base64ImageStr: String) {
        Logger.i("$TAG captureQRCodeImage")
    }

    open fun openCardPackage() {
        Logger.i("$TAG openCardPackage")
    }

    open fun getInfo(type: String, info: String): String {
        Logger.i("$TAG getInfo")
        return ""
    }

    open fun hideFloatWindows() {
        Logger.i("$TAG hideFloatWindows")
    }

    /**
     * 代表收到web端传递过来的信息
     */
    open fun setInfo(info: String) {
        Logger.i("$TAG setInfo")
    }

    open fun createShortCut(info: String) {
        Logger.i("$TAG createShortCut")
    }

    open fun tellYourCard(resultCode: Int) {
        Logger.i("$TAG tellYourCard")
    }

    open fun tellYourProduct1() {
        Logger.i("$TAG tellYourProduct1")
    }

    open fun tellYourProduct2() {
        Logger.i("$TAG tellYourProduct2")
    }

    open fun sendAnotherData(logJson: String) {
        Logger.i("$TAG sendAnotherData")
    }

    open fun startShowAdvert(advertId: String) {
        Logger.i("$TAG startShowAdvert")
    }

    open fun startShowTencentAdvert(advertId: String) {
        Logger.i("$TAG startShowTencentAdvert")
    }
}
