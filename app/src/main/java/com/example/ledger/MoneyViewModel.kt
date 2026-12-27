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

/** My pocket, My savings and My investments. */
class MoneyViewModel(app: Application) : AndroidViewModel(app) {
    private val db = AppDb.get(app)
    private val dao = db.money()

    private val saving = combine(dao.labels(), dao.items()) { l, i -> l to i }
    private val invest = combine(dao.plans(), dao.ticks()) { p, t -> p to t }

    val data: StateFlow<MoneyData> = combine(dao.months(), dao.expenses(), saving, invest) { m, e, s, v ->
        MoneyData(m, e, s.first, s.second, v.first, v.second)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, MoneyData())

    private fun run(work: suspend () -> Unit) {
        viewModelScope.launch { work() }
    }

    fun setPocket(month: Int, amount: Long) = run { dao.setMonth(PocketMonthEntity(month, amount)) }

    /** id = 0 adds, anything else edits. */
    fun saveExpense(e: PocketExpenseEntity) = run { if (e.id == 0L) dao.insertExpense(e) else dao.updateExpense(e) }
    fun deleteExpense(e: PocketExpenseEntity) = run { dao.deleteExpense(e) }
    fun restoreExpense(e: PocketExpenseEntity) = run { dao.insertExpense(e) }

    fun saveLabel(l: SavingLabelEntity) = run { if (l.id == 0L) dao.insertLabel(l) else dao.updateLabel(l) }
    fun deleteLabel(l: SavingLabelEntity) = run { dao.deleteLabel(l) }
    fun saveItem(i: SavingItemEntity) = run { if (i.id == 0L) dao.insertItem(i) else dao.updateItem(i) }
    fun deleteItem(i: SavingItemEntity) = run { dao.deleteItem(i) }
    fun restoreItem(i: SavingItemEntity) = run { dao.insertItem(i) }

    /** The "did I save it?" switch of an auto label. */
    fun setSaved(l: SavingLabelEntity, day: Long, saved: Boolean) = run {
        db.withTransaction {
            dao.deleteItemsOn(l.id, day)
            if (saved) dao.insertItem(SavingItemEntity(labelId = l.id, day = day, amount = l.amount))
        }
    }

    fun addPlan(type: PlanType, name: String, onCreated: (Long) -> Unit) = run {
        onCreated(dao.insertPlan(InvestPlanEntity(type = type.id, name = name.trim())))
    }
    fun deletePlan(p: InvestPlanEntity) = run { dao.deletePlan(p) }
    fun invest(planId: Long, step: Int) = run { dao.insertTick(InvestTickEntity(planId, step, System.currentTimeMillis())) }
    fun undoInvest(t: InvestTickEntity) = run { dao.deleteTick(t) }
}
