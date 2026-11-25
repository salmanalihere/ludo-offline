package com.ludooffline.app.ludo

/**
 * Pure Ludo engine (no Android deps, unit-testable).
 * Token progress: -1 = yard, 0..50 = main track steps from own start, 51..55 = home column, 56 = finished.
 * Absolute track square = (startOffset[player] + progress) % 52 for progress in 0..50.
 */
object LudoRules {
    val START_OFFSETS = intArrayOf(0, 13, 26, 39) // indexed by colour slot in play order mapping below
    // Colour slots: players use colours in order Red(0), Green(1), Yellow(2), Blue(3) but board quadrants:
    // We map player i -> colour i, start offsets: Red 0, Green 13, Yellow 26, Blue 39.
    val SAFE = setOf(0, 8, 13, 21, 26, 34, 39, 47)
    const val FINISH = 56
    fun absolute(player: Int, progress: Int): Int = (START_OFFSETS[player] + progress) % 52
    fun isSafe(player: Int, progress: Int): Boolean = progress in 0..50 && absolute(player, progress) in SAFE
}

data class LudoState(
    val playerNames: List<String> = listOf("Player 1", "Player 2"),
    val tokens: List<List<Int>> = playerNames.map { List(4) { -1 } },
    val current: Int = 0,
    val dice: Int? = null,
    val consecutiveSixes: Int = 0,
    val winner: Int? = null,
    val lastEvent: String = ""
) {
    val playerCount get() = playerNames.size
    fun movable(diceValue: Int): List<Int> {
        if (winner != null) return emptyList()
        val mine = tokens[current]
        return mine.indices.filter { idx ->
            val p = mine[idx]
            when {
                p == LudoRules.FINISH -> false
                p == -1 -> diceValue == 6
                else -> p + diceValue <= LudoRules.FINISH
            }
        }
    }
}

sealed interface LudoMoveResult { val state: LudoState; val captured: Boolean; val finishedToken: Boolean; val extraTurn: Boolean }

object LudoEngine {
    fun newGame(names: List<String>): LudoState {
        require(names.size in 2..4)
        return LudoState(playerNames = names, tokens = names.map { List(4) { -1 } })
    }
    /** Apply a move of token [tokenIdx] by [diceValue]. Caller must ensure token is in state.movable(dice). */
    fun move(state: LudoState, tokenIdx: Int, diceValue: Int): LudoState {
        require(tokenIdx in state.movable(diceValue)) { "Illegal move" }
        val me = state.current
        val newTokens = state.tokens.map { it.toMutableList() }
        val from = newTokens[me][tokenIdx]
        val to = if (from == -1) 0 else from + diceValue
        newTokens[me][tokenIdx] = to
        var captured = false
        if (to in 0..50 && !LudoRules.isSafe(me, to)) {
            val abs = LudoRules.absolute(me, to)
            for (opp in newTokens.indices) {
                if (opp == me) continue
                for (t in newTokens[opp].indices) {
                    val op = newTokens[opp][t]
                    if (op in 0..50 && LudoRules.absolute(opp, op) == abs) { newTokens[opp][t] = -1; captured = true }
                }
            }
        }
        val finishedToken = to == LudoRules.FINISH
        val won = newTokens[me].all { it == LudoRules.FINISH }
        val sixes = if (diceValue == 6) state.consecutiveSixes + 1 else 0
        val extra = !won && (diceValue == 6 || captured || finishedToken)
        val next = if (extra) me else (me + 1) % state.playerCount
        val event = when { won -> "win"; captured -> "capture"; finishedToken -> "home"; diceValue == 6 -> "extra"; else -> "move" }
        return state.copy(tokens = newTokens.map { it.toList() }, current = next, dice = null,
            consecutiveSixes = if (extra) sixes else 0, winner = if (won) me else null, lastEvent = event)
    }
    /** Pass the turn when no move is possible (or three consecutive sixes forfeit the move). */
    fun pass(state: LudoState, diceValue: Int): LudoState {
        val sixes = if (diceValue == 6) state.consecutiveSixes + 1 else 0
        // Three sixes in a row: turn passes without moving (traditional rule).
        return state.copy(current = (state.current + 1) % state.playerCount, dice = null,
            consecutiveSixes = 0, lastEvent = "pass")
    }
    fun toJson(s: LudoState): String {
        val names = s.playerNames.joinToString(",") { "\"" + it.replace("\"", "") + "\"" }
        val toks = s.tokens.joinToString(",") { "[" + it.joinToString(",") + "]" }
        return "{\"type\":\"LUDO\",\"names\":[$names],\"tokens\":[$toks],\"current\":${s.current},\"sixes\":${s.consecutiveSixes},\"winner\":${s.winner?.toString() ?: "null"}}"
    }
    fun fromJson(json: String): LudoState? = try {
        val names = Regex("\"names\":\\[(.*?)]").find(json)!!.groupValues[1]
            .split(",").map { it.trim().trim('"') }.filter { it.isNotEmpty() }
        val tokBlock = Regex("\"tokens\":\\[(.*)],\"current\"").find(json)!!.groupValues[1]
        val tokens = Regex("\\[([-0-9,]+)]").findAll(tokBlock).map { m -> m.groupValues[1].split(",").map { it.toInt() } }.toList()
        val cur = Regex("\"current\":(\\d+)").find(json)!!.groupValues[1].toInt()
        val six = Regex("\"sixes\":(\\d+)").find(json)?.groupValues?.get(1)?.toInt() ?: 0
        val winRaw = Regex("\"winner\":(null|\\d+)").find(json)?.groupValues?.get(1)
        LudoState(names, tokens, cur, null, six, if (winRaw == null || winRaw == "null") null else winRaw.toInt())
    } catch (e: Exception) { null }
}
