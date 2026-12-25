# Hishab Pro Android MVP

Bilingual (Bangla/English), offline-first Android WebView starter.

## Included
- Sales, expenses and customer-wise dues
- Customer payments reduce outstanding balances
- Product list with quantity and price
- Sales/expenses/dues/net summary
- Manual JSON backup export and restore
- Android system file picker for saving/restoring backups
- Optional daily background backup to a folder selected by the user (choose Google Drive if it appears in Android's folder picker)
- Local data storage

## Backup notes
- In the Backup tab, choose **Enable daily auto backup** and select a Google Drive folder (if available) or another provider/folder.
- Android WorkManager attempts a daily update; exact execution time is controlled by Android and may be delayed by battery/network policies.
- This uses Android's Storage Access Framework and the selected document provider; it is not Google Drive API sync and does not require embedding Google credentials.
- Also make a manual backup periodically. Keep a copy outside the phone.
- Restoring imports a previously exported JSON backup and replaces current local app data after confirmation.

## Build APK
1. Install Android Studio on a computer.
2. Open this folder in Android Studio.
3. Allow Gradle sync and install Android SDK Platform 35 if prompted.
4. Select Build > Build Bundle(s) / APK(s) > Build APK(s).

Package: `com.hishabpro.app`
Minimum Android: 6.0 (API 23)

## Limitations
- This is an MVP, not a full Hishabee replacement.
- Local data may be erased on uninstall; ensure the automatic backup folder is selected and verify the backup file exists.
- Automatic backup depends on Android's WorkManager scheduling and the selected storage provider.
- Login/multi-user, barcode scanning, thermal printer, advanced inventory, supplier ledger and tax/accounting reports are future enhancements.
