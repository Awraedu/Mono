package com.awras.mono.features.tools.games

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import compose.icons.tablericons.Award
import compose.icons.tablericons.GridDots
import kotlinx.coroutines.delay

enum class MemoryGameState { IDLE, WATCHING, PLAYER_TURN, GAME_OVER }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlowMemoryScreen(
    onBackClick: () -> Unit,
) {
    val haptics = LocalTactileFeedback.current
    val orangeAccent = MaterialTheme.colorScheme.primaryContainer
    val errorColor = MaterialTheme.colorScheme.error

    val gridSize = 3
    val totalTiles = gridSize * gridSize

    var gameState by remember { mutableStateOf(MemoryGameState.IDLE) }
    var level by remember { mutableIntStateOf(1) }
    var highScore by remember { mutableIntStateOf(0) }
    var isNewBest by remember { mutableStateOf(false) }

    var activeSequence by remember { mutableStateOf(listOf<Int>()) }
    var playerStepIndex by remember { mutableIntStateOf(0) }

    var activeFlashingTile by remember { mutableStateOf<Int?>(null) }
    var playerFlashingTile by remember { mutableStateOf<Int?>(null) }
    var playerTapToken by remember { mutableIntStateOf(0) }

    var wrongTile by remember { mutableStateOf<Int?>(null) }
    var expectedTileOnError by remember { mutableStateOf<Int?>(null) }

    // Monotonic token to safely re-trigger sequence playback even if restarted
    var playbackToken by remember { mutableIntStateOf(0) }

    fun startNextLevel(currentSeq: List<Int> = activeSequence) {
        val nextTile = (0 until totalTiles).random()
        activeSequence = currentSeq + nextTile
        playerStepIndex = 0
        activeFlashingTile = null
        playerFlashingTile = null
        wrongTile = null
        expectedTileOnError = null
        gameState = MemoryGameState.WATCHING
        playbackToken++
    }

    fun startNewGame() {
        haptics.click()
        level = 1
        isNewBest = false
        activeSequence = emptyList()
        startNextLevel(emptyList())
    }

    // Sequence flashing loop
    LaunchedEffect(playbackToken) {
        if (gameState == MemoryGameState.WATCHING && activeSequence.isNotEmpty()) {
            delay(500L)
            val flashSpeed = (560 - (level * 22)).coerceAtLeast(200).toLong()
            val gapSpeed = (160 - (level * 6)).coerceAtLeast(90).toLong()

            for (tileIndex in activeSequence) {
                activeFlashingTile = tileIndex
                haptics.tick()
                delay(flashSpeed)
                activeFlashingTile = null
                delay(gapSpeed)
            }

            playerStepIndex = 0
            gameState = MemoryGameState.PLAYER_TURN
        }
    }

    // Clear brief player-tap flash
    LaunchedEffect(playerTapToken) {
        if (playerFlashingTile != null) {
            delay(180L)
            playerFlashingTile = null
        }
    }

    fun onTileClick(tileIndex: Int) {
        if (gameState != MemoryGameState.PLAYER_TURN) return

        val expectedTile = activeSequence.getOrNull(playerStepIndex) ?: return
        if (tileIndex == expectedTile) {
            playerFlashingTile = tileIndex
            playerTapToken++

            if (playerStepIndex == activeSequence.lastIndex) {
                haptics.success()
                if (level > highScore) {
                    highScore = level
                    isNewBest = true
                }
                level++
                startNextLevel()
            } else {
                haptics.tick()
                playerStepIndex++
            }
        } else {
            haptics.click()
            wrongTile = tileIndex
            expectedTileOnError = expectedTile
            gameState = MemoryGameState.GAME_OVER
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DatumToolTopBar(
                title = "Flow Memory",
                description = "Repeat the flashing tile sequence from memory",
                icon = TablerIcons.GridDots,
                onBackClick = onBackClick,
            )
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = gameState != MemoryGameState.GAME_OVER,
                enter = fadeIn(tween(180)) + scaleIn(tween(180)),
                exit = fadeOut(tween(140)) + scaleOut(tween(140)),
            ) {
                ExtendedFloatingActionButton(
                    onClick = { startNewGame() },
                    containerColor = orangeAccent,
                    contentColor = Color.White,
                    shape = ContinuousCapsule,
                ) {
                    Icon(
                        imageVector = if (gameState == MemoryGameState.IDLE) Icons.Default.PlayArrow else Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (gameState == MemoryGameState.IDLE) "START TEST" else "RESTART",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        },
        floatingActionButtonPosition = FabPosition.Center,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 96.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // 1. Status & High Score Banner (equal weights to prevent shifting/clipping)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = ContinuousRoundedRectangle(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(0.9f),
                            horizontalAlignment = Alignment.Start,
                        ) {
                            Text(
                                text = "LEVEL",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.appColors.textSecondary,
                                fontSize = 10.sp,
                                maxLines = 1,
                            )
                            Text(
                                text = if (gameState == MemoryGameState.IDLE) "-" else "$level",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Black,
                                fontFamily = GeistMono,
                                color = orangeAccent,
                                maxLines = 1,
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1.4f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "STATUS",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.appColors.textSecondary,
                                fontSize = 10.sp,
                                maxLines = 1,
                            )
                            Text(
                                text = when (gameState) {
                                    MemoryGameState.IDLE -> "Ready"
                                    MemoryGameState.WATCHING -> "WATCH"
                                    MemoryGameState.PLAYER_TURN -> "YOUR TURN"
                                    MemoryGameState.GAME_OVER -> "GAME OVER"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = when (gameState) {
                                    MemoryGameState.WATCHING -> orangeAccent
                                    MemoryGameState.PLAYER_TURN -> MaterialTheme.appColors.textPrimary
                                    MemoryGameState.GAME_OVER -> errorColor
                                    MemoryGameState.IDLE -> MaterialTheme.appColors.textSecondary
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Clip,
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
                                text = if (highScore == 0) "-" else "Lvl $highScore",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                fontFamily = GeistMono,
                                color = MaterialTheme.appColors.textPrimary,
                                maxLines = 1,
                            )
                        }
                    }
                }

                // 2. Sequence Step Progress Dots
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    if (activeSequence.isNotEmpty() && gameState != MemoryGameState.IDLE) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            activeSequence.indices.forEach { idx ->
                                val filled = gameState == MemoryGameState.PLAYER_TURN && idx < playerStepIndex
                                Box(
                                    modifier = Modifier
                                        .size(if (filled) 8.dp else 6.dp)
                                        .background(
                                            color = when {
                                                filled -> orangeAccent
                                                gameState == MemoryGameState.WATCHING -> orangeAccent.copy(alpha = 0.25f)
                                                else -> MaterialTheme.appColors.textDisabled.copy(alpha = 0.4f)
                                            },
                                            shape = CircleShape,
                                        ),
                                )
                            }
                        }
                    }
                }

                // 3. Memory Grid Canvas (weighted rows/cols — exact squares, no LazyGrid clipping)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .aspectRatio(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    for (row in 0 until gridSize) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            for (col in 0 until gridSize) {
                                val tileIndex = row * gridSize + col
                                val isSequenceFlashing = activeFlashingTile == tileIndex
                                val isPlayerFlashing = playerFlashingTile == tileIndex
                                val isWrong = gameState == MemoryGameState.GAME_OVER && wrongTile == tileIndex
                                val isExpected = gameState == MemoryGameState.GAME_OVER && expectedTileOnError == tileIndex

                                val containerColor by animateColorAsState(
                                    targetValue = when {
                                        isWrong -> errorColor.copy(alpha = 0.28f)
                                        isExpected -> orangeAccent.copy(alpha = 0.35f)
                                        isSequenceFlashing || isPlayerFlashing -> orangeAccent
                                        gameState == MemoryGameState.GAME_OVER -> MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
                                        else -> MaterialTheme.colorScheme.surface
                                    },
                                    animationSpec = tween(durationMillis = 120),
                                    label = "tileBg",
                                )

                                val dotColor by animateColorAsState(
                                    targetValue = when {
                                        isSequenceFlashing || isPlayerFlashing -> Color.White
                                        isWrong -> errorColor
                                        isExpected -> orangeAccent
                                        else -> MaterialTheme.appColors.textDisabled.copy(alpha = 0.3f)
                                    },
                                    animationSpec = tween(durationMillis = 120),
                                    label = "tileDot",
                                )

                                val borderStroke = when {
                                    isWrong -> BorderStroke(1.5.dp, errorColor.copy(alpha = 0.75f))
                                    isExpected -> BorderStroke(1.5.dp, orangeAccent.copy(alpha = 0.75f))
                                    else -> null
                                }

                                Surface(
                                    onClick = { onTileClick(tileIndex) },
                                    enabled = gameState == MemoryGameState.PLAYER_TURN,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    shape = ContinuousRoundedRectangle(20.dp),
                                    color = containerColor,
                                    border = borderStroke,
                                ) {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Surface(
                                            modifier = Modifier.size(if (isSequenceFlashing || isPlayerFlashing) 16.dp else 12.dp),
                                            shape = RoundedCornerShape(8.dp),
                                            color = dotColor,
                                        ) {}
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Game Over Overlay with dimmed scrim
            AnimatedVisibility(
                visible = gameState == MemoryGameState.GAME_OVER,
                enter = fadeIn(tween(200)),
                exit = fadeOut(tween(150)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.45f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 32.dp),
                        shape = ContinuousRoundedRectangle(28.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp,
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Surface(
                                shape = ContinuousCapsule,
                                color = orangeAccent.copy(alpha = 0.15f),
                            ) {
                                Text(
                                    text = if (isNewBest) "NEW BEST!" else "LEVEL $level REACHED",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = orangeAccent,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                                )
                            }

                            Text(
                                text = "GAME OVER",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Black,
                                fontFamily = GeistMono,
                                color = MaterialTheme.appColors.textPrimary,
                            )

                            Text(
                                text = "Best Sequence: ${if (highScore == 0) "-" else "Level $highScore"}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.appColors.textSecondary,
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Button(
                                onClick = { startNewGame() },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = orangeAccent,
                                    contentColor = Color.White,
                                ),
                                shape = ContinuousCapsule,
                                contentPadding = PaddingValues(vertical = 12.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "TRY AGAIN",
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}