package com.zajfert.sudoku.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zajfert.sudoku.domain.model.Difficulty
import com.zajfert.sudoku.domain.model.SudokuCell
import com.zajfert.sudoku.domain.model.SudokuGame
import com.zajfert.sudoku.ui.theme.BoardBackground
import com.zajfert.sudoku.ui.theme.BoardLine
import com.zajfert.sudoku.ui.theme.EditableCellText
import com.zajfert.sudoku.ui.theme.GivenCellText
import com.zajfert.sudoku.ui.theme.NoteText
import com.zajfert.sudoku.ui.theme.RelatedCell
import com.zajfert.sudoku.ui.theme.StrongBoardLine

@Composable
fun SudokuBoard(
    game: SudokuGame,
    onCellSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BoardBackground),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                for (row in 0 until 9) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(0.dp),
                    ) {
                        for (column in 0 until 9) {
                            val index = row * 9 + column
                            SudokuBoardCell(
                                game = game,
                                index = index,
                                modifier = Modifier.weight(1f),
                                onClick = { onCellSelected(index) },
                            )
                        }
                    }
                }
            }

            Canvas(modifier = Modifier.fillMaxSize()) {
                val cellSize = size.width / 9f
                val thinStroke = 1.dp.toPx()
                val thickStroke = 3.dp.toPx()

                drawRect(
                    color = StrongBoardLine,
                    style = Stroke(width = thickStroke),
                )

                for (position in 1 until 9) {
                    val strokeWidth = if (position % 3 == 0) thickStroke else thinStroke
                    val offset = cellSize * position

                    drawLine(
                        color = if (position % 3 == 0) StrongBoardLine else BoardLine,
                        start = Offset(offset, 0f),
                        end = Offset(offset, size.height),
                        strokeWidth = strokeWidth,
                    )
                    drawLine(
                        color = if (position % 3 == 0) StrongBoardLine else BoardLine,
                        start = Offset(0f, offset),
                        end = Offset(size.width, offset),
                        strokeWidth = strokeWidth,
                    )
                }
            }
        }
    }
}

@Composable
private fun SudokuBoardCell(
    game: SudokuGame,
    index: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val cell = game.cells[index]
    val isSelected = game.selectedIndex == index
    val isConflicting = cell.value != 0 && isCellConflicting(game, index)
    val backgroundColor = cellBackground(game, index)
    val valueColor = if (cell.given) GivenCellText else EditableCellText

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
            .border(
                width = if (isSelected) 3.dp else 0.dp,
                color = if (isSelected) StrongBoardLine else Color.Transparent,
            )
            .clickable(onClick = onClick)
            .padding(4.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (cell.value != 0) {
            Text(
                text = cell.value.toString(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = when {
                    isConflicting && !cell.given -> FontWeight.Bold
                    cell.given -> FontWeight.Black
                    else -> FontWeight.Normal
                },
                color = valueColor,
            )
        } else {
            SudokuNotes(notes = cell.notes)
        }
    }
}

@Composable
private fun SudokuNotes(notes: Set<Int>) {
    if (notes.isEmpty()) return

    val sortedNotes = notes.sorted().take(4)

    Box(modifier = Modifier.fillMaxSize()) {
        CornerNote(sortedNotes.getOrNull(0), Alignment.TopStart)
        CornerNote(sortedNotes.getOrNull(1), Alignment.TopEnd)
        CornerNote(sortedNotes.getOrNull(2), Alignment.BottomStart)
        CornerNote(sortedNotes.getOrNull(3), Alignment.BottomEnd)
    }
}

@Composable
private fun CornerNote(value: Int?, alignment: Alignment) {
    if (value == null) return

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = alignment,
    ) {
        Text(
            text = value.toString(),
            color = NoteText,
            fontSize = 11.sp,
            style = TextStyle(
                platformStyle = PlatformTextStyle(
                    includeFontPadding = false,
                ),
            ),
            textAlign = TextAlign.Center,
        )
    }
}

private fun cellBackground(game: SudokuGame, index: Int): Color {
    val selectedIndex = game.selectedIndex
    val cell = game.cells[index]

    if (selectedIndex != null) {
        val selectedCell = game.cells[selectedIndex]
        if (isRelated(index, selectedIndex) || (selectedCell.value != 0 && selectedCell.value == cell.value)) {
            return RelatedCell
        }
    }

    return Color.White
}

private fun isRelated(index: Int, selectedIndex: Int): Boolean {
    val row = index / 9
    val column = index % 9
    val selectedRow = selectedIndex / 9
    val selectedColumn = selectedIndex % 9

    val sameRow = row == selectedRow
    val sameColumn = column == selectedColumn
    val sameBox = row / 3 == selectedRow / 3 && column / 3 == selectedColumn / 3
    return sameRow || sameColumn || sameBox
}

private fun isCellConflicting(game: SudokuGame, index: Int): Boolean {
    val value = game.cells[index].value
    if (value == 0) return false

    val row = index / 9
    val column = index % 9

    for (otherIndex in game.cells.indices) {
        if (otherIndex == index || game.cells[otherIndex].value != value) continue

        val otherRow = otherIndex / 9
        val otherColumn = otherIndex % 9
        if (row == otherRow || column == otherColumn || (row / 3 == otherRow / 3 && column / 3 == otherColumn / 3)) {
            return true
        }
    }

    return false
}

@Preview
@Composable
private fun SudokuBoardPreview() {
    val game = SudokuGame(
        cells = List(81) { index ->
            val value = when (index) {
                0 -> 5
                1 -> 3
                4 -> 7
                9 -> 6
                12 -> 1
                13 -> 9
                14 -> 5
                19 -> 9
                20 -> 8
                25 -> 6
                27 -> 8
                31 -> 6
                35 -> 3
                36 -> 4
                39 -> 8
                41 -> 3
                44 -> 1
                45 -> 7
                49 -> 2
                53 -> 6
                55 -> 6
                60 -> 2
                61 -> 8
                66 -> 4
                67 -> 1
                68 -> 9
                else -> if (index % 10 == index / 10) (index % 9) + 1 else null // Some random values for testing notes and empty cells.
            }
            SudokuCell(
                value = value ?: ((index % 9) + 1),
                given = value != null,
            )
        },
        selectedIndex = 10,
        difficulty = Difficulty.MEDIUM,
        solution = List(81) { index -> (index % 9) + 1 },
    )

    SudokuBoard(
        game = game,
        onCellSelected = {},
        modifier = Modifier.padding(16.dp),
    )
}
