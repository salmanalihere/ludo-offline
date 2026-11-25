package com.ludooffline.app.ui
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ludooffline.app.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

/** Premium 3D-inspired dice: gradient face, soft shadow, spin while rolling, bounce on landing. */
@Composable fun DiceView(value: Int?, rolling: Boolean, enabled: Boolean, color: Color, onRoll: () -> Unit) {
    var display by remember { mutableStateOf(value ?: 6) }
    var angle by remember { mutableFloatStateOf(0f) }
    val bounce = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(rolling) {
        if (rolling) { val start = System.currentTimeMillis()
            while (System.currentTimeMillis() - start < 600) { display = Random.nextInt(1, 7); angle += 45f; delay(55) } }
    }
    LaunchedEffect(value) {
        if (value != null) { display = value
            scope.launch { bounce.snapTo(1.22f); bounce.animateTo(1f, spring(dampingRatio = 0.38f, stiffness = 320f)) } }
    }
    val glowT = rememberInfiniteTransition(label = "diceGlow")
    val glowAnim by glowT.animateFloat(0.55f, 1f, infiniteRepeatable(tween(750), RepeatMode.Reverse), label = "g")
    val glow = if (enabled && !rolling) glowAnim else 0.4f
    Box(Modifier.size(92.dp).scale(bounce.value).rotate(if (rolling) angle % 360f else 0f)
        .alpha(if (enabled || rolling) 1f else 0.45f)
        .shadow(if (enabled) 14.dp else 5.dp, RoundedCornerShape(22.dp))
        .clip(RoundedCornerShape(22.dp))
        .background(Brush.linearGradient(listOf(Color.White, Color(0xFFEDEAE0))))
        .border(3.5.dp, color.copy(alpha = glow), RoundedCornerShape(22.dp))
        .clickable(enabled = enabled) { onRoll() },
        contentAlignment = Alignment.Center) {
        DicePips(display, color)
    }
}
@Composable fun DicePips(v: Int, color: Color) {
    Box(Modifier.size(66.dp)) {
        @Composable fun pip(x: Float, y: Float) {
            Box(Modifier.align(Alignment.TopStart).offset((x * 52).dp, (y * 52).dp).size(14.dp)
                .shadow(2.dp, CircleShape).clip(CircleShape)
                .background(Brush.radialGradient(listOf(Color(0xFF3A4A47), Color(0xFF141C1B)))))
        }
        when (v) {
            1 -> pip(0.5f, 0.5f)
            2 -> { pip(0.10f, 0.10f); pip(0.82f, 0.82f) }
            3 -> { pip(0.10f, 0.10f); pip(0.5f, 0.5f); pip(0.82f, 0.82f) }
            4 -> { pip(0.10f, 0.10f); pip(0.82f, 0.10f); pip(0.10f, 0.82f); pip(0.82f, 0.82f) }
            5 -> { pip(0.10f, 0.10f); pip(0.82f, 0.10f); pip(0.5f, 0.5f); pip(0.10f, 0.82f); pip(0.82f, 0.82f) }
            6 -> { pip(0.10f, 0.06f); pip(0.82f, 0.06f); pip(0.10f, 0.5f); pip(0.82f, 0.5f); pip(0.10f, 0.88f); pip(0.82f, 0.88f) }
        }
    }
}

/** Compact premium player HUD panel with active glow + status line. */
@Composable fun PlayerPanel(name: String, color: Color, active: Boolean, status: String, modifier: Modifier = Modifier) {
    val panelT = rememberInfiniteTransition(label = "panelGlow")
    val panelAnim by panelT.animateFloat(0.45f, 1f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "a")
    val glowAlpha = if (active) panelAnim else 0f
    Surface(shape = RoundedCornerShape(16.dp),
        color = if (active) color else MaterialTheme.colorScheme.surfaceVariant,
        border = if (active) BorderStroke(2.5.dp, SoftGold.copy(alpha = glowAlpha)) else null,
        shadowElevation = if (active) 8.dp else 1.dp,
        modifier = modifier) {
        Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(13.dp).clip(CircleShape).background(if (active) Color.White else color).border(1.5.dp, if (active) color else Color.White, CircleShape))
                Spacer(Modifier.width(6.dp))
                Text(name, color = if (active) Color.White else MaterialTheme.colorScheme.onSurface, maxLines = 1,
                    style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }
            Text(status, color = if (active) Color.White.copy(alpha = 0.88f) else Muted, maxLines = 1, fontSize = 12.sp)
        }
    }
}

@Composable fun TurnBanner(name: String, color: Color, hint: String) {
    Card(colors = CardDefaults.cardColors(containerColor = DeepGreen), shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            val t = rememberInfiniteTransition(label = "turnPulse")
            val a by t.animateFloat(0.5f, 1f, infiniteRepeatable(tween(650), RepeatMode.Reverse), label = "p")
            Box(Modifier.size(18.dp).clip(CircleShape).background(color.copy(alpha = a)).border(2.dp, Color.White, CircleShape))
            Spacer(Modifier.width(10.dp))
            Column { Text("$name's turn", color = WarmIvory, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text(hint, color = WarmIvory.copy(alpha = 0.75f), fontSize = 13.sp) }
        }
    }
}
@Composable fun PauseDialog(onResume: () -> Unit, onRestart: () -> Unit, onHome: () -> Unit) {
    var confirm by remember { mutableStateOf<String?>(null) }
    AlertDialog(onDismissRequest = onResume, title = { Text("Paused", fontWeight = FontWeight.Bold) },
        text = { Text("Take a breather — your game is saved automatically.") },
        confirmButton = { Button(onClick = onResume) { Text("Resume Game") } },
        dismissButton = { Row {
            TextButton(onClick = { confirm = "restart" }) { Text("Restart") }
            TextButton(onClick = { confirm = "home" }) { Text("Home") } } })
    if (confirm != null) {
        AlertDialog(onDismissRequest = { confirm = null },
            title = { Text(if (confirm == "restart") "Restart game?" else "Leave game?") },
            text = { Text("The current game progress will be lost.") },
            confirmButton = { Button(onClick = { if (confirm == "restart") onRestart() else onHome() }, colors = ButtonDefaults.buttonColors(containerColor = Coral)) { Text("Yes, continue") } },
            dismissButton = { TextButton(onClick = { confirm = null }) { Text("Cancel") } })
    }
}
@Composable fun WinnerScreen(winnerName: String, winnerColor: Color, onPlayAgain: () -> Unit, onHome: () -> Unit) {
    var show by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { show = true }
    val scale by animateFloatAsState(if (show) 1f else 0.6f, animationSpec = spring(dampingRatio = 0.55f), label = "winScale")
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(WarmIvory, SoftGold.copy(alpha = 0.35f)))), contentAlignment = Alignment.Center) {
        CelebrationParticles()
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(28.dp).scale(scale)) {
            Text("🏆", fontSize = 68.sp)
            Spacer(Modifier.height(10.dp))
            Box(Modifier.size(32.dp).shadow(6.dp, CircleShape).clip(CircleShape).background(winnerColor).border(3.dp, Color.White, CircleShape))
            Spacer(Modifier.height(10.dp))
            Text(winnerName, style = MaterialTheme.typography.displaySmall, color = DeepGreen)
            Text("wins the game!", color = Muted, fontSize = 18.sp)
            Spacer(Modifier.height(30.dp))
            Button(onClick = onPlayAgain, modifier = Modifier.fillMaxWidth().height(58.dp), shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DeepGreen), elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)) { Text("Play Again", fontSize = 17.sp) }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = onHome, modifier = Modifier.fillMaxWidth().height(58.dp), shape = RoundedCornerShape(18.dp)) { Text("Home", fontSize = 17.sp, color = DeepGreen) }
        }
    }
}
@Composable fun CelebrationParticles() {
    val colors = listOf(Coral, SoftGold, GameBlue, LudoGreen, LudoYellow)
    var t by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) { while (true) { t += 0.016f; delay(16) } }
    Canvas(Modifier.fillMaxSize()) {
        for (i in 0 until 44) {
            val seed = i * 137.5f
            val x = ((seed * 7.3f) % size.width)
            val speed = 60f + (i % 5) * 28f
            val y = ((seed + t * speed) % (size.height + 40f)) - 20f
            if (i % 3 == 0) drawRect(colors[i % colors.size], androidx.compose.ui.geometry.Offset(x, y), androidx.compose.ui.geometry.Size(9f, 6f), alpha = 0.7f)
            else drawCircle(colors[i % colors.size], radius = 5f + (i % 3) * 2f, center = androidx.compose.ui.geometry.Offset(x, y), alpha = 0.75f)
        }
    }
}
