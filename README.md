# Ludo Offline

Premium native Android app with two classic pass-and-play board games — **Ludo** and
**Snakes & Ladders** — for 2, 3 or 4 friends on one phone. **Offline gameplay**: game rules and saves run locally; optional AdMob ads require internet. No account or game backend is required.

- Kotlin + Jetpack Compose, custom Canvas boards, minSdk 26, targetSdk 36
- Application ID: `com.ludooffline.app` • Version 1.1.1 (code 3)

## Features
- Home screen in the brief's palette (Deep Green #183C3A, Warm Ivory #F5F3EC, Soft Gold
  #E8A45B, Coral #E66B60, Blue #5595D6); traditional colourful boards
- Player selection: 2/3/4 players, optional custom names, colour indicators
- **Ludo**: full rules — six to leave the yard, extra turn on six / capture / reaching home,
  captures except on the 8 safe squares (0, 8, 13, 21, 26, 34, 39, 47), home columns,
  exact roll to finish, three consecutive sixes forfeit the turn, square-by-square
  token animation, highlighted movable tokens
- **Snakes & Ladders**: 100 squares, 9 ladders, 10 snakes, exact roll for square 100
  (overshoot = stay), six = extra turn, staged land-then-slide/climb animation
- AdMob monetization: adaptive banner on the home screen only; frequency-capped interstitials at completed-game transitions (debug builds use Google's test ad units)
- 15 original synthesized sound effects (SoundPool) + 2 original looping music tracks
  (MediaPlayer), all generated for this app and bundled in `res/raw` — see
  `docs/AUDIO.md`. Audio focus respected; music ducks during victory
- Settings: SFX on/off, music on/off, master volume, vibration on/off (DataStore)
- Haptics on dice roll, capture and win (disable-able)
- Auto save & resume: the unfinished game (type, names, positions, turn) is stored in
  DataStore after every move; Home offers Resume / Discard
- Pause menu: Resume / Restart / Home, with confirmation before restart or leaving
- Winner screen with celebration particles, Play Again and Home

## Build
Open in Android Studio (Ladybug+) and run, or:

```
gradle :app:assembleDebug        # debug APK
gradle :app:bundleRelease        # release AAB (configure signing first, see docs/PLAY_RELEASE.md)
gradle :app:testDebugUnitTest    # 23 engine unit tests
```

## Tests
Game logic lives in pure-Kotlin engines (`ludo/LudoEngine.kt`, `snakes/SnakesEngine.kt`)
with 23 JUnit tests covering leaving the yard, captures, safe squares, exact finish,
extra turns, ladders, snakes, overshoot, wins, turn rotation for 2–4 players, board
geometry and save/restore round-trips.
