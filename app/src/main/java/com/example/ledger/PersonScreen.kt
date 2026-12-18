@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.ledger

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch

@Composable
fun PersonScreen(
    vm: LedgerViewModel,
    personId: Long,
    onBack: () -> Unit,
    onAddEntry: () -> Unit,
    onEditEntry: (Long) -> Unit,
    onTrip: (Long) -> Unit
) {
    val data by vm.data.collectAsStateWithLifecycle()
    val s = LocalStr.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val person = data.person(personId)
    if (person == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }
    val balance = data.balance(personId)
    val entries = data.entries.filter { it.personId == personId }.sortedByDescending { it.createdAt }
    val trips = data.trips.filter { personId in data.tripPeople(it.id) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { HisabTopBar(person.name, onBack) },
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddEntry,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text(s.addEntry) }
            )
        }
    ) { pad ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp, end = 16.dp,
                top = pad.calculateTopPadding() + 8.dp,
                bottom = pad.calculateBottomPadding() + 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Avatar(initial(person.name), size = 60.dp)
                        Spacer(Modifier.height(6.dp))
                        Text(statusText(balance), color = statusColor(balance), style = MaterialTheme.typography.titleMedium)
                        if (balance != 0L) {
                            Text(rs(animatedPaise(balance, "person-$personId")), color = statusColor(balance), fontSize = 36.sp, fontWeight = FontWeight.Bold)
                            Text(
                                s.entriesAndTrips,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FilledTonalButton(onClick = { vm.settle(personId, balance, s.settled) }) { Text(s.markSettled) }
                        } else {
                            Text(
                                s.shownInArchive,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            item { SectionLabel(s.entriesTapEdit) }
            if (entries.isEmpty()) item { EmptyText(s.noSeparateEntries) }
            items(entries, key = { it.id }) { e ->
                val tint = if (e.isCredit) LocalPal.current.pay else LocalPal.current.get
                RowCard(modifier = itemMotion(), onClick = { onEditEntry(e.id) }) {
                    Box(
                        Modifier.size(36.dp).clip(CircleShape).background(tint.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) { Text(if (e.isCredit) "+" else "−", color = tint, fontWeight = FontWeight.Bold, fontSize = 18.sp) }
                    Column(Modifier.weight(1f)) {
                        Text(
                            (if (e.isCredit) s.credit else s.debit) + " " + rs(e.amount),
                            fontWeight = FontWeight.SemiBold,
                            color = tint
                        )
                        Text(
                            dateText(e.createdAt) + if (e.note.isNotBlank()) " · " + e.note else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = {
                        vm.deleteEntry(e)
                        scope.launch {
                            val r = snackbar.showSnackbar(s.entryDeleted, actionLabel = s.undo, duration = SnackbarDuration.Short)
                            if (r == SnackbarResult.ActionPerformed) vm.restoreEntry(e)
                        }
                    }) {
                        Icon(Icons.Default.Delete, contentDescription = s.deleteEntry, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            if (trips.isNotEmpty()) {
                item { SectionLabel(s.fromTrips) }
                items(trips, key = { "t" + it.id }) { t ->
                    val pv = data.pair(t.id, personId)
                    RowCard(modifier = itemMotion(), onClick = { onTrip(t.id) }) {
                        Avatar("✈", square = true)
                        Column(Modifier.weight(1f)) {
                            Text(
                                t.name + if (t.archived) "  · " + s.archivedTag else "",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(statusText(pv), style = MaterialTheme.typography.bodySmall, color = statusColor(pv))
                        }
                    }
                }
            }
        }
    }
}
