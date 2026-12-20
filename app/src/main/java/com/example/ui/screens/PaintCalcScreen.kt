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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FormatPaint
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import com.example.domain.NumberFmt
import com.example.domain.PaintCalcInput
import com.example.domain.PaintCalcOutput
import com.example.domain.PdfExporter
import com.example.domain.SurfaceType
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
fun PaintCalcScreen(
    settings: AppSettings,
    projects: List<ProjectEntity>,
    onBack: () -> Unit,
    onSave: (CalculationEntity) -> Unit
) {
    val context = LocalContext.current
    val wallLengths = remember { mutableStateListOf("4.0", "3.5", "4.0", "3.5") }
    var wallHeight by remember { mutableStateOf("2.6") }
    var openingsArea by remember { mutableStateOf("3.0") }
    var coverage by remember { mutableStateOf("9.0") }
    var coats by remember { mutableStateOf("2") }
    var surfaceType by remember { mutableStateOf(SurfaceType.LISA) }
    var wasteStr by remember { mutableStateOf(NumberFmt.format(settings.defaultWastePercent, 1)) }
    var pricePerLiter by remember { mutableStateOf(if (settings.defaultPaintLiterPrice > 0) NumberFmt.format(settings.defaultPaintLiterPrice) else "") }
    var selectedProjectId by remember { mutableStateOf(projects.firstOrNull()?.id) }

    var result by remember { mutableStateOf<PaintCalcOutput?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ConstruyeTopBar(
            title = "Calculadora de pintura",
            subtitle = "Paredes, aberturas, manos y rendimiento",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionCard(title = "Largo de cada pared", icon = Icons.Rounded.FormatPaint) {
                    ProjectPickerDropdown(projects, selectedProjectId, { selectedProjectId = it })
                    Spacer(Modifier.height(10.dp))
                    wallLengths.forEachIndexed { index, value ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            NumberInputField(
                                value = value,
                                onValueChange = { wallLengths[index] = it },
                                label = "Pared ${index + 1}",
                                suffix = "m",
                                modifier = Modifier.weight(1f)
                            )
                            if (wallLengths.size > 1) {
                                IconButton(onClick = { wallLengths.removeAt(index) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Quitar pared")
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                    }
                    OutlinedButton(
                        onClick = { wallLengths.add("3.0") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Añadir otra pared")
                    }
                    SoftDivider()
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumberInputField(wallHeight, { wallHeight = it }, "Altura", "m", modifier = Modifier.weight(1f))
                        NumberInputField(openingsArea, { openingsArea = it }, "Puertas/vent.", "m²", modifier = Modifier.weight(1f))
                    }
                }
            }

            item {
                SectionCard(title = "Rendimiento y superficie") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumberInputField(coverage, { coverage = it }, "Rendimiento", "m²/L", modifier = Modifier.weight(1f))
                        NumberInputField(coats, { coats = it }, "Manos", isDecimal = false, modifier = Modifier.weight(0.75f))
                        NumberInputField(wasteStr, { wasteStr = it }, "Desp.", "%", modifier = Modifier.weight(0.75f))
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Tipo de superficie", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    SurfaceType.entries.forEach { st ->
                        SelectableOptionChip(
                            text = st.label,
                            selected = surfaceType == st,
                            onClick = { surfaceType = st },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(6.dp))
                    }
                    Text(
                        surfaceType.tip,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    NumberInputField(pricePerLiter, { pricePerLiter = it }, "Precio por litro (opcional)", settings.currency)
                }
            }

            item {
                PrimaryActionButton(
                    text = "Calcular pintura",
                    icon = Icons.Rounded.Calculate,
                    testTag = "calc_paint_button",
                    onClick = {
                        val lengths = wallLengths.mapNotNull { NumberFmt.parsePositive(it) }
                        val h = NumberFmt.parsePositive(wallHeight)
                        val cov = NumberFmt.parsePositive(coverage)
                        val numCoats = coats.toIntOrNull() ?: 0
                        if (h == null || cov == null) {
                            errorMsg = "Revisa altura y rendimiento por litro."
                            result = null
                            return@PrimaryActionButton
                        }
                        when (
                            val res = ConstructionCalculators.calculatePaint(
                                PaintCalcInput(
                                    wallLengthsM = lengths,
                                    wallHeightM = h,
                                    openingsAreaM2 = NumberFmt.parsePositive(openingsArea) ?: 0.0,
                                    coverageM2PerLiter = cov,
                                    coats = numCoats,
                                    surfaceType = surfaceType,
                                    wastePercent = NumberFmt.parsePositive(wasteStr) ?: 0.0,
                                    pricePerLiter = NumberFmt.parsePositive(pricePerLiter) ?: 0.0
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
                        label = "Pintura estimada (con desperdicio)",
                        primaryValue = "${NumberFmt.format(out.litersWithWaste)} L",
                        secondaryValue = "≈ ${NumberFmt.format(out.gallonsApprox, 2)} galones · Área neta: ${NumberFmt.format(out.netAreaM2)} m²"
                    )
                }
                item {
                    SectionCard(title = "Desglose") {
                        ResultMetricRow("Área bruta", "${NumberFmt.format(out.grossAreaM2)} m²")
                        ResultMetricRow("Aberturas descontadas", "-${NumberFmt.format(out.openingsAreaM2)} m²")
                        ResultMetricRow("Superficie neta", "${NumberFmt.format(out.netAreaM2)} m²")
                        ResultMetricRow("Superficie total (${coats} manos)", "${NumberFmt.format(out.totalPaintAreaM2)} m²")
                        ResultMetricRow("Litros exactos", "${NumberFmt.format(out.litersExact)} L")
                        ResultMetricRow("Litros recomendados", "${NumberFmt.format(out.litersWithWaste)} L", highlight = true)
                        if (out.totalCost > 0) {
                            SoftDivider()
                            ResultMetricRow("Costo total estimado", NumberFmt.money(out.totalCost, settings.currency), highlight = true)
                        }
                        Spacer(Modifier.height(12.dp))
                        val shareText = "ConstruyeIA — Pintura\nSuperficie neta: ${out.netAreaM2} m² (${coats} manos, ${surfaceType.label})\nLitros aprox.: ${out.litersWithWaste} L (~${out.gallonsApprox} gal)\n" +
                            if (out.totalCost > 0) "Costo estimado: ${NumberFmt.money(out.totalCost, settings.currency)}" else ""
                        ResultActionRow(
                            onSave = {
                                onSave(
                                    CalculationEntity(
                                        projectId = selectedProjectId,
                                        type = "PINTURA",
                                        title = "Pintura (${wallLengths.size} paredes)",
                                        summary = "${out.netAreaM2} m² · ${out.litersWithWaste} L",
                                        details = "Manos: $coats, ${surfaceType.label}\n≈ ${out.gallonsApprox} galones",
                                        totalCost = out.totalCost,
                                        currency = settings.currency,
                                        wastePercent = NumberFmt.parsePositive(wasteStr) ?: 0.0
                                    )
                                )
                                Toast.makeText(context, "Cálculo guardado localmente", Toast.LENGTH_SHORT).show()
                            },
                            onCopy = {
                                copyToClipboard(context, "Cálculo pintura", shareText)
                                Toast.makeText(context, "Resultado copiado", Toast.LENGTH_SHORT).show()
                            },
                            onShare = { PdfExporter.shareText(context, shareText, "Cálculo de pintura") }
                        )
                    }
                }
            }

            item { DisclaimerBanner() }
        }
    }
}
