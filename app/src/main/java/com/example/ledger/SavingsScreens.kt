@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.ledger

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch

@Composable
fun SavingsScreen(vm: MoneyViewModel, onLabel: (Long) -> Unit) {
    val data by vm.data.collectAsStateWithLifecycle()
    val s = LocalStr.current
    var adding by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { adding = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text(s.newLabel) }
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
            item { PageTitle(s.savingsTitle) }
            item { MoneyHero(s.totalSaved, rs(animatedPaise(data.items.sumOf { it.amount }, "savings-total"))) }
            if (data.labels.isEmpty()) item { EmptyText(s.noLabels) }
            items(data.labels.sortedBy { it.name.lowercase() }, key = { it.id }) { l ->
                val pending = remember(data, l) { data.pendingDays(l, today()).size }
                RowCard(modifier = itemMotion(), onClick = { onLabel(l.id) }) {
                    Avatar(initial(l.name), square = true)
                    Column(Modifier.weight(1f)) {
                        Text(l.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(
                            if (l.auto) "${rs(l.amount)} · ${s.everyNames[l.every.coerceIn(0, 2)]}" else s.normal,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (pending > 0) {
                            Text(
                                s.notSavedCount(pending),
                                style = MaterialTheme.typography.bodySmall,
                                color = LocalPal.current.pay
                            )
                        }
                    }
                    Text(
                        rs(data.saved(l.id)),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = LocalPal.current.get
                    )
                }
            }
        }
    }

    if (adding) {
        LabelDialog(null, onDismiss = { adding = false }) { vm.saveLabel(it); adding = false }
    }
}

/** One label: a plain list of savings, or the automatic schedule with a switch per date. */
@Composable
fun SavingLabelScreen(vm: MoneyViewModel, labelId: Long, onBack: () -> Unit) {
    val data by vm.data.collectAsStateWithLifecycle()
    val s = LocalStr.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val label = data.labels.firstOrNull { it.id == labelId }
    var editLabel by remember { mutableStateOf(false) }
    var askDelete by remember { mutableStateOf(false) }
    var adding by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<SavingItemEntity?>(null) }

    val items = remember(data, labelId) {
        data.items.filter { it.labelId == labelId }
            .sortedWith(compareByDescending<SavingItemEntity> { it.day }.thenByDescending { it.id })
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            HisabTopBar(label?.name.orEmpty(), onBack) {
                if (label != null) {
                    IconButton(onClick = { editLabel = true }) { Icon(Icons.Default.Edit, contentDescription = s.editLabel) }
                    IconButton(onClick = { askDelete = true }) { Icon(Icons.Default.Delete, contentDescription = s.delete) }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            if (label != null && !label.auto) {
                ExtendedFloatingActionButton(
                    onClick = { adding = true },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text(s.addSaving) }
                )
            }
        }
    ) { pad ->
        if (label == null) return@Scaffold
        val now = today()
        // Dates already saved stay listed even if the schedule was changed later.
        val days = remember(label, items, now) {
            if (label.auto) (dueDays(label, now) + items.map { it.day }).distinct().sortedDescending() else emptyList()
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp, end = 16.dp,
                top = pad.calculateTopPadding() + 8.dp,
                bottom = pad.calculateBottomPadding() + 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item { MoneyHero(s.totalSaved, rs(animatedPaise(items.sumOf { it.amount }, "saving-$labelId"))) }
            if (label.auto) {
                item {
                    InfoCard {
                        Text(
                            "${rs(label.amount)} · ${s.everyNames[label.every.coerceIn(0, 2)]}",
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(s.nextOn(dayLabel(nextDue(label, now))), style = MaterialTheme.typography.bodySmall)
                    }
                }
                items(days, key = { "d$it" }) { day ->
                    val done = items.filter { it.day == day }
                    RowCard {
                        Column(Modifier.weight(1f)) {
                            Text(dayLabel(day), fontWeight = FontWeight.SemiBold)
                            Text(
                                if (done.isEmpty()) s.notSaved else s.saved,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (done.isEmpty()) LocalPal.current.pay else LocalPal.current.get
                            )
                        }
                        Text(rs(if (done.isEmpty()) label.amount else done.sumOf { it.amount }), fontWeight = FontWeight.Bold)
                        Switch(checked = done.isNotEmpty(), onCheckedChange = { vm.setSaved(label, day, it) })
                    }
                }
            } else {
                if (items.isEmpty()) item { EmptyText(s.noSavings) }
                items(items, key = { it.id }) { i ->
                    MoneyRow(i.note.ifBlank { s.noNote }, i.day, i.amount, itemMotion()) { editing = i }
                }
            }
        }
    }

    if (label != null && editLabel) {
        LabelDialog(label, onDismiss = { editLabel = false }) { vm.saveLabel(it); editLabel = false }
    }
    if (label != null && askDelete) {
        ConfirmDialog(s.deleteTripTitle(label.name), s.deleteLabelBody, s.delete, { askDelete = false }) {
            askDelete = false
            onBack()
            vm.deleteLabel(label)
        }
    }
    val edited = editing
    if (adding || edited != null) {
        val close = { adding = false; editing = null }
        MoneyItemDialog(
            title = if (edited != null) s.editSaving else s.addSaving,
            amount = edited?.amount,
            note = edited?.note.orEmpty(),
            day = edited?.day ?: today(),
            onDismiss = close,
            onDelete = edited?.let { i ->
                {
                    close()
                    vm.deleteItem(i)
                    scope.launch {
                        val r = snackbar.showSnackbar(s.itemDeleted, s.undo, duration = SnackbarDuration.Short)
                        if (r == SnackbarResult.ActionPerformed) vm.restoreItem(i)
                    }
                }
            }
        ) { amount, note, day ->
            vm.saveItem(SavingItemEntity(edited?.id ?: 0L, labelId, day, amount, note))
            close()
        }
    }
}

/** Creates a label, or edits one ([old] != null; its type then stays the same). */
@Composable
private fun LabelDialog(old: SavingLabelEntity?, onDismiss: () -> Unit, onSave: (SavingLabelEntity) -> Unit) {
    val s = LocalStr.current
    var name by remember { mutableStateOf(old?.name ?: "") }
    var auto by remember { mutableStateOf(old?.auto ?: false) }
    var amount by remember { mutableStateOf(old?.takeIf { it.auto }?.let { plain(it.amount) } ?: "") }
    var every by remember { mutableStateOf(old?.every ?: 2) }
    var start by remember { mutableStateOf(old?.takeIf { it.auto }?.startDay ?: today()) }
    val value = parsePaise(amount) ?: 0L
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (old == null) s.newLabel else s.editLabel) },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(s.labelName) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                if (old == null) {
                    SegTabs(listOf(s.normal, s.auto), if (auto) 1 else 0) { auto = it == 1 }
                    Text(
                        if (auto) s.autoDesc else s.normalDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (auto) {
                    AmountField(amount, { amount = it }, s.amount)
                    SegTabs(s.everyNames, every) { every = it }
                    DateButton(s.startDate, start) { start = it }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank() && (!auto || value > 0),
                onClick = {
                    onSave(
                        SavingLabelEntity(
                            old?.id ?: 0L, name.trim(), auto,
                            if (auto) value else 0L, every, if (auto) start else 0L
                        )
                    )
                }
            ) { Text(s.save) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel) } }
    )
}
