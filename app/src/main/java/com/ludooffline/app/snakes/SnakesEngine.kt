package com.ludooffline.app.snakes

/** Square 1 is bottom-left; rows alternate direction (boustrophedon). Returns centre in cell units (col,row from top-left). */
fun snakesCell(square: Int): Pair<Float, Float> {
    require(square in 1..100)
    val idx = square - 1
    val rowFromBottom = idx / 10
    val posInRow = idx % 10
    val col = if (rowFromBottom % 2 == 0) posInRow else 9 - posInRow
    val rowFromTop = 9 - rowFromBottom
    return (col + 0.5f) to (rowFromTop + 0.5f)
}

object SnakesRules {
    val LADDERS = mapOf(2 to 38, 4 to 14, 9 to 31, 21 to 42, 28 to 84, 36 to 44, 51 to 67, 71 to 91, 80 to 100)
    val SNAKES = mapOf(16 to 6, 47 to 26, 49 to 11, 56 to 53, 62 to 19, 64 to 60, 87 to 24, 93 to 73, 95 to 75, 99 to 78)
}
data class SnakesState(
    val playerNames: List<String> = listOf("Player 1", "Player 2"),
    val positions: List<Int> = playerNames.map { 0 }, // 0 = off board (before square 1)
    val current: Int = 0,
    val winner: Int? = null,
    val lastEvent: String = "",
    val lastFrom: Int = 0, val lastTo: Int = 0
) { val playerCount get() = playerNames.size }

object SnakesEngine {
    fun newGame(names: List<String>): SnakesState { require(names.size in 2..4); return SnakesState(names, names.map { 0 }) }
    /** Move current player by dice. Exact roll required for 100: overshoot = stay (no bounce, stated rule). */
    fun move(state: SnakesState, diceValue: Int): SnakesState {
        require(diceValue in 1..6); check(state.winner == null)
        val me = state.current
        val from = state.positions[me]
        val tentative = from + diceValue
        if (tentative > 100) {
            return state.copy(current = (me + 1) % state.playerCount, lastEvent = "overshoot", lastFrom = from, lastTo = from)
        }
        var dest = tentative; var event = "move"
        SnakesRules.LADDERS[tentative]?.let { dest = it; event = "ladder" }
        SnakesRules.SNAKES[tentative]?.let { dest = it; event = "snake" }
        val pos = state.positions.toMutableList(); pos[me] = dest
        val won = dest == 100
        if (won) event = "win"
        // Traditional: rolling a six grants another turn.
        val extra = diceValue == 6 && !won
        if (extra) event = if (event == "move") "extra" else event
        return state.copy(positions = pos, current = if (extra) me else (me + 1) % state.playerCount,
            winner = if (won) me else null, lastEvent = event, lastFrom = from, lastTo = dest)
    }
    fun toJson(s: SnakesState): String {
        val names = s.playerNames.joinToString(",") { "\"" + it.replace("\"", "") + "\"" }
        return "{\"type\":\"SNAKES\",\"names\":[$names],\"positions\":[${s.positions.joinToString(",")}],\"current\":${s.current},\"winner\":${s.winner?.toString() ?: "null"}}"
    }
    fun fromJson(json: String): SnakesState? = try {
        val names = Regex("\"names\":\\[(.*?)]").find(json)!!.groupValues[1].split(",").map { it.trim().trim('"') }.filter { it.isNotEmpty() }
        val pos = Regex("\"positions\":\\[([0-9,]+)]").find(json)!!.groupValues[1].split(",").map { it.toInt() }
        val cur = Regex("\"current\":(\\d+)").find(json)!!.groupValues[1].toInt()
        val winRaw = Regex("\"winner\":(null|\\d+)").find(json)?.groupValues?.get(1)
        SnakesState(names, pos, cur, if (winRaw == null || winRaw == "null") null else winRaw.toInt())
    } catch (e: Exception) { null }
}
