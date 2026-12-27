package com.example.ledger

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

/** All money values are stored in paise (1 rupee = 100 paise) so nothing ever drifts. */

@Entity(tableName = "persons", indices = [Index(value = ["name"], unique = true)])
data class PersonEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String
)

/** A normal credit / debit entry on one person. */
@Entity(
    tableName = "entries",
    foreignKeys = [ForeignKey(
        entity = PersonEntity::class,
        parentColumns = ["id"],
        childColumns = ["personId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("personId")]
)
data class EntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val personId: Long,
    val amount: Long,
    val isCredit: Boolean,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "trips")
data class TripEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val archived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

/** payerId = 0 means "me", otherwise a person id. */
@Entity(
    tableName = "expenses",
    foreignKeys = [ForeignKey(
        entity = TripEntity::class,
        parentColumns = ["id"],
        childColumns = ["tripId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("tripId")]
)
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tripId: Long,
    val payerId: Long,
    val amount: Long,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Who shares an expense. memberId = 0 means "me".
 * A removed person stays here with active = false and the time they were removed,
 * so the history shows they were once part of the split.
 */
@Entity(
    tableName = "shares",
    primaryKeys = ["expenseId", "memberId"],
    foreignKeys = [ForeignKey(
        entity = ExpenseEntity::class,
        parentColumns = ["id"],
        childColumns = ["expenseId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("expenseId")]
)
data class ShareEntity(
    val expenseId: Long,
    val memberId: Long,
    val active: Boolean = true,
    val removedAt: Long = 0
)

@Dao
interface LedgerDao {
    @Query("SELECT * FROM persons") fun persons(): Flow<List<PersonEntity>>
    @Query("SELECT * FROM entries") fun entries(): Flow<List<EntryEntity>>
    @Query("SELECT * FROM trips") fun trips(): Flow<List<TripEntity>>
    @Query("SELECT * FROM expenses") fun expenses(): Flow<List<ExpenseEntity>>
    @Query("SELECT * FROM shares") fun shares(): Flow<List<ShareEntity>>

    @Query("SELECT id FROM persons WHERE name = :name COLLATE NOCASE LIMIT 1")
    suspend fun findPersonId(name: String): Long?

    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertPerson(p: PersonEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertEntry(e: EntryEntity): Long
    @Update suspend fun updateEntry(e: EntryEntity)
    @Delete suspend fun deleteEntry(e: EntryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertTrip(t: TripEntity): Long
    @Query("UPDATE trips SET archived = :archived WHERE id = :id")
    suspend fun setArchived(id: Long, archived: Boolean)
    @Query("DELETE FROM trips WHERE id = :id") suspend fun deleteTrip(id: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertExpense(e: ExpenseEntity): Long
    @Update suspend fun updateExpense(e: ExpenseEntity)
    @Query("DELETE FROM expenses WHERE id = :id") suspend fun deleteExpense(id: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertShares(list: List<ShareEntity>)
    @Query("DELETE FROM shares WHERE expenseId = :id") suspend fun deleteSharesFor(id: Long)

    // Backup and restore. These add no columns or tables, so the database version stays the same.
    @Query("SELECT * FROM persons") suspend fun allPersons(): List<PersonEntity>
    @Query("SELECT * FROM entries") suspend fun allEntries(): List<EntryEntity>
    @Query("SELECT * FROM trips") suspend fun allTrips(): List<TripEntity>
    @Query("SELECT * FROM expenses") suspend fun allExpenses(): List<ExpenseEntity>
    @Query("SELECT * FROM shares") suspend fun allShares(): List<ShareEntity>
    @Insert suspend fun putPersons(list: List<PersonEntity>)
    @Insert suspend fun putEntries(list: List<EntryEntity>)
    @Insert suspend fun putTrips(list: List<TripEntity>)
    @Insert suspend fun putExpenses(list: List<ExpenseEntity>)
    @Insert suspend fun putShares(list: List<ShareEntity>)
    @Query("DELETE FROM shares") suspend fun clearShares()
    @Query("DELETE FROM expenses") suspend fun clearExpenses()
    @Query("DELETE FROM trips") suspend fun clearTrips()
    @Query("DELETE FROM entries") suspend fun clearEntries()
    @Query("DELETE FROM persons") suspend fun clearPersons()
}

@Database(
    entities = [PersonEntity::class, EntryEntity::class, TripEntity::class, ExpenseEntity::class, ShareEntity::class,
        PocketMonthEntity::class, PocketExpenseEntity::class, SavingLabelEntity::class, SavingItemEntity::class,
        InvestPlanEntity::class, InvestTickEntity::class],
    // Raising this always needs a Migration, or existing users' data cannot be opened.
    version = 2,
    exportSchema = false
)
abstract class AppDb : RoomDatabase() {
    abstract fun dao(): LedgerDao
    abstract fun money(): MoneyDao

    companion object {
        @Volatile private var instance: AppDb? = null
        fun get(context: Context): AppDb = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, AppDb::class.java, "hisab.db")
                .addMigrations(MIGRATION_1_2)
                .build().also { instance = it }
        }
    }
}
