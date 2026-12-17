package com.awras.mono.features.tools.games

import android.annotation.SuppressLint
import android.os.SystemClock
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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

@SuppressLint("DefaultLocale")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SchulteGridScreen(
    onBackClick: () -> Unit,
) {
    val haptics = LocalTactileFeedback.current
    val orangeAccent = MaterialTheme.colorScheme.primaryContainer
    val errorColor = MaterialTheme.colorScheme.error

    var gridSize by remember { mutableIntStateOf(5) }
    var targetNumber by remember { mutableIntStateOf(1) }
    var isTimerRunning by remember { mutableStateOf(false) }
    var elapsedTimeMillis by remember { mutableLongStateOf(0L) }
    var isCompleted by remember { mutableStateOf(false) }
    var isNewBest by remember { mutableStateOf(false) }

    // Track best time independently for each grid size (3, 4, 5, 6)
    val bestTimesBySize = remember { mutableStateMapOf<Int, Long>() }
    val currentBestMillis = bestTimesBySize[gridSize] ?: 0L

    // Brief visual feedback when user taps the wrong number
    var wrongCellNumber by remember { mutableStateOf<Int?>(null) }
    var wrongTapToken by remember { mutableIntStateOf(0) }

    val totalNumbers = gridSize * gridSize
    var gridNumbers by remember(gridSize) {
        mutableStateOf((1..totalNumbers).shuffled())
    }

    // Monotonic timer loop
    LaunchedEffect(isTimerRunning, isCompleted) {
        if (isTimerRunning && !isCompleted) {
            val startTime = SystemClock.elapsedRealtime() - elapsedTimeMillis
            while (isTimerRunning && !isCompleted) {
                elapsedTimeMillis = SystemClock.elapsedRealtime() - startTime
                delay(16L)
            }
        }
    }

    // Clear wrong-cell highlight after a short flash
    LaunchedEffect(wrongTapToken) {
        if (wrongCellNumber != null) {
            delay(220L)
            wrongCellNumber = null
        }
    }

    fun resetGame(newSize: Int = gridSize) {
        gridSize = newSize
        targetNumber = 1
        isTimerRunning = false
        elapsedTimeMillis = 0L
        isCompleted = false
        isNewBest = false
        wrongCellNumber = null
        gridNumbers = (1..(newSize * newSize)).shuffled()
        haptics.click()
    }

    fun onCellClick(number: Int) {
        if (isCompleted) return
        if (number < targetNumber) return // Ignore already completed cells

        if (!isTimerRunning) {
            isTimerRunning = true
        }

        if (number == targetNumber) {
            wrongCellNumber = null
            if (targetNumber == totalNumbers) {
                isCompleted = true
                isTimerRunning = false
                haptics.success()

                val previousBest = bestTimesBySize[gridSize] ?: 0L
                if (previousBest == 0L || elapsedTimeMillis < previousBest) {
                    bestTimesBySize[gridSize] = elapsedTimeMillis
                    isNewBest = true
                }
            } else {
                haptics.tick()
                targetNumber++
            }
        } else {
            wrongCellNumber = number
            wrongTapToken++
            haptics.click()
        }
    }

    val formattedTime = remember(elapsedTimeMillis) { formatSchulteTime(elapsedTimeMillis) }
    val formattedBestTime = remember(currentBestMillis) {
        if (currentBestMillis == 0L) "--.--s" else formatSchulteTime(currentBestMillis)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DatumToolTopBar(
                title = "Schulte Grid",
                description = "Tap numbers in speed sequence 1 to $totalNumbers",
                icon = TablerIcons.GridDots,
                onBackClick = onBackClick,
            )
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = !isCompleted,
                enter = fadeIn(tween(180)) + scaleIn(tween(180)),
                exit = fadeOut(tween(140)) + scaleOut(tween(140)),
            ) {
                ExtendedFloatingActionButton(
                    onClick = { resetGame() },
                    containerColor = orangeAccent,
                    contentColor = Color.White,
                    shape = ContinuousCapsule,
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "RESTART",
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
                // 1. Grid Size Selector
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    listOf(3, 4, 5, 6).forEach { size ->
                        FilterChip(
                            selected = gridSize == size,
                            onClick = {
                                if (gridSize != size) {
                                    resetGame(size)
                                } else {
                                    resetGame()
                                }
                            },
                            label = {
                                Text(
                                    text = "${size}×${size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (gridSize == size) FontWeight.Bold else FontWeight.Medium,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = orangeAccent,
                                selectedLabelColor = Color.White,
                                containerColor = MaterialTheme.colorScheme.surface,
                                labelColor = MaterialTheme.appColors.textSecondary,
                            ),
                            border = null,
                            shape = RoundedCornerShape(10.dp),
                        )
                    }
                }

                // 2. Stats Banner (equal weights to prevent shifting/clipping)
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
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.Start,
                        ) {
                            Text(
                                text = "NEXT",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.appColors.textSecondary,
                                fontSize = 10.sp,
                                maxLines = 1,
                            )
                            Text(
                                text = if (isCompleted) "DONE" else "$targetNumber",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Black,
                                fontFamily = GeistMono,
                                color = orangeAccent,
                                maxLines = 1,
                                overflow = TextOverflow.Clip,
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1.3f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "TIME",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.appColors.textSecondary,
                                fontSize = 10.sp,
                                maxLines = 1,
                            )
                            Text(
                                text = formattedTime,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                fontFamily = GeistMono,
                                color = MaterialTheme.appColors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Clip,
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1.1f),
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
                                text = formattedBestTime,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                fontFamily = GeistMono,
                                color = MaterialTheme.appColors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Clip,
                            )
                        }
                    }
                }

                // 3. Schulte Number Grid (weighted rows/cols — exact squares, no LazyGrid clipping)
                val spacing = when (gridSize) {
                    3 -> 10.dp
                    4 -> 8.dp
                    5 -> 7.dp
                    else -> 6.dp
                }

                val cellCorner = when (gridSize) {
                    3 -> 18.dp
                    4 -> 16.dp
                    5 -> 14.dp
                    else -> 12.dp
                }

                val numberFontSize = when (gridSize) {
                    3 -> 30.sp
                    4 -> 24.sp
                    5 -> 20.sp
                    else -> 16.sp
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .aspectRatio(1f),
                    verticalArrangement = Arrangement.spacedBy(spacing),
                ) {
                    for (row in 0 until gridSize) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(spacing),
                        ) {
                            for (col in 0 until gridSize) {
                                val index = row * gridSize + col
                                val num = gridNumbers.getOrNull(index) ?: continue
                                val isPassed = isCompleted || num < targetNumber
                                val isWrong = wrongCellNumber == num

                                val containerColor by animateColorAsState(
                                    targetValue = when {
                                        isWrong -> errorColor.copy(alpha = 0.2f)
                                        isPassed -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                                        else -> MaterialTheme.colorScheme.surface
                                    },
                                    animationSpec = tween(durationMillis = 120),
                                    label = "cellBg",
                                )

                                val contentColor by animateColorAsState(
                                    targetValue = when {
                                        isWrong -> errorColor
                                        isPassed -> MaterialTheme.appColors.textDisabled
                                        else -> MaterialTheme.appColors.textPrimary
                                    },
                                    animationSpec = tween(durationMillis = 120),
                                    label = "cellText",
                                )

                                val borderStroke = if (isWrong) {
                                    BorderStroke(1.5.dp, errorColor.copy(alpha = 0.7f))
                                } else {
                                    null
                                }

                                Surface(
                                    onClick = { onCellClick(num) },
                                    enabled = !isCompleted && !isPassed,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    shape = ContinuousRoundedRectangle(cellCorner),
                                    color = containerColor,
                                    border = borderStroke,
                                ) {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = "$num",
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = GeistMono,
                                            fontSize = numberFontSize,
                                            color = contentColor,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Completion Overlay with dimmed scrim
            AnimatedVisibility(
                visible = isCompleted,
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
                                    text = if (isNewBest) "NEW BEST!" else "COMPLETE!",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = orangeAccent,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                                )
                            }

                            Text(
                                text = formattedTime,
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.Black,
                                fontFamily = GeistMono,
                                color = MaterialTheme.appColors.textPrimary,
                            )

                            Text(
                                text = "${gridSize}×${gridSize} • Best: $formattedBestTime",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.appColors.textSecondary,
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Button(
                                onClick = { resetGame() },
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
                                    text = "PLAY AGAIN",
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

@SuppressLint("DefaultLocale")
private fun formatSchulteTime(millis: Long): String {
    val seconds = millis / 1000
    val centiseconds = (millis % 1000) / 10
    return String.format("%02d.%02ds", seconds, centiseconds)
}