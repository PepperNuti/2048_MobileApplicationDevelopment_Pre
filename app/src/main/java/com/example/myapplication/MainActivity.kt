package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.ui.TileView
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.viewmodel.GameMode
import com.example.myapplication.viewmodel.GameViewModel
import com.example.myapplication.viewmodel.SwipeDirection
import kotlinx.coroutines.launch
import kotlin.math.abs

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApplicationTheme {
                GameScreen()
            }
        }
    }
}

@Composable
fun GameScreen(gameViewModel: GameViewModel = viewModel()) {
    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(0f) }
    var lastSwipeDirection by remember { mutableStateOf<SwipeDirection?>(null) }
    val gameEnded = gameViewModel.gameWon.value || gameViewModel.isGameOver.value

    LaunchedEffect(gameViewModel.grid.value) {
        // Defensive refresh so full-board terminal state is still reflected in UI.
        gameViewModel.refreshGameState()
    }

    val pointerModifier = Modifier.pointerInput(gameEnded) {
        detectDragGestures(
            onDragEnd = {
                if (gameEnded) {
                    offsetX = 0f
                    offsetY = 0f
                    return@detectDragGestures
                }
                val (dx, dy) = Pair(offsetX, offsetY)
                if (abs(dx) > abs(dy)) {
                    lastSwipeDirection = if (dx > 0) SwipeDirection.RIGHT else SwipeDirection.LEFT
                } else {
                    lastSwipeDirection = if (dy > 0) SwipeDirection.DOWN else SwipeDirection.UP
                }
                lastSwipeDirection?.let { gameViewModel.move(it) }
                offsetX = 0f
                offsetY = 0f
            },
            onDrag = { change, dragAmount ->
                change.consume()
                offsetX += dragAmount.x
                offsetY += dragAmount.y
            }
        )
    }

    Surface(
        modifier = Modifier.fillMaxSize().then(pointerModifier),
        color = Color(0xFFFAF8EF) // A standard 2048 background color
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header with Title, Score, and High Score
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "2048",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF776E65)
                )
                Scoreboard(
                    score = gameViewModel.score.intValue,
                    highScore = gameViewModel.highScore.intValue
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Mode Selection Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Button(onClick = { gameViewModel.startGame(GameMode.Classic) }) {
                    Text(text = "Classic Mode")
                }
                Spacer(modifier = Modifier.width(16.dp))
                Button(onClick = { gameViewModel.startGame(GameMode.Threes) }) {
                    Text(text = "Threes Mode")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Game Grid
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .background(Color(0xFFBBADA0)),
                contentAlignment = Alignment.Center
            ) {
                val grid = gameViewModel.grid.value
                val gridSize = gameViewModel.gridSize
                val gameMode = gameViewModel.gameMode.value
                var previousGrid by remember { mutableStateOf(grid) }

                Column {
                    for (i in 0 until gridSize) {
                        Row {
                            for (j in 0 until gridSize) {
                                val index = i * gridSize + j
                                Box(modifier = Modifier.padding(4.dp)) {
                                    AnimatedTile(
                                        value = grid[index],
                                        previousValue = previousGrid.getOrElse(index) { 0 },
                                        lastSwipeDirection = lastSwipeDirection,
                                        isThreesMode = gameMode is GameMode.Threes
                                    )
                                }
                            }
                        }
                    }
                }

                SideEffect {
                    previousGrid = grid
                }

                val endTitle = when {
                    gameViewModel.gameWon.value -> "You Win!"
                    gameViewModel.isGameOver.value -> "Game Over"
                    else -> ""
                }

                androidx.compose.animation.AnimatedVisibility(
                    visible = gameEnded,
                    enter = fadeIn(animationSpec = tween(180)) + scaleIn(initialScale = 0.96f, animationSpec = tween(180)),
                    exit = fadeOut(animationSpec = tween(120)) + scaleOut(targetScale = 0.98f, animationSpec = tween(120))
                ) {
                    GameEndOverlay(
                        title = endTitle,
                        score = gameViewModel.score.intValue,
                        highScore = gameViewModel.highScore.intValue,
                        onRestart = { gameViewModel.restartCurrentGame() },
                        onStartClassic = { gameViewModel.startGame(GameMode.Classic) },
                        onStartThrees = { gameViewModel.startGame(GameMode.Threes) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AnimatedTile(
    value: Int,
    previousValue: Int,
    lastSwipeDirection: SwipeDirection?,
    isThreesMode: Boolean
) {
    val offsetX = remember { Animatable(0f) }
    val offsetY = remember { Animatable(0f) }
    val scale = remember { Animatable(1f) }

    LaunchedEffect(value, previousValue, lastSwipeDirection) {
        val changed = value != previousValue
        val isVisible = value > 0

        if (changed && isVisible && lastSwipeDirection != null) {
            val horizontalDistance = if (isThreesMode) 22f else 18f
            val verticalDistance = if (isThreesMode) 32f else 26f
            val slideDuration = if (isThreesMode) 155 else 140
            val (startX, startY) = when (lastSwipeDirection) {
                SwipeDirection.UP -> 0f to verticalDistance
                SwipeDirection.DOWN -> 0f to -verticalDistance
                SwipeDirection.LEFT -> horizontalDistance to 0f
                SwipeDirection.RIGHT -> -horizontalDistance to 0f
            }

            offsetX.snapTo(startX)
            offsetY.snapTo(startY)
            launch {
                offsetX.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = slideDuration, easing = LinearOutSlowInEasing)
                )
            }
            launch {
                offsetY.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = slideDuration, easing = LinearOutSlowInEasing)
                )
            }
        } else {
            offsetX.snapTo(0f)
            offsetY.snapTo(0f)
        }

        val isMergeOrSpawn = isVisible && (previousValue == 0 || value > previousValue)
        if (isMergeOrSpawn) {
            scale.snapTo(if (isThreesMode) 0.84f else 0.88f)
            scale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = if (isThreesMode) 0.70f else 0.74f,
                    stiffness = if (isThreesMode) 260f else 300f
                )
            )
        } else {
            scale.snapTo(1f)
        }
    }

    TileView(
        value = value,
        modifier = Modifier.graphicsLayer {
            translationX = offsetX.value
            translationY = offsetY.value
            scaleX = scale.value
            scaleY = scale.value
        }
    )
}

@Composable
fun GameEndOverlay(
    title: String,
    score: Int,
    highScore: Int,
    onRestart: () -> Unit,
    onStartClassic: () -> Unit,
    onStartThrees: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x80FFFFFF)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .background(Color(0xFFF9F6F2), RoundedCornerShape(12.dp))
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, fontSize = 36.sp, fontWeight = FontWeight.Bold, color = Color(0xFF776E65))
            Spacer(modifier = Modifier.height(8.dp))
            Text("Score: $score", fontSize = 20.sp, color = Color(0xFF776E65))
            Spacer(modifier = Modifier.height(4.dp))
            Text("Best: $highScore", fontSize = 18.sp, color = Color(0xFF8F7A66))
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onRestart) {
                Text("Play Again")
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onStartClassic) {
                    Text("Classic")
                }
                Button(onClick = onStartThrees) {
                    Text("Threes")
                }
            }
        }
    }
}

@Composable
fun Scoreboard(score: Int, highScore: Int) {
    Box(
        modifier = Modifier
            .background(Color(0xFFBBADA0), shape = RoundedCornerShape(4.dp))
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("SCORE", fontSize = 12.sp, color = Color(0xFFEEE4DA))
                Text("$score", fontSize = 20.sp, color = Color.White, fontWeight = FontWeight.Bold)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("BEST", fontSize = 12.sp, color = Color(0xFFEEE4DA))
                Text("$highScore", fontSize = 20.sp, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GameScreenPreview() {
    MyApplicationTheme {
        GameScreen(GameViewModel())
    }
}