package com.awras.mono.features.tools.datetime

import com.awras.mono.core.model.Tool
import com.awras.mono.core.model.ToolCategory
import compose.icons.TablerIcons
import compose.icons.tablericons.Calendar
import compose.icons.tablericons.Clock
import compose.icons.tablericons.World

val dateTimeTools = listOf(
    Tool(
        id = "epoch-converter",
        name = "Epoch Engine",
        description = "Live Unix Epoch (Seconds/Millis/Nanos) Converter, ISO-8601 & Hex/Bin Timestamp Inspector",
        tagline = "UNIX TIMESTAMP",
        icon = TablerIcons.Clock,
        category = ToolCategory.DATE_TIME,
        route = "epoch_converter",
        content = { onBackClick -> EpochTimestampScreen(onBackClick = onBackClick) },
    ),
    Tool(
        id = "date-duration",
        name = "Date Span",
        description = "Exact Span & Distance Between Two Dates in Years, Months, Weeks, Days, Hours & Workdays",
        tagline = "DURATION CALCULATOR",
        icon = TablerIcons.Calendar,
        category = ToolCategory.DATE_TIME,
        route = "date_duration",
        content = { onBackClick -> DateDurationScreen(onBackClick = onBackClick) },
    ),
    Tool(
        id = "world-time-matrix",
        name = "World Matrix",
        description = "Multi-City Synchronized Timezone Slider & Meeting Window Matrix across UTC Offsets",
        tagline = "TIMEZONE ENGINE",
        icon = TablerIcons.World,
        category = ToolCategory.DATE_TIME,
        route = "world_time_matrix",
        content = { onBackClick -> WorldTimeMatrixScreen(onBackClick = onBackClick) },
    ),
    Tool(
        id = "event-horizon",
        name = "Event Horizon",
        description = "Precision Real-time Countdown, Target Horizon & Milestone Progress Tracker",
        tagline = "COUNTDOWN ENGINE",
        icon = TablerIcons.Clock,
        category = ToolCategory.DATE_TIME,
        route = "event_horizon",
        content = { onBackClick -> EventHorizonScreen(onBackClick = onBackClick) },
    ),
)
