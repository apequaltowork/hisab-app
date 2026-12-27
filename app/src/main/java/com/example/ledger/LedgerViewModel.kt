package com.example.ledger

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.abs

class LedgerViewModel(app: Application) : AndroidViewModel(app) {
    private val db = AppDb.get(app)
    private val dao = db.dao()
    private val money = db.money()
    private val store = SettingsStore(app)

    val settings: StateFlow<Settings> = store.state

    val data: StateFlow<AppData> = combine(
        dao.persons(), dao.entries(), dao.trips(), dao.expenses(), dao.shares()
    ) { persons, entries, trips, expenses, shares ->
        val byExpense = shares.groupBy { it.expenseId }
        AppData(persons, entries, trips, expenses.map { ExpenseFull(it, byExpense[it.id].orEmpty()) })
    }.stateIn(viewModelScope, SharingStarted.Eagerly, AppData())

    // ---------------------------------------------------------------- people

    private fun cleanName(s: String): String =
        s.trim().replace(Regex("\\s+"), " ").split(" ")
            .joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } }

    private suspend fun ensurePerson(name: String): Long {
        val n = cleanName(name)
        dao.findPersonId(n)?.let { return it }
        val id = dao.insertPerson(PersonEntity(name = n))
        return if (id > 0) id else (dao.findPersonId(n) ?: 0L)
    }

    fun createPerson(name: String, onCreated: (Long) -> Unit) {
        viewModelScope.launch { onCreated(ensurePerson(name)) }
    }

    // ---------------------------------------------------------------- entries

    fun addEntry(name: String, amount: Long, isCredit: Boolean, note: String, onDone: () -> Unit) {
        viewModelScope.launch {
            val pid = ensurePerson(name)
            dao.insertEntry(EntryEntity(personId = pid, amount = amount, isCredit = isCredit, note = note.trim()))
            onDone()
        }
    }

    fun updateEntry(entry: EntryEntity) {
        viewModelScope.launch { dao.updateEntry(entry) }
    }

    fun deleteEntry(entry: EntryEntity) {
        viewModelScope.launch { dao.deleteEntry(entry) }
    }

    fun restoreEntry(entry: EntryEntity) {
        viewModelScope.launch { dao.insertEntry(entry) }
    }

    /** Adds one entry that brings the person's total back to zero. */
    fun settle(personId: Long, balance: Long, note: String) {
        if (balance == 0L) return
        viewModelScope.launch {
            dao.insertEntry(
                EntryEntity(personId = personId, amount = abs(balance), isCredit = balance < 0, note = note)
            )
        }
    }

    // ---------------------------------------------------------------- trips

    fun createTrip(name: String, onCreated: (Long) -> Unit) {
        viewModelScope.launch { onCreated(dao.insertTrip(TripEntity(name = name.trim()))) }
    }

    fun setArchived(tripId: Long, archived: Boolean) {
        viewModelScope.launch { dao.setArchived(tripId, archived) }
    }

    fun deleteTrip(tripId: Long, onDone: () -> Unit) {
        viewModelScope.launch {
            dao.deleteTrip(tripId)
            onDone()
        }
    }

    // ---------------------------------------------------------------- expenses

    fun addExpense(
        tripId: Long, payer: Long, amount: Long, note: String, members: List<Long>, onDone: () -> Unit
    ) {
        viewModelScope.launch {
            db.withTransaction {
                val id = dao.insertExpense(
                    ExpenseEntity(tripId = tripId, payerId = payer, amount = amount, note = note.trim())
                )
                dao.insertShares(members.distinct().map { ShareEntity(id, it, true, 0) })
            }
            onDone()
        }
    }

    fun saveExpense(expense: ExpenseEntity, shares: List<ShareEntity>, onDone: () -> Unit) {
        viewModelScope.launch {
            db.withTransaction {
                dao.updateExpense(expense)
                dao.deleteSharesFor(expense.id)
                dao.insertShares(shares)
            }
            onDone()
        }
    }

    fun deleteExpense(expenseId: Long, onDone: () -> Unit) {
        viewModelScope.launch {
            dao.deleteExpense(expenseId)
            onDone()
        }
    }

    // ---------------------------------------------------------------- settings

    fun setTheme(index: Int) = store.update { it.copy(theme = index) }
    fun setMode(mode: Int) = store.update { it.copy(mode = mode) }
    fun setHide(hide: Boolean) = store.update { it.copy(hide = hide) }
    fun setName(name: String) = store.update { it.copy(name = name) }
    fun setLang(lang: Int) = store.update { it.copy(lang = lang) }

    // ---------------------------------------------------------------- backup

    private val resolver = app.contentResolver

    /** The data as it was just before the last restore, so a wrong restore can be undone. */
    private val undoFile = File(app.filesDir, "before_restore.json")
    private val _canUndoRestore = MutableStateFlow(undoFile.exists())
    val canUndoRestore: StateFlow<Boolean> = _canUndoRestore

    private suspend fun snapshot(): Backup = db.withTransaction {
        Backup(
            System.currentTimeMillis(), dao.allPersons(), dao.allEntries(), dao.allTrips(),
            dao.allExpenses(), dao.allShares(), store.state.value,
            MoneyData(
                money.allMonths(), money.allExpenses(), money.allLabels(),
                money.allItems(), money.allPlans(), money.allTicks()
            )
        )
    }

    private fun write(uri: Uri, text: String) {
        // "wt" empties an existing file first; some storage apps only accept "w".
        val out = runCatching { resolver.openOutputStream(uri, "wt") }.getOrNull()
            ?: resolver.openOutputStream(uri, "w")
            ?: error("Cannot open file")
        out.use { it.write(text.toByteArray(Charsets.UTF_8)) }
    }

    /** All or nothing: if any row fails, the old data is left exactly as it was. */
    private suspend fun replaceAll(b: Backup) {
        db.withTransaction {
            dao.clearShares(); dao.clearExpenses(); dao.clearTrips(); dao.clearEntries(); dao.clearPersons()
            dao.putPersons(b.persons); dao.putEntries(b.entries); dao.putTrips(b.trips)
            dao.putExpenses(b.expenses); dao.putShares(b.shares)

            money.clearMonths(); money.clearExpenses(); money.clearItems()
            money.clearLabels(); money.clearTicks(); money.clearPlans()
            money.putMonths(b.money.months); money.putExpenses(b.money.expenses); money.putLabels(b.money.labels)
            money.putItems(b.money.items); money.putPlans(b.money.plans); money.putTicks(b.money.ticks)
        }
        store.update { b.settings.copy(lastBackup = it.lastBackup) }
    }

    private fun attempt(onDone: (Boolean) -> Unit, work: suspend () -> Unit) {
        viewModelScope.launch {
            onDone(runCatching { withContext(Dispatchers.IO) { work() } }.isSuccess)
        }
    }

    fun backupTo(uri: Uri, onDone: (Boolean) -> Unit) = attempt(onDone) {
        write(uri, backupToJson(snapshot()))
        store.update { it.copy(lastBackup = System.currentTimeMillis()) }
    }

    fun exportCsv(uri: Uri, s: Str, onDone: (Boolean) -> Unit) = attempt(onDone) {
        write(uri, backupToCsv(snapshot(), s))
    }

    /** Only reads and checks the file; null if it is not a usable backup. */
    fun readBackup(uri: Uri, onRead: (Backup?) -> Unit) {
        viewModelScope.launch {
            onRead(runCatching {
                withContext(Dispatchers.IO) {
                    val input = resolver.openInputStream(uri) ?: error("Cannot open file")
                    backupFromJson(input.use { readLimited(it) })
                }
            }.getOrNull())
        }
    }

    fun restore(b: Backup, onDone: (Boolean) -> Unit) = attempt(onDone) {
        val temp = File(undoFile.path + ".tmp")
        temp.writeText(backupToJson(snapshot()))
        replaceAll(b)
        undoFile.delete()
        _canUndoRestore.value = temp.renameTo(undoFile)
    }

    fun undoRestore(onDone: (Boolean) -> Unit) = attempt(onDone) {
        replaceAll(backupFromJson(undoFile.readText()))
        undoFile.delete()
        _canUndoRestore.value = false
    }
}
