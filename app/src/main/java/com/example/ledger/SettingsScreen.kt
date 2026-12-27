@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.ledger

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SettingsScreen(vm: LedgerViewModel, onBack: () -> Unit) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val s = LocalStr.current
    val systemDark = isSystemInDarkTheme()
    val dark = resolveDark(settings.mode)
    val snackbar = remember { SnackbarHostState() }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { HisabTopBar(s.settings, onBack) },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { pad ->
        Column(
            Modifier
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SectionLabel(s.language)
            SettingsCard {
                SegTabs(LanguageNames, settings.lang) { vm.setLang(it) }
            }

            SectionLabel(s.backup)
            BackupCard(vm, settings, snackbar)

            SectionLabel(s.appearance)
            SettingsCard {
                Text(s.mode, fontWeight = FontWeight.Medium)
                SegTabs(s.modes, settings.mode) { vm.setMode(it) }
                Text(
                    if (settings.mode == 0) s.followsPhone(systemDark) else s.always(settings.mode == 2),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Text(s.colorTheme, fontWeight = FontWeight.Medium)
                Palettes.withIndex().toList().chunked(2).forEach { rowItems ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        rowItems.forEach { (index, palette) ->
                            ThemeCard(palette, dark, index == settings.theme, Modifier.weight(1f)) { vm.setTheme(index) }
                        }
                        if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }

            SectionLabel(s.privacy)
            SettingsCard {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(s.hideAmounts, fontWeight = FontWeight.Medium)
                        Text(
                            s.hideAmountsDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = settings.hide, onCheckedChange = { vm.setHide(it) })
                }
            }

            SectionLabel(s.sharing)
            SettingsCard {
                OutlinedTextField(
                    value = settings.name,
                    onValueChange = { vm.setName(it) },
                    label = { Text(s.yourName) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Text(
                s.appName + " 1.2",
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 24.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

/** Save, restore and export through Android's own file picker, so no permissions are needed. */
@Composable
private fun BackupCard(vm: LedgerViewModel, settings: Settings, snackbar: SnackbarHostState) {
    val s = LocalStr.current
    val scope = rememberCoroutineScope()
    val canUndo by vm.canUndoRestore.collectAsStateWithLifecycle()
    var pending by remember { mutableStateOf<Backup?>(null) }
    var confirmUndo by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }

    fun say(text: String) { scope.launch { snackbar.showSnackbar(text) } }
    fun fileName(ext: String) =
        "nano-hisab-" + SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) + "." + ext

    val saveBackup = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            busy = true
            vm.backupTo(uri) { ok -> busy = false; say(if (ok) s.backupSaved else s.fileFailed) }
        }
    }
    val saveCsv = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) {
            busy = true
            vm.exportCsv(uri, s) { ok -> busy = false; say(if (ok) s.csvSaved else s.fileFailed) }
        }
    }
    val openBackup = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            busy = true
            vm.readBackup(uri) { b -> busy = false; if (b == null) say(s.badBackup) else pending = b }
        }
    }

    SettingsCard {
        Text(
            if (settings.lastBackup == 0L) s.neverBackedUp else s.lastBackup(dateText(settings.lastBackup)),
            fontWeight = FontWeight.Medium
        )
        Text(s.backupDesc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Button(
            onClick = { saveBackup.launch(fileName("json")) },
            enabled = !busy,
            modifier = Modifier.fillMaxWidth()
        ) { Text(s.backupNow) }
        FilledTonalButton(
            onClick = { openBackup.launch(arrayOf("*/*")) },
            enabled = !busy,
            modifier = Modifier.fillMaxWidth()
        ) { Text(s.restore) }
        FilledTonalButton(
            onClick = { saveCsv.launch(fileName("csv")) },
            enabled = !busy,
            modifier = Modifier.fillMaxWidth()
        ) { Text(s.exportCsv) }
        if (canUndo) {
            TextButton(onClick = { confirmUndo = true }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                Text(s.undoRestore)
            }
        }
    }

    pending?.let { b ->
        AlertDialog(
            onDismissRequest = { pending = null },
            title = { Text(s.restoreTitle) },
            text = { Text(s.restoreBody(dateText(b.createdAt), b.persons.size, b.entries.size, b.trips.size, b.money.records)) },
            confirmButton = {
                TextButton(onClick = {
                    pending = null
                    busy = true
                    vm.restore(b) { ok -> busy = false; say(if (ok) s.restored else s.badBackup) }
                }) { Text(s.restore) }
            },
            dismissButton = { TextButton(onClick = { pending = null }) { Text(s.cancel) } }
        )
    }
    if (confirmUndo) {
        AlertDialog(
            onDismissRequest = { confirmUndo = false },
            title = { Text(s.undoRestoreTitle) },
            text = { Text(s.undoRestoreBody) },
            confirmButton = {
                TextButton(onClick = {
                    confirmUndo = false
                    busy = true
                    vm.undoRestore { ok -> busy = false; say(if (ok) s.restored else s.badBackup) }
                }) { Text(s.undoRestore) }
            },
            dismissButton = { TextButton(onClick = { confirmUndo = false }) { Text(s.cancel) } }
        )
    }
}

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}

@Composable
private fun ThemeCard(palette: Palette, dark: Boolean, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val s = if (dark) palette.dark else palette.light
    val pal = LocalPal.current
    val primary = MaterialTheme.colorScheme.primary
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) primary else MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(Modifier.padding(8.dp)) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(Color(s.bg))
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(Modifier.weight(2f).fillMaxHeight().clip(RoundedCornerShape(5.dp)).background(Color(s.pri)))
                Box(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(5.dp)).background(Color(s.pc)))
                Box(Modifier.width(6.dp).fillMaxHeight().clip(RoundedCornerShape(3.dp)).background(pal.pay))
                Box(Modifier.width(6.dp).fillMaxHeight().clip(RoundedCornerShape(3.dp)).background(pal.get))
            }
            Row(
                Modifier.fillMaxWidth().padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(palette.name, fontWeight = FontWeight.Medium)
                if (selected) Text("✓", color = primary, fontWeight = FontWeight.Bold)
            }
        }
    }
}
