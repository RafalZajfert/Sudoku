package com.zajfert.sudoku.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.runtime.collectAsState
import com.zajfert.sudoku.domain.model.Difficulty
import com.zajfert.sudoku.presentation.SudokuViewModel
import com.zajfert.sudoku.ui.screen.GameScreen
import com.zajfert.sudoku.ui.screen.WelcomeScreen

private enum class AppRoute {
    Welcome,
    Game,
}

@Composable
fun SudokuApp(
    viewModel: SudokuViewModel,
) {
    val uiState by viewModel.uiState.collectAsState()
    var route by remember { mutableStateOf(AppRoute.Welcome) }
    when (route) {
        AppRoute.Welcome -> WelcomeScreen(
            isLoading = uiState.isLoading,
            hasSavedGame = uiState.hasSavedGame,
            onStartNewGame = { difficulty: Difficulty ->
                viewModel.startNewGame(difficulty)
                route = AppRoute.Game
            },
            onContinue = {
                route = AppRoute.Game
            },
        )

        AppRoute.Game -> {
            BackHandler {
                viewModel.setGameScreenActive(false)
                route = AppRoute.Welcome
            }
            GameScreen(
                uiState = uiState,
                onBack = {
                    viewModel.setGameScreenActive(false)
                    route = AppRoute.Welcome
                },
                onCellSelected = viewModel::selectCell,
                onDigitSelected = viewModel::applyDigit,
                onClear = viewModel::clearSelectedCell,
                onUndo = viewModel::undoLastMove,
                onToggleNoteMode = viewModel::toggleNoteMode,
                onGameScreenActiveChanged = viewModel::setGameScreenActive,
                onCompletionDialogDismiss = viewModel::dismissCompletionDialog,
            )
        }
    }
}

