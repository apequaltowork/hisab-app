@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.ledger

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun HomeScreen(
    vm: LedgerViewModel,
    /** Pocket, savings and investment records, counted for the backup reminder. */
    moneyRecords: Int,
    onAddEntry: () -> Unit,
    onNewTrip: () -> Unit,
    onPerson: (Long) -> Unit,
    onTrip: (Long) -> Unit,
    onSettings: () -> Unit
) {
    val data by vm.data.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val s = LocalStr.current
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
                text = { Text(if (tab == 0) s.addEntry else s.newTrip) }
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
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(R.drawable.logo_mark),
                        contentDescription = null,
                        modifier = Modifier.size(48.dp).clip(RoundedCornerShape(13.dp))
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
                        Text(
                            buildAnnotatedString {
                                withStyle(SpanStyle(color = MaterialTheme.colorScheme.onBackground)) { append(s.brandFirst) }
                                append(" ")
                                withStyle(SpanStyle(color = if (dark) BrandOrange else BrandOrangeDeep)) { append(s.brandSecond) }
                            },
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            s.tagline,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onSettings) {
                        Icon(Icons.Default.Settings, contentDescription = s.settings)
                    }
                }
            }
            item { SummaryHeader(pay, get) }
            // Remind once there is something worth losing and no backup for two weeks.
            if (data.entries.size + data.expenses.size + moneyRecords >= 5 &&
                System.currentTimeMillis() - settings.lastBackup > 14L * 24 * 60 * 60 * 1000
            ) {
                item {
                    RowCard(onClick = onSettings) {
                        Column(Modifier.weight(1f)) {
                            Text(s.remindBackup, fontWeight = FontWeight.SemiBold)
                            Text(
                                s.remindBackupDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            item { SegTabs(listOf(s.people, s.trips), tab) { tab = it } }

            if (tab == 0) {
                if (rows.isEmpty()) {
                    item { EmptyText(s.noEntries) }
                } else if (active.isEmpty()) {
                    item { EmptyText(s.everyoneSettled) }
                }
                items(active, key = { "p" + it.first.id }) { (p, b) ->
                    PersonRow(p.name, b, dim = false, modifier = itemMotion()) { onPerson(p.id) }
                }
                if (archived.isNotEmpty()) {
                    item {
                        SectionToggle(s.archiveSettled(archived.size), showArchPeople) {
                            showArchPeople = !showArchPeople
                        }
                    }
                    if (showArchPeople) {
                        items(archived, key = { "ap" + it.first.id }) { (p, b) ->
                            PersonRow(p.name, b, dim = true, modifier = itemMotion()) { onPerson(p.id) }
                        }
                    }
                }
            } else {
                if (trips.isEmpty()) {
                    item { EmptyText(s.noTrips) }
                } else if (activeTrips.isEmpty()) {
                    item { EmptyText(s.noActiveTrips) }
                }
                items(activeTrips, key = { "t" + it.id }) { t -> TripRow(data, t, dim = false, modifier = itemMotion()) { onTrip(t.id) } }
                if (archivedTrips.isNotEmpty()) {
                    item {
                        SectionToggle(s.archivedTrips(archivedTrips.size), showArchTrips) {
                            showArchTrips = !showArchTrips
                        }
                    }
                    if (showArchTrips) {
                        items(archivedTrips, key = { "at" + it.id }) { t ->
                            TripRow(data, t, dim = true, modifier = itemMotion()) { onTrip(t.id) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PersonRow(name: String, balance: Long, dim: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    RowCard(modifier = modifier.alpha(if (dim) 0.75f else 1f), onClick = onClick) {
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
            Text(LocalStr.current.noBalance, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
fun TripRow(data: AppData, trip: TripEntity, dim: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val s = LocalStr.current
    val exps = data.tripExpenses(trip.id)
    val total = exps.sumOf { it.expense.amount }
    val settled = exps.isNotEmpty() && data.tripSettled(trip.id)
    val b = data.tripBalance(trip.id)
    RowCard(modifier = modifier.alpha(if (dim) 0.75f else 1f), onClick = onClick) {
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
                "${s.expenseCount(exps.size)} · ${rs(total)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (settled) {
            Text(s.settled, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            Column(horizontalAlignment = Alignment.End) {
                Text(rs(b), fontWeight = FontWeight.Bold, color = statusColor(b))
                Text(
                    if (b > 0) s.youPayShort else if (b < 0) s.youGetShort else s.settled,
                    style = MaterialTheme.typography.bodySmall,
                    color = statusColor(b)
                )
            }
        }
    }
}
