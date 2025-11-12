package com.gamexigua.watermelon.core.network.interceptor

import okhttp3.Interceptor
import okhttp3.Response
import java.util.UUID
import java.util.concurrent.atomic.AtomicLong

/**
 * 为每个网络请求生成唯一ID的拦截器
 * 用于在日志中关联请求和响应，避免并发请求时日志混乱
 */
class RequestIdInterceptor : Interceptor {

    companion object {
        // 使用ThreadLocal存储当前请求的ID，确保每个线程的请求ID独立
        private val requestIdThreadLocal = ThreadLocal<String>()
        
        // 使用原子计数器生成短ID（可选，用于更简洁的日志）
        private val requestCounter = AtomicLong(0)
        
        /**
         * 获取当前请求的ID
         */
        fun getCurrentRequestId(): String? {
            return requestIdThreadLocal.get()
        }
        
        /**
         * 清除当前请求的ID（在请求完成后调用）
         */
        fun clearRequestId() {
            requestIdThreadLocal.remove()
        }
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        // 生成唯一请求ID（使用UUID + 短计数器）
        val requestId = generateRequestId()
        
        // 将请求ID存储到ThreadLocal
        requestIdThreadLocal.set(requestId)
        
        try {
            // 执行请求
            val response = chain.proceed(chain.request())
            return response
        } finally {
            // 请求完成后清除ThreadLocal，避免内存泄漏
            requestIdThreadLocal.remove()
        }
    }
    
    /**
     * 生成请求ID
     * 格式: [短ID]-[UUID前8位]
     * 例如: #001-a1b2c3d4
     */
    private fun generateRequestId(): String {
        val shortId = requestCounter.incrementAndGet()
        val uuidPrefix = UUID.randomUUID().toString().substring(0, 8)
        return "#%03d-%s".format(shortId, uuidPrefix)
    }
}

