@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.example.ledger

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch

// =====================================================================
// New trip: just a name. People are added later, per expense.
// =====================================================================

@Composable
fun NewTripScreen(vm: LedgerViewModel, onBack: () -> Unit, onCreated: (Long) -> Unit) {
    var name by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { HisabTopBar("New trip", onBack) }
    ) { pad ->
        Column(Modifier.padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; error = false },
                label = { Text("Trip name") },
                placeholder = { Text("Goa trip") },
                singleLine = true,
                isError = error,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                "You add people later, while adding each expense.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (error) Text("Give the trip a name.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            Button(
                onClick = { if (name.isBlank()) error = true else vm.createTrip(name, onCreated) },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(54.dp)
            ) { Text("Create trip", fontSize = 16.sp, fontWeight = FontWeight.SemiBold) }
        }
    }
}

// =====================================================================
// Trip: list of expenses, balances with you, archive, share
// =====================================================================

@Composable
fun TripScreen(
    vm: LedgerViewModel,
    tripId: Long,
    onBack: () -> Unit,
    onPerson: (Long) -> Unit,
    onAddExpense: () -> Unit,
    onExpense: (Long) -> Unit
) {
    val data by vm.data.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current
    var confirmDelete by remember { mutableStateOf(false) }
    var confirmArchive by remember { mutableStateOf(false) }

    val trip = data.trips.firstOrNull { it.id == tripId }
    if (trip == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }
    val exps = data.expensesOf(tripId)
    val people = data.tripPeople(tripId)
    val total = exps.sumOf { it.expense.amount }
    val b = data.tripBalance(tripId)
    val settled = exps.isNotEmpty() && data.tripSettled(tripId)
    val ro = trip.archived

    fun archiveNow() {
        vm.setArchived(tripId, true)
        scope.launch { snackbar.showSnackbar("Trip archived. Balances still count in your totals.") }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            HisabTopBar(trip.name, onBack) {
                IconButton(onClick = {
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, data.summaryText(tripId, settings.name))
                    }
                    ctx.startActivity(Intent.createChooser(send, "Share summary"))
                }) { Icon(Icons.Default.Share, contentDescription = "Share summary") }
                if (ro) {
                    TextButton(onClick = {
                        vm.setArchived(tripId, false)
                        scope.launch { snackbar.showSnackbar("Trip is active again") }
                    }) { Text("Unarchive") }
                } else {
                    TextButton(onClick = {
                        if (exps.isEmpty() || settled) archiveNow() else confirmArchive = true
                    }) { Text("Archive") }
                }
                IconButton(onClick = { confirmDelete = true }) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete trip")
                }
            }
        },
        floatingActionButton = {
            if (!ro) {
                ExtendedFloatingActionButton(
                    onClick = onAddExpense,
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Add expense") }
                )
            }
        }
    ) { pad ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp, end = 16.dp,
                top = pad.calculateTopPadding() + 4.dp,
                bottom = pad.calculateBottomPadding() + 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (ro) {
                item {
                    InfoCard {
                        Text("Archived · read only", fontWeight = FontWeight.Medium)
                        Text(
                            "Balances still count on the dashboard until they are settled.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            item {
                val on = MaterialTheme.colorScheme.onPrimary
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Text("Total spent", color = on.copy(alpha = 0.85f), style = MaterialTheme.typography.bodyMedium)
                        Text(rs(total), color = on, fontSize = 36.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            StatTile("Expenses", exps.size.toString(), Modifier.weight(1f))
                            StatTile(
                                if (settled) "Status" else if (b > 0) "You pay" else "You get",
                                if (settled) "Settled" else rs(b),
                                Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
            item { SectionLabel("Expenses · tap to open") }
            if (exps.isEmpty()) item { EmptyText("No expenses yet. Tap “Add expense”.") }
            items(exps, key = { it.expense.id }) { ef ->
                val removed = ef.shares.count { !it.active }
                RowCard(onClick = { onExpense(ef.expense.id) }) {
                    Avatar("₹", size = 38.dp)
                    Column(Modifier.weight(1f)) {
                        Text(
                            ef.expense.note.ifBlank { "Expense" },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "Shared by ${ef.activeIds.size} · Paid by ${data.nameOf(ef.expense.payerId)}" +
                                if (removed > 0) " · $removed removed" else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(rs(ef.expense.amount), fontWeight = FontWeight.Bold)
                }
            }
            if (people.isNotEmpty()) {
                item { SectionLabel("People in this trip") }
                items(people, key = { "p$it" }) { id ->
                    val pv = data.pair(tripId, id)
                    RowCard(onClick = { onPerson(id) }) {
                        Avatar(initial(data.nameOf(id)))
                        Column(Modifier.weight(1f)) {
                            Text(data.nameOf(id), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(statusText(pv), style = MaterialTheme.typography.bodySmall, color = statusColor(pv))
                        }
                    }
                }
            }
        }
    }

    if (confirmArchive) {
        val n = people.count { data.balance(it) != 0L }
        AlertDialog(
            onDismissRequest = { confirmArchive = false },
            title = { Text("Archive ${trip.name}?") },
            text = {
                Text(
                    "$n ${if (n == 1) "person still has" else "people still have"} a balance. " +
                        "Archiving does not remove it. Their totals stay on the dashboard."
                )
            },
            confirmButton = { TextButton(onClick = { confirmArchive = false; archiveNow() }) { Text("Archive") } },
            dismissButton = { TextButton(onClick = { confirmArchive = false }) { Text("Cancel") } }
        )
    }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete ${trip.name}?") },
            text = { Text("This deletes the trip and all its expenses. Balances from this trip will disappear.") },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; vm.deleteTrip(tripId, onBack) }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } }
        )
    }
}

// =====================================================================
// Add expense: step 1 = amount + note, step 2 = who shares it
// =====================================================================

@Composable
fun NewExpenseScreen(vm: LedgerViewModel, tripId: Long, onBack: () -> Unit) {
    val data by vm.data.collectAsStateWithLifecycle()
    var step by rememberSaveable { mutableStateOf(1) }
    var amountText by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    var payer by rememberSaveable { mutableStateOf(ME) }
    var sel by rememberSaveable { mutableStateOf(listOf(ME)) }
    var sharedTouched by rememberSaveable { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    val trip = data.trips.firstOrNull { it.id == tripId }
    val amount = parsePaise(amountText) ?: 0L
    val tripPeople = remember(data) { data.tripPeople(tripId) }
    val inTrip = remember(tripPeople) { tripPeople.toSet() }
    // The payer does not have to share the expense (e.g. paid for others only).
    val effPayer = payer

    BackHandler(enabled = step == 2) { step = 1 }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            HisabTopBar(if (step == 1) "Add expense" else "Who shares it?", onBack = { if (step == 2) step = 1 else onBack() })
        }
    ) { pad ->
        Column(
            Modifier
                .padding(pad)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                (trip?.name ?: "") + " · step $step of 2",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (step == 1) {
                AmountField(amountText, { amountText = it; error = "" }, "Amount", big = true)
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("What for (note)") },
                    placeholder = { Text("Hotel, fuel, dinner…") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Who paid?", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                PayerPicker(vm, data, payer, tripPeople) { payer = it }
                if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                Button(
                    onClick = {
                        if (amount > 0) {
                            error = ""
                            // First time on step 2: the person who paid usually shares too.
                            if (!sharedTouched && payer != ME && payer !in sel) sel = sel + payer
                            step = 2
                        } else error = "Enter the amount first."
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(54.dp)
                ) { Text("Next: who shares?", fontSize = 16.sp, fontWeight = FontWeight.SemiBold) }
            } else {
                InfoCard {
                    Text(money(amount), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text(
                        note.ifBlank { "Expense" },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "Paid by " + data.nameOf(effPayer) + " · change in step 1",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                }
                Text(
                    "Shared between (one or many)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                PeoplePicker(
                    vm = vm,
                    data = data,
                    includeMe = true,
                    exclude = emptySet(),
                    selected = sel,
                    first = inTrip,
                    hint = { id -> if (id in inTrip) "In this trip" else "" },
                    onToggle = { id ->
                        error = ""
                        sharedTouched = true
                        sel = if (id in sel) sel - id else sel + id
                    }
                )
                if (sel.isNotEmpty()) {
                    val n = sel.size
                    val base = amount / n
                    val rest = amount - base * n
                    val receiver = if (effPayer in sel) effPayer else sel.first()
                    InfoCard {
                        Text("${money(base)} each × $n ${if (n > 1) "people" else "person"}", fontWeight = FontWeight.Medium)
                        if (rest > 0) {
                            Text(
                                "${money(rest)} left over goes to ${data.nameOf(receiver)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                Button(
                    onClick = {
                        if (sel.isEmpty()) error = "Pick at least one person."
                        else vm.addExpense(tripId, effPayer, amount, note, sel, onBack)
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(54.dp)
                ) { Text("Add expense", fontSize = 16.sp, fontWeight = FontWeight.SemiBold) }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

// =====================================================================
// Payer picker: quick chips plus "Someone else" for anyone in the book
// =====================================================================

@Composable
fun PayerPicker(
    vm: LedgerViewModel,
    data: AppData,
    payer: Long,
    candidates: List<Long>,
    enabled: Boolean = true,
    onPick: (Long) -> Unit
) {
    var showSheet by remember { mutableStateOf(false) }
    val ids = (listOf(ME) + candidates + payer).distinct()
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        ids.forEach { id ->
            FilterChip(
                selected = payer == id,
                onClick = { if (enabled) onPick(id) },
                label = { Text(data.nameOf(id)) }
            )
        }
        if (enabled) {
            AssistChip(
                onClick = { showSheet = true },
                label = { Text("Someone else") },
                leadingIcon = { Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp)) }
            )
        }
    }
    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                Modifier
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Who paid?", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                PeoplePicker(
                    vm = vm,
                    data = data,
                    includeMe = true,
                    exclude = emptySet(),
                    selected = listOf(payer),
                    first = candidates.toSet(),
                    hint = { "" },
                    onToggle = { id ->
                        onPick(id)
                        showSheet = false
                    }
                )
            }
        }
    }
}

// =====================================================================
// People picker (search, multi-select, create new with duplicate guard)
// =====================================================================

@Composable
fun PeoplePicker(
    vm: LedgerViewModel,
    data: AppData,
    includeMe: Boolean,
    exclude: Set<Long>,
    selected: List<Long>,
    first: Set<Long>,
    hint: (Long) -> String,
    onToggle: (Long) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var dup by remember { mutableStateOf<PersonEntity?>(null) }
    val q = query.trim()
    val ql = q.lowercase()

    val items: List<Pair<Long, String>> = buildList<Pair<Long, String>> {
        if (includeMe) add(ME to "You")
        data.persons
            .filter { it.id !in exclude }
            .sortedWith(compareBy<PersonEntity>({ if (it.id in first) 0 else 1 }, { it.name.lowercase() }))
            .forEach { add(it.id to it.name) }
    }.filter { it.second.lowercase().contains(ql) }

    fun createNew() {
        vm.createPerson(q) { id ->
            query = ""
            onToggle(id)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search or type a new name") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )
        items.forEach { (id, name) ->
            PickRow(name, hint(id), id in selected) { onToggle(id) }
        }
        if (ql.isNotEmpty() && data.persons.none { it.name.equals(q, ignoreCase = true) }) {
            RowCard(onClick = {
                val sim = findSimilar(data.persons, q)
                if (sim != null) dup = sim else createNew()
            }) {
                Avatar("+")
                Text("Create “$q”", fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            }
        }
        if (items.isEmpty() && ql.isEmpty()) {
            Text("No people yet. Type a name to add one.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }

    dup?.let { sim ->
        AlertDialog(
            onDismissRequest = { dup = null },
            title = { Text("Did you mean “${sim.name}”?") },
            text = { Text("A person with a similar name is already in your book.") },
            confirmButton = {
                if (sim.id in exclude) {
                    TextButton(onClick = { dup = null }) { Text("OK, already added") }
                } else {
                    TextButton(onClick = {
                        dup = null
                        query = ""
                        if (sim.id !in selected) onToggle(sim.id)
                    }) { Text("Use ${sim.name}") }
                }
            },
            dismissButton = { TextButton(onClick = { dup = null; createNew() }) { Text("Create new") } }
        )
    }
}

@Composable
fun PickRow(name: String, hint: String, selected: Boolean, onClick: () -> Unit) {
    val primary = MaterialTheme.colorScheme.primary
    RowCard(onClick = onClick) {
        Avatar(if (name == "You") "Y" else initial(name))
        Column(Modifier.weight(1f)) {
            Text(name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            if (hint.isNotEmpty()) {
                Text(hint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Box(
            Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(if (selected) primary else Color.Transparent)
                .border(1.5.dp, if (selected) primary else MaterialTheme.colorScheme.outlineVariant, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(16.dp))
            }
        }
    }
}

// =====================================================================
// Expense detail: change amount / note / payer, add or remove people
// =====================================================================

data class StagedShare(val id: Long, val active: Boolean, val removedAt: Long, val isNew: Boolean)

@Composable
fun ExpenseScreen(vm: LedgerViewModel, tripId: Long, expenseId: Long, onBack: () -> Unit) {
    val data by vm.data.collectAsStateWithLifecycle()
    val ef = data.expenses.firstOrNull { it.expense.id == expenseId }
    val trip = data.trips.firstOrNull { it.id == tripId }
    if (ef == null || trip == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }
    ExpenseEditor(vm, data, ef, trip, onBack)
}

@Composable
private fun ExpenseEditor(vm: LedgerViewModel, data: AppData, ef: ExpenseFull, trip: TripEntity, onBack: () -> Unit) {
    val ro = trip.archived
    var amountText by remember { mutableStateOf(plain(ef.expense.amount)) }
    var note by remember { mutableStateOf(ef.expense.note) }
    var payer by remember { mutableStateOf(ef.expense.payerId) }
    val shares: SnapshotStateList<StagedShare> = remember {
        mutableStateListOf<StagedShare>().also { list ->
            ef.shares.forEach { list.add(StagedShare(it.memberId, it.active, it.removedAt, false)) }
        }
    }
    var error by remember { mutableStateOf("") }
    var showPick by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }

    val amount = parsePaise(amountText) ?: 0L
    val active = shares.filter { it.active }.map { it.id }
    val effPayer = payer
    val split = splitShares(amount, effPayer, active)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            HisabTopBar("Expense", onBack) {
                if (!ro) {
                    IconButton(onClick = { confirmDelete = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete expense")
                    }
                }
            }
        }
    ) { pad ->
        Column(
            Modifier
                .padding(pad)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                trip.name + if (ro) " · archived, read only" else "",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            AmountField(amountText, { amountText = it; error = "" }, "Amount", big = true, readOnly = ro)
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("What for (note)") },
                singleLine = true,
                readOnly = ro,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Text("Paid by", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            PayerPicker(vm, data, effPayer, data.tripPeople(trip.id), enabled = !ro) { payer = it }

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Shared between · ${active.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!ro) TextButton(onClick = { showPick = true }) { Text("Add person") }
            }

            shares.forEachIndexed { index, s ->
                if (s.active) {
                    RowCard {
                        Avatar(if (s.id == ME) "Y" else initial(data.nameOf(s.id)))
                        Column(Modifier.weight(1f)) {
                            Text(data.nameOf(s.id), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                "Share " + money(split[s.id] ?: 0L),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (!ro) {
                            IconButton(onClick = {
                                if (active.size <= 1) {
                                    error = "At least one person must share this expense."
                                } else {
                                    error = ""
                                    if (s.isNew) shares.removeAt(index)
                                    else shares[index] = s.copy(active = false, removedAt = System.currentTimeMillis())
                                }
                            }) { Icon(Icons.Default.Close, contentDescription = "Remove from split") }
                        }
                    }
                } else {
                    RowCard(modifier = Modifier.alpha(0.6f)) {
                        Avatar(initial(data.nameOf(s.id)))
                        Column(Modifier.weight(1f)) {
                            Text(
                                data.nameOf(s.id),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                textDecoration = TextDecoration.LineThrough
                            )
                            Text(
                                "Removed ${shortDate(s.removedAt)} · not in this split",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (!ro) {
                            TextButton(onClick = {
                                error = ""
                                shares[index] = s.copy(active = true, removedAt = 0L)
                            }) { Text("Add back") }
                        }
                    }
                }
            }

            if (active.isNotEmpty() && amount > 0) {
                val base = amount / active.size
                val rest = amount - base * active.size
                InfoCard {
                    Text("${money(base)} each × ${active.size} ${if (active.size > 1) "people" else "person"}", fontWeight = FontWeight.Medium)
                    if (rest > 0) {
                        Text(
                            "${money(rest)} left over goes to ${data.nameOf(if (effPayer in active) effPayer else active.first())}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            if (!ro) {
                Button(
                    onClick = {
                        if (amount <= 0) {
                            error = "Enter the amount."
                        } else {
                            vm.saveExpense(
                                ef.expense.copy(amount = amount, note = note.trim(), payerId = effPayer),
                                shares.map { ShareEntity(ef.expense.id, it.id, it.active, if (it.active) 0L else it.removedAt) },
                                onBack
                            )
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(54.dp)
                ) { Text("Save changes", fontSize = 16.sp, fontWeight = FontWeight.SemiBold) }
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    if (showPick) {
        var pickSel by remember { mutableStateOf(listOf<Long>()) }
        ModalBottomSheet(
            onDismissRequest = { showPick = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                Modifier
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Add people", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Text(
                    "Choose one or more people to share this expense.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                PeoplePicker(
                    vm = vm,
                    data = data,
                    includeMe = ME !in active,
                    exclude = active.filter { it != ME }.toSet(),
                    selected = pickSel,
                    first = emptySet(),
                    hint = { id -> if (shares.any { it.id == id && !it.active }) "Removed earlier" else "" },
                    onToggle = { id -> pickSel = if (id in pickSel) pickSel - id else pickSel + id }
                )
                Button(
                    onClick = {
                        pickSel.forEach { id ->
                            val i = shares.indexOfFirst { it.id == id }
                            if (i >= 0) shares[i] = shares[i].copy(active = true, removedAt = 0L)
                            else shares.add(StagedShare(id, true, 0L, true))
                        }
                        showPick = false
                    },
                    enabled = pickSel.isNotEmpty(),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Text(
                        if (pickSel.isEmpty()) "Add" else "Add ${pickSel.size} ${if (pickSel.size > 1) "people" else "person"}"
                    )
                }
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete this expense?") },
            text = { Text("Balances in your People tab will update.") },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; vm.deleteExpense(ef.expense.id, onBack) }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } }
        )
    }
}
