package com.zajfert.sudoku.domain.model

data class SudokuCell(
    val value: Int,
    val given: Boolean,
    val notes: Set<Int> = emptySet(),
)

data class CellSnapshot(
    val value: Int,
    val notes: Set<Int> = emptySet(),
)

data class Move(
    val cellIndex: Int,
    val before: CellSnapshot,
    val after: CellSnapshot,
)

data class SudokuGame(
    val difficulty: Difficulty,
    val cells: List<SudokuCell>,
    val solution: List<Int>,
    val selectedIndex: Int? = null,
    val noteMode: Boolean = false,
    val elapsedSeconds: Long = 0L,
    val moves: List<Move> = emptyList(),
    val isCompleted: Boolean = false,
)

