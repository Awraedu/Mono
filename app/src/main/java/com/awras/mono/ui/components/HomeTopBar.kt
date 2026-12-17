package com.awras.mono.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.awras.mono.ui.theme.LocalTactileFeedback
import com.awras.mono.ui.theme.appColors
import compose.icons.TablerIcons
import compose.icons.tablericons.ArrowLeft
import compose.icons.tablericons.Search

enum class LibraryTab(val title: String) {
    Essentials("Essentials"),
    All("All")
}

@Composable
fun LibraryTopBar(
    selectedTab: LibraryTab,
    onTabSelected: (LibraryTab) -> Unit,
    onBackClick: () -> Unit,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Left Back Button
        AppBarButton(
            icon = TablerIcons.ArrowLeft,
            onClick = onBackClick,
        )

        // Center Segmented Switcher (Essentials / All)
        SegmentedSlidingSwitcher(
            selectedTab = selectedTab,
            onTabSelected = onTabSelected,
            modifier = Modifier
                .width(204.dp)
                .height(44.dp),
        )

        // Right Search Button
        AppBarButton(
            icon = TablerIcons.Search,
            onClick = onSearchClick,
        )
    }
}

@Composable
fun SegmentedSlidingSwitcher(
    selectedTab: LibraryTab,
    onTabSelected: (LibraryTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalTactileFeedback.current
    val tabs = LibraryTab.entries.toTypedArray()

    BoxWithConstraints(
        modifier = modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
            .padding(4.dp),
    ) {
        val tabWidth = maxWidth / tabs.size

        // Animated Offset X for active sliding pill
        val animatedIndicatorOffset by animateDpAsState(
            targetValue = if (selectedTab == LibraryTab.Essentials) 0.dp else tabWidth,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
            label = "SegmentedControlPillOffset",
        )

        // Active Sliding Indicator Pill (White in Dark Theme, Dark in Light Theme)
        Box(
            modifier = Modifier
                .offset(x = animatedIndicatorOffset)
                .width(tabWidth)
                .fillMaxHeight()
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
        )

        // Tab Items overlay
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEach { tab ->
                val isSelected = selectedTab == tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {
                                haptics.tick()
                                onTabSelected(tab)
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = tab.title.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        letterSpacing = 1.sp,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.appColors.textSecondary,
                    )
                }
            }
        }
    }
}
