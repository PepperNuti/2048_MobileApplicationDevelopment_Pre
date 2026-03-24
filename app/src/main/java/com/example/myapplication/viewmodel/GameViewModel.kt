package com.example.myapplication.viewmodel

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

class GameViewModel : ViewModel() {
    val gridSize = 4
    private var currentGameMode: GameMode = GameMode.Classic
    val gameMode = mutableStateOf<GameMode>(GameMode.Classic)

    val grid = mutableStateOf(List(gridSize * gridSize) { 0 })
    val score = mutableIntStateOf(0)
    val highScore = mutableIntStateOf(0)
    val isGameOver = mutableStateOf(false)
    val gameWon = mutableStateOf(false)

    init {
        startGame(currentGameMode)
    }

    fun startGame(mode: GameMode) {
        currentGameMode = mode
        gameMode.value = mode
        val newGrid = MutableList(gridSize * gridSize) { 0 }
        // Add two initial tiles
        addRandomTile(newGrid)
        addRandomTile(newGrid)
        grid.value = newGrid
        score.intValue = 0
        isGameOver.value = false
        gameWon.value = false
    }

    fun restartCurrentGame() {
        startGame(currentGameMode)
    }

    fun refreshGameState() {
        checkWinOrGameOver()
    }

    private fun addRandomTile(grid: MutableList<Int>) {
        val emptyTiles = grid.indices.filter { grid[it] == 0 }
        if (emptyTiles.isNotEmpty()) {
            val randomIndex = emptyTiles.random()
            grid[randomIndex] = currentGameMode.spawnValues.random()
        }
    }

    fun move(direction: SwipeDirection) {
        if (isGameOver.value || gameWon.value) {
            return
        }
        val currentGrid = grid.value.toMutableList()
        // Normalize every swipe into a left-swipe by rotating the board first.
        val preRotateTurns = when (direction) {
            SwipeDirection.LEFT -> 0
            SwipeDirection.RIGHT -> 2
            SwipeDirection.UP -> 3
            SwipeDirection.DOWN -> 1
        }
        val postRotateTurns = (4 - preRotateTurns) % 4

        val rotatedGrid = rotateClockwise(currentGrid, preRotateTurns)
        val (newGrid, moved) = processGrid(rotatedGrid)
        val finalGrid = rotateClockwise(newGrid, postRotateTurns)

        if (moved) {
            val mutableFinalGrid = finalGrid.toMutableList()
            addRandomTile(mutableFinalGrid)
            grid.value = mutableFinalGrid
        }

        // Always evaluate terminal state, even when a swipe does not move any tile.
        checkWinOrGameOver()
    }

    private fun processGrid(grid: List<Int>): Pair<MutableList<Int>, Boolean> {
        val newGrid = mutableListOf<Int>()
        var moved = false
        for (i in 0 until gridSize) {
            val row = grid.subList(i * gridSize, (i + 1) * gridSize)
            val (newRow, rowMoved) = processRow(row)
            if(rowMoved) moved = true
            newGrid.addAll(newRow)
        }
        return Pair(newGrid, moved)
    }

    private fun processRow(row: List<Int>): Pair<List<Int>, Boolean> {
        val filteredRow = row.filter { it != 0 }
        val newRow = mutableListOf<Int>()
        var i = 0
        var moved = false

        if (row != filteredRow) moved = true

        while (i < filteredRow.size) {
            if (i + 1 < filteredRow.size && filteredRow[i] == filteredRow[i + 1]) {
                val mergedValue = filteredRow[i] * 2
                newRow.add(mergedValue)
                score.intValue += mergedValue
                if (score.intValue > highScore.intValue) {
                    highScore.intValue = score.intValue
                }
                i += 2
                moved = true
            } else {
                newRow.add(filteredRow[i])
                i++
            }
        }

        val paddedRow = newRow + List(gridSize - newRow.size) { 0 }

        // Check if the row has changed
        if (row != paddedRow) moved = true

        return Pair(paddedRow, moved)
    }

    private fun rotateGrid(grid: List<Int>): List<Int> {
        val newGrid = MutableList(gridSize * gridSize) { 0 }
        for (r in 0 until gridSize) {
            for (c in 0 until gridSize) {
                newGrid[c * gridSize + (gridSize - 1 - r)] = grid[r * gridSize + c]
            }
        }
        return newGrid
    }

    private fun rotateClockwise(grid: List<Int>, quarterTurns: Int): List<Int> {
        var result = grid
        repeat(quarterTurns % 4) {
            result = rotateGrid(result)
        }
        return result
    }

    private fun checkWinOrGameOver() {
        val currentGrid = grid.value

        // Check for win condition
        if (currentGrid.any { it == currentGameMode.winValue }) {
            gameWon.value = true
            return // Win takes precedence over game over
        }

        // New rule: full board means immediate game over.
        if (currentGrid.none { it == 0 }) {
            isGameOver.value = true
        }
    }
}
