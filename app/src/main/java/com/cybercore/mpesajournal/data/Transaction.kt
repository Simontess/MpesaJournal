package com.cybercore.mpesajournal.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TransactionType {
    SENT,        // sent to a person
    RECEIVED,    // received from a person
    PAID_TILL,   // buy goods
    PAID_PAYBILL,
    WITHDRAW,
    DEPOSIT,
    AIRTIME,
    FULIZA,
    UNKNOWN
}

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey val mpesaCode: String,   // e.g. QFH2XXXXX - unique, prevents duplicate logging
    val type: TransactionType,
    val amount: Double,
    val counterparty: String,            // person / till / paybill name
    val account: String? = null,         // paybill account number, if any
    val transactionCost: Double = 0.0,
    val balanceAfter: Double? = null,
    val timestampMillis: Long,           // parsed date/time of the transaction
    val rawSms: String,                  // original SMS body, kept for auditing/re-parsing
    val category: String = "Uncategorized",
    val note: String = "",
    val loggedAtMillis: Long = System.currentTimeMillis()
)
