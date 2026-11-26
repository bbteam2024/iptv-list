package com.newtv.player.data

import android.content.Context
import com.newtv.player.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

object ChannelRepository {

    // 默认中文频道列表（IPTV-org 公开源）
    const val DEFAULT_SOURCE = "https://iptv-org.github.io/iptv/languages/zho.m3u"

    /** 从网络拉取并解析；失败时回退到 APK 内置的 channels.m3u */
    suspend fun loadFromNetwork(context: Context, url: String = DEFAULT_SOURCE): Result<List<Channel>> =
        withContext(Dispatchers.IO) {
            try {
                val conn = URL(url).openConnection() as HttpURLConnection
                conn.connectTimeout = 20_000
                conn.readTimeout = 20_000
                conn.requestMethod = "GET"
                val code = conn.responseCode
                if (code !in 200..299) {
                    conn.disconnect()
                    return@withContext Result.failure(Exception("HTTP $code"))
                }
                val text = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                conn.disconnect()
                val channels = M3UParser.parse(text)
                if (channels.isEmpty()) {
                    Result.failure(Exception("empty playlist"))
                } else {
                    Result.success(channels)
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    /** 读取 APK 内置频道列表 */
    suspend fun loadBundled(context: Context): List<Channel> = withContext(Dispatchers.IO) {
        try {
            context.resources.openRawResource(R.raw.channels).bufferedReader(Charsets.UTF_8).use {
                M3UParser.parse(it.readText())
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
