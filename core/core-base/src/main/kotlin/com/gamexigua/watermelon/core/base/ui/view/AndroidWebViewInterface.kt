package com.gamexigua.watermelon.core.base.ui.view

import android.webkit.JavascriptInterface

class AndroidWebViewInterface(private val androidInterfaceListener: AndroidWebViewInterfaceListener) {

    @JavascriptInterface
    fun weiXinPay(payInfo: String) {
        androidInterfaceListener.weiXinPay(payInfo)
    }

    @JavascriptInterface
    fun aliPay(payInfo: String) {
        androidInterfaceListener.aliPay(payInfo)
    }

    @JavascriptInterface
    fun minorConsumptionProtection(type: Int) {
        androidInterfaceListener.minorConsumptionProtection(type)
    }

    @JavascriptInterface
    fun isTurnOnAntiAddiction(data: String): String {
        return androidInterfaceListener.isTurnOnAntiAddiction(data)
    }

    @JavascriptInterface
    fun payResult(resultCode: Int) {
        androidInterfaceListener.payResult(resultCode)
    }

    /**
     * @param productJson 支付成功或者失败的套餐
     */
    @JavascriptInterface
    fun payResult(resultCode: Int, productJson: String) {
        androidInterfaceListener.payResult(resultCode, productJson)
    }

    @JavascriptInterface
    fun copyText(copyText: String) {
        androidInterfaceListener.copyText(copyText)
    }

    @JavascriptInterface
    fun toCloudPay() {
        androidInterfaceListener.toCloudPay()
    }

    @JavascriptInterface
    fun withdrawal() {
        androidInterfaceListener.withdrawal()
    }

    @JavascriptInterface
    fun openWechat() {
        androidInterfaceListener.openWechat()
    }

    @JavascriptInterface
    fun wechatAuthorization() {
        androidInterfaceListener.wechatAuthorization()
    }

    @JavascriptInterface
    fun getWechatOpenId(): String {
        return androidInterfaceListener.getWechatOpenId()
    }

    @JavascriptInterface
    fun getUserData(data: String): String {
        return androidInterfaceListener.getUserData(data)
    }

    @JavascriptInterface
    fun immediateWithdrawal() {
        androidInterfaceListener.immediateWithdrawal()
    }

    @JavascriptInterface
    fun toOtherPage(url: String, title: String, id: Int) {
        androidInterfaceListener.toOtherPage(url, title, id)
    }

    @JavascriptInterface
    fun back() {
        androidInterfaceListener.back()
    }

    @JavascriptInterface
    fun refreshUserInfo() {
        androidInterfaceListener.refreshUserInfo()
    }

    @JavascriptInterface
    fun instantPlay(gameId: String) {
        androidInterfaceListener.instantPlay(gameId)
    }

    @JavascriptInterface
    fun toMain() {
        androidInterfaceListener.toMain()
    }

    @JavascriptInterface
    fun share(json: String) {
        androidInterfaceListener.share(json)
    }

    @JavascriptInterface
    fun share() {
        androidInterfaceListener.share()
    }

    @JavascriptInterface
    fun tellAndroidBuryData(resultCode: Int, tellAndroidBuryData: String, productData: String) {
        androidInterfaceListener.tellAndroidBuryData(resultCode, tellAndroidBuryData, productData)
    }

    @JavascriptInterface
    fun isPayOrderResult(result: String) {
        androidInterfaceListener.isPayOrderResult(result)
    }

    @JavascriptInterface
    fun toMemberPrivilegeActivity() {
        androidInterfaceListener.toMemberPrivilegeActivity()
    }

    @JavascriptInterface
    fun toContactUsActivity() {
        androidInterfaceListener.toContactUsActivity()
    }

    @JavascriptInterface
    fun sendLog(act: String, logCode: Int, logJson: String) {
        androidInterfaceListener.sendLog(act, logCode, logJson)
    }

    @JavascriptInterface
    fun setNavBarStyle(params: Int) {
        androidInterfaceListener.setNavBarStyle(params)
    }

    /**
     * 检查通知权限是否开启
     */
    @JavascriptInterface
    fun checkNotificationPermission(): Boolean {
        return androidInterfaceListener.checkNotificationPermission()
    }

    /**
     * 申请通知授权接口
     */
    @JavascriptInterface
    fun applyNotificationPermission() {
        androidInterfaceListener.applyNotificationPermission()
    }

    /**
     * 申请加qq群
     */
    @JavascriptInterface
    fun joinGroup(groupNum: String) {
        androidInterfaceListener.joinGroup(groupNum)
    }

    /**
     * 看广告
     */
    @JavascriptInterface
    fun loadAdvertise() {
        androidInterfaceListener.loadAdvertise()
    }

    @JavascriptInterface
    fun jumpMoreGame() {
        androidInterfaceListener.jumpMoreGame()
    }

    @JavascriptInterface
    fun jumpGameDetail(gameId: String) {
        androidInterfaceListener.jumpGameDetail(gameId)
    }

    @JavascriptInterface
    fun bindAccount(info: String) {
        androidInterfaceListener.bindAccount(info)
    }

    @JavascriptInterface
    fun handle_keyboard(isShow: Boolean) {
        androidInterfaceListener.handle_keyboard(isShow)
    }

    @JavascriptInterface
    fun openHelpCenter() {
        androidInterfaceListener.openHelpCenter()
    }

    /**
     * 保存二维码截图
     */
    @JavascriptInterface
    fun captureQRCodeImage(base64ImageStr: String) {
        androidInterfaceListener.captureQRCodeImage(base64ImageStr)
    }

    @JavascriptInterface
    fun openCardPackage() {
        androidInterfaceListener.openCardPackage()
    }

    @JavascriptInterface
    fun getInfo(type: String, info: String): String {
        return androidInterfaceListener.getInfo(type, info)
    }

    @JavascriptInterface
    fun hideFloatWindows() {
        androidInterfaceListener.hideFloatWindows()
    }

    /**
     * 格式
     *
     * {
    "cmd":"use_archive",
    "archive_id":1
    }
     */
    @JavascriptInterface
    fun setInfo(info: String) {
        androidInterfaceListener.setInfo(info)
    }

    @JavascriptInterface
    fun createShortCut(info: String) {
        androidInterfaceListener.createShortCut(info)
    }

    @JavascriptInterface
    fun tellYourCard(resultCode: Int) {
        androidInterfaceListener.tellYourCard(resultCode)
    }

    @JavascriptInterface
    fun tellYourProduct1() {
        androidInterfaceListener.tellYourProduct1()
    }

    @JavascriptInterface
    fun tellYourProduct2() {
        androidInterfaceListener.tellYourProduct2()
    }

    @JavascriptInterface
    fun sendAnotherData(logJson: String) {
        androidInterfaceListener.sendAnotherData(logJson)
    }


    @JavascriptInterface
    fun startShowAdvert(advertId: String) {
        androidInterfaceListener.startShowAdvert(advertId)
    }

    @JavascriptInterface
    fun startShowTencentAdvert(advertId: String) {
        androidInterfaceListener.startShowTencentAdvert(advertId)
    }
}
