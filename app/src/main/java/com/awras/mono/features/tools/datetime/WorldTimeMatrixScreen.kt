package com.awras.mono.features.tools.datetime

import androidx.compose.foundation.background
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
import compose.icons.tablericons.World
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

data class CityZone(
    val city: String,
    val country: String,
    val zoneIdStr: String,
    val flagEmoji: String,
)

val defaultCityZones = listOf(
    CityZone("London", "United Kingdom", "Europe/London", "🇬🇧"),
    CityZone("New York", "United States", "America/New_York", "🇺🇸"),
    CityZone("San Francisco", "United States", "America/Los_Angeles", "🇺🇸"),
    CityZone("Berlin", "Germany", "Europe/Berlin", "🇩🇪"),
    CityZone("Tokyo", "Japan", "Asia/Tokyo", "🇯🇵"),
    CityZone("Sydney", "Australia", "Australia/Sydney", "🇦🇺"),
    CityZone("Dubai", "United Arab Emirates", "Asia/Dubai", "🇦🇪"),
    CityZone("UTC", "Coordinated Universal", "UTC", "🌐"),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorldTimeMatrixScreen(
    onBackClick: () -> Unit,
) {
    val haptics = LocalTactileFeedback.current
    val orangeAccent = MaterialTheme.colorScheme.primaryContainer

    var scrubHourOffset by remember { mutableFloatStateOf(0f) } // Offset in hours relative to current time
    var baseInstantMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    val scrubbedInstantMillis = remember(baseInstantMillis, scrubHourOffset) {
        baseInstantMillis + (scrubHourOffset * 3600000L).toLong()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DatumToolTopBar(
                title = "World Matrix",
                description = "Synchronized Multi-City Timezone Engine",
                icon = TablerIcons.World,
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
            // ==================== 1. TIME SCRUBBER HERO CONTROLLER ====================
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
                        Text(
                            text = "SYNCHRONIZED TIME SCRUBBER",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = MaterialTheme.appColors.textSecondary,
                        )

                        TextButton(
                            onClick = {
                                haptics.click()
                                scrubHourOffset = 0f
                                baseInstantMillis = System.currentTimeMillis()
                            },
                        ) {
                            Text(
                                text = "NOW",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = orangeAccent,
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val offsetHoursInt = scrubHourOffset.toInt()
                        val offsetStr = if (offsetHoursInt > 0) "+$offsetHoursInt hrs" else if (offsetHoursInt < 0) "$offsetHoursInt hrs" else "CURRENT"
                        Text(
                            text = offsetStr,
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Bold,
                            fontFamily = GeistMono,
                            color = orangeAccent,
                            fontSize = 32.sp,
                        )
                    }

                    Slider(
                        value = scrubHourOffset,
                        onValueChange = {
                            scrubHourOffset = it
                            haptics.tick()
                        },
                        valueRange = -12f..12f,
                        steps = 23,
                        colors = SliderDefaults.colors(
                            thumbColor = orangeAccent,
                            activeTrackColor = orangeAccent,
                            inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                        ),
                    )
                }
            }

            // ==================== 2. CITY TIMEZONE MATRIX CARDS ====================
            Text(
                text = "WORLD TIMEZONES",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = MaterialTheme.appColors.textSecondary,
            )

            defaultCityZones.forEach { cityZone ->
                val zdt = remember(scrubbedInstantMillis, cityZone.zoneIdStr) {
                    try {
                        ZonedDateTime.ofInstant(
                            Instant.ofEpochMilli(scrubbedInstantMillis),
                            ZoneId.of(cityZone.zoneIdStr),
                        )
                    } catch (_: Exception) {
                        ZonedDateTime.now()
                    }
                }

                val hour = zdt.hour
                val isDaytime = hour in 6..19
                val isWorkHours = hour in 9..17

                val timeFormatted = remember(zdt) { zdt.format(DateTimeFormatter.ofPattern("HH:mm")) }
                val dateFormatted = remember(zdt) { zdt.format(DateTimeFormatter.ofPattern("EEE, MMM d")) }
                val offsetFormatted = remember(zdt) { zdt.format(DateTimeFormatter.ofPattern("O")) }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = ContinuousRoundedRectangle(18.dp),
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
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(cityZone.flagEmoji, fontSize = 16.sp)
                                Text(
                                    text = cityZone.city,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.appColors.textPrimary,
                                )
                                Text(
                                    text = "($offsetFormatted)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.appColors.textSecondary,
                                    fontSize = 11.sp,
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = dateFormatted,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.appColors.textSecondary,
                                    fontSize = 11.sp,
                                )

                                Surface(
                                    shape = ContinuousCapsule,
                                    color = if (isWorkHours) orangeAccent else MaterialTheme.colorScheme.surfaceVariant,
                                ) {
                                    Text(
                                        text = if (isWorkHours) "BUSINESS HOURS" else if (isDaytime) "DAYTIME" else "NIGHT",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp,
                                        color = if (isWorkHours) Color.White else MaterialTheme.appColors.textSecondary,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }

                        Text(
                            text = timeFormatted,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            fontFamily = GeistMono,
                            fontSize = 24.sp,
                            color = if (isWorkHours) orangeAccent else MaterialTheme.appColors.textPrimary,
                        )
                    }
                }
            }
        }
    }
}
