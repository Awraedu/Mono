package com.awras.mono.features.tools.education

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FitScreen
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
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
import compose.icons.tablericons.Atom2
import compose.icons.tablericons.X

enum class ElementCategory(val displayName: String, val color: Color) {
    NONMETAL("Nonmetal", Color(0xFF2541B2)),
    NOBLE_GAS("Noble Gas", Color(0xFF9333EA)),
    ALKALI_METAL("Alkali Metal", Color(0xFFD92B2B)),
    ALKALINE_EARTH("Alkaline Earth", Color(0xFFFF7A00)),
    METALLOID("Metalloid", Color(0xFF059669)),
    HALOGEN("Halogen", Color(0xFF7C3AED)),
    POST_TRANSITION("Post-Transition", Color(0xFF0D9488)),
    TRANSITION_METAL("Transition Metal", Color(0xFFB81D5B)),
    LANTHANIDE("Lanthanide", Color(0xFFF59E0B)),
    ACTINIDE("Actinide", Color(0xFFEA580C)),
    SYNTHETIC("Synthetic", Color(0xFF475569)),
}

data class ChemicalElement(
    val number: Int,
    val symbol: String,
    val name: String,
    val mass: Double,
    val period: Int,
    val group: Int,
    val category: ElementCategory,
    val summaryUsage: String = "Essential chemical building block with diverse industrial and scientific applications.",
    val stateAtStp: String = "Solid",
    val electronConfig: String = "1s¹",
    val electronegativity: Double? = null,
    val meltingPointK: Double? = null,
    val boilingPointK: Double? = null,
    val densityGcm3: Double? = null,
    val discoveredYear: String = "Ancient",
)

// Complete 118 Elements Dataset with customized usages
val allChemicalElements = listOf(
    ChemicalElement(1, "H", "Hydrogen", 1.008, 1, 1, ElementCategory.NONMETAL, "Lightest element; powers stars and clean hydrogen fuel cells.", "Gas", "1s¹", 2.20, 14.01, 20.28, 0.00008988, "1766"),
    ChemicalElement(2, "He", "Helium", 4.0026, 1, 18, ElementCategory.NOBLE_GAS, "Inert noble gas used in cryogenics, MRI cooling, and party balloons.", "Gas", "1s²", null, 0.95, 4.22, 0.0001785, "1868"),
    ChemicalElement(3, "Li", "Lithium", 6.94, 2, 1, ElementCategory.ALKALI_METAL, "Lightest metal; vital for rechargeable lithium-ion battery technology.", "Solid", "[He] 2s¹", 0.98, 453.69, 1615.0, 0.534, "1817"),
    ChemicalElement(4, "Be", "Beryllium", 9.0122, 2, 2, ElementCategory.ALKALINE_EARTH, "Used in aerospace material for its stiffness and light weight.", "Solid", "[He] 2s²", 1.57, 1560.0, 2742.0, 1.85, "1798"),
    ChemicalElement(5, "B", "Boron", 10.81, 2, 13, ElementCategory.METALLOID, "Used in heat-resistant pyrex glassware and semiconductor doping.", "Solid", "[He] 2s² 2p¹", 2.04, 2349.0, 4200.0, 2.34, "1808"),
    ChemicalElement(6, "C", "Carbon", 12.011, 2, 14, ElementCategory.NONMETAL, "Basis of organic life, diamonds, graphite, and carbon fiber.", "Solid", "[He] 2s² 2p²", 2.55, 3823.0, 4300.0, 2.267, "Ancient"),
    ChemicalElement(7, "N", "Nitrogen", 14.007, 2, 15, ElementCategory.NONMETAL, "Makes up 78% of Earth's atmosphere; key component in fertilizers.", "Gas", "[He] 2s² 2p³", 3.04, 63.15, 77.36, 0.0012506, "1772"),
    ChemicalElement(8, "O", "Oxygen", 15.999, 2, 16, ElementCategory.NONMETAL, "Essential for respiration and combustion across Earth's biosphere.", "Gas", "[He] 2s² 2p⁴", 3.44, 54.36, 90.20, 0.001429, "1774"),
    ChemicalElement(9, "F", "Fluorine", 18.998, 2, 17, ElementCategory.HALOGEN, "Most electronegative element; used in teflon and dental fluoride.", "Gas", "[He] 2s² 2p⁵", 3.98, 53.53, 85.03, 0.001696, "1886"),
    ChemicalElement(10, "Ne", "Neon", 20.180, 2, 18, ElementCategory.NOBLE_GAS, "Emits reddish-orange glow in high-voltage gas discharge signs.", "Gas", "[He] 2s² 2p⁶", null, 24.56, 27.07, 0.0009002, "1898"),
    ChemicalElement(11, "Na", "Sodium", 22.990, 3, 1, ElementCategory.ALKALI_METAL, "Highly reactive metal; forms table salt (NaCl) and streetlights.", "Solid", "[Ne] 3s¹", 0.93, 370.87, 1156.0, 0.968, "1807"),
    ChemicalElement(12, "Mg", "Magnesium", 24.305, 3, 2, ElementCategory.ALKALINE_EARTH, "Lightweight structural alloy metal used in auto engines and flares.", "Solid", "[Ne] 3s²", 1.31, 923.0, 1363.0, 1.738, "1755"),
    ChemicalElement(13, "Al", "Aluminium", 26.982, 3, 13, ElementCategory.POST_TRANSITION, "Abundant lightweight corrosion-resistant metal for aircraft and foil.", "Solid", "[Ne] 3s² 3p¹", 1.61, 933.47, 2792.0, 2.70, "1825"),
    ChemicalElement(14, "Si", "Silicon", 28.085, 3, 14, ElementCategory.METALLOID, "Foundation of microchips, computer processors, and solar panels.", "Solid", "[Ne] 3s² 3p²", 1.90, 1687.0, 3538.0, 2.329, "1824"),
    ChemicalElement(15, "P", "Phosphorus", 30.974, 3, 15, ElementCategory.NONMETAL, "Vital element in DNA, ATP cellular energy, and safety matches.", "Solid", "[Ne] 3s² 3p³", 2.19, 317.30, 553.6, 1.823, "1669"),
    ChemicalElement(16, "S", "Sulfur", 32.06, 3, 16, ElementCategory.NONMETAL, "Used in vulcanizing rubber, sulfuric acid, and gunpowder.", "Solid", "[Ne] 3s² 3p⁴", 2.58, 388.36, 717.8, 2.07, "Ancient"),
    ChemicalElement(17, "Cl", "Chlorine", 35.45, 3, 17, ElementCategory.HALOGEN, "Powerful disinfectant for drinking water, pools, and PVC plastics.", "Gas", "[Ne] 3s² 3p⁵", 3.16, 171.6, 239.11, 0.003214, "1774"),
    ChemicalElement(18, "Ar", "Argon", 39.948, 3, 18, ElementCategory.NOBLE_GAS, "Shielding gas used in arc welding and double-pane window insulation.", "Gas", "[Ne] 3s² 3p⁶", null, 83.80, 87.30, 0.001784, "1894"),
    ChemicalElement(19, "K", "Potassium", 39.098, 4, 1, ElementCategory.ALKALI_METAL, "Essential electrolyte for biological nerve impulses and plant fertilizers.", "Solid", "[Ar] 4s¹", 0.82, 336.53, 1032.0, 0.862, "1807"),
    ChemicalElement(20, "Ca", "Calcium", 40.078, 4, 2, ElementCategory.ALKALINE_EARTH, "Essential mineral for skeletal bones, teeth, and cement production.", "Solid", "[Ar] 4s²", 1.00, 1115.0, 1757.0, 1.54, "1808"),
    ChemicalElement(21, "Sc", "Scandium", 44.956, 4, 3, ElementCategory.TRANSITION_METAL, "Used in high-performance aluminum bicycle frames and aerospace components.", "Solid", "[Ar] 3d¹ 4s²", 1.36, 1814.0, 3109.0, 2.985, "1879"),
    ChemicalElement(22, "Ti", "Titanium", 47.867, 4, 4, ElementCategory.TRANSITION_METAL, "Extremely strong, biocompatible metal for medical implants and jets.", "Solid", "[Ar] 3d² 4s²", 1.54, 1941.0, 3560.0, 4.506, "1791"),
    ChemicalElement(23, "V", "Vanadium", 50.942, 4, 5, ElementCategory.TRANSITION_METAL, "Added to steel alloys for high-strength tools and axels.", "Solid", "[Ar] 3d³ 4s²", 1.63, 2183.0, 3680.0, 6.11, "1801"),
    ChemicalElement(24, "Cr", "Chromium", 51.996, 4, 6, ElementCategory.TRANSITION_METAL, "Provides shiny corrosion resistance in stainless steel and chrome plating.", "Solid", "[Ar] 3d⁵ 4s¹", 1.66, 2180.0, 2944.0, 7.19, "1797"),
    ChemicalElement(25, "Mn", "Manganese", 54.938, 4, 7, ElementCategory.TRANSITION_METAL, "Essential additive for manufacturing tough impact-resistant steel.", "Solid", "[Ar] 3d⁵ 4s²", 1.55, 1519.0, 2334.0, 7.21, "1774"),
    ChemicalElement(26, "Fe", "Iron", 55.845, 4, 8, ElementCategory.TRANSITION_METAL, "Most used metal on Earth; main constituent of steel and hemoglobin.", "Solid", "[Ar] 3d⁶ 4s²", 1.83, 1811.0, 3134.0, 7.874, "Ancient"),
    ChemicalElement(27, "Co", "Cobalt", 58.933, 4, 9, ElementCategory.TRANSITION_METAL, "Key component in lithium-ion battery cathodes and blue pigments.", "Solid", "[Ar] 3d⁷ 4s²", 1.88, 1768.0, 3200.0, 8.90, "1735"),
    ChemicalElement(28, "Ni", "Nickel", 58.693, 4, 10, ElementCategory.TRANSITION_METAL, "Used in coins, stainless steel, and corrosion-resistant plating.", "Solid", "[Ar] 3d⁸ 4s²", 1.91, 1728.0, 3186.0, 8.908, "1751"),
    ChemicalElement(29, "Cu", "Copper", 63.546, 4, 11, ElementCategory.TRANSITION_METAL, "Exceptional electrical and thermal conductor for wiring and motors.", "Solid", "[Ar] 3d¹⁰ 4s¹", 1.90, 1357.77, 2835.0, 8.96, "Ancient"),
    ChemicalElement(30, "Zn", "Zinc", 65.38, 4, 12, ElementCategory.TRANSITION_METAL, "Used to galvanize steel against rust and in brass alloys.", "Solid", "[Ar] 3d¹⁰ 4s²", 1.65, 692.68, 1180.0, 7.14, "1746"),
    ChemicalElement(31, "Ga", "Gallium", 69.723, 4, 13, ElementCategory.POST_TRANSITION, "Melts in human hand; crucial in GaAs semiconductors and LEDs.", "Solid", "[Ar] 3d¹⁰ 4s² 4p¹", 1.81, 302.91, 2477.0, 5.91, "1875"),
    ChemicalElement(32, "Ge", "Germanium", 72.630, 4, 14, ElementCategory.METALLOID, "Used in fiber optics, infrared night-vision optics, and transistors.", "Solid", "[Ar] 3d¹⁰ 4s² 4p²", 2.01, 1211.40, 3106.0, 5.323, "1886"),
    ChemicalElement(33, "As", "Arsenic", 74.922, 4, 15, ElementCategory.METALLOID, "Used in semiconductor doping and historical wood preservatives.", "Solid", "[Ar] 3d¹⁰ 4s² 4p³", 2.18, 1090.0, 887.0, 5.727, "Ancient"),
    ChemicalElement(34, "Se", "Selenium", 78.971, 4, 16, ElementCategory.NONMETAL, "Photoconductive element used in photocopiers and solar cells.", "Solid", "[Ar] 3d¹⁰ 4s² 4p⁴", 2.55, 494.0, 958.0, 4.81, "1817"),
    ChemicalElement(35, "Br", "Bromine", 79.904, 4, 17, ElementCategory.HALOGEN, "Dark red liquid halogen used in flame retardants and pharmaceuticals.", "Liquid", "[Ar] 3d¹⁰ 4s² 4p⁵", 2.96, 265.8, 332.0, 3.1028, "1826"),
    ChemicalElement(36, "Kr", "Krypton", 83.798, 4, 18, ElementCategory.NOBLE_GAS, "Used in energy-efficient fluorescent lamps and flash photography.", "Gas", "[Ar] 3d¹⁰ 4s² 4p⁶", 3.00, 115.79, 119.93, 0.003749, "1898"),
    ChemicalElement(37, "Rb", "Rubidium", 85.468, 5, 1, ElementCategory.ALKALI_METAL, "Used in ultra-precise atomic clocks and specialized glass.", "Solid", "[Kr] 5s¹", 0.82, 312.46, 961.0, 1.532, "1861"),
    ChemicalElement(38, "Sr", "Strontium", 87.62, 5, 2, ElementCategory.ALKALINE_EARTH, "Produces brilliant crimson-red flames in fireworks and flares.", "Solid", "[Kr] 5s²", 0.95, 1050.0, 1655.0, 2.64, "1790"),
    ChemicalElement(39, "Y", "Yttrium", 88.906, 5, 3, ElementCategory.TRANSITION_METAL, "Used in YAG lasers, red TV phosphors, and superconductors.", "Solid", "[Kr] 4d¹ 5s²", 1.22, 1799.0, 3609.0, 4.472, "1794"),
    ChemicalElement(40, "Zr", "Zirconium", 91.224, 5, 4, ElementCategory.TRANSITION_METAL, "Corrosion-resistant metal for nuclear reactor fuel rods.", "Solid", "[Kr] 4d² 5s²", 1.33, 2128.0, 4682.0, 6.52, "1789"),
    ChemicalElement(41, "Nb", "Niobium", 92.906, 5, 5, ElementCategory.TRANSITION_METAL, "Used in superconducting magnets for MRI scanners and jet engines.", "Solid", "[Kr] 4d⁴ 5s¹", 1.6, 2750.0, 5017.0, 8.57, "1801"),
    ChemicalElement(42, "Mo", "Molybdenum", 95.95, 5, 6, ElementCategory.TRANSITION_METAL, "High-melting point metal used in high-temp industrial furnaces.", "Solid", "[Kr] 4d⁵ 5s¹", 2.16, 2896.0, 4912.0, 10.28, "1778"),
    ChemicalElement(43, "Tc", "Technetium", 98.0, 5, 7, ElementCategory.TRANSITION_METAL, "First artificially produced element; widely used in medical imaging.", "Solid", "[Kr] 4d⁵ 5s²", 1.9, 2430.0, 4538.0, 11.0, "1937"),
    ChemicalElement(44, "Ru", "Ruthenium", 101.07, 5, 8, ElementCategory.TRANSITION_METAL, "Used in wear-resistant electrical contacts and solar cell catalysts.", "Solid", "[Kr] 4d⁷ 5s¹", 2.2, 2607.0, 4423.0, 12.45, "1844"),
    ChemicalElement(45, "Rh", "Rhodium", 102.91, 5, 9, ElementCategory.TRANSITION_METAL, "Extremely rare metal used in automotive catalytic converters.", "Solid", "[Kr] 4d⁸ 5s¹", 2.28, 2237.0, 3968.0, 12.41, "1803"),
    ChemicalElement(46, "Pd", "Palladium", 106.42, 5, 10, ElementCategory.TRANSITION_METAL, "Absorbs 900x its volume in hydrogen; used in catalytic converters.", "Solid", "[Kr] 4d¹⁰", 2.20, 1828.05, 3236.0, 12.023, "1803"),
    ChemicalElement(47, "Ag", "Silver", 107.87, 5, 11, ElementCategory.TRANSITION_METAL, "Highest electrical & thermal conductivity of all metals; used in jewelry.", "Solid", "[Kr] 4d¹⁰ 5s¹", 1.93, 1234.93, 2435.0, 10.49, "Ancient"),
    ChemicalElement(48, "Cd", "Cadmium", 112.41, 5, 12, ElementCategory.TRANSITION_METAL, "Used in NiCd batteries, yellow pigments, and solar panels.", "Solid", "[Kr] 4d¹⁰ 5s²", 1.69, 594.22, 1040.0, 8.65, "1817"),
    ChemicalElement(49, "In", "Indium", 114.82, 5, 13, ElementCategory.POST_TRANSITION, "Crucial for Indium Tin Oxide (ITO) transparent touchscreen displays.", "Solid", "[Kr] 4d¹⁰ 5s² 5p¹", 1.78, 429.75, 2345.0, 7.31, "1863"),
    ChemicalElement(50, "Sn", "Tin", 118.71, 5, 14, ElementCategory.POST_TRANSITION, "Malleable metal used in lead-free electronics solder and bronze.", "Solid", "[Kr] 4d¹⁰ 5s² 5p²", 1.96, 505.08, 2875.0, 7.31, "Ancient"),
    ChemicalElement(51, "Sb", "Antimony", 121.76, 5, 15, ElementCategory.METALLOID, "Used in flame retardants and microelectronics alloys.", "Solid", "[Kr] 4d¹⁰ 5s² 5p³", 2.05, 903.78, 1860.0, 6.697, "Ancient"),
    ChemicalElement(52, "Te", "Tellurium", 127.60, 5, 16, ElementCategory.METALLOID, "Used in CdTe thin-film solar panels and rewritable CDs/DVDs.", "Solid", "[Kr] 4d¹⁰ 5s² 5p⁴", 2.1, 722.66, 1261.0, 6.24, "1782"),
    ChemicalElement(53, "I", "Iodine", 126.90, 5, 17, ElementCategory.HALOGEN, "Essential nutrient for thyroid hormones and medical antiseptics.", "Solid", "[Kr] 4d¹⁰ 5s² 5p⁵", 2.66, 386.85, 457.4, 4.933, "1811"),
    ChemicalElement(54, "Xe", "Xenon", 131.29, 5, 18, ElementCategory.NOBLE_GAS, "Heavy noble gas used in ion propulsion engines for space probes.", "Gas", "[Kr] 4d¹⁰ 5s² 5p⁶", 2.6, 161.4, 165.03, 0.005894, "1898"),
    ChemicalElement(55, "Cs", "Caesium", 132.91, 6, 1, ElementCategory.ALKALI_METAL, "Vibrates at 9.19 billion Hz; defines the official SI second in atomic clocks.", "Solid", "[Xe] 6s¹", 0.79, 301.7, 944.0, 1.93, "1860"),
    ChemicalElement(56, "Ba", "Barium", 137.33, 6, 2, ElementCategory.ALKALINE_EARTH, "Used in medical X-ray contrast fluids and drilling muds.", "Solid", "[Xe] 6s²", 0.89, 1000.0, 2170.0, 3.51, "1808"),
    ChemicalElement(57, "La", "Lanthanum", 138.91, 6, 3, ElementCategory.LANTHANIDE, "Used in camera lenses, studio lighting, and hybrid car batteries.", "Solid", "[Xe] 5d¹ 6s²", 1.10, 1193.0, 3737.0, 6.162, "1838"),
    ChemicalElement(58, "Ce", "Cerium", 140.12, 6, 3, ElementCategory.LANTHANIDE, "Used in self-cleaning oven catalysts and lighter flints.", "Solid", "[Xe] 4f¹ 5d¹ 6s²", 1.12, 1068.0, 3716.0, 6.77, "1803"),
    ChemicalElement(59, "Pr", "Praseodymium", 140.91, 6, 3, ElementCategory.LANTHANIDE, "Creates yellow glass for welder goggles and aircraft alloys.", "Solid", "[Xe] 4f³ 6s²", 1.13, 1208.0, 3793.0, 6.77, "1885"),
    ChemicalElement(60, "Nd", "Neodymium", 144.24, 6, 3, ElementCategory.LANTHANIDE, "Creates powerful permanent magnets for EV motors and headphones.", "Solid", "[Xe] 4f⁴ 6s²", 1.14, 1297.0, 3347.0, 7.01, "1885"),
    ChemicalElement(61, "Pm", "Promethium", 145.0, 6, 3, ElementCategory.LANTHANIDE, "Radioactive element used in atomic batteries for spacecraft.", "Solid", "[Xe] 4f⁵ 6s²", 1.13, 1315.0, 3273.0, 7.26, "1945"),
    ChemicalElement(62, "Sm", "Samarium", 150.36, 6, 3, ElementCategory.LANTHANIDE, "Used in SmCo magnets for high-temperature motor applications.", "Solid", "[Xe] 4f⁶ 6s²", 1.17, 1345.0, 2067.0, 7.52, "1879"),
    ChemicalElement(63, "Eu", "Europium", 151.96, 6, 3, ElementCategory.LANTHANIDE, "Provides red phosphors for euro banknote anti-counterfeiting.", "Solid", "[Xe] 4f⁷ 6s²", 1.2, 1099.0, 1802.0, 5.244, "1901"),
    ChemicalElement(64, "Gd", "Gadolinium", 157.25, 6, 3, ElementCategory.LANTHANIDE, "Used as intravenous contrast agent in MRI medical scans.", "Solid", "[Xe] 4f⁷ 5d¹ 6s²", 1.20, 1585.0, 3546.0, 7.90, "1880"),
    ChemicalElement(65, "Tb", "Terbium", 158.93, 6, 3, ElementCategory.LANTHANIDE, "Green phosphor used in flat-screen displays and sonar devices.", "Solid", "[Xe] 4f⁹ 6s²", 1.2, 1629.0, 3503.0, 8.23, "1843"),
    ChemicalElement(66, "Dy", "Dysprosium", 162.50, 6, 3, ElementCategory.LANTHANIDE, "High thermal neutron capture used in nuclear control rods.", "Solid", "[Xe] 4f¹⁰ 6s²", 1.22, 1680.0, 2840.0, 8.54, "1886"),
    ChemicalElement(67, "Ho", "Holmium", 164.93, 6, 3, ElementCategory.LANTHANIDE, "Highest magnetic moment of any element; used in medical lasers.", "Solid", "[Xe] 4f¹¹ 6s²", 1.23, 1734.0, 2993.0, 8.79, "1878"),
    ChemicalElement(68, "Er", "Erbium", 167.26, 6, 3, ElementCategory.LANTHANIDE, "Used as signal amplifier in transoceanic fiber-optic cables.", "Solid", "[Xe] 4f¹² 6s²", 1.24, 1802.0, 3141.0, 9.066, "1842"),
    ChemicalElement(69, "Tm", "Thulium", 168.93, 6, 3, ElementCategory.LANTHANIDE, "Rare element used in portable high-resolution medical X-ray units.", "Solid", "[Xe] 4f¹³ 6s²", 1.25, 1818.0, 2223.0, 9.32, "1879"),
    ChemicalElement(70, "Yb", "Ytterbium", 173.05, 6, 3, ElementCategory.LANTHANIDE, "Used in fiber-optic lasers and atomic clocks for ultra-high stability.", "Solid", "[Xe] 4f¹⁴ 6s²", 1.1, 1097.0, 1469.0, 6.90, "1878"),
    ChemicalElement(71, "Lu", "Lutetium", 174.97, 6, 3, ElementCategory.LANTHANIDE, "Dense metal used in positron emission tomography (PET) scans.", "Solid", "[Xe] 4f¹⁴ 5d¹ 6s²", 1.27, 1925.0, 3675.0, 9.841, "1907"),
    ChemicalElement(72, "Hf", "Hafnium", 178.49, 6, 4, ElementCategory.TRANSITION_METAL, "High-k dielectric material used in modern Intel/AMD processors.", "Solid", "[Xe] 4f¹⁴ 5d² 6s²", 1.3, 2506.0, 4876.0, 13.31, "1923"),
    ChemicalElement(73, "Ta", "Tantalum", 180.95, 6, 5, ElementCategory.TRANSITION_METAL, "Used in ultra-compact capacitors for smartphones and electronics.", "Solid", "[Xe] 4f¹⁴ 5d³ 6s²", 1.5, 3290.0, 5731.0, 16.69, "1802"),
    ChemicalElement(74, "W", "Tungsten", 183.84, 6, 6, ElementCategory.TRANSITION_METAL, "Highest melting point of all metals (3422°C); lightbulb filaments.", "Solid", "[Xe] 4f¹⁴ 5d⁴ 6s²", 2.36, 3695.0, 5828.0, 19.25, "1783"),
    ChemicalElement(75, "Re", "Rhenium", 186.21, 6, 7, ElementCategory.TRANSITION_METAL, "Added to nickel superalloys for combustion chambers in jet engines.", "Solid", "[Xe] 4f¹⁴ 5d⁵ 6s²", 1.9, 3459.0, 5869.0, 21.02, "1925"),
    ChemicalElement(76, "Os", "Osmium", 190.23, 6, 8, ElementCategory.TRANSITION_METAL, "Densest naturally occurring element (22.59 g/cm³); fountain pen tips.", "Solid", "[Xe] 4f¹⁴ 5d⁶ 6s²", 2.2, 3306.0, 5285.0, 22.59, "1803"),
    ChemicalElement(77, "Ir", "Iridium", 192.22, 6, 9, ElementCategory.TRANSITION_METAL, "Most corrosion-resistant metal; marks the K-T asteroid boundary layer.", "Solid", "[Xe] 4f¹⁴ 5d⁷ 6s²", 2.20, 2719.0, 4701.0, 22.56, "1803"),
    ChemicalElement(78, "Pt", "Platinum", 195.08, 6, 10, ElementCategory.TRANSITION_METAL, "Noble metal used in catalytic converters, pacemakers, and jewelry.", "Solid", "[Xe] 4f¹⁴ 5d⁹ 6s¹", 2.28, 2041.4, 4098.0, 21.45, "1735"),
    ChemicalElement(79, "Au", "Gold", 196.97, 6, 11, ElementCategory.TRANSITION_METAL, "Unreactive noble metal; excellent conductor for electrical contacts.", "Solid", "[Xe] 4f¹⁴ 5d¹⁰ 6s¹", 2.54, 1337.33, 3129.0, 19.30, "Ancient"),
    ChemicalElement(80, "Hg", "Mercury", 200.59, 6, 12, ElementCategory.TRANSITION_METAL, "Only metal liquid at room temp; historical thermometers and barometers.", "Liquid", "[Xe] 4f¹⁴ 5d¹⁰ 6s²", 2.00, 234.32, 629.88, 13.534, "Ancient"),
    ChemicalElement(81, "Tl", "Thallium", 204.38, 6, 13, ElementCategory.POST_TRANSITION, "Toxic heavy metal used in specialized infrared optical lenses.", "Solid", "[Xe] 4f¹⁴ 5d¹⁰ 6s² 6p¹", 1.62, 577.0, 1746.0, 11.85, "1861"),
    ChemicalElement(82, "Pb", "Lead", 207.2, 6, 14, ElementCategory.POST_TRANSITION, "Dense heavy metal used in radiation shielding and car batteries.", "Solid", "[Xe] 4f¹⁴ 5d¹⁰ 6s² 6p²", 2.33, 600.61, 2022.0, 11.34, "Ancient"),
    ChemicalElement(83, "Bi", "Bismuth", 208.98, 6, 15, ElementCategory.POST_TRANSITION, "Heavy non-toxic metal with colorful oxide crystals and Pepto-Bismol.", "Solid", "[Xe] 4f¹⁴ 5d¹⁰ 6s² 6p³", 2.02, 544.7, 1837.0, 9.78, "1753"),
    ChemicalElement(84, "Po", "Polonium", 209.0, 6, 16, ElementCategory.POST_TRANSITION, "Rare radioactive element discovered by Marie Curie; static eliminators.", "Solid", "[Xe] 4f¹⁴ 5d¹⁰ 6s² 6p⁴", 2.0, 527.0, 1235.0, 9.196, "1898"),
    ChemicalElement(85, "At", "Astatine", 210.0, 6, 17, ElementCategory.HALOGEN, "Rarest naturally occurring element on Earth; targeted radiotherapy.", "Solid", "[Xe] 4f¹⁴ 5d¹⁰ 6s² 6p⁵", 2.2, 575.0, 610.0, 7.0, "1940"),
    ChemicalElement(86, "Rn", "Radon", 222.0, 6, 18, ElementCategory.NOBLE_GAS, "Radioactive gas produced by radium decay; indoor air quality hazard.", "Gas", "[Xe] 4f¹⁴ 5d¹⁰ 6s² 6p⁶", 2.2, 202.0, 211.7, 0.00973, "1899"),
    ChemicalElement(87, "Fr", "Francium", 223.0, 7, 1, ElementCategory.ALKALI_METAL, "Extremely unstable alkali metal; less than 30g exists on Earth at once.", "Solid", "[Rn] 7s¹", 0.7, 300.0, 950.0, 1.87, "1939"),
    ChemicalElement(88, "Ra", "Radium", 226.0, 7, 2, ElementCategory.ALKALINE_EARTH, "Intensely radioactive metal used in historical glow-in-the-dark paints.", "Solid", "[Rn] 7s²", 0.9, 973.0, 2010.0, 5.5, "1898"),
    ChemicalElement(89, "Ac", "Actinium", 227.0, 7, 3, ElementCategory.ACTINIDE, "Glows blue in dark due to intense radioactivity; radiation therapy.", "Solid", "[Rn] 6d¹ 7s²", 1.1, 1323.0, 3471.0, 10.07, "1899"),
    ChemicalElement(90, "Th", "Thorium", 232.04, 7, 3, ElementCategory.ACTINIDE, "Abundant nuclear fuel source for next-generation molten salt reactors.", "Solid", "[Rn] 6d² 7s²", 1.3, 2023.0, 5061.0, 11.72, "1829"),
    ChemicalElement(91, "Pa", "Protactinium", 231.04, 7, 3, ElementCategory.ACTINIDE, "Extremely toxic radioactive element formed during uranium decay.", "Solid", "[Rn] 5f² 6d¹ 7s²", 1.5, 1841.0, 4300.0, 15.37, "1913"),
    ChemicalElement(92, "U", "Uranium", 238.03, 7, 3, ElementCategory.ACTINIDE, "Fissile fuel for nuclear power plants and atomic energy generation.", "Solid", "[Rn] 5f³ 6d¹ 7s²", 1.38, 1405.3, 4404.0, 19.1, "1789"),
    ChemicalElement(93, "Np", "Neptunium", 237.0, 7, 3, ElementCategory.ACTINIDE, "First transuranium element synthesized; used in neutron detectors.", "Solid", "[Rn] 5f⁴ 6d¹ 7s²", 1.36, 917.0, 4175.0, 20.45, "1940"),
    ChemicalElement(94, "Pu", "Plutonium", 244.0, 7, 3, ElementCategory.ACTINIDE, "Fissile element used in nuclear reactors and RTG deep space probes.", "Solid", "[Rn] 5f⁶ 7s²", 1.28, 912.5, 3505.0, 19.816, "1940"),
    ChemicalElement(95, "Am", "Americium", 243.0, 7, 3, ElementCategory.ACTINIDE, "Synthetic element used in household ionization smoke detectors.", "Solid", "[Rn] 5f⁷ 7s²", 1.13, 1449.0, 2880.0, 12.0, "1944"),
    ChemicalElement(96, "Cm", "Curium", 247.0, 7, 3, ElementCategory.ACTINIDE, "Alpha emitter used in X-ray spectrometers on Mars rovers.", "Solid", "[Rn] 5f⁷ 6d¹ 7s²", 1.28, 1613.0, 3383.0, 13.51, "1944"),
    ChemicalElement(97, "Bk", "Berkelium", 247.0, 7, 3, ElementCategory.ACTINIDE, "Synthetic actinide used to synthesize heavier transactinide elements.", "Solid", "[Rn] 5f⁹ 7s²", 1.3, 1259.0, 2900.0, 14.78, "1949"),
    ChemicalElement(98, "Cf", "Californium", 251.0, 7, 3, ElementCategory.ACTINIDE, "Powerful neutron emitter used in moisture gauges and well logging.", "Solid", "[Rn] 5f¹⁰ 7s²", 1.3, 1173.0, 1745.0, 15.1, "1950"),
    ChemicalElement(99, "Es", "Einsteinium", 252.0, 7, 3, ElementCategory.ACTINIDE, "Discovered in debris of Ivy Mike thermonuclear bomb test in 1952.", "Solid", "[Rn] 5f¹¹ 7s²", 1.3, 1133.0, 1269.0, 8.84, "1952"),
    ChemicalElement(100, "Fm", "Fermium", 257.0, 7, 3, ElementCategory.ACTINIDE, "Heaviest element that can be produced by neutron bombardment.", "Solid", "[Rn] 5f¹² 7s²", 1.3, 1800.0, null, null, "1952"),
    ChemicalElement(101, "Md", "Mendelevium", 258.0, 7, 3, ElementCategory.ACTINIDE, "Named in honor of Dmitri Mendeleev; produced atom-by-atom.", "Solid", "[Rn] 5f¹³ 7s²", 1.3, 1100.0, null, null, "1955"),
    ChemicalElement(102, "No", "Nobelium", 259.0, 7, 3, ElementCategory.ACTINIDE, "Synthetic radioactive element named after Alfred Nobel.", "Solid", "[Rn] 5f¹⁴ 7s²", 1.3, 1100.0, null, null, "1966"),
    ChemicalElement(103, "Lr", "Lawrencium", 266.0, 7, 3, ElementCategory.ACTINIDE, "Final actinide element named after cyclotron inventor Ernest Lawrence.", "Solid", "[Rn] 5f¹⁴ 7s² 7p¹", null, 1900.0, null, null, "1961"),
    ChemicalElement(104, "Rf", "Rutherfordium", 267.0, 7, 4, ElementCategory.SYNTHETIC, "Superheavy element named after Ernest Rutherford.", "Solid", "[Rn] 5f¹⁴ 6d² 7s²", null, 2400.0, 5800.0, 23.2, "1969"),
    ChemicalElement(105, "Db", "Dubnium", 268.0, 7, 5, ElementCategory.SYNTHETIC, "Superheavy element synthesized in Dubna, Russia.", "Solid", "[Rn] 5f¹⁴ 6d³ 7s²", null, null, null, 29.3, "1970"),
    ChemicalElement(106, "Sg", "Seaborgium", 269.0, 7, 6, ElementCategory.SYNTHETIC, "Named after Glenn T. Seaborg; heavy synthetic element.", "Solid", "[Rn] 5f¹⁴ 6d⁴ 7s²", null, null, null, 35.0, "1974"),
    ChemicalElement(107, "Bh", "Bohrium", 270.0, 7, 7, ElementCategory.SYNTHETIC, "Named after Danish quantum physicist Niels Bohr.", "Solid", "[Rn] 5f¹⁴ 6d⁵ 7s²", null, null, null, 37.1, "1981"),
    ChemicalElement(108, "Hs", "Hassium", 277.0, 7, 8, ElementCategory.SYNTHETIC, "Superheavy element created at GSI Helmholtz Centre in Germany.", "Solid", "[Rn] 5f¹⁴ 6d⁶ 7s²", null, null, null, 40.7, "1984"),
    ChemicalElement(109, "Mt", "Meitnerium", 278.0, 7, 9, ElementCategory.SYNTHETIC, "Named after Lise Meitner, co-discoverer of nuclear fission.", "Solid", "[Rn] 5f¹⁴ 6d⁷ 7s²", null, null, null, 37.4, "1982"),
    ChemicalElement(110, "Ds", "Darmstadtium", 281.0, 7, 10, ElementCategory.SYNTHETIC, "Named after Darmstadt, Germany where it was first synthesized.", "Solid", "[Rn] 5f¹⁴ 6d⁸ 7s²", null, null, null, 34.8, "1994"),
    ChemicalElement(111, "Rg", "Roentgenium", 282.0, 7, 11, ElementCategory.SYNTHETIC, "Named after Wilhelm Röntgen, discoverer of X-rays.", "Solid", "[Rn] 5f¹⁴ 6d⁹ 7s²", null, null, null, 28.7, "1994"),
    ChemicalElement(112, "Cn", "Copernicium", 285.0, 7, 12, ElementCategory.SYNTHETIC, "Extremely volatile element named after astronomer Nicolaus Copernicus.", "Gas", "[Rn] 5f¹⁴ 6d¹⁰ 7s²", null, null, 357.0, 14.0, "1996"),
    ChemicalElement(113, "Nh", "Nihonium", 286.0, 7, 13, ElementCategory.SYNTHETIC, "First element discovered in Asia; named after Nihon (Japan).", "Solid", "[Rn] 5f¹⁴ 6d¹⁰ 7s² 7p¹", null, 700.0, 1400.0, 16.0, "2004"),
    ChemicalElement(114, "Fl", "Flerovium", 289.0, 7, 14, ElementCategory.SYNTHETIC, "Superheavy element named after Flerov Laboratory of Nuclear Reactions.", "Gas", "[Rn] 5f¹⁴ 6d¹⁰ 7s² 7p²", null, 210.0, 320.0, 9.928, "1998"),
    ChemicalElement(115, "Mc", "Moscovium", 290.0, 7, 15, ElementCategory.SYNTHETIC, "Synthetic superheavy element named after Moscow Oblast.", "Solid", "[Rn] 5f¹⁴ 6d¹⁰ 7s² 7p³", null, 670.0, 1400.0, 13.5, "2003"),
    ChemicalElement(116, "Lv", "Livermorium", 293.0, 7, 16, ElementCategory.SYNTHETIC, "Named after Lawrence Livermore National Laboratory in California.", "Solid", "[Rn] 5f¹⁴ 6d¹⁰ 7s² 7p⁴", null, 709.0, 1085.0, 12.9, "2000"),
    ChemicalElement(117, "Ts", "Tennessine", 294.0, 7, 17, ElementCategory.SYNTHETIC, "Second-heaviest known element; named after Tennessee, USA.", "Solid", "[Rn] 5f¹⁴ 6d¹⁰ 7s² 7p⁵", null, 723.0, 883.0, 7.2, "2010"),
    ChemicalElement(118, "Og", "Oganesson", 294.0, 7, 18, ElementCategory.SYNTHETIC, "Heaviest element in the periodic table; named after Yuri Oganessian.", "Gas", "[Rn] 5f¹⁴ 6d¹⁰ 7s² 7p⁶", null, 325.0, 450.0, 5.0, "2002"),
)

@SuppressLint("UnusedBoxWithConstraintsScope")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeriodicTableScreen(
    onBackClick: () -> Unit,
) {
    val context = LocalContext.current
    val haptics = LocalTactileFeedback.current
    val orangeAccent = MaterialTheme.colorScheme.primaryContainer

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryFilter by remember { mutableStateOf<ElementCategory?>(null) }
    var activeElementForSheet by remember { mutableStateOf<ChemicalElement?>(null) }

    // Free Canvas Zoom & Pan Transformation State - Initial scale set to 0.26f so all 18 columns fit on screen!
    var scale by remember { mutableFloatStateOf(0.26f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    val filteredElements = remember(searchQuery, selectedCategoryFilter) {
        allChemicalElements.filter { elem ->
            val matchesCategory = selectedCategoryFilter == null || elem.category == selectedCategoryFilter
            val matchesSearch = searchQuery.isBlank() ||
                    elem.name.contains(searchQuery, ignoreCase = true) ||
                    elem.symbol.contains(searchQuery, ignoreCase = true) ||
                    elem.number.toString().contains(searchQuery)
            matchesCategory && matchesSearch
        }
    }

    fun fitAllOnScreen() {
        scale = 0.26f
        offsetX = 0f
        offsetY = 0f
        haptics.click()
    }

    fun resetToDefaultScale() {
        scale = 1.0f
        offsetX = 0f
        offsetY = 0f
        haptics.click()
    }

    fun copyElementInfo(elem: ChemicalElement) {
        val text = "${elem.name} (${elem.symbol}) - Atomic #${elem.number}\n" +
                "Mass: ${elem.mass} g/mol | Category: ${elem.category.displayName}\n" +
                "Configuration: ${elem.electronConfig} | State: ${elem.stateAtStp}\n" +
                "Usage: ${elem.summaryUsage}"
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(elem.name, text)
        clipboard.setPrimaryClip(clip)
        haptics.success()
        Toast.makeText(context, "Copied specs for ${elem.name}", Toast.LENGTH_SHORT).show()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DatumToolTopBar(
                title = "Periodic Table",
                description = "Pinch to zoom & drag on free canvas • Tap element for specs",
                icon = TablerIcons.Atom2,
                onBackClick = onBackClick,
                rightActionIcon = Icons.Default.FitScreen,
                onRightActionClick = { fitAllOnScreen() }
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            // ==================== 1. SEARCH & CATEGORY FILTERS (FLOATING TOP) ====================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .align(Alignment.TopCenter),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Search Input
                TextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    placeholder = {
                        Text(
                            "Search Element, Symbol (H, Be, Au) or #...",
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

                // Category Filter Chips
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    item {
                        FilterChip(
                            selected = selectedCategoryFilter == null,
                            onClick = {
                                haptics.tick()
                                selectedCategoryFilter = null
                            },
                            label = { Text("ALL (118)", style = MaterialTheme.typography.labelSmall) },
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

                    items(ElementCategory.entries.toTypedArray()) { cat ->
                        FilterChip(
                            selected = selectedCategoryFilter == cat,
                            onClick = {
                                haptics.tick()
                                selectedCategoryFilter = if (selectedCategoryFilter == cat) null else cat
                            },
                            label = { Text(cat.displayName, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = cat.color,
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

            // ==================== 2. FREE UNBOUNDED ZOOM & PAN CANVAS ====================
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 110.dp)
                    .clipToBounds()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            scale = (scale * zoom).coerceIn(0.18f, 3.5f)
                            offsetX += pan.x
                            offsetY += pan.y
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier
                        .wrapContentSize(align = Alignment.Center, unbounded = true)
                        .graphicsLayer(
                            scaleX = scale,
                            scaleY = scale,
                            translationX = offsetX,
                            translationY = offsetY,
                        )
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    // Group Numbers Header (1 to 18)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        (1..18).forEach { grp ->
                            Box(
                                modifier = Modifier.size(66.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "G$grp",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 11.sp,
                                    fontFamily = GeistMono,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.appColors.textDisabled,
                                )
                            }
                        }
                    }

                    // Periods 1 to 7 Main Table Grid
                    (1..7).forEach { periodNum ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            (1..18).forEach { groupNum ->
                                val element = allChemicalElements.find {
                                    it.period == periodNum && it.group == groupNum &&
                                            !(it.number in 57..71 || it.number in 89..103)
                                }

                                if (element != null) {
                                    ElementCardTile(
                                        element = element,
                                        isFilteredOut = (selectedCategoryFilter != null || searchQuery.isNotBlank()) && !filteredElements.contains(element),
                                        onClick = {
                                            haptics.click()
                                            activeElementForSheet = element
                                        },
                                    )
                                } else if (periodNum == 6 && groupNum == 3) {
                                    PlaceholderCardTile("57-71", "Lanthanides", ElementCategory.LANTHANIDE.color)
                                } else if (periodNum == 7 && groupNum == 3) {
                                    PlaceholderCardTile("89-103", "Actinides", ElementCategory.ACTINIDE.color)
                                } else {
                                    Spacer(modifier = Modifier.size(66.dp))
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "LANTHANIDES & ACTINIDES SERIES",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        color = MaterialTheme.appColors.textDisabled,
                        letterSpacing = 1.5.sp,
                    )

                    // Lanthanides Row (57-71)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        allChemicalElements.filter { it.number in 57..71 }.forEach { element ->
                            ElementCardTile(
                                element = element,
                                isFilteredOut = (selectedCategoryFilter != null || searchQuery.isNotBlank()) && !filteredElements.contains(element),
                                onClick = {
                                    haptics.click()
                                    activeElementForSheet = element
                                },
                            )
                        }
                    }

                    // Actinides Row (89-103)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        allChemicalElements.filter { it.number in 89..103 }.forEach { element ->
                            ElementCardTile(
                                element = element,
                                isFilteredOut = (selectedCategoryFilter != null || searchQuery.isNotBlank()) && !filteredElements.contains(element),
                                onClick = {
                                    haptics.click()
                                    activeElementForSheet = element
                                },
                            )
                        }
                    }
                }
            }

            // ==================== 3. CANVAS ZOOM CONTROLS (FLOATING BOTTOM RIGHT) ====================
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    onClick = {
                        scale = (scale + 0.15f).coerceAtMost(3.5f)
                        haptics.tick()
                    },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.size(44.dp),
                    shadowElevation = 4.dp,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Zoom In",
                            tint = MaterialTheme.appColors.iconPrimary,
                        )
                    }
                }

                Surface(
                    onClick = {
                        scale = (scale - 0.15f).coerceAtLeast(0.18f)
                        haptics.tick()
                    },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.size(44.dp),
                    shadowElevation = 4.dp,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Remove,
                            contentDescription = "Zoom Out",
                            tint = MaterialTheme.appColors.iconPrimary,
                        )
                    }
                }

                Surface(
                    onClick = { resetToDefaultScale() },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.size(44.dp),
                    shadowElevation = 4.dp,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.RestartAlt,
                            contentDescription = "Reset Zoom",
                            tint = MaterialTheme.appColors.iconPrimary,
                        )
                    }
                }
            }
        }

        // ==================== 4. ELEMENT DETAIL SLIDE SHEET ====================
        if (activeElementForSheet != null) {
            val elem = activeElementForSheet!!
            ModalBottomSheet(
                onDismissRequest = { activeElementForSheet = null },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = MaterialTheme.colorScheme.surface,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    // Header Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Element Details",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.appColors.textPrimary,
                        )

                        IconButton(onClick = { activeElementForSheet = null }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = MaterialTheme.appColors.iconPrimary,
                            )
                        }
                    }

                    // Hero Element Card (Matching Screenshot 3)
                    HeroElementCard(element = elem)

                    // Title & Category
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = elem.name,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.appColors.textPrimary,
                        )
                        Text(
                            text = elem.category.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = elem.category.color,
                        )
                    }

                    // 4 Stat Columns (Atomic No, Atomic Mass, Group, Period)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        StatColumn(label = "Atomic No.", value = "${elem.number}", accentColor = elem.category.color)
                        StatColumn(label = "Atomic Mass", value = "${elem.mass}", accentColor = elem.category.color)
                        StatColumn(label = "Group", value = "${elem.group}", accentColor = elem.category.color)
                        StatColumn(label = "Period", value = "${elem.period}", accentColor = elem.category.color)
                    }

                    // Fun Fact / Usage Box (Matching Screenshot 3)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = ContinuousRoundedRectangle(20.dp),
                        color = elem.category.color.copy(alpha = 0.12f),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                                contentDescription = null,
                                tint = elem.category.color,
                                modifier = Modifier.size(28.dp),
                            )

                            Text(
                                text = elem.summaryUsage,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.appColors.textPrimary,
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                            )
                        }
                    }

                    // Full Specifications Table
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                    listOf(
                        "State at STP" to elem.stateAtStp,
                        "Electron Config" to elem.electronConfig,
                        "Electronegativity" to (elem.electronegativity?.toString() ?: "N/A"),
                        "Melting Point" to (elem.meltingPointK?.let { "$it K" } ?: "N/A"),
                        "Boiling Point" to (elem.boilingPointK?.let { "$it K" } ?: "N/A"),
                        "Density" to (elem.densityGcm3?.let { "$it g/cm³" } ?: "N/A"),
                        "Discovery Year" to elem.discoveredYear,
                    ).forEach { (label, value) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant, ContinuousRoundedRectangle(12.dp))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.appColors.textSecondary,
                            )
                            Text(
                                text = value,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                fontFamily = GeistMono,
                                fontSize = 13.sp,
                                color = MaterialTheme.appColors.textPrimary,
                            )
                        }
                    }

                    Button(
                        onClick = { copyElementInfo(elem) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = ContinuousCapsule,
                        colors = ButtonDefaults.buttonColors(containerColor = elem.category.color),
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "COPY ELEMENT DATA",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

// Custom Element Card Tile (Square 66dp x 66dp)
@Composable
fun ElementCardTile(
    element: ChemicalElement,
    isFilteredOut: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.size(66.dp), // Square aspect ratio!
        shape = ContinuousRoundedRectangle(14.dp),
        color = if (isFilteredOut) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f) else element.category.color,
        border = BorderStroke(
            width = 1.5.dp,
            color = if (isFilteredOut) Color.Transparent else element.category.color,
        ),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
        ) {
            // Top Header Banner with Atomic Number (Top-Left) and Atomic Mass (Top-Right)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 5.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${element.number}",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = GeistMono,
                    color = Color.White,
                )

                Text(
                    text = "${element.mass.toInt()}",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = GeistMono,
                    color = Color.White.copy(alpha = 0.9f),
                )
            }

            // Main Body Box (Off-white rounded inner surface)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 2.dp, vertical = 2.dp)
                    .clip(ContinuousRoundedRectangle(10.dp))
                    .background(Color(0xFFF9F9FC)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = element.symbol,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    fontFamily = GeistMono,
                    fontSize = 20.sp,
                    color = if (isFilteredOut) Color.Gray else element.category.color,
                )
            }
        }
    }
}

// Hero Element Card in Slide Sheet (Matching Screenshot 3)
@Composable
fun HeroElementCard(
    element: ChemicalElement,
) {
    Surface(
        modifier = Modifier.size(width = 200.dp, height = 230.dp),
        shape = ContinuousRoundedRectangle(32.dp),
        color = element.category.color,
        border = BorderStroke(2.dp, element.category.color),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
        ) {
            // Top Banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${element.number}",
                    style = MaterialTheme.typography.titleLarge,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = GeistMono,
                    color = Color.White,
                )

                Text(
                    text = "${element.mass}",
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = GeistMono,
                    color = Color.White,
                )
            }

            // Inner Body Box
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp, vertical = 8.dp)
                    .clip(ContinuousRoundedRectangle(24.dp))
                    .background(Color(0xFFF9F9FC)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = element.symbol,
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Black,
                    fontFamily = GeistMono,
                    fontSize = 68.sp,
                    color = element.category.color,
                )
            }
        }
    }
}

@Composable
fun StatColumn(
    label: String,
    value: String,
    accentColor: Color,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            fontFamily = GeistMono,
            fontSize = 20.sp,
            color = MaterialTheme.appColors.textPrimary,
        )

        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = accentColor,
        )
    }
}

@Composable
fun PlaceholderCardTile(
    rangeStr: String,
    label: String,
    accentColor: Color,
) {
    Surface(
        modifier = Modifier.size(66.dp), // Square aspect ratio!
        shape = ContinuousRoundedRectangle(14.dp),
        color = accentColor.copy(alpha = 0.15f),
        border = BorderStroke(1.5.dp, accentColor),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(3.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = rangeStr,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = GeistMono,
                color = accentColor,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 7.sp,
                color = MaterialTheme.appColors.textSecondary,
            )
        }
    }
}
