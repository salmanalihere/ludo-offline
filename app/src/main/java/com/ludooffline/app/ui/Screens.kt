package com.ludooffline.app.ui
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ludooffline.app.ads.HomeBannerAd
import com.ludooffline.app.model.*
import com.ludooffline.app.theme.*

@Composable fun HomeScreen(hasSave: Boolean, savedGameLabel: String, onPlayLudo: () -> Unit, onPlaySnakes: () -> Unit,
    onResume: () -> Unit, onDiscardSave: () -> Unit, onSettings: () -> Unit, onOpen: () -> Unit) {
    LaunchedEffect(Unit) { onOpen() }
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    val titleAlpha by animateFloatAsState(if (entered) 1f else 0f, tween(500), label = "tA")
    val card1 by animateFloatAsState(if (entered) 1f else 0f, tween(550, delayMillis = 120), label = "c1")
    val card2 by animateFloatAsState(if (entered) 1f else 0f, tween(550, delayMillis = 240), label = "c2")
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF1E4A46), DeepGreen, Color(0xFF122B29))))) {
        // Decorative background: soft gold/coral circles + scattered dice dots
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(SoftGold.copy(alpha = 0.10f), size.width * 0.42f, androidx.compose.ui.geometry.Offset(size.width * 0.92f, size.height * 0.06f))
            drawCircle(Coral.copy(alpha = 0.10f), size.width * 0.30f, androidx.compose.ui.geometry.Offset(size.width * 0.02f, size.height * 0.34f))
            drawCircle(GameBlue.copy(alpha = 0.10f), size.width * 0.36f, androidx.compose.ui.geometry.Offset(size.width * 0.85f, size.height * 0.78f))
            val dots = listOf(0.12f to 0.12f, 0.30f to 0.05f, 0.65f to 0.16f, 0.18f to 0.62f, 0.45f to 0.88f, 0.75f to 0.45f)
            dots.forEach { (fx, fy) -> drawCircle(SoftGold.copy(alpha = 0.20f), 7f, androidx.compose.ui.geometry.Offset(size.width * fx, size.height * fy)) }
        }
        Column(Modifier.fillMaxSize()) {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(22.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Surface(shape = androidx.compose.foundation.shape.CircleShape, color = Color.White.copy(alpha = 0.14f)) {
                    IconButton(onClick = onSettings) { Icon(Icons.Filled.Settings, "Settings", tint = WarmIvory) }
                }
            }
            Spacer(Modifier.height(2.dp))
            Column(Modifier.alpha(titleAlpha)) {
                Text("🎲", fontSize = 40.sp)
                Text("Ludo Offline", style = MaterialTheme.typography.displaySmall, color = WarmIvory, fontWeight = FontWeight.ExtraBold)
                Text("Good times start with a game!", color = SoftGold, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(22.dp))
            if (hasSave) {
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = SoftGold), modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)) {
                    Column(Modifier.padding(18.dp)) {
                        Text("Game in progress", fontWeight = FontWeight.ExtraBold, color = DeepGreen, fontSize = 17.sp)
                        Text(savedGameLabel, color = DeepGreen.copy(alpha = 0.75f))
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(onClick = onResume, colors = ButtonDefaults.buttonColors(containerColor = DeepGreen)) { Text("Resume Game") }
                            OutlinedButton(onClick = onDiscardSave) { Text("Discard", color = Coral) }
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
            }
            Box(Modifier.alpha(card1).offset(y = ((1f - card1) * 36).dp)) {
                GameCard("Ludo", "Classic multiplayer Ludo.", "2 to 4 players", Coral, miniLudo = true, onPlayLudo)
            }
            Spacer(Modifier.height(18.dp))
            Box(Modifier.alpha(card2).offset(y = ((1f - card2) * 36).dp)) {
                GameCard("Snakes & Ladders", "Classic Snakes & Ladders.", "2 to 4 players", GameBlue, miniLudo = false, onPlaySnakes)
            }
            Spacer(Modifier.height(26.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Text("✈️  ", fontSize = 15.sp)
                Text("Offline games • Ads need internet", color = WarmIvory, fontWeight = FontWeight.SemiBold)
            }
            Text("No accounts • Local multiplayer • No game server", color = WarmIvory.copy(alpha = 0.6f), fontSize = 12.5.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
            HomeBannerAd(Modifier.fillMaxWidth())
        }
    }
}

@Composable fun GameCard(title: String, subtitle: String, players: String, accent: Color, miniLudo: Boolean, onPlay: () -> Unit) {
    Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp)) {
            if (miniLudo) MiniLudoArt() else MiniSnakesArt()
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(14.dp).clip(androidx.compose.foundation.shape.CircleShape).background(accent))
                Spacer(Modifier.width(8.dp))
                Text(title, style = MaterialTheme.typography.headlineMedium, color = DeepGreen, fontWeight = FontWeight.ExtraBold)
            }
            Text(subtitle, color = Muted)
            Text(players, color = accent, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(14.dp))
            Button(onClick = onPlay, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DeepGreen), elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)) {
                Text("▶  Play", fontSize = 17.sp, fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable fun MiniLudoArt() {
    Canvas(Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(16.dp)).background(WarmIvory)) {
        val s = size.height / 3f
        val cols = listOf(LudoRed, LudoGreen, LudoYellow, LudoBlue)
        // 2x2 quadrant illustration + centre dice
        drawRect(cols[0], androidx.compose.ui.geometry.Offset(0f, 0f), androidx.compose.ui.geometry.Size(size.width / 2, s * 1.5f))
        drawRect(cols[1], androidx.compose.ui.geometry.Offset(size.width / 2, 0f), androidx.compose.ui.geometry.Size(size.width / 2, s * 1.5f))
        drawRect(cols[3], androidx.compose.ui.geometry.Offset(0f, s * 1.5f), androidx.compose.ui.geometry.Size(size.width / 2, s * 1.5f))
        drawRect(cols[2], androidx.compose.ui.geometry.Offset(size.width / 2, s * 1.5f), androidx.compose.ui.geometry.Size(size.width / 2, s * 1.5f))
        drawCircle(Color.White, s * 0.52f, center)
        listOf(-0.25f to -0.25f, 0.25f to -0.25f, 0f to 0f, -0.25f to 0.25f, 0.25f to 0.25f).forEach { (dx, dy) ->
            drawCircle(DeepGreen, s * 0.09f, androidx.compose.ui.geometry.Offset(center.x + dx * s, center.y + dy * s)) }
    }
}
@Composable fun MiniSnakesArt() {
    Canvas(Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(16.dp)).background(WarmIvory)) {
        val cell = size.height / 4f
        for (r in 0..3) for (c in 0..7) {
            val fill = if ((r + c) % 2 == 0) Color.White else Color(0xFFEAE6D8)
            drawRect(fill, androidx.compose.ui.geometry.Offset(c * cell * 1.9f, r * cell), androidx.compose.ui.geometry.Size(cell * 1.9f, cell))
        }
        // ladder
        drawLine(Color(0xFF9A6B32), androidx.compose.ui.geometry.Offset(size.width * 0.22f, size.height * 0.9f), androidx.compose.ui.geometry.Offset(size.width * 0.38f, size.height * 0.15f), strokeWidth = 6f)
        drawLine(Color(0xFF9A6B32), androidx.compose.ui.geometry.Offset(size.width * 0.30f, size.height * 0.9f), androidx.compose.ui.geometry.Offset(size.width * 0.46f, size.height * 0.15f), strokeWidth = 6f)
        // snake wave
        val path = androidx.compose.ui.graphics.Path()
        for (i in 0..40) { val t = i / 40f; val x = size.width * (0.55f + t * 0.35f); val y = size.height * (0.2f + t * 0.6f) + kotlin.math.sin(t * 9f) * 12f
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y) }
        drawPath(path, Color(0xFF4C9A52), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 10f))
        drawCircle(Color(0xFF4C9A52), 11f, androidx.compose.ui.geometry.Offset(size.width * 0.55f, size.height * 0.2f))
    }
}

@Composable fun PlayerSelectionScreen(game: GameType, onBack: () -> Unit, onStart: (List<String>) -> Unit) {
    var count by remember { mutableIntStateOf(2) }
    var names by remember { mutableStateOf(listOf("Player 1", "Player 2", "Player 3", "Player 4")) }
    Column(Modifier.fillMaxSize().background(WarmIvory).verticalScroll(rememberScrollState()).padding(22.dp)) {
        TextButton(onClick = onBack) { Text("‹ Back", color = DeepGreen, fontSize = 16.sp) }
        Text(if (game == GameType.LUDO) "Ludo" else "Snakes & Ladders", style = MaterialTheme.typography.headlineMedium, color = DeepGreen)
        Text("Who's playing?", color = Muted)
        Spacer(Modifier.height(20.dp))
        Text("Number of players", fontWeight = FontWeight.Bold, color = DeepGreen)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(2, 3, 4).forEach { n ->
                val sel = count == n
                Button(onClick = { count = n }, modifier = Modifier.weight(1f).height(52.dp), shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = if (sel) DeepGreen else Color.White, contentColor = if (sel) WarmIvory else DeepGreen)) { Text("$n Players", fontWeight = FontWeight.Bold) }
            }
        }
        Spacer(Modifier.height(22.dp))
        Text("Player names (optional)", fontWeight = FontWeight.Bold, color = DeepGreen)
        Spacer(Modifier.height(10.dp))
        for (i in 0 until count) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 10.dp)) {
                Box(Modifier.size(20.dp).clip(androidx.compose.foundation.shape.CircleShape).background(playerColor(i)).border(2.dp, Color.White, androidx.compose.foundation.shape.CircleShape))
                Spacer(Modifier.width(12.dp))
                OutlinedTextField(value = names[i], onValueChange = { v -> names = names.toMutableList().also { it[i] = v.take(16) } },
                    label = { Text("Player ${i + 1} • ${playerColorName(i)}") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
            }
        }
        Spacer(Modifier.height(14.dp))
        Button(onClick = { onStart(names.take(count).mapIndexed { i, n -> n.trim().ifEmpty { "Player ${i + 1}" } }) },
            modifier = Modifier.fillMaxWidth().height(58.dp), shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Coral)) { Text("START GAME", fontSize = 17.sp, fontWeight = FontWeight.Bold) }
    }
}

@Composable fun SettingsScreen(settings: AppSettings, onChange: (AppSettings) -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(WarmIvory).verticalScroll(rememberScrollState()).padding(22.dp)) {
        TextButton(onClick = onBack) { Text("‹ Back", color = DeepGreen, fontSize = 16.sp) }
        Text("Settings", style = MaterialTheme.typography.headlineMedium, color = DeepGreen)
        Spacer(Modifier.height(20.dp))
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Sound Effects", fontWeight = FontWeight.SemiBold)
                    Switch(checked = settings.sfxOn, onCheckedChange = { onChange(settings.copy(sfxOn = it)) }) }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Background Music", fontWeight = FontWeight.SemiBold)
                    Switch(checked = settings.musicOn, onCheckedChange = { onChange(settings.copy(musicOn = it)) }) }
                Column { Text("Master Volume  •  ${(settings.volume * 100).toInt()}%", fontWeight = FontWeight.SemiBold)
                    Slider(value = settings.volume, onValueChange = { onChange(settings.copy(volume = it)) }) }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Vibration", fontWeight = FontWeight.SemiBold)
                    Switch(checked = settings.vibrationOn, onCheckedChange = { onChange(settings.copy(vibrationOn = it)) }) }
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("Settings are saved on this phone. No account, no internet — ever.", color = Muted, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}
