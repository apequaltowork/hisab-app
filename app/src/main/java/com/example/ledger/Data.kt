package com.example.ledger

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "persons", indices = [Index(value = ["name"], unique = true)])
data class Person(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String
)

@Entity(
    tableName = "transactions",
    foreignKeys = [ForeignKey(
        entity = Person::class,
        parentColumns = ["id"],
        childColumns = ["personId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("personId")]
)
data class Txn(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val personId: Long,
    val amount: Double,
    val isCredit: Boolean,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class PersonBalance(val id: Long, val name: String, val balance: Double)

@Dao
interface LedgerDao {
    // Credit adds to balance, Debit subtracts.
    // balance > 0 => I need to pay them, balance < 0 => I will get from them.
    @Query(
        """SELECT p.id AS id, p.name AS name,
           COALESCE(SUM(CASE WHEN t.isCredit = 1 THEN t.amount ELSE -t.amount END), 0) AS balance
           FROM persons p LEFT JOIN transactions t ON t.personId = p.id
           GROUP BY p.id ORDER BY p.name COLLATE NOCASE"""
    )
    fun balances(): Flow<List<PersonBalance>>

    @Query("SELECT * FROM persons ORDER BY name COLLATE NOCASE")
    fun persons(): Flow<List<Person>>

    @Query("SELECT id FROM persons WHERE name = :name COLLATE NOCASE LIMIT 1")
    suspend fun findId(name: String): Long?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPerson(p: Person): Long

    @Insert
    suspend fun insertTxn(t: Txn)

    @Delete
    suspend fun deleteTxn(t: Txn)

    @Query("DELETE FROM persons WHERE id = :id")
    suspend fun deletePerson(id: Long)

    @Query("SELECT * FROM transactions WHERE personId = :id ORDER BY createdAt DESC, id DESC")
    fun txns(id: Long): Flow<List<Txn>>
}

@Database(entities = [Person::class, Txn::class], version = 1, exportSchema = false)
abstract class AppDb : RoomDatabase() {
    abstract fun dao(): LedgerDao

    companion object {
        @Volatile private var instance: AppDb? = null
        fun get(context: Context): AppDb = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, AppDb::class.java, "hisab.db")
                .build().also { instance = it }
        }
    }
}
