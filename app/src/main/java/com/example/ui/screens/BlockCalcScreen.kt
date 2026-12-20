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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.ViewModule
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
import com.example.domain.BlockCalcInput
import com.example.domain.BlockCalcOutput
import com.example.domain.CalcResult
import com.example.domain.ConstructionCalculators
import com.example.domain.NumberFmt
import com.example.domain.PdfExporter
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
fun BlockCalcScreen(
    settings: AppSettings,
    projects: List<ProjectEntity>,
    onBack: () -> Unit,
    onSave: (CalculationEntity) -> Unit
) {
    val context = LocalContext.current
    var areaStr by remember { mutableStateOf("12.0") }
    var selectedPreset by remember { mutableStateOf(defaultBlockPresets.first()) }
    var lenCm by remember { mutableStateOf(NumberFmt.format(settings.defaultBlockLengthCm, 1)) }
    var heightCm by remember { mutableStateOf(NumberFmt.format(settings.defaultBlockHeightCm, 1)) }
    var thickCm by remember { mutableStateOf(NumberFmt.format(settings.defaultBlockThicknessCm, 1)) }
    var jointCm by remember { mutableStateOf("1.5") }
    var wasteStr by remember { mutableStateOf(NumberFmt.format(settings.defaultWastePercent, 1)) }
    var unitPrice by remember { mutableStateOf(if (settings.defaultBlockPrice > 0) NumberFmt.format(settings.defaultBlockPrice) else "") }
    var unitWeightKg by remember { mutableStateOf("14") }
    var selectedProjectId by remember { mutableStateOf(projects.firstOrNull()?.id) }

    var result by remember { mutableStateOf<BlockCalcOutput?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ConstruyeTopBar(
            title = "Calculadora de bloques",
            subtitle = "Rendimiento por m², mortero y peso aproximado",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionCard(title = "Formato de bloque y área", icon = Icons.Rounded.ViewModule) {
                    ProjectPickerDropdown(projects, selectedProjectId, { selectedProjectId = it })
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumberInputField(areaStr, { areaStr = it }, "Área neta", "m²", modifier = Modifier.weight(1f))
                        NumberInputField(wasteStr, { wasteStr = it }, "Desperdicio", "%", modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Presets (siempre editables)", style = MaterialTheme.typography.labelLarge)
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
                                        lenCm = NumberFmt.format(preset.lengthCm, 1)
                                        heightCm = NumberFmt.format(preset.heightCm, 1)
                                        thickCm = NumberFmt.format(preset.thicknessCm, 1)
                                    }
                                }
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumberInputField(lenCm, { lenCm = it; selectedPreset = defaultBlockPresets.last() }, "Largo", "cm", modifier = Modifier.weight(1f))
                        NumberInputField(heightCm, { heightCm = it; selectedPreset = defaultBlockPresets.last() }, "Alto", "cm", modifier = Modifier.weight(1f))
                        NumberInputField(thickCm, { thickCm = it; selectedPreset = defaultBlockPresets.last() }, "Espesor", "cm", modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumberInputField(jointCm, { jointCm = it }, "Junta", "cm", modifier = Modifier.weight(1f))
                        NumberInputField(unitWeightKg, { unitWeightKg = it }, "Peso / bloque", "kg", modifier = Modifier.weight(1f))
                        NumberInputField(unitPrice, { unitPrice = it }, "Precio / u", settings.currency, modifier = Modifier.weight(1f))
                    }
                }
            }

            item {
                PrimaryActionButton(
                    text = "Calcular bloques",
                    icon = Icons.Rounded.Calculate,
                    testTag = "calc_blocks_button",
                    onClick = {
                        val area = NumberFmt.parsePositive(areaStr)
                        val l = NumberFmt.parsePositive(lenCm)
                        val h = NumberFmt.parsePositive(heightCm)
                        val t = NumberFmt.parsePositive(thickCm)
                        val j = NumberFmt.parsePositive(jointCm)
                        if (area == null || l == null || h == null || t == null || j == null) {
                            errorMsg = "Revisa que área y dimensiones tengan valores numéricos válidos."
                            result = null
                            return@PrimaryActionButton
                        }
                        when (
                            val res = ConstructionCalculators.calculateBlocks(
                                BlockCalcInput(
                                    areaM2 = area,
                                    blockLengthCm = l,
                                    blockHeightCm = h,
                                    blockThicknessCm = t,
                                    jointCm = j,
                                    wastePercent = NumberFmt.parsePositive(wasteStr) ?: 0.0,
                                    unitPrice = NumberFmt.parsePositive(unitPrice) ?: 0.0,
                                    unitWeightKg = NumberFmt.parsePositive(unitWeightKg) ?: 0.0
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
                        label = "Total de bloques recomendados",
                        primaryValue = "${out.blocksWithWaste} bloques",
                        secondaryValue = "${NumberFmt.format(out.blocksPerM2)} u/m² · Mortero aprox.: ${NumberFmt.format(out.totalMortarLiters, 1)} L"
                    )
                }
                item {
                    SectionCard(title = "Ficha de resultado") {
                        ResultMetricRow("Área neta", "${NumberFmt.format(out.areaM2)} m²")
                        ResultMetricRow("Área efectiva por bloque", "${NumberFmt.format(out.effectiveUnitAreaM2, 3)} m²")
                        ResultMetricRow("Bloques por m²", "${NumberFmt.format(out.blocksPerM2)} u/m²")
                        ResultMetricRow("Bloques netos", "${NumberFmt.format(out.blocksNet, 1)} u")
                        ResultMetricRow("Bloques con desperdicio", "${out.blocksWithWaste} u", highlight = true)
                        ResultMetricRow("Mortero por m²", "${NumberFmt.format(out.mortarPerM2Liters, 1)} L/m²")
                        ResultMetricRow("Mortero total estimado", "${NumberFmt.format(out.totalMortarLiters, 1)} L")
                        if (out.totalWeightKg > 0) {
                            ResultMetricRow("Peso aproximado carga", "${NumberFmt.format(out.totalWeightKg, 0)} kg")
                        }
                        if (out.totalCost > 0) {
                            SoftDivider()
                            ResultMetricRow("Costo total bloques", NumberFmt.money(out.totalCost, settings.currency), highlight = true)
                        }
                        Spacer(Modifier.height(12.dp))
                        val shareText = "ConstruyeIA — Bloques (${lenCm}×${heightCm}×${thickCm} cm)\nÁrea: ${out.areaM2} m²\nRendimiento: ${out.blocksPerM2} u/m²\nBloques c/desp.: ${out.blocksWithWaste} u\nMortero: ${out.totalMortarLiters} L aprox."
                        ResultActionRow(
                            onSave = {
                                onSave(
                                    CalculationEntity(
                                        projectId = selectedProjectId,
                                        type = "BLOQUES",
                                        title = "Bloques ${lenCm}×${heightCm} (${areaStr} m²)",
                                        summary = "${out.blocksWithWaste} bloques · ${out.blocksPerM2} u/m²",
                                        details = "Mortero aprox.: ${out.totalMortarLiters} L · Peso: ${out.totalWeightKg} kg",
                                        totalCost = out.totalCost,
                                        currency = settings.currency,
                                        wastePercent = NumberFmt.parsePositive(wasteStr) ?: 0.0
                                    )
                                )
                                Toast.makeText(context, "Cálculo guardado localmente", Toast.LENGTH_SHORT).show()
                            },
                            onCopy = {
                                copyToClipboard(context, "Cálculo bloques", shareText)
                                Toast.makeText(context, "Resultado copiado", Toast.LENGTH_SHORT).show()
                            },
                            onShare = { PdfExporter.shareText(context, shareText, "Cálculo de bloques") }
                        )
                    }
                }
            }

            item { DisclaimerBanner() }
        }
    }
}
