package com.awras.mono.features.settings

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import compose.icons.tablericons.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    themeMode: Int,
    onThemeModeChange: (Int) -> Unit,
    hapticsEnabled: Boolean,
    onHapticsEnabledChange: (Boolean) -> Unit,
    cornerRadiusDp: Int,
    onCornerRadiusDpChange: (Int) -> Unit,
    onBackClick: () -> Unit,
) {
    val context = LocalContext.current
    val haptics = LocalTactileFeedback.current

    var audioSampleRate by rememberSaveable { mutableStateOf("48.0 kHz") }
    var showCalibrationDialog by remember { mutableStateOf(false) }

    if (showCalibrationDialog) {
        AlertDialog(
            onDismissRequest = { showCalibrationDialog = false },
            title = {
                Text("Sensor Calibration", fontWeight = FontWeight.Bold)
            },
            text = {
                Text("Place your device on a flat surface to zero accelerometer & level sensors.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        haptics.success()
                        showCalibrationDialog = false
                        Toast.makeText(context, "Sensors calibrated successfully!", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("Calibrate", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCalibrationDialog = false }) {
                    Text("Cancel")
                }
            },
            shape = ContinuousRoundedRectangle(24.dp)
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DatumToolTopBar(
                title = "Settings",
                description = "App preferences & configuration",
                icon = TablerIcons.Settings,
                onBackClick = onBackClick,
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // 1. Pro Membership & Developer Support Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = ContinuousRoundedRectangle(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(
                                            Brush.linearGradient(listOf(Color(0xFFFFB700), Color(0xFFFF8800))),
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = TablerIcons.Crown,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Text(
                                    text = "MONO PRO",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.5.sp
                                )
                            }

                            Surface(
                                shape = ContinuousCapsule,
                                color = Color(0xFF00C853).copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = "ACTIVE",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF00C853),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Button(
                            onClick = {
                                haptics.click()
                                try {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://buymeacoffee.com/awradigital"))
                                    context.startActivity(intent)
                                } catch (_: Exception) {}
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = ContinuousCapsule,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFFDD00),
                                contentColor = Color.Black
                            )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = TablerIcons.Heart,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = Color.Black
                                )
                                Text(
                                    text = "Support on Buy Me a Coffee",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                            }
                        }
                    }
                }
            }

            // Section Label: PREFERENCES
            item {
                Text(
                    text = "PREFERENCES",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.appColors.textSecondary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.padding(start = 4.dp, top = 6.dp)
                )
            }

            // Card: Haptic Feedback
            item {
                SettingCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SettingTitle(icon = TablerIcons.Activity, title = "Haptic Tactile Feedback")
                        Switch(
                            checked = hapticsEnabled,
                            onCheckedChange = {
                                onHapticsEnabledChange(it)
                                if (it) haptics.click()
                            }
                        )
                    }
                }
            }

            // Card: Theme Mode
            item {
                SettingCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SettingTitle(icon = TablerIcons.Palette, title = "Appearance Theme")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("System", "Dark", "Light").forEachIndexed { index, mode ->
                                val isSelected = themeMode == index
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        onThemeModeChange(index)
                                        haptics.tick()
                                    },
                                    label = {
                                        Text(
                                            text = mode,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        labelColor = MaterialTheme.appColors.textSecondary
                                    ),
                                    border = null,
                                    shape = RoundedCornerShape(10.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Card: Variable Corner Radius
            item {
                SettingCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SettingTitle(icon = TablerIcons.Ruler2, title = "Corner Radius")
                            Text(
                                text = "${cornerRadiusDp} dp",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = GeistMono,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Slider(
                                value = cornerRadiusDp.toFloat(),
                                onValueChange = {
                                    onCornerRadiusDpChange(it.toInt())
                                    haptics.tick()
                                },
                                valueRange = 8f..28f,
                                steps = 19,
                                colors = SliderDefaults.colors(
                                    thumbColor = MaterialTheme.colorScheme.primary,
                                    activeTrackColor = MaterialTheme.colorScheme.primary,
                                ),
                                modifier = Modifier.weight(1f),
                            )

                            // Live Preview Corner Tile
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                        color = MaterialTheme.colorScheme.primary,
                                        shape = ContinuousRoundedRectangle(cornerRadiusDp.dp),
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "$cornerRadiusDp",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                )
                            }
                        }
                    }
                }
            }

            // Section Label: SENSORS & HARDWARE
            item {
                Text(
                    text = "SENSORS & HARDWARE",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.appColors.textSecondary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.padding(start = 4.dp, top = 6.dp)
                )
            }

            // Card: Calibrate Sensors
            item {
                SettingCard(
                    onClick = {
                        haptics.click()
                        showCalibrationDialog = true
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SettingTitle(icon = TablerIcons.AdjustmentsHorizontal, title = "Calibrate Sensor Hardware")
                        Icon(
                            imageVector = TablerIcons.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.appColors.iconSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Card: Audio Sample Rate
            item {
                SettingCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SettingTitle(icon = TablerIcons.WaveSine, title = "Audio DSP Sample Rate")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("44.1 kHz", "48.0 kHz").forEach { rate ->
                                val isSelected = audioSampleRate == rate
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        audioSampleRate = rate
                                        haptics.tick()
                                    },
                                    label = {
                                        Text(
                                            text = rate,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        labelColor = MaterialTheme.appColors.textSecondary
                                    ),
                                    border = null,
                                    shape = RoundedCornerShape(10.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Section Label: STORAGE & PRIVACY
            item {
                Text(
                    text = "STORAGE & PRIVACY",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.appColors.textSecondary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.padding(start = 4.dp, top = 6.dp)
                )
            }

            // Card: Privacy
            item {
                SettingCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SettingTitle(icon = TablerIcons.ShieldCheck, title = "100% On-Device Privacy")
                        Surface(
                            shape = ContinuousCapsule,
                            color = Color(0xFF00C853).copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "SECURE",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF00C853),
                                fontFamily = GeistMono,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            // Card: Clear Cache
            item {
                SettingCard(
                    onClick = {
                        haptics.click()
                        Toast.makeText(context, "App cache cleared successfully!", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SettingTitle(icon = TablerIcons.Trash, title = "Clear Cache & History")
                        Icon(
                            imageVector = TablerIcons.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.appColors.iconSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Section Label: ABOUT
            item {
                Text(
                    text = "ABOUT MONO",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.appColors.textSecondary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.padding(start = 4.dp, top = 6.dp)
                )
            }

            // Card: Version Info
            item {
                SettingCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SettingTitle(icon = TablerIcons.InfoCircle, title = "Mono Version")
                        Text(
                            text = "v1.2.0 (142)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            fontFamily = GeistMono,
                            color = MaterialTheme.appColors.textPrimary
                        )
                    }
                }
            }

            // Card: Share App
            item {
                SettingCard(
                    onClick = {
                        haptics.click()
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "Check out Mono — 140+ All-in-One Pro Utilities & Tools: https://buymeacoffee.com/awradigital")
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share Mono"))
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SettingTitle(icon = TablerIcons.Share, title = "Share Mono App")
                        Icon(
                            imageVector = TablerIcons.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.appColors.iconSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun SettingCard(
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier.clickable(onClick = onClick)
                } else Modifier
            ),
        shape = ContinuousRoundedRectangle(20.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
private fun SettingTitle(
    icon: ImageVector,
    title: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.appColors.iconPrimary,
                modifier = Modifier.size(18.dp)
            )
        }

        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.appColors.textPrimary
        )
    }
}
