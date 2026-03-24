package com.example.myapplication

import com.example.myapplication.viewmodel.GameMode
import com.example.myapplication.viewmodel.GameViewModel
import com.example.myapplication.viewmodel.SwipeDirection
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameViewModelTest {
    @Test
    fun fullBoardWithoutPossibleMerge_setsGameOverOnBlockedSwipe() {
        val viewModel = GameViewModel()
        viewModel.grid.value = listOf(
            2, 4, 2, 4,
            4, 2, 4, 2,
            2, 4, 2, 4,
            4, 2, 4, 2
        )
        viewModel.isGameOver.value = false
        viewModel.gameWon.value = false

        viewModel.move(SwipeDirection.LEFT)

        assertTrue(viewModel.isGameOver.value)
    }

    @Test
    fun fullBoardWithPossibleMerge_stillSetsGameOver() {
        val viewModel = GameViewModel()
        viewModel.grid.value = listOf(
            2, 2, 4, 8,
            16, 32, 64, 128,
            2, 4, 8, 16,
            32, 64, 128, 256
        )
        viewModel.isGameOver.value = false
        viewModel.gameWon.value = false

        viewModel.move(SwipeDirection.LEFT)

        assertTrue(viewModel.isGameOver.value)
    }

    @Test
    fun classicMode_reaching2048_setsWin() {
        val viewModel = GameViewModel()
        viewModel.startGame(GameMode.Classic)
        viewModel.grid.value = listOf(
            2048, 2, 4, 8,
            16, 32, 64, 128,
            2, 4, 8, 16,
            32, 64, 128, 256
        )

        viewModel.refreshGameState()

        assertTrue(viewModel.gameWon.value)
        assertFalse(viewModel.isGameOver.value)
    }

    @Test
    fun threesMode_reaching3072_setsWin() {
        val viewModel = GameViewModel()
        viewModel.startGame(GameMode.Threes)
        viewModel.grid.value = listOf(
            3072, 3, 6, 12,
            24, 48, 96, 192,
            6, 12, 24, 48,
            96, 192, 384, 768
        )

        viewModel.refreshGameState()

        assertTrue(viewModel.gameWon.value)
        assertFalse(viewModel.isGameOver.value)
    }
}

