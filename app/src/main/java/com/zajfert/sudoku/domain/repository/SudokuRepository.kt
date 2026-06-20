package com.zajfert.sudoku.domain.repository

import com.zajfert.sudoku.domain.model.Difficulty
import com.zajfert.sudoku.domain.model.SudokuGame

interface SudokuRepository {
    suspend fun createGame(difficulty: Difficulty): SudokuGame
    suspend fun getSavedGame(): SudokuGame?
    suspend fun saveGame(game: SudokuGame)
    suspend fun clearGame()
}

