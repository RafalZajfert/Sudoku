package com.zajfert.sudoku.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.mudita.mmd.components.bottom_sheet.ModalBottomSheetMMD
import com.mudita.mmd.components.bottom_sheet.rememberModalBottomSheetMMDState
import com.mudita.mmd.components.buttons.ButtonMMD
import com.mudita.mmd.components.buttons.OutlinedButtonMMD
import com.zajfert.sudoku.domain.model.Difficulty
import com.zajfert.sudoku.domain.model.SudokuCell
import com.zajfert.sudoku.domain.model.SudokuGame
import com.zajfert.sudoku.presentation.SudokuUiState
import com.zajfert.sudoku.ui.components.SudokuBoard
import com.zajfert.sudoku.ui.theme.PureBlack
import com.zajfert.sudoku.ui.theme.PureWhite
import com.zajfert.sudoku.ui.theme.SudokuTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    uiState: SudokuUiState,
    onBack: () -> Unit,
    onCellSelected: (Int) -> Unit,
    onDigitSelected: (Int) -> Unit,
    onClear: () -> Unit,
    onUndo: () -> Unit,
    onToggleNoteMode: () -> Unit,
    onGameScreenActiveChanged: (Boolean) -> Unit,
    onCompletionDialogDismiss: () -> Unit,
) {
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START,
                Lifecycle.Event.ON_RESUME -> onGameScreenActiveChanged(true)

                Lifecycle.Event.ON_STOP,
                Lifecycle.Event.ON_PAUSE -> onGameScreenActiveChanged(false)

                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)
        onGameScreenActiveChanged(true)

        onDispose {
            onGameScreenActiveChanged(false)
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PureWhite,
                    titleContentColor = PureBlack,
                    navigationIconContentColor = PureBlack,
                ),
                title = {
                    Column {
                        Text(text = "Sudoku", fontWeight = FontWeight.Bold)
                        uiState.game?.let { game ->
                            Text(
                                text = "${game.difficulty.title} • ${formatElapsedTime(game.elapsedSeconds)} • ${if (game.noteMode) "Notes On" else "Notes Off"}",
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        when {
            uiState.isLoading && uiState.game == null -> LoadingGame(
                modifier = Modifier.padding(
                    innerPadding
                )
            )

            uiState.game != null -> GameContent(
                game = uiState.game,
                modifier = Modifier.padding(innerPadding),
                onCellSelected = onCellSelected,
                onDigitSelected = onDigitSelected,
                onClear = onClear,
                onUndo = onUndo,
                onToggleNoteMode = onToggleNoteMode,
            )

            else -> EmptyGameState(
                modifier = Modifier.padding(innerPadding),
                onBack = onBack,
            )
        }
    }

    if (uiState.showCompletionDialog) {
        ModalBottomSheetMMD(
            onDismissRequest = onCompletionDialogDismiss,
            containerColor = PureWhite,
            sheetState = rememberModalBottomSheetMMDState(skipPartiallyExpanded = true),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Puzzle solved",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(text = "Congratulations! You completed the Sudoku board correctly.")
                OutlinedButton(
                    onClick = onCompletionDialogDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(2.dp, PureBlack),
                    colors = monoOutlinedButtonColors(),
                ) {
                    Text(text = "Awesome")
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun LoadingGame(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "Generating your puzzle...",
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun EmptyGameState(
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(text = "No active game available.")
            OutlinedButton(
                onClick = onBack,
                border = BorderStroke(2.dp, PureBlack),
                colors = monoOutlinedButtonColors(),
            ) {
                Text(text = "Go back")
            }
        }
    }
}

@Composable
private fun GameContent(
    game: SudokuGame,
    modifier: Modifier = Modifier,
    onCellSelected: (Int) -> Unit,
    onDigitSelected: (Int) -> Unit,
    onClear: () -> Unit,
    onUndo: () -> Unit,
    onToggleNoteMode: () -> Unit,
) {
    val selectedCell = game.selectedIndex?.let { game.cells[it] }
    val isEditableSelection = selectedCell != null && !selectedCell.given

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {

        SudokuBoard(
            game = game,
            onCellSelected = onCellSelected,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButtonMMD(
                onClick = onUndo,
                modifier = Modifier.weight(1f),
                enabled = game.moves.isNotEmpty(),
                border = BorderStroke(1.5.dp, PureBlack),
                shape = RoundedCornerShape(50),
                colors = monoOutlinedButtonColors(),
            ) {
                Text(text = "Undo")
            }
            OutlinedButtonMMD(
                onClick = onClear,
                modifier = Modifier.weight(1f),
                enabled = isEditableSelection,
                border = BorderStroke(2.dp, PureBlack),
                shape = RoundedCornerShape(50),
                colors = monoOutlinedButtonColors(),
            ) {
                Text(text = "Clear")
            }
            if (game.noteMode) {
                ButtonMMD(
                    onClick = onToggleNoteMode,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(50),
                    colors = monoButtonColors(),
                ) {
                    Text(
                        text = "Notes",
                        fontWeight = if (game.noteMode) FontWeight.Bold else FontWeight.Normal,
                    )
                }
            } else {
                OutlinedButtonMMD(
                    onClick = onToggleNoteMode,
                    modifier = Modifier.weight(1f),
                    border = BorderStroke(2.dp, PureBlack),
                    shape = RoundedCornerShape(50),
                    colors = monoOutlinedButtonColors(),
                ) {
                    Text(
                        text = "Notes",
                        fontWeight = if (game.noteMode) FontWeight.Bold else FontWeight.Normal,
                    )
                }
            }
        }

        NumberPad(
            enabled = isEditableSelection,
            onDigitSelected = onDigitSelected,
        )

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun NumberPad(
    enabled: Boolean,
    onDigitSelected: (Int) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        (1..9).forEach { digit ->
            OutlinedButton(
                onClick = { onDigitSelected(digit) },
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(1f),
                enabled = enabled,
                contentPadding = PaddingValues(0.dp),
                border = BorderStroke(1.5.dp, PureBlack),
                colors = monoOutlinedButtonColors(),
            ) {
                Text(text = digit.toString(), style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}

@Composable
private fun monoOutlinedButtonColors() = ButtonDefaults.outlinedButtonColors(
    containerColor = PureWhite,
    contentColor = PureBlack,
    disabledContainerColor = PureWhite,
    disabledContentColor = PureBlack,
)

@Composable
private fun monoButtonColors() = ButtonDefaults
    .buttonColors(
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        disabledContainerColor = MaterialTheme.colorScheme.primary,
        disabledContentColor = MaterialTheme.colorScheme.onPrimary,
    )

@Preview
@Composable
private fun GameContentPreview() {
    SudokuTheme {
        GameScreen(
            uiState = SudokuUiState(
                game = SudokuGame(
                    cells = List(81) { index ->
                        SudokuCell(
                            value = index / 9 + 1,
                            given = index % 9 == 0,
                        )
                    },
                    selectedIndex = 10,
                    moves = listOf(),
                    noteMode = true,
                    difficulty = Difficulty.MEDIUM,
                    solution = List(81) { index -> (index / 9 + 1) },
                ),
                isLoading = false,
                hasSavedGame = false,
            ),
            onBack = {},
            onCellSelected = {},
            onDigitSelected = {},
            onClear = {},
            onUndo = {},
            onToggleNoteMode = {},
            onGameScreenActiveChanged = {},
            onCompletionDialogDismiss = {},
        )
    }
}

private fun formatElapsedTime(totalSeconds: Long): String {
    val hours = totalSeconds / 3_600
    val minutes = (totalSeconds % 3_600) / 60
    val seconds = totalSeconds % 60

    return if (hours > 0) {
        "%d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%02d:%02d".format(minutes, seconds)
    }
}

