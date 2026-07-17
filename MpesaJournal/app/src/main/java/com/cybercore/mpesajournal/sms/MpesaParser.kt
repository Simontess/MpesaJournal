package com.cybercore.mpesajournal.sms

import com.cybercore.mpesajournal.data.Transaction
import com.cybercore.mpesajournal.data.TransactionType
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/**
 * Parses Safaricom M-Pesa confirmation SMS into a Transaction.
 * Handles the standard message shapes as of 2026. Safaricom occasionally tweaks
 * wording, so unmatched messages fall back to TYPE=UNKNOWN with the raw SMS kept
 * intact so the user can categorize/fix it manually in the app rather than lose it.
 */
object MpesaParser {

    private val CODE_REGEX = Regex("""^([A-Z0-9]{9,10})\s+Confirmed""", RegexOption.IGNORE_CASE)
    private val AMOUNT_REGEX = Regex("""Ksh\s?([\d,]+\.\d{2})""", RegexOption.IGNORE_CASE)
    private val BALANCE_REGEX = Regex("""balance is Ksh\s?([\d,]+\.\d{2})""", RegexOption.IGNORE_CASE)
    private val COST_REGEX = Regex("""[Tt]ransaction cost,?\s?Ksh\s?([\d,]+\.\d{2})""")
    private val DATE_REGEX = Regex("""on (\d{1,2}/\d{1,2}/\d{2,4}) at (\d{1,2}:\d{2}\s?[AP]M)""", RegexOption.IGNORE_CASE)

    fun isMpesaMessage(sender: String, body: String): Boolean {
        val senderLooksRight = sender.contains("MPESA", ignoreCase = true) ||
            sender.contains("M-PESA", ignoreCase = true)
        val bodyLooksRight = body.contains("Confirmed", ignoreCase = true) &&
            body.contains("M-PESA", ignoreCase = true)
        return senderLooksRight || bodyLooksRight
    }

    fun parse(body: String): Transaction? {
        val codeMatch = CODE_REGEX.find(body) ?: Regex("""^([A-Z0-9]{9,10})""").find(body)
        val code = codeMatch?.groupValues?.get(1) ?: return null

        val amount = AMOUNT_REGEX.find(body)?.groupValues?.get(1)?.replace(",", "")?.toDoubleOrNull() ?: 0.0
        val balance = BALANCE_REGEX.find(body)?.groupValues?.get(1)?.replace(",", "")?.toDoubleOrNull()
        val cost = COST_REGEX.find(body)?.groupValues?.get(1)?.replace(",", "")?.toDoubleOrNull() ?: 0.0
        val timestamp = parseDate(body) ?: System.currentTimeMillis()

        val (type, counterparty, account) = classify(body)

        return Transaction(
            mpesaCode = code,
            type = type,
            amount = amount,
            counterparty = counterparty,
            account = account,
            transactionCost = cost,
            balanceAfter = balance,
            timestampMillis = timestamp,
            rawSms = body,
            category = defaultCategory(type)
        )
    }

    private fun classify(body: String): Triple<TransactionType, String, String?> {
        val lower = body.lowercase()

        return when {
            lower.contains("you have received") -> {
                val name = Regex("""from ([A-Za-z .'-]+?) (?:\d{9,}|on )""", RegexOption.IGNORE_CASE)
                    .find(body)?.groupValues?.get(1)?.trim() ?: "Unknown sender"
                Triple(TransactionType.RECEIVED, name, null)
            }
            lower.contains("sent to") -> {
                val name = Regex("""sent to ([A-Za-z .'-]+?) (?:\d{9,}|on )""", RegexOption.IGNORE_CASE)
                    .find(body)?.groupValues?.get(1)?.trim() ?: "Unknown recipient"
                Triple(TransactionType.SENT, name, null)
            }
            lower.contains("paid to") && lower.contains("account") -> {
                val name = Regex("""paid to ([A-Za-z0-9 .'-]+?) for account""", RegexOption.IGNORE_CASE)
                    .find(body)?.groupValues?.get(1)?.trim() ?: "Unknown paybill"
                val acct = Regex("""for account\s+([A-Za-z0-9]+)""", RegexOption.IGNORE_CASE)
                    .find(body)?.groupValues?.get(1)
                Triple(TransactionType.PAID_PAYBILL, name, acct)
            }
            lower.contains("paid to") -> {
                val name = Regex("""paid to ([A-Za-z0-9 .'-]+?)\.?\s+on""", RegexOption.IGNORE_CASE)
                    .find(body)?.groupValues?.get(1)?.trim() ?: "Unknown till"
                Triple(TransactionType.PAID_TILL, name, null)
            }
            lower.contains("withdraw") -> {
                val agent = Regex("""from\s+([A-Za-z0-9 .'-]+)\s+New M-PESA""", RegexOption.IGNORE_CASE)
                    .find(body)?.groupValues?.get(1)?.trim() ?: "Agent"
                Triple(TransactionType.WITHDRAW, agent, null)
            }
            lower.contains("airtime") -> Triple(TransactionType.AIRTIME, "Airtime purchase", null)
            lower.contains("fuliza") -> Triple(TransactionType.FULIZA, "Fuliza M-PESA", null)
            lower.contains("deposit") -> Triple(TransactionType.DEPOSIT, "Deposit", null)
            else -> Triple(TransactionType.UNKNOWN, "Unrecognized transaction", null)
        }
    }

    private fun defaultCategory(type: TransactionType): String = when (type) {
        TransactionType.RECEIVED -> "Income"
        TransactionType.WITHDRAW -> "Cash Withdrawal"
        TransactionType.AIRTIME -> "Airtime & Data"
        TransactionType.FULIZA -> "Fuliza Charges"
        TransactionType.DEPOSIT -> "Deposit"
        else -> "Uncategorized"
    }

    private fun parseDate(body: String): Long? {
        val match = DATE_REGEX.find(body) ?: return null
        val datePart = match.groupValues[1]   // e.g. 17/7/26
        val timePart = match.groupValues[2]   // e.g. 2:30 PM
        val formats = listOf("d/M/yy h:mm a", "d/M/yyyy h:mm a")
        for (fmt in formats) {
            try {
                val sdf = SimpleDateFormat(fmt, Locale.ENGLISH)
                sdf.timeZone = TimeZone.getTimeZone("Africa/Nairobi")
                val date = sdf.parse("$datePart $timePart")
                if (date != null) return date.time
            } catch (_: Exception) { /* try next format */ }
        }
        return null
    }
}
