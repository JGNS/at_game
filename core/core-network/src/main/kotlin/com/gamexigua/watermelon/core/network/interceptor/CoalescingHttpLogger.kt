package com.gamexigua.watermelon.core.network.interceptor

import android.util.Log
import com.gamexigua.watermelon.core.network.BuildConfig
import okhttp3.logging.HttpLoggingInterceptor

/**
 * 将 OkHttp 的分行日志按请求/响应合并为“整块”输出，避免并发时的行级交叉。
 * 仍然通过 [RequestIdInterceptor] 的 ThreadLocal 获取请求ID，并在整块日志前添加前缀。
 */
class CoalescingHttpLogger : HttpLoggingInterceptor.Logger {

    private val bufferTL = ThreadLocal<StringBuilder>()

    override fun log(message: String) {
        if (!BuildConfig.HTTP_LOG_ENABLE) return

        // OkHttp 的 HttpLoggingInterceptor 会以多行回调 message。
        // 我们检测请求/响应起止标记，将中间内容缓存在 ThreadLocal 中，结束时一次性输出。
        when {
            isStartLine(message) -> {
                val sb = StringBuilder()
                bufferTL.set(sb)
                sb.append(message).append('\n')
            }
            isEndLine(message) -> {
                val sb = bufferTL.get() ?: StringBuilder()
                sb.append(message).append('\n')
                flushDecorated(sb)
                bufferTL.remove()
            }
            else -> {
                val sb = bufferTL.get()
                if (sb != null) {
                    sb.append(message).append('\n')
                } else {
                    // 未识别起始标记的零散行，直接输出但依然加前缀
                    printChunked(decorateSingleLine(message))
                }
            }
        }
    }

    private fun currentPrefix(): String {
        val requestId = RequestIdInterceptor.getCurrentRequestId()
        return if (requestId != null) "[$requestId] " else ""
    }

    private fun isStartLine(line: String): Boolean {
        // 典型起始：--> GET /...  或  <-- 200 OK ...
        return line.startsWith("--> ") || line.startsWith("<-- ")
    }

    private fun isEndLine(line: String): Boolean {
        // 典型结束：--> END ...  或  <-- END HTTP
        return line.startsWith("--> END") || line.startsWith("<-- END")
    }

    private fun flushDecorated(sb: StringBuilder) {
        val content = sb.toString().trimEnd()
        val lines = content.split('\n')
        val prefix = currentPrefix()

        // 取首尾行以构建标题
        val title = lines.firstOrNull().orEmpty().trim()
        val tail = lines.lastOrNull().orEmpty().trim()

        val builder = StringBuilder()
        builder.append(prefix).append("┌── Http (coalesced)\n")
        builder.append(prefix).append("├─ ").append(title).append('\n')

        // 中间内容（去掉首尾行），进行轻量美化：
        // - JSON 行尝试美化
        // - 其他行原样，但统一加“│ ”前缀
        for (i in 1 until lines.size - 1) {
            val raw = lines[i]
            val pretty = prettyIfJsonNonEscaping(raw)
            if (pretty == null) {
                builder.append(prefix).append("│ ").append(raw).append('\n')
            } else {
                val prettyLines = pretty.split('\n')
                builder.append(prefix).append("│ ").append("json:\n")
                prettyLines.forEach { pl ->
                    builder.append(prefix).append("│   ").append(pl).append('\n')
                }
            }
        }

        builder.append(prefix).append("├─ ").append(tail).append('\n')
        builder.append(prefix).append("└── end\n")

        printChunked(builder.toString())
    }

    private fun decorateSingleLine(line: String): String {
        val prefix = currentPrefix()
        return prefix + "┌── Http (line)\n" +
                prefix + "│ " + line + "\n" +
                prefix + "└── end"
    }

    private fun prettyIfJsonNonEscaping(text: String): String? {
        val trimmed = text.trim()
        if ((trimmed.startsWith("{") && trimmed.endsWith("}")) ||
            (trimmed.startsWith("[") && trimmed.endsWith("]"))
        ) {
            // 不进行 JSON 解析与重序列化，采用字符级缩进，避免转义变化
            return tryFormatJsonWithoutReserializing(trimmed)
        }
        return null
    }

    // 简单的字符级 JSON 美化：在 { } [ ] , 冒号等位置添加换行与缩进，不修改字符本身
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

    private fun printChunked(content: String) {
        // 处理 Logcat 4k 限制，分段打印
        val tag = "HttpCoalesce"
        val maxLen = 3500
        var start = 0
        val total = content.length
        while (start < total) {
            val end = (start + maxLen).coerceAtMost(total)
            Log.i(tag, content.substring(start, end))
            start = end
        }
    }
}


