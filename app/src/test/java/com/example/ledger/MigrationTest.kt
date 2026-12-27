package com.example.ledger

import android.app.Application
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Opens a database made by the first version with today's code. Room itself checks every table matches. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class MigrationTest {
    @Test fun version1DataSurvivesTheUpdate() = runBlocking {
        val ctx = RuntimeEnvironment.getApplication()
        val file = ctx.getDatabasePath("old.db").apply { parentFile?.mkdirs() }
        SQLiteDatabase.openOrCreateDatabase(file, null).use { db ->
            listOf(
                "CREATE TABLE `persons` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL)",
                "CREATE UNIQUE INDEX `index_persons_name` ON `persons` (`name`)",
                "CREATE TABLE `entries` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `personId` INTEGER NOT NULL, `amount` INTEGER NOT NULL, `isCredit` INTEGER NOT NULL, `note` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, FOREIGN KEY(`personId`) REFERENCES `persons`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
                "CREATE INDEX `index_entries_personId` ON `entries` (`personId`)",
                "CREATE TABLE `trips` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `archived` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL)",
                "CREATE TABLE `expenses` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `tripId` INTEGER NOT NULL, `payerId` INTEGER NOT NULL, `amount` INTEGER NOT NULL, `note` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, FOREIGN KEY(`tripId`) REFERENCES `trips`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
                "CREATE INDEX `index_expenses_tripId` ON `expenses` (`tripId`)",
                "CREATE TABLE `shares` (`expenseId` INTEGER NOT NULL, `memberId` INTEGER NOT NULL, `active` INTEGER NOT NULL, `removedAt` INTEGER NOT NULL, PRIMARY KEY(`expenseId`, `memberId`), FOREIGN KEY(`expenseId`) REFERENCES `expenses`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
                "CREATE INDEX `index_shares_expenseId` ON `shares` (`expenseId`)",
                "INSERT INTO persons VALUES (3, 'Rahul')",
                "INSERT INTO entries VALUES (1, 3, 125050, 1, 'rent', 99)",
                "INSERT INTO trips VALUES (4, 'Goa', 0, 98)",
                "INSERT INTO expenses VALUES (9, 4, 3, 10001, 'hotel', 97)",
                "INSERT INTO shares VALUES (9, 0, 1, 0)"
            ).forEach { db.execSQL(it) }
            db.version = 1
        }
        val db = Room.databaseBuilder(ctx, AppDb::class.java, "old.db").addMigrations(MIGRATION_1_2).build()
        assertEquals(listOf(PersonEntity(3, "Rahul")), db.dao().allPersons())
        assertEquals(listOf(EntryEntity(1, 3, 125_050, true, "rent", 99)), db.dao().allEntries())
        assertEquals(listOf(TripEntity(4, "Goa", false, 98)), db.dao().allTrips())
        assertEquals(listOf(ExpenseEntity(9, 4, 3, 10_001, "hotel", 97)), db.dao().allExpenses())
        assertEquals(listOf(ShareEntity(9, 0, true, 0)), db.dao().allShares())

        // Editing a label must not delete its savings.
        val id = db.money().insertLabel(SavingLabelEntity(name = "Bike"))
        db.money().insertItem(SavingItemEntity(labelId = id, day = 1, amount = 500))
        db.money().updateLabel(SavingLabelEntity(id, "New bike"))
        assertEquals(1, db.money().allItems().size)
        db.close()
    }
}
