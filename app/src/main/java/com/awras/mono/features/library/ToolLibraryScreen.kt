package com.awras.mono.features.library

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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
import com.kyant.capsule.ContinuousCapsule
import com.kyant.capsule.ContinuousRoundedRectangle
import compose.icons.TablerIcons
import compose.icons.tablericons.*

@Composable
fun ToolLibraryScreen(
    onBackClick: () -> Unit,
    onToolClick: (Tool) -> Unit,
) {
    var selectedTab by rememberSaveable { mutableStateOf(LibraryTab.All) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var isSearchExpanded by rememberSaveable { mutableStateOf(false) }
    var selectedCategory by rememberSaveable { mutableStateOf(ToolCategory.ALL) }
    var isPremiumSheetVisible by rememberSaveable { mutableStateOf(false) }
    var isPremiumUnlocked by rememberSaveable { mutableStateOf(false) }

    val gridState = rememberLazyGridState()
    val categoryListState = rememberLazyListState()
    val focusManager = LocalFocusManager.current
    val haptics = LocalTactileFeedback.current

    val tools by ToolManager.tools.collectAsState()

    val filteredTools = remember(searchQuery, selectedCategory, selectedTab, isPremiumUnlocked, tools) {
        tools.distinctBy { it.id }.filter { tool ->
            val matchesTab = when (selectedTab) {
                LibraryTab.All -> !tool.isPremium || isPremiumUnlocked
                LibraryTab.Premium -> tool.isPremium
            }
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
            state = gridState,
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
                    state = categoryListState,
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
                    onClick = {
                        if (tool.isPremium && !isPremiumUnlocked) {
                            haptics.click()
                            isPremiumSheetVisible = true
                        } else {
                            onToolClick(tool)
                        }
                    },
                )
            }
        }

        // 2. Progressive Top Gradient Fade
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

        // 3. Progressive Bottom Gradient Fade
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
                    onTabSelected = { tab ->
                        selectedTab = tab
                        if (tab == LibraryTab.Premium && !isPremiumUnlocked) {
                            isPremiumSheetVisible = true
                        }
                    },
                    onBackClick = onBackClick,
                    onSearchClick = {
                        haptics.click()
                        isSearchExpanded = true
                    },
                )
            }
        }

        // 5. Premium Slide Sheet Overlay
        AnimatedVisibility(
            visible = isPremiumSheetVisible && !isPremiumUnlocked,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            ) + fadeIn(tween(250)),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = tween(200),
            ) + fadeOut(tween(200)),
        ) {
            PremiumSlideSheet(
                onDismiss = {
                    isPremiumSheetVisible = false
                    if (!isPremiumUnlocked) {
                        selectedTab = LibraryTab.All
                    }
                },
                onUnlock = {
                    isPremiumUnlocked = true
                    isPremiumSheetVisible = false
                },
            )
        }
    }
}

@Composable
fun PremiumSlideSheet(
    onDismiss: () -> Unit,
    onUnlock: () -> Unit,
) {
    val haptics = LocalTactileFeedback.current
    val context = LocalContext.current

    // Premium utility icons matching Mono's actual pro tools suite
    val premiumIcons = remember {
        listOf(
            TablerIcons.FileText,       // AI Document Scanner & OCR
            TablerIcons.Stack,          // AI Object Counter
            TablerIcons.Music,          // Polyphonic Chord Detector
            TablerIcons.WaveSine,       // Hertz Waveform Synthesizer
            TablerIcons.Volume,         // Decibel & Noise Level Meter
            TablerIcons.Activity,       // Seismograph Accelerometer
            TablerIcons.ToggleLeft,     // Ferromagnetic Metal Detector
            TablerIcons.Anchor,         // Plumb Bob Gravity Inspector
            TablerIcons.Calculator,     // Financial ROI & Tax Engine
            TablerIcons.Receipt,        // Budget Tracker
            TablerIcons.DeviceGamepad,  // Retro Games (Snake & Tetris)
            TablerIcons.DeviceTv,       // Fullscreen Marquee LED Banner
            TablerIcons.Compass,        // Altimeter & GPS Elevation Tracker
            TablerIcons.Language,       // Offline AI Translator
            TablerIcons.Atom,           // Interactive Periodic Table
            TablerIcons.Crown,          // Mono Pro Lifetime Pass
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.65f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            ),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            color = Color(0xFF121214),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                // Top Portion: Icon Tiles Grid with bottom fade gradient
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                ) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        userScrollEnabled = false,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(premiumIcons) { icon ->
                            Box(
                                modifier = Modifier
                                    .aspectRatio(1f)
                                    .background(
                                        color = Color(0xFF222226),
                                        shape = ContinuousRoundedRectangle(18.dp),
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.9f),
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                    }

                    // Bottom Gradient Fade transition over icon grid
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color(0xFF121214),
                                    ),
                                ),
                            ),
                    )
                }

                // Lower Portion: Text & CTA Buttons
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                ) {
                    Text(
                        text = "Mono Utilities Pro",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        letterSpacing = (-0.5).sp,
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Unlock our complete suite of 140+ pro utilities including AI OCR, Polyphonic Pitch Detection, Metal & Sensor Meters, Financial Engines, and Arcade Games.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.7f),
                        lineHeight = 22.sp,
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Primary CTA Button
                    Button(
                        onClick = {
                            haptics.impact()
                            onUnlock()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = ContinuousCapsule,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color.Black,
                        ),
                    ) {
                        Text(
                            text = "Continue • $4.99",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Divider OR label
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(1.dp)
                                .background(Color.White.copy(alpha = 0.15f))
                        )
                        Text(
                            text = "OR",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.45f),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp),
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(1.dp)
                                .background(Color.White.copy(alpha = 0.15f))
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Support on Buy Me a Coffee Option Button
                    Button(
                        onClick = {
                            haptics.impact()
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://buymeacoffee.com/awradigital"))
                                context.startActivity(intent)
                            } catch (_: Exception) {}
                            onUnlock()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = ContinuousCapsule,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF5F7FFF), // Buy Me a Coffee / Support Accent
                            contentColor = Color.White,
                        ),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = TablerIcons.Heart,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = Color.White,
                            )
                            Text(
                                text = "Support on Buy Me a Coffee",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color.White,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "One-time support • Unlimited lifetime access",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.45f),
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        fontSize = 11.sp,
                    )
                }
            }
        }
    }
}
