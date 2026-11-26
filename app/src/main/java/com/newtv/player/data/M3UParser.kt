package com.newtv.player.data

/**
 * 解析标准 M3U / M3U8 播放列表，兼容 IPTV-org 的格式：
 *
 *   #EXTINF:-1 tvg-id="CCTV1.cn" tvg-logo="http://..." group-title="General",CCTV-1
 *   #EXTVLCOPT:http-referrer=https://example.com/
 *   http://stream/.../live.m3u8
 */
object M3UParser {

    private val attrRegex = Regex("""([A-Za-z0-9_-]+)="([^"]*)"""")

    fun parse(text: String): List<Channel> {
        val lines = text.lineSequence()
            .map { it.trim().trimStart('\uFEFF') }
            .filter { it.isNotEmpty() }
            .toList()

        val result = mutableListOf<Channel>()
        var pendingName: String? = null
        var pendingAttrs = emptyMap<String, String>()
        var pendingReferrer: String? = null
        var pendingUserAgent: String? = null

        for (line in lines) {
            when {
                line.startsWith("#EXTINF:") -> {
                    val rest = line.substringAfter("#EXTINF:")
                    // 名称在最后一个逗号之后；逗号前是时长和属性
                    val comma = rest.lastIndexOf(',')
                    val attrPart = if (comma >= 0) rest.substring(0, comma) else rest
                    pendingName = if (comma >= 0) rest.substring(comma + 1).trim() else "Channel"
                    pendingAttrs = attrRegex.findAll(attrPart).associate {
                        it.groupValues[1].lowercase() to it.groupValues[2]
                    }
                    pendingReferrer = null
                    pendingUserAgent = null
                }

                line.startsWith("#EXTVLCOPT:", ignoreCase = true) -> {
                    val opt = line.substringAfter(":")
                    when {
                        opt.startsWith("http-referrer=", ignoreCase = true) ->
                            pendingReferrer = opt.substringAfter("=")
                        opt.startsWith("http-user-agent=", ignoreCase = true) ->
                            pendingUserAgent = opt.substringAfter("=")
                    }
                }

                line.startsWith("#KODIPROP:", ignoreCase = true) -> {
                    val opt = line.substringAfter(":")
                    if (opt.startsWith("httpheaders", ignoreCase = true)) {
                        // 形如 httpheaders=Referer=https://x/
                        val header = opt.substringAfter("=")
                        if (header.startsWith("Referer=", ignoreCase = true)) {
                            pendingReferrer = header.substringAfter("=")
                        }
                    }
                }

                line.startsWith("#") -> {
                    // 其它标签忽略
                }

                else -> {
                    // 非注释行即流地址
                    val name = pendingName
                    if (name != null) {
                        val id = pendingAttrs["tvg-id"]?.takeIf { it.isNotBlank() } ?: line
                        result.add(
                            Channel(
                                id = id,
                                name = name,
                                logo = pendingAttrs["tvg-logo"]?.takeIf { it.isNotBlank() },
                                group = pendingAttrs["group-title"]?.takeIf { it.isNotBlank() } ?: "其他",
                                url = line,
                                referrer = pendingReferrer,
                                userAgent = pendingUserAgent
                            )
                        )
                    }
                    pendingName = null
                    pendingAttrs = emptyMap()
                    pendingReferrer = null
                    pendingUserAgent = null
                }
            }
        }
        return result
    }
}
