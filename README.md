# Hishab Pro Version 2.0 — Ready Source

This package contains the V2 interface and Android backup integration.
Build with GitHub Actions using `.github/workflows/android.yml`.

Included: 10 navigation menus, dashboard metrics/charts, sales/POS, products, customers, suppliers, transactions, reports, employees, marketing, farming, profile/settings, JSON backup/restore, and Android folder-based scheduled backup.

Important: Android folder-based backup can use a Google Drive folder selected through Android's document picker, but this is not direct Google account API sync.

# Hishab Pro V2 – Android WebView Starter

Offline-first Bengali accounting app starter for retail, fertilizer/pesticide shops and farming.

## Included in this starter
- 10 main navigation areas: Home, Sales, Products, Customers, Suppliers, Transactions, Reports, Employees, Marketing, Settings.
- Dashboard cards for daily sales/profit/expenses, cash/bank, customer receivables, supplier payables, stock value, monthly income/expense, sales comparison, charts, top product and highest-due customer.
- Separate customer directory (name, phone, address), customer due collection and customer-wise balance list.
- Separate supplier directory (name, phone, company/address), supplier purchase bills, partial payments, supplier-wise outstanding balance and payment history entries.
- Product fields for fertilizer/pesticide type, company, unit, stock, cost, selling price, batch and expiry.
- Farming records, employee list, marketing notes, reports, profile and settings sections.
- Manual JSON backup/restore and Android folder-based daily backup integration from the existing project.

## Important accounting notes
- Customer due and supplier payable ledgers are separate.
- The app currently stores data locally on the phone. Back up before uninstalling or changing app signing keys.
- V2.2 improves account-wise cash/bank movement, records farm income in the ledger, reduces stock when a sale description exactly matches a product name, and calculates estimated profit using recorded product cost. It is still a starter build, not a certified accounting system. Test with sample data first. Sales for unmatched product names do not reduce stock or calculate cost of goods sold. Tax, multi-user sync, detailed audit trail, per-person statements/receipt printing, stock purchase automation and full accounting reconciliation still need development before relying on it for formal books.
- Google Drive folder selection through Android's file picker is not the same as direct Google Drive API synchronization.
- Employee attendance/payroll, automatic SMS/WhatsApp, barcode scanning and direct cloud sync are not fully implemented yet.

## Build
Use the GitHub Actions workflow already configured in the repository, or open this project in Android Studio and build a debug APK.


## V2.2 corrections
- Cash and bank balances now use the selected payment account, avoiding double counting between cash and bank.
- Customer due collections paid into bank are counted in bank balance.
- Supplier bill immediate payments can be assigned to cash or bank.
- Farm revenue is posted to the ledger and can be assigned to cash or bank.
- Sales matching an existing product name reduce stock and record estimated cost of goods sold.
- Automatic backup writes a current snapshot before the folder is selected.
