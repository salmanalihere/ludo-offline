package com.ludooffline.app.model
import androidx.compose.ui.graphics.Color
import com.ludooffline.app.theme.*

enum class GameType { LUDO, SNAKES }
data class PlayerConfig(val name: String, val colorIndex: Int)
fun playerColor(index: Int): Color = when (index % 4) { 0 -> LudoRed; 1 -> LudoGreen; 2 -> LudoYellow; else -> LudoBlue }
fun playerColorName(index: Int): String = when (index % 4) { 0 -> "Red"; 1 -> "Green"; 2 -> "Yellow"; else -> "Blue" }
data class AppSettings(val sfxOn: Boolean = true, val musicOn: Boolean = true, val volume: Float = 0.8f, val vibrationOn: Boolean = true)
