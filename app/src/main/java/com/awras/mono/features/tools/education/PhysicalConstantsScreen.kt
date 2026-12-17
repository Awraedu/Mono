package com.awras.mono.features.tools.education

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CornerBasedShape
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.awras.mono.ui.components.DatumToolTopBar
import com.awras.mono.ui.theme.GeistMono
import com.awras.mono.ui.theme.LocalTactileFeedback
import com.awras.mono.ui.theme.appColors
import com.kyant.capsule.ContinuousCapsule
import com.kyant.capsule.ContinuousRoundedRectangle
import compose.icons.TablerIcons
import compose.icons.tablericons.Variable
import compose.icons.tablericons.X

data class PhysicalConstant(
    val name: String,
    val symbol: String,
    val value: String,
    val unit: String,
    val category: String,
)

val physicalConstantsList = listOf(
    PhysicalConstant("Speed of Light in Vacuum", "c", "299 792 458", "m / s", "RELATIVITY & ASTROPHYSICS"),
    PhysicalConstant("Planck Constant", "h", "6.626 070 15 × 10⁻³⁴", "J · s", "QUANTUM MECHANICS"),
    PhysicalConstant("Reduced Planck Constant", "ℏ", "1.054 571 817 × 10⁻³⁴", "J · s", "QUANTUM MECHANICS"),
    PhysicalConstant("Gravitational Constant", "G", "6.674 30 × 10⁻¹¹", "m³ / (kg · s²)", "RELATIVITY & ASTROPHYSICS"),
    PhysicalConstant("Elementary Charge", "e", "1.602 176 634 × 10⁻¹⁹", "C", "ELECTROMAGNETISM"),
    PhysicalConstant("Avogadro Constant", "N_A", "6.022 140 76 × 10²³", "mol⁻¹", "CHEMISTRY"),
    PhysicalConstant("Boltzmann Constant", "k_B", "1.380 649 × 10⁻²³", "J / K", "THERMODYNAMICS"),
    PhysicalConstant("Ideal Gas Constant", "R", "8.314 462 618", "J / (mol · K)", "THERMODYNAMICS"),
    PhysicalConstant("Vacuum Permittivity", "ε₀", "8.854 187 8128 × 10⁻¹²", "F / m", "ELECTROMAGNETISM"),
    PhysicalConstant("Vacuum Permeability", "μ₀", "1.256 637 062 12 × 10⁻⁶", "N / A²", "ELECTROMAGNETISM"),
    PhysicalConstant("Electron Rest Mass", "m_e", "9.109 383 7015 × 10⁻³¹", "kg", "QUANTUM MECHANICS"),
    PhysicalConstant("Proton Rest Mass", "m_p", "1.672 621 923 69 × 10⁻²⁷", "kg", "QUANTUM MECHANICS"),
    PhysicalConstant("Neutron Rest Mass", "m_n", "1.674 927 498 04 × 10⁻²⁷", "kg", "QUANTUM MECHANICS"),
    PhysicalConstant("Rydberg Constant", "R_∞", "10 973 731.568 160", "m⁻¹", "QUANTUM MECHANICS"),
    PhysicalConstant("Fine-Structure Constant", "α", "7.297 352 5693 × 10⁻³", "dimensionless", "QUANTUM MECHANICS"),
    PhysicalConstant("Stefan-Boltzmann Constant", "σ", "5.670 374 419 × 10⁻⁸", "W / (m² · K⁴)", "THERMODYNAMICS"),
)

fun getExpressiveSegmentedShape(index: Int, count: Int, cornerRadius: Dp = 24.dp, innerRadius: Dp = 4.dp): CornerBasedShape {
    if (count <= 1) return RoundedCornerShape(cornerRadius)
    return when (index) {
        0 -> RoundedCornerShape(topStart = cornerRadius, topEnd = cornerRadius, bottomStart = innerRadius, bottomEnd = innerRadius)
        count - 1 -> RoundedCornerShape(topStart = innerRadius, topEnd = innerRadius, bottomStart = cornerRadius, bottomEnd = cornerRadius)
        else -> RoundedCornerShape(innerRadius)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhysicalConstantsScreen(
    onBackClick: () -> Unit,
) {
    val context = LocalContext.current
    val haptics = LocalTactileFeedback.current
    val orangeAccent = MaterialTheme.colorScheme.primaryContainer

    var searchQuery by remember { mutableStateOf("") }

    val filteredConstants = remember(searchQuery) {
        physicalConstantsList.filter { item ->
            searchQuery.isBlank() ||
                    item.name.contains(searchQuery, ignoreCase = true) ||
                    item.symbol.contains(searchQuery, ignoreCase = true) ||
                    item.category.contains(searchQuery, ignoreCase = true)
        }
    }

    val groupedConstants = remember(filteredConstants) {
        filteredConstants.groupBy { it.category }
    }

    fun copyConstant(item: PhysicalConstant) {
        val text = "${item.name} (${item.symbol}) = ${item.value} ${item.unit}"
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(item.name, text)
        clipboard.setPrimaryClip(clip)
        haptics.success()
        Toast.makeText(context, "Copied ${item.name}", Toast.LENGTH_SHORT).show()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DatumToolTopBar(
                title = "Constants",
                description = "NIST / CODATA Fundamental Physical Constants",
                icon = TablerIcons.Variable,
                onBackClick = onBackClick,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Search Bar Header
            item {
                TextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    placeholder = {
                        Text(
                            "Search Constant, Symbol (c, h, e, G)...",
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

            // Material 3 Expressive Segmented Groups
            groupedConstants.forEach { (categoryName, constantsGroup) ->
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = categoryName.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.2.sp,
                            color = MaterialTheme.appColors.textSecondary,
                            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp, top = 4.dp),
                        )

                        constantsGroup.forEachIndexed { index, item ->
                            val segmentedShape = getExpressiveSegmentedShape(index, constantsGroup.size)
                            Surface(
                                onClick = { copyConstant(item) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = segmentedShape,
                                color = MaterialTheme.colorScheme.surface,
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    // Top Row: Symbol Badge + Name + Copy Action
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            Surface(
                                                shape = ContinuousCapsule,
                                                color = orangeAccent,
                                            ) {
                                                Text(
                                                    text = item.symbol,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    fontFamily = GeistMono,
                                                    color = Color.White,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                )
                                            }

                                            Text(
                                                text = item.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.appColors.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }

                                        IconButton(
                                            onClick = { copyConstant(item) },
                                            modifier = Modifier.size(28.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ContentCopy,
                                                contentDescription = "Copy Constant",
                                                tint = MaterialTheme.appColors.iconSecondary,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    }

                                    // Dedicated Value & Unit Container
                                    Surface(
                                        shape = ContinuousRoundedRectangle(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = item.value,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = GeistMono,
                                                color = orangeAccent,
                                                fontSize = 15.sp,
                                                modifier = Modifier.weight(1f, fill = false),
                                            )

                                            Spacer(modifier = Modifier.width(8.dp))

                                            Text(
                                                text = item.unit,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Medium,
                                                fontFamily = GeistMono,
                                                color = MaterialTheme.appColors.textSecondary,
                                                fontSize = 12.sp,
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
    }
}
