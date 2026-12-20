package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.GridOn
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
import com.example.domain.FloorCalcInput
import com.example.domain.FloorCalcOutput
import com.example.domain.NumberFmt
import com.example.domain.PdfExporter
import com.example.domain.TilePriceMode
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
fun FloorCalcScreen(
    settings: AppSettings,
    projects: List<ProjectEntity>,
    onBack: () -> Unit,
    onSave: (CalculationEntity) -> Unit
) {
    val context = LocalContext.current
    var roomLength by remember { mutableStateOf("4.0") }
    var roomWidth by remember { mutableStateOf("3.5") }
    var tileLenCm by remember { mutableStateOf("40") }
    var tileWidthCm by remember { mutableStateOf("40") }
    var jointMm by remember { mutableStateOf("3") }
    var wasteStr by remember { mutableStateOf(NumberFmt.format(settings.defaultWastePercent, 1)) }
    var priceMode by remember { mutableStateOf(TilePriceMode.PER_UNIT) }
    var tilePrice by remember { mutableStateOf(if (settings.defaultTilePrice > 0) NumberFmt.format(settings.defaultTilePrice) else "") }
    var extraCost by remember { mutableStateOf("") }
    var selectedProjectId by remember { mutableStateOf(projects.firstOrNull()?.id) }

    var result by remember { mutableStateOf<FloorCalcOutput?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ConstruyeTopBar(
            title = "Calculadora de pisos",
            subtitle = "Losas, desperdicio, pegamento y costo",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionCard(title = "Medidas de habitación y losa", icon = Icons.Rounded.GridOn) {
                    ProjectPickerDropdown(projects, selectedProjectId, { selectedProjectId = it })
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumberInputField(roomLength, { roomLength = it }, "Largo hab.", "m", modifier = Modifier.weight(1f))
                        NumberInputField(roomWidth, { roomWidth = it }, "Ancho hab.", "m", modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Tamaños rápidos", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("30" to "30", "40" to "40", "60" to "60").forEach { (l, w) ->
                            SelectableOptionChip(
                                text = "${l}×${w} cm",
                                selected = tileLenCm == l && tileWidthCm == w,
                                onClick = { tileLenCm = l; tileWidthCm = w },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumberInputField(tileLenCm, { tileLenCm = it }, "Largo losa", "cm", modifier = Modifier.weight(1f))
                        NumberInputField(tileWidthCm, { tileWidthCm = it }, "Ancho losa", "cm", modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumberInputField(jointMm, { jointMm = it }, "Junta", "mm", modifier = Modifier.weight(1f))
                        NumberInputField(wasteStr, { wasteStr = it }, "Desperdicio", "%", modifier = Modifier.weight(1f))
                    }
                }
            }

            item {
                SectionCard(title = "Precio y material adicional") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TilePriceMode.entries.forEach { mode ->
                            SelectableOptionChip(
                                text = mode.label,
                                selected = priceMode == mode,
                                onClick = { priceMode = mode },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumberInputField(tilePrice, { tilePrice = it }, if (priceMode == TilePriceMode.PER_UNIT) "Precio / losa" else "Precio / m²", settings.currency, modifier = Modifier.weight(1f))
                        NumberInputField(extraCost, { extraCost = it }, "Adicional (cola, etc.)", settings.currency, modifier = Modifier.weight(1f))
                    }
                }
            }

            item {
                PrimaryActionButton(
                    text = "Calcular pisos",
                    icon = Icons.Rounded.Calculate,
                    testTag = "calc_floor_button",
                    onClick = {
                        val rl = NumberFmt.parsePositive(roomLength)
                        val rw = NumberFmt.parsePositive(roomWidth)
                        val tl = NumberFmt.parsePositive(tileLenCm)
                        val tw = NumberFmt.parsePositive(tileWidthCm)
                        val j = NumberFmt.parsePositive(jointMm) ?: 3.0
                        val waste = NumberFmt.parsePositive(wasteStr) ?: 0.0
                        if (rl == null || rw == null || tl == null || tw == null) {
                            errorMsg = "Introduce valores numéricos válidos para habitación y losas."
                            result = null
                            return@PrimaryActionButton
                        }
                        when (
                            val res = ConstructionCalculators.calculateFloor(
                                FloorCalcInput(
                                    roomLengthM = rl,
                                    roomWidthM = rw,
                                    tileLengthCm = tl,
                                    tileWidthCm = tw,
                                    jointMm = j,
                                    wastePercent = waste,
                                    priceMode = priceMode,
                                    tilePrice = NumberFmt.parsePositive(tilePrice) ?: 0.0,
                                    extraMaterialCost = NumberFmt.parsePositive(extraCost) ?: 0.0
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
                        label = "Losas necesarias (con desperdicio)",
                        primaryValue = "${out.tilesWithWaste} losas",
                        secondaryValue = "Superficie: ${NumberFmt.format(out.areaM2)} m² · Pegamento aprox.: ${out.estimatedAdhesiveBags} bolsas (25 kg)"
                    )
                }
                item {
                    SectionCard(title = "Resultados") {
                        ResultMetricRow("Área neta", "${NumberFmt.format(out.areaM2)} m²")
                        ResultMetricRow("Área con desperdicio", "${NumberFmt.format(out.areaWithWasteM2)} m²")
                        ResultMetricRow("Área por losa (c/junta)", "${NumberFmt.format(out.singleTileAreaM2, 3)} m²")
                        ResultMetricRow("Losas exactas", "${NumberFmt.format(out.tilesExact, 1)} u")
                        ResultMetricRow("Losas a comprar", "${out.tilesWithWaste} u", highlight = true)
                        ResultMetricRow("Pegamento aprox. (4.5 kg/m²)", "${out.estimatedAdhesiveBags} bolsas 25 kg")
                        if (out.totalCost > 0) {
                            SoftDivider()
                            ResultMetricRow("Costo losas", NumberFmt.money(out.tileCost, settings.currency))
                            if (out.extraCost > 0) ResultMetricRow("Material adicional", NumberFmt.money(out.extraCost, settings.currency))
                            ResultMetricRow("Total estimado", NumberFmt.money(out.totalCost, settings.currency), highlight = true)
                        }
                        Spacer(Modifier.height(12.dp))
                        val shareText = "ConstruyeIA — Piso ${roomLength}×${roomWidth} m\nSuperficie: ${out.areaM2} m²\nLosas (${tileLenCm}×${tileWidthCm} cm): ${out.tilesWithWaste} u\nPegamento aprox.: ${out.estimatedAdhesiveBags} bolsas\n" +
                            if (out.totalCost > 0) "Costo estimado: ${NumberFmt.money(out.totalCost, settings.currency)}" else ""
                        ResultActionRow(
                            onSave = {
                                onSave(
                                    CalculationEntity(
                                        projectId = selectedProjectId,
                                        type = "PISOS",
                                        title = "Piso ${roomLength}×${roomWidth} m",
                                        summary = "${out.areaM2} m² · ${out.tilesWithWaste} losas (${tileLenCm}×${tileWidthCm} cm)",
                                        details = "Área c/desp.: ${out.areaWithWasteM2} m²\nPegamento aprox.: ${out.estimatedAdhesiveBags} bolsas (25 kg)",
                                        totalCost = out.totalCost,
                                        currency = settings.currency,
                                        wastePercent = NumberFmt.parsePositive(wasteStr) ?: 0.0
                                    )
                                )
                                Toast.makeText(context, "Cálculo guardado localmente", Toast.LENGTH_SHORT).show()
                            },
                            onCopy = {
                                copyToClipboard(context, "Cálculo pisos", shareText)
                                Toast.makeText(context, "Resultado copiado", Toast.LENGTH_SHORT).show()
                            },
                            onShare = { PdfExporter.shareText(context, shareText, "Cálculo de pisos") }
                        )
                    }
                }
            }

            item { DisclaimerBanner() }
        }
    }
}
