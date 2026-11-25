package com.ludooffline.app.snakes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ludooffline.app.audio.Haptics
import com.ludooffline.app.audio.MusicManager
import com.ludooffline.app.audio.SoundManager
import com.ludooffline.app.model.playerColor
import com.ludooffline.app.theme.*
import com.ludooffline.app.ui.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/** Point along the board's snake wave (cell units), matching SnakesBoard's drawing. */
private fun snakePoint(headSq: Int, tailSq: Int, t: Float): Pair<Float, Float> {
    val a = snakesCell(headSq); val b = snakesCell(tailSq)
    val dx = b.first - a.first; val dy = b.second - a.second
    val len = sqrt(dx * dx + dy * dy).coerceAtLeast(0.001f)
    val wave = sin(t * PI.toFloat() * 3f) * 0.34f * (1f - abs(t - 0.5f))
    return (a.first + dx * t + (-dy / len) * wave) to (a.second + dy * t + (dx / len) * wave)
}

@Composable fun SnakesScreen(names: List<String>, restored: SnakesState?, sound: SoundManager, music: MusicManager, haptics: Haptics,
    onSave: (String?) -> Unit, onExit: () -> Unit, onGameCompleted: ((() -> Unit) -> Unit)) {
    var state by remember { mutableStateOf(restored ?: SnakesEngine.newGame(names)) }
    var display by remember { mutableStateOf(state) }
    var rolling by remember { mutableStateOf(false) }
    var diceShown by remember { mutableStateOf<Int?>(null) }
    var paused by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var override by remember { mutableStateOf<Map<Int, Pair<Float, Float>>>(emptyMap()) }
    var note by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { music.play(com.ludooffline.app.R.raw.music_game) }
    LaunchedEffect(state) { if (state.winner == null) onSave(SnakesEngine.toJson(state)) else onSave(null); if (!busy) display = state }
    LaunchedEffect(state.winner) { if (state.winner != null) { sound.play("win"); sound.play("complete"); haptics.win(); music.duckForCelebration() } }
    if (state.winner != null) {
        WinnerScreen(state.playerNames[state.winner!!], playerColor(state.winner!!),
            onPlayAgain = { onGameCompleted { state = SnakesEngine.newGame(state.playerNames); display = state; diceShown = null } },
            onHome = { onSave(null); onGameCompleted(onExit) })
        return
    }
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(WarmIvory, Color(0xFFEFE9D8))))
        .padding(horizontal = 12.dp, vertical = 10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Snakes & Ladders", style = MaterialTheme.typography.titleLarge, color = DeepGreen, fontWeight = FontWeight.ExtraBold)
            Surface(shape = CircleShape, color = DeepGreen, shadowElevation = 4.dp) {
                IconButton(onClick = { sound.play("pause"); paused = true }) { Icon(Icons.Filled.Pause, "Pause", tint = WarmIvory) }
            }
        }
        Spacer(Modifier.height(8.dp))
        state.playerNames.indices.chunked(2).forEach { rowIdx ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowIdx.forEach { i ->
                    PlayerPanel(state.playerNames[i], playerColor(i), active = i == state.current,
                        status = "Square ${state.positions[i]} • ${state.positions[i]}% there", modifier = Modifier.weight(1f))
                }
                if (rowIdx.size == 1) Spacer(Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
        }
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
            val boardSize = minOf(maxWidth, maxHeight)
            Box(Modifier.size(boardSize)) { SnakesBoard(display, override) }
        }
        Spacer(Modifier.height(6.dp))
        Surface(shape = RoundedCornerShape(22.dp), color = DeepGreen, shadowElevation = 8.dp, modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("${state.playerNames[state.current]}'s turn", color = WarmIvory, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(note ?: when { rolling -> "Rolling…"; busy -> "Moving…"; else -> "Tap the dice to roll" },
                        color = WarmIvory.copy(alpha = 0.78f), fontSize = 13.5.sp)
                }
                DiceView(diceShown, rolling, enabled = !rolling && !busy, color = playerColor(state.current)) {
                    if (rolling || busy) return@DiceView
                    scope.launch {
                        rolling = true; note = null; sound.play("dice_shake"); haptics.tick(); delay(620)
                        val v = Random.nextInt(1, 7); rolling = false; sound.play("dice_land"); diceShown = v
                        busy = true; delay(300)
                        val me = state.current
                        val from = state.positions[me]
                        val result = SnakesEngine.move(state, v)
                        val landedRaw = from + v
                        if (result.lastEvent == "overshoot") {
                            note = "Need exactly ${100 - from} — no move"; delay(800)
                        } else {
                            // Walk square by square on the DISPLAY state (committed state saved only at the end)
                            var cur = from
                            while (cur < landedRaw) { cur++
                                display = display.copy(positions = display.positions.toMutableList().also { it[me] = cur })
                                sound.play("move"); delay(115)
                            }
                            delay(160) // landing beat
                            when (result.lastEvent) {
                                "ladder" -> { sound.play("ladder"); note = "Ladder! Up to ${result.positions[me]}"
                                    val a = snakesCell(landedRaw); val b = snakesCell(result.positions[me])
                                    for (s in 1..14) { val t = s / 14f
                                        override = mapOf(me to ((a.first + (b.first - a.first) * t) to (a.second + (b.second - a.second) * t)))
                                        delay(42) }
                                }
                                "snake" -> { sound.play("snake"); haptics.capture(); note = "Snake! Down to ${result.positions[me]}"
                                    for (s in 1..18) { override = mapOf(me to snakePoint(landedRaw, result.positions[me], s / 18f)); delay(42) }
                                }
                            }
                            override = emptyMap()
                        }
                        state = result; display = result
                        when (result.lastEvent) { "extra" -> { sound.play("extra"); note = "Rolled a six — extra turn!" }
                            "win" -> {}; else -> if (result.lastEvent != "overshoot") sound.play("turn") }
                        diceShown = null; busy = false
                    }
                }
            }
        }
    }
    if (paused) PauseDialog(onResume = { paused = false; sound.play("pause") },
        onRestart = { state = SnakesEngine.newGame(state.playerNames); display = state; diceShown = null; paused = false },
        onHome = { paused = false; onExit() })
}
