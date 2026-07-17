package com.cybercore.mpesajournal.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cybercore.mpesajournal.data.Transaction
import com.cybercore.mpesajournal.data.TransactionType
import com.cybercore.mpesajournal.viewmodel.DEFAULT_CATEGORIES
import com.cybercore.mpesajournal.viewmodel.JournalViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalScreen(viewModel: JournalViewModel, onOpenSummary: () -> Unit) {
    val transactions by viewModel.transactions.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("M-Pesa Journal") },
                actions = {
                    IconButton(onClick = onOpenSummary) {
                        Icon(Icons.Default.BarChart, contentDescription = "Summary")
                    }
                }
            )
        }
    ) { padding ->
        if (transactions.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text(
                    "No transactions yet.\nThey'll appear here automatically as soon as you send, receive, pay, or withdraw M-Pesa.",
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.padding(32.dp)
                )
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
                items(transactions, key = { it.mpesaCode }) { txn ->
                    TransactionRow(
                        transaction = txn,
                        onCategoryChange = { newCat -> viewModel.updateCategory(txn, newCat) }
                    )
                    Divider()
                }
            }
        }
    }
}

@Composable
fun TransactionRow(transaction: Transaction, onCategoryChange: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val currency = NumberFormat.getNumberInstance(Locale("en", "KE"))
    val dateFmt = remember { SimpleDateFormat("d MMM, h:mm a", Locale.getDefault()) }

    val isOutflow = transaction.type in setOf(
        TransactionType.SENT, TransactionType.PAID_TILL, TransactionType.PAID_PAYBILL,
        TransactionType.WITHDRAW, TransactionType.AIRTIME, TransactionType.FULIZA
    )

    Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(transaction.counterparty, fontWeight = FontWeight.Medium)
            Text(
                dateFmt.format(Date(transaction.timestampMillis)),
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(modifier = Modifier.height(4.dp))
            AssistChip(
                onClick = { expanded = true },
                label = { Text(transaction.category) }
            )
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                DEFAULT_CATEGORIES.forEach { cat ->
                    DropdownMenuItem(
                        text = { Text(cat) },
                        onClick = { onCategoryChange(cat); expanded = false }
                    )
                }
            }
        }
        Text(
            text = (if (isOutflow) "- " else "+ ") + "Ksh ${currency.format(transaction.amount)}",
            fontWeight = FontWeight.Bold,
            color = if (isOutflow) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
        )
    }
}
