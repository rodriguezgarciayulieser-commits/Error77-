package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.BudgetEntity
import com.example.data.local.BudgetItemEntity
import com.example.data.local.ProjectEntity
import com.example.data.prefs.AppSettings
import com.example.domain.BudgetCalculator
import com.example.domain.NumberFmt
import com.example.domain.PdfExporter
import com.example.ui.components.ConstruyeTopBar
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PillTag
import com.example.ui.components.ProjectPickerDropdown
import com.example.ui.theme.Orange600
import com.example.ui.theme.PureWhite

@Composable
fun BudgetsScreen(
    budgets: List<BudgetEntity>,
    allItems: List<BudgetItemEntity>,
    projects: List<ProjectEntity>,
    settings: AppSettings,
    onBack: () -> Unit,
    onOpenBudget: (Long) -> Unit,
    onCreateBudget: (BudgetEntity, (Long) -> Unit) -> Unit,
    onDuplicateBudget: (BudgetEntity) -> Unit,
    onDeleteBudget: (BudgetEntity) -> Unit
) {
    val context = LocalContext.current
    var showCreateDialog by remember { mutableStateOf(false) }
    var budgetToDelete by remember { mutableStateOf<BudgetEntity?>(null) }

    Scaffold(
        topBar = {
            ConstruyeTopBar(
                title = "Presupuestos",
                subtitle = "Materiales, mano de obra, PDF y envío",
                onBack = onBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = Orange600,
                contentColor = PureWhite,
                modifier = Modifier.testTag("add_budget_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Nuevo presupuesto")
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
            if (budgets.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.ReceiptLong,
                        title = "Sin presupuestos guardados",
                        subtitle = "Crea un presupuesto para añadir materiales, mano de obra, gastos y exportarlo a PDF.",
                        actionText = "Crear presupuesto",
                        onAction = { showCreateDialog = true }
                    )
                }
            } else {
                items(budgets, key = { it.id }) { budget ->
                    val items = remember(allItems, budget.id) { allItems.filter { it.budgetId == budget.id } }
                    val summary = remember(budget, items) { BudgetCalculator.summarize(budget, items) }
                    val projectName = projects.firstOrNull { it.id == budget.projectId }?.name

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenBudget(budget.id) }
                            .testTag("budget_card_${budget.id}"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PillTag(text = "${items.size} partidas · ${budget.currency}")
                                Text(
                                    text = NumberFmt.money(summary.total, budget.currency),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(budget.title, style = MaterialTheme.typography.titleMedium)
                            if (!projectName.isNullOrBlank()) {
                                Text(
                                    "Proyecto: $projectName",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (budget.note.isNotBlank()) {
                                Text(
                                    budget.note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                IconButton(onClick = { onDuplicateBudget(budget) }) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Duplicar", modifier = Modifier.size(20.dp))
                                }
                                IconButton(onClick = {
                                    val txt = BudgetCalculator.formatShareText(budget, items)
                                    PdfExporter.shareText(context, txt, budget.title)
                                }) {
                                    Icon(Icons.Rounded.Share, contentDescription = "Compartir texto", modifier = Modifier.size(20.dp))
                                }
                                IconButton(onClick = {
                                    runCatching {
                                        val file = PdfExporter.exportBudgetPdf(context, budget, items)
                                        PdfExporter.shareFile(context, file, budget.title)
                                    }.onFailure {
                                        Toast.makeText(context, "No se pudo generar el PDF", Toast.LENGTH_SHORT).show()
                                    }
                                }) {
                                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = "Exportar PDF", tint = Orange600, modifier = Modifier.size(20.dp))
                                }
                                IconButton(onClick = { budgetToDelete = budget }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(72.dp)) }
        }
    }

    if (showCreateDialog) {
        var title by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }
        var currency by remember { mutableStateOf(settings.currency) }
        var projectId by remember { mutableStateOf(projects.firstOrNull()?.id) }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Nuevo presupuesto") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Título *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = currency,
                        onValueChange = { currency = it.uppercase().take(6) },
                        label = { Text("Moneda (ej. CUP, USD, MLC)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Nota o referencia (opcional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    ProjectPickerDropdown(projects, projectId, { projectId = it })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val clean = title.trim()
                    if (clean.isEmpty()) {
                        Toast.makeText(context, "Escribe un título", Toast.LENGTH_SHORT).show()
                        return@TextButton
                    }
                    onCreateBudget(
                        BudgetEntity(
                            projectId = projectId,
                            title = clean,
                            note = note.trim(),
                            currency = currency.ifBlank { settings.currency }
                        )
                    ) { newId ->
                        showCreateDialog = false
                        onOpenBudget(newId)
                    }
                }) { Text("Crear") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancelar") }
            }
        )
    }

    budgetToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { budgetToDelete = null },
            title = { Text("Eliminar presupuesto") },
            text = { Text("¿Eliminar \"${target.title}\" y todas sus partidas?") },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteBudget(target)
                    budgetToDelete = null
                }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { budgetToDelete = null }) { Text("Cancelar") }
            }
        )
    }
}
