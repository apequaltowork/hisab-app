@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.ledger

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
private fun dateTimeText(time: Long): String =
    SimpleDateFormat("d MMM yyyy, h:mm a", Locale.forLanguageTag(LocalStr.current.tag)).format(Date(time))

@Composable
fun InvestScreen(vm: MoneyViewModel, onAdd: () -> Unit, onPlan: (Long) -> Unit) {
    val data by vm.data.collectAsStateWithLifecycle()
    val s = LocalStr.current
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAdd,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text(s.addPlan) }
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
            item { PageTitle(s.investTitle) }
            item { MoneyHero(s.totalInvested, rs(animatedPaise(data.plans.sumOf { data.invested(it) }, "invest-total"))) }
            if (data.plans.isEmpty()) item { EmptyText(s.noPlans) }
            items(data.plans.sortedByDescending { it.createdAt }, key = { it.id }) { p ->
                val type = PlanType.of(p.type)
                val done = data.ticksOf(p.id).size
                RowCard(modifier = itemMotion(), onClick = { onPlan(p.id) }) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(p.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        LinearProgressIndicator(
                            progress = { done.toFloat() / type.steps },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            "$done / ${type.steps}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        rs(data.invested(p)),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = LocalPal.current.get
                    )
                }
            }
        }
    }
}

/** The fixed list of plans to start from. The same plan can be started any number of times. */
@Composable
fun AddPlanScreen(vm: MoneyViewModel, onBack: () -> Unit, onCreated: (Long) -> Unit) {
    val data by vm.data.collectAsStateWithLifecycle()
    val s = LocalStr.current
    var chosen by remember { mutableStateOf<PlanType?>(null) }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { HisabTopBar(s.choosePlan, onBack) }
    ) { pad ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(PlanType.entries, key = { it.id }) { type ->
                RowCard(onClick = { chosen = type }) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(s.planName(type), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(
                            s.planDesc(type),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text("${s.target}: ${money(type.target)}", fontWeight = FontWeight.Medium)
                    }
                    Icon(Icons.Default.Add, contentDescription = s.startPlan)
                }
            }
        }
    }

    chosen?.let { type ->
        val same = data.plans.count { it.type == type.id }
        var name by remember(type) { mutableStateOf(s.planName(type) + if (same > 0) " ${same + 1}" else "") }
        var started by remember(type) { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { chosen = null },
            title = { Text(s.startPlan) },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(s.planNameLabel) },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    // A quick double tap must not start the plan twice.
                    enabled = name.isNotBlank() && !started,
                    onClick = { started = true; vm.addPlan(type, name, onCreated) }
                ) { Text(s.startPlan) }
            },
            dismissButton = { TextButton(onClick = { chosen = null }) { Text(s.cancel) } }
        )
    }
}

/** Tap an amount and confirm: it turns green with date and time and moves to the Invested tab. */
@Composable
fun PlanScreen(vm: MoneyViewModel, planId: Long, onBack: () -> Unit) {
    val data by vm.data.collectAsStateWithLifecycle()
    val s = LocalStr.current
    val green = LocalPal.current.get
    var tab by rememberSaveable { mutableStateOf(0) }
    var askInvest by remember { mutableStateOf<Int?>(null) }
    var askUndo by remember { mutableStateOf<InvestTickEntity?>(null) }
    var askDelete by remember { mutableStateOf(false) }

    val plan = data.plans.firstOrNull { it.id == planId }
    val type = PlanType.of(plan?.type ?: PlanType.DAILY_365.id)
    val done = remember(data, planId) { data.ticksOf(planId).sortedByDescending { it.doneAt } }
    val open = remember(done, type) {
        val steps = done.map { it.step }.toSet()
        (1..type.steps).filter { it !in steps }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            HisabTopBar(plan?.name.orEmpty(), onBack) {
                if (plan != null) {
                    IconButton(onClick = { askDelete = true }) { Icon(Icons.Default.Delete, contentDescription = s.delete) }
                }
            }
        }
    ) { pad ->
        if (plan == null) return@Scaffold
        val total = data.invested(plan)
        LazyVerticalGrid(
            columns = GridCells.Adaptive(if (tab == 0) 72.dp else 104.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp, end = 16.dp,
                top = pad.calculateTopPadding() + 8.dp,
                bottom = pad.calculateBottomPadding() + 24.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                MoneyHero(
                    label = s.totalInvested,
                    value = rs(animatedPaise(total, "plan-$planId")),
                    tiles = listOf(s.target to rs(type.target), s.remaining to rs(type.target - total)),
                    progress = total.toFloat() / type.target
                )
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                SegTabs(listOf("${s.toInvest} (${open.size})", "${s.invested} (${done.size})"), tab) { tab = it }
            }
            if (tab == 0) {
                if (open.isEmpty()) item(span = { GridItemSpan(maxLineSpan) }) { EmptyText(s.planDone) }
                // These amounts are the plan itself, so "Hide amounts" does not blank them out.
                items(open, key = { "o$it" }) { step ->
                    OutlinedCard(onClick = { askInvest = step }, shape = RoundedCornerShape(14.dp)) {
                        Text(
                            money(type.amount(step)),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            } else {
                if (done.isEmpty()) item(span = { GridItemSpan(maxLineSpan) }) { EmptyText(s.noneInvested) }
                items(done, key = { "i${it.step}" }) { t ->
                    Card(
                        onClick = { askUndo = t },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = green.copy(alpha = 0.14f).compositeOver(MaterialTheme.colorScheme.surface)),
                        border = BorderStroke(1.dp, green)
                    ) {
                        Column(
                            Modifier.fillMaxWidth().padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("✓ " + money(type.amount(t.step)), color = green, fontWeight = FontWeight.Bold)
                            Text(
                                dateTimeText(t.doneAt),
                                style = MaterialTheme.typography.labelSmall,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }

    askInvest?.let { step ->
        ConfirmDialog(
            s.investAsk(money(type.amount(step))),
            s.investBody(dateTimeText(System.currentTimeMillis())),
            s.ok, { askInvest = null }
        ) { askInvest = null; vm.invest(planId, step) }
    }
    askUndo?.let { t ->
        ConfirmDialog(
            s.uninvestAsk(money(type.amount(t.step))),
            s.uninvestBody(dateTimeText(t.doneAt)),
            s.ok, { askUndo = null }
        ) { askUndo = null; vm.undoInvest(t) }
    }
    if (plan != null && askDelete) {
        ConfirmDialog(s.deleteTripTitle(plan.name), s.deletePlanBody, s.delete, { askDelete = false }) {
            askDelete = false
            onBack()
            vm.deletePlan(plan)
        }
    }
}
