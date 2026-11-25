package com.ludooffline.app
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.lifecycle.lifecycleScope
import com.ludooffline.app.audio.*
import com.ludooffline.app.ads.AdsManager
import com.ludooffline.app.data.Stores
import com.ludooffline.app.ludo.*
import com.ludooffline.app.model.*
import com.ludooffline.app.snakes.*
import com.ludooffline.app.theme.LudoOfflineTheme
import com.ludooffline.app.ui.*
import kotlinx.coroutines.launch

private sealed interface Screen {
    data object Home : Screen
    data object Settings : Screen
    data class Select(val game: GameType) : Screen
    data class PlayLudo(val names: List<String>, val restored: LudoState?) : Screen
    data class PlaySnakes(val names: List<String>, val restored: SnakesState?) : Screen
}

class MainActivity : ComponentActivity() {
    private lateinit var sound: SoundManager
    private lateinit var music: MusicManager
    private lateinit var haptics: Haptics
    private lateinit var stores: Stores
    private lateinit var adsManager: AdsManager
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        stores = Stores(this)
        adsManager = AdsManager(this)
        sound = SoundManager(this); music = MusicManager(this); haptics = Haptics(this)
        setContent {
            LudoOfflineTheme {
                var screen by remember { mutableStateOf<Screen>(Screen.Home) }
                var settings by remember { mutableStateOf(AppSettings()) }
                var saveJson by remember { mutableStateOf<String?>(null) }
                var saveLoaded by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) {
                    stores.settings.collect { s -> settings = s; sound.settings = s; music.settings = s; haptics.enabled = s.vibrationOn; music.applySettings() }
                }
                LaunchedEffect(Unit) { stores.saveFlow().collect { saveJson = it; saveLoaded = true } }
                val savedType = when { saveJson?.contains("\"SNAKES\"") == true -> GameType.SNAKES; saveJson != null -> GameType.LUDO; else -> null }
                when (val sc = screen) {
                    is Screen.Home -> HomeScreen(
                        hasSave = saveLoaded && saveJson != null,
                        savedGameLabel = if (savedType == GameType.SNAKES) "Snakes & Ladders in progress" else "Ludo game in progress",
                        onPlayLudo = { sound.play("select"); screen = Screen.Select(GameType.LUDO) },
                        onPlaySnakes = { sound.play("select"); screen = Screen.Select(GameType.SNAKES) },
                        onResume = {
                            val j = saveJson ?: return@HomeScreen
                            screen = if (savedType == GameType.SNAKES) {
                                val st = SnakesEngine.fromJson(j); if (st == null) Screen.Home else Screen.PlaySnakes(st.playerNames, st)
                            } else { val st = LudoEngine.fromJson(j); if (st == null) Screen.Home else Screen.PlayLudo(st.playerNames, st) }
                        },
                        onDiscardSave = { lifecycleScope.launch { stores.saveGame(null) } },
                        onSettings = { sound.play("tap"); screen = Screen.Settings },
                        onOpen = { sound.play("home"); music.play(R.raw.music_home) })
                    is Screen.Settings -> SettingsScreen(settings, onChange = { s -> settings = s; lifecycleScope.launch { stores.setSettings(s) } },
                        onBack = { sound.play("tap"); music.play(R.raw.music_home); screen = Screen.Home })
                    is Screen.Select -> PlayerSelectionScreen(sc.game, onBack = { screen = Screen.Home },
                        onStart = { names -> sound.play("select")
                            screen = if (sc.game == GameType.LUDO) Screen.PlayLudo(names, null) else Screen.PlaySnakes(names, null) })
                    is Screen.PlayLudo -> LudoScreen(sc.names, sc.restored, sound, music, haptics,
                        onSave = { j -> lifecycleScope.launch { stores.saveGame(j) } },
                        onExit = { music.play(R.raw.music_home); screen = Screen.Home },
                        onGameCompleted = { continueAction -> adsManager.runAfterCompletedGame(continueAction) })
                    is Screen.PlaySnakes -> SnakesScreen(sc.names, sc.restored, sound, music, haptics,
                        onSave = { j -> lifecycleScope.launch { stores.saveGame(j) } },
                        onExit = { music.play(R.raw.music_home); screen = Screen.Home },
                        onGameCompleted = { continueAction -> adsManager.runAfterCompletedGame(continueAction) })
                }
            }
        }
    }
    override fun onPause() { super.onPause(); music.stop() }
    override fun onDestroy() { sound.release(); music.release(); super.onDestroy() }
}
