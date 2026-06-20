package com.zajfert.sudoku.domain.engine

import com.zajfert.sudoku.domain.model.CellSnapshot
import com.zajfert.sudoku.domain.model.Difficulty
import com.zajfert.sudoku.domain.model.Move
import com.zajfert.sudoku.domain.model.SudokuCell
import com.zajfert.sudoku.domain.model.SudokuGame

object SudokuGameEngine {
    fun createGame(
        difficulty: Difficulty,
        puzzle: List<Int>,
        solution: List<Int>,
    ): SudokuGame {
        require(puzzle.size == 81) { "Puzzle must contain 81 values." }
        require(solution.size == 81) { "Solution must contain 81 values." }

        return SudokuGame(
            difficulty = difficulty,
            cells = puzzle.map { value ->
                SudokuCell(
                    value = value,
                    given = value != 0,
                )
            },
            solution = solution,
            isCompleted = puzzle == solution,
        )
    }

    fun selectCell(game: SudokuGame, index: Int): SudokuGame {
        if (game.isCompleted) return game
        if (index !in 0 until game.cells.size) return game
        return game.copy(selectedIndex = index)
    }

    fun toggleNoteMode(game: SudokuGame): SudokuGame {
        return game.copy(noteMode = !game.noteMode)
    }

    fun clearSelectedCell(game: SudokuGame): SudokuGame {
        val index = game.selectedIndex ?: return game
        val cell = game.cells[index]
        if (cell.given || game.isCompleted) return game

        val cleared = cell.copy(value = 0, notes = emptySet())
        if (cleared == cell) return game

        return applyCellUpdate(game, index, cleared)
    }

    fun applyDigit(game: SudokuGame, digit: Int): SudokuGame {
        if (digit !in 1..9) return game

        val index = game.selectedIndex ?: return game
        val cell = game.cells[index]
        if (cell.given || game.isCompleted) return game

        val updatedCell = if (game.noteMode) {
            if (cell.value != 0) return game
            val updatedNotes = cell.notes.toMutableSet().apply {
                if (contains(digit)) {
                    remove(digit)
                } else if (size < 4) {
                    add(digit)
                }
            }
            cell.copy(notes = updatedNotes)
        } else {
            cell.copy(value = digit, notes = emptySet())
        }

        if (updatedCell == cell) return game
        return applyCellUpdate(game, index, updatedCell)
    }

    fun undo(game: SudokuGame): SudokuGame {
        if (game.isCompleted) return game
        val lastMove = game.moves.lastOrNull() ?: return game
        val restoredCells = game.cells.toMutableList().apply {
            this[lastMove.cellIndex] = this[lastMove.cellIndex].copy(
                value = lastMove.before.value,
                notes = lastMove.before.notes,
            )
        }

        val updatedGame = game.copy(
            cells = restoredCells,
            selectedIndex = lastMove.cellIndex,
            moves = game.moves.dropLast(1),
        )

        return updatedGame.copy(isCompleted = isSolved(updatedGame))
    }

    fun tick(game: SudokuGame): SudokuGame {
        if (game.isCompleted) return game
        return game.copy(elapsedSeconds = game.elapsedSeconds + 1)
    }

    fun isSolved(game: SudokuGame): Boolean {
        game.cells.forEachIndexed { index, cell ->
            if (cell.value == 0) return false
            if (isCellConflicting(game, index)) return false
        }
        return true
    }

    private fun isCellConflicting(game: SudokuGame, index: Int): Boolean {
        val value = game.cells[index].value
        if (value == 0) return false

        val row = index / 9
        val column = index % 9

        for (otherIndex in game.cells.indices) {
            if (otherIndex == index || game.cells[otherIndex].value != value) continue

            val otherRow = otherIndex / 9
            val otherColumn = otherIndex % 9
            if (row == otherRow || column == otherColumn || (row / 3 == otherRow / 3 && column / 3 == otherColumn / 3)) {
                return true
            }
        }

        return false
    }

    private fun applyCellUpdate(
        game: SudokuGame,
        index: Int,
        updatedCell: SudokuCell,
    ): SudokuGame {
        val previousCell = game.cells[index]
        val updatedCells = game.cells.toMutableList().apply {
            this[index] = updatedCell
        }

        val updatedGame = game.copy(
            cells = updatedCells,
            moves = game.moves + Move(
                cellIndex = index,
                before = previousCell.snapshot(),
                after = updatedCell.snapshot(),
            ),
        )

        val isCompleted = isSolved(updatedGame)
        return updatedGame.copy(
            isCompleted = isCompleted,
            selectedIndex = if (isCompleted) null else game.selectedIndex
        )
    }

    private fun SudokuCell.snapshot(): CellSnapshot = CellSnapshot(
        value = value,
        notes = notes,
    )
}

