package com.newtv.player

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.newtv.player.data.Channel
import com.newtv.player.data.ChannelRepository
import com.newtv.player.data.FavoritesStore
import com.newtv.player.ui.MainScreen
import com.newtv.player.ui.PlayerScreen
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val context = this@MainActivity
            val repository = remember { ChannelRepository }
            val favoritesStore = remember { FavoritesStore(context) }
            val scope = rememberCoroutineScope()

            var channels by remember { mutableStateOf<List<Channel>>(emptyList()) }
            var favorites by remember { mutableStateOf<Set<String>>(favoritesStore.all()) }
            var loading by remember { mutableStateOf(true) }
            var playing by remember { mutableStateOf<Channel?>(null) }

            fun reload() {
                loading = true
                scope.launch {
                    val result = repository.loadFromNetwork(context)
                    channels = if (result.isSuccess && result.getOrNull()!!.isNotEmpty()) {
                        result.getOrNull()!!
                    } else {
                        repository.loadBundled(context)
                    }
                    loading = false
                }
            }

            LaunchedEffect(Unit) { reload() }

            val current = playing
            if (current != null) {
                BackHandler { playing = null }
                PlayerScreen(
                    channel = current,
                    onExit = { playing = null }
                )
            } else {
                BackHandler { finish() }
                MainScreen(
                    channels = channels,
                    favorites = favorites,
                    loading = loading,
                    onPlay = {
                        favoritesStore.saveLastChannel(it.id)
                        playing = it
                    },
                    onToggleFavorite = { channel ->
                        favoritesStore.toggle(channel.id)
                        favorites = favoritesStore.all()
                    },
                    onReload = { reload() }
                )
            }
        }
    }
}
