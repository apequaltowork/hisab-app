@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.example.ledger

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/** Add or edit one credit / debit entry with a note. */
@Composable
fun EntryScreen(vm: LedgerViewModel, presetPersonId: Long, entryId: Long, onBack: () -> Unit) {
    val data by vm.data.collectAsStateWithLifecycle()
    val editing = entryId >= 0
    val entry = if (editing) data.entries.firstOrNull { it.id == entryId } else null

    var name by remember {
        mutableStateOf(
            if (entry != null) data.nameOf(entry.personId) else (data.person(presetPersonId)?.name ?: "")
        )
    }
    var amount by remember { mutableStateOf(entry?.let { plain(it.amount) } ?: "") }
    var note by remember { mutableStateOf(entry?.note ?: "") }
    var isCredit by remember { mutableStateOf(entry?.isCredit ?: true) }
    var dup by remember { mutableStateOf<PersonEntity?>(null) }
    var error by remember { mutableStateOf("") }

    val amt = parsePaise(amount)
    val cleanName = name.trim()
    val canSave = cleanName.isNotEmpty() && amt != null && amt > 0
    val existing = data.persons.firstOrNull { it.name.equals(cleanName, ignoreCase = true) }
    val suggestions = if (editing) emptyList() else data.persons.filter {
        cleanName.isNotEmpty() && it.name.contains(cleanName, ignoreCase = true) &&
            !it.name.equals(cleanName, ignoreCase = true)
    }.take(6)
    val after: Long = run {
        var base = existing?.let { data.balance(it.id) } ?: 0L
        if (entry != null) base -= if (entry.isCredit) entry.amount else -entry.amount
        base + if (amt != null) (if (isCredit) amt else -amt) else 0L
    }
    val pal = LocalPal.current

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { HisabTopBar(if (editing) "Edit entry" else "Add entry", onBack) }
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
                onValueChange = { name = it; error = "" },
                label = { Text("Person name") },
                singleLine = true,
                readOnly = editing,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            if (suggestions.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    suggestions.forEach { p -> AssistChip(onClick = { name = p.name }, label = { Text(p.name) }) }
                }
            }
            AmountField(amount, { amount = it; error = "" }, "Amount")
            Text("Type", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TypeCard("Credit  +", "I owe more", isCredit, pal.pay, Modifier.weight(1f)) { isCredit = true }
                TypeCard("Debit  −", "I owe less / they owe me", !isCredit, pal.get, Modifier.weight(1f)) { isCredit = false }
            }
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (what was this for?)") },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            if (canSave) {
                InfoCard {
                    Text("After saving", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        "$cleanName: ${statusText(after)}",
                        fontWeight = FontWeight.SemiBold,
                        color = statusColor(after)
                    )
                }
            }
            if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            Button(
                onClick = {
                    if (!canSave || amt == null) {
                        error = "Enter a name and an amount."
                    } else if (entry != null) {
                        vm.updateEntry(entry.copy(amount = amt, isCredit = isCredit, note = note.trim()))
                        onBack()
                    } else if (existing != null) {
                        vm.addEntry(existing.name, amt, isCredit, note, onBack)
                    } else {
                        val sim = findSimilar(data.persons, cleanName)
                        if (sim != null) dup = sim else vm.addEntry(cleanName, amt, isCredit, note, onBack)
                    }
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(54.dp)
            ) { Text(if (editing) "Update" else "Save", fontSize = 16.sp, fontWeight = FontWeight.SemiBold) }
            Spacer(Modifier.height(16.dp))
        }
    }

    dup?.let { sim ->
        AlertDialog(
            onDismissRequest = { dup = null },
            title = { Text("Did you mean “${sim.name}”?") },
            text = { Text("A person with a similar name is already in your book.") },
            confirmButton = {
                TextButton(onClick = {
                    dup = null
                    vm.addEntry(sim.name, amt ?: 0L, isCredit, note, onBack)
                }) { Text("Use ${sim.name}") }
            },
            dismissButton = {
                TextButton(onClick = {
                    dup = null
                    vm.addEntry(cleanName, amt ?: 0L, isCredit, note, onBack)
                }) { Text("Create new") }
            }
        )
    }
}
