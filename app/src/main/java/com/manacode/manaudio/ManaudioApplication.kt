package com.manacode.manaudio

import android.app.Application
import com.manacode.manaudio.art.ArtworkRepository
import com.manacode.manaudio.data.LibraryStore
import com.manacode.manaudio.data.MusicLibraryRepository
import com.manacode.manaudio.data.SettingsStore
import com.manacode.manaudio.playback.PlayerConnection
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class ManaudioApplication : Application() {

    lateinit var settings: SettingsStore
        private set
    lateinit var libraryStore: LibraryStore
        private set
    lateinit var library: MusicLibraryRepository
        private set
    lateinit var artwork: ArtworkRepository
        private set
    lateinit var player: PlayerConnection
        private set
    lateinit var appScope: CoroutineScope
        private set

    override fun onCreate() {
        super.onCreate()
        appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        settings = SettingsStore(this)
        libraryStore = LibraryStore(this)
        artwork = ArtworkRepository(this)
        library = MusicLibraryRepository(this, settings, appScope)
        player = PlayerConnection(this, appScope)
        library.init()
        player.connect()
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= TRIM_MEMORY_RUNNING_LOW) {
            artwork.clearMemory()
        }
    }
}
