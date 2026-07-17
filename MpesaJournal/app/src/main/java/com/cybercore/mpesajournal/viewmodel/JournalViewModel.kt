package com.cybercore.mpesajournal.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.cybercore.mpesajournal.data.AppDatabase
import com.cybercore.mpesajournal.data.CategoryTotal
import com.cybercore.mpesajournal.data.Transaction
import com.cybercore.mpesajournal.repository.TransactionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

val DEFAULT_CATEGORIES = listOf(
    "Uncategorized", "Food & Groceries", "Transport", "Rent & Bills",
    "School Fees & Supplies", "Airtime & Data", "Entertainment",
    "Savings", "Fuliza Charges", "Cash Withdrawal", "Income", "Other"
)

class JournalViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TransactionRepository

    val transactions: StateFlow<List<Transaction>>
    val spendByCategory: StateFlow<List<CategoryTotal>>
    val totalSpendThisMonth: StateFlow<Double?>
    val totalReceivedThisMonth: StateFlow<Double?>

    init {
        val dao = AppDatabase.getInstance(application).transactionDao()
        repository = TransactionRepository(dao)

        transactions = repository.allTransactions
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        val (start, end) = currentMonthRange()
        spendByCategory = repository.spendByCategory(start, end)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        totalSpendThisMonth = repository.totalSpend(start, end)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
        totalReceivedThisMonth = repository.totalReceived(start, end)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    }

    fun updateCategory(transaction: Transaction, newCategory: String) {
        viewModelScope.launch {
            repository.updateTransaction(transaction.copy(category = newCategory))
        }
    }

    fun updateNote(transaction: Transaction, note: String) {
        viewModelScope.launch {
            repository.updateTransaction(transaction.copy(note = note))
        }
    }

    private fun currentMonthRange(): Pair<Long, Long> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0)
        val start = cal.timeInMillis
        cal.add(Calendar.MONTH, 1)
        val end = cal.timeInMillis
        return start to end
    }
}
