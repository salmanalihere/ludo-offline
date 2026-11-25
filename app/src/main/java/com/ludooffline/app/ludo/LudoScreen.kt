package com.ludooffline.app.ludo
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.draw.clip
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
import kotlin.random.Random

@Composable fun LudoScreen(names: List<String>, restored: LudoState?, sound: SoundManager, music: MusicManager, haptics: Haptics,
    onSave: (String?) -> Unit, onExit: () -> Unit, onGameCompleted: ((() -> Unit) -> Unit)) {
    var state by remember { mutableStateOf(restored ?: LudoEngine.newGame(names)) }
    var rolling by remember { mutableStateOf(false) }
    var diceShown by remember { mutableStateOf<Int?>(null) }
    var paused by remember { mutableStateOf(false) }
    var animToken by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var animFrom by remember { mutableStateOf<Pair<Float, Float>?>(null) }
    var animTo by remember { mutableStateOf<Pair<Float, Float>?>(null) }
    val animProgress = remember { Animatable(0f) }
    var ghost by remember { mutableStateOf<GhostAnim?>(null) }
    var ghostTokenIdx by remember { mutableIntStateOf(-1) }
    var celebCell by remember { mutableStateOf<Pair<Float, Float>?>(null) }
    var busy by remember { mutableStateOf(false) }
    var extraFlash by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val movable = remember(state, diceShown, busy) { if (diceShown != null && !busy) state.movable(diceShown!!) else emptyList() }

    LaunchedEffect(Unit) { music.play(com.ludooffline.app.R.raw.music_game) }
    LaunchedEffect(state) { if (state.winner == null) onSave(LudoEngine.toJson(state)) else onSave(null) }
    LaunchedEffect(state.winner) { if (state.winner != null) { sound.play("win"); sound.play("complete"); haptics.win(); music.duckForCelebration() } }

    if (state.winner != null) {
        WinnerScreen(state.playerNames[state.winner!!], playerColor(state.winner!!),
            onPlayAgain = { onGameCompleted { state = LudoEngine.newGame(state.playerNames); diceShown = null } },
            onHome = { onSave(null); onGameCompleted(onExit) })
        return
    }
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(WarmIvory, Color(0xFFEFE9D8))))
        .padding(horizontal = 12.dp, vertical = 10.dp)) {
        // Compact header
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Ludo", style = MaterialTheme.typography.titleLarge, color = DeepGreen, fontWeight = FontWeight.ExtraBold)
            Surface(shape = CircleShape, color = DeepGreen, shadowElevation = 4.dp) {
                IconButton(onClick = { sound.play("pause"); paused = true }) { Icon(Icons.Filled.Pause, "Pause", tint = WarmIvory) }
            }
        }
        Spacer(Modifier.height(8.dp))
        // Player HUD panels (rows of 2)
        state.playerNames.indices.chunked(2).forEach { rowIdx ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowIdx.forEach { i ->
                    val n = state.playerNames[i]
                    val toks = state.tokens[i]
                    val home = toks.count { it == LudoRules.FINISH }
                    val out = toks.count { it in 0 until LudoRules.FINISH }
                    PlayerPanel(n, playerColor(i), active = i == state.current,
                        status = "🏠 $home home • $out out", modifier = Modifier.weight(1f))
                }
                if (rowIdx.size == 1) Spacer(Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
        }
        // Board: as large as the remaining space allows, perfectly square, centred
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
            val boardSize = minOf(maxWidth, maxHeight)
            Box(Modifier.size(boardSize)) {
                LudoBoard(state, movable, animToken, animFrom, animTo, animProgress.value, ghost, ghostTokenIdx, celebCell) { tokenIdx ->
                    if (busy || diceShown == null) return@LudoBoard
                    val dice = diceShown!!
                    scope.launch {
                        busy = true
                        val me = state.current
                        val pre = state
                        val from = pre.tokens[me][tokenIdx]
                        suspend fun stepTo(targetProgress: Int) {
                            animToken = me to tokenIdx
                            animFrom = LudoCoords.cellFor(me, tokenIdx, if (targetProgress == 0) -1 else targetProgress - 1)
                            if (targetProgress == 0) animFrom = LudoCoords.cellFor(me, tokenIdx, -1)
                            animTo = LudoCoords.cellFor(me, tokenIdx, targetProgress)
                            animProgress.snapTo(0f)
                            sound.play("move")
                            animProgress.animateTo(1f, tween(125))
                        }
                        if (from == -1) stepTo(0)
                        else { var cur = from; while (cur < from + dice) { cur++; stepTo(minOf(cur, LudoRules.FINISH)) } }
                        animToken = null
                        val result = LudoEngine.move(pre, tokenIdx, dice)
                        // Captured tokens fly back to their yards
                        val captured = mutableListOf<Triple<Int, Int, Pair<Float, Float>>>()
                        result.tokens.forEachIndexed { opp, toks ->
                            if (opp == me) return@forEachIndexed
                            toks.forEachIndexed { ti, v -> if (v == -1 && pre.tokens[opp][ti] != -1)
                                captured.add(Triple(opp, ti, LudoCoords.cellFor(opp, ti, pre.tokens[opp][ti]))) }
                        }
                        state = result
                        if (captured.isNotEmpty()) { sound.play("capture"); haptics.capture() }
                        for ((opp, ti, fromCell) in captured) {
                            ghostTokenIdx = ti
                            val yard = LudoCoords.cellFor(opp, ti, -1)
                            val gp = Animatable(0f)
                            ghost = GhostAnim(opp, fromCell, yard, 0f)
                            gp.animateTo(1f, tween(480)) { ghost = GhostAnim(opp, fromCell, yard, value) }
                            ghost = null; ghostTokenIdx = -1
                        }
                        when (result.lastEvent) {
                            "home" -> { sound.play("home_token"); celebCell = 7.5f to 7.5f; delay(650); celebCell = null }
                            "extra" -> { sound.play("extra"); extraFlash = true; delay(900); extraFlash = false }
                            "capture" -> {}
                            "win" -> {}
                            else -> sound.play("turn")
                        }
                        diceShown = null; busy = false
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        // Control deck: dice + turn hint
        Surface(shape = RoundedCornerShape(22.dp), color = DeepGreen, shadowElevation = 8.dp, modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("${state.playerNames[state.current]}'s turn", color = WarmIvory, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(when { rolling -> "Rolling…"; busy -> "Moving…"; diceShown == null -> "Tap the dice to roll"
                        movable.isEmpty() -> "No move possible"; else -> "Tap a glowing token" }, color = WarmIvory.copy(alpha = 0.78f), fontSize = 13.5.sp)
                    if (extraFlash) { Spacer(Modifier.height(4.dp))
                        Surface(shape = RoundedCornerShape(10.dp), color = SoftGold) {
                            Text("EXTRA TURN!", Modifier.padding(horizontal = 8.dp, vertical = 3.dp), color = DeepGreen, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp) } }
                }
                DiceView(diceShown, rolling, enabled = !rolling && !busy && diceShown == null, color = playerColor(state.current)) {
                    if (rolling || busy || diceShown != null) return@DiceView
                    scope.launch {
                        rolling = true; sound.play("dice_shake"); haptics.tick()
                        delay(620)
                        val v = Random.nextInt(1, 7)
                        rolling = false; sound.play("dice_land"); diceShown = v
                        if (v == 6) extraFlash = true
                        if (v == 6 && state.consecutiveSixes >= 2) { delay(550); state = LudoEngine.pass(state, v); diceShown = null; extraFlash = false; sound.play("turn"); return@launch }
                        val mv = state.movable(v)
                        if (mv.isEmpty()) { delay(700); state = LudoEngine.pass(state, v); diceShown = null; extraFlash = false; sound.play("turn") }
                        else if (v != 6) extraFlash = false
                    }
                }
            }
        }
    }
    if (paused) PauseDialog(onResume = { paused = false; sound.play("pause") },
        onRestart = { state = LudoEngine.newGame(state.playerNames); diceShown = null; paused = false },
        onHome = { paused = false; onExit() })
}
