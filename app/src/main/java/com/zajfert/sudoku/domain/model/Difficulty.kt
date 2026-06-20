package com.zajfert.sudoku.domain.model

enum class Difficulty(val title: String, val emptyCells: Int) {
    EASY(title = "Easy", emptyCells = 36),
    MEDIUM(title = "Medium", emptyCells = 46),
    HARD(title = "Hard", emptyCells = 56),
}

