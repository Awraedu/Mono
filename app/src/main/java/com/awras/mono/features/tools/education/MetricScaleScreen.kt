package com.awras.mono.features.tools.education

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.awras.mono.ui.components.DatumToolTopBar
import com.awras.mono.ui.theme.GeistMono
import com.awras.mono.ui.theme.LocalTactileFeedback
import com.awras.mono.ui.theme.appColors
import com.kyant.capsule.ContinuousCapsule
import compose.icons.TablerIcons
import compose.icons.tablericons.Ruler

data class SiPrefix(
    val prefix: String,
    val symbol: String,
    val exponent: Int,
    val decimalFactor: String,
    val example: String,
)

val siPrefixesList = listOf(
    SiPrefix("Quetta", "Q", 30, "10³⁰", "Mass of the Earth (~6 Qg)"),
    SiPrefix("Ronna", "R", 27, "10²⁷", "Mass of Jupiter (~1.9 Rg)"),
    SiPrefix("Yotta", "Y", 24, "10²⁴", "Total water on Earth (~1.4 YL)"),
    SiPrefix("Zetta", "Z", 21, "10²¹", "Total digital data on Earth (~100 ZB)"),
    SiPrefix("Exa", "E", 18, "10¹⁸", "1 Light Year (~9.46 EB meters)"),
    SiPrefix("Peta", "P", 15, "10¹⁵", "Distance light travels in 1 day (~26 PB)"),
    SiPrefix("Tera", "T", 12, "10¹²", "Distance from Sun to Jupiter (~0.78 TB)"),
    SiPrefix("Giga", "G", 9, "10⁹", "1 Gigabyte / 1 Billion Bytes"),
    SiPrefix("Mega", "M", 6, "10⁶", "1 Megawatt / Radio Frequencies"),
    SiPrefix("Kilo", "k", 3, "10³", "1 Kilometer / 1000 Meters"),
    SiPrefix("Hecto", "h", 2, "10²", "1 Hectopascal (100 Pa)"),
    SiPrefix("Deka", "da", 1, "10¹", "1 Dekameter (10 Meters)"),
    SiPrefix("Base Unit", "1", 0, "10⁰", "Base SI Unit (Meter, Gram, Second)"),
    SiPrefix("Deci", "d", -1, "10⁻¹", "1 Decimeter (0.1 Meter)"),
    SiPrefix("Centi", "c", -2, "10⁻²", "1 Centimeter (0.01 Meter)"),
    SiPrefix("Milli", "m", -3, "10⁻³", "1 Millimeter / 1 Millisecond"),
    SiPrefix("Micro", "μ", -6, "10⁻⁶", "Size of a Red Blood Cell (~7 μm)"),
    SiPrefix("Nano", "n", -9, "10⁻⁹", "Transistor Gate Width (~3 nm)"),
    SiPrefix("Pico", "p", -12, "10⁻¹²", "Radius of an Atom (~30 pm)"),
    SiPrefix("Femto", "f", -15, "10⁻¹⁵", "Diameter of a Proton (~1.7 fm)"),
    SiPrefix("Atto", "a", -18, "10⁻¹⁸", "Attosecond laser pulse timescale"),
    SiPrefix("Zepto", "z", -21, "10⁻²¹", "Electric charge of single electron (~160 zC)"),
    SiPrefix("Yocto", "y", -24, "10⁻²⁴", "Mass of a Neutrino (~1 ygram)"),
    SiPrefix("Ronto", "r", -27, "10⁻²⁷", "Mass of an Electron (~0.91 rg)"),
    SiPrefix("Quecto", "q", -30, "10⁻³⁰", "Mass of 1 photon of visible light"),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MetricScaleScreen(
    onBackClick: () -> Unit,
) {
    val context = LocalContext.current
    val haptics = LocalTactileFeedback.current
    val orangeAccent = MaterialTheme.colorScheme.primaryContainer

    val macroPrefixes = remember { siPrefixesList.filter { it.exponent > 0 } }
    val basePrefixes = remember { siPrefixesList.filter { it.exponent == 0 } }
    val microPrefixes = remember { siPrefixesList.filter { it.exponent < 0 } }

    val groupedPrefixes = listOf(
        "MACRO PREFIXES (10¹ TO 10³⁰)" to macroPrefixes,
        "BASE UNIT (10⁰)" to basePrefixes,
        "MICRO PREFIXES (10⁻¹ TO 10⁻³⁰)" to microPrefixes,
    )

    fun copyPrefix(item: SiPrefix) {
        val text = "${item.prefix} (${item.symbol}) = ${item.decimalFactor} (10^${item.exponent})\nExample: ${item.example}"
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(item.prefix, text)
        clipboard.setPrimaryClip(clip)
        haptics.success()
        Toast.makeText(context, "Copied ${item.prefix}", Toast.LENGTH_SHORT).show()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DatumToolTopBar(
                title = "SI Prefixes",
                description = "Orders of Magnitude Matrix (10³⁰ to 10⁻³⁰)",
                icon = TablerIcons.Ruler,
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
            groupedPrefixes.forEach { (sectionTitle, groupList) ->
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = sectionTitle,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.2.sp,
                            color = MaterialTheme.appColors.textSecondary,
                            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp, top = 4.dp),
                        )

                        groupList.forEachIndexed { index, item ->
                            val isBase = item.exponent == 0
                            val segmentedShape = getExpressiveSegmentedShape(index, groupList.size)

                            Surface(
                                onClick = { copyPrefix(item) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = segmentedShape,
                                color = if (isBase) orangeAccent.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface,
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    // Symbol Pill + Name + Example
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        Surface(
                                            modifier = Modifier.widthIn(min = 36.dp),
                                            shape = ContinuousCapsule,
                                            color = if (isBase) orangeAccent else MaterialTheme.colorScheme.surfaceVariant,
                                        ) {
                                            Box(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text(
                                                    text = item.symbol,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    fontFamily = GeistMono,
                                                    color = if (isBase) Color.White else MaterialTheme.appColors.textPrimary,
                                                )
                                            }
                                        }

                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp),
                                        ) {
                                            Text(
                                                text = item.prefix,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isBase) orangeAccent else MaterialTheme.appColors.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )

                                            Text(
                                                text = item.example,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.appColors.textSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    // Decimal Factor + Copy Action
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = item.decimalFactor,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = GeistMono,
                                            color = orangeAccent,
                                            fontSize = 15.sp,
                                        )

                                        IconButton(
                                            onClick = { copyPrefix(item) },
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
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
