package com.cybercore.mpesajournal.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cybercore.mpesajournal.viewmodel.JournalViewModel
import java.text.NumberFormat
import java.util.Locale

private val palette = listOf(
    Color(0xFFEF5350), Color(0xFF42A5F5), Color(0xFF66BB6A), Color(0xFFFFA726),
    Color(0xFFAB47BC), Color(0xFF26C6DA), Color(0xFFD4E157), Color(0xFF8D6E63)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SummaryScreen(viewModel: JournalViewModel, onBack: () -> Unit) {
    val spendByCategory by viewModel.spendByCategory.collectAsState()
    val totalSpend by viewModel.totalSpendThisMonth.collectAsState()
    val totalReceived by viewModel.totalReceivedThisMonth.collectAsState()
    val currency = NumberFormat.getNumberInstance(Locale("en", "KE"))

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("This Month's Summary") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                SummaryCard("Spent", totalSpend ?: 0.0, currency, Color(0xFFEF5350))
                SummaryCard("Received", totalReceived ?: 0.0, currency, Color(0xFF66BB6A))
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Spend by Category", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            val maxVal = spendByCategory.maxOfOrNull { it.total } ?: 1.0
            spendByCategory.forEachIndexed { index, item ->
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(item.category)
                        Text("Ksh ${currency.format(item.total)}")
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction = (item.total / maxVal).toFloat().coerceIn(0.02f, 1f))
                            .height(10.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(palette[index % palette.size])
                    )
                }
            }

            if (spendByCategory.isEmpty()) {
                Text("No spending recorded yet this month.")
            }
        }
    }
}

@Composable
fun SummaryCard(label: String, amount: Double, currency: NumberFormat, color: Color) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(16.dp)
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text("Ksh ${currency.format(amount)}", style = MaterialTheme.typography.titleLarge, color = color, fontWeight = FontWeight.Bold)
    }
}
