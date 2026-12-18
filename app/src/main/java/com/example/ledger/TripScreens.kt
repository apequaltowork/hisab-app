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
    val s = LocalStr.current
    var name by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { HisabTopBar(s.newTrip, onBack) }
    ) { pad ->
        Column(Modifier.padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; error = false },
                label = { Text(s.tripName) },
                placeholder = { Text(s.tripPlaceholder) },
                singleLine = true,
                isError = error,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                s.addPeopleLater,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (error) Text(s.giveTripName, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            Button(
                onClick = { if (name.isBlank()) error = true else vm.createTrip(name, onCreated) },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(54.dp)
            ) { Text(s.createTrip, fontSize = 16.sp, fontWeight = FontWeight.SemiBold) }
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
    val s = LocalStr.current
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
        scope.launch { snackbar.showSnackbar(s.tripArchivedMsg) }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            HisabTopBar(trip.name, onBack) {
                IconButton(onClick = {
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, data.summaryText(tripId, settings.name, s))
                    }
                    ctx.startActivity(Intent.createChooser(send, s.shareSummary))
                }) { Icon(Icons.Default.Share, contentDescription = s.shareSummary) }
                if (ro) {
                    TextButton(onClick = {
                        vm.setArchived(tripId, false)
                        scope.launch { snackbar.showSnackbar(s.tripActiveAgain) }
                    }) { Text(s.unarchive) }
                } else {
                    TextButton(onClick = {
                        if (exps.isEmpty() || settled) archiveNow() else confirmArchive = true
                    }) { Text(s.archive) }
                }
                IconButton(onClick = { confirmDelete = true }) {
                    Icon(Icons.Default.Delete, contentDescription = s.deleteTrip)
                }
            }
        },
        floatingActionButton = {
            if (!ro) {
                ExtendedFloatingActionButton(
                    onClick = onAddExpense,
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text(s.addExpense) }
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
                        Text(s.archivedReadOnly, fontWeight = FontWeight.Medium)
                        Text(
                            s.balancesStillCount,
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
                        Text(s.totalSpent, color = on.copy(alpha = 0.85f), style = MaterialTheme.typography.bodyMedium)
                        Text(rs(animatedPaise(total, "trip-total-$tripId")), color = on, fontSize = 36.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            StatTile(s.expenses, exps.size.toString(), Modifier.weight(1f))
                            StatTile(
                                if (settled) s.status else if (b > 0) s.youPay else s.youGet,
                                if (settled) s.settled else rs(animatedPaise(b, "trip-bal-$tripId")),
                                Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
            item { SectionLabel(s.expensesTapOpen) }
            if (exps.isEmpty()) item { EmptyText(s.noExpenses) }
            items(exps, key = { it.expense.id }) { ef ->
                val removed = ef.shares.count { !it.active }
                RowCard(modifier = itemMotion(), onClick = { onExpense(ef.expense.id) }) {
                    Avatar("₹", size = 38.dp)
                    Column(Modifier.weight(1f)) {
                        Text(
                            ef.expense.note.ifBlank { s.expense },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            s.sharedByPaidBy(ef.activeIds.size, data.name(ef.expense.payerId)) +
                                if (removed > 0) s.removedCount(removed) else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(rs(ef.expense.amount), fontWeight = FontWeight.Bold)
                }
            }
            if (people.isNotEmpty()) {
                item { SectionLabel(s.peopleInTrip) }
                items(people, key = { "p$it" }) { id ->
                    val pv = data.pair(tripId, id)
                    RowCard(modifier = itemMotion(), onClick = { onPerson(id) }) {
                        Avatar(initial(data.name(id)))
                        Column(Modifier.weight(1f)) {
                            Text(data.name(id), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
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
            title = { Text(s.archiveTitle(trip.name)) },
            text = {
                Text(s.archiveBody(n))
            },
            confirmButton = { TextButton(onClick = { confirmArchive = false; archiveNow() }) { Text(s.archive) } },
            dismissButton = { TextButton(onClick = { confirmArchive = false }) { Text(s.cancel) } }
        )
    }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(s.deleteTripTitle(trip.name)) },
            text = { Text(s.deleteTripBody) },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; vm.deleteTrip(tripId, onBack) }) { Text(s.delete) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(s.cancel) } }
        )
    }
}

// =====================================================================
// Add expense: step 1 = amount + note, step 2 = who shares it
// =====================================================================

@Composable
fun NewExpenseScreen(vm: LedgerViewModel, tripId: Long, onBack: () -> Unit) {
    val data by vm.data.collectAsStateWithLifecycle()
    val s = LocalStr.current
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
            HisabTopBar(if (step == 1) s.addExpense else s.whoShares, onBack = { if (step == 2) step = 1 else onBack() })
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
                (trip?.name ?: "") + " · " + s.stepOf(step),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (step == 1) {
                AmountField(amountText, { amountText = it; error = "" }, s.amount, big = true)
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(s.whatFor) },
                    placeholder = { Text(s.whatForPlaceholder) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(s.whoPaid, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                PayerPicker(vm, data, payer, tripPeople) { payer = it }
                if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                Button(
                    onClick = {
                        if (amount > 0) {
                            error = ""
                            // First time on step 2: the person who paid usually shares too.
                            if (!sharedTouched && payer != ME && payer !in sel) sel = sel + payer
                            step = 2
                        } else error = s.enterAmountFirst
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(54.dp)
                ) { Text(s.nextWhoShares, fontSize = 16.sp, fontWeight = FontWeight.SemiBold) }
            } else {
                InfoCard {
                    Text(money(amount), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text(
                        note.ifBlank { s.expense },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        s.paidByChange(data.name(effPayer)),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                }
                Text(
                    s.sharedBetweenMany,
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
                    hint = { id -> if (id in inTrip) s.inThisTrip else "" },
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
                        Text(s.eachTimes(money(base), n), fontWeight = FontWeight.Medium)
                        if (rest > 0) {
                            Text(
                                s.leftoverTo(money(rest), data.name(receiver)),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                Button(
                    onClick = {
                        if (sel.isEmpty()) error = s.pickOne
                        else vm.addExpense(tripId, effPayer, amount, note, sel, onBack)
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(54.dp)
                ) { Text(s.addExpense, fontSize = 16.sp, fontWeight = FontWeight.SemiBold) }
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
    val s = LocalStr.current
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
                label = { Text(data.name(id)) }
            )
        }
        if (enabled) {
            AssistChip(
                onClick = { showSheet = true },
                label = { Text(s.someoneElse) },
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
                Text(s.whoPaid, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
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
    val s = LocalStr.current
    var query by remember { mutableStateOf("") }
    var dup by remember { mutableStateOf<PersonEntity?>(null) }
    val q = query.trim()
    val ql = q.lowercase()

    val items: List<Pair<Long, String>> = buildList<Pair<Long, String>> {
        if (includeMe) add(ME to s.you)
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
            placeholder = { Text(s.searchOrType) },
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
                Text(s.createName(q), fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            }
        }
        if (items.isEmpty() && ql.isEmpty()) {
            Text(s.noPeopleYet, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }

    dup?.let { sim ->
        AlertDialog(
            onDismissRequest = { dup = null },
            title = { Text(s.didYouMean(sim.name)) },
            text = { Text(s.similarExists) },
            confirmButton = {
                if (sim.id in exclude) {
                    TextButton(onClick = { dup = null }) { Text(s.okAlreadyAdded) }
                } else {
                    TextButton(onClick = {
                        dup = null
                        query = ""
                        if (sim.id !in selected) onToggle(sim.id)
                    }) { Text(s.useName(sim.name)) }
                }
            },
            dismissButton = { TextButton(onClick = { dup = null; createNew() }) { Text(s.createNew) } }
        )
    }
}

@Composable
fun PickRow(name: String, hint: String, selected: Boolean, onClick: () -> Unit) {
    val primary = MaterialTheme.colorScheme.primary
    RowCard(onClick = onClick) {
        Avatar(initial(name))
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
    val s = LocalStr.current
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
            HisabTopBar(s.expense, onBack) {
                if (!ro) {
                    IconButton(onClick = { confirmDelete = true }) {
                        Icon(Icons.Default.Delete, contentDescription = s.deleteExpense)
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
                trip.name + if (ro) " · " + s.archivedReadOnlyShort else "",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            AmountField(amountText, { amountText = it; error = "" }, s.amount, big = true, readOnly = ro)
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(s.whatFor) },
                singleLine = true,
                readOnly = ro,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Text(s.paidBy, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            PayerPicker(vm, data, effPayer, data.tripPeople(trip.id), enabled = !ro) { payer = it }

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    s.sharedBetweenN(active.size),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!ro) TextButton(onClick = { showPick = true }) { Text(s.addPerson) }
            }

            shares.forEachIndexed { index, sh ->
                if (sh.active) {
                    RowCard {
                        Avatar(initial(data.name(sh.id)))
                        Column(Modifier.weight(1f)) {
                            Text(data.name(sh.id), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                s.shareOf(money(split[sh.id] ?: 0L)),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (!ro) {
                            IconButton(onClick = {
                                if (active.size <= 1) {
                                    error = s.atLeastOneShare
                                } else {
                                    error = ""
                                    if (sh.isNew) shares.removeAt(index)
                                    else shares[index] = sh.copy(active = false, removedAt = System.currentTimeMillis())
                                }
                            }) { Icon(Icons.Default.Close, contentDescription = s.removeFromSplit) }
                        }
                    }
                } else {
                    RowCard(modifier = Modifier.alpha(0.6f)) {
                        Avatar(initial(data.name(sh.id)))
                        Column(Modifier.weight(1f)) {
                            Text(
                                data.name(sh.id),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                textDecoration = TextDecoration.LineThrough
                            )
                            Text(
                                s.removedOn(dateText(sh.removedAt)),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (!ro) {
                            TextButton(onClick = {
                                error = ""
                                shares[index] = sh.copy(active = true, removedAt = 0L)
                            }) { Text(s.addBack) }
                        }
                    }
                }
            }

            if (active.isNotEmpty() && amount > 0) {
                val base = amount / active.size
                val rest = amount - base * active.size
                InfoCard {
                    Text(s.eachTimes(money(base), active.size), fontWeight = FontWeight.Medium)
                    if (rest > 0) {
                        Text(
                            s.leftoverTo(money(rest), data.name(if (effPayer in active) effPayer else active.first())),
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
                            error = s.enterAmount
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
                ) { Text(s.saveChanges, fontSize = 16.sp, fontWeight = FontWeight.SemiBold) }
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
                Text(s.addPeople, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Text(
                    s.choosePeople,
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
                    hint = { id -> if (shares.any { it.id == id && !it.active }) s.removedEarlier else "" },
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
                        s.addCount(pickSel.size)
                    )
                }
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(s.deleteExpenseTitle) },
            text = { Text(s.deleteExpenseBody) },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; vm.deleteExpense(ef.expense.id, onBack) }) { Text(s.delete) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(s.cancel) } }
        )
    }
}
