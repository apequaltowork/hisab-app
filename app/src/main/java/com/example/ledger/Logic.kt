package com.example.ledger

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** The id that stands for "me" in expenses and shares. */
const val ME = 0L

val AMOUNT_RE = Regex("""\d*\.?\d{0,2}""")

// ------------------------------------------------------------------ formatting

/** Rupees with Indian digit grouping (12,34,567), without depending on the phone's locale data. */
fun money(paise: Long): String {
    val p = kotlin.math.abs(paise)
    val whole = (p / 100).toString()
    val frac = (p % 100).toInt()
    val grouped = if (whole.length <= 3) whole else {
        val last3 = whole.takeLast(3)
        val rest = whole.dropLast(3)
        rest.reversed().chunked(2).joinToString(",").reversed() + "," + last3
    }
    val decimals = if (frac == 0) "" else "." + String.format(Locale.US, "%02d", frac).trimEnd('0')
    return "₹" + grouped + decimals
}

fun parsePaise(text: String): Long? =
    text.toBigDecimalOrNull()
        ?.multiply(BigDecimal(100))
        ?.setScale(0, RoundingMode.HALF_UP)
        ?.toLong()

/** Amount as plain text for an edit box: 125000 -> "1250", 125050 -> "1250.5" */
fun plain(paise: Long): String {
    val whole = paise / 100
    val frac = paise % 100
    return if (frac == 0L) "$whole" else String.format(Locale.US, "%d.%02d", whole, frac).trimEnd('0')
}

fun shortDate(time: Long, tag: String = "en-IN"): String =
    SimpleDateFormat("d MMM", Locale.forLanguageTag(tag)).format(Date(time))

fun initial(name: String): String = name.trim().take(1).uppercase()

/** Finds a person whose name looks like what was typed (but is not exactly the same). */
fun findSimilar(persons: List<PersonEntity>, raw: String): PersonEntity? {
    val q = raw.trim().lowercase()
    if (q.isEmpty()) return null
    val first = q.substringBefore(' ')
    return persons.firstOrNull {
        val n = it.name.lowercase()
        n != q && (n.contains(q) || q.contains(n) || n.substringBefore(' ') == first)
    }
}

// ------------------------------------------------------------------ equal split

/**
 * Splits [amount] equally between [active] people. Left-over paise go to the payer
 * (or to the first person if the payer is not in the split).
 */
fun splitShares(amount: Long, payer: Long, active: List<Long>): Map<Long, Long> {
    if (active.isEmpty()) return emptyMap()
    val n = active.size
    val base = amount / n
    val rest = amount - base * n
    val result = LinkedHashMap<Long, Long>()
    active.forEach { result[it] = base }
    val receiver = if (payer in active) payer else active.first()
    result[receiver] = result.getValue(receiver) + rest
    return result
}

// ------------------------------------------------------------------ data model for the UI

data class ExpenseFull(val expense: ExpenseEntity, val shares: List<ShareEntity>) {
    val activeIds: List<Long> get() = shares.filter { it.active }.map { it.memberId }
    fun split(): Map<Long, Long> = splitShares(expense.amount, expense.payerId, activeIds)
}

data class Transfer(val from: Long, val to: Long, val amount: Long)

/**
 * Sign convention used everywhere:
 *   balance > 0  -> I need to pay that person
 *   balance < 0  -> I will get money from that person
 *   Credit entry adds to the balance, Debit entry subtracts.
 */
data class AppData(
    val persons: List<PersonEntity> = emptyList(),
    val entries: List<EntryEntity> = emptyList(),
    val trips: List<TripEntity> = emptyList(),
    val expenses: List<ExpenseFull> = emptyList()
) {
    fun person(id: Long): PersonEntity? = persons.firstOrNull { it.id == id }

    fun nameOf(id: Long): String = if (id == ME) "You" else (person(id)?.name ?: "Unknown")

    fun tripExpenses(tripId: Long): List<ExpenseFull> = expenses.filter { it.expense.tripId == tripId }

    fun expensesOf(tripId: Long): List<ExpenseFull> =
        tripExpenses(tripId).sortedByDescending { it.expense.createdAt }

    /** Everyone (except me) who appears in any expense of this trip, including removed people. */
    fun tripPeople(tripId: Long): List<Long> {
        val ids = LinkedHashSet<Long>()
        tripExpenses(tripId).forEach { ef ->
            if (ef.expense.payerId != ME) ids.add(ef.expense.payerId)
            ef.shares.forEach { if (it.memberId != ME) ids.add(it.memberId) }
        }
        return ids.sortedBy { nameOf(it).lowercase() }
    }

    /** What this trip adds to my balance with one person. Only active shares count. */
    fun pair(tripId: Long, personId: Long): Long {
        if (personId == ME) return 0L
        var v = 0L
        tripExpenses(tripId).forEach { ef ->
            val split = ef.split()
            if (ef.expense.payerId == ME && split.containsKey(personId)) v -= split.getValue(personId)
            if (ef.expense.payerId == personId && split.containsKey(ME)) v += split.getValue(ME)
        }
        return v
    }

    fun tripBalance(tripId: Long): Long = tripPeople(tripId).sumOf { pair(tripId, it) }

    /** Total with one person: normal entries plus every trip. */
    fun balance(personId: Long): Long {
        val fromEntries = entries.filter { it.personId == personId }
            .sumOf { if (it.isCredit) it.amount else -it.amount }
        val fromTrips = trips.sumOf { pair(it.id, personId) }
        return fromEntries + fromTrips
    }

    /** A trip is settled when everyone in it is at zero (repayments are normal entries on the person). */
    fun tripSettled(tripId: Long): Boolean {
        val people = tripPeople(tripId)
        return people.isNotEmpty() && people.all { balance(it) == 0L }
    }

    fun paidBy(tripId: Long, id: Long): Long =
        tripExpenses(tripId).filter { it.expense.payerId == id }.sumOf { it.expense.amount }

    fun shareOf(tripId: Long, id: Long): Long =
        tripExpenses(tripId).sumOf { it.split()[id] ?: 0L }

    /** Fewest payments that settle the whole group (used for the shared summary). */
    fun transfers(tripId: Long): List<Transfer> {
        val ids = tripPeople(tripId) + ME
        val net = ids.associateWith { paidBy(tripId, it) - shareOf(tripId, it) }
        val creditors = net.filter { it.value > 0 }.map { it.key to it.value }
            .sortedByDescending { it.second }.toMutableList()
        val debtors = net.filter { it.value < 0 }.map { it.key to -it.value }
            .sortedByDescending { it.second }.toMutableList()
        val out = mutableListOf<Transfer>()
        var i = 0
        var j = 0
        while (i < creditors.size && j < debtors.size) {
            val m = minOf(creditors[i].second, debtors[j].second)
            out.add(Transfer(debtors[j].first, creditors[i].first, m))
            creditors[i] = creditors[i].first to creditors[i].second - m
            debtors[j] = debtors[j].first to debtors[j].second - m
            if (creditors[i].second == 0L) i++
            if (debtors[j].second == 0L) j++
        }
        return out
    }

    /** Plain text for WhatsApp. */
    fun summaryText(tripId: Long, myName: String, s: Str): String {
        val trip = trips.firstOrNull { it.id == tripId } ?: return ""
        val exps = tripExpenses(tripId)
        val total = exps.sumOf { it.expense.amount }
        fun nm(id: Long) = if (id == ME) myName else nameOf(id)
        val ids = tripPeople(tripId) + ME
        val paid = ids.filter { paidBy(tripId, it) > 0 }
            .joinToString(", ") { nm(it) + " " + money(paidBy(tripId, it)) }
        val sb = StringBuilder()
        sb.append("*").append(trip.name).append("* ✈️\n")
        sb.append(s.sumTotal(money(total), exps.size)).append("\n\n")
        sb.append(s.sumPaid).append(if (paid.isEmpty()) s.sumNothingYet else paid).append("\n\n")
        val tr = transfers(tripId)
        if (tr.isEmpty()) {
            sb.append(s.sumAllSettled)
        } else {
            sb.append(s.sumToSettle).append("\n")
            tr.forEach { sb.append("• ").append(nm(it.from)).append(" → ").append(nm(it.to)).append(" ").append(money(it.amount)).append("\n") }
        }
        sb.append("\n").append(s.sumSentFrom)
        return sb.toString()
    }
}
