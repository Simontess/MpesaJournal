package com.cybercore.mpesajournal.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.cybercore.mpesajournal.data.AppDatabase
import com.cybercore.mpesajournal.repository.TransactionRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Fires the instant a new SMS arrives on the device. If it's a genuine M-Pesa
 * confirmation message, it's parsed and written straight into the journal —
 * no user action required. This is what gives "sync to my M-Pesa number"
 * behaviour without needing a business API, since it reads the same
 * confirmation SMS Safaricom already sends you.
 */
class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        for (sms in messages) {
            val sender = sms.originatingAddress ?: continue
            val body = sms.messageBody ?: continue

            if (MpesaParser.isMpesaMessage(sender, body)) {
                val transaction = MpesaParser.parse(body) ?: continue
                val dao = AppDatabase.getInstance(context).transactionDao()
                val repo = TransactionRepository(dao)

                // Use goAsync() so the receiver isn't killed before the coroutine finishes
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        repo.logTransaction(transaction)
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }
}
