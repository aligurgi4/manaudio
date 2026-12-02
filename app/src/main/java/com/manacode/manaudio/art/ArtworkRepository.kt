package com.manacode.manaudio.art

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.LruCache
import com.manacode.manaudio.data.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.io.File

class ArtworkRepository(private val context: Context) {

    private val memory: LruCache<String, Bitmap>
    private val semaphore = Semaphore(4)
    private val directory = File(context.cacheDir, "artwork")

    init {
        val maxBytes = (Runtime.getRuntime().maxMemory() / 8).coerceAtLeast(8L * 1024 * 1024)
        memory = object : LruCache<String, Bitmap>((maxBytes / 1024).toInt()) {
            override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount / 1024
        }
    }

    private fun key(track: Track): String =
        if (track.albumId > 0) "album_${track.albumId}" else "track_${track.id}"

    suspend fun load(track: Track, targetSize: Int = 512): Bitmap? = withContext(Dispatchers.IO) {
        val cacheKey = key(track)
        memory.get(cacheKey)?.let { return@withContext it }

        semaphore.withPermit {
            memory.get(cacheKey)?.let { return@withPermit it }
            val file = File(directory, "$cacheKey.jpg")
            if (file.exists()) {
                ArtworkLoader.loadFromFile(file, targetSize)?.let {
                    memory.put(cacheKey, it)
                    return@withPermit it
                }
            }

            val loaded = ArtworkLoader.loadEmbedded(context, Uri.parse(track.uri), targetSize)
            if (loaded != null) {
                memory.put(cacheKey, loaded)
                ArtworkLoader.saveJpeg(loaded, file)
            }
            loaded
        }
    }

    suspend fun notificationArtwork(track: Track, size: Int = 512): Bitmap? = withContext(Dispatchers.IO) {
        ArtworkLoader.loadEmbedded(context, Uri.parse(track.uri), size)
            ?: ProceduralArt.createBitmap(context, track, size)
    }

    fun clearDiskCache() {
        runCatching { directory.deleteRecursively() }
        memory.evictAll()
    }

    fun clearMemory() {
        memory.evictAll()
    }
}
