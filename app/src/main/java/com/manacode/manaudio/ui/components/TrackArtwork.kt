package com.manacode.manaudio.ui.components

import com.manacode.manaudio.ui.tr

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.manacode.manaudio.ManaudioApplication
import com.manacode.manaudio.art.ProceduralArt
import com.manacode.manaudio.data.Track
import com.manacode.manaudio.ui.theme.Surface

@Composable
fun TrackArtwork(
    track: Track?,
    modifier: Modifier = Modifier,
    corner: Dp = 6.dp,
    showLabel: Boolean = false,
    requestSize: Int = 320,
) {
    val app = LocalContext.current.applicationContext as ManaudioApplication
    val key = track?.let { tr("${it.albumKey}:${it.id}:$requestSize") } ?: tr("empty:$requestSize")
    var bitmap by remember(key) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(key) {
        bitmap = if (track == null) null else app.artwork.load(track, requestSize)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(corner))
            .background(Surface),
    ) {
        val image = bitmap
        if (image != null) {
            Image(
                bitmap = image.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        } else {
            Canvas(Modifier.fillMaxSize()) {
                with(ProceduralArt) {
                    drawCover(track, showLabel = showLabel)
                }
            }
        }
    }
}
