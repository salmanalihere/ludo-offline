# Test report — Ludo Offline 1.0.0

## Executed here (Linux VM, JDK 17 / Kotlin 2.0.20 / JUnit 4.13.2)
- LudoEngineTest: **13/13 PASS** — six to leave yard, yard exit + extra turn, movement and
  turn passing, capture to yard, safe-square protection (incl. start squares), exact roll
  to finish, home column, win detection, pass rotation, 2/3/4 players, save JSON
  round-trip, start offsets.
- SnakesEngineTest: **10/10 PASS** — ladder climb, snake slide, overshoot stays at 97,
  exact-roll win, ladder 80→100 win, six = extra turn, 4-player rotation, save JSON
  round-trip, board geometry (1 bottom-left, 100 top-left, boustrophedon rows),
  all snakes descend / all ladders ascend.
- Static checks PASS: every R.raw reference has a bundled WAV (17 files), no
  TODO/placeholder, braces/parens balanced in all 13 Kotlin files, manifest requests
  only VIBRATE (no INTERNET permission).

## NOT run here — blocked, not claimed
- Gradle build / APK / AAB: Gradle cannot start in this VM ("Could not receive a message
  from the daemon", with and without --no-daemon — the same loopback restriction recorded
  for earlier Android projects). The Compose UI sources are therefore **not compile-verified**.
- No emulator or device test.

## Yours before release (Android Studio, Windows)
1. Open the project, let Gradle sync (downloads AGP/Compose deps), fix any compile errors.
2. Run :app:testDebugUnitTest — expect the same 23 tests green.
3. Play full 2/3/4-player games of both modes; kill the app mid-game and resume;
   toggle every setting and restart to confirm persistence.
4. Generate the signed AAB per docs/PLAY_RELEASE.md and upload to Internal testing.

## v1.1.0 UI/UX modernization (2026-11-25)
- Modified UI/animation files ONLY: ui/Common.kt (premium dice, PlayerPanel HUD, winner),
  ui/Screens.kt (home), ludo/LudoBoard.kt, ludo/LudoScreen.kt, snakes/SnakesBoard.kt,
  snakes/SnakesScreen.kt; version bumped to 1.1.0 (code 2) in app/build.gradle.kts.
- Engines, persistence and audio PROVEN unchanged: SHA-256 of LudoEngine.kt,
  SnakesEngine.kt, data/Stores.kt and audio/Audio.kt identical before and after.
- Engine tests re-run from the extracted v1.1.0 ZIP: LudoEngineTest 13/13 +
  SnakesEngineTest 10/10 PASS (same harness as v1.0.0).
- Static checks: braces/parens balanced in all 14 Kotlin files; a conditional
  rememberInfiniteTransition found in review and fixed (transitions hoisted).
- Gradle compile attempted again for v1.1.0: same VM daemon failure as v1.0.0 —
  Compose UI sources remain NOT compile-verified; no APK/AAB claimed.


## AdMob integration (feature/admob-integration)
- Google Mobile Ads SDK dependency: `play-services-ads:25.5.0`.
- App ID registered in manifest; network permissions added for ad delivery.
- Home screen uses an anchored adaptive banner; game screens do not display banners.
- Interstitial is offered only after the user chooses Home or Play Again from a winner screen, no more often than every 3 completed games and with a 5-minute minimum cooldown. If an ad is unavailable, navigation continues immediately.
- Debug builds use Google's official test banner and interstitial unit IDs. Release builds use the real banner unit; the real interstitial unit is intentionally blank until it is created in AdMob and added to `AdConfig.LIVE_INTERSTITIAL_AD_UNIT_ID`.
- Still required: local Gradle build, emulator validation, create the AdMob interstitial unit, and review consent/privacy configuration before release.
