package com.awras.mono.features.tools.games

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.ArrowDownward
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.awras.mono.ui.components.DatumToolTopBar
import com.awras.mono.ui.theme.GeistMono
import com.awras.mono.ui.theme.LocalTactileFeedback
import com.awras.mono.ui.theme.appColors
import com.kyant.capsule.ContinuousCapsule
import com.kyant.capsule.ContinuousRoundedRectangle
import compose.icons.TablerIcons
import compose.icons.tablericons.DeviceGamepad
import kotlinx.coroutines.delay

// Tetromino Shape Data Structures
data class Point2D(val x: Int, val y: Int)

enum class TetrominoType(val matrix: List<List<Boolean>>, val color: Color) {
    I(listOf(listOf(true, true, true, true)), Color(0xFF00C8FF)),
    O(listOf(listOf(true, true), listOf(true, true)), Color(0xFFFFB700)),
    T(listOf(listOf(false, true, false), listOf(true, true, true)), Color(0xFF9333EA)),
    S(listOf(listOf(false, true, true), listOf(true, true, false)), Color(0xFF059669)),
    Z(listOf(listOf(true, true, false), listOf(false, true, true)), Color(0xFFD92B2B)),
    J(listOf(listOf(true, false, false), listOf(true, true, true)), Color(0xFF2541B2)),
    L(listOf(listOf(false, false, true), listOf(true, true, true)), Color(0xFFFF7A00))
}

data class ActivePiece(
    val type: TetrominoType,
    val position: Point2D,
    val matrix: List<List<Boolean>>,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TetrisScreen(
    onBackClick: () -> Unit,
) {
    val haptics = LocalTactileFeedback.current
    val orangeAccent = MaterialTheme.colorScheme.primaryContainer
    val emptyCellColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f)

    val columns = 10
    val rows = 20

    var board by remember { mutableStateOf(Array(rows) { Array<Color?>(columns) { null } }) }
    var score by remember { mutableIntStateOf(0) }
    var highScore by remember { mutableIntStateOf(0) }
    var linesCleared by remember { mutableIntStateOf(0) }
    var level by remember { mutableIntStateOf(1) }
    var isPaused by remember { mutableStateOf(false) }
    var isGameOver by remember { mutableStateOf(false) }

    var nextPieceType by remember { mutableStateOf(TetrominoType.entries.random()) }
    var currentPiece by remember {
        val initialType = TetrominoType.entries.random()
        mutableStateOf(
            ActivePiece(
                type = initialType,
                position = Point2D(x = (columns - initialType.matrix[0].size) / 2, y = 0),
                matrix = initialType.matrix,
            ),
        )
    }

    fun isValidMove(
        piece: ActivePiece,
        offset: Point2D,
        targetBoard: Array<Array<Color?>> = board,
    ): Boolean {
        piece.matrix.forEachIndexed { r, row ->
            row.forEachIndexed { c, filled ->
                if (filled) {
                    val targetX = piece.position.x + c + offset.x
                    val targetY = piece.position.y + r + offset.y

                    if (targetX !in 0 until columns || targetY >= rows) {
                        return false
                    }
                    if (targetY >= 0 && targetBoard[targetY][targetX] != null) {
                        return false
                    }
                }
            }
        }
        return true
    }

    fun spawnNewPiece(targetBoard: Array<Array<Color?>> = board) {
        val newType = nextPieceType
        nextPieceType = TetrominoType.entries.random()
        val startPos = Point2D(x = (columns - newType.matrix[0].size) / 2, y = 0)
        val newPiece = ActivePiece(type = newType, position = startPos, matrix = newType.matrix)

        if (!isValidMove(newPiece, Point2D(0, 0), targetBoard)) {
            isGameOver = true
            isPaused = false
            if (score > highScore) highScore = score
            haptics.click()
        } else {
            currentPiece = newPiece
        }
    }

    fun restartGame() {
        val emptyBoard = Array(rows) { Array<Color?>(columns) { null } }
        board = emptyBoard
        score = 0
        linesCleared = 0
        level = 1
        isPaused = false
        isGameOver = false
        nextPieceType = TetrominoType.entries.random()
        spawnNewPiece(emptyBoard)
        haptics.click()
    }

    fun lockCurrentPiece() {
        val newBoard = Array(rows) { r -> board[r].copyOf() }
        currentPiece.matrix.forEachIndexed { r, row ->
            row.forEachIndexed { c, filled ->
                if (filled) {
                    val gy = currentPiece.position.y + r
                    val gx = currentPiece.position.x + c
                    if (gy in 0 until rows && gx in 0 until columns) {
                        newBoard[gy][gx] = currentPiece.type.color
                    }
                }
            }
        }

        val remainingRows = newBoard.filter { row -> row.any { cell -> cell == null } }
        val clearedInThisStep = rows - remainingRows.size

        val updatedBoard = if (clearedInThisStep > 0) {
            val clearedBoard = Array(rows) { Array<Color?>(columns) { null } }
            for (r in clearedInThisStep until rows) {
                clearedBoard[r] = remainingRows[r - clearedInThisStep]
            }
            linesCleared += clearedInThisStep
            val basePoints = when (clearedInThisStep) {
                1 -> 100
                2 -> 300
                3 -> 500
                4 -> 800
                else -> 1000
            }
            score += basePoints * level
            if (score > highScore) highScore = score
            level = (linesCleared / 10) + 1
            haptics.success()
            clearedBoard
        } else {
            haptics.tick()
            newBoard
        }

        board = updatedBoard
        spawnNewPiece(updatedBoard)
    }

    fun moveLeft() {
        if (isGameOver || isPaused) return
        if (isValidMove(currentPiece, Point2D(-1, 0))) {
            currentPiece = currentPiece.copy(position = Point2D(currentPiece.position.x - 1, currentPiece.position.y))
            haptics.tick()
        }
    }

    fun moveRight() {
        if (isGameOver || isPaused) return
        if (isValidMove(currentPiece, Point2D(1, 0))) {
            currentPiece = currentPiece.copy(position = Point2D(currentPiece.position.x + 1, currentPiece.position.y))
            haptics.tick()
        }
    }

    fun rotatePiece() {
        if (isGameOver || isPaused || currentPiece.type == TetrominoType.O) return
        val currentMatrix = currentPiece.matrix
        val numRows = currentMatrix.size
        val numCols = currentMatrix[0].size
        val rotated = List(numCols) { r ->
            List(numRows) { c ->
                currentMatrix[numRows - 1 - c][r]
            }
        }
        val rotatedPiece = currentPiece.copy(matrix = rotated)

        // Basic horizontal wall kicks so pieces rotate cleanly near edges
        val kickOffsets = listOf(0, -1, 1, -2, 2)
        for (dx in kickOffsets) {
            if (isValidMove(rotatedPiece, Point2D(dx, 0))) {
                currentPiece = rotatedPiece.copy(
                    position = Point2D(rotatedPiece.position.x + dx, rotatedPiece.position.y),
                )
                haptics.tick()
                return
            }
        }
    }

    fun moveDown() {
        if (isGameOver || isPaused) return
        if (isValidMove(currentPiece, Point2D(0, 1))) {
            currentPiece = currentPiece.copy(position = Point2D(currentPiece.position.x, currentPiece.position.y + 1))
        } else {
            lockCurrentPiece()
        }
    }

    fun hardDrop() {
        if (isGameOver || isPaused) return
        var dropDistance = 0
        while (isValidMove(currentPiece, Point2D(0, dropDistance + 1))) {
            dropDistance++
        }
        score += dropDistance * 2
        if (score > highScore) highScore = score
        currentPiece = currentPiece.copy(
            position = Point2D(currentPiece.position.x, currentPiece.position.y + dropDistance),
        )
        lockCurrentPiece()
    }

    // Calculate ghost landing Y for visual guidance
    val ghostY = remember(currentPiece, board) {
        var drop = 0
        while (isValidMove(currentPiece, Point2D(0, drop + 1))) {
            drop++
        }
        currentPiece.position.y + drop
    }

    // Keep gravity loop referencing the latest moveDown lambda
    val currentMoveDown by rememberUpdatedState(::moveDown)
    LaunchedEffect(isPaused, isGameOver, level) {
        val tickInterval = (700L - (level * 55L)).coerceAtLeast(95L)
        while (!isPaused && !isGameOver) {
            delay(tickInterval)
            currentMoveDown()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DatumToolTopBar(
                title = "Tetris",
                description = "Classic falling block puzzle",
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
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // 1. Score, Level & Next Piece Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = ContinuousRoundedRectangle(20.dp),
                color = MaterialTheme.colorScheme.surface,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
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
                            overflow = TextOverflow.Clip,
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "LVL $level",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            fontFamily = GeistMono,
                            color = MaterialTheme.appColors.textPrimary,
                            maxLines = 1,
                        )
                        Text(
                            text = "$linesCleared lines",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.appColors.textSecondary,
                            fontSize = 10.sp,
                            maxLines = 1,
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.End,
                    ) {
                        Text(
                            text = "NEXT",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.appColors.textSecondary,
                            fontSize = 10.sp,
                            maxLines = 1,
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Box(
                            modifier = Modifier
                                .size(width = 44.dp, height = 26.dp)
                                .background(
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    ContinuousRoundedRectangle(8.dp),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(1.5.dp)) {
                                nextPieceType.matrix.forEach { row ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(1.5.dp)) {
                                        row.forEach { filled ->
                                            Box(
                                                modifier = Modifier
                                                    .size(7.dp)
                                                    .background(
                                                        if (filled) nextPieceType.color else Color.Transparent,
                                                        RoundedCornerShape(2.dp),
                                                    ),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Tetris Board Canvas (exact 1:2 aspect ratio, zero clipping)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxHeight()
                        .aspectRatio(columns.toFloat() / rows.toFloat()),
                    shape = ContinuousRoundedRectangle(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(6.dp),
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val gap = 2.dp.toPx()
                            val cellW = (size.width - gap * (columns - 1)) / columns
                            val cellH = (size.height - gap * (rows - 1)) / rows
                            val corner = CornerRadius(3.dp.toPx(), 3.dp.toPx())

                            // Draw background grid & locked blocks
                            for (r in 0 until rows) {
                                for (c in 0 until columns) {
                                    val x = c * (cellW + gap)
                                    val y = r * (cellH + gap)
                                    val color = board[r][c] ?: emptyCellColor
                                    drawRoundRect(
                                        color = color,
                                        topLeft = Offset(x, y),
                                        size = Size(cellW, cellH),
                                        cornerRadius = corner,
                                    )
                                }
                            }

                            // Draw ghost landing outline
                            if (!isGameOver) {
                                val ghostColor = currentPiece.type.color.copy(alpha = 0.35f)
                                currentPiece.matrix.forEachIndexed { pr, row ->
                                    row.forEachIndexed { pc, filled ->
                                        if (filled) {
                                            val gy = ghostY + pr
                                            val gx = currentPiece.position.x + pc
                                            if (gy in 0 until rows && gx in 0 until columns) {
                                                drawRoundRect(
                                                    color = ghostColor,
                                                    topLeft = Offset(gx * (cellW + gap), gy * (cellH + gap)),
                                                    size = Size(cellW, cellH),
                                                    cornerRadius = corner,
                                                    style = Stroke(width = 1.5.dp.toPx()),
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Draw active falling piece
                            currentPiece.matrix.forEachIndexed { pr, row ->
                                row.forEachIndexed { pc, filled ->
                                    if (filled) {
                                        val gy = currentPiece.position.y + pr
                                        val gx = currentPiece.position.x + pc
                                        if (gy in 0 until rows && gx in 0 until columns) {
                                            drawRoundRect(
                                                color = currentPiece.type.color,
                                                topLeft = Offset(gx * (cellW + gap), gy * (cellH + gap)),
                                                size = Size(cellW, cellH),
                                                cornerRadius = corner,
                                            )
                                        }
                                    }
                                }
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
                                    .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.55f), ContinuousRoundedRectangle(14.dp))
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
                                    .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.6f), ContinuousRoundedRectangle(14.dp))
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = {},
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Surface(
                                    modifier = Modifier.padding(16.dp),
                                    shape = ContinuousRoundedRectangle(20.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = "GAME OVER",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = GeistMono,
                                            color = orangeAccent,
                                        )
                                        Text(
                                            text = "Score: $score",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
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

            // 3. Touch Controls
            val controlsEnabled = !isPaused && !isGameOver
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilledIconButton(
                    onClick = { moveLeft() },
                    enabled = controlsEnabled,
                    modifier = Modifier.size(56.dp),
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.appColors.iconPrimary,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Move Left",
                    )
                }

                FilledIconButton(
                    onClick = { rotatePiece() },
                    enabled = controlsEnabled,
                    modifier = Modifier.size(60.dp),
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = orangeAccent,
                        contentColor = Color.White,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.RotateRight,
                        contentDescription = "Rotate",
                    )
                }

                FilledIconButton(
                    onClick = { moveRight() },
                    enabled = controlsEnabled,
                    modifier = Modifier.size(56.dp),
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.appColors.iconPrimary,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Move Right",
                    )
                }

                FilledIconButton(
                    onClick = { hardDrop() },
                    enabled = controlsEnabled,
                    modifier = Modifier.size(56.dp),
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.appColors.iconPrimary,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowDownward,
                        contentDescription = "Hard Drop",
                    )
                }
            }
        }
    }
}