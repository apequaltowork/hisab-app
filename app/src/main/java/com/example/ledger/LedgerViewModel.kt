package com.example.ledger

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.abs

class LedgerViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDb.get(app).dao()

    val balances = dao.balances()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val persons = dao.persons()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun txns(personId: Long) = dao.txns(personId)

    /** Finds the person by name (case-insensitive) or creates them, then saves the entry. */
    fun save(name: String, amount: Double, isCredit: Boolean, note: String, onDone: () -> Unit) {
        viewModelScope.launch {
            val clean = name.trim()
            val id = dao.findId(clean) ?: dao.insertPerson(Person(name = clean))
            dao.insertTxn(Txn(personId = id, amount = amount, isCredit = isCredit, note = note.trim()))
            onDone()
        }
    }

    /** Adds an entry that brings the person's balance back to zero. */
    fun settle(personId: Long, balance: Double) {
        if (abs(balance) < EPS) return
        viewModelScope.launch {
            dao.insertTxn(
                Txn(personId = personId, amount = abs(balance), isCredit = balance < 0, note = "Settled")
            )
        }
    }

    fun delete(t: Txn) {
        viewModelScope.launch { dao.deleteTxn(t) }
    }

    fun deletePerson(id: Long, onDone: () -> Unit) {
        viewModelScope.launch {
            dao.deletePerson(id)
            onDone()
        }
    }
}
