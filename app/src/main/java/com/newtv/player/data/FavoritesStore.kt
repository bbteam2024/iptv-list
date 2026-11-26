package com.newtv.player.data

import android.content.Context
import android.content.SharedPreferences

/** 收藏频道的本地持久化（SharedPreferences） */
class FavoritesStore(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("newtv_favorites", Context.MODE_PRIVATE)

    private var cached: MutableSet<String>? = null

    fun all(): Set<String> {
        if (cached == null) {
            cached = prefs.getStringSet(KEY_IDS, emptySet())?.toMutableSet() ?: mutableSetOf()
        }
        return cached!!
    }

    fun isFavorite(id: String): Boolean = id in all()

    fun toggle(id: String): Boolean {
        val set = all().toMutableSet()
        val nowFavorite = if (set.contains(id)) {
            set.remove(id)
            false
        } else {
            set.add(id)
            true
        }
        cached = set
        prefs.edit().putStringSet(KEY_IDS, set).apply()
        return nowFavorite
    }

    /** 保存上次播放的频道 id */
    fun saveLastChannel(id: String) {
        prefs.edit().putString(KEY_LAST, id).apply()
    }

    fun lastChannel(): String? = prefs.getString(KEY_LAST, null)

    companion object {
        private const val KEY_IDS = "channel_ids"
        private const val KEY_LAST = "last_channel"
    }
}
