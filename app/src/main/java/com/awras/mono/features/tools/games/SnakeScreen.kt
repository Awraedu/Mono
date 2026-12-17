package com.awras.mono.features.tools.games

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.awras.mono.ui.components.DatumToolTopBar
import com.awras.mono.ui.theme.GeistMono
import com.awras.mono.ui.theme.LocalTactileFeedback
import com.awras.mono.ui.theme.appColors
import com.kyant.capsule.ContinuousCapsule
import com.kyant.capsule.ContinuousRoundedRectangle
import compose.icons.TablerIcons
import compose.icons.tablericons.Award
import compose.icons.tablericons.DeviceGamepad
import kotlinx.coroutines.delay

enum class SnakeDirection { UP, DOWN, LEFT, RIGHT }

private fun SnakeDirection.isOpposite(other: SnakeDirection): Boolean = when (this) {
    SnakeDirection.UP -> other == SnakeDirection.DOWN
    SnakeDirection.DOWN -> other == SnakeDirection.UP
    SnakeDirection.LEFT -> other == SnakeDirection.RIGHT
    SnakeDirection.RIGHT -> other == SnakeDirection.LEFT
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SnakeScreen(
    onBackClick: () -> Unit,
) {
    val haptics = LocalTactileFeedback.current
    val orangeAccent = MaterialTheme.colorScheme.primaryContainer
    val foodColor = Color(0xFF00C853)
    val emptyCellColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f)

    val gridSize = 20

    var snakeBody by remember {
        mutableStateOf(
            listOf(
                Point2D(10, 10),
                Point2D(10, 11),
                Point2D(10, 12),
            ),
        )
    }

    var currentDirection by remember { mutableStateOf(SnakeDirection.UP) }
    var pendingDirection by remember { mutableStateOf(SnakeDirection.UP) }
    var foodPosition by remember { mutableStateOf(Point2D(5, 5)) }
    var score by remember { mutableIntStateOf(0) }
    var highScore by remember { mutableIntStateOf(0) }
    var isNewBest by remember { mutableStateOf(false) }
    var isPaused by remember { mutableStateOf(false) }
    var isGameOver by remember { mutableStateOf(false) }

    fun spawnFood(body: List<Point2D>): Point2D {
        val occupied = body.toHashSet()
        val emptyPoints = buildList(gridSize * gridSize - occupied.size) {
            for (x in 0 until gridSize) {
                for (y in 0 until gridSize) {
                    val p = Point2D(x, y)
                    if (p !in occupied) add(p)
                }
            }
        }
        return if (emptyPoints.isNotEmpty()) emptyPoints.random() else Point2D(0, 0)
    }

    fun requestDirection(newDir: SnakeDirection) {
        if (isPaused || isGameOver) return
        // Compare against currentDirection (last committed step) to prevent
        // rapid double-tap 180-degree self-reversal within a single frame.
        if (!newDir.isOpposite(currentDirection) && newDir != pendingDirection) {
            pendingDirection = newDir
            haptics.tick()
        }
    }

    fun restartGame() {
        val initialBody = listOf(Point2D(10, 10), Point2D(10, 11), Point2D(10, 12))
        snakeBody = initialBody
        currentDirection = SnakeDirection.UP
        pendingDirection = SnakeDirection.UP
        score = 0
        isNewBest = false
        isPaused = false
        isGameOver = false
        foodPosition = spawnFood(initialBody)
        haptics.click()
    }

    fun moveSnake() {
        if (isPaused || isGameOver) return

        val nextDir = pendingDirection
        currentDirection = nextDir

        val head = snakeBody.first()
        val newHead = when (nextDir) {
            SnakeDirection.UP -> Point2D(head.x, head.y - 1)
            SnakeDirection.DOWN -> Point2D(head.x, head.y + 1)
            SnakeDirection.LEFT -> Point2D(head.x - 1, head.y)
            SnakeDirection.RIGHT -> Point2D(head.x + 1, head.y)
        }

        // Wall collision
        if (newHead.x !in 0 until gridSize || newHead.y !in 0 until gridSize) {
            isGameOver = true
            isPaused = false
            haptics.click()
            return
        }

        val ateFood = newHead == foodPosition
        // Exclude tail tip only if the snake isn't growing on this tick
        val collisionBody = if (ateFood) snakeBody else snakeBody.dropLast(1)
        if (newHead in collisionBody) {
            isGameOver = true
            isPaused = false
            haptics.click()
            return
        }

        val newBody = buildList(snakeBody.size + 1) {
            add(newHead)
            addAll(snakeBody)
            if (!ateFood) removeAt(lastIndex)
        }

        snakeBody = newBody

        if (ateFood) {
            score += 10
            if (score > highScore) {
                highScore = score
                isNewBest = true
            }
            if (newBody.size >= gridSize * gridSize) {
                isGameOver = true
                haptics.success()
            } else {
                foodPosition = spawnFood(newBody)
                haptics.success()
            }
        }
    }

    val currentMoveSnake by rememberUpdatedState(::moveSnake)
    LaunchedEffect(isPaused, isGameOver, score) {
        val speedMillis = (190L - (score / 20) * 12L).coerceAtLeast(75L)
        while (!isPaused && !isGameOver) {
            delay(speedMillis)
            currentMoveSnake()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DatumToolTopBar(
                title = "Snake",
                description = "Classic arcade snake game",
                icon = TablerIcons.DeviceGamepad,
                onBackClick = onBackClick,
                rightActionIcon = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                onRightActionClick = {
                    if (!isGameOver) {
                        isPaused = !isPaused
                        haptics.click()
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // 1. Score Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = ContinuousRoundedRectangle(20.dp),
                color = MaterialTheme.colorScheme.surface,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.Start,
                    ) {
                        Text(
                            text = "SCORE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.appColors.textSecondary,
                            fontSize = 10.sp,
                            maxLines = 1,
                        )
                        Text(
                            text = "$score",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            fontFamily = GeistMono,
                            color = orangeAccent,
                            maxLines = 1,
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "LENGTH",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.appColors.textSecondary,
                            fontSize = 10.sp,
                            maxLines = 1,
                        )
                        Text(
                            text = "${snakeBody.size}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            fontFamily = GeistMono,
                            color = MaterialTheme.appColors.textPrimary,
                            maxLines = 1,
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.End,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Icon(
                                imageVector = TablerIcons.Award,
                                contentDescription = null,
                                tint = orangeAccent,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = "BEST",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.appColors.textSecondary,
                                fontSize = 10.sp,
                                maxLines = 1,
                            )
                        }
                        Text(
                            text = "$highScore",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            fontFamily = GeistMono,
                            color = MaterialTheme.appColors.textPrimary,
                            maxLines = 1,
                        )
                    }
                }
            }

            // 2. Snake Board Canvas (exact square, zero clipping)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f),
                    shape = ContinuousRoundedRectangle(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp),
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val gap = 1.5.dp.toPx()
                            val cellSize = (size.width - gap * (gridSize - 1)) / gridSize
                            val cellCorner = CornerRadius(3.dp.toPx(), 3.dp.toPx())

                            // Draw flat background grid
                            for (r in 0 until gridSize) {
                                for (c in 0 until gridSize) {
                                    drawRoundRect(
                                        color = emptyCellColor,
                                        topLeft = Offset(c * (cellSize + gap), r * (cellSize + gap)),
                                        size = Size(cellSize, cellSize),
                                        cornerRadius = cellCorner,
                                    )
                                }
                            }

                            // Draw food as a crisp solid circle
                            val fx = foodPosition.x * (cellSize + gap) + cellSize / 2f
                            val fy = foodPosition.y * (cellSize + gap) + cellSize / 2f
                            drawCircle(
                                color = foodColor,
                                radius = cellSize * 0.42f,
                                center = Offset(fx, fy),
                            )

                            // Draw snake body (head solid, tail gently fades)
                            val totalSegments = snakeBody.size.coerceAtLeast(1)
                            snakeBody.forEachIndexed { index, point ->
                                val isHead = index == 0
                                val alpha = if (isHead) {
                                    1f
                                } else {
                                    val t = index.toFloat() / totalSegments.toFloat()
                                    (0.82f - t * 0.35f).coerceAtLeast(0.42f)
                                }
                                drawRoundRect(
                                    color = orangeAccent.copy(alpha = alpha),
                                    topLeft = Offset(point.x * (cellSize + gap), point.y * (cellSize + gap)),
                                    size = Size(cellSize, cellSize),
                                    cornerRadius = if (isHead) CornerRadius(4.dp.toPx(), 4.dp.toPx()) else cellCorner,
                                )
                            }
                        }

                        // Paused Overlay
                        OverlayAnimatedVisibility(
                            visible = isPaused && !isGameOver,
                            enter = fadeIn(tween(150)),
                            exit = fadeOut(tween(120)),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        MaterialTheme.colorScheme.scrim.copy(alpha = 0.55f),
                                        ContinuousRoundedRectangle(16.dp),
                                    )
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = {},
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Text(
                                        text = "PAUSED",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = GeistMono,
                                        color = Color.White,
                                    )
                                    Button(
                                        onClick = { isPaused = false },
                                        colors = ButtonDefaults.buttonColors(containerColor = orangeAccent),
                                        shape = ContinuousCapsule,
                                    ) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("RESUME", fontWeight = FontWeight.Bold)
                                    }
                                    TextButton(onClick = { restartGame() }) {
                                        Text("RESTART", color = Color.White.copy(alpha = 0.85f))
                                    }
                                }
                            }
                        }

                        // Game Over Overlay
                        OverlayAnimatedVisibility(
                            visible = isGameOver,
                            enter = fadeIn(tween(200)),
                            exit = fadeOut(tween(150)),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        MaterialTheme.colorScheme.scrim.copy(alpha = 0.55f),
                                        ContinuousRoundedRectangle(16.dp),
                                    )
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = {},
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Surface(
                                    modifier = Modifier.padding(16.dp),
                                    shape = ContinuousRoundedRectangle(22.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 22.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Surface(
                                            shape = ContinuousCapsule,
                                            color = orangeAccent.copy(alpha = 0.15f),
                                        ) {
                                            Text(
                                                text = if (isNewBest) "NEW BEST!" else "GAME OVER",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = orangeAccent,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                            )
                                        }
                                        Text(
                                            text = "$score",
                                            style = MaterialTheme.typography.displaySmall,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = GeistMono,
                                            color = MaterialTheme.appColors.textPrimary,
                                        )
                                        Text(
                                            text = "Best: $highScore",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.appColors.textSecondary,
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Button(
                                            onClick = { restartGame() },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = orangeAccent,
                                                contentColor = Color.White,
                                            ),
                                            shape = ContinuousCapsule,
                                        ) {
                                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("PLAY AGAIN", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Ergonomic D-Pad Controller (Up top, Left - Down - Right bottom)
            val controlsEnabled = !isPaused && !isGameOver
            val buttonShape = ContinuousRoundedRectangle(16.dp)
            val buttonHeight = 52.dp

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                // Top Row: Up (centered)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    FilledIconButton(
                        onClick = { requestDirection(SnakeDirection.UP) },
                        enabled = controlsEnabled,
                        modifier = Modifier
                            .width(110.dp)
                            .height(buttonHeight),
                        shape = buttonShape,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = orangeAccent,
                            contentColor = Color.White,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowUpward,
                            contentDescription = "Up",
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }

                // Bottom Row: Left - Down - Right
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Left
                    FilledIconButton(
                        onClick = { requestDirection(SnakeDirection.LEFT) },
                        enabled = controlsEnabled,
                        modifier = Modifier
                            .weight(1f)
                            .height(buttonHeight),
                        shape = buttonShape,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.appColors.iconPrimary,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Left",
                            modifier = Modifier.size(26.dp),
                        )
                    }

                    // Down
                    FilledIconButton(
                        onClick = { requestDirection(SnakeDirection.DOWN) },
                        enabled = controlsEnabled,
                        modifier = Modifier
                            .weight(1f)
                            .height(buttonHeight),
                        shape = buttonShape,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = orangeAccent,
                            contentColor = Color.White,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowDownward,
                            contentDescription = "Down",
                            modifier = Modifier.size(26.dp),
                        )
                    }

                    // Right
                    FilledIconButton(
                        onClick = { requestDirection(SnakeDirection.RIGHT) },
                        enabled = controlsEnabled,
                        modifier = Modifier
                            .weight(1f)
                            .height(buttonHeight),
                        shape = buttonShape,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.appColors.iconPrimary,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Right",
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun OverlayAnimatedVisibility(
    visible: Boolean,
    modifier: Modifier = Modifier,
    enter: EnterTransition = fadeIn(tween(150)),
    exit: ExitTransition = fadeOut(tween(120)),
    content: @Composable AnimatedVisibilityScope.() -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = enter,
        exit = exit,
        content = content,
    )
}