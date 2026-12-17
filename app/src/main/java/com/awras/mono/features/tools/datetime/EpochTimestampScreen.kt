package com.awras.mono.features.tools.datetime

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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
import compose.icons.tablericons.Clock
import kotlinx.coroutines.delay
import java.lang.Long
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EpochTimestampScreen(
    onBackClick: () -> Unit,
) {
    val context = LocalContext.current
    val haptics = LocalTactileFeedback.current
    val orangeAccent = MaterialTheme.colorScheme.primaryContainer

    var liveTimestampMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var isLiveTickerActive by remember { mutableStateOf(true) }
    var customInputText by remember { mutableStateOf("") }

    // Ticker coroutine
    LaunchedEffect(isLiveTickerActive) {
        while (isLiveTickerActive) {
            liveTimestampMillis = System.currentTimeMillis()
            delay(50)
        }
    }

    val currentInstant = remember(liveTimestampMillis) { Instant.ofEpochMilli(liveTimestampMillis) }
    val currentZdtLocal = remember(currentInstant) { ZonedDateTime.ofInstant(currentInstant, ZoneId.systemDefault()) }
    val currentZdtUtc = remember(currentInstant) { ZonedDateTime.ofInstant(currentInstant, ZoneOffset.UTC) }

    val epochSeconds = liveTimestampMillis / 1000L
    val epochMillis = liveTimestampMillis
    val hexEpoch = remember(epochSeconds) { "0x" + Long.toHexString(epochSeconds).uppercase() }
    val isoLocal = remember(currentZdtLocal) { currentZdtLocal.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME) }
    val isoUtc = remember(currentZdtUtc) { currentZdtUtc.format(DateTimeFormatter.ISO_INSTANT) }

    val dayOfYear = remember(currentZdtLocal) { currentZdtLocal.dayOfYear }
    val weekOfYear = remember(currentZdtLocal) { currentZdtLocal.get(ChronoField.ALIGNED_WEEK_OF_YEAR) }
    val isLeapYear = remember(currentZdtLocal) { currentZdtLocal.toLocalDate().isLeapYear }

    fun copyToClipboard(label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(label, text)
        clipboard.setPrimaryClip(clip)
        haptics.success()
        Toast.makeText(context, "Copied $label", Toast.LENGTH_SHORT).show()
    }

    fun parseAndApplyInput(text: String) {
        if (text.isBlank()) return
        try {
            val parsedLong = text.trim().toLong()
            liveTimestampMillis = if (parsedLong < 100000000000L) parsedLong * 1000L else parsedLong
            isLiveTickerActive = false
            haptics.click()
        } catch (_: Exception) {
            try {
                val parsedInstant = Instant.parse(text.trim())
                liveTimestampMillis = parsedInstant.toEpochMilli()
                isLiveTickerActive = false
                haptics.click()
            } catch (_: Exception) {
                Toast.makeText(context, "Invalid Timestamp / ISO format", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DatumToolTopBar(
                title = "Epoch Engine",
                description = "UNIX Timestamp, ISO-8601 & Hex Radix Inspector",
                icon = TablerIcons.Clock,
                onBackClick = onBackClick,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // ==================== 1. LIVE HERO TICKER CARD ====================
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = ContinuousRoundedRectangle(24.dp),
                color = MaterialTheme.colorScheme.surface,
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = ContinuousCapsule,
                            color = orangeAccent,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (isLiveTickerActive) Color.White else MaterialTheme.appColors.textDisabled),
                                )
                                Text(
                                    text = if (isLiveTickerActive) "LIVE TICKER" else "PAUSED / MANUAL",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                isLiveTickerActive = !isLiveTickerActive
                                if (isLiveTickerActive) haptics.click() else haptics.tick()
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Toggle Live Ticker",
                                tint = MaterialTheme.appColors.iconPrimary,
                            )
                        }
                    }

                    // Ticker Main Digits
                    Text(
                        text = "$epochSeconds",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold,
                        fontFamily = GeistMono,
                        color = orangeAccent,
                        fontSize = 38.sp,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "MILLISECONDS: $epochMillis",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = GeistMono,
                            color = MaterialTheme.appColors.textSecondary,
                        )

                        Text(
                            text = hexEpoch,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = GeistMono,
                            color = orangeAccent,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            // ==================== 2. MANUAL CONVERTER INPUT ====================
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = ContinuousRoundedRectangle(20.dp),
                color = MaterialTheme.colorScheme.surface,
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "TIMESTAMP / ISO-8601 CONVERTER",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = MaterialTheme.appColors.textSecondary,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextField(
                            value = customInputText,
                            onValueChange = { customInputText = it },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                            placeholder = {
                                Text(
                                    "Paste Epoch (s/ms) or ISO date...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.appColors.textTertiary,
                                )
                            },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                            ),
                            shape = RoundedCornerShape(16.dp),
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = GeistMono),
                        )

                        Button(
                            onClick = { parseAndApplyInput(customInputText) },
                            shape = ContinuousRoundedRectangle(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = orangeAccent),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            modifier = Modifier.height(50.dp),
                        ) {
                            Text(
                                "PARSE",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                        }
                    }
                }
            }

            // ==================== 3. FORMATTED TELEMETRY CARDS ====================
            Text(
                text = "DATE & TIME TELEMETRY",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = MaterialTheme.appColors.textSecondary,
            )

            listOf(
                "LOCAL TIME" to isoLocal,
                "UTC / GMT" to isoUtc,
                "UNIX EPOCH (SEC)" to "$epochSeconds",
                "UNIX EPOCH (MS)" to "$epochMillis",
                "HEX RADIX" to hexEpoch,
            ).forEach { (label, value) ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { copyToClipboard(label, value) },
                    shape = ContinuousRoundedRectangle(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = MaterialTheme.appColors.textSecondary,
                            )
                            Text(
                                text = value,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                fontFamily = GeistMono,
                                fontSize = 14.sp,
                                color = MaterialTheme.appColors.textPrimary,
                            )
                        }

                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy",
                            tint = MaterialTheme.appColors.iconSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            // ==================== 4. METADATA STATS ====================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = ContinuousRoundedRectangle(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "DAY OF YEAR",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = MaterialTheme.appColors.textSecondary,
                        )
                        Text(
                            text = "Day $dayOfYear / 365",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            fontFamily = GeistMono,
                            color = MaterialTheme.appColors.textPrimary,
                        )
                    }
                }

                Surface(
                    modifier = Modifier.weight(1f),
                    shape = ContinuousRoundedRectangle(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "WEEK / LEAP",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = MaterialTheme.appColors.textSecondary,
                        )
                        Text(
                            text = "Wk $weekOfYear • ${if (isLeapYear) "Leap Yr" else "Standard"}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            fontFamily = GeistMono,
                            color = MaterialTheme.appColors.textPrimary,
                        )
                    }
                }
            }
        }
    }
}
