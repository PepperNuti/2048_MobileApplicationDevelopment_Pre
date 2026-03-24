package com.example.myapplication.viewmodel

sealed class GameMode(val winValue: Int, val spawnValues: List<Int>) {
    object Classic : GameMode(winValue = 2048, spawnValues = listOf(2, 4))
    object Threes : GameMode(winValue = 3072, spawnValues = listOf(3, 6))
}

