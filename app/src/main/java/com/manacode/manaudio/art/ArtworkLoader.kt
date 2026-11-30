package com.manacode.manaudio.art

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.util.Size
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max

object ArtworkLoader {

    fun loadEmbedded(context: Context, uri: Uri, targetSize: Int): Bitmap? {
        return runCatching {
            if (Build.VERSION.SDK_INT >= 29) {
                val thumb = context.contentResolver.loadThumbnail(
                    uri,
                    Size(targetSize.coerceAtLeast(64), targetSize.coerceAtLeast(64)),
                    null,
                )
                thumb
            } else {
                val retriever = MediaMetadataRetriever()
                try {
                    retriever.setDataSource(context, uri)
                    val bytes = retriever.embeddedPicture ?: return null
                    decodeSampled(bytes, targetSize)
                } finally {
                    runCatching { retriever.release() }
                }
            }
        }.getOrNull()
    }

    fun loadFromFile(file: File, targetSize: Int): Bitmap? {
        if (!file.exists() || file.length() == 0L) return null
        return runCatching { decodeSampled(file.readBytes(), targetSize) }.getOrNull()
    }

    fun saveJpeg(bitmap: Bitmap, file: File, quality: Int = 88): Boolean {
        return runCatching {
            file.parentFile?.mkdirs()
            val temp = File(file.parentFile, file.name + ".tmp")
            FileOutputStream(temp).use { stream ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, quality, stream)
            }
            if (file.exists()) file.delete()
            if (!temp.renameTo(file)) {
                temp.copyTo(file, overwrite = true)
                temp.delete()
            }
            true
        }.getOrDefault(false)
    }

    private fun decodeSampled(bytes: ByteArray, targetSize: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        val smallest = minOf(bounds.outWidth, bounds.outHeight)
        while (smallest / sample > max(targetSize, 128) * 2) sample *= 2
        val options = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
    }
}
