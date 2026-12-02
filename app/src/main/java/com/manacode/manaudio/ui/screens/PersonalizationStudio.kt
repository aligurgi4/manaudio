package com.manacode.manaudio.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.manacode.manaudio.data.AppSettings
import com.manacode.manaudio.data.CavaStyle
import com.manacode.manaudio.data.PersonalizationCategory
import com.manacode.manaudio.data.PersonalizationOption
import com.manacode.manaudio.ui.tr
import com.manacode.manaudio.ui.components.CavaVisualizer
import com.manacode.manaudio.ui.components.ManaChip
import com.manacode.manaudio.ui.components.ManaSwitch
import com.manacode.manaudio.ui.theme.Accent
import com.manacode.manaudio.ui.theme.Ink
import com.manacode.manaudio.ui.theme.Muted
import com.manacode.manaudio.ui.theme.Raised
import com.manacode.manaudio.ui.theme.Silver
import com.manacode.manaudio.ui.theme.Surface

private val accentOptions = listOf(
    "mono" to "Mono", "amber" to "Amber", "blue" to "Blue", "violet" to "Violet", "teal" to "Teal",
)

@Composable
fun PersonalizationStudio(
    settings: AppSettings,
    onDarkMode: (Boolean) -> Unit,
    onAccent: (String) -> Unit,
    onCavaStyle: (CavaStyle) -> Unit,
    onMiniCava: (Boolean) -> Unit,
    onReduceMotion: (Boolean) -> Unit,
    onCreateProfile: (String) -> Unit,
    onRenameProfile: (String) -> Unit,
    onActivateProfile: (String) -> Unit,
    onRestoreDefault: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedOption by remember { mutableStateOf<PersonalizationOption?>(null) }
    var profileDialog by remember { mutableStateOf<ProfileDialog?>(null) }
    var profileName by remember { mutableStateOf("") }

    Column(modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
        Text(
            tr("PERSONALIZATION"),
            style = MaterialTheme.typography.labelSmall,
            color = Muted,
            modifier = Modifier.padding(top = 20.dp, bottom = 8.dp),
        )
        StudioCard {
            StudioHeading("Appearance", "Theme and accent controls")
            StudioDivider()
            StudioRow("Theme", if (settings.darkMode) "Dark" else "Light") {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ManaChip("Dark", settings.darkMode, { onDarkMode(true) })
                    ManaChip("Light", !settings.darkMode, { onDarkMode(false) })
                }
            }
            StudioDivider()
            Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(tr("Accent color"), style = MaterialTheme.typography.titleSmall, color = Silver)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(accentOptions) { (key, label) ->
                        AccentOption(key, label, settings.accentKey == key) { onAccent(key) }
                    }
                }
            }
            PersonalizationOptionRows(PersonalizationCategory.APPEARANCE, onOption = { selectedOption = it })
        }

        Spacer(Modifier.height(12.dp))
        StudioCard {
            StudioHeading("Layout Studio", "Fine control over home and player composition")
            StudioRow("Mini cava", "Small bars beside the mini player") {
                ManaSwitch(settings.showMiniCava, onMiniCava)
            }
            StudioDivider()
            PersonalizationOptionRows(PersonalizationCategory.LAYOUT, onOption = { selectedOption = it })
        }

        Spacer(Modifier.height(12.dp))
        StudioCard {
            StudioHeading("Visualizer Lab", "Choose a live visualizer style")
            CavaVisualizer(
                style = settings.cavaStyle,
                demo = true,
                modifier = Modifier.fillMaxWidth().height(54.dp).padding(horizontal = 16.dp),
            )
            LazyRow(
                modifier = Modifier.padding(top = 8.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                items(CavaStyle.entries) { style ->
                    ManaChip(tr(style.label), settings.cavaStyle == style, { onCavaStyle(style) })
                }
            }
            PersonalizationOptionRows(PersonalizationCategory.VISUALIZER, onOption = { selectedOption = it })
        }

        Spacer(Modifier.height(12.dp))
        StudioCard {
            StudioHeading("Motion Studio", "Keep motion calm or tune advanced effects")
            StudioRow("Reduce motion", "${tr("Reduce motion details")}") {
                ManaSwitch(settings.reduceMotion, onReduceMotion)
            }
            PersonalizationOptionRows(PersonalizationCategory.MOTION, onOption = { selectedOption = it })
        }

        Spacer(Modifier.height(12.dp))
        StudioCard {
            StudioHeading("Typography", "Persian and English text remain supported")
            PersonalizationOptionRows(PersonalizationCategory.TYPOGRAPHY, onOption = { selectedOption = it })
        }

        Spacer(Modifier.height(12.dp))
        StudioCard {
            StudioHeading("Theme Profiles", "Saved locally and restored when you reopen MANAUDIO")
            if (settings.profiles.isEmpty()) {
                Text(tr("No saved profiles"), color = Muted, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(16.dp))
            } else {
                settings.profiles.forEach { profile ->
                    StudioRow(profile.name, if (profile.id == settings.activeProfileId) tr("Active profile") else null) {
                        ManaChip(
                            if (profile.id == settings.activeProfileId) tr("Active") else tr("Use"),
                            profile.id == settings.activeProfileId,
                            { onActivateProfile(profile.id) },
                        )
                    }
                }
            }
            StudioDivider()
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                TextButton(onClick = { profileName = ""; profileDialog = ProfileDialog.CREATE }) { Text(tr("Save profile")) }
                TextButton(onClick = {
                    profileName = settings.profiles.firstOrNull { it.id == settings.activeProfileId }?.name.orEmpty()
                    profileDialog = ProfileDialog.RENAME
                }) { Text(tr("Rename")) }
                TextButton(onClick = onRestoreDefault) { Text(tr("Restore default")) }
            }
        }
        Spacer(Modifier.height(16.dp))
    }

    selectedOption?.let { option ->
        AlertDialog(
            onDismissRequest = { selectedOption = null },
            title = { Text(tr(option.title)) },
            text = {
                Column {
                    Text(tr(option.description), style = MaterialTheme.typography.bodyMedium, color = Silver)
                    Spacer(Modifier.height(12.dp))
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Ink)
                            .border(1.dp, Raised, RoundedCornerShape(12.dp)).padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(tr("Preview"), style = MaterialTheme.typography.labelMedium, color = Muted)
                        Spacer(Modifier.width(10.dp))
                        Text(tr(option.preview), style = MaterialTheme.typography.titleSmall, color = Accent)
                    }
                }
            },
            confirmButton = { TextButton(onClick = { selectedOption = null }) { Text(tr("Done")) } },
            dismissButton = { TextButton(onClick = { selectedOption = null }) { Text(tr("Close")) } },
        )
    }

    profileDialog?.let { action ->
        AlertDialog(
            onDismissRequest = { profileDialog = null },
            title = { Text(tr(if (action == ProfileDialog.CREATE) "Save profile" else "Rename profile")) },
            text = {
                OutlinedTextField(
                    value = profileName,
                    onValueChange = { profileName = it.take(28) },
                    label = { Text(tr("Profile name")) },
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (profileName.isNotBlank()) {
                        if (action == ProfileDialog.CREATE) onCreateProfile(profileName) else onRenameProfile(profileName)
                        profileDialog = null
                    }
                }) { Text(tr("Save")) }
            },
            dismissButton = { TextButton(onClick = { profileDialog = null }) { Text(tr("Cancel")) } },
        )
    }
}

private enum class ProfileDialog { CREATE, RENAME }

@Composable
private fun PersonalizationOptionRows(category: PersonalizationCategory, onOption: (PersonalizationOption) -> Unit) {
    PersonalizationOption.catalog.filter { it.category == category }.forEach { option ->
        StudioDivider()
        Row(
            Modifier.fillMaxWidth()
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onOption(option) }
                .padding(horizontal = 16.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(tr(option.title), style = MaterialTheme.typography.titleSmall, color = Silver)
                Spacer(Modifier.height(2.dp))
                Text(tr(option.description), style = MaterialTheme.typography.bodySmall, color = Muted, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(5.dp))
                Text("${tr("Preview")}: ${tr(option.preview)}", style = MaterialTheme.typography.labelSmall, color = Accent, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun AccentOption(key: String, label: String, selected: Boolean, onClick: () -> Unit) {
    val color = when (key) {
        "amber" -> Color(0xFFE2B66F)
        "blue" -> Color(0xFF86AFCB)
        "violet" -> Color(0xFFB6A0D8)
        "teal" -> Color(0xFF80B8AA)
        else -> Silver
    }
    Row(
        Modifier.clip(CircleShape).background(if (selected) color.copy(alpha = 0.15f) else Color.Transparent)
            .border(1.dp, if (selected) color else Raised, CircleShape)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(6.dp))
        Text(tr(label), style = MaterialTheme.typography.labelMedium, color = if (selected) Silver else Muted)
    }
}

@Composable
private fun StudioCard(content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Surface)
            .border(1.dp, Raised, RoundedCornerShape(16.dp)),
    ) { content() }
}

@Composable
private fun StudioHeading(title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
        Text(tr(title), style = MaterialTheme.typography.titleMedium, color = Silver)
        Spacer(Modifier.height(2.dp))
        Text(tr(subtitle), style = MaterialTheme.typography.bodySmall, color = Muted)
    }
}

@Composable
private fun StudioRow(title: String, subtitle: String?, trailing: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(tr(title), style = MaterialTheme.typography.titleSmall, color = Silver, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(tr(subtitle), style = MaterialTheme.typography.bodySmall, color = Muted, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
        Spacer(Modifier.width(8.dp))
        trailing()
    }
}

@Composable
private fun StudioDivider() {
    Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(1.dp).background(Raised.copy(alpha = 0.7f)))
}
