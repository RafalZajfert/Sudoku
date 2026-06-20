package com.zajfert.sudoku.domain.usecase

import com.zajfert.sudoku.domain.repository.SudokuRepository

class ClearGameUseCase(
    private val repository: SudokuRepository,
) {
    suspend operator fun invoke() = repository.clearGame()
}

