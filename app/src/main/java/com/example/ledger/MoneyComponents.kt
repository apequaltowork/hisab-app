@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.example.ledger

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val DAY_MS = 86_400_000L

/** Like [rs], but shows whether the amount is above or below zero. */
@Composable
fun signedRs(paise: Long): String =
    if (LocalHide.current) rs(paise) else (if (paise < 0) "−" else if (paise > 0) "+" else "") + money(paise)

@Composable
fun dayLabel(day: Long): String = dayText(day, LocalStr.current.tag)

@Composable
fun PageTitle(text: String) {
    Text(text, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
}

/** The big coloured card on top of each section. */
@Composable
fun MoneyHero(label: String, value: String, tiles: List<Pair<String, String>> = emptyList(), progress: Float? = null) {
    val on = MaterialTheme.colorScheme.onPrimary
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(label, color = on.copy(alpha = 0.85f), style = MaterialTheme.typography.bodyMedium)
            Text(value, color = on, fontSize = 34.sp, fontWeight = FontWeight.Bold)
            if (progress != null) {
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth(),
                    color = on,
                    trackColor = on.copy(alpha = 0.25f)
                )
            }
            if (tiles.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    tiles.forEach { (l, v) -> StatTile(l, v, Modifier.weight(1f)) }
                }
            }
        }
    }
}

/** "‹ December 2026 ›" */
@Composable
fun StepHeader(text: String, onPrevious: () -> Unit, onNext: () -> Unit) {
    val s = LocalStr.current
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onPrevious) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = s.previous)
        }
        Text(
            text,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        IconButton(onClick = onNext) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = s.next)
        }
    }
}

/** A row with a date, a note and an amount. */
@Composable
fun MoneyRow(title: String, day: Long, amount: Long, modifier: Modifier = Modifier, onClick: () -> Unit) {
    RowCard(modifier = modifier, onClick = onClick) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(
                dayLabel(day),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(rs(amount), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun DateButton(label: String, day: Long, onPick: (Long) -> Unit) {
    val s = LocalStr.current
    var open by remember { mutableStateOf(false) }
    FilledTonalButton(onClick = { open = true }, modifier = Modifier.fillMaxWidth()) {
        Icon(Icons.Default.DateRange, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("$label: ${dayLabel(day)}")
    }
    if (open) {
        // The picker works in UTC days, exactly like our day numbers.
        val state = rememberDatePickerState(initialSelectedDateMillis = day * DAY_MS)
        DatePickerDialog(
            onDismissRequest = { open = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { onPick(Math.floorDiv(it, DAY_MS)) }
                    open = false
                }) { Text(s.ok) }
            },
            dismissButton = { TextButton(onClick = { open = false }) { Text(s.cancel) } }
        ) { DatePicker(state = state) }
    }
}

/** Adds or edits one dated amount with a note. Used by My pocket and My savings. */
@Composable
fun MoneyItemDialog(
    title: String,
    amount: Long?,
    note: String,
    day: Long,
    suggestions: List<String> = emptyList(),
    onDismiss: () -> Unit,
    onDelete: (() -> Unit)? = null,
    onSave: (amount: Long, note: String, day: Long) -> Unit
) {
    val s = LocalStr.current
    var amountText by remember { mutableStateOf(amount?.let { plain(it) } ?: "") }
    var noteText by remember { mutableStateOf(note) }
    var onDay by remember { mutableStateOf(day) }
    val value = parsePaise(amountText) ?: 0L
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AmountField(amountText, { amountText = it }, s.amount)
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text(s.noteWhat) },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                if (suggestions.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        suggestions.forEach { n -> AssistChip(onClick = { noteText = n }, label = { Text(n) }) }
                    }
                }
                DateButton(s.date, onDay) { onDay = it }
                if (onDelete != null) {
                    TextButton(onClick = onDelete) { Text(s.delete, color = MaterialTheme.colorScheme.error) }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(value, noteText.trim(), onDay) }, enabled = value > 0) { Text(s.save) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel) } }
    )
}

@Composable
fun ConfirmDialog(title: String, body: String, confirm: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(body) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(confirm) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(LocalStr.current.cancel) } }
    )
}
