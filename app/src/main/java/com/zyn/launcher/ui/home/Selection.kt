package com.zyn.launcher.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.zyn.launcher.ui.theme.LocalAccent
import com.zyn.launcher.ui.theme.Tokens

/** Keys of the apps ticked in edit mode; provided by the home screen, empty outside it. */
val LocalSelectedApps = staticCompositionLocalOf<Set<String>> { emptySet() }

/**
 * Edit mode multi-select marker, shown in place of the "−" button once an app is ticked:
 * an empty ring while unticked, an accent disc with a check while ticked.
 */
@Composable
fun SelectBadge(checked: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = CircleShape
    Box(
        modifier
            .size(24.dp)
            .clip(shape)
            .background(if (checked) LocalAccent.current.primary else Color(0x993A3A3C))
            .border(1.5.dp, Color.White.copy(alpha = if (checked) 0.9f else 0.7f), shape)
            .clickable(interactionSource = null, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (checked) {
            Icon(Icons.Rounded.Check, contentDescription = null, tint = Tokens.TextPrimary, modifier = Modifier.size(16.dp))
        }
    }
}
