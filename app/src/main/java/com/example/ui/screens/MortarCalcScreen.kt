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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.WaterDrop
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
import com.example.domain.MortarCalcInput
import com.example.domain.MortarCalcOutput
import com.example.domain.MortarWorkType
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
fun MortarCalcScreen(
    settings: AppSettings,
    projects: List<ProjectEntity>,
    onBack: () -> Unit,
    onSave: (CalculationEntity) -> Unit
) {
    val context = LocalContext.current
    var volumeStr by remember { mutableStateOf("0.5") }
    var workType by remember { mutableStateOf(MortarWorkType.PEGA_TABIQUE) }
    var cementParts by remember { mutableStateOf("1") }
    var sandParts by remember { mutableStateOf("5") }
    var wasteStr by remember { mutableStateOf(NumberFmt.format(settings.defaultWastePercent, 1)) }
    var cementPrice by remember { mutableStateOf(if (settings.defaultCementBagPrice > 0) NumberFmt.format(settings.defaultCementBagPrice) else "") }
    var sandPrice by remember { mutableStateOf(if (settings.defaultSandM3Price > 0) NumberFmt.format(settings.defaultSandM3Price) else "") }
    var selectedProjectId by remember { mutableStateOf(projects.firstOrNull()?.id) }

    var result by remember { mutableStateOf<MortarCalcOutput?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ConstruyeTopBar(
            title = "Calculadora de mortero",
            subtitle = "Pega de tabiques y repellos (no estructural)",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                DisclaimerBanner(
                    text = "Atención: Estas dosificaciones son orientativas únicamente para trabajos no estructurales (pega de tabiques y repellos). No utilizar para cimentaciones, columnas, vigas ni losas estructurales.",
                    isWarning = true
                )
            }
            item {
                SectionCard(title = "Tipo de trabajo y dosificación", icon = Icons.Rounded.WaterDrop) {
                    ProjectPickerDropdown(projects, selectedProjectId, { selectedProjectId = it })
                    Spacer(Modifier.height(10.dp))
                    MortarWorkType.entries.forEach { wt ->
                        SelectableOptionChip(
                            text = wt.label,
                            selected = workType == wt,
                            onClick = {
                                workType = wt
                                cementParts = NumberFmt.format(wt.defaultCementParts, 1)
                                sandParts = NumberFmt.format(wt.defaultSandParts, 1)
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(6.dp))
                    }
                    Text(
                        workType.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumberInputField(volumeStr, { volumeStr = it }, "Volumen req.", "m³", modifier = Modifier.weight(1f))
                        NumberInputField(wasteStr, { wasteStr = it }, "Desperdicio", "%", modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Proporción configurable (Cemento : Arena)", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumberInputField(cementParts, { cementParts = it; workType = MortarWorkType.PERSONALIZADA }, "Partes cemento", "p", modifier = Modifier.weight(1f))
                        NumberInputField(sandParts, { sandParts = it; workType = MortarWorkType.PERSONALIZADA }, "Partes arena", "p", modifier = Modifier.weight(1f))
                    }
                }
            }

            item {
                SectionCard(title = "Precios opcionales (${settings.currency})") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumberInputField(cementPrice, { cementPrice = it }, "Bolsa cemento", settings.currency, modifier = Modifier.weight(1f))
                        NumberInputField(sandPrice, { sandPrice = it }, "Arena / m³", settings.currency, modifier = Modifier.weight(1f))
                    }
                }
            }

            item {
                PrimaryActionButton(
                    text = "Calcular mortero",
                    icon = Icons.Rounded.Calculate,
                    testTag = "calc_mortar_button",
                    onClick = {
                        val v = NumberFmt.parsePositive(volumeStr)
                        val cp = NumberFmt.parsePositive(cementParts)
                        val sp = NumberFmt.parsePositive(sandParts)
                        if (v == null || cp == null || sp == null) {
                            errorMsg = "Introduce valores numéricos válidos para volumen y proporción."
                            result = null
                            return@PrimaryActionButton
                        }
                        when (
                            val res = ConstructionCalculators.calculateMortar(
                                MortarCalcInput(
                                    volumeM3 = v,
                                    workType = workType,
                                    cementParts = cp,
                                    sandParts = sp,
                                    wastePercent = NumberFmt.parsePositive(wasteStr) ?: 0.0,
                                    cementBagPrice = NumberFmt.parsePositive(cementPrice) ?: 0.0,
                                    sandM3Price = NumberFmt.parsePositive(sandPrice) ?: 0.0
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
                        label = "Estimación mezcla ${out.ratioLabel}",
                        primaryValue = "${out.cementBagsRounded} bolsas · ${NumberFmt.format(out.sandM3, 2)} m³ arena",
                        secondaryValue = "Agua orientativa: ~${NumberFmt.format(out.waterLitersApprox, 0)} L · Vol. c/desp.: ${out.volumeWithWasteM3} m³"
                    )
                }
                item {
                    SectionCard(title = "Desglose") {
                        ResultMetricRow("Volumen base", "${NumberFmt.format(out.baseVolumeM3, 3)} m³")
                        ResultMetricRow("Volumen con desperdicio", "${NumberFmt.format(out.volumeWithWasteM3, 3)} m³")
                        ResultMetricRow("Cemento exacto / redondeado", "${NumberFmt.format(out.cementBagsExact, 2)} → ${out.cementBagsRounded} bolsas", highlight = true)
                        ResultMetricRow("Arena aproximada", "${NumberFmt.format(out.sandM3, 3)} m³", highlight = true)
                        ResultMetricRow("Agua (orientativa)", "~${NumberFmt.format(out.waterLitersApprox, 0)} L")
                        if (out.totalCost > 0) {
                            SoftDivider()
                            ResultMetricRow("Costo cemento", NumberFmt.money(out.cementCost, settings.currency))
                            ResultMetricRow("Costo arena", NumberFmt.money(out.sandCost, settings.currency))
                            ResultMetricRow("Total estimado", NumberFmt.money(out.totalCost, settings.currency), highlight = true)
                        }
                        Spacer(Modifier.height(12.dp))
                        val shareText = "ConstruyeIA — Mortero (${out.ratioLabel})\nTrabajo: ${workType.label}\nVolumen c/desp.: ${out.volumeWithWasteM3} m³\nCemento: ${out.cementBagsRounded} bolsas aprox.\nArena: ${NumberFmt.format(out.sandM3, 2)} m³\nAgua orientativa: ~${NumberFmt.format(out.waterLitersApprox, 0)} L\nSolo uso no estructural."
                        ResultActionRow(
                            onSave = {
                                onSave(
                                    CalculationEntity(
                                        projectId = selectedProjectId,
                                        type = "MORTERO",
                                        title = "Mortero ${out.ratioLabel} (${volumeStr} m³)",
                                        summary = "${out.cementBagsRounded} bolsas cemento · ${NumberFmt.format(out.sandM3, 2)} m³ arena",
                                        details = "${workType.label}\nAgua orientativa: ~${NumberFmt.format(out.waterLitersApprox, 0)} L",
                                        totalCost = out.totalCost,
                                        currency = settings.currency,
                                        wastePercent = NumberFmt.parsePositive(wasteStr) ?: 0.0
                                    )
                                )
                                Toast.makeText(context, "Cálculo guardado localmente", Toast.LENGTH_SHORT).show()
                            },
                            onCopy = {
                                copyToClipboard(context, "Cálculo mortero", shareText)
                                Toast.makeText(context, "Resultado copiado", Toast.LENGTH_SHORT).show()
                            },
                            onShare = { PdfExporter.shareText(context, shareText, "Cálculo de mortero") }
                        )
                    }
                }
            }
        }
    }
}
