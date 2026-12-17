package com.awras.mono.features.tools.education

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import compose.icons.tablericons.Math
import compose.icons.tablericons.X

data class ScientificFormula(
    val id: String,
    val title: String,
    val field: String, // Physics, Chemistry, Math, Engineering
    val expression: String,
    val description: String,
    val variables: List<String>,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormulaStudioScreen(
    onBackClick: () -> Unit,
) {
    val context = LocalContext.current
    val haptics = LocalTactileFeedback.current
    val orangeAccent = MaterialTheme.colorScheme.primaryContainer

    var searchQuery by remember { mutableStateOf("") }
    var selectedField by remember { mutableStateOf<String?>(null) }

    val filteredFormulas = remember(searchQuery, selectedField) {
        comprehensiveFormulasList.filter { formula ->
            val matchesField = selectedField == null || formula.field.equals(selectedField, ignoreCase = true)
            val matchesSearch = searchQuery.isBlank() ||
                    formula.title.contains(searchQuery, ignoreCase = true) ||
                    formula.expression.contains(searchQuery, ignoreCase = true) ||
                    formula.description.contains(searchQuery, ignoreCase = true) ||
                    formula.variables.any { it.contains(searchQuery, ignoreCase = true) }
            matchesField && matchesSearch
        }
    }

    fun copyFormula(formula: ScientificFormula) {
        val text = "${formula.title}: ${formula.expression}\n${formula.description}"
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(formula.title, text)
        clipboard.setPrimaryClip(clip)
        haptics.success()
        Toast.makeText(context, "Copied ${formula.title}", Toast.LENGTH_SHORT).show()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DatumToolTopBar(
                title = "Formula Studio",
                description = "${comprehensiveFormulasList.size}+ Physics, Chemistry, Math & Engineering Formulas",
                icon = TablerIcons.Math,
                onBackClick = onBackClick,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Search Input Header
            item {
                TextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    placeholder = {
                        Text(
                            "Search 270+ equations (e.g. E=mc², Ohm, Maxwell)...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.appColors.textTertiary,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = MaterialTheme.appColors.iconSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    trailingIcon = if (searchQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = TablerIcons.X,
                                    contentDescription = "Clear",
                                    tint = MaterialTheme.appColors.iconSecondary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    } else null,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                    ),
                    shape = RoundedCornerShape(20.dp),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = GeistMono),
                )
            }

            // Field Filter Chips Header
            item {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    item {
                        FilterChip(
                            selected = selectedField == null,
                            onClick = {
                                haptics.tick()
                                selectedField = null
                            },
                            label = { Text("ALL (${filteredFormulas.size})", style = MaterialTheme.typography.labelSmall) },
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

                    listOf("Physics", "Chemistry", "Math", "Engineering").forEach { fieldName ->
                        item {
                            val count = comprehensiveFormulasList.count { it.field.equals(fieldName, ignoreCase = true) }
                            FilterChip(
                                selected = selectedField == fieldName,
                                onClick = {
                                    haptics.tick()
                                    selectedField = if (selectedField == fieldName) null else fieldName
                                },
                                label = { Text("${fieldName.uppercase()} ($count)", style = MaterialTheme.typography.labelSmall) },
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
                }
            }

            // Formula Cards
            items(
                items = filteredFormulas,
                key = { it.id },
            ) { formula ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = ContinuousRoundedRectangle(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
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
                                    text = formula.field.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }

                            IconButton(
                                onClick = { copyFormula(formula) },
                                modifier = Modifier.size(28.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Copy",
                                    tint = MaterialTheme.appColors.iconSecondary,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }

                        Text(
                            text = formula.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.appColors.textPrimary,
                        )

                        // Main Expression Block
                        Surface(
                            shape = ContinuousRoundedRectangle(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Box(
                                modifier = Modifier.padding(14.dp),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                Text(
                                    text = formula.expression,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = GeistMono,
                                    color = orangeAccent,
                                    fontSize = 18.sp,
                                )
                            }
                        }

                        Text(
                            text = formula.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.appColors.textSecondary,
                            fontSize = 12.sp,
                        )

                        // Variables List
                        OptIn(ExperimentalLayoutApi::class)
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            formula.variables.forEach { varStr ->
                                Surface(
                                    shape = ContinuousCapsule,
                                    color = MaterialTheme.colorScheme.background,
                                ) {
                                    Text(
                                        text = varStr,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 9.sp,
                                        color = MaterialTheme.appColors.textSecondary,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
