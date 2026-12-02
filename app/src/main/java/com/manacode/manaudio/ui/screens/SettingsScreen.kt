package com.manacode.manaudio.ui.screens

import com.manacode.manaudio.ui.tr

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.manacode.manaudio.data.AppSettings
import com.manacode.manaudio.data.CavaStyle
import com.manacode.manaudio.data.EqualizerPresets
import com.manacode.manaudio.data.LibrarySnapshot
import com.manacode.manaudio.data.PlayerUiState
import com.manacode.manaudio.data.ScanProgress
import com.manacode.manaudio.data.Track
import com.manacode.manaudio.ui.albumCount
import com.manacode.manaudio.ui.clockString
import com.manacode.manaudio.ui.components.CavaVisualizer
import com.manacode.manaudio.ui.components.ManaChip
import com.manacode.manaudio.ui.components.ManaDivider
import com.manacode.manaudio.ui.components.ManaIcon
import com.manacode.manaudio.ui.components.ManaIconButton
import com.manacode.manaudio.ui.components.ManaSwitch
import com.manacode.manaudio.ui.components.ManaWordmark
import com.manacode.manaudio.ui.components.PlayingIndicator
import com.manacode.manaudio.ui.components.ScreenHeader
import com.manacode.manaudio.ui.components.TrackArtwork
import com.manacode.manaudio.ui.formatBytes
import com.manacode.manaudio.ui.formatRelativeTime
import com.manacode.manaudio.ui.formatScanDuration
import com.manacode.manaudio.ui.formatSpeed
import com.manacode.manaudio.ui.songCount
import com.manacode.manaudio.ui.theme.Ink
import com.manacode.manaudio.ui.theme.Muted
import com.manacode.manaudio.ui.theme.Raised
import com.manacode.manaudio.ui.theme.Silver
import androidx.compose.ui.platform.LocalUriHandler
import com.manacode.manaudio.ui.theme.Surface
import kotlinx.coroutines.delay

private data class SupportMethod(val title: String, val url: String)

// Intentionally empty until MANACODE provides verified support destinations.
private val supportMethods = emptyList<SupportMethod>()

@Composable
fun SettingsScreen(
    settings: AppSettings,
    library: LibrarySnapshot,
    progress: ScanProgress,
    player: PlayerUiState,
    nowPlayingTrack: Track?,
    onDarkMode: (Boolean) -> Unit,
    onAccent: (String) -> Unit,
    onLanguage: (String) -> Unit,
    onCavaStyle: (CavaStyle) -> Unit,
    onMiniCava: (Boolean) -> Unit,
    onReduceMotion: (Boolean) -> Unit,
    onAutoScan: (Boolean) -> Unit,
    onMinDuration: (Int) -> Unit,
    onResumeSession: (Boolean) -> Unit,
    onSkipSilence: (Boolean) -> Unit,
    onSpeed: (Float) -> Unit,
    onRescan: () -> Unit,
    onClearArtworkCache: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onCreateProfile: (String) -> Unit,
    onRenameProfile: (String) -> Unit,
    onActivateProfile: (String) -> Unit,
    onRestoreDefaultProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(settings.sleepTimerEnd) {
        while (settings.sleepTimerEnd > System.currentTimeMillis()) {
            now = System.currentTimeMillis()
            delay(1000L)
        }
        now = System.currentTimeMillis()
    }
    val sleepRemaining = (settings.sleepTimerEnd - now).coerceAtLeast(0L)
    val eqPreset = tr(EqualizerPresets.all.getOrNull(settings.equalizerPreset)?.name ?: "Custom")

    LazyColumn(
        modifier = modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 28.dp),
    ) {
        item {
            ScreenHeader(
                title = tr("Settings"),
                subtitle = tr("Manaudio 1.0.0 · local only"),
            )
        }

        item {
            PersonalizationStudio(
                settings = settings,
                onDarkMode = onDarkMode,
                onAccent = onAccent,
                onCavaStyle = onCavaStyle,
                onMiniCava = onMiniCava,
                onReduceMotion = onReduceMotion,
                onCreateProfile = onCreateProfile,
                onRenameProfile = onRenameProfile,
                onActivateProfile = onActivateProfile,
                onRestoreDefault = onRestoreDefaultProfile,
            )
        }

        item { SettingsSection(tr("SUPPORT")) }
        item {
            val uriHandler = LocalUriHandler.current
            SettingsCard {
                SettingsRow(
                    title = tr("Support MANACODE"),
                    icon = ManaIcon.HEART,
                )
                ManaDivider()
                Text(
                    text = tr("MANAUDIO is a free music player developed by MANACODE. If you enjoy using it, you can optionally support its continued development."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Silver,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                )
                if (supportMethods.isEmpty()) {
                    Text(
                        text = tr("Support methods will be available soon."),
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                    )
                } else {
                    supportMethods.forEach { method ->
                        TextButton(onClick = { uriHandler.openUri(method.url) }) {
                            Text(tr(method.title))
                        }
                    }
                }
            }
        }

        item { SettingsSection(tr("LANGUAGE")) }
        item {
            SettingsCard {
                SettingsRow(
                    title = tr("Choose language"),
                    subtitle = tr(if (settings.language == "fa") "فارسی" else "English"),
                    icon = ManaIcon.LIBRARY,
                    trailing = {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ManaChip(
                                label = tr("English"),
                                selected = settings.language == "en",
                                onClick = { onLanguage("en") },
                            )
                            ManaChip(
                                label = tr("فارسی"),
                                selected = settings.language == "fa",
                                onClick = { onLanguage("fa") },
                            )
                        }
                    },
                )
            }
        }

        item { SettingsSection(tr("LIBRARY")) }
        item {
            SettingsCard {
                SettingsRow(
                    title = tr("Scan on launch"),
                    subtitle = tr("Refresh the index when Manaudio opens"),
                    trailing = {
                        ManaSwitch(checked = settings.autoScanOnLaunch, onCheckedChange = onAutoScan)
                    },
                )
                ManaDivider()
                SettingsRow(
                    title = tr("Minimum length"),
                    subtitle = tr("Hide clips shorter than ${settings.minDurationSec}s"),
                    trailing = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            StepButton(tr("−")) {
                                onMinDuration((settings.minDurationSec - 10).coerceAtLeast(0))
                            }
                            Text(
                                text = tr("${settings.minDurationSec}s"),
                                style = MaterialTheme.typography.titleSmall,
                                color = Silver,
                                modifier = Modifier.width(46.dp),
                                textAlign = TextAlign.Center,
                            )
                            StepButton(tr("+")) {
                                onMinDuration((settings.minDurationSec + 10).coerceAtMost(300))
                            }
                        }
                    },
                )
                ManaDivider()
                SettingsRow(
                    title = tr("Scan now"),
                    subtitle = if (progress.scanning) {
                        tr("Scanning · ${progress.found} found")
                    } else {
                        tr("${songCount(library.tracks.size)} · indexed ${formatRelativeTime(library.scannedAt)}")
                    },
                    icon = ManaIcon.SCAN,
                    onClick = onRescan,
                    trailing = {
                        if (progress.scanning) {
                            ManaIcon(ManaIcon.REFRESH, Modifier.size(17.dp), tint = Muted)
                        } else {
                            ManaIcon(ManaIcon.CHEVRON_RIGHT, Modifier.size(17.dp), tint = Muted)
                        }
                    },
                )
                ManaDivider()
                SettingsRow(
                    title = tr("Clear artwork cache"),
                    subtitle = tr("Frees decoded covers. The library index stays."),
                    icon = ManaIcon.TRASH,
                    onClick = onClearArtworkCache,
                    trailing = {
                        ManaIcon(ManaIcon.CHEVRON_RIGHT, Modifier.size(17.dp), tint = Muted)
                    },
                )
            }
        }

        item { SettingsSection(tr("PLAYBACK")) }
        item {
            SettingsCard {
                SettingsRow(
                    title = tr("Resume last session"),
                    subtitle = tr("Return to the last track and position"),
                    trailing = {
                        ManaSwitch(checked = settings.resumeLastSession, onCheckedChange = onResumeSession)
                    },
                )
                ManaDivider()
                SettingsRow(
                    title = tr("Skip silence"),
                    subtitle = tr("Jump over silent passages"),
                    trailing = {
                        ManaSwitch(checked = settings.skipSilence, onCheckedChange = onSkipSilence)
                    },
                )
                ManaDivider()
                Column(Modifier.padding(horizontal = 16.dp).padding(top = 13.dp, bottom = 12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(tr("Playback speed"), style = MaterialTheme.typography.titleMedium, color = Silver)
                            Text(
                                text = formatSpeed(settings.playbackSpeed),
                                style = MaterialTheme.typography.bodySmall,
                                color = Muted,
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        items(listOf(0.75f, 1f, 1.25f, 1.5f, 2f)) { speed ->
                            ManaChip(
                                label = formatSpeed(speed),
                                selected = kotlin.math.abs(settings.playbackSpeed - speed) < 0.01f,
                                onClick = { onSpeed(speed) },
                            )
                        }
                    }
                }
                ManaDivider()
                SettingsRow(
                    title = tr("Equalizer"),
                    subtitle = if (settings.equalizerEnabled) tr("On · $eqPreset") else tr("Off · $eqPreset"),
                    icon = ManaIcon.EQUALIZER,
                    onClick = onOpenEqualizer,
                    trailing = {
                        ManaIcon(ManaIcon.CHEVRON_RIGHT, Modifier.size(17.dp), tint = Muted)
                    },
                )
                ManaDivider()
                SettingsRow(
                    title = tr("Sleep timer"),
                    subtitle = if (sleepRemaining > 0L) {
                        tr("${clockString(sleepRemaining)} remaining")
                    } else {
                        tr("Pause playback after a set time")
                    },
                    icon = ManaIcon.SLEEP,
                    onClick = onOpenSleepTimer,
                    trailing = {
                        ManaIcon(ManaIcon.CHEVRON_RIGHT, Modifier.size(17.dp), tint = Muted)
                    },
                )
            }
        }

        item { SettingsSection(tr("NOTIFICATION")) }
        item {
            SettingsCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onOpenNotificationSettings,
                        )
                        .padding(16.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = tr("PLAYBACK NOTIFICATION"),
                            style = MaterialTheme.typography.labelSmall,
                            color = Muted,
                            modifier = Modifier.weight(1f),
                        )
                        ManaIcon(ManaIcon.BELL, Modifier.size(15.dp), tint = Muted)
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Ink)
                            .border(1.dp, Raised, RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TrackArtwork(
                            track = nowPlayingTrack,
                            modifier = Modifier.size(46.dp),
                            corner = 7.dp,
                            requestSize = 192,
                        )
                        Spacer(Modifier.width(11.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = player.title.ifBlank { tr("Midnight Echo") },
                                style = MaterialTheme.typography.titleSmall,
                                color = Silver,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(1.dp))
                            Text(
                                text = player.artist.ifBlank { tr("Unknown Artist") },
                                style = MaterialTheme.typography.bodySmall,
                                color = Muted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(5.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                ManaIcon(ManaIcon.SHUFFLE, Modifier.size(12.dp), tint = Muted)
                                Spacer(Modifier.width(12.dp))
                                ManaIcon(ManaIcon.PREVIOUS, Modifier.size(12.dp), tint = Muted)
                                Spacer(Modifier.width(10.dp))
                                Box(
                                    Modifier.size(24.dp).clip(CircleShape).background(Silver),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    ManaIcon(
                                        if (player.playing) ManaIcon.PAUSE else ManaIcon.PLAY,
                                        Modifier.size(12.dp),
                                        tint = Ink,
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                ManaIcon(ManaIcon.NEXT, Modifier.size(12.dp), tint = Muted)
                                Spacer(Modifier.width(12.dp))
                                ManaIcon(ManaIcon.REPEAT, Modifier.size(12.dp), tint = Muted)
                                Spacer(Modifier.weight(1f))
                                PlayingIndicator(playing = player.playing, tint = Muted)
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = tr("Tap to choose how Manaudio notifications appear on the lock screen and shade."),
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                    )
                }
            }
        }

        item { SettingsSection(tr("ABOUT")) }
        item {
            SettingsCard {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    ManaWordmark(fontSize = 15.sp)
                    Spacer(Modifier.weight(1f))
                    Text(tr("1.0.0"), style = MaterialTheme.typography.labelMedium, color = Muted)
                }
                ManaDivider()
                Column(Modifier.padding(16.dp)) {
                    Text(
                        text = tr("${songCount(library.tracks.size)} · ${albumCount(library.albums.size)} · ${formatBytes(library.tracks.sumOf { it.size })}"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Silver,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = tr("Indexed in ${formatScanDuration(library.scanDurationMs)} · ${formatRelativeTime(library.scannedAt)}"),
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = tr("Manaudio reads audio with MediaStore, keeps the index on this device, and never sends listening data anywhere. No network permission is requested."),
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                    )
                }
            }
        }

        item {
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = tr("MANAUDIO · MANACODE"),
                    style = MaterialTheme.typography.labelSmall,
                    color = Muted,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = tr("LOCAL LIBRARY · OFFLINE BY DESIGN"),
                    style = MaterialTheme.typography.labelSmall,
                    color = Raised,
                )
            }
        }
    }
}

@Composable
private fun SettingsSection(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        color = Muted,
        modifier = Modifier.padding(horizontal = 20.dp).padding(top = 24.dp, bottom = 8.dp),
    )
}

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Surface)
            .border(1.dp, Raised, RoundedCornerShape(16.dp)),
        content = content,
    )
}

@Composable
private fun SettingsRow(
    title: String,
    subtitle: String? = null,
    icon: ManaIcon? = null,
    onClick: (() -> Unit)? = null,
    trailing: @Composable () -> Unit = {},
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onClick,
                    )
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(Raised.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center,
            ) {
                ManaIcon(icon, Modifier.size(17.dp), tint = Muted)
            }
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = Silver,
                maxLines = 1,
            )
            if (subtitle != null) {
                Spacer(Modifier.height(1.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                    maxLines = 2,
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        trailing()
    }
}

@Composable
private fun StepButton(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .border(1.dp, Raised, CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = MaterialTheme.typography.titleMedium, color = Silver)
    }
}
