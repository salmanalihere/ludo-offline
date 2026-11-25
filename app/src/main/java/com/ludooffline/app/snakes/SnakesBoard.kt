package com.ludooffline.app.snakes
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.*
import com.ludooffline.app.model.playerColor
import com.ludooffline.app.theme.*
import kotlin.math.*

@OptIn(ExperimentalTextApi::class)
@Composable fun SnakesBoard(state: SnakesState, animOverride: Map<Int, Pair<Float, Float>> = emptyMap()) {
    val measurer = rememberTextMeasurer()
    val pulseT = rememberInfiniteTransition(label = "snakesPulse")
    val pulse by pulseT.animateFloat(0.45f, 0.95f, infiniteRepeatable(tween(620), RepeatMode.Reverse), label = "p")
    Canvas(Modifier.fillMaxWidth().aspectRatio(1f)) {
        val cell = size.width / 10f
        for (sq in 1..100) {
            val (cx, cy) = snakesCell(sq)
            val colIdx = ((cx - 0.5f) + (cy - 0.5f)).toInt()
            val fill = when {
                sq == 100 -> SoftGold.copy(alpha = 0.85f)
                SnakesRules.LADDERS.containsKey(sq) -> Color(0xFFDCEBD2)
                SnakesRules.SNAKES.containsKey(sq) -> Color(0xFFF7DCD7)
                colIdx % 2 == 0 -> Color(0xFFFFFDF6)
                else -> Color(0xFFF1EADA)
            }
            drawRect(fill, Offset((cx - 0.5f) * cell, (cy - 0.5f) * cell), Size(cell, cell))
            drawRect(Color(0xFFCFC8B4), Offset((cx - 0.5f) * cell, (cy - 0.5f) * cell), Size(cell, cell), style = Stroke(1f))
            val tr = measurer.measure(AnnotatedString(sq.toString()),
                TextStyle(fontSize = (cell * 0.27f).toSp(), color = if (sq == 100) DeepGreen else Color(0xFF77827E),
                    fontWeight = if (sq == 100) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Normal))
            drawText(tr, topLeft = Offset((cx - 0.5f) * cell + 3.5f, (cy - 0.5f) * cell + 2f))
        }
        // Ladders: shadow, wooden rails, rungs
        SnakesRules.LADDERS.forEach { (from, to) ->
            val a = snakesCell(from); val b = snakesCell(to)
            val ax = a.first * cell; val ay = a.second * cell; val bx = b.first * cell; val by = b.second * cell
            val dx = bx - ax; val dy = by - ay; val len = sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
            val px = (-dy / len) * cell * 0.17f; val py = (dx / len) * cell * 0.17f
            val rail = Color(0xFF9A6B32); val railDark = Color(0xFF77511F)
            drawLine(Color.Black.copy(alpha = 0.13f), Offset(ax + px + 3f, ay + py + 4f), Offset(bx + px + 3f, by + py + 4f), strokeWidth = 5f)
            drawLine(Color.Black.copy(alpha = 0.13f), Offset(ax - px + 3f, ay - py + 4f), Offset(bx - px + 3f, by - py + 4f), strokeWidth = 5f)
            drawLine(rail, Offset(ax + px, ay + py), Offset(bx + px, by + py), strokeWidth = 5f)
            drawLine(rail, Offset(ax - px, ay - py), Offset(bx - px, by - py), strokeWidth = 5f)
            val rungs = max(3, (len / (cell * 0.9f)).toInt())
            for (i in 1..rungs) { val t = i / (rungs + 1f)
                drawLine(Color(0xFFC08D4E), Offset(ax + dx * t + px, ay + dy * t + py), Offset(ax + dx * t - px, ay + dy * t - py), strokeWidth = 4f)
                drawLine(railDark, Offset(ax + dx * t + px, ay + dy * t + py + 2f), Offset(ax + dx * t - px, ay + dy * t - py + 2f), strokeWidth = 1.2f) }
        }
        // Snakes: shaded wavy body, belly highlight, head with eyes + tongue
        val snakeColors = listOf(Color(0xFF4C9A52), Color(0xFF7A5FBF), Color(0xFF3E8E8A), Color(0xFFB0552F), Color(0xFF5B7FBF))
        SnakesRules.SNAKES.entries.forEachIndexed { si, (head, tail) ->
            val col = snakeColors[si % snakeColors.size]
            val a = snakesCell(head); val b = snakesCell(tail)
            val ax = a.first * cell; val ay = a.second * cell; val bx = b.first * cell; val by = b.second * cell
            fun pointAt(t: Float): Offset {
                val wave = sin(t * PI.toFloat() * 3f) * cell * 0.34f * (1f - abs(t - 0.5f))
                val dx = bx - ax; val dy = by - ay; val len = sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
                return Offset(ax + dx * t + (-dy / len) * wave, ay + dy * t + (dx / len) * wave)
            }
            val path = Path(); val steps = 26
            for (i in 0..steps) { val pt = pointAt(i / steps.toFloat()); if (i == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y) }
            drawPath(path, Color.Black.copy(alpha = 0.12f), style = Stroke(width = cell * 0.19f))
            // taper illusion: draw thick base then thinner overlay near tail
            drawPath(path, col, style = Stroke(width = cell * 0.175f))
            val belly = Path(); for (i in 0..steps) { val pt = pointAt(i / steps.toFloat()) + Offset(0f, cell * 0.045f); if (i == 0) belly.moveTo(pt.x, pt.y) else belly.lineTo(pt.x, pt.y) }
            drawPath(belly, Color.White.copy(alpha = 0.28f), style = Stroke(width = cell * 0.07f))
            // tail tip
            val tailPt = pointAt(1f); drawCircle(col, cell * 0.07f, tailPt)
            // head
            drawCircle(col, cell * 0.21f, Offset(ax, ay))
            drawCircle(Color.White.copy(alpha = 0.30f), cell * 0.08f, Offset(ax - cell * 0.05f, ay - cell * 0.07f))
            drawCircle(Color.White, cell * 0.058f, Offset(ax - cell * 0.065f, ay - cell * 0.05f))
            drawCircle(Color.White, cell * 0.058f, Offset(ax + cell * 0.065f, ay - cell * 0.05f))
            drawCircle(Color.Black, cell * 0.030f, Offset(ax - cell * 0.065f, ay - cell * 0.05f))
            drawCircle(Color.Black, cell * 0.030f, Offset(ax + cell * 0.065f, ay - cell * 0.05f))
            // tongue
            drawLine(Color(0xFFD64541), Offset(ax, ay + cell * 0.17f), Offset(ax, ay + cell * 0.30f), strokeWidth = 2.5f)
            drawLine(Color(0xFFD64541), Offset(ax, ay + cell * 0.30f), Offset(ax - cell * 0.06f, ay + cell * 0.37f), strokeWidth = 2f)
            drawLine(Color(0xFFD64541), Offset(ax, ay + cell * 0.30f), Offset(ax + cell * 0.06f, ay + cell * 0.37f), strokeWidth = 2f)
        }
        // Tokens with shadow + gloss; animOverride (cell units) wins over logical position
        state.positions.forEachIndexed { p, sq ->
            val override = animOverride[p]
            val centreCell = when {
                override != null -> override
                sq == 0 -> (0.5f + (p % 2) * 0.45f) to (9.5f + (p / 2) * 0.0f + if (p >= 2) -0.0f else 0f)
                else -> snakesCell(sq)
            }
            val stackOff = if (override == null && sq != 0) listOf(-0.17f to -0.17f, 0.17f to -0.17f, -0.17f to 0.17f, 0.17f to 0.17f)[p % 4] else 0f to 0f
            val center = Offset((centreCell.first + stackOff.first) * cell, (centreCell.second + stackOff.second) * cell)
            val isCurrent = p == state.current && state.winner == null
            if (isCurrent) drawCircle(SoftGold, cell * 0.35f, center, alpha = pulse)
            drawCircle(Color.Black.copy(alpha = 0.20f), cell * 0.25f, center + Offset(2.5f, 4f))
            drawCircle(Color.White, cell * 0.275f, center)
            drawCircle(playerColor(p), cell * 0.25f, center)
            drawCircle(Color.White.copy(alpha = 0.35f), cell * 0.13f, center + Offset(-cell * 0.07f, -cell * 0.08f))
            drawCircle(Color.White, cell * 0.095f, center)
            drawCircle(playerColor(p), cell * 0.045f, center)
        }
    }
}
