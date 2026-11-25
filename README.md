# Ludo Offline

Premium native Android app with two classic pass-and-play board games — **Ludo** and **Snakes & Ladders** — for 2, 3 or 4 friends on one phone. **100% offline**: no internet permission, no accounts, no backend, no ads.

- Kotlin + Jetpack Compose, custom Canvas boards, minSdk 26, targetSdk 36
- Application ID: `com.ludooffline.app` • Version 1.1.0 (code 2)

## Features
- Home screen in the brief's palette (Deep Green #183C3A, Warm Ivory #F5F3EC, Soft Gold #E8A45B, Coral #E66B60, Blue #5595D6); traditional colourful boards
- Player selection: 2/3/4 players, optional custom names, colour indicators
- **Ludo**: full rules — six to leave the yard, extra turn on six / capture / reaching home, captures except on the 8 safe squares (0, 8, 13, 21, 26, 34, 39, 47), home columns, exact roll to finish, three consecutive sixes forfeit the turn, square-by-square token animation, highlighted movable tokens
- **Snakes & Ladders**: 100 squares, 9 ladders, 10 snakes, exact roll for square 100 (overshoot = stay), six = extra turn, staged land-then-slide/climb animation
- 15 original synthesized sound effects (SoundPool) + 2 original looping music tracks (MediaPlayer), all generated for this app and bundled in `res/raw` — see `docs/AUDIO.md`. Audio focus respected; music ducks during victory
- Settings: SFX on/off, music on/off, master volume, vibration on/off (DataStore)
- Haptics on dice roll, capture and win (disable-able)
- Auto save & resume: the unfinished game (type, names, positions, turn) is stored in DataStore after every move; Home offers Resume / Discard
- Pause menu: Resume / Restart / Home, with confirmation before restart or leaving
- Winner screen with celebration particles, Play Again and Home

## Build
Open in Android Studio and run, or:

```powershell
.\\gradlew.bat :app:assembleDebug
.\\gradlew.bat :app:testDebugUnitTest
```

To generate a release bundle, configure signing first (see `docs/PLAY_RELEASE.md`):

```powershell
.\\gradlew.bat :app:bundleRelease
```

## Tests
Game logic lives in pure-Kotlin engines (`ludo/LudoEngine.kt`, `snakes/SnakesEngine.kt`) with 23 JUnit tests covering core rules, turns, board geometry and save/restore.

## Project status
Version 1.1.0 source baseline. The local Windows/Android Studio build and emulator checks are tracked separately from the Muse AI report in `docs/TEST_REPORT.md`.
