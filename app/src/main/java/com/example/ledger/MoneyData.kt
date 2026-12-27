package com.example.ledger

import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

/*
 * Tables for My pocket, My savings and My investments (added in database version 2).
 * Money is in paise. A "day" is a calendar day (LocalDate.toEpochDay), so it never shifts with time zones.
 */

/** The pocket amount decided for one month. month = 202612 for December 2026. */
@Entity(tableName = "pocket_months")
data class PocketMonthEntity(@PrimaryKey val month: Int, val amount: Long)

@Entity(tableName = "pocket_expenses")
data class PocketExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val day: Long,
    val amount: Long,
    val note: String = ""
)

/** auto = false: a plain list of savings. auto = true: [amount] is due on a schedule from [startDay]. */
@Entity(tableName = "saving_labels")
data class SavingLabelEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val auto: Boolean = false,
    val amount: Long = 0,
    /** 0 = daily, 1 = weekly, 2 = monthly */
    val every: Int = 2,
    val startDay: Long = 0
)

/** Money really saved. For an auto label, a row exists only for the days switched to "saved". */
@Entity(
    tableName = "saving_items",
    foreignKeys = [ForeignKey(
        entity = SavingLabelEntity::class,
        parentColumns = ["id"],
        childColumns = ["labelId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("labelId")]
)
data class SavingItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val labelId: Long,
    val day: Long,
    val amount: Long,
    val note: String = ""
)

/** A plan the user started. type = PlanType.id; the same type can be started many times. */
@Entity(tableName = "invest_plans")
data class InvestPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: Int,
    val name: String,
    val createdAt: Long = System.currentTimeMillis()
)

/** One amount of a plan that was invested, and when. */
@Entity(
    tableName = "invest_ticks",
    primaryKeys = ["planId", "step"],
    foreignKeys = [ForeignKey(
        entity = InvestPlanEntity::class,
        parentColumns = ["id"],
        childColumns = ["planId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class InvestTickEntity(val planId: Long, val step: Int, val doneAt: Long)

@Dao
interface MoneyDao {
    @Query("SELECT * FROM pocket_months") fun months(): Flow<List<PocketMonthEntity>>
    @Query("SELECT * FROM pocket_expenses") fun expenses(): Flow<List<PocketExpenseEntity>>
    @Query("SELECT * FROM saving_labels") fun labels(): Flow<List<SavingLabelEntity>>
    @Query("SELECT * FROM saving_items") fun items(): Flow<List<SavingItemEntity>>
    @Query("SELECT * FROM invest_plans") fun plans(): Flow<List<InvestPlanEntity>>
    @Query("SELECT * FROM invest_ticks") fun ticks(): Flow<List<InvestTickEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun setMonth(m: PocketMonthEntity)

    @Insert suspend fun insertExpense(e: PocketExpenseEntity): Long
    @Update suspend fun updateExpense(e: PocketExpenseEntity)
    @Delete suspend fun deleteExpense(e: PocketExpenseEntity)

    @Insert suspend fun insertLabel(l: SavingLabelEntity): Long
    // Never REPLACE a label: that would delete its savings too.
    @Update suspend fun updateLabel(l: SavingLabelEntity)
    @Delete suspend fun deleteLabel(l: SavingLabelEntity)

    @Insert suspend fun insertItem(i: SavingItemEntity): Long
    @Update suspend fun updateItem(i: SavingItemEntity)
    @Delete suspend fun deleteItem(i: SavingItemEntity)
    @Query("DELETE FROM saving_items WHERE labelId = :labelId AND day = :day")
    suspend fun deleteItemsOn(labelId: Long, day: Long)

    @Insert suspend fun insertPlan(p: InvestPlanEntity): Long
    @Delete suspend fun deletePlan(p: InvestPlanEntity)
    // IGNORE keeps the first date and time if the same amount is confirmed twice.
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertTick(t: InvestTickEntity)
    @Delete suspend fun deleteTick(t: InvestTickEntity)

    // Backup and restore
    @Query("SELECT * FROM pocket_months") suspend fun allMonths(): List<PocketMonthEntity>
    @Query("SELECT * FROM pocket_expenses") suspend fun allExpenses(): List<PocketExpenseEntity>
    @Query("SELECT * FROM saving_labels") suspend fun allLabels(): List<SavingLabelEntity>
    @Query("SELECT * FROM saving_items") suspend fun allItems(): List<SavingItemEntity>
    @Query("SELECT * FROM invest_plans") suspend fun allPlans(): List<InvestPlanEntity>
    @Query("SELECT * FROM invest_ticks") suspend fun allTicks(): List<InvestTickEntity>
    @Insert suspend fun putMonths(list: List<PocketMonthEntity>)
    @Insert suspend fun putExpenses(list: List<PocketExpenseEntity>)
    @Insert suspend fun putLabels(list: List<SavingLabelEntity>)
    @Insert suspend fun putItems(list: List<SavingItemEntity>)
    @Insert suspend fun putPlans(list: List<InvestPlanEntity>)
    @Insert suspend fun putTicks(list: List<InvestTickEntity>)
    @Query("DELETE FROM pocket_months") suspend fun clearMonths()
    @Query("DELETE FROM pocket_expenses") suspend fun clearExpenses()
    @Query("DELETE FROM saving_items") suspend fun clearItems()
    @Query("DELETE FROM saving_labels") suspend fun clearLabels()
    @Query("DELETE FROM invest_ticks") suspend fun clearTicks()
    @Query("DELETE FROM invest_plans") suspend fun clearPlans()
}

/** Only adds tables. Nothing that existed in version 1 is touched. */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        listOf(
            "CREATE TABLE IF NOT EXISTS `pocket_months` (`month` INTEGER NOT NULL, `amount` INTEGER NOT NULL, PRIMARY KEY(`month`))",
            "CREATE TABLE IF NOT EXISTS `pocket_expenses` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `day` INTEGER NOT NULL, `amount` INTEGER NOT NULL, `note` TEXT NOT NULL)",
            "CREATE TABLE IF NOT EXISTS `saving_labels` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `auto` INTEGER NOT NULL, `amount` INTEGER NOT NULL, `every` INTEGER NOT NULL, `startDay` INTEGER NOT NULL)",
            "CREATE TABLE IF NOT EXISTS `saving_items` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `labelId` INTEGER NOT NULL, `day` INTEGER NOT NULL, `amount` INTEGER NOT NULL, `note` TEXT NOT NULL, FOREIGN KEY(`labelId`) REFERENCES `saving_labels`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
            "CREATE INDEX IF NOT EXISTS `index_saving_items_labelId` ON `saving_items` (`labelId`)",
            "CREATE TABLE IF NOT EXISTS `invest_plans` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `type` INTEGER NOT NULL, `name` TEXT NOT NULL, `createdAt` INTEGER NOT NULL)",
            "CREATE TABLE IF NOT EXISTS `invest_ticks` (`planId` INTEGER NOT NULL, `step` INTEGER NOT NULL, `doneAt` INTEGER NOT NULL, PRIMARY KEY(`planId`, `step`), FOREIGN KEY(`planId`) REFERENCES `invest_plans`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )"
        ).forEach { db.execSQL(it) }
    }
}
