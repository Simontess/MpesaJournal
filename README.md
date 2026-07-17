# M-Pesa Journal (Android)

An Android app that automatically logs your M-Pesa transactions into a journal
the instant Safaricom sends you the confirmation SMS — no manual entry needed.

## How the "auto-sync" actually works

Safaricom does not give individual customers a live API feed of their own
M-Pesa transactions (that's only available to registered businesses via the
Daraja API, for paybill/till accounts). What this app does instead is read
the confirmation SMS Safaricom already sends you for every transaction —
sent, received, paid to till/paybill, withdrawn, airtime, Fuliza — and parses
it automatically the moment it arrives. From your side, it behaves exactly
like automatic syncing.

## Project structure

```
MpesaJournal/
  app/src/main/java/com/cybercore/mpesajournal/
    data/            Room entity, DAO, database
    sms/             SmsReceiver (listens for SMS) + MpesaParser (regex parsing)
    repository/       TransactionRepository
    viewmodel/        JournalViewModel
    ui/               JournalScreen, SummaryScreen (Jetpack Compose)
    MainActivity.kt   Permission handling + navigation
```

## Setup

1. Install **Android Studio** (Koala or newer).
2. Open the `MpesaJournal` folder as a project — Android Studio will
   generate the Gradle wrapper automatically on first sync.
3. Let Gradle sync and download dependencies (needs internet).
4. Connect a physical Android phone (SMS reading does not work on the
   emulator unless you manually inject fake SMS) with USB debugging on,
   or use `adb` over Wi-Fi.
5. Run the app. On first launch it will ask for **SMS permission** —
   accept it, since that's what lets it detect M-Pesa messages.

## Testing without waiting for a real transaction

You can simulate an M-Pesa SMS arriving using `adb`:

```bash
adb emu sms send MPESA "QFH2AB3CD1 Confirmed. Ksh500.00 sent to JOHN DOE 0712345678 on 18/7/26 at 2:30 PM. New M-PESA balance is Ksh1,234.00. Transaction cost, Ksh7.00."
```

(This works on the emulator specifically — `emu sms send` is an emulator
console command, not available on real hardware.) On a real device, the
easiest test is to send yourself a small amount of real M-Pesa money and
watch it appear in the journal within a second or two.

## What's included

- Automatic parsing for: sent, received, paid to till, paid to paybill
  (with account number), withdrawal, airtime purchase, Fuliza, deposit.
- Duplicate protection — each M-Pesa transaction code is unique, so the
  same SMS can never be logged twice even if the receiver fires more than
  once.
- Manual re-categorization of any transaction (Food, Transport, Rent,
  Fees, etc.) since M-Pesa itself has no concept of "why" you spent money.
- A monthly summary screen: total spent, total received, and a
  category breakdown bar chart.
- Fully offline — everything is stored locally in a Room/SQLite database
  on your phone. Nothing is sent to any server.

## Things worth knowing before you extend this

- **SMS format drift**: Safaricom occasionally tweaks wording slightly.
  Any message that doesn't match a known pattern is stored as `UNKNOWN`
  with the raw SMS text kept, so you can still see and manually
  categorize it rather than silently losing data — worth checking the
  Uncategorized bucket occasionally and adjusting `MpesaParser.kt`
  patterns if you notice one not being classified correctly.
- **Runtime permission**: `RECEIVE_SMS`/`READ_SMS` are "dangerous"
  permissions — the user must grant them explicitly at runtime (handled
  in `MainActivity.kt` already via Accompanist Permissions).
- **Play Store distribution**: if you ever want to publish this on the
  Play Store, apps requesting SMS permissions face extra review
  (Google restricts SMS-reading apps to a small set of approved
  categories like default SMS/dialer apps). For personal use — sideloading
  the APK on your own phone — this restriction doesn't apply.
- **Backup**: since it's local-only, consider periodically exporting
  the Room DB or adding a CSV export feature if you want a backup off
  the phone.

## Possible next steps

- Add a CSV/PDF export of the monthly summary.
- Add budget limits per category with notifications when exceeded.
- Add a search/filter bar on the journal screen.
- Sync across devices via Firebase if you ever want cloud backup
  (would need to weigh that against the "fully offline/private" design
  choice above).
