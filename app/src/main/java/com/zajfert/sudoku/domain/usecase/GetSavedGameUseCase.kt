package com.zajfert.sudoku.domain.usecase

import com.zajfert.sudoku.domain.repository.SudokuRepository

class GetSavedGameUseCase(
    private val repository: SudokuRepository,
) {
    suspend operator fun invoke() = repository.getSavedGame()
}

