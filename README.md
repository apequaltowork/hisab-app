# Nano Hisab

Kotlin + Jetpack Compose + Room. Offline, no account, no internet permission.

## Features in this version
- People with credit / debit entries and a note (tap an entry to edit, delete with undo)
- Dashboard totals, People tab and Trips tab, search-free and fast
- Trips: add expenses (amount, note, who paid, who shares). "Who paid?" is asked in step 1 and can
  be anyone, even someone who does not share the expense. Per-expense people can be removed
  (kept greyed out with a "Removed on" note) and added back; amount, note and payer are editable
- Equal split in whole paise, left-over paise go to the payer
- Trip totals flow into each person's total on the dashboard
- Archive: trips (read-only) and people with a zero balance (automatic)
- Share a trip summary as a WhatsApp-ready text
- Settings: language (English by default, Gujarati, Hindi), 6 colour themes,
  System / Light / Dark, Hide amounts, your name for summaries
- My pocket: monthly amount, expenses, where you spend most, month and year report
- My savings: labels you fill in yourself, or automatic daily/weekly/monthly ones with a saved switch
- My investments: plans from a fixed list (first: 365-day challenge, ₹1 to ₹365)
- Backup and restore to a file (Google Drive, phone storage), undo for the last restore, CSV export.
  Uses the system file picker, so there is still no internet permission
- Transitions: pages slide in and out, totals count up, the tab highlight glides, list rows fade
  and slide when added or deleted. All of them switch off when the phone's animations are off.
- All app text lives in `Strings.kt` (one set per language; a missing translation fails the build)

## Get the APK (no Android Studio needed)
1. Create an empty GitHub repo and push this folder to it (branch `main`).
2. Open the repo's **Actions** tab -> "Build APK" -> wait ~5 minutes.
3. Open the finished run -> **Artifacts** -> download `hisab-apk` -> unzip -> `app-debug.apk`.
4. Copy it to your phone and install (allow "install unknown apps").

## Or build locally
Open this folder in Android Studio (latest stable), let it sync, then
Build -> Build APK(s). Output: app/build/outputs/apk/debug/app-debug.apk

## Sign convention
balance > 0  -> you need to pay that person
balance < 0  -> you will get money from that person
Credit adds to the balance, Debit subtracts. Change the wording in `statusText` (Components.kt).

## Signing (needed for updates to install over the old version)
Repo secrets `SIGNING_KEY_BASE64` (PKCS12 file, alias `hisab`) and `SIGNING_PASSWORD` hold the permanent key.
Without them the build artifact is named TEST-ONLY: do not install it, it can never be updated.
Never lose or change the key.
