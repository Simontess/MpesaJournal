package com.cybercore.mpesajournal.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE) // IGNORE = de-dupe by mpesaCode
    suspend fun insert(transaction: Transaction): Long

    @Update
    suspend fun update(transaction: Transaction)

    @Query("SELECT * FROM transactions ORDER BY timestampMillis DESC")
    fun getAll(): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE category = :category ORDER BY timestampMillis DESC")
    fun getByCategory(category: String): Flow<List<Transaction>>

    @Query("SELECT DISTINCT category FROM transactions")
    fun getCategories(): Flow<List<String>>

    @Query("""
        SELECT category, SUM(amount) as total FROM transactions
        WHERE type IN ('SENT','PAID_TILL','PAID_PAYBILL','WITHDRAW','AIRTIME')
        AND timestampMillis BETWEEN :start AND :end
        GROUP BY category
        ORDER BY total DESC
    """)
    fun getSpendByCategory(start: Long, end: Long): Flow<List<CategoryTotal>>

    @Query("""
        SELECT SUM(amount) FROM transactions
        WHERE type IN ('SENT','PAID_TILL','PAID_PAYBILL','WITHDRAW','AIRTIME')
        AND timestampMillis BETWEEN :start AND :end
    """)
    fun getTotalSpend(start: Long, end: Long): Flow<Double?>

    @Query("""
        SELECT SUM(amount) FROM transactions
        WHERE type = 'RECEIVED'
        AND timestampMillis BETWEEN :start AND :end
    """)
    fun getTotalReceived(start: Long, end: Long): Flow<Double?>

    @Query("SELECT COUNT(*) FROM transactions WHERE mpesaCode = :code")
    suspend fun exists(code: String): Int
}

data class CategoryTotal(val category: String, val total: Double)
