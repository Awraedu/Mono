package com.awras.mono.features.tools.games

import com.awras.mono.core.model.Tool
import com.awras.mono.core.model.ToolCategory
import compose.icons.TablerIcons
import compose.icons.tablericons.DeviceGamepad
import compose.icons.tablericons.DeviceTv
import compose.icons.tablericons.GridDots

val gamesTools = listOf(
    Tool(
        id = "schulte-grid",
        name = "Schulte Grid",
        description = "Speed reaction grid sequence trainer",
        icon = TablerIcons.GridDots,
        category = ToolCategory.GAMES,
        route = "schulte-grid",
        tagline = "Games",
        content = { onBackClick -> SchulteGridScreen(onBackClick) }
    ),
    Tool(
        id = "flow-memory",
        name = "Flow Memory",
        description = "Spatial sequence memory recall test",
        icon = TablerIcons.GridDots,
        category = ToolCategory.GAMES,
        route = "flow-memory",
        tagline = "Games",
        content = { onBackClick -> FlowMemoryScreen(onBackClick) }
    ),
    Tool(
        id = "tetris",
        name = "Tetris",
        description = "Classic falling block puzzle game",
        icon = TablerIcons.DeviceGamepad,
        category = ToolCategory.GAMES,
        route = "tetris",
        tagline = "Games",
        isPremium = true,
        content = { onBackClick -> TetrisScreen(onBackClick) }
    ),
    Tool(
        id = "led-sign",
        name = "LED Sign",
        description = "Fullscreen marquee LED dot-matrix banner",
        icon = TablerIcons.DeviceTv,
        category = ToolCategory.GAMES,
        route = "led-sign",
        tagline = "Games",
        isPremium = true,
        content = { onBackClick -> LedSignScreen(onBackClick) }
    ),
    Tool(
        id = "snake",
        name = "Snake",
        description = "Classic arcade snake game",
        icon = TablerIcons.DeviceGamepad,
        category = ToolCategory.GAMES,
        route = "snake",
        tagline = "Games",
        isPremium = true,
        content = { onBackClick -> SnakeScreen(onBackClick) }
    )
)
