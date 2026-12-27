package com.example.ledger

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class MoneyLogicTest {
    private fun d(y: Int, m: Int, day: Int) = LocalDate.of(y, m, day).toEpochDay()
    private fun iso(days: List<Long>) = days.map { LocalDate.ofEpochDay(it).toString() }

    @Test fun pocketGoesNegativeWhenOverspent() {
        val data = MoneyData(
            months = listOf(PocketMonthEntity(202612, 100_000), PocketMonthEntity(202611, 50_000), PocketMonthEntity(202512, 7)),
            expenses = listOf(
                PocketExpenseEntity(1, d(2026, 12, 1), 70_000, "Tea"),
                PocketExpenseEntity(2, d(2026, 12, 31), 40_000, "Fuel"),
                PocketExpenseEntity(3, d(2026, 10, 5), 5_000, "Tea")
            )
        )
        assertEquals(-10_000L, data.month(202612).left)
        assertEquals(50_000L, data.month(202611).left)
        assertEquals(-5_000L, data.month(202610).left)
        assertEquals(listOf(202612, 202611, 202610, 202512), data.activeMonths())
        assertEquals(PocketSum(150_000, 115_000), data.year(2026))
    }

    @Test fun topSpendsJoinsSameNotes() {
        val top = topSpends(
            listOf(
                PocketExpenseEntity(1, 1, 300, "Tea"), PocketExpenseEntity(2, 1, 300, " tea "),
                PocketExpenseEntity(3, 1, 400, "Fuel")
            )
        )
        assertEquals(listOf(Spend("tea", 600, 60), Spend("Fuel", 400, 40)), top)
        assertEquals(emptyList<Spend>(), topSpends(emptyList()))
    }

    @Test fun monthlySavingKeepsMonthEnd() {
        val l = SavingLabelEntity(1, "RD", true, 100, 2, d(2026, 12, 31))
        assertEquals(listOf("2027-03-31", "2027-02-28", "2027-01-31", "2026-12-31"), iso(dueDays(l, d(2027, 4, 29))))
        assertEquals(emptyList<Long>(), dueDays(l, d(2026, 12, 30)))
        assertEquals(3, dueDays(l.copy(every = 1), d(2027, 1, 14)).size)
        assertEquals(2, dueDays(l.copy(every = 0), d(2027, 1, 1)).size)
    }

    @Test fun nextDueIsAlwaysAfterToday() {
        val l = SavingLabelEntity(1, "RD", true, 100, 2, d(2026, 12, 31))
        assertEquals(listOf("2026-12-31"), iso(listOf(nextDue(l, d(2026, 12, 1)))))
        assertEquals(listOf("2027-01-31"), iso(listOf(nextDue(l, d(2026, 12, 31)))))
        assertEquals(listOf("2027-02-28"), iso(listOf(nextDue(l, d(2027, 1, 31)))))
        assertEquals(listOf("2027-01-02"), iso(listOf(nextDue(l.copy(every = 0), d(2027, 1, 1)))))
    }

    @Test fun switchedDaysAreNoLongerPending() {
        val l = SavingLabelEntity(1, "Daily", true, 100, 0, 10)
        val data = MoneyData(labels = listOf(l), items = listOf(SavingItemEntity(1, 1, 11, 100)))
        assertEquals(listOf(12L, 10L), data.pendingDays(l, 12))
        assertEquals(100L, data.saved(1))
    }

    @Test fun plan365AddsUp() {
        assertEquals(66_795_00L, PlanType.DAILY_365.target)
        val p = InvestPlanEntity(5, 1, "A", 0)
        val data = MoneyData(plans = listOf(p), ticks = listOf(InvestTickEntity(5, 1, 0), InvestTickEntity(5, 365, 0), InvestTickEntity(6, 9, 0)))
        assertEquals(366_00L, data.invested(p))
    }

    @Test fun monthsCrossTheYear() {
        assertEquals(202701, addMonths(202612, 1))
        assertEquals(202512, addMonths(202601, -1))
        assertEquals("December 2026", monthText(202612, "en-IN"))
    }
}
