package com.example.ledger

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.DateFormat
import java.util.Date

// =====================================================================
// Shared components
// =====================================================================

@Composable
fun Avatar(name: String, size: Dp = 44.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name.trim().take(1).uppercase(),
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.4f).sp
        )
    }
}

@Composable
private fun SummaryHeader(toPay: Double, toGet: Double) {
    val net = toPay - toGet
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(
                text = when {
                    net > EPS -> "Overall, you owe"
                    net < -EPS -> "Overall, you are owed"
                    else -> "All settled"
                },
                color = onPrimary.copy(alpha = 0.8f),
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = money(net),
                color = onPrimary,
                fontSize = 38.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile("I need to pay", money(toPay), Modifier.weight(1f))
                StatTile("I will get", money(toGet), Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier) {
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(onPrimary.copy(alpha = 0.14f))
            .padding(12.dp)
    ) {
        Text(label, color = onPrimary.copy(alpha = 0.85f), style = MaterialTheme.typography.labelMedium)
        Text(value, color = onPrimary, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
    }
}

// =====================================================================
// Dashboard
// =====================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(vm: LedgerViewModel, onAdd: () -> Unit, onPerson: (Long) -> Unit) {
    val all by vm.balances.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    val list = remember(all, query) { all.filter { it.name.contains(query.trim(), ignoreCase = true) } }
    val toPay = all.filter { it.balance > EPS }.sumOf { it.balance }
    val toGet = all.filter { it.balance < -EPS }.sumOf { -it.balance }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAdd,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Add entry") }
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
                Column(Modifier.padding(bottom = 4.dp)) {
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
            }
            item { SummaryHeader(toPay, toGet) }
            if (all.isNotEmpty()) {
                item {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Search people") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            if (list.isEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth().padding(vertical = 48.dp), contentAlignment = Alignment.Center) {
                        Text(
                            if (all.isEmpty()) "No entries yet.\nTap “Add entry” to start." else "No match found.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
            items(list, key = { it.id }) { p -> PersonRow(p) { onPerson(p.id) } }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PersonRow(p: PersonBalance, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Avatar(p.name)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    p.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    statusText(p.balance),
                    style = MaterialTheme.typography.bodySmall,
                    color = statusColor(p.balance)
                )
            }
            Text(
                money(p.balance),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = statusColor(p.balance)
            )
        }
    }
}

// =====================================================================
// Add entry
// =====================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddScreen(vm: LedgerViewModel, presetPersonId: Long, onBack: () -> Unit) {
    val persons by vm.persons.collectAsStateWithLifecycle()
    val balances by vm.balances.collectAsStateWithLifecycle()

    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var isCredit by remember { mutableStateOf(true) }
    var waitingForPreset by remember { mutableStateOf(presetPersonId >= 0) }

    LaunchedEffect(persons) {
        if (waitingForPreset) {
            persons.firstOrNull { it.id == presetPersonId }?.let {
                name = it.name
                waitingForPreset = false
            }
        }
    }

    val cleanName = name.trim()
    val amt = amount.toDoubleOrNull()
    val canSave = cleanName.isNotEmpty() && amt != null && amt > 0
    val suggestions = persons.filter {
        cleanName.isNotEmpty() &&
            it.name.contains(cleanName, ignoreCase = true) &&
            !it.name.equals(cleanName, ignoreCase = true)
    }.take(6)
    val current = balances.firstOrNull { it.name.equals(cleanName, ignoreCase = true) }?.balance ?: 0.0
    val after = current + if (amt != null) (if (isCredit) amt else -amt) else 0.0

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Add entry", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { pad ->
        Column(
            Modifier
                .padding(pad)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Person name") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            if (suggestions.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(suggestions, key = { it.id }) { p ->
                        AssistChip(onClick = { name = p.name }, label = { Text(p.name) })
                    }
                }
            }

            OutlinedTextField(
                value = amount,
                onValueChange = { v -> if (v.matches(Regex("""\d*\.?\d{0,2}"""))) amount = v },
                label = { Text("Amount") },
                prefix = { Text("₹ ") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TypeCard(
                    title = "Credit  +",
                    caption = "I owe more",
                    selected = isCredit,
                    tint = Pal.pay,
                    modifier = Modifier.weight(1f)
                ) { isCredit = true }
                TypeCard(
                    title = "Debit  −",
                    caption = "I owe less / they owe me",
                    selected = !isCredit,
                    tint = Pal.get,
                    modifier = Modifier.weight(1f)
                ) { isCredit = false }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (optional)") },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            if (canSave) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(Modifier.padding(14.dp).fillMaxWidth()) {
                        Text(
                            "After saving",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "$cleanName: ${statusText(after)}",
                            fontWeight = FontWeight.SemiBold,
                            color = statusColor(after)
                        )
                    }
                }
            }

            Button(
                onClick = { vm.save(cleanName, amt ?: 0.0, isCredit, note, onDone = onBack) },
                enabled = canSave,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(54.dp)
            ) { Text("Save", fontSize = 16.sp, fontWeight = FontWeight.SemiBold) }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TypeCard(
    title: String,
    caption: String,
    selected: Boolean,
    tint: Color,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) tint.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            if (selected) 2.dp else 1.dp,
            if (selected) tint else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (selected) tint else MaterialTheme.colorScheme.onSurface
            )
            Text(
                caption,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// =====================================================================
// Person detail
// =====================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonScreen(vm: LedgerViewModel, personId: Long, onBack: () -> Unit, onAdd: (Long) -> Unit) {
    val all by vm.balances.collectAsStateWithLifecycle()
    val me = all.firstOrNull { it.id == personId }
    val txns by remember(personId) { vm.txns(personId) }.collectAsStateWithLifecycle(emptyList())
    var confirmDelete by remember { mutableStateOf(false) }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete ${me?.name ?: "person"}?") },
            text = { Text("This removes the person and all their entries.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    vm.deletePerson(personId, onBack)
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(me?.name ?: "", fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { confirmDelete = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete person")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { onAdd(personId) },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Add entry") }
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
            if (me != null) {
                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            Modifier.fillMaxWidth().padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Avatar(me.name, 60.dp)
                            Spacer(Modifier.height(10.dp))
                            Text(
                                statusText(me.balance),
                                color = statusColor(me.balance),
                                style = MaterialTheme.typography.titleMedium
                            )
                            if (kotlin.math.abs(me.balance) > EPS) {
                                Text(
                                    money(me.balance),
                                    color = statusColor(me.balance),
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(8.dp))
                                FilledTonalButton(onClick = { vm.settle(me.id, me.balance) }) {
                                    Text("Mark as settled")
                                }
                            }
                        }
                    }
                }
            }
            item {
                Text(
                    "History",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp, start = 4.dp)
                )
            }
            if (txns.isEmpty()) {
                item {
                    Text(
                        "No entries.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(4.dp)
                    )
                }
            }
            items(txns, key = { it.id }) { t -> TxnRow(t) { vm.delete(t) } }
        }
    }
}

@Composable
private fun TxnRow(t: Txn, onDelete: () -> Unit) {
    val tint = if (t.isCredit) Pal.pay else Pal.get
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(start = 14.dp, top = 8.dp, bottom = 8.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(36.dp).clip(CircleShape).background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Text(if (t.isCredit) "+" else "−", color = tint, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    (if (t.isCredit) "Credit " else "Debit ") + money(t.amount),
                    fontWeight = FontWeight.SemiBold,
                    color = tint
                )
                Text(
                    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(t.createdAt)) +
                        if (t.note.isNotBlank()) " · ${t.note}" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete entry", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
