package com.example.ledger

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupTest {
    private val sample = Backup(
        createdAt = 1_700_000_000_000,
        persons = listOf(PersonEntity(3, "રાહુલ"), PersonEntity(7, "Priya \"P\"")),
        entries = listOf(
            EntryEntity(1, 3, 125_050, true, "rent, \"May\"\nline 2", 1_700_000_000_001),
            EntryEntity(2, 7, 9_007_199_254_740_993, false, "=1+1", 1_700_000_000_002)
        ),
        trips = listOf(TripEntity(4, "गोवा", true, 1_700_000_000_003)),
        expenses = listOf(ExpenseEntity(9, 4, 7, 10_001, "", 1_700_000_000_004)),
        shares = listOf(ShareEntity(9, ME, true, 0), ShareEntity(9, 3, false, 1_700_000_000_005)),
        settings = Settings(theme = 4, mode = 2, hide = true, name = "Me", lang = 1)
    )

    @Test fun roundTripKeepsEverything() = assertEquals(sample, backupFromJson(backupToJson(sample)))

    @Test fun emptyRoundTrip() {
        val e = Backup(1, emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), Settings())
        assertEquals(e, backupFromJson(backupToJson(e)))
    }

    @Test fun badFilesAreRefused() {
        val good = backupToJson(sample)
        listOf(
            "", "hello", "{}", "{\"app\":\"other\",\"version\":1}",
            good.dropLast(40),
            good.replace("\"version\": 1", "\"version\": 99"),
            good.replace("\"shares\"", "\"sharez\"")
        ).forEach { text -> assertThrows(Exception::class.java) { backupFromJson(text) } }
    }

    @Test fun csvQuotesAndNeutralisesFormulas() {
        val csv = backupToCsv(sample, En)
        assertTrue(csv.startsWith("\uFEFFDate,"))
        assertTrue(csv.contains("\"rent, \"\"May\"\"\nline 2\",1250.5"))
        assertTrue(csv.contains(",'=1+1,"))
        assertTrue(csv.contains(",Expense,,गोवा,,100.01,\"Priya \"\"P\"\"\",You\r\n"))
    }
}
