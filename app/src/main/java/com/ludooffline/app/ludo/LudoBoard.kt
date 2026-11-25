package com.ludooffline.app.ludo
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.ui.input.pointer.pointerInput
import com.ludooffline.app.theme.*
import kotlin.math.PI
import kotlin.math.sin

/** Classic 15x15 Ludo board coordinates (col,row) — UNCHANGED from the original engine mapping. */
object LudoCoords {
    val PATH: List<Pair<Int, Int>> = listOf(
        1 to 6, 2 to 6, 3 to 6, 4 to 6, 5 to 6, 6 to 5, 6 to 4, 6 to 3, 6 to 2, 6 to 1, 6 to 0, 7 to 0, 8 to 0,
        8 to 1, 8 to 2, 8 to 3, 8 to 4, 8 to 5, 9 to 6, 10 to 6, 11 to 6, 12 to 6, 13 to 6, 14 to 6, 14 to 7, 14 to 8,
        13 to 8, 12 to 8, 11 to 8, 10 to 8, 9 to 8, 8 to 9, 8 to 10, 8 to 11, 8 to 12, 8 to 13, 8 to 14, 7 to 14, 6 to 14,
        6 to 13, 6 to 12, 6 to 11, 6 to 10, 6 to 9, 5 to 8, 4 to 8, 3 to 8, 2 to 8, 1 to 8, 0 to 8, 0 to 7, 0 to 6)
    val HOME_PATHS: List<List<Pair<Int, Int>>> = listOf(
        listOf(1 to 7, 2 to 7, 3 to 7, 4 to 7, 5 to 7),
        listOf(7 to 1, 7 to 2, 7 to 3, 7 to 4, 7 to 5),
        listOf(13 to 7, 12 to 7, 11 to 7, 10 to 7, 9 to 7),
        listOf(7 to 13, 7 to 12, 7 to 11, 7 to 10, 7 to 9))
    val YARDS: List<List<Pair<Int, Int>>> = listOf(
        listOf(2 to 2, 3 to 2, 2 to 3, 3 to 3),
        listOf(11 to 2, 12 to 2, 11 to 3, 12 to 3),
        listOf(11 to 11, 12 to 11, 11 to 12, 12 to 12),
        listOf(2 to 11, 3 to 11, 2 to 12, 3 to 12))
    fun cellFor(player: Int, tokenIdx: Int, progress: Int): Pair<Float, Float> {
        return when {
            progress == -1 -> YARDS[player][tokenIdx].let { it.first + 0.5f to it.second + 0.5f }
            progress in 0..50 -> PATH[LudoRules.absolute(player, progress)].let { it.first + 0.5f to it.second + 0.5f }
            progress in 51..55 -> HOME_PATHS[player][progress - 51].let { it.first + 0.5f to it.second + 0.5f }
            else -> when (tokenIdx) { 0 -> 6.75f to 6.75f; 1 -> 8.25f to 6.75f; 2 -> 6.75f to 8.25f; else -> 8.25f to 8.25f }
        }
    }
}

/** A captured token flying back to its yard: drawn interpolated with an arc lift. */
data class GhostAnim(val player: Int, val from: Pair<Float, Float>, val to: Pair<Float, Float>, val progress: Float)

@Composable fun LudoBoard(state: LudoState, movable: List<Int>,
    animToken: Pair<Int, Int>?, animFrom: Pair<Float, Float>?, animTo: Pair<Float, Float>?, animProgress: Float,
    ghost: GhostAnim? = null, ghostTokenIdx: Int = -1, celebCell: Pair<Float, Float>? = null,
    onTokenTap: (Int) -> Unit) {
    val colors = listOf(LudoRed, LudoGreen, LudoYellow, LudoBlue)
    val pulseT = rememberInfiniteTransition(label = "ludoPulse")
    val pulse by pulseT.animateFloat(0.45f, 0.95f, infiniteRepeatable(tween(620), RepeatMode.Reverse), label = "p")
    Canvas(Modifier.fillMaxWidth().aspectRatio(1f).pointerInput(state, movable) {
        detectTapGestures { pos ->
            val cell = size.width / 15f
            for (idx in movable) {
                val (cx, cy) = LudoCoords.cellFor(state.current, idx, state.tokens[state.current][idx])
                val dx = pos.x - cx * cell; val dy = pos.y - cy * cell
                if (dx * dx + dy * dy <= (cell * 0.66f) * (cell * 0.66f)) { onTokenTap(idx); return@detectTapGestures }
            }
        }
    }) {
        val cell = size.width / 15f
        val grid = Color(0xFFC9C2AE)
        fun rect(c: Int, r: Int, col: Color) {
            drawRect(col, Offset(c * cell, r * cell), Size(cell, cell))
            drawRect(grid, Offset(c * cell, r * cell), Size(cell, cell), style = Stroke(1.1f))
        }
        drawRect(Color.White, Offset.Zero, size)
        // Yards: rich colour block, ivory inner panel, glossy token wells
        val yardOrigins = listOf(0 to 0, 9 to 0, 9 to 9, 0 to 9)
        yardOrigins.forEachIndexed { i, (ox, oy) ->
            drawRect(colors[i], Offset(ox * cell, oy * cell), Size(cell * 6, cell * 6))
            drawRect(colors[i].copy(alpha = 0.55f), Offset(ox * cell, oy * cell), Size(cell * 6, cell * 1.2f)) // top sheen
            drawRect(Color(0xFFFDFBF4), Offset((ox + 0.9f) * cell, (oy + 0.9f) * cell), Size(cell * 4.2f, cell * 4.2f))
            drawRect(colors[i], Offset((ox + 0.9f) * cell, (oy + 0.9f) * cell), Size(cell * 4.2f, cell * 4.2f), style = Stroke(2f))
            LudoCoords.YARDS[i].forEach { (cx, cy) ->
                drawCircle(Color.Black.copy(alpha = 0.10f), cell * 0.44f, Offset((cx + 0.53f) * cell, (cy + 0.55f) * cell))
                drawCircle(colors[i].copy(alpha = 0.30f), cell * 0.42f, Offset((cx + 0.5f) * cell, (cy + 0.5f) * cell))
                drawCircle(Color.White, cell * 0.30f, Offset((cx + 0.5f) * cell, (cy + 0.5f) * cell))
            }
        }
        // Path cells
        LudoCoords.PATH.forEachIndexed { i, (cx, cy) ->
            val fill = when {
                i == 0 -> LudoRed; i == 13 -> LudoGreen; i == 26 -> LudoYellow; i == 39 -> LudoBlue
                i in LudoRules.SAFE -> Color(0xFFDCEBD2)
                else -> Color(0xFFFFFDF6)
            }
            rect(cx, cy, fill)
            if (i in LudoRules.SAFE && i != 0 && i != 13 && i != 26 && i != 39) {
                // star marker
                val cxp = (cx + 0.5f) * cell; val cyp = (cy + 0.5f) * cell; val r = cell * 0.20f
                val star = Path()
                for (k in 0 until 10) { val ang = -PI / 2 + k * PI / 5; val rad = if (k % 2 == 0) r else r * 0.45f
                    val x = cxp + rad * kotlin.math.cos(ang).toFloat(); val y = cyp + rad * kotlin.math.sin(ang).toFloat()
                    if (k == 0) star.moveTo(x, y) else star.lineTo(x, y) }
                star.close(); drawPath(star, Color(0xFF7A9B6E))
            }
        }
        // Home columns
        LudoCoords.HOME_PATHS.forEachIndexed { p, cells -> cells.forEach { (cx, cy) -> rect(cx, cy, colors[p].copy(alpha = 0.80f)) } }
        // Direction arrows into home columns (centre-adjacent cell tint)
        // Centre: four triangles meeting at the middle
        val c0 = Offset(6 * cell, 6 * cell); val cC = Offset(7.5f * cell, 7.5f * cell)
        fun tri(a: Offset, b: Offset, col: Color) { val path = Path(); path.moveTo(a.x, a.y); path.lineTo(b.x, b.y); path.lineTo(cC.x, cC.y); path.close(); drawPath(path, col) }
        tri(Offset(6 * cell, 6 * cell), Offset(9 * cell, 6 * cell), LudoGreen)
        tri(Offset(9 * cell, 6 * cell), Offset(9 * cell, 9 * cell), LudoYellow)
        tri(Offset(9 * cell, 9 * cell), Offset(6 * cell, 9 * cell), LudoBlue)
        tri(Offset(6 * cell, 9 * cell), Offset(6 * cell, 6 * cell), LudoRed)
        drawRect(Color(0xFF8A8272), Offset(6 * cell, 6 * cell), Size(cell * 3, cell * 3), style = Stroke(2.2f))
        drawCircle(Color.White, cell * 0.16f, cC)
        // Token drawing helper with shadow + gloss
        fun token(center: Offset, colorIdx: Int, r: Float, glow: Boolean = false, glowAlpha: Float = 0.8f) {
            if (glow) drawCircle(SoftGold, r + 6f, center, alpha = glowAlpha)
            drawCircle(Color.Black.copy(alpha = 0.20f), r, center + Offset(2.5f, 4f))
            drawCircle(Color.White, r + 2.5f, center)
            drawCircle(colors[colorIdx], r, center)
            drawCircle(Color.White.copy(alpha = 0.35f), r * 0.55f, center + Offset(-r * 0.25f, -r * 0.30f))
            drawCircle(Color.White, r * 0.34f, center)
            drawCircle(colors[colorIdx], r * 0.18f, center)
        }
        // Static tokens (stacked offsets)
        val positions = mutableMapOf<Pair<Float, Float>, Int>()
        state.tokens.forEachIndexed { p, toks ->
            if (p >= state.playerCount) return@forEachIndexed
            toks.forEachIndexed { ti, prog ->
                if (animToken == (p to ti)) return@forEachIndexed
                if (ghost != null && ghost.player == p && prog == -1 && ghost.progress < 1f && ti == ghostTokenIdx) return@forEachIndexed
                val c = LudoCoords.cellFor(p, ti, prog)
                val stack = positions.getOrDefault(c, 0); positions[c] = stack + 1
                val off = when (stack) { 0 -> 0f to 0f; 1 -> 0.17f to 0.17f; 2 -> -0.17f to 0.17f; else -> 0.17f to -0.17f }
                val center = Offset((c.first + off.first) * cell, (c.second + off.second) * cell)
                val isMovable = p == state.current && ti in movable
                token(center, p, cell * (if (isMovable) 0.40f else 0.335f), glow = isMovable, glowAlpha = pulse)
            }
        }
        // Interpolated moving token: smooth lerp + hop (scale follows sin curve)
        if (animToken != null && animFrom != null && animTo != null) {
            val t = animProgress.coerceIn(0f, 1f)
            val x = animFrom.first + (animTo.first - animFrom.first) * t
            val y = animFrom.second + (animTo.second - animFrom.second) * t
            val hop = sin(t * PI.toFloat())
            val center = Offset(x * cell, (y - hop * 0.18f) * cell)
            token(center, animToken.first, cell * (0.36f + hop * 0.07f), glow = true, glowAlpha = 0.9f)
        }
        // Captured token flying home (arc)
        if (ghost != null && ghost.progress < 1f) {
            val t = ghost.progress.coerceIn(0f, 1f)
            val x = ghost.from.first + (ghost.to.first - ghost.from.first) * t
            val y = ghost.from.second + (ghost.to.second - ghost.from.second) * t - sin(t * PI.toFloat()) * 1.1f
            token(Offset(x * cell, y * cell), ghost.player, cell * 0.36f, glow = true, glowAlpha = 0.7f)
        }
        // Home celebration burst
        if (celebCell != null) {
            val cc = Offset(celebCell.first * cell, celebCell.second * cell)
            drawCircle(SoftGold, cell * (0.5f + pulse * 0.45f), cc, alpha = 1f - pulse * 0.6f, style = Stroke(4f))
            for (k in 0 until 8) { val ang = k * PI / 4
                drawCircle(SoftGold, 4f, cc + Offset((kotlin.math.cos(ang) * cell * (0.4f + pulse * 0.5f)).toFloat(), (kotlin.math.sin(ang) * cell * (0.4f + pulse * 0.5f)).toFloat()), alpha = 0.9f) }
        }
    }
}