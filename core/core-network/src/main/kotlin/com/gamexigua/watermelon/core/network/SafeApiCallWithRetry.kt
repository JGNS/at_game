//package com.gamexigua.watermelon.core.network
//
//import com.gamexigua.watermelon.core.common.manage.TokenManager
//import com.gamexigua.watermelon.core.common.manage.UserManager
//import com.gamexigua.watermelon.core.model.BaseResultV1
//import com.gamexigua.watermelon.core.network.service.LePlayClient
//import com.hjq.toast.Toaster
//import com.orhanobut.logger.Logger
//import com.skydoves.sandwich.ApiResponse
//import okhttp3.MediaType.Companion.toMediaTypeOrNull
//import org.json.JSONObject
//
//suspend fun <T> safeApiCallWithRetry(
//    apiCall: suspend () -> ApiResponse<BaseResultV1<T>>,
//    client: LePlayClient
//): ApiResponse<BaseResultV1<T>> {
//    // 第一次请求
//    var response = try {
//        apiCall()
//    } catch (e: Exception) {
//
//    }
//    Logger.e("safeApiCallWithRetry :${response.toString()}")
//
//    // 检查是否 token 过期
//    val isTokenExpired = when (response) {
//        is ApiResponse.Failure.Exception -> {
//            // 如果是解析异常，尝试从异常信息或原始响应 body 判断
//            val msg = response.exception.message
//             msg?.contains("10103") == true
//        }
//        else -> false
//    }
//    // 判断是否 token 过期
//    if (isTokenExpired) {
//        Logger.e("safeApiCallWithRetry Token 过期，尝试刷新 Token...")
//        val newToken = try {
//            val requestBody = JSONObject().apply {
//                put("refreshToken", TokenManager.getRefreshToken())
//            }.toRequestBody("application/json".toMediaTypeOrNull())
//            val refreshResp = client.refreshToken(requestBody)
//            if (refreshResp is ApiResponse.Success && refreshResp.data.code == 200) {
//                val token = refreshResp.data.data?.accessToken
//                if (token != null) {
//                    TokenManager.saveToken(token)
//                    token
//                } else null
//            } else null
//        } catch (e: Exception) {
//            null
//        }
//        // 刷新成功后更新全局 token，再重试一次
//        if (!newToken.isNullOrEmpty()) {
//            Logger.i("safeApiCallWithRetry Token 刷新成功，重试中...")
//            response = apiCall()
//        } else {
//            Toaster.show("Token 刷新失败,请重新登录")
//            Logger.e("safeApiCallWithRetry Token 刷新失败，请重新登录")
//        }
//    }
//
//    return response
//}
//
