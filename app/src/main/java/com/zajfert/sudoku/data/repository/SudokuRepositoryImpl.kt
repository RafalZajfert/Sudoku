package com.zajfert.sudoku.data.repository

import android.content.Context
import android.util.Log
import com.zajfert.sudoku.domain.engine.SudokuGameEngine
import com.zajfert.sudoku.domain.model.CellSnapshot
import com.zajfert.sudoku.domain.model.Difficulty
import com.zajfert.sudoku.domain.model.Move
import com.zajfert.sudoku.domain.model.SudokuCell
import com.zajfert.sudoku.domain.model.SudokuGame
import com.zajfert.sudoku.domain.repository.SudokuRepository
import de.ad.sudoku.Generator
import de.ad.sudoku.Grid
import de.ad.sudoku.Solver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import androidx.core.content.edit

class SudokuRepositoryImpl(
    context: Context,
) : SudokuRepository {
    private val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    override suspend fun createGame(difficulty: Difficulty): SudokuGame = withContext(Dispatchers.Default) {
        val generator = Generator()
        val puzzleGrid = generator.generate(difficulty.emptyCells)
        val puzzleValues = puzzleGrid.toFlatList()

        val solvedGrid = Grid.of(puzzleValues.toMatrix())
        Solver().solve(solvedGrid)
        val solutionValues = solvedGrid.toFlatList()

        SudokuGameEngine.createGame(
            difficulty = difficulty,
            puzzle = puzzleValues,
            solution = solutionValues,
        )
    }

    override suspend fun getSavedGame(): SudokuGame? = withContext(Dispatchers.IO) {
        val serializedGame = preferences.getString(KEY_SAVED_GAME, null) ?: return@withContext null
        runCatching { deserialize(serializedGame) }.getOrNull()
    }

    override suspend fun saveGame(game: SudokuGame) = withContext(Dispatchers.IO) {
        preferences.edit { putString(KEY_SAVED_GAME, serialize(game)) }
    }

    override suspend fun clearGame()  = withContext(Dispatchers.IO) {
        preferences.edit { remove(KEY_SAVED_GAME) }
    }

    private fun serialize(game: SudokuGame): String {
        val json = JSONObject().apply {
            put("difficulty", game.difficulty.name)
            put("selectedIndex", game.selectedIndex ?: -1)
            put("noteMode", game.noteMode)
            put("elapsedSeconds", game.elapsedSeconds)
            put("isCompleted", game.isCompleted)
            put("solution", JSONArray(game.solution))
            put(
                "cells",
                JSONArray().apply {
                    game.cells.forEach { cell ->
                        put(
                            JSONObject().apply {
                                put("value", cell.value)
                                put("given", cell.given)
                                put(
                                    "notes",
                                    JSONArray(cell.notes.sorted()),
                                )
                            }
                        )
                    }
                },
            )
            put(
                "moves",
                JSONArray().apply {
                    game.moves.forEach { move ->
                        put(
                            JSONObject().apply {
                                put("cellIndex", move.cellIndex)
                                put("before", move.before.toJson())
                                put("after", move.after.toJson())
                            }
                        )
                    }
                },
            )
        }

        return json.toString()
    }

    private fun deserialize(serialized: String): SudokuGame {
        val json = JSONObject(serialized)
        val cells = json.getJSONArray("cells").toList { cellJson ->
            SudokuCell(
                value = cellJson.getInt("value"),
                given = cellJson.getBoolean("given"),
                notes = cellJson.getJSONArray("notes").toIntSet(),
            )
        }
        val moves = json.getJSONArray("moves").toList { moveJson ->
            Move(
                cellIndex = moveJson.getInt("cellIndex"),
                before = moveJson.getJSONObject("before").toSnapshot(),
                after = moveJson.getJSONObject("after").toSnapshot(),
            )
        }

        return SudokuGame(
            difficulty = Difficulty.valueOf(json.getString("difficulty")),
            cells = cells,
            solution = json.getJSONArray("solution").toIntList(),
            selectedIndex = json.getInt("selectedIndex").takeIf { it >= 0 },
            noteMode = json.getBoolean("noteMode"),
            elapsedSeconds = json.getLong("elapsedSeconds"),
            moves = moves,
            isCompleted = json.getBoolean("isCompleted"),
        )
    }

    private fun CellSnapshot.toJson() = JSONObject().apply {
        put("value", value)
        put("notes", JSONArray(notes.sorted()))
    }

    private fun JSONObject.toSnapshot() = CellSnapshot(
        value = getInt("value"),
        notes = getJSONArray("notes").toIntSet(),
    )

    private fun JSONArray.toIntList(): List<Int> = buildList {
        for (index in 0 until length()) {
            add(getInt(index))
        }
    }

    private fun JSONArray.toIntSet(): Set<Int> = buildSet {
        for (index in 0 until length()) {
            add(getInt(index))
        }
    }

    private fun <T> JSONArray.toList(transform: (JSONObject) -> T): List<T> = buildList {
        for (index in 0 until length()) {
            add(transform(getJSONObject(index)))
        }
    }

    private fun List<Int>.toMatrix(): Array<IntArray> = Array(9) { row ->
        IntArray(9) { column -> this[row * 9 + column] }
    }

    private fun Grid.toFlatList(): List<Int> = buildList {
        for (row in 0 until this@toFlatList.size) {
            for (column in 0 until this@toFlatList.size) {
                add(getCell(row, column).value)
            }
        }
    }

    private companion object {
        const val PREFERENCES_NAME = "sudoku_storage"
        const val KEY_SAVED_GAME = "saved_game"
    }
}

