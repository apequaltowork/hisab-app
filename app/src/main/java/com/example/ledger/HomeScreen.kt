@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.ledger

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun HomeScreen(
    vm: LedgerViewModel,
    onAddEntry: () -> Unit,
    onNewTrip: () -> Unit,
    onPerson: (Long) -> Unit,
    onTrip: (Long) -> Unit,
    onSettings: () -> Unit
) {
    val data by vm.data.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableStateOf(0) }
    var showArchPeople by rememberSaveable { mutableStateOf(false) }
    var showArchTrips by rememberSaveable { mutableStateOf(false) }

    val rows = remember(data) {
        data.persons.map { it to data.balance(it.id) }.sortedBy { it.first.name.lowercase() }
    }
    val pay = rows.sumOf { if (it.second > 0) it.second else 0L }
    val get = rows.sumOf { if (it.second < 0) -it.second else 0L }
    val active = rows.filter { it.second != 0L }
    val archived = rows.filter { it.second == 0L }
    val trips = remember(data) { data.trips.sortedByDescending { it.createdAt } }
    val activeTrips = trips.filter { !it.archived }
    val archivedTrips = trips.filter { it.archived }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { if (tab == 0) onAddEntry() else onNewTrip() },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text(if (tab == 0) "Add entry" else "New trip") }
            )
        }
    ) { pad ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp, end = 16.dp,
                top = pad.calculateTopPadding() + 12.dp,
                bottom = pad.calculateBottomPadding() + 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            "Hisab",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            "Your credit & debit book",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            }
            item { SummaryHeader(pay, get) }
            item { SegTabs(listOf("People", "Trips"), tab) { tab = it } }

            if (tab == 0) {
                if (rows.isEmpty()) {
                    item { EmptyText("No entries yet. Tap “Add entry”.") }
                } else if (active.isEmpty()) {
                    item { EmptyText("Everyone is settled.") }
                }
                items(active, key = { it.first.id }) { (p, b) ->
                    PersonRow(p.name, b, dim = false) { onPerson(p.id) }
                }
                if (archived.isNotEmpty()) {
                    item {
                        SectionToggle("Archive · ${archived.size} settled", showArchPeople) {
                            showArchPeople = !showArchPeople
                        }
                    }
                    if (showArchPeople) {
                        items(archived, key = { "a" + it.first.id }) { (p, b) ->
                            PersonRow(p.name, b, dim = true) { onPerson(p.id) }
                        }
                    }
                }
            } else {
                if (trips.isEmpty()) {
                    item { EmptyText("No trips yet. Tap “New trip”.") }
                } else if (activeTrips.isEmpty()) {
                    item { EmptyText("No active trips.") }
                }
                items(activeTrips, key = { it.id }) { t -> TripRow(data, t, dim = false) { onTrip(t.id) } }
                if (archivedTrips.isNotEmpty()) {
                    item {
                        SectionToggle("Archived trips · ${archivedTrips.size}", showArchTrips) {
                            showArchTrips = !showArchTrips
                        }
                    }
                    if (showArchTrips) {
                        items(archivedTrips, key = { "t" + it.id }) { t ->
                            TripRow(data, t, dim = true) { onTrip(t.id) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PersonRow(name: String, balance: Long, dim: Boolean, onClick: () -> Unit) {
    RowCard(modifier = Modifier.alpha(if (dim) 0.75f else 1f), onClick = onClick) {
        Avatar(initial(name))
        Column(Modifier.weight(1f)) {
            Text(
                name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(statusText(balance), style = MaterialTheme.typography.bodySmall, color = statusColor(balance))
        }
        if (dim) {
            Text("No balance", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            Text(
                rs(balance),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = statusColor(balance)
            )
        }
    }
}

@Composable
fun TripRow(data: AppData, trip: TripEntity, dim: Boolean, onClick: () -> Unit) {
    val exps = data.tripExpenses(trip.id)
    val total = exps.sumOf { it.expense.amount }
    val settled = exps.isNotEmpty() && data.tripSettled(trip.id)
    val b = data.tripBalance(trip.id)
    RowCard(modifier = Modifier.alpha(if (dim) 0.75f else 1f), onClick = onClick) {
        Avatar("✈", square = true)
        Column(Modifier.weight(1f)) {
            Text(
                trip.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                "${exps.size} expense${if (exps.size == 1) "" else "s"} · ${rs(total)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (settled) {
            Text("Settled", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            Column(horizontalAlignment = Alignment.End) {
                Text(rs(b), fontWeight = FontWeight.Bold, color = statusColor(b))
                Text(
                    if (b > 0) "you pay" else if (b < 0) "you get" else "settled",
                    style = MaterialTheme.typography.bodySmall,
                    color = statusColor(b)
                )
            }
        }
    }
}
