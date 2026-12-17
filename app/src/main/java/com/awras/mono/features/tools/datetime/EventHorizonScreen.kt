package com.awras.mono.features.tools.datetime

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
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
import compose.icons.tablericons.Clock
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.Locale

data class HorizonTarget(
    val id: String,
    val title: String,
    val category: String,
    val targetEpochMillis: Long,
    val createdEpochMillis: Long,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventHorizonScreen(
    onBackClick: () -> Unit,
) {
    val haptics = LocalTactileFeedback.current
    val orangeAccent = MaterialTheme.colorScheme.primaryContainer

    var targets by remember {
        mutableStateOf(
            listOf(
                HorizonTarget(
                    id = "new-year",
                    title = "New Year Horizon",
                    category = "MILESTONE",
                    targetEpochMillis = LocalDateTime.of(2027, 1, 1, 0, 0)
                        .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(),
                    createdEpochMillis = System.currentTimeMillis() - 86400000L * 30,
                ),
                HorizonTarget(
                    id = "end-of-month",
                    title = "End of Month Review",
                    category = "DEADLINE",
                    targetEpochMillis = LocalDateTime.now().withDayOfMonth(LocalDateTime.now().month.length(LocalDateTime.now().toLocalDate().isLeapYear))
                        .withHour(23).withMinute(59).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(),
                    createdEpochMillis = System.currentTimeMillis() - 86400000L * 5,
                ),
            ),
        )
    }

    var selectedTargetId by remember { mutableStateOf(targets.firstOrNull()?.id ?: "") }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    var showAddDialog by remember { mutableStateOf(false) }
    var newTitleText by remember { mutableStateOf("") }
    var newDaysOffset by remember { mutableStateOf("7") }

    // 60fps Ticker
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(50)
        }
    }

    val activeTarget = remember(targets, selectedTargetId) {
        targets.find { it.id == selectedTargetId } ?: targets.firstOrNull()
    }

    val diffMillis = remember(activeTarget, nowMillis) {
        if (activeTarget == null) 0L else maxOf(0L, activeTarget.targetEpochMillis - nowMillis)
    }

    val daysLeft = diffMillis / 86400000L
    val hoursLeft = (diffMillis % 86400000L) / 3600000L
    val minutesLeft = (diffMillis % 3600000L) / 60000L
    val secondsLeft = (diffMillis % 60000L) / 1000L

    val elapsedFraction = remember(activeTarget, nowMillis) {
        if (activeTarget == null) 0f
        else {
            val total = (activeTarget.targetEpochMillis - activeTarget.createdEpochMillis).toFloat()
            if (total <= 0f) 1f
            else {
                val elapsed = (nowMillis - activeTarget.createdEpochMillis).toFloat()
                (elapsed / total).coerceIn(0f, 1f)
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = {
                Text(
                    "Add Milestone Target",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.appColors.textPrimary,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    TextField(
                        value = newTitleText,
                        onValueChange = { newTitleText = it },
                        placeholder = { Text("Milestone Title (e.g. Flight)") },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        ),
                        shape = RoundedCornerShape(12.dp),
                    )

                    TextField(
                        value = newDaysOffset,
                        onValueChange = { newDaysOffset = it },
                        placeholder = { Text("Days from now (e.g. 14)") },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        ),
                        shape = RoundedCornerShape(12.dp),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val days = newDaysOffset.toLongOrNull() ?: 7L
                        val newTarget = HorizonTarget(
                            id = "custom-${System.currentTimeMillis()}",
                            title = if (newTitleText.isBlank()) "Target Horizon" else newTitleText,
                            category = "PROJECT",
                            targetEpochMillis = System.currentTimeMillis() + days * 86400000L,
                            createdEpochMillis = System.currentTimeMillis(),
                        )
                        targets = targets + newTarget
                        selectedTargetId = newTarget.id
                        showAddDialog = false
                        newTitleText = ""
                        haptics.success()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = orangeAccent),
                ) {
                    Text("ADD", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("CANCEL", color = MaterialTheme.appColors.textSecondary)
                }
            },
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DatumToolTopBar(
                title = "Event Horizon",
                description = "60fps Countdown & Target Milestone Tracker",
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
            // ==================== 1. HERO COUNTDOWN TICKER CARD ====================
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = ContinuousRoundedRectangle(24.dp),
                color = MaterialTheme.colorScheme.surface,
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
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
                            Text(
                                text = activeTarget?.category ?: "TARGET",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }

                        IconButton(
                            onClick = {
                                haptics.click()
                                showAddDialog = true
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add Target",
                                tint = MaterialTheme.appColors.iconPrimary,
                            )
                        }
                    }

                    Text(
                        text = activeTarget?.title ?: "Select Target",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.appColors.textPrimary,
                    )

                    // Live Ticker Display
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        listOf(
                            "$daysLeft" to "DAYS",
                            String.format(Locale.getDefault(), "%02d", hoursLeft) to "HRS",
                            String.format(Locale.getDefault(), "%02d", minutesLeft) to "MIN",
                            String.format(Locale.getDefault(), "%02d", secondsLeft) to "SEC",
                        ).forEach { (numStr, unitStr) ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = numStr,
                                    style = MaterialTheme.typography.displayMedium,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = GeistMono,
                                    color = orangeAccent,
                                    fontSize = 32.sp,
                                )
                                Text(
                                    text = unitStr,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = MaterialTheme.appColors.textSecondary,
                                )
                            }
                        }
                    }

                    // Timeline Progress Indicator
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "MILESTONE PROGRESS",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                color = MaterialTheme.appColors.textSecondary,
                            )
                            Text(
                                text = "${(elapsedFraction * 100).toInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = GeistMono,
                                fontWeight = FontWeight.Bold,
                                color = orangeAccent,
                            )
                        }

                        LinearProgressIndicator(
                            progress = { elapsedFraction },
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

            // ==================== 2. TARGET MILESTONE LIST ====================
            Text(
                text = "MILESTONES & TARGETS",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = MaterialTheme.appColors.textSecondary,
            )

            targets.forEach { target ->
                val isSelected = target.id == selectedTargetId
                Surface(
                    onClick = {
                        haptics.click()
                        selectedTargetId = target.id
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = ContinuousRoundedRectangle(18.dp),
                    color = if (isSelected) orangeAccent.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface,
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
                            Text(
                                text = target.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) orangeAccent else MaterialTheme.appColors.textPrimary,
                            )
                            Text(
                                text = target.category,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.appColors.textSecondary,
                                fontSize = 10.sp,
                            )
                        }

                        IconButton(
                            onClick = {
                                if (targets.size > 1) {
                                    targets = targets.filter { it.id != target.id }
                                    if (selectedTargetId == target.id) {
                                        selectedTargetId = targets.first().id
                                    }
                                    haptics.click()
                                }
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete",
                                tint = MaterialTheme.appColors.iconSecondary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
