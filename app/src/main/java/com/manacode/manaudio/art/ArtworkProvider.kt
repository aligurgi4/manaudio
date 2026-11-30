package com.manacode.manaudio.art

import android.content.ContentProvider
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.ParcelFileDescriptor
import android.provider.MediaStore
import com.manacode.manaudio.data.Track
import java.io.File
import java.io.FileNotFoundException

class ArtworkProvider : ContentProvider() {

    override fun onCreate(): Boolean = true

    override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor {
        val id = uri.lastPathSegment?.toLongOrNull() ?: throw FileNotFoundException("Unknown artwork")
        val file = notificationFile(context ?: throw FileNotFoundException(), id)
        return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
    }

    override fun getType(uri: Uri): String = "image/jpeg"

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?,
    ): Cursor? = null

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?,
    ): Int = 0

    companion object {
        private const val AUTHORITY_SUFFIX = ".artwork"

        fun authority(context: Context): String = context.packageName + AUTHORITY_SUFFIX

        fun uri(context: Context, trackId: Long): Uri =
            Uri.parse("content://${authority(context)}/track/$trackId")

        private fun notificationFile(context: Context, id: Long): File {
            val dir = File(context.cacheDir, "notification_art")
            dir.mkdirs()
            val file = File(dir, "track_$id.jpg")
            if (file.exists() && file.length() > 0) return file

            val track = findTrack(context, id)
            val bitmap = if (track != null) {
                ArtworkLoader.loadEmbedded(context, Uri.parse(track.uri), 512)
                    ?: ProceduralArt.createBitmap(context, track, 512)
            } else {
                ProceduralArt.createBitmap(context, null, 512)
            }
            ArtworkLoader.saveJpeg(bitmap, file, 90)
            return file
        }

        private fun findTrack(context: Context, id: Long): Track? {
            val volumes = if (Build.VERSION.SDK_INT >= 29) {
                runCatching { MediaStore.getExternalVolumeNames(context) }
                    .getOrElse { setOf(MediaStore.VOLUME_EXTERNAL_PRIMARY) }
            } else {
                setOf("external")
            }
            val projection = arrayOf(
                MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.TITLE,
                MediaStore.Audio.Media.ARTIST,
                MediaStore.Audio.Media.ALBUM,
                MediaStore.Audio.Media.ALBUM_ID,
                MediaStore.Audio.Media.DURATION,
                MediaStore.Audio.Media.DATA,
            )
            for (volume in volumes) {
                val collection = if (Build.VERSION.SDK_INT >= 29) {
                    MediaStore.Audio.Media.getContentUri(volume)
                } else {
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
                }
                runCatching {
                    context.contentResolver.query(
                        collection,
                        projection,
                        "${MediaStore.Audio.Media._ID} = ?",
                        arrayOf(id.toString()),
                        null,
                    )?.use { cursor ->
                        if (cursor.moveToFirst()) {
                            val title = cursor.getString(1) ?: "Unknown"
                            val artist = cursor.getString(2) ?: "Unknown Artist"
                            val album = cursor.getString(3) ?: "Unknown Album"
                            val albumId = cursor.getLong(4)
                            val duration = cursor.getLong(5)
                            val data = cursor.getString(6)
                            return Track(
                                id = id,
                                title = title,
                                artist = artist,
                                album = album,
                                albumId = albumId,
                                duration = duration,
                                uri = ContentUris.withAppendedId(collection, id).toString(),
                                folder = data?.substringBeforeLast('/')?.substringAfterLast('/') ?: "Music",
                                dateAdded = 0L,
                            )
                        }
                    }
                }
            }
            return null
        }
    }
}
