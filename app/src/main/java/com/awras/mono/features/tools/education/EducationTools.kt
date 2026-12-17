package com.awras.mono.features.tools.education

import com.awras.mono.core.model.Tool
import com.awras.mono.core.model.ToolCategory
import compose.icons.TablerIcons
import compose.icons.tablericons.Atom2
import compose.icons.tablericons.Math
import compose.icons.tablericons.Ruler
import compose.icons.tablericons.Variable

val educationTools = listOf(
    Tool(
        id = "periodic-table",
        name = "Periodic Table",
        description = "Interactive 118-Element Periodic Table with Atomic Specs & Slide Detail Sheets",
        tagline = "ELEMENTS MATRIX",
        icon = TablerIcons.Atom2,
        category = ToolCategory.EDUCATION,
        route = "periodic_table",
        isPremium = true,
        content = { onBackClick -> PeriodicTableScreen(onBackClick = onBackClick) },
    ),
    Tool(
        id = "formula-studio",
        name = "Formulas",
        description = "Physics, Chemistry & Mathematics Equation Library with Dynamic Solvers",
        tagline = "SCIENTIFIC FORMULAS",
        icon = TablerIcons.Math,
        category = ToolCategory.EDUCATION,
        route = "formula_studio",
        isPremium = true,
        content = { onBackClick -> FormulaStudioScreen(onBackClick = onBackClick) },
    ),
    Tool(
        id = "metric-scale",
        name = "SI Prefixes",
        description = "Interactive Orders of Magnitude & SI Prefix Matrix (10³⁰ to 10⁻³⁰)",
        tagline = "SI METRIC SCALE",
        icon = TablerIcons.Ruler,
        category = ToolCategory.EDUCATION,
        route = "metric_scale",
        content = { onBackClick -> MetricScaleScreen(onBackClick = onBackClick) },
    ),
    Tool(
        id = "physical-constants",
        name = "Constants",
        description = "NIST / CODATA Fundamental Physical Constants Library with Uncertainty & Units",
        tagline = "PHYSICAL CONSTANTS",
        icon = TablerIcons.Variable,
        category = ToolCategory.EDUCATION,
        route = "physical_constants",
        content = { onBackClick -> PhysicalConstantsScreen(onBackClick = onBackClick) },
    ),
)
