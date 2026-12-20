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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Architecture
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.NoteAlt
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.data.local.BudgetEntity
import com.example.data.local.BudgetItemEntity
import com.example.data.local.CalculationEntity
import com.example.data.local.ProjectEntity
import com.example.data.local.RoomDesignEntity
import com.example.data.local.WorkTaskEntity
import com.example.domain.BudgetCalculator
import com.example.domain.NumberFmt
import com.example.ui.components.ConstruyeTopBar
import com.example.ui.components.ResultHeroBanner
import com.example.ui.components.SectionCard
import com.example.ui.theme.Orange600

@Composable
fun ProjectDetailScreen(
    project: ProjectEntity?,
    calculations: List<CalculationEntity>,
    budgets: List<BudgetEntity>,
    allBudgetItems: List<BudgetItemEntity>,
    designs: List<RoomDesignEntity>,
    tasks: List<WorkTaskEntity>,
    onBack: () -> Unit,
    onUpdateProject: (ProjectEntity) -> Unit,
    onOpenBudget: (Long) -> Unit,
    onOpenPlanner: (Long) -> Unit,
    onOpenDesigner: () -> Unit,
    onDeleteCalculation: (CalculationEntity) -> Unit
) {
    val context = LocalContext.current
    if (project == null) {
        Column(modifier = Modifier.fillMaxSize()) {
            ConstruyeTopBar(title = "Proyecto", onBack = onBack)
            Text("Proyecto no encontrado.", modifier = Modifier.padding(16.dp))
        }
        return
    }

    var notes by remember(project.id) { mutableStateOf(project.notes) }
    val done = tasks.count { it.isCompleted }
    val progress = if (tasks.isNotEmpty()) done.toFloat() / tasks.size else 0f

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ConstruyeTopBar(
            title = project.name,
            subtitle = "${project.status} · ${project.currency}",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ResultHeroBanner(
                    label = "Avance del planificador",
                    primaryValue = "${(progress * 100).toInt()}% completado",
                    secondaryValue = "$done/${tasks.size} tareas · ${calculations.size} cálculos · ${budgets.size} presupuestos · ${designs.size} diseños"
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { onOpenPlanner(project.id) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Rounded.Checklist, contentDescription = null)
                        Text(" Planificador", maxLines = 1)
                    }
                    OutlinedButton(onClick = onOpenDesigner, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Rounded.Architecture, contentDescription = null)
                        Text(" Diseñador", maxLines = 1)
                    }
                }
            }

            item {
                SectionCard(title = "Notas del proyecto", icon = Icons.Rounded.NoteAlt) {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Anotaciones, medidas o recordatorios") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = {
                            onUpdateProject(project.copy(notes = notes))
                            Toast.makeText(context, "Notas guardadas", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null)
                        Text(" Guardar notas")
                    }
                }
            }

            if (budgets.isNotEmpty()) {
                item {
                    SectionCard(title = "Presupuestos vinculados", icon = Icons.Rounded.ReceiptLong) {
                        budgets.forEach { b ->
                            val items = allBudgetItems.filter { it.budgetId == b.id }
                            val total = BudgetCalculator.summarize(b, items).total
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenBudget(b.id) }
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(b.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                Text(NumberFmt.money(total, b.currency), style = MaterialTheme.typography.labelLarge, color = Orange600)
                            }
                        }
                    }
                }
            }

            item {
                Text("Cálculos guardados (${calculations.size})", style = MaterialTheme.typography.titleLarge)
            }
            if (calculations.isEmpty()) {
                item {
                    Text(
                        "Aún no hay cálculos asociados a este proyecto.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(calculations, key = { it.id }) { calc ->
                    SavedCalculationCard(calc = calc, onDelete = { onDeleteCalculation(calc) })
                }
            }

            if (tasks.isNotEmpty()) {
                item {
                    SectionCard(title = "Resumen de tareas") {
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = Orange600
                        )
                        Spacer(Modifier.height(8.dp))
                        tasks.take(5).forEach { t ->
                            Text(
                                "${if (t.isCompleted) "✓" else "○"} ${t.stageName}: ${t.title}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (t.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}
