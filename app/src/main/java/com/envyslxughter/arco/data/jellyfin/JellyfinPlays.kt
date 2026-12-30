package com.envyslxughter.arco.data.jellyfin

import com.envyslxughter.arco.data.model.Song
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Tells the Jellyfin server a song of its was played (the "played" mark and
 * its play count), so it agrees with Arco. Called by
 * [com.envyslxughter.arco.data.stats.ListeningRecorder] at the moment it counts
 * a play (half the song, or four minutes), as Plex is: one call per play
 * Arco counts, so nothing is counted twice.
 */
object JellyfinPlays {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun onPlayed(song: Song) {
        val (server, itemId) = JellyfinConfig.parseUri(song.localUri ?: return) ?: return
        if (server != JellyfinStore.serverId) return
        scope.launch {
            runCatching { JellyfinApi.markPlayed(itemId) }
                .onFailure { JellyfinLog.w("Played mark failed: ${it.javaClass.simpleName}") }
        }
    }
}
