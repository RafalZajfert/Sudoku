package com.zajfert.sudoku.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zajfert.sudoku.di.AppModule
import com.zajfert.sudoku.domain.engine.SudokuGameEngine
import com.zajfert.sudoku.domain.model.Difficulty
import com.zajfert.sudoku.domain.model.SudokuGame
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SudokuViewModel(
    private val appModule: AppModule,
) : ViewModel() {
    private val _uiState = MutableStateFlow(SudokuUiState())
    val uiState: StateFlow<SudokuUiState> = _uiState.asStateFlow()

    private var isGameScreenActive = false

    init {
        loadSavedGame()
        startTimerLoop()
    }

    fun startNewGame(difficulty: Difficulty) {
        _uiState.update {
            it.copy(
                isLoading = true,
                game = null,
                showCompletionDialog = false,
            )
        }

        viewModelScope.launch {
            val game = appModule.startNewGameUseCase(difficulty)
            _uiState.update {
                it.copy(
                    isLoading = false,
                    hasSavedGame = true,
                    game = game,
                    showCompletionDialog = false,
                )
            }
            persistGame(game)
        }
    }

    fun selectCell(index: Int) = mutateGame { game ->
        SudokuGameEngine.selectCell(game, index)
    }

    fun toggleNoteMode() = mutateGame { game ->
        SudokuGameEngine.toggleNoteMode(game)
    }

    fun clearSelectedCell() = mutateGame { game ->
        SudokuGameEngine.clearSelectedCell(game)
    }

    fun applyDigit(digit: Int) = mutateGame { game ->
        SudokuGameEngine.applyDigit(game, digit)
    }

    fun undoLastMove() = mutateGame { game ->
        SudokuGameEngine.undo(game)
    }

    fun dismissCompletionDialog() {
        _uiState.update { it.copy(showCompletionDialog = false) }
    }

    fun setGameScreenActive(active: Boolean) {
        isGameScreenActive = active
    }

    private fun loadSavedGame() {
        viewModelScope.launch {
            val savedGame = appModule.getSavedGameUseCase()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    hasSavedGame = savedGame != null,
                    game = savedGame,
                )
            }
        }
    }

    private fun mutateGame(transform: (SudokuGame) -> SudokuGame) {
        val currentGame = _uiState.value.game ?: return
        val updatedGame = transform(currentGame)
        if (updatedGame == currentGame) return

        val becameCompleted = !currentGame.isCompleted && updatedGame.isCompleted
        _uiState.update {
            it.copy(
                hasSavedGame = !updatedGame.isCompleted,
                game = updatedGame,
                showCompletionDialog = it.showCompletionDialog || becameCompleted,
            )
        }
        persistGame(updatedGame)
    }

    private fun persistGame(game: SudokuGame) {
        viewModelScope.launch {
            if (game.isCompleted) {
                appModule.clearGameUseCase()
                return@launch
            }
            appModule.saveGameUseCase(game)
        }
    }

    private fun startTimerLoop() {
        viewModelScope.launch {
            while (isActive) {
                delay(1_000)
                val currentGame = _uiState.value.game ?: continue
                if (!isGameScreenActive || currentGame.isCompleted) continue

                val updatedGame = SudokuGameEngine.tick(currentGame)
                _uiState.update { it.copy(game = updatedGame) }
                persistGame(updatedGame)
            }
        }
    }

    companion object {
        fun factory(appModule: AppModule): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    require(modelClass.isAssignableFrom(SudokuViewModel::class.java)) {
                        "Unknown ViewModel class: ${modelClass.name}"
                    }
                    return SudokuViewModel(appModule) as T
                }
            }
    }
}

