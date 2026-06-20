package com.zajfert.sudoku.presentation

import com.zajfert.sudoku.domain.model.SudokuGame

data class SudokuUiState(
    val isLoading: Boolean = true,
    val hasSavedGame: Boolean = false,
    val game: SudokuGame? = null,
    val showCompletionDialog: Boolean = false,
)

