package com.awras.mono.features.tools.games

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.awras.mono.ui.components.DatumToolTopBar
import com.awras.mono.ui.theme.GeistMono
import com.awras.mono.ui.theme.LocalTactileFeedback
import com.awras.mono.ui.theme.appColors
import com.kyant.capsule.ContinuousCapsule
import com.kyant.capsule.ContinuousRoundedRectangle
import compose.icons.TablerIcons
import compose.icons.tablericons.DeviceTv
import kotlinx.coroutines.delay

val ledColorsList = listOf(
    "Amber" to Color(0xFFFF9900),
    "Neon Green" to Color(0xFF00FF66),
    "Electric Blue" to Color(0xFF00C8FF),
    "Crimson" to Color(0xFFFF3344),
    "Cyber Purple" to Color(0xFFBB00FF),
    "Pure White" to Color(0xFFFFFFFF),
)

/**
 * Full-color LED matrix representation.
 * Each cell stores an ARGB int (0 = off / unlit diode).
 */
class LedMatrix(
    val width: Int,
    val height: Int,
    val pixels: IntArray,
) {
    fun getPixelColor(x: Int, y: Int): Int {
        if (width <= 0 || height <= 0 || y !in 0 until height) return 0
        val wrappedX = ((x % width) + width) % width
        return pixels[y * width + wrappedX]
    }
}

/**
 * Renders ANY text + color emoji string into a high-res ARGB LED matrix.
 * Standard white text glyphs get tinted with [textColor]; color emojis keep
 * their true RGB colors straight from Android's emoji font renderer.
 */
fun renderTextToColorLedMatrix(
    text: String,
    textColor: Color,
    matrixHeight: Int = 18,
    paddingCols: Int = 10,
): LedMatrix {
    val safeText = text.ifEmpty { " " }

    val paint = Paint().apply {
        isAntiAlias = false
        isSubpixelText = false
        color = AndroidColor.WHITE
        textSize = matrixHeight * 0.80f
        typeface = Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.LEFT
    }

    val textWidth = paint.measureText(safeText).toInt().coerceAtLeast(matrixHeight)
    val totalWidth = (textWidth + paddingCols * 2).coerceAtLeast(matrixHeight)

    val bitmap = Bitmap.createBitmap(totalWidth, matrixHeight, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)
    canvas.drawColor(AndroidColor.TRANSPARENT)

    val fm = paint.fontMetrics
    val baselineY = (matrixHeight / 2f) - ((fm.descent + fm.ascent) / 2f)
    canvas.drawText(safeText, paddingCols.toFloat(), baselineY, paint)

    val rawPixels = IntArray(totalWidth * matrixHeight)
    bitmap.getPixels(rawPixels, 0, totalWidth, 0, 0, totalWidth, matrixHeight)
    bitmap.recycle()

    val tintArgb = textColor.toArgb()

    val outPixels = IntArray(rawPixels.size)
    for (i in rawPixels.indices) {
        val px = rawPixels[i]
        val a = AndroidColor.alpha(px)
        // Higher threshold + hard cutoff removes all soft fringe dots
        if (a < 110) {
            outPixels[i] = 0
            continue
        }

        val r = AndroidColor.red(px)
        val g = AndroidColor.green(px)
        val b = AndroidColor.blue(px)

        val maxC = maxOf(r, g, b)
        val minC = minOf(r, g, b)
        val isMonochromeWhite = (maxC - minC) < 18 && maxC > 180

        outPixels[i] = if (isMonochromeWhite) {
            tintArgb
        } else {
            val br = (r * 1.12f).toInt().coerceIn(0, 255)
            val bg = (g * 1.12f).toInt().coerceIn(0, 255)
            val bb = (b * 1.12f).toInt().coerceIn(0, 255)
            AndroidColor.argb(255, br, bg, bb)
        }
    }

    return LedMatrix(width = totalWidth, height = matrixHeight, pixels = outPixels)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LedSignScreen(
    onBackClick: () -> Unit,
) {
    val haptics = LocalTactileFeedback.current
    val view = LocalView.current

    var textInput by remember { mutableStateOf("WELCOME TO MONO 🔥 🚀 ❤️ 🎉 👑 💎") }
    var selectedLedColor by remember { mutableStateOf(ledColorsList[0].second) }
    var scrollSpeed by remember { mutableFloatStateOf(16f) }
    var scrollLeft by remember { mutableStateOf(true) }
    var isPaused by remember { mutableStateOf(false) }
    var isFullscreen by remember { mutableStateOf(false) }
    var showExitHint by remember { mutableStateOf(false) }

    var matrixHeight by remember { mutableIntStateOf(18) }
    val ledMatrix = remember(textInput, selectedLedColor, matrixHeight) {
        renderTextToColorLedMatrix(
            text = textInput,
            textColor = selectedLedColor,
            matrixHeight = matrixHeight,
            paddingCols = 14,
        )
    }

    var scrollOffset by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isPaused, scrollSpeed, scrollLeft, ledMatrix.width) {
        if (isPaused || ledMatrix.width <= 0) return@LaunchedEffect
        var lastFrameNanos = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = ((now - lastFrameNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
            lastFrameNanos = now
            val delta = scrollSpeed * dt
            scrollOffset = if (scrollLeft) {
                (scrollOffset + delta) % ledMatrix.width
            } else {
                (scrollOffset - delta + ledMatrix.width) % ledMatrix.width
            }
        }
    }

    DisposableEffect(isFullscreen) {
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        if (isFullscreen) {
            controller?.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller?.hide(WindowInsetsCompat.Type.systemBars())
            showExitHint = true
        } else {
            controller?.show(WindowInsetsCompat.Type.systemBars())
        }
        onDispose {
            controller?.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    LaunchedEffect(showExitHint, isFullscreen) {
        if (isFullscreen && showExitHint) {
            delay(2200L)
            showExitHint = false
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = if (isFullscreen) Color(0xFF040406) else MaterialTheme.colorScheme.background,
        topBar = {
            if (!isFullscreen) {
                DatumToolTopBar(
                    title = "LED Sign",
                    description = "Flat color-emoji LED dot matrix marquee",
                    icon = TablerIcons.DeviceTv,
                    onBackClick = onBackClick,
                    rightActionIcon = Icons.Default.Fullscreen,
                    onRightActionClick = {
                        isFullscreen = true
                        haptics.click()
                    },
                )
            }
        },
    ) { innerPadding ->
        if (isFullscreen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF040406))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        isFullscreen = false
                        haptics.click()
                    },
                contentAlignment = Alignment.Center,
            ) {
                LedMatrixCanvas(
                    matrix = ledMatrix,
                    scrollOffset = scrollOffset,
                    isRotatedFullscreen = true,
                    modifier = Modifier.fillMaxSize(),
                )

                AnimatedVisibility(
                    visible = showExitHint,
                    enter = fadeIn(tween(250)),
                    exit = fadeOut(tween(450)),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 28.dp),
                ) {
                    Surface(
                        shape = ContinuousCapsule,
                        color = Color.White.copy(alpha = 0.14f),
                    ) {
                        Text(
                            text = "TAP ANYWHERE TO EXIT",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.2.sp,
                            color = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // 1. Flat LED Matrix Preview Card (no border stroke, no shadow)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            isPaused = !isPaused
                            haptics.tick()
                        },
                    shape = ContinuousRoundedRectangle(24.dp),
                    color = Color(0xFF07070A),
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        LedMatrixCanvas(
                            matrix = ledMatrix,
                            scrollOffset = scrollOffset,
                            isRotatedFullscreen = false,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(10.dp),
                        )

                        OverlayAnimatedVisibility(
                            visible = isPaused,
                            enter = fadeIn(tween(150)),
                            exit = fadeOut(tween(150)),
                            modifier = Modifier.align(Alignment.Center),
                        ) {
                            Surface(
                                shape = ContinuousCapsule,
                                color = Color.Black.copy(alpha = 0.7f),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Pause,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = "PAUSED",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = GeistMono,
                                        color = Color.White,
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. Fullscreen Launch Button
                Button(
                    onClick = {
                        isFullscreen = true
                        haptics.click()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = ContinuousCapsule,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = selectedLedColor,
                        contentColor = if (selectedLedColor == Color.White || selectedLedColor == ledColorsList[1].second) {
                            Color.Black
                        } else {
                            Color.White
                        },
                    ),
                    contentPadding = PaddingValues(vertical = 13.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Fullscreen,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "LAUNCH FULL-SCREEN SIGN",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                    )
                }

                // 3. Message & Emoji Input
                TextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            text = "Type message + emojis...",
                            color = MaterialTheme.appColors.textTertiary,
                        )
                    },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                    ),
                    shape = RoundedCornerShape(18.dp),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = GeistMono),
                )

                // 4. Text LED Color Picker (no border stroke)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "TEXT LED COLOR",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.appColors.textSecondary,
                        fontSize = 10.sp,
                    )
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(ledColorsList) { (colorName, color) ->
                            val isSelected = selectedLedColor == color
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedLedColor = color
                                    haptics.tick()
                                },
                                leadingIcon = {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .background(color, CircleShape),
                                    )
                                },
                                label = {
                                    Text(
                                        text = colorName,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    selectedLabelColor = MaterialTheme.appColors.textPrimary,
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    labelColor = MaterialTheme.appColors.textSecondary,
                                ),
                                border = null,
                                shape = RoundedCornerShape(12.dp),
                            )
                        }
                    }
                }

                // 5. Playback Controls Row (Direction + Play/Pause)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilledTonalButton(
                        onClick = {
                            scrollLeft = !scrollLeft
                            haptics.tick()
                        },
                        modifier = Modifier.weight(1f),
                        shape = ContinuousRoundedRectangle(14.dp),
                    ) {
                        Icon(
                            imageVector = if (scrollLeft) Icons.AutoMirrored.Filled.ArrowBack else Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (scrollLeft) "LEFT" else "RIGHT", style = MaterialTheme.typography.labelSmall)
                    }

                    FilledTonalButton(
                        onClick = {
                            isPaused = !isPaused
                            haptics.tick()
                        },
                        modifier = Modifier.weight(1f),
                        shape = ContinuousRoundedRectangle(14.dp),
                    ) {
                        Icon(
                            imageVector = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isPaused) "RESUME" else "PAUSE", style = MaterialTheme.typography.labelSmall)
                    }
                }

                // 6. Scroll Speed Slider
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "SCROLL SPEED",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.appColors.textSecondary,
                            fontSize = 10.sp,
                        )
                        Text(
                            text = "${scrollSpeed.toInt()} cols/s",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = GeistMono,
                            color = selectedLedColor,
                        )
                    }
                    Slider(
                        value = scrollSpeed,
                        onValueChange = { scrollSpeed = it },
                        valueRange = 4f..40f,
                        colors = SliderDefaults.colors(
                            thumbColor = selectedLedColor,
                            activeTrackColor = selectedLedColor,
                        ),
                    )
                }

                // 7. Matrix Resolution Slider
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "MATRIX RESOLUTION",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.appColors.textSecondary,
                            fontSize = 10.sp,
                        )
                        Text(
                            text = "$matrixHeight rows",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = GeistMono,
                            color = selectedLedColor,
                        )
                    }
                    Slider(
                        value = matrixHeight.toFloat(),
                        onValueChange = { matrixHeight = it.toInt() },
                        valueRange = 12f..36f,
                        steps = 23,
                        colors = SliderDefaults.colors(
                            thumbColor = selectedLedColor,
                            activeTrackColor = selectedLedColor,
                        ),
                    )
                }
            }
        }
    }
}

/**
 * Pure flat LED dot matrix renderer — solid circles only, no glow, shadow, or inner bulbs.
 */
@Composable
private fun LedMatrixCanvas(
    matrix: LedMatrix,
    scrollOffset: Float,
    isRotatedFullscreen: Boolean,
    modifier: Modifier = Modifier,
) {
    val unlitDot = Color(0xFF15151E)

    Canvas(modifier = modifier) {
        val boardW = if (isRotatedFullscreen) size.height else size.width
        val boardH = if (isRotatedFullscreen) size.width else size.height

        if (boardW <= 0f || boardH <= 0f || matrix.height <= 0) return@Canvas

        val rows = matrix.height
        val cellSize = boardH / rows
        val cols = (boardW / cellSize).toInt().coerceAtLeast(1)
        val dotRadius = cellSize * 0.38f

        // Integer column shift only — keeps every physical dot locked in place
        val columnShift = scrollOffset.toInt()

        // Center the fixed grid cleanly inside the available area
        val usedW = cols * cellSize
        val originX = (if (isRotatedFullscreen) (size.width - boardW) / 2f else 0f) + (boardW - usedW) / 2f
        val originY = if (isRotatedFullscreen) (size.height - boardH) / 2f else 0f

        rotate(
            degrees = if (isRotatedFullscreen) 90f else 0f,
            pivot = center,
        ) {
            for (r in 0 until rows) {
                val cy = originY + r * cellSize + cellSize / 2f
                for (c in 0 until cols) {
                    val cx = originX + c * cellSize + cellSize / 2f
                    val argb = matrix.getPixelColor(c + columnShift, r)
                    drawCircle(
                        color = if (argb == 0) unlitDot else Color(argb),
                        radius = dotRadius,
                        center = Offset(cx, cy),
                    )
                }
            }
        }
    }
}