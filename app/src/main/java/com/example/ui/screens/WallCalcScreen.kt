package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.DoorFront
import androidx.compose.material.icons.rounded.ViewQuilt
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.local.CalculationEntity
import com.example.data.local.ProjectEntity
import com.example.data.prefs.AppSettings
import com.example.domain.CalcResult
import com.example.domain.ConstructionCalculators
import com.example.domain.NumberFmt
import com.example.domain.PdfExporter
import com.example.domain.WallCalcInput
import com.example.domain.WallCalcOutput
import com.example.domain.defaultBlockPresets
import com.example.ui.components.ConstruyeTopBar
import com.example.ui.components.DisclaimerBanner
import com.example.ui.components.NumberInputField
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.ProjectPickerDropdown
import com.example.ui.components.ResultActionRow
import com.example.ui.components.ResultHeroBanner
import com.example.ui.components.ResultMetricRow
import com.example.ui.components.SectionCard
import com.example.ui.components.SelectableOptionChip
import com.example.ui.components.SoftDivider
import com.example.ui.components.ValidationErrorCard
import com.example.ui.components.copyToClipboard

@Composable
fun WallCalcScreen(
    settings: AppSettings,
    projects: List<ProjectEntity>,
    onBack: () -> Unit,
    onSave: (CalculationEntity) -> Unit
) {
    val context = LocalContext.current
    var wallLength by remember { mutableStateOf("4.5") }
    var wallHeight by remember { mutableStateOf("2.6") }
    var wallThicknessCm by remember { mutableStateOf(NumberFmt.format(settings.defaultBlockThicknessCm, 1)) }
    var selectedPreset by remember { mutableStateOf(defaultBlockPresets.first()) }
    var blockLenCm by remember { mutableStateOf(NumberFmt.format(settings.defaultBlockLengthCm, 1)) }
    var blockHeightCm by remember { mutableStateOf(NumberFmt.format(settings.defaultBlockHeightCm, 1)) }
    var jointCm by remember { mutableStateOf("1.5") }
    var doorW by remember { mutableStateOf("0.9") }
    var doorH by remember { mutableStateOf("2.0") }
    var doorCount by remember { mutableStateOf("1") }
    var winW by remember { mutableStateOf("1.2") }
    var winH by remember { mutableStateOf("1.0") }
    var winCount by remember { mutableStateOf("1") }
    var wasteStr by remember { mutableStateOf(NumberFmt.format(settings.defaultWastePercent, 1)) }
    var blockPrice by remember { mutableStateOf(if (settings.defaultBlockPrice > 0) NumberFmt.format(settings.defaultBlockPrice) else "") }
    var mortarM3Price by remember { mutableStateOf("") }
    var selectedProjectId by remember { mutableStateOf(projects.firstOrNull()?.id) }

    var result by remember { mutableStateOf<WallCalcOutput?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ConstruyeTopBar(
            title = "Calculadora de paredes",
            subtitle = "Área neta, bloques editables y mortero",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionCard(title = "Dimensiones de pared y bloque", icon = Icons.Rounded.ViewQuilt) {
                    ProjectPickerDropdown(projects, selectedProjectId, { selectedProjectId = it })
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumberInputField(wallLength, { wallLength = it }, "Largo pared", "m", modifier = Modifier.weight(1f))
                        NumberInputField(wallHeight, { wallHeight = it }, "Altura", "m", modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumberInputField(wallThicknessCm, { wallThicknessCm = it }, "Espesor pared", "cm", modifier = Modifier.weight(1f))
                        NumberInputField(wasteStr, { wasteStr = it }, "Desperdicio", "%", modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Tipo de bloque (siempre editable)", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        defaultBlockPresets.forEach { preset ->
                            SelectableOptionChip(
                                text = preset.name,
                                selected = selectedPreset.name == preset.name,
                                onClick = {
                                    selectedPreset = preset
                                    if (preset.name != "Personalizado") {
                                        blockLenCm = NumberFmt.format(preset.lengthCm, 1)
                                        blockHeightCm = NumberFmt.format(preset.heightCm, 1)
                                        wallThicknessCm = NumberFmt.format(preset.thicknessCm, 1)
                                    }
                                }
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumberInputField(blockLenCm, { blockLenCm = it; selectedPreset = defaultBlockPresets.last() }, "Largo bloque", "cm", modifier = Modifier.weight(1f))
                        NumberInputField(blockHeightCm, { blockHeightCm = it; selectedPreset = defaultBlockPresets.last() }, "Alto bloque", "cm", modifier = Modifier.weight(1f))
                        NumberInputField(jointCm, { jointCm = it }, "Junta", "cm", modifier = Modifier.weight(0.85f))
                    }
                }
            }

            item {
                SectionCard(title = "Puertas y ventanas", icon = Icons.Rounded.DoorFront) {
                    Text("Puertas", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumberInputField(doorW, { doorW = it }, "Ancho", "m", modifier = Modifier.weight(1f))
                        NumberInputField(doorH, { doorH = it }, "Alto", "m", modifier = Modifier.weight(1f))
                        NumberInputField(doorCount, { doorCount = it }, "Cant.", isDecimal = false, modifier = Modifier.weight(0.8f))
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Ventanas", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumberInputField(winW, { winW = it }, "Ancho", "m", modifier = Modifier.weight(1f))
                        NumberInputField(winH, { winH = it }, "Alto", "m", modifier = Modifier.weight(1f))
                        NumberInputField(winCount, { winCount = it }, "Cant.", isDecimal = false, modifier = Modifier.weight(0.8f))
                    }
                    SoftDivider()
                    Text("Precios opcionales (${settings.currency})", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumberInputField(blockPrice, { blockPrice = it }, "Bloque / u", settings.currency, modifier = Modifier.weight(1f))
                        NumberInputField(mortarM3Price, { mortarM3Price = it }, "Mortero / m³", settings.currency, modifier = Modifier.weight(1f))
                    }
                }
            }

            item {
                PrimaryActionButton(
                    text = "Calcular pared",
                    icon = Icons.Rounded.Calculate,
                    testTag = "calc_wall_button",
                    onClick = {
                        val l = NumberFmt.parsePositive(wallLength)
                        val h = NumberFmt.parsePositive(wallHeight)
                        val t = NumberFmt.parsePositive(wallThicknessCm)
                        val bl = NumberFmt.parsePositive(blockLenCm)
                        val bh = NumberFmt.parsePositive(blockHeightCm)
                        val j = NumberFmt.parsePositive(jointCm)
                        val waste = NumberFmt.parsePositive(wasteStr) ?: 0.0
                        if (l == null || h == null || t == null || bl == null || bh == null || j == null) {
                            errorMsg = "Revisa que todas las dimensiones tengan valores numéricos válidos."
                            result = null
                            return@PrimaryActionButton
                        }
                        when (
                            val res = ConstructionCalculators.calculateWall(
                                WallCalcInput(
                                    lengthM = l,
                                    heightM = h,
                                    wallThicknessCm = t,
                                    blockType = selectedPreset.name,
                                    blockLengthCm = bl,
                                    blockHeightCm = bh,
                                    jointCm = j,
                                    doorWidthM = NumberFmt.parsePositive(doorW) ?: 0.0,
                                    doorHeightM = NumberFmt.parsePositive(doorH) ?: 0.0,
                                    doorCount = doorCount.toIntOrNull() ?: 0,
                                    windowWidthM = NumberFmt.parsePositive(winW) ?: 0.0,
                                    windowHeightM = NumberFmt.parsePositive(winH) ?: 0.0,
                                    windowCount = winCount.toIntOrNull() ?: 0,
                                    wastePercent = waste,
                                    blockUnitPrice = NumberFmt.parsePositive(blockPrice) ?: 0.0,
                                    mortarM3Price = NumberFmt.parsePositive(mortarM3Price) ?: 0.0
                                )
                            )
                        ) {
                            is CalcResult.Success -> { result = res.data; errorMsg = null }
                            is CalcResult.Error -> { errorMsg = res.message; result = null }
                        }
                    }
                )
            }

            errorMsg?.let { item { ValidationErrorCard(it) } }

            result?.let { out ->
                item {
                    ResultHeroBanner(
                        label = "Bloques necesarios (con desperdicio)",
                        primaryValue = "${out.blocksWithWaste} bloques",
                        secondaryValue = "Área neta: ${NumberFmt.format(out.netAreaM2)} m² · Mortero: ${NumberFmt.format(out.mortarVolumeM3, 3)} m³"
                    )
                }
                item {
                    SectionCard(title = "Desglose completo") {
                        ResultMetricRow("Área total bruta", "${NumberFmt.format(out.grossAreaM2)} m²")
                        ResultMetricRow("Puertas", "-${NumberFmt.format(out.doorsAreaM2)} m²")
                        ResultMetricRow("Ventanas", "-${NumberFmt.format(out.windowsAreaM2)} m²")
                        ResultMetricRow("Área neta", "${NumberFmt.format(out.netAreaM2)} m²", highlight = true)
                        SoftDivider()
                        ResultMetricRow("Bloques por m²", "${NumberFmt.format(out.blocksPerM2)} u/m²")
                        ResultMetricRow("Bloques exactos", "${NumberFmt.format(out.blocksExact, 1)} u")
                        ResultMetricRow("Bloques con desp.", "${out.blocksWithWaste} u", highlight = true)
                        ResultMetricRow("Mortero estimado (pega)", "${NumberFmt.format(out.mortarVolumeM3, 3)} m³")
                        if (out.totalCost > 0) {
                            SoftDivider()
                            ResultMetricRow("Costo bloques", NumberFmt.money(out.blockCost, settings.currency))
                            ResultMetricRow("Costo mortero", NumberFmt.money(out.mortarCost, settings.currency))
                            ResultMetricRow("Total estimado", NumberFmt.money(out.totalCost, settings.currency), highlight = true)
                        }
                        Spacer(Modifier.height(12.dp))
                        val shareText = buildString {
                            appendLine("ConstruyeIA — Cálculo de pared")
                            appendLine(out.notes)
                            appendLine("Área bruta: ${out.grossAreaM2} m² | Aberturas: ${out.openingsAreaM2} m² | Neta: ${out.netAreaM2} m²")
                            appendLine("Bloques con desperdicio: ${out.blocksWithWaste} u")
                            appendLine("Mortero estimado: ${out.mortarVolumeM3} m³")
                            if (out.totalCost > 0) appendLine("Costo estimado: ${NumberFmt.money(out.totalCost, settings.currency)}")
                            appendLine("Solo referencia no estructural.")
                        }
                        ResultActionRow(
                            onSave = {
                                onSave(
                                    CalculationEntity(
                                        projectId = selectedProjectId,
                                        type = "PAREDES",
                                        title = "Pared ${wallLength}×${wallHeight} m",
                                        summary = "Neta: ${NumberFmt.format(out.netAreaM2)} m² · ${out.blocksWithWaste} bloques",
                                        details = "${out.notes}\nBruta: ${out.grossAreaM2} m², Aberturas: ${out.openingsAreaM2} m²\nMortero: ${out.mortarVolumeM3} m³",
                                        totalCost = out.totalCost,
                                        currency = settings.currency,
                                        wastePercent = NumberFmt.parsePositive(wasteStr) ?: 0.0
                                    )
                                )
                                Toast.makeText(context, "Cálculo guardado localmente", Toast.LENGTH_SHORT).show()
                            },
                            onCopy = {
                                copyToClipboard(context, "Cálculo pared", shareText)
                                Toast.makeText(context, "Resultado copiado", Toast.LENGTH_SHORT).show()
                            },
                            onShare = { PdfExporter.shareText(context, shareText, "Cálculo de pared") }
                        )
                    }
                }
            }

            item {
                DisclaimerBanner(
                    text = "Orientativo para paredes divisorias no portantes. Para muros de carga o elementos estructurales consulte a un profesional.",
                    isWarning = false
                )
            }
        }
    }
}
