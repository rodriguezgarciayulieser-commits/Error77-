package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.local.CalculationEntity
import com.example.data.local.ProjectEntity
import com.example.data.prefs.AppSettings
import com.example.domain.CalcResult
import com.example.domain.ConstructionCalculators
import com.example.domain.GeneralWorkType
import com.example.domain.LengthUnit
import com.example.domain.MaterialCalcInput
import com.example.domain.MaterialCalcOutput
import com.example.domain.NumberFmt
import com.example.domain.PdfExporter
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
fun MaterialsCalcScreen(
    settings: AppSettings,
    projects: List<ProjectEntity>,
    onBack: () -> Unit,
    onSave: (CalculationEntity) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("Estimación de materiales") }
    var lengthStr by remember { mutableStateOf("4.0") }
    var widthStr by remember { mutableStateOf("3.0") }
    var heightStr by remember { mutableStateOf("0.08") }
    var unit by remember { mutableStateOf(if (settings.defaultUnit == "cm") LengthUnit.CENTIMETERS else LengthUnit.METERS) }
    var workType by remember { mutableStateOf(GeneralWorkType.PISO_RUSTICO) }
    var wasteStr by remember { mutableStateOf(NumberFmt.format(settings.defaultWastePercent, 1)) }
    var includeCement by remember { mutableStateOf(true) }
    var includeSand by remember { mutableStateOf(true) }
    var includeBlocks by remember { mutableStateOf(false) }
    var includePaint by remember { mutableStateOf(false) }
    var cementPrice by remember { mutableStateOf(if (settings.defaultCementBagPrice > 0) NumberFmt.format(settings.defaultCementBagPrice) else "") }
    var sandPrice by remember { mutableStateOf(if (settings.defaultSandM3Price > 0) NumberFmt.format(settings.defaultSandM3Price) else "") }
    var blockPrice by remember { mutableStateOf(if (settings.defaultBlockPrice > 0) NumberFmt.format(settings.defaultBlockPrice) else "") }
    var paintPrice by remember { mutableStateOf(if (settings.defaultPaintLiterPrice > 0) NumberFmt.format(settings.defaultPaintLiterPrice) else "") }
    var selectedProjectId by remember { mutableStateOf(projects.firstOrNull()?.id) }

    var result by remember { mutableStateOf<MaterialCalcOutput?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ConstruyeTopBar(
            title = "Calculadora de materiales",
            subtitle = "Superficie, volumen y cantidades básicas",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionCard(title = "Datos de la obra", icon = Icons.Rounded.Straighten) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Nombre del cálculo / proyecto") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    ProjectPickerDropdown(
                        projects = projects,
                        selectedProjectId = selectedProjectId,
                        onSelect = { selectedProjectId = it }
                    )
                    Spacer(Modifier.height(12.dp))
                    Text("Unidad de medida", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LengthUnit.entries.forEach { u ->
                            SelectableOptionChip(
                                text = u.label,
                                selected = unit == u,
                                onClick = { unit = u },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumberInputField(lengthStr, { lengthStr = it }, "Largo", unit.symbol, modifier = Modifier.weight(1f))
                        NumberInputField(widthStr, { widthStr = it }, "Ancho", unit.symbol, modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumberInputField(heightStr, { heightStr = it }, "Alto / espesor", unit.symbol, modifier = Modifier.weight(1f))
                        NumberInputField(wasteStr, { wasteStr = it }, "Desperdicio", "%", modifier = Modifier.weight(1f))
                    }
                }
            }

            item {
                SectionCard(title = "Tipo de obra", icon = Icons.Rounded.Inventory2) {
                    GeneralWorkType.entries.forEach { wt ->
                        SelectableOptionChip(
                            text = wt.label,
                            selected = workType == wt,
                            onClick = {
                                workType = wt
                                when (wt) {
                                    GeneralWorkType.PARED_LIVIANA -> { includeBlocks = true; includeCement = true; includeSand = true }
                                    GeneralWorkType.PISO_RUSTICO, GeneralWorkType.REPELIO -> { includeCement = true; includeSand = true }
                                    GeneralWorkType.ALMACENAMIENTO -> Unit
                                }
                            },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
                        )
                    }
                    Text(
                        workType.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    SoftDivider()
                    Text("Materiales deseados", style = MaterialTheme.typography.labelLarge)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = includeCement, onCheckedChange = { includeCement = it })
                        Text("Cemento", modifier = Modifier.weight(1f))
                        Checkbox(checked = includeSand, onCheckedChange = { includeSand = it })
                        Text("Arena", modifier = Modifier.weight(1f))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = includeBlocks, onCheckedChange = { includeBlocks = it })
                        Text("Bloques", modifier = Modifier.weight(1f))
                        Checkbox(checked = includePaint, onCheckedChange = { includePaint = it })
                        Text("Pintura", modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("Precios opcionales (${settings.currency})", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (includeCement) NumberInputField(cementPrice, { cementPrice = it }, "Bolsa cemento", settings.currency, modifier = Modifier.weight(1f))
                        if (includeSand) NumberInputField(sandPrice, { sandPrice = it }, "Arena / m³", settings.currency, modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (includeBlocks) NumberInputField(blockPrice, { blockPrice = it }, "Bloque / u", settings.currency, modifier = Modifier.weight(1f))
                        if (includePaint) NumberInputField(paintPrice, { paintPrice = it }, "Pintura / L", settings.currency, modifier = Modifier.weight(1f))
                    }
                }
            }

            item {
                PrimaryActionButton(
                    text = "Calcular materiales",
                    icon = Icons.Rounded.Calculate,
                    testTag = "calc_materials_button",
                    onClick = {
                        val l = NumberFmt.parsePositive(lengthStr)
                        val w = NumberFmt.parsePositive(widthStr)
                        val h = NumberFmt.parsePositive(heightStr)
                        val waste = NumberFmt.parsePositive(wasteStr) ?: 0.0
                        if (l == null || w == null || h == null) {
                            errorMsg = "Revisa que largo, ancho y alto/espesor tengan números válidos."
                            result = null
                            return@PrimaryActionButton
                        }
                        when (
                            val res = ConstructionCalculators.calculateGeneralMaterials(
                                MaterialCalcInput(
                                    projectName = title,
                                    lengthRaw = l,
                                    widthRaw = w,
                                    heightOrThicknessRaw = h,
                                    unit = unit,
                                    workType = workType,
                                    wastePercent = waste,
                                    includeCement = includeCement,
                                    includeSand = includeSand,
                                    includeBlocks = includeBlocks,
                                    includePaint = includePaint,
                                    cementBagPrice = NumberFmt.parsePositive(cementPrice) ?: 0.0,
                                    sandM3Price = NumberFmt.parsePositive(sandPrice) ?: 0.0,
                                    blockPrice = NumberFmt.parsePositive(blockPrice) ?: 0.0,
                                    paintLiterPrice = NumberFmt.parsePositive(paintPrice) ?: 0.0
                                )
                            )
                        ) {
                            is CalcResult.Success -> {
                                result = res.data
                                errorMsg = null
                            }
                            is CalcResult.Error -> {
                                errorMsg = res.message
                                result = null
                            }
                        }
                    }
                )
            }

            errorMsg?.let { msg -> item { ValidationErrorCard(msg) } }

            result?.let { out ->
                item {
                    ResultHeroBanner(
                        label = "Superficie y volumen",
                        primaryValue = "${NumberFmt.format(out.surfaceM2)} m²  ·  ${NumberFmt.format(out.volumeM3, 3)} m³",
                        secondaryValue = "Con ${NumberFmt.format(out.wastePercent, 1)}% desp.: ${NumberFmt.format(out.surfaceWithWasteM2)} m² / ${NumberFmt.format(out.volumeWithWasteM3, 3)} m³"
                    )
                }
                item {
                    SectionCard(title = "Cantidades aproximadas") {
                        out.lines.forEach { line ->
                            ResultMetricRow(
                                label = "${line.name}${if (line.cost > 0) " (${NumberFmt.money(line.cost, settings.currency)})" else ""}",
                                value = "${line.quantityText} ${line.unit}"
                            )
                        }
                        if (out.totalCost > 0) {
                            SoftDivider()
                            ResultMetricRow("Costo total estimado", NumberFmt.money(out.totalCost, settings.currency), highlight = true)
                        }
                        Spacer(Modifier.height(12.dp))
                        val shareText = buildString {
                            appendLine("ConstruyeIA — $title")
                            appendLine("Tipo: ${workType.label}")
                            appendLine("Superficie: ${NumberFmt.format(out.surfaceM2)} m² | Volumen: ${NumberFmt.format(out.volumeM3, 3)} m³")
                            out.lines.forEach { appendLine("• ${it.name}: ${it.quantityText} ${it.unit}") }
                            if (out.totalCost > 0) appendLine("Costo estimado: ${NumberFmt.money(out.totalCost, settings.currency)}")
                            appendLine("Estimación orientativa (offline).")
                        }
                        ResultActionRow(
                            onSave = {
                                onSave(
                                    CalculationEntity(
                                        projectId = selectedProjectId,
                                        type = "MATERIALES",
                                        title = title.ifBlank { "Materiales" },
                                        summary = "${NumberFmt.format(out.surfaceM2)} m² · ${NumberFmt.format(out.volumeM3, 3)} m³",
                                        details = out.lines.joinToString("\n") { "${it.name}: ${it.quantityText} ${it.unit}" },
                                        totalCost = out.totalCost,
                                        currency = settings.currency,
                                        wastePercent = out.wastePercent
                                    )
                                )
                                Toast.makeText(context, "Cálculo guardado localmente", Toast.LENGTH_SHORT).show()
                            },
                            onCopy = {
                                copyToClipboard(context, title, shareText)
                                Toast.makeText(context, "Resultado copiado", Toast.LENGTH_SHORT).show()
                            },
                            onShare = { PdfExporter.shareText(context, shareText, title) }
                        )
                    }
                }
            }

            item {
                DisclaimerBanner(
                    text = "Estimación orientativa. No emplear para cálculos estructurales (cimentaciones, columnas, vigas, losas o muros portantes)."
                )
            }
        }
    }
}
