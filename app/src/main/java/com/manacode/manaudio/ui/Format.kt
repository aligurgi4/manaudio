package com.manacode.manaudio.ui

import com.manacode.manaudio.ui.tr

import java.util.Locale
import kotlin.math.abs

fun formatDuration(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
        String.format(Locale.US, tr("%d:%02d:%02d"), hours, minutes, seconds)
    } else {
        String.format(Locale.US, tr("%d:%02d"), minutes, seconds)
    }
}

fun formatLongDuration(ms: Long): String {
    val totalMinutes = (ms / 60_000L).coerceAtLeast(0L)
    val hours = totalMinutes / 60L
    val minutes = totalMinutes % 60L
    return when {
        hours > 0L && minutes > 0L -> tr("$hours hr $minutes min")
        hours > 0L -> tr("$hours hr")
        else -> tr("$minutes min")
    }
}

fun formatScanDuration(ms: Long): String {
    return when {
        ms < 1_000L -> tr("$ms ms")
        ms < 10_000L -> String.format(Locale.US, tr("%.1f s"), ms / 1000f)
        else -> tr("${ms / 1000L} s")
    }
}

fun formatRelativeTime(time: Long): String {
    if (time <= 0L) return tr("never")
    val diff = (System.currentTimeMillis() - time).coerceAtLeast(0L)
    return when {
        diff < 60_000L -> tr("just now")
        diff < 3_600_000L -> tr("${diff / 60_000L}m ago")
        diff < 86_400_000L -> tr("${diff / 3_600_000L}h ago")
        diff < 7 * 86_400_000L -> tr("${diff / 86_400_000L}d ago")
        else -> tr("${diff / (7 * 86_400_000L)}w ago")
    }
}

fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return tr("0 MB")
    val mb = bytes / (1024.0 * 1024.0)
    return if (mb >= 1024.0) {
        String.format(Locale.US, tr("%.1f GB"), mb / 1024.0)
    } else {
        String.format(Locale.US, tr("%.1f MB"), mb)
    }
}

fun trackCount(count: Int): String = if (count == 1) tr("1 track") else tr("$count tracks")

fun songCount(count: Int): String = if (count == 1) tr("1 song") else tr("$count songs")

fun albumCount(count: Int): String = if (count == 1) tr("1 album") else tr("$count albums")

fun formatSigned(value: Float): String {
    val rounded = value.toInt()
    return when {
        rounded > 0 -> tr("+$rounded")
        rounded < 0 -> tr("$rounded")
        else -> tr("0")
    }
}

fun formatSpeed(speed: Float): String {
    val rounded = (speed * 100).toInt()
    return if (rounded % 100 == 0) tr("${rounded / 100}×") else String.format(Locale.US, tr("%.2f×"), speed)
}

fun clockString(ms: Long): String {
    val totalSeconds = abs(ms / 1000L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return String.format(Locale.US, tr("%d:%02d"), minutes, seconds)
}
