package com.zajfert.sudoku.domain.usecase

import com.zajfert.sudoku.domain.model.Difficulty
import com.zajfert.sudoku.domain.repository.SudokuRepository

class StartNewGameUseCase(
    private val repository: SudokuRepository,
) {
    suspend operator fun invoke(difficulty: Difficulty) = repository.createGame(difficulty)
}

