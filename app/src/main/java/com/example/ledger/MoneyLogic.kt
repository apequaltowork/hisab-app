package com.example.ledger

import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

// ------------------------------------------------------------------ days and months

fun today(): Long = LocalDate.now().toEpochDay()

/** 202612 for any day in December 2026. */
fun monthOf(day: Long): Int = LocalDate.ofEpochDay(day).let { it.year * 100 + it.monthValue }

fun addMonths(month: Int, n: Long): Int =
    YearMonth.of(month / 100, month % 100).plusMonths(n).let { it.year * 100 + it.monthValue }

fun dayText(day: Long, tag: String): String =
    LocalDate.ofEpochDay(day).format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.forLanguageTag(tag)))

fun monthText(month: Int, tag: String): String =
    YearMonth.of(month / 100, month % 100).format(DateTimeFormatter.ofPattern("LLLL yyyy", Locale.forLanguageTag(tag)))

// ------------------------------------------------------------------ pocket

/** Pocket amount against what was spent. left < 0 means overspent. */
data class PocketSum(val pocket: Long, val spent: Long) {
    val left: Long get() = pocket - spent
}

data class Spend(val name: String, val total: Long, val percent: Int)

/** Groups by note ("Tea", "tea " and "TEA" are the same thing), biggest first. */
fun topSpends(list: List<PocketExpenseEntity>, max: Int = 5): List<Spend> {
    val sum = list.sumOf { it.amount }
    if (sum <= 0) return emptyList()
    return list.groupBy { it.note.trim().replace(Regex("\\s+"), " ").lowercase() }
        .map { (_, g) ->
            val total = g.sumOf { it.amount }
            Spend(g.maxByOrNull { it.id }!!.note.trim(), total, Math.round(total * 100.0 / sum).toInt())
        }
        .sortedByDescending { it.total }
        .take(max)
}

// ------------------------------------------------------------------ savings

/** Every day an auto label was due, up to [until], newest first. */
fun dueDays(l: SavingLabelEntity, until: Long): List<Long> {
    if (!l.auto) return emptyList()
    val start = LocalDate.ofEpochDay(l.startDay)
    // Counting from the start keeps "the 31st" on the last day of shorter months.
    return generateSequence(0L) { it + 1 }
        .map {
            when (l.every) {
                0 -> start.plusDays(it)
                1 -> start.plusWeeks(it)
                else -> start.plusMonths(it)
            }.toEpochDay()
        }
        .takeWhile { it <= until }
        .toList()
        .asReversed()
}

/** The first due day after [now]. */
fun nextDue(l: SavingLabelEntity, now: Long): Long =
    if (l.startDay > now) l.startDay else dueDays(l, now + 31).last { it > now }

// ------------------------------------------------------------------ investments

/**
 * The fixed list of plans. To add another one, add a line here and its name and
 * description in Strings.kt (planName / planDesc). Never reuse or change an id.
 */
enum class PlanType(val id: Int, val steps: Int) {
    DAILY_365(1, 365);

    /** Amount of one step in paise: step 1 is ₹1, step 365 is ₹365. */
    fun amount(step: Int): Long = when (this) {
        DAILY_365 -> step * 100L
    }

    val target: Long get() = (1..steps).sumOf { amount(it) }

    companion object {
        fun of(id: Int): PlanType = entries.firstOrNull { it.id == id } ?: DAILY_365
    }
}

// ------------------------------------------------------------------ all of it together

data class MoneyData(
    val months: List<PocketMonthEntity> = emptyList(),
    val expenses: List<PocketExpenseEntity> = emptyList(),
    val labels: List<SavingLabelEntity> = emptyList(),
    val items: List<SavingItemEntity> = emptyList(),
    val plans: List<InvestPlanEntity> = emptyList(),
    val ticks: List<InvestTickEntity> = emptyList()
) {
    val records: Int get() = months.size + expenses.size + labels.size + items.size + plans.size + ticks.size

    fun expensesIn(month: Int) = expenses.filter { monthOf(it.day) == month }
        .sortedWith(compareByDescending<PocketExpenseEntity> { it.day }.thenByDescending { it.id })

    fun month(month: Int) = PocketSum(
        months.firstOrNull { it.month == month }?.amount ?: 0L,
        expensesIn(month).sumOf { it.amount }
    )

    /** Months that have a pocket amount or an expense, newest first. */
    fun activeMonths(): List<Int> =
        (months.map { it.month } + expenses.map { monthOf(it.day) }).distinct().sortedDescending()

    fun expensesInYear(year: Int) = expenses.filter { monthOf(it.day) / 100 == year }

    fun year(year: Int) = PocketSum(
        months.filter { it.month / 100 == year }.sumOf { it.amount },
        expensesInYear(year).sumOf { it.amount }
    )

    fun saved(labelId: Long) = items.filter { it.labelId == labelId }.sumOf { it.amount }

    /** Due days of an auto label that were not switched to saved. */
    fun pendingDays(l: SavingLabelEntity, until: Long): List<Long> {
        val done = items.filter { it.labelId == l.id }.map { it.day }.toSet()
        return dueDays(l, until).filter { it !in done }
    }

    fun ticksOf(planId: Long) = ticks.filter { it.planId == planId }

    fun invested(p: InvestPlanEntity): Long = PlanType.of(p.type).let { t -> ticksOf(p.id).sumOf { t.amount(it.step) } }
}
