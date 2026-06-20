package com.zajfert.sudoku.domain.usecase

import com.zajfert.sudoku.domain.model.SudokuGame
import com.zajfert.sudoku.domain.repository.SudokuRepository

class SaveGameUseCase(
    private val repository: SudokuRepository,
) {
    suspend operator fun invoke(game: SudokuGame) = repository.saveGame(game)
}

