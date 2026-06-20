package com.zajfert.sudoku.di

import android.content.Context
import com.zajfert.sudoku.data.repository.SudokuRepositoryImpl
import com.zajfert.sudoku.domain.repository.SudokuRepository
import com.zajfert.sudoku.domain.usecase.ClearGameUseCase
import com.zajfert.sudoku.domain.usecase.GetSavedGameUseCase
import com.zajfert.sudoku.domain.usecase.SaveGameUseCase
import com.zajfert.sudoku.domain.usecase.StartNewGameUseCase

class AppModule(context: Context) {
    private val repository: SudokuRepository = SudokuRepositoryImpl(context)

    val startNewGameUseCase = StartNewGameUseCase(repository)
    val getSavedGameUseCase = GetSavedGameUseCase(repository)
    val saveGameUseCase = SaveGameUseCase(repository)

    val clearGameUseCase = ClearGameUseCase(repository)
}

