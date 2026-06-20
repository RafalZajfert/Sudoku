package com.zajfert.sudoku.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mudita.mmd.components.bottom_sheet.ModalBottomSheetMMD
import com.mudita.mmd.components.bottom_sheet.rememberModalBottomSheetMMDState
import com.mudita.mmd.components.buttons.ButtonMMD
import com.mudita.mmd.components.buttons.OutlinedButtonMMD
import com.zajfert.sudoku.domain.model.Difficulty
import com.zajfert.sudoku.ui.components.SudokuLogo
import com.zajfert.sudoku.ui.theme.PureBlack
import com.zajfert.sudoku.ui.theme.PureWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WelcomeScreen(
    isLoading: Boolean,
    hasSavedGame: Boolean,
    onStartNewGame: (Difficulty) -> Unit,
    onContinue: () -> Unit,
) {
    var showDifficultyDialog by remember { mutableStateOf(false) }
    val outlinedButtonColors = ButtonDefaults.outlinedButtonColors(
        containerColor = PureWhite,
        contentColor = PureBlack,
        disabledContainerColor = PureWhite,
        disabledContentColor = PureBlack,
    )
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = PureWhite,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    SudokuLogo()
                    Spacer(modifier = Modifier.height(36.dp))

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = PureWhite,
                        border = BorderStroke(2.dp, PureBlack),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(18.dp),
                        ) {
                            Text(
                                text = "Play a classic Sudoku challenge.",
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center,
                            )

                            OutlinedButtonMMD(
                                onClick = { showDifficultyDialog = true },
                                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                                enabled = !isLoading,
                                border = BorderStroke(1.5.dp, PureBlack),
                                shape = RoundedCornerShape(50),
                                colors = outlinedButtonColors,
                            ) {
                                Text(text = "Start New Game")
                            }

                            if (hasSavedGame) {
                                ButtonMMD(
                                    onClick = onContinue,
                                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                                    enabled = !isLoading,
                                    border = BorderStroke(1.5.dp, PureBlack),
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = PureBlack,
                                        contentColor = PureWhite,
                                        disabledContainerColor = PureBlack,
                                        disabledContentColor = PureWhite,
                                    ),
                                ) {
                                    Text(text = "Continue")
                                }
                            }

                            if (isLoading) {
                                Text(
                                    text = "Preparing puzzle...",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                    }
                }
            }

            if (showDifficultyDialog) {
                DifficultyDialog(
                    onDismiss = { showDifficultyDialog = false },
                    onDifficultySelected = { difficulty ->
                        showDifficultyDialog = false
                        onStartNewGame(difficulty)
                    },
                )
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DifficultyDialog(
    onDismiss: () -> Unit,
    onDifficultySelected: (Difficulty) -> Unit,
) {
    ModalBottomSheetMMD(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        sheetState = rememberModalBottomSheetMMDState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Choose difficulty",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )

            Text(
                text = "Start a new puzzle by choosing one of the available levels.",
                style = MaterialTheme.typography.bodyMedium,
            )

            Difficulty.entries.forEach { difficulty ->
                OutlinedButtonMMD (
                    onClick = { onDifficultySelected(difficulty) },
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                    border = BorderStroke(1.5.dp, PureBlack),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = PureWhite,
                        contentColor = PureBlack,
                    ),
                ) {
                    Text(text = difficulty.title)
                }
            }

            TextButton (
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = PureWhite,
                    contentColor = PureBlack,
                ),
            ) {
                Text(text = "Cancel")
            }

        }
    }
}

@Preview
@Composable
fun WelcomeScreenPreview() {
    WelcomeScreen(
        isLoading = false,
        hasSavedGame = true,
        onStartNewGame = {},
        onContinue = {},
    )
}

@Preview
@Composable
fun DifficultyDialogPreview() {
    DifficultyDialog(
        onDismiss = {},
        onDifficultySelected = {},
    )
}
