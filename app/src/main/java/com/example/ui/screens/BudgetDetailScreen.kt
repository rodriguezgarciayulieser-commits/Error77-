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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.local.BudgetEntity
import com.example.data.local.BudgetItemEntity
import com.example.domain.BudgetCalculator
import com.example.domain.NumberFmt
import com.example.domain.PdfExporter
import com.example.ui.components.ConstruyeTopBar
import com.example.ui.components.DisclaimerBanner
import com.example.ui.components.NumberInputField
import com.example.ui.components.ResultHeroBanner
import com.example.ui.components.ResultMetricRow
import com.example.ui.components.SectionCard
import com.example.ui.components.SoftDivider
import com.example.ui.theme.Orange600
import com.example.ui.theme.PureWhite

@Composable
fun BudgetDetailScreen(
    budget: BudgetEntity?,
    items: List<BudgetItemEntity>,
    onBack: () -> Unit,
    onSaveBudget: (BudgetEntity) -> Unit,
    onDuplicateBudget: (BudgetEntity, (Long) -> Unit) -> Unit,
    onSaveItem: (BudgetItemEntity) -> Unit,
    onDeleteItem: (BudgetItemEntity) -> Unit,
    onOpenBudget: (Long) -> Unit
) {
    val context = LocalContext.current
    if (budget == null) {
        Column(modifier = Modifier.fillMaxSize()) {
            ConstruyeTopBar(title = "Presupuesto", onBack = onBack)
            Text("Presupuesto no encontrado.", modifier = Modifier.padding(16.dp))
        }
        return
    }

    var title by remember(budget.id) { mutableStateOf(budget.title) }
    var note by remember(budget.id) { mutableStateOf(budget.note) }
    var currency by remember(budget.id) { mutableStateOf(budget.currency) }
    var laborStr by remember(budget.id) { mutableStateOf(if (budget.laborCost > 0) NumberFmt.format(budget.laborCost) else "") }
    var extraStr by remember(budget.id) { mutableStateOf(if (budget.extraCost > 0) NumberFmt.format(budget.extraCost) else "") }
    var discountStr by remember(budget.id) { mutableStateOf(if (budget.discountPercent > 0) NumberFmt.format(budget.discountPercent) else "") }

    LaunchedEffect(budget.id, budget.title, budget.updatedAt) {
        title = budget.title
        note = budget.note
        currency = budget.currency
    }

    var editingItem by remember { mutableStateOf<BudgetItemEntity?>(null) }
    var showAddItemDialog by remember { mutableStateOf(false) }

    val draftBudget = budget.copy(
        title = title.ifBlank { budget.title },
        note = note,
        currency = currency.ifBlank { "CUP" },
        laborCost = NumberFmt.parsePositive(laborStr) ?: 0.0,
        extraCost = NumberFmt.parsePositive(extraStr) ?: 0.0,
        discountPercent = (NumberFmt.parsePositive(discountStr) ?: 0.0).coerceIn(0.0, 100.0)
    )
    val summary = BudgetCalculator.summarize(draftBudget, items)

    Scaffold(
        topBar = {
            ConstruyeTopBar(
                title = draftBudget.title,
                subtitle = "Moneda: ${draftBudget.currency}",
                onBack = onBack,
                actions = {
                    IconButton(onClick = {
                        onDuplicateBudget(draftBudget) { newId ->
                            Toast.makeText(context, "Presupuesto duplicado", Toast.LENGTH_SHORT).show()
                            onOpenBudget(newId)
                        }
                    }) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Duplicar presupuesto")
                    }
                    IconButton(onClick = {
                        onSaveBudget(draftBudget)
                        Toast.makeText(context, "Presupuesto guardado", Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(Icons.Rounded.Save, contentDescription = "Guardar cambios")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingItem = null
                    showAddItemDialog = true
                },
                containerColor = Orange600,
                contentColor = PureWhite
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Añadir material")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ResultHeroBanner(
                    label = "Total estimado",
                    primaryValue = NumberFmt.money(summary.total, draftBudget.currency),
                    secondaryValue = "Materiales: ${NumberFmt.money(summary.materialsSubtotal, draftBudget.currency)} · ${items.size} partidas"
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            onSaveBudget(draftBudget)
                            runCatching {
                                val file = PdfExporter.exportBudgetPdf(context, draftBudget, items)
                                PdfExporter.shareFile(context, file, draftBudget.title)
                            }.onFailure {
                                Toast.makeText(context, "Error generando PDF", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Orange600, contentColor = PureWhite)
                    ) {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Exportar PDF", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            val text = BudgetCalculator.formatShareText(draftBudget, items)
                            PdfExporter.shareText(context, text, draftBudget.title)
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("WhatsApp / Otros", maxLines = 1)
                    }
                }
            }

            item {
                SectionCard(title = "Datos generales") {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Título del presupuesto") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = currency,
                            onValueChange = { currency = it.uppercase().take(6) },
                            label = { Text("Moneda") },
                            singleLine = true,
                            modifier = Modifier.weight(0.7f)
                        )
                        OutlinedTextField(
                            value = note,
                            onValueChange = { note = it },
                            label = { Text("Nota") },
                            singleLine = true,
                            modifier = Modifier.weight(1.3f)
                        )
                    }
                }
            }

            item {
                SectionCard(title = "Materiales (${items.size})") {
                    if (items.isEmpty()) {
                        Text(
                            "Pulsa el botón + para añadir materiales, cantidades y precios manuales.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        items.forEachIndexed { idx, item ->
                            val lineTotal = NumberFmt.round2(item.quantity * item.unitPrice)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.name, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${NumberFmt.format(item.quantity)} ${item.unit} × ${NumberFmt.money(item.unitPrice, draftBudget.currency)} = ${NumberFmt.money(lineTotal, draftBudget.currency)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = {
                                    editingItem = item
                                    showAddItemDialog = true
                                }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Editar partida", modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { onDeleteItem(item) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Eliminar partida", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                }
                            }
                            if (idx < items.lastIndex) SoftDivider()
                        }
                    }
                }
            }

            item {
                SectionCard(title = "Mano de obra, extras y descuento") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumberInputField(laborStr, { laborStr = it }, "Mano de obra", draftBudget.currency, modifier = Modifier.weight(1f))
                        NumberInputField(extraStr, { extraStr = it }, "Gastos extra", draftBudget.currency, modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    NumberInputField(discountStr, { discountStr = it }, "Descuento (%)", "%")
                    SoftDivider()
                    ResultMetricRow("Subtotal materiales", NumberFmt.money(summary.materialsSubtotal, draftBudget.currency))
                    ResultMetricRow("Mano de obra", NumberFmt.money(summary.laborCost, draftBudget.currency))
                    ResultMetricRow("Gastos adicionales", NumberFmt.money(summary.extraCost, draftBudget.currency))
                    if (summary.discountAmount > 0) {
                        ResultMetricRow("Descuento", "-${NumberFmt.money(summary.discountAmount, draftBudget.currency)}")
                    }
                    ResultMetricRow("TOTAL", NumberFmt.money(summary.total, draftBudget.currency), highlight = true)
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = {
                            onSaveBudget(draftBudget)
                            Toast.makeText(context, "Cambios guardados", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Guardar presupuesto")
                    }
                }
            }

            item {
                DisclaimerBanner(
                    text = "Los precios deben ser introducidos manualmente según tu localidad. No se asume que todos los precios sean iguales."
                )
            }
            item { Spacer(Modifier.height(64.dp)) }
        }
    }

    if (showAddItemDialog) {
        var name by remember(editingItem) { mutableStateOf(editingItem?.name.orEmpty()) }
        var qty by remember(editingItem) { mutableStateOf(editingItem?.let { NumberFmt.format(it.quantity) } ?: "1") }
        var unit by remember(editingItem) { mutableStateOf(editingItem?.unit ?: "u") }
        var price by remember(editingItem) { mutableStateOf(editingItem?.let { NumberFmt.format(it.unitPrice) } ?: "0") }

        AlertDialog(
            onDismissRequest = { showAddItemDialog = false },
            title = { Text(if (editingItem == null) "Añadir material" else "Editar material") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Material / concepto *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumberInputField(qty, { qty = it }, "Cantidad", modifier = Modifier.weight(1f))
                        OutlinedTextField(
                            value = unit,
                            onValueChange = { unit = it.take(10) },
                            label = { Text("Unidad") },
                            singleLine = true,
                            modifier = Modifier.weight(0.8f)
                        )
                    }
                    NumberInputField(price, { price = it }, "Precio unitario", draftBudget.currency)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val clean = name.trim()
                    val q = NumberFmt.parsePositive(qty)
                    val p = NumberFmt.parsePositive(price)
                    if (clean.isEmpty() || q == null || q <= 0 || p == null) {
                        Toast.makeText(context, "Revisa nombre, cantidad (>0) y precio.", Toast.LENGTH_SHORT).show()
                        return@TextButton
                    }
                    onSaveItem(
                        BudgetItemEntity(
                            id = editingItem?.id ?: 0L,
                            budgetId = budget.id,
                            name = clean,
                            quantity = q,
                            unit = unit.trim().ifEmpty { "u" },
                            unitPrice = p
                        )
                    )
                    showAddItemDialog = false
                }) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = { showAddItemDialog = false }) { Text("Cancelar") }
            }
        )
    }
}
