package com.manacode.manaudio.ui.components

import com.manacode.manaudio.ui.tr

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.manacode.manaudio.ui.theme.Ink
import com.manacode.manaudio.ui.theme.Muted
import com.manacode.manaudio.ui.theme.Silver

enum class MainTab(val label: String, val icon: ManaIcon) {
    HOME("Home", ManaIcon.HOME),
    LIBRARY("Library", ManaIcon.LIBRARY),
    PLAYLISTS("Playlists", ManaIcon.PLAYLIST),
    SETTINGS("Settings", ManaIcon.SETTINGS),
}

@Composable
fun ManaBottomBar(
    selected: MainTab,
    onSelect: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth().background(Ink)) {
        ManaDivider()
        Row(
            modifier = Modifier.fillMaxWidth().height(60.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MainTab.entries.forEach { tab ->
                val active = tab == selected
                val tint by animateColorAsState(
                    targetValue = if (active) Silver else Muted,
                    label = "tabTint",
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { onSelect(tab) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    ManaIcon(tab.icon, Modifier.size(21.dp), tint = tint)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = tr(tab.label),
                        style = MaterialTheme.typography.labelMedium,
                        color = tint,
                        maxLines = 1,
                    )
                    Spacer(Modifier.height(3.dp))
                    Box(
                        Modifier
                            .size(3.dp)
                            .clip(CircleShape)
                            .background(if (active) Silver else Color.Transparent),
                    )
                }
            }
        }
    }
}
