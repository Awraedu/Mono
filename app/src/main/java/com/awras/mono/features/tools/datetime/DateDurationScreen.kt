package com.awras.mono.features.tools.datetime

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import compose.icons.tablericons.Calendar
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateDurationScreen(
    onBackClick: () -> Unit,
) {
    val haptics = LocalTactileFeedback.current
    val orangeAccent = MaterialTheme.colorScheme.primaryContainer

    var startDate by remember { mutableStateOf(LocalDate.now()) }
    var endDate by remember { mutableStateOf(LocalDate.now().plusDays(30)) }

    var showStartDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }

    val formattedStart = remember(startDate) { startDate.format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy")) }
    val formattedEnd = remember(endDate) { endDate.format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy")) }

    // Analytics calculations
    val totalDays = remember(startDate, endDate) { ChronoUnit.DAYS.between(startDate, endDate) }
    val totalWeeks = remember(totalDays) { totalDays / 7 }
    val totalHours = remember(totalDays) { totalDays * 24 }
    val totalMinutes = remember(totalHours) { totalHours * 60 }

    val period = remember(startDate, endDate) {
        val (first, second) = if (startDate.isAfter(endDate)) endDate to startDate else startDate to endDate
        Period.between(first, second)
    }

    val (workdaysCount, weekendDaysCount) = remember(startDate, endDate) {
        if (startDate.isAfter(endDate)) {
            0L to 0L
        } else {
            var curr = startDate
            var workdays = 0L
            var weekends = 0L
            while (!curr.isAfter(endDate)) {
                if (curr.dayOfWeek == DayOfWeek.SATURDAY || curr.dayOfWeek == DayOfWeek.SUNDAY) {
                    weekends++
                } else {
                    workdays++
                }
                curr = curr.plusDays(1)
            }
            workdays to weekends
        }
    }

    val today = LocalDate.now()
    val progressFraction = remember(startDate, endDate, today) {
        if (startDate.isAfter(endDate) || totalDays == 0L) 0f
        else if (today.isBefore(startDate)) 0f
        else if (today.isAfter(endDate)) 1f
        else {
            val elapsed = ChronoUnit.DAYS.between(startDate, today).toFloat()
            (elapsed / totalDays.toFloat()).coerceIn(0f, 1f)
        }
    }

    if (showStartDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = startDate.toEpochDay() * 86400000L,
        )
        DatePickerDialog(
            onDismissRequest = { showStartDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            startDate = LocalDate.ofEpochDay(millis / 86400000L)
                        }
                        showStartDatePicker = false
                        haptics.click()
                    },
                ) {
                    Text("OK", color = orangeAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showStartDatePicker = false }) {
                    Text("CANCEL", color = MaterialTheme.appColors.textSecondary)
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showEndDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = endDate.toEpochDay() * 86400000L,
        )
        DatePickerDialog(
            onDismissRequest = { showEndDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            endDate = LocalDate.ofEpochDay(millis / 86400000L)
                        }
                        showEndDatePicker = false
                        haptics.click()
                    },
                ) {
                    Text("OK", color = orangeAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEndDatePicker = false }) {
                    Text("CANCEL", color = MaterialTheme.appColors.textSecondary)
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DatumToolTopBar(
                title = "Date Span",
                description = "Duration & Workday Analytics Engine",
                icon = TablerIcons.Calendar,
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
            // ==================== 1. START & END DATE CARDS ====================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Start Date Card
                Surface(
                    onClick = {
                        haptics.click()
                        showStartDatePicker = true
                    },
                    modifier = Modifier.weight(1f),
                    shape = ContinuousRoundedRectangle(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "START DATE",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = MaterialTheme.appColors.textSecondary,
                        )
                        Text(
                            text = formattedStart,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            fontFamily = GeistMono,
                            fontSize = 13.sp,
                            color = orangeAccent,
                        )
                    }
                }

                // End Date Card
                Surface(
                    onClick = {
                        haptics.click()
                        showEndDatePicker = true
                    },
                    modifier = Modifier.weight(1f),
                    shape = ContinuousRoundedRectangle(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "END DATE",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = MaterialTheme.appColors.textSecondary,
                        )
                        Text(
                            text = formattedEnd,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            fontFamily = GeistMono,
                            fontSize = 13.sp,
                            color = orangeAccent,
                        )
                    }
                }
            }

            // Quick Preset Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    "+7 Days" to 7L,
                    "+30 Days" to 30L,
                    "+90 Days" to 90L,
                    "+365 Days" to 365L,
                ).forEach { (label, days) ->
                    Surface(
                        onClick = {
                            haptics.tick()
                            startDate = LocalDate.now()
                            endDate = LocalDate.now().plusDays(days)
                        },
                        shape = ContinuousCapsule,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(vertical = 8.dp),
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.appColors.textPrimary,
                                fontSize = 10.sp,
                            )
                        }
                    }
                }
            }

            // ==================== 2. SPAN SUMMARY HERO CARD ====================
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = ContinuousRoundedRectangle(24.dp),
                color = MaterialTheme.colorScheme.surface,
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "TOTAL DURATION SPAN",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = MaterialTheme.appColors.textSecondary,
                    )

                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "$totalDays",
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Bold,
                            fontFamily = GeistMono,
                            color = orangeAccent,
                            fontSize = 42.sp,
                        )
                        Text(
                            text = "DAYS",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            fontFamily = GeistMono,
                            color = MaterialTheme.appColors.textPrimary,
                            modifier = Modifier.padding(bottom = 6.dp),
                        )
                    }

                    Text(
                        text = "${period.years} Years, ${period.months} Months, ${period.days} Days",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        fontFamily = GeistMono,
                        color = MaterialTheme.appColors.textPrimary,
                    )

                    // Timeline Progress Bar
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "TIMELINE PROGRESS",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                color = MaterialTheme.appColors.textSecondary,
                            )
                            Text(
                                text = "${(progressFraction * 100).toInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = GeistMono,
                                fontWeight = FontWeight.Bold,
                                color = orangeAccent,
                            )
                        }

                        LinearProgressIndicator(
                            progress = { progressFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape),
                            color = orangeAccent,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        )
                    }
                }
            }

            // ==================== 3. WORKDAYS VS WEEKENDS CARD ====================
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = ContinuousRoundedRectangle(20.dp),
                color = MaterialTheme.colorScheme.surface,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "WORKDAYS (MON-FRI)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = MaterialTheme.appColors.textSecondary,
                        )
                        Text(
                            text = "$workdaysCount Days",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            fontFamily = GeistMono,
                            color = orangeAccent,
                        )
                    }

                    VerticalDivider(
                        modifier = Modifier
                            .height(36.dp)
                            .width(1.dp),
                        color = MaterialTheme.colorScheme.outline,
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "WEEKEND DAYS",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = MaterialTheme.appColors.textSecondary,
                        )
                        Text(
                            text = "$weekendDaysCount Days",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            fontFamily = GeistMono,
                            color = MaterialTheme.appColors.textPrimary,
                        )
                    }
                }
            }

            // ==================== 4. TIME UNITS BREAKDOWN ====================
            Text(
                text = "UNIT EQUIVALENTS",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = MaterialTheme.appColors.textSecondary,
            )

            listOf(
                "Weeks" to "$totalWeeks Wks",
                "Hours" to "$totalHours Hrs",
                "Minutes" to "$totalMinutes Mins",
            ).forEach { (unitName, valStr) ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = ContinuousRoundedRectangle(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = unitName.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.appColors.textSecondary,
                        )
                        Text(
                            text = valStr,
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
