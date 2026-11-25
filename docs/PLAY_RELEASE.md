# Google Play release checklist (yours to run)

1. Android Studio: Build > Generate Signed App Bundle, create/choose the upload keystore
   (keep it backed up outside the repo — never commit it).
2. `gradle :app:bundleRelease` produces the signed AAB with version 1.0.0 (code 1),
   targetSdk 36, minSdk 26. Only permission requested: VIBRATE. No INTERNET permission.
3. Play Console: create app "Ludo Offline", upload the AAB to Internal testing first.
4. Play a full 2-, 3- and 4-player game of each mode on a real device; check resume by
   killing the app mid-game; check settings persistence.
5. Store listing: short description "Classic Ludo & Snakes and Ladders — 2–4 friends,
   one phone, 100% offline." Category: Board games. No data collected (declare: no data
   shared, no data collected — the app stores everything locally).
6. Promote Internal testing > Closed > Production after the device pass.
