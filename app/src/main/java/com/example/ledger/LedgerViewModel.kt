package com.example.ledger

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.abs

class LedgerViewModel(app: Application) : AndroidViewModel(app) {
    private val db = AppDb.get(app)
    private val dao = db.dao()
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
}
