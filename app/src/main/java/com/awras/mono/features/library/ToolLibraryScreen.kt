package com.awras.mono.features.library

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.awras.mono.core.ToolManager
import com.awras.mono.core.model.Tool
import com.awras.mono.core.model.ToolCategory
import com.awras.mono.ui.components.AppBarButton
import com.awras.mono.ui.components.LibraryTab
import com.awras.mono.ui.components.LibraryTopBar
import com.awras.mono.ui.components.ToolCard
import com.awras.mono.ui.theme.LocalTactileFeedback
import com.awras.mono.ui.theme.appColors
import compose.icons.TablerIcons
import compose.icons.tablericons.ArrowLeft
import compose.icons.tablericons.Search
import compose.icons.tablericons.X

@Composable
fun ToolLibraryScreen(
    onBackClick: () -> Unit,
    onToolClick: (Tool) -> Unit,
) {
    var selectedTab by remember { mutableStateOf(LibraryTab.Essentials) }
    var searchQuery by remember { mutableStateOf("") }
    var isSearchExpanded by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf(ToolCategory.ALL) }
    val focusManager = LocalFocusManager.current
    val haptics = LocalTactileFeedback.current

    val tools by ToolManager.tools.collectAsState()

    // Most frequently used / priority tools list for "Essentials" tab
    val essentialIds = remember {
        setOf(
            "onscreen-ruler", "spirit-level", "metal-detector", "unit-converter",
            "decibel-meter", "bpm-detector", "chord-detector", "hertz-generator",
            "roi-calculator", "base-converter", "clipboard-manager", "lux-meter",
            "password-generator", "altimeter", "metronome", "budget-tracker"
        )
    }

    val filteredTools = remember(searchQuery, selectedCategory, selectedTab, tools) {
        tools.distinctBy { it.id }.filter { tool ->
            val matchesTab = selectedTab == LibraryTab.All || essentialIds.contains(tool.id)
            val matchesSearch = searchQuery.isBlank() ||
                    tool.name.contains(searchQuery, ignoreCase = true) ||
                    tool.description.contains(searchQuery, ignoreCase = true)
            val matchesCategory = selectedCategory == ToolCategory.ALL || tool.category == selectedCategory
            matchesTab && matchesCategory && matchesSearch
        }
    }

    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // 1. Scrollable content (Header text, Chips, Tool Grid)
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = 76.dp + topInset,
                start = 24.dp,
                end = 24.dp,
                bottom = 48.dp + bottomInset,
            ),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Header count section
            item(span = { GridItemSpan(2) }) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "${filteredTools.size} tools available",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.appColors.textPrimary,
                        letterSpacing = (-0.5).sp,
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            // Category Chips Row (Full width)
            item(span = { GridItemSpan(2) }) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(ToolCategory.entries.toTypedArray()) { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = {
                                haptics.tick()
                                selectedCategory = category
                            },
                            label = {
                                Text(
                                    category.displayName,
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                labelColor = MaterialTheme.appColors.textSecondary,
                            ),
                            border = null,
                            shape = RoundedCornerShape(12.dp),
                        )
                    }
                }
            }

            // Tool items grid
            items(filteredTools, key = { it.id }) { tool ->
                ToolCard(
                    category = tool.tagline,
                    title = tool.name,
                    icon = tool.icon,
                    onClick = { onToolClick(tool) },
                )
            }
        }

        // 2. Progressive Top Gradient Fade aligned with top status bar of device (no offset clipping)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp + topInset)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.background.copy(alpha = 0.7f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )

        // 3. Progressive Bottom Gradient Fade at the bottom of the screen
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp + bottomInset)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            MaterialTheme.colorScheme.background,
                        ),
                    ),
                ),
        )

        // 4. Floating Top Bar controls overlay
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 8.dp),
        ) {
            if (isSearchExpanded) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    AppBarButton(
                        icon = TablerIcons.ArrowLeft,
                        onClick = {
                            haptics.click()
                            isSearchExpanded = false
                            searchQuery = ""
                            focusManager.clearFocus()
                        },
                    )

                    TextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        placeholder = {
                            Text(
                                "Search tools...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.appColors.textSecondary,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = TablerIcons.Search,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = MaterialTheme.appColors.iconSecondary,
                            )
                        },
                        trailingIcon = if (searchQuery.isNotEmpty()) {
                            {
                                IconButton(onClick = {
                                    haptics.click()
                                    searchQuery = ""
                                }) {
                                    Icon(
                                        imageVector = TablerIcons.X,
                                        contentDescription = "Clear",
                                        modifier = Modifier.size(20.dp),
                                        tint = MaterialTheme.appColors.iconSecondary,
                                    )
                                }
                            }
                        } else null,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            disabledContainerColor = MaterialTheme.colorScheme.surface,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedTextColor = MaterialTheme.appColors.textPrimary,
                            unfocusedTextColor = MaterialTheme.appColors.textPrimary,
                        ),
                        shape = RoundedCornerShape(24.dp),
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium,
                    )
                }
            } else {
                LibraryTopBar(
                    selectedTab = selectedTab,
                    onTabSelected = { tab -> selectedTab = tab },
                    onBackClick = onBackClick,
                    onSearchClick = {
                        haptics.click()
                        isSearchExpanded = true
                    },
                )
            }
        }
    }
}
