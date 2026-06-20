package com.zajfert.sudoku.domain.engine

import com.zajfert.sudoku.domain.model.Difficulty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SudokuGameEngineTest {
    private val puzzle = listOf(
        5, 3, 0, 0, 7, 0, 0, 0, 0,
        6, 0, 0, 1, 9, 5, 0, 0, 0,
        0, 9, 8, 0, 0, 0, 0, 6, 0,
        8, 0, 0, 0, 6, 0, 0, 0, 3,
        4, 0, 0, 8, 0, 3, 0, 0, 1,
        7, 0, 0, 0, 2, 0, 0, 0, 6,
        0, 6, 0, 0, 0, 0, 2, 8, 0,
        0, 0, 0, 4, 1, 9, 0, 0, 5,
        0, 0, 0, 0, 8, 0, 0, 7, 9,
    )

    private val solution = listOf(
        5, 3, 4, 6, 7, 8, 9, 1, 2,
        6, 7, 2, 1, 9, 5, 3, 4, 8,
        1, 9, 8, 3, 4, 2, 5, 6, 7,
        8, 5, 9, 7, 6, 1, 4, 2, 3,
        4, 2, 6, 8, 5, 3, 7, 9, 1,
        7, 1, 3, 9, 2, 4, 8, 5, 6,
        9, 6, 1, 5, 3, 7, 2, 8, 4,
        2, 8, 7, 4, 1, 9, 6, 3, 5,
        3, 4, 5, 2, 8, 6, 1, 7, 9,
    )

    @Test
    fun `note mode allows at most four notes and toggles note removal`() {
        var game = SudokuGameEngine.createGame(Difficulty.EASY, puzzle, solution)
        game = SudokuGameEngine.selectCell(game, 2)
        game = SudokuGameEngine.toggleNoteMode(game)

        listOf(1, 3, 4, 7, 9).forEach { digit ->
            game = SudokuGameEngine.applyDigit(game, digit)
        }

        assertEquals(setOf(1, 3, 4, 7), game.cells[2].notes)

        game = SudokuGameEngine.applyDigit(game, 3)
        assertEquals(setOf(1, 4, 7), game.cells[2].notes)
    }

    @Test
    fun `undo restores previous editable cell state`() {
        var game = SudokuGameEngine.createGame(Difficulty.EASY, puzzle, solution)
        game = SudokuGameEngine.selectCell(game, 2)
        game = SudokuGameEngine.applyDigit(game, 4)

        assertEquals(4, game.cells[2].value)
        assertTrue(game.moves.isNotEmpty())

        game = SudokuGameEngine.undo(game)

        assertEquals(0, game.cells[2].value)
        assertTrue(game.moves.isEmpty())
        assertFalse(game.isCompleted)
    }

    @Test
    fun `game is marked completed after filling final missing value`() {
        val almostSolved = solution.toMutableList().apply { this[80] = 0 }
        var game = SudokuGameEngine.createGame(Difficulty.MEDIUM, almostSolved, solution)
        game = SudokuGameEngine.selectCell(game, 80)
        game = SudokuGameEngine.applyDigit(game, 9)

        assertTrue(game.isCompleted)
        assertEquals(9, game.cells[80].value)
    }
}

