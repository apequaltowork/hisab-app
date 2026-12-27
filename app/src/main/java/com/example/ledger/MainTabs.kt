package com.example.ledger

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/** The four sections behind the bottom bar. [content] draws the chosen one. */
@Composable
fun MainTabs(content: @Composable (tab: Int) -> Unit) {
    val s = LocalStr.current
    var tab by rememberSaveable { mutableStateOf(0) }
    val holder = rememberSaveableStateHolder()
    BackHandler(enabled = tab != 0) { tab = 0 }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .navigationBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp)
                    .selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(
                    s.tabHisab to Icons.Default.Person,
                    s.tabPocket to Icons.Default.ShoppingCart,
                    s.tabSavings to Icons.Default.Star,
                    s.tabInvest to Icons.Default.DateRange
                ).forEachIndexed { i, (label, icon) ->
                    TabButton(label, icon, tab == i, Modifier.weight(1f)) { tab = i }
                }
            }
        }
    ) { pad ->
        // Only the bottom is taken here; each screen handles the status bar itself.
        val bottom = PaddingValues(bottom = pad.calculateBottomPadding())
        Box(Modifier.padding(bottom).consumeWindowInsets(bottom)) {
            holder.SaveableStateProvider(tab) { content(tab) }
        }
    }
}

/** One separate, solid button of the bottom bar. */
@Composable
private fun TabButton(label: String, icon: ImageVector, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(18.dp)
    val ink = if (selected) scheme.onPrimary else scheme.onSurfaceVariant
    Column(
        modifier
            .heightIn(min = 60.dp)
            .clip(shape)
            .background(if (selected) scheme.primary else scheme.surface)
            .border(1.dp, if (selected) scheme.primary else scheme.outlineVariant, shape)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically)
    ) {
        Icon(icon, contentDescription = null, tint = ink, modifier = Modifier.size(22.dp))
        Text(
            label,
            color = ink,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
