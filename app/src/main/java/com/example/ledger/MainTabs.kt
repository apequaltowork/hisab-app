package com.example.ledger

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier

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
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                listOf(
                    s.tabHisab to Icons.Default.Person,
                    s.tabPocket to Icons.Default.ShoppingCart,
                    s.tabSavings to Icons.Default.Star,
                    s.tabInvest to Icons.Default.DateRange
                ).forEachIndexed { i, (label, icon) ->
                    NavigationBarItem(
                        selected = tab == i,
                        onClick = { tab = i },
                        icon = { Icon(icon, contentDescription = null) },
                        label = { Text(label, maxLines = 1) }
                    )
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
