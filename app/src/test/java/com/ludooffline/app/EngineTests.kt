package com.ludooffline.app

import com.ludooffline.app.ludo.LudoEngine
import com.ludooffline.app.ludo.LudoRules
import com.ludooffline.app.ludo.LudoState
import com.ludooffline.app.snakes.SnakesEngine
import com.ludooffline.app.snakes.SnakesState
import com.ludooffline.app.snakes.snakesCell
import org.junit.Assert.*
import org.junit.Test

class LudoEngineTest {
    private fun game(n: Int = 2) = LudoEngine.newGame((1..n).map { "Player $it" })

    @Test fun sixRequiredToLeaveYard() {
        val s = game()
        assertTrue(s.movable(5).isEmpty())
        assertEquals(4, s.movable(6).size)
    }
    @Test fun leavingYardPlacesTokenAtStartAndGrantsExtraTurn() {
        val s = LudoEngine.move(game(), 0, 6)
        assertEquals(0, s.tokens[0][0])
        assertEquals("extra", s.lastEvent)
        assertEquals(0, s.current) // extra turn: same player
    }
    @Test fun normalMoveAdvancesAndPassesTurn() {
        var s = LudoEngine.move(game(), 0, 6)
        s = LudoEngine.move(s, 0, 3)
        assertEquals(3, s.tokens[0][0])
        assertEquals(1, s.current)
    }
    @Test fun captureSendsOpponentBackToYard() {
        // P1 token at progress 10 (abs 10). P2 (offset 13) token at progress 50 -> abs (13+50)%52 = 11. Not same.
        // Construct directly: P2 token progress 49 -> abs 10? (13+49)%52=10 yes.
        val s = LudoState(listOf("A", "B"), listOf(listOf(7, -1, -1, -1), listOf(49, -1, -1, -1)), current = 0)
        // P1 at progress 7 (abs 7), roll 3 -> abs 10 captures P2
        val r = LudoEngine.move(s, 0, 3)
        assertEquals(-1, r.tokens[1][0])
        assertEquals(10, r.tokens[0][0])
        assertEquals("capture", r.lastEvent)
        assertEquals(0, r.current) // capture grants extra turn
    }
    @Test fun safeSquarePreventsCapture() {
        // Safe abs squares include 8. P2 token: (13+p)%52=8 -> p=47. P1 rolls from 5 by 3 -> abs 8.
        val s = LudoState(listOf("A", "B"), listOf(listOf(5, -1, -1, -1), listOf(47, -1, -1, -1)), current = 0)
        val r = LudoEngine.move(s, 0, 3)
        assertEquals(47, r.tokens[1][0]) // untouched
        assertEquals(1, r.current)
    }
    @Test fun startSquareIsSafe() {
        // P2 start abs 13 is safe. P1 progress: abs 13 -> progress 13. From 10 roll 3.
        val s = LudoState(listOf("A", "B"), listOf(listOf(10, -1, -1, -1), listOf(0, -1, -1, -1)), current = 0)
        val r = LudoEngine.move(s, 0, 3)
        assertEquals(0, r.tokens[1][0])
    }
    @Test fun exactRollRequiredToFinish() {
        val s = LudoState(listOf("A", "B"), listOf(listOf(53, -1, -1, -1), listOf(-1, -1, -1, -1)), current = 0)
        assertFalse(s.movable(4).contains(0)) // 53+4=57 > 56
        assertTrue(s.movable(3).contains(0))
        val r = LudoEngine.move(s, 0, 3)
        assertEquals(LudoRules.FINISH, r.tokens[0][0])
        assertEquals("home", r.lastEvent)
    }
    @Test fun homeColumnIsNotCapturableAndProgresses() {
        val s = LudoState(listOf("A", "B"), listOf(listOf(50, -1, -1, -1), listOf(-1, -1, -1, -1)), current = 0)
        val r = LudoEngine.move(s, 0, 2) // enters home column at 52
        assertEquals(52, r.tokens[0][0])
    }
    @Test fun winWhenAllFourHome() {
        val s = LudoState(listOf("A", "B"), listOf(listOf(56, 56, 56, 54), listOf(-1, -1, -1, -1)), current = 0)
        val r = LudoEngine.move(s, 3, 2)
        assertEquals(0, r.winner)
    }
    @Test fun passRotatesTurn() {
        val r = LudoEngine.pass(game(3), 4)
        assertEquals(1, r.current)
        assertEquals(0, r.consecutiveSixes)
    }
    @Test fun supportsThreeAndFourPlayers() {
        assertEquals(3, game(3).playerCount)
        assertEquals(4, game(4).playerCount)
        assertEquals(4, game(4).tokens.size)
    }
    @Test fun jsonRoundTrip() {
        var s = LudoEngine.move(game(3), 1, 6)
        s = LudoEngine.move(s, 1, 4)
        val back = LudoEngine.fromJson(LudoEngine.toJson(s))!!
        assertEquals(s.playerNames, back.playerNames)
        assertEquals(s.tokens, back.tokens)
        assertEquals(s.current, back.current)
    }
    @Test fun absoluteOffsets() {
        assertEquals(0, LudoRules.absolute(0, 0))
        assertEquals(13, LudoRules.absolute(1, 0))
        assertEquals(26, LudoRules.absolute(2, 0))
        assertEquals(39, LudoRules.absolute(3, 0))
        assertEquals(0, LudoRules.absolute(1, 39)) // wraps
    }
}

class SnakesEngineTest {
    private fun game(n: Int = 2) = SnakesEngine.newGame((1..n).map { "Player $it" })

    @Test fun ladderClimbs() {
        val s = SnakesState(listOf("A", "B"), listOf(1, 0), current = 0)
        val r = SnakesEngine.move(s, 1) // lands on 2 -> ladder to 38
        assertEquals(38, r.positions[0])
        assertEquals("ladder", r.lastEvent)
        assertEquals(1, r.current)
    }
    @Test fun snakeSlides() {
        val s = SnakesState(listOf("A", "B"), listOf(13, 0), current = 0)
        val r = SnakesEngine.move(s, 3) // 16 -> snake to 6
        assertEquals(6, r.positions[0])
        assertEquals("snake", r.lastEvent)
    }
    @Test fun exactRollFor100OvershootStays() {
        val s = SnakesState(listOf("A", "B"), listOf(97, 0), current = 0)
        val r = SnakesEngine.move(s, 5) // 102 > 100: stay
        assertEquals(97, r.positions[0])
        assertEquals("overshoot", r.lastEvent)
        assertEquals(1, r.current)
        assertNull(r.winner)
    }
    @Test fun exactRollWins() {
        val s = SnakesState(listOf("A", "B"), listOf(97, 0), current = 0)
        val r = SnakesEngine.move(s, 3)
        assertEquals(100, r.positions[0])
        assertEquals(0, r.winner)
    }
    @Test fun ladderTo100Wins() {
        val s = SnakesState(listOf("A", "B"), listOf(76, 0), current = 0)
        val r = SnakesEngine.move(s, 4) // 80 -> ladder to 100
        assertEquals(100, r.positions[0])
        assertEquals(0, r.winner)
    }
    @Test fun sixGrantsExtraTurn() {
        val r = SnakesEngine.move(game(), 6)
        assertEquals(6, r.positions[0])
        assertEquals(0, r.current)
    }
    @Test fun turnRotatesFor234Players() {
        var s = game(4)
        repeat(4) { s = SnakesEngine.move(s, 1) }
        assertEquals(0, s.current) // full round (note: landing squares avoid ladders from 0+1=1)
    }
    @Test fun jsonRoundTrip() {
        var s = SnakesEngine.move(game(3), 4) // 0+4=4 -> ladder to 14
        s = SnakesEngine.move(s, 2)
        val back = SnakesEngine.fromJson(SnakesEngine.toJson(s))!!
        assertEquals(s.positions, back.positions)
        assertEquals(s.current, back.current)
        assertEquals(s.playerNames, back.playerNames)
    }
    @Test fun boardGeometry() {
        assertEquals(0.5f to 9.5f, snakesCell(1))   // bottom-left
        assertEquals(9.5f to 9.5f, snakesCell(10))  // bottom-right
        assertEquals(9.5f to 8.5f, snakesCell(11))  // row 2 runs right-to-left
        assertEquals(0.5f to 8.5f, snakesCell(20))
        assertEquals(0.5f to 0.5f, snakesCell(100)) // top-left
        assertEquals(9.5f to 0.5f, snakesCell(91))
    }
    @Test fun allSnakesGoDownAndLaddersGoUp() {
        com.ludooffline.app.snakes.SnakesRules.SNAKES.forEach { (h, t) -> assertTrue(h > t) }
        com.ludooffline.app.snakes.SnakesRules.LADDERS.forEach { (b, t) -> assertTrue(t > b) }
    }
}
