package com.gamexigua.watermelon.core.network.interceptor

import android.util.Log
import com.gamexigua.watermelon.core.network.BuildConfig
import okhttp3.Interceptor
import okhttp3.Response
import okio.Buffer
import java.nio.charset.Charset
import java.util.concurrent.TimeUnit

/**
 * 输出单行摘要日志的拦截器，便于并发情况下快速关联请求与响应
 * 默认输出为“盒式”美化格式，并对 JSON 内容做缩进预览（截断保护）。
 */
class CorrelatedSummaryInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val startNs = System.nanoTime()

        // 获取请求ID（由 RequestIdInterceptor 放入 ThreadLocal）
        val requestId = RequestIdInterceptor.getCurrentRequestId()
        val prefix = if (requestId != null) "[$requestId] " else ""

        // 准备请求摘要
        val method = request.method
        val url = request.url.toString()
        val reqHeadersPreview = buildRequestHeadersPreview(request)
        val reqBodyPreview = buildRequestBodyPreview(request)

        return try {
            val response = chain.proceed(request)
            val tookMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNs)
            val code = response.code

            // 预览响应体（不消耗原始响应流）
            val respBodyPreview = buildResponseBodyPreview(response)

            logPretty(prefix, method, url, code, tookMs, reqHeadersPreview, reqBodyPreview, respBodyPreview)

            response
        } catch (t: Throwable) {
            val tookMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNs)
            logError(prefix, method, url, tookMs, reqBodyPreview, t)
            throw t
        }
    }

    private fun logPretty(
        prefix: String,
        method: String,
        url: String,
        code: Int,
        tookMs: Long,
        reqHeaders: String,
        reqPreview: String,
        respPreview: String
    ) {
        if (!BuildConfig.HTTP_LOG_ENABLE) return
        val tag = "HttpSummary"
        val prettyReq = prettyIfJsonNonEscaping(reqPreview) ?: reqPreview
        val prettyResp = prettyIfJsonNonEscaping(respPreview) ?: respPreview

        val sb = StringBuilder()
        sb.append(prefix).append("┌── Summary\n")
        sb.append(prefix).append("├─ ").append(method).append(' ').append(url).append('\n')
        sb.append(prefix).append("├─ Status: ").append(code).append("    Time: ").append(tookMs).append("ms\n")
        sb.append(prefix).append("├─ Request Headers:\n")
        appendMultiline(sb, prefix, reqHeaders.ifEmpty { "<no-headers>" })
        sb.append(prefix).append("├─ Request Body:\n")
        appendMultiline(sb, prefix, prettyReq)
        sb.append(prefix).append("├─ Response Body:\n")
        appendMultiline(sb, prefix, prettyResp)
        sb.append(prefix).append("└── end\n")

        printChunked(tag, sb.toString())
    }

    private fun logError(
        prefix: String,
        method: String,
        url: String,
        tookMs: Long,
        reqPreview: String,
        t: Throwable
    ) {
        if (!BuildConfig.HTTP_LOG_ENABLE) return
        val tag = "HttpSummary"
        val sb = StringBuilder()
        sb.append(prefix).append("┌── Summary\n")
        sb.append(prefix).append("├─ ").append(method).append(' ').append(url).append('\n')
        sb.append(prefix).append("├─ FAILED    Time: ").append(tookMs).append("ms\n")
        sb.append(prefix).append("├─ Request:\n")
        appendMultiline(sb, prefix, reqPreview)
        sb.append(prefix).append("├─ Error: ").append(t.message).append('\n')
        sb.append(prefix).append("└── end\n")
        printChunked(tag, sb.toString())
    }

    private fun buildRequestHeadersPreview(request: okhttp3.Request): String {
        val headers = request.headers
        if (headers.size == 0) return ""
        val sb = StringBuilder()
        for (i in 0 until headers.size) {
            val name = headers.name(i)
            val value = headers.value(i)
            sb.append(name).append(": ").append(value).append('\n')
        }
        return sb.toString().trimEnd()
    }

    private fun buildRequestBodyPreview(request: okhttp3.Request, maxLen: Int = 1024): String {
        val body = request.body ?: return "<no-body>"
        return try {
            val buffer = Buffer()
            body.writeTo(buffer)
            val charset = body.contentType()?.charset(DEFAULT_CHARSET) ?: DEFAULT_CHARSET
            val content = buffer.readString(charset)
            trimForPreview(content, maxLen)
        } catch (_: Exception) {
            "<unavailable>"
        }
    }

    private fun buildResponseBodyPreview(response: Response, maxLen: Int = 2048): String {
        return try {
            val peek = response.peekBody(maxLen.toLong())
            val content = peek.string()
            trimForPreview(content, maxLen)
        } catch (_: Exception) {
            "<unavailable>"
        }
    }

    private fun trimForPreview(text: String, maxLen: Int): String {
        val compact = text.replace("\\s+".toRegex(), " ").trim()
        return if (compact.length <= maxLen) compact else compact.substring(0, maxLen) + "..."
    }

    private fun appendMultiline(sb: StringBuilder, prefix: String, content: String) {
        val lines = content.split('\n')
        lines.forEach { line ->
            sb.append(prefix).append("│ ").append(line).append('\n')
        }
    }

    private fun prettyIfJsonNonEscaping(text: String): String? {
        val trimmed = text.trim()
        if ((trimmed.startsWith("{") && trimmed.endsWith("}")) ||
            (trimmed.startsWith("[") && trimmed.endsWith("]"))
        ) {
            return tryFormatJsonWithoutReserializing(trimmed)
        }
        return null
    }

    private fun tryFormatJsonWithoutReserializing(json: String): String? {
        return try {
            val sb = StringBuilder()
            var indent = 0
            var inString = false
            var escape = false
            for (ch in json) {
                if (escape) {
                    sb.append(ch)
                    escape = false
                    continue
                }
                when (ch) {
                    '\\' -> {
                        sb.append(ch)
                        if (inString) escape = true
                    }
                    '"' -> {
                        sb.append(ch)
                        inString = !inString
                    }
                    '{', '[' -> {
                        sb.append(ch)
                        if (!inString) {
                            sb.append('\n')
                            indent++
                            repeat(indent) { sb.append("  ") }
                        }
                    }
                    '}', ']' -> {
                        if (!inString) {
                            sb.append('\n')
                            indent--
                            repeat(indent.coerceAtLeast(0)) { sb.append("  ") }
                            sb.append(ch)
                        } else {
                            sb.append(ch)
                        }
                    }
                    ',' -> {
                        sb.append(ch)
                        if (!inString) {
                            sb.append('\n')
                            repeat(indent) { sb.append("  ") }
                        }
                    }
                    ':' -> {
                        if (inString) sb.append(ch) else sb.append(": ")
                    }
                    else -> sb.append(ch)
                }
            }
            sb.toString()
        } catch (_: Exception) {
            null
        }
    }

    private fun printChunked(tag: String, content: String) {
        val maxLen = 3500
        var start = 0
        val total = content.length
        while (start < total) {
            val end = (start + maxLen).coerceAtMost(total)
            Log.i(tag, content.substring(start, end))
            start = end
        }
    }

    companion object {
        private val DEFAULT_CHARSET = Charset.forName("UTF-8")
    }
}


