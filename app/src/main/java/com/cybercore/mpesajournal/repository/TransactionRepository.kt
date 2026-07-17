package com.cybercore.mpesajournal.repository

import com.cybercore.mpesajournal.data.CategoryTotal
import com.cybercore.mpesajournal.data.Transaction
import com.cybercore.mpesajournal.data.TransactionDao
import kotlinx.coroutines.flow.Flow

class TransactionRepository(private val dao: TransactionDao) {

    val allTransactions: Flow<List<Transaction>> = dao.getAll()
    val categories: Flow<List<String>> = dao.getCategories()

    suspend fun logTransaction(transaction: Transaction): Boolean {
        if (dao.exists(transaction.mpesaCode) > 0) return false // already logged, avoid duplicates
        dao.insert(transaction)
        return true
    }

    suspend fun updateTransaction(transaction: Transaction) = dao.update(transaction)

    fun spendByCategory(start: Long, end: Long): Flow<List<CategoryTotal>> =
        dao.getSpendByCategory(start, end)

    fun totalSpend(start: Long, end: Long): Flow<Double?> = dao.getTotalSpend(start, end)

    fun totalReceived(start: Long, end: Long): Flow<Double?> = dao.getTotalReceived(start, end)
}
