@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.ledger

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import java.time.YearMonth

/** A monthly amount to spend, the expenses taken from it, and a report for the year. */
@Composable
fun PocketScreen(vm: MoneyViewModel) {
    val data by vm.data.collectAsStateWithLifecycle()
    val s = LocalStr.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    var tab by rememberSaveable { mutableStateOf(0) }
    var month by rememberSaveable { mutableStateOf(monthOf(today())) }
    var year by rememberSaveable { mutableStateOf(monthOf(today()) / 100) }
    var adding by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<PocketExpenseEntity?>(null) }
    var settingPocket by remember { mutableStateOf(false) }

    val sum = remember(data, month) { data.month(month) }
    val list = remember(data, month) { data.expensesIn(month) }
    val hasPocket = data.months.any { it.month == month }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            if (tab == 0) {
                ExtendedFloatingActionButton(
                    onClick = { adding = true },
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
                top = pad.calculateTopPadding() + 12.dp,
                bottom = pad.calculateBottomPadding() + 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item { PageTitle(s.pocketTitle) }
            item { SegTabs(listOf(s.month, s.report), tab) { tab = it } }

            if (tab == 0) {
                item {
                    StepHeader(monthText(month, s.tag), { month = addMonths(month, -1) }, { month = addMonths(month, 1) })
                }
                item { PocketHero(sum, "pocket-$month") }
                item {
                    FilledTonalButton(onClick = { settingPocket = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (hasPocket) s.editPocket else s.setPocket)
                    }
                }
                item { TopSpendsCard(list) }
                item { SectionLabel(s.expensesTapEdit) }
                if (list.isEmpty()) item { EmptyText(s.noPocketExpenses) }
                items(list, key = { it.id }) { e ->
                    MoneyRow(e.note.ifBlank { s.noNote }, e.day, e.amount, itemMotion()) { editing = e }
                }
            } else {
                item { StepHeader(year.toString(), { year-- }, { year++ }) }
                item { PocketHero(data.year(year), "pocket-year-$year") }
                item { TopSpendsCard(data.expensesInYear(year)) }
                item { SectionLabel(s.byMonth) }
                val months = data.activeMonths().filter { it / 100 == year }
                if (months.isEmpty()) item { EmptyText(s.noReport) }
                items(months, key = { "m$it" }) { m ->
                    val r = data.month(m)
                    RowCard(onClick = { month = m; tab = 0 }) {
                        Column(Modifier.weight(1f)) {
                            Text(monthText(m, s.tag), fontWeight = FontWeight.SemiBold)
                            Text(
                                "${s.pocket} ${rs(r.pocket)} · ${s.spent} ${rs(r.spent)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            signedRs(r.left),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (r.left < 0) LocalPal.current.pay else LocalPal.current.get
                        )
                    }
                }
            }
        }
    }

    val edited = editing
    if (adding || edited != null) {
        // In an older or later month, start on that month's last or first day.
        val now = today()
        val ym = YearMonth.of(month / 100, month % 100)
        val startDay = when {
            month == monthOf(now) -> now
            month < monthOf(now) -> ym.atEndOfMonth().toEpochDay()
            else -> ym.atDay(1).toEpochDay()
        }
        val close = { adding = false; editing = null }
        MoneyItemDialog(
            title = if (edited != null) s.editExpense else s.addExpense,
            amount = edited?.amount,
            note = edited?.note.orEmpty(),
            day = edited?.day ?: startDay,
            suggestions = topSpends(data.expenses).map { it.name }.filter { it.isNotBlank() },
            onDismiss = close,
            onDelete = edited?.let { e ->
                {
                    close()
                    vm.deleteExpense(e)
                    scope.launch {
                        val r = snackbar.showSnackbar(s.itemDeleted, s.undo, duration = SnackbarDuration.Short)
                        if (r == SnackbarResult.ActionPerformed) vm.restoreExpense(e)
                    }
                }
            }
        ) { amount, note, day ->
            vm.saveExpense(PocketExpenseEntity(edited?.id ?: 0L, day, amount, note))
            month = monthOf(day)
            close()
        }
    }

    if (settingPocket) {
        // For a new month, offer the last amount that was decided.
        val old = data.months.firstOrNull { it.month == month }
            ?: data.months.filter { it.month < month }.maxByOrNull { it.month }
        var text by remember { mutableStateOf(old?.let { plain(it.amount) } ?: "") }
        val value = parsePaise(text)
        AlertDialog(
            onDismissRequest = { settingPocket = false },
            title = { Text(monthText(month, s.tag)) },
            text = { AmountField(text, { text = it }, s.pocketAmount) },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (value != null) vm.setPocket(month, value)
                        settingPocket = false
                    },
                    enabled = value != null
                ) { Text(s.save) }
            },
            dismissButton = { TextButton(onClick = { settingPocket = false }) { Text(s.cancel) } }
        )
    }
}

@Composable
private fun PocketHero(sum: PocketSum, key: String) {
    val s = LocalStr.current
    MoneyHero(
        label = if (sum.left < 0) s.overspent else s.leftToSpend,
        value = signedRs(animatedPaise(sum.left, key)),
        tiles = listOf(s.pocket to rs(sum.pocket), s.spent to rs(sum.spent)),
        progress = if (sum.pocket > 0) sum.spent.toFloat() / sum.pocket else null
    )
}

/** Where the money goes: expenses with the same note counted together. */
@Composable
private fun TopSpendsCard(list: List<PocketExpenseEntity>) {
    val s = LocalStr.current
    val top = remember(list) { topSpends(list) }
    if (top.isEmpty()) return
    InfoCard {
        val first = top.first()
        Text(s.spendMost(first.name.ifBlank { s.noNote }, first.percent), fontWeight = FontWeight.SemiBold)
        top.forEach { t ->
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(t.name.ifBlank { s.noNote }, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                Text("${rs(t.total)} · ${t.percent}%", style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(4.dp))
            LinearProgressIndicator(progress = { t.percent / 100f }, modifier = Modifier.fillMaxWidth())
        }
    }
}
