package com.newtv.player.data

/**
 * 一个电视频道。
 *
 * @param id        tvg-id 或 URL 的稳定标识，用于收藏
 * @param name      展示名称
 * @param logo      台标 URL（可为空）
 * @param group     分类（group-title），如 News / Sports / General
 * @param url       流地址（m3u8 / mp4 等）
 * @param referrer  部分源需要 Referer 头才能播放
 */
data class Channel(
    val id: String,
    val name: String,
    val logo: String?,
    val group: String,
    val url: String,
    val referrer: String? = null,
    val userAgent: String? = null
)
