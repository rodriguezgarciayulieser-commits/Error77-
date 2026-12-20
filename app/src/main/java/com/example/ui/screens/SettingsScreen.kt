package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.prefs.AppSettings
import com.example.data.prefs.ThemeMode
import com.example.domain.NumberFmt
import com.example.ui.components.ConstruyeTopBar
import com.example.ui.components.DisclaimerBanner
import com.example.ui.components.NumberInputField
import com.example.ui.components.SectionCard
import com.example.ui.components.SelectableOptionChip
import com.example.ui.theme.Orange600
import com.example.ui.theme.PureWhite

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onRestoreSampleData: () -> Unit,
    onClearAllData: () -> Unit,
    onOpenKnowledge: () -> Unit
) {
    val context = LocalContext.current
    var currency by remember(settings.currency) { mutableStateOf(settings.currency) }
    var unit by remember(settings.defaultUnit) { mutableStateOf(settings.defaultUnit) }
    var wasteStr by remember(settings.defaultWastePercent) { mutableStateOf(NumberFmt.format(settings.defaultWastePercent, 1)) }
    var blockL by remember(settings.defaultBlockLengthCm) { mutableStateOf(NumberFmt.format(settings.defaultBlockLengthCm, 1)) }
    var blockH by remember(settings.defaultBlockHeightCm) { mutableStateOf(NumberFmt.format(settings.defaultBlockHeightCm, 1)) }
    var blockT by remember(settings.defaultBlockThicknessCm) { mutableStateOf(NumberFmt.format(settings.defaultBlockThicknessCm, 1)) }
    var priceCement by remember(settings.defaultCementBagPrice) { mutableStateOf(if (settings.defaultCementBagPrice > 0) NumberFmt.format(settings.defaultCementBagPrice) else "") }
    var priceSand by remember(settings.defaultSandM3Price) { mutableStateOf(if (settings.defaultSandM3Price > 0) NumberFmt.format(settings.defaultSandM3Price) else "") }
    var priceBlock by remember(settings.defaultBlockPrice) { mutableStateOf(if (settings.defaultBlockPrice > 0) NumberFmt.format(settings.defaultBlockPrice) else "") }
    var priceTile by remember(settings.defaultTilePrice) { mutableStateOf(if (settings.defaultTilePrice > 0) NumberFmt.format(settings.defaultTilePrice) else "") }
    var pricePaint by remember(settings.defaultPaintLiterPrice) { mutableStateOf(if (settings.defaultPaintLiterPrice > 0) NumberFmt.format(settings.defaultPaintLiterPrice) else "") }

    var showClearDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ConstruyeTopBar(
            title = "Ajustes",
            subtitle = "Unidades, moneda, precios y tema"
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionCard(modifier = Modifier.clickable(onClick = onOpenKnowledge)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = Orange600)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Base de conocimientos", style = MaterialTheme.typography.titleMedium)
                            Text("Guías locales sobre materiales, bloques, pintura y ahorro", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = "Abrir")
                    }
                }
            }

            item {
                SectionCard(title = "Apariencia", icon = Icons.Rounded.Palette) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            SelectableOptionChip(
                                text = mode.label,
                                selected = settings.themeMode == mode,
                                onClick = { onUpdateSettings { it.copy(themeMode = mode) } },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            item {
                SectionCard(title = "Unidades y bloque predeterminado", icon = Icons.Rounded.Straighten) {
                    OutlinedTextField(
                        value = currency,
                        onValueChange = { currency = it.uppercase().take(6) },
                        label = { Text("Moneda predeterminada (CUP, USD, EUR, MLC...)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("CUP", "USD", "MLC", "EUR").forEach { c ->
                            SelectableOptionChip(c, currency == c, { currency = c }, Modifier.weight(1f))
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Unidad por defecto", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SelectableOptionChip("Metros (m)", unit == "m", { unit = "m" }, Modifier.weight(1f))
                        SelectableOptionChip("Centímetros (cm)", unit == "cm", { unit = "cm" }, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    NumberInputField(wasteStr, { wasteStr = it }, "Desperdicio por defecto", "%")
                    Spacer(Modifier.height(8.dp))
                    Text("Bloque predeterminado (cm)", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumberInputField(blockL, { blockL = it }, "Largo", "cm", modifier = Modifier.weight(1f))
                        NumberInputField(blockH, { blockH = it }, "Alto", "cm", modifier = Modifier.weight(1f))
                        NumberInputField(blockT, { blockT = it }, "Espesor", "cm", modifier = Modifier.weight(1f))
                    }
                }
            }

            item {
                SectionCard(title = "Precios de referencia locales (${currency.ifBlank { "CUP" }})", icon = Icons.Rounded.AttachMoney) {
                    Text(
                        "Se precargan en las calculadoras para agilizar tus estimaciones. Déjalos en blanco si prefieres introducirlos cada vez.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumberInputField(priceCement, { priceCement = it }, "Bolsa cemento", currency, modifier = Modifier.weight(1f))
                        NumberInputField(priceSand, { priceSand = it }, "Arena / m³", currency, modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumberInputField(priceBlock, { priceBlock = it }, "Bloque / u", currency, modifier = Modifier.weight(1f))
                        NumberInputField(priceTile, { priceTile = it }, "Losa / u", currency, modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    NumberInputField(pricePaint, { pricePaint = it }, "Pintura / L", currency)
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            onUpdateSettings {
                                it.copy(
                                    currency = currency.trim().ifEmpty { "CUP" },
                                    defaultUnit = unit,
                                    defaultWastePercent = (NumberFmt.parsePositive(wasteStr) ?: 10.0).coerceIn(0.0, 50.0),
                                    defaultBlockLengthCm = (NumberFmt.parsePositive(blockL) ?: 40.0).coerceIn(10.0, 100.0),
                                    defaultBlockHeightCm = (NumberFmt.parsePositive(blockH) ?: 20.0).coerceIn(5.0, 60.0),
                                    defaultBlockThicknessCm = (NumberFmt.parsePositive(blockT) ?: 15.0).coerceIn(5.0, 40.0),
                                    defaultCementBagPrice = NumberFmt.parsePositive(priceCement) ?: 0.0,
                                    defaultSandM3Price = NumberFmt.parsePositive(priceSand) ?: 0.0,
                                    defaultBlockPrice = NumberFmt.parsePositive(priceBlock) ?: 0.0,
                                    defaultTilePrice = NumberFmt.parsePositive(priceTile) ?: 0.0,
                                    defaultPaintLiterPrice = NumberFmt.parsePositive(pricePaint) ?: 0.0
                                )
                            }
                            Toast.makeText(context, "Preferencias guardadas", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Orange600, contentColor = PureWhite)
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Guardar ajustes")
                    }
                }
            }

            item {
                SectionCard(title = "Datos locales (Room)") {
                    OutlinedButton(
                        onClick = {
                            onRestoreSampleData()
                            Toast.makeText(context, "Datos de ejemplo verificados", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Restore, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Cargar datos de ejemplo (si está vacío)")
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { showClearDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.width(6.dp))
                        Text("Borrar todos los datos locales", color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            item {
                DisclaimerBanner(
                    text = "ConstruyeIA v1.0 · Funciona 100% offline, sin cuentas, sin servidores, sin publicidad ni claves API. Los cálculos son estimaciones orientativas."
                )
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("¿Borrar todos los datos?") },
            text = { Text("Se eliminarán todos tus proyectos, cálculos, presupuestos, diseños y tareas guardados en este teléfono. Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    onClearAllData()
                    showClearDialog = false
                    Toast.makeText(context, "Datos locales eliminados", Toast.LENGTH_SHORT).show()
                }) { Text("Borrar todo", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { showClearDialog = false }) { Text("Cancelar") } }
        )
    }
}
