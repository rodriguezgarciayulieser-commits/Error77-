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
import androidx.compose.material.icons.rounded.Architecture
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.BudgetEntity
import com.example.data.local.CalculationEntity
import com.example.data.local.ProjectEntity
import com.example.data.local.RoomDesignEntity
import com.example.data.local.WorkTaskEntity
import com.example.data.prefs.AppSettings
import com.example.ui.components.ConstruyeTopBar
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PillTag
import com.example.ui.components.SelectableOptionChip
import com.example.ui.theme.Orange600
import com.example.ui.theme.PureWhite

@Composable
fun ProjectsScreen(
    projects: List<ProjectEntity>,
    calculations: List<CalculationEntity>,
    budgets: List<BudgetEntity>,
    designs: List<RoomDesignEntity>,
    tasks: List<WorkTaskEntity>,
    settings: AppSettings,
    onOpenProject: (Long) -> Unit,
    onSaveProject: (ProjectEntity, Boolean) -> Unit,
    onDeleteProject: (ProjectEntity) -> Unit,
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    var showEditDialog by remember { mutableStateOf(false) }
    var editingProject by remember { mutableStateOf<ProjectEntity?>(null) }
    var projectToDelete by remember { mutableStateOf<ProjectEntity?>(null) }

    Scaffold(
        topBar = {
            ConstruyeTopBar(
                title = "Mis proyectos",
                subtitle = "Organiza cálculos, presupuestos, diseños y notas"
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingProject = null
                    showEditDialog = true
                },
                containerColor = Orange600,
                contentColor = PureWhite,
                modifier = Modifier.testTag("add_project_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Nuevo proyecto")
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
            // Quick links to companion project modules
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onNavigate("budgets") },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Presup.", maxLines = 1, style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(
                        onClick = { onNavigate("room_designer") },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Architecture, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Diseños", maxLines = 1, style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(
                        onClick = { onNavigate("planner") },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Checklist, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Planif.", maxLines = 1, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            if (projects.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Folder,
                        title = "Aún no tienes proyectos",
                        subtitle = "Crea un proyecto para agrupar cálculos, presupuestos, diseños 2D y etapas de obra.",
                        actionText = "Crear proyecto",
                        onAction = {
                            editingProject = null
                            showEditDialog = true
                        }
                    )
                }
            } else {
                items(projects, key = { it.id }) { proj ->
                    val pCalcs = calculations.count { it.projectId == proj.id }
                    val pBudgets = budgets.count { it.projectId == proj.id }
                    val pDesigns = designs.count { it.projectId == proj.id }
                    val pTasks = tasks.filter { it.projectId == proj.id }
                    val done = pTasks.count { it.isCompleted }
                    val progress = if (pTasks.isNotEmpty()) done.toFloat() / pTasks.size else 0f

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenProject(proj.id) }
                            .testTag("project_card_${proj.id}"),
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
                                PillTag(text = proj.status)
                                Row {
                                    IconButton(onClick = {
                                        editingProject = proj
                                        showEditDialog = true
                                    }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Editar proyecto", modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = { projectToDelete = proj }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Eliminar proyecto", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            Text(proj.name, style = MaterialTheme.typography.titleMedium)
                            if (proj.description.isNotBlank()) {
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    proj.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "$pCalcs cálculos · $pBudgets presupuestos · $pDesigns diseños · $done/${pTasks.size} tareas",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = Orange600,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(72.dp)) }
        }
    }

    if (showEditDialog) {
        var name by remember(editingProject) { mutableStateOf(editingProject?.name.orEmpty()) }
        var desc by remember(editingProject) { mutableStateOf(editingProject?.description.orEmpty()) }
        var status by remember(editingProject) { mutableStateOf(editingProject?.status ?: "En planificación") }
        var currency by remember(editingProject) { mutableStateOf(editingProject?.currency ?: settings.currency) }
        var notes by remember(editingProject) { mutableStateOf(editingProject?.notes.orEmpty()) }
        var addStages by remember(editingProject) { mutableStateOf(editingProject == null) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text(if (editingProject == null) "Nuevo proyecto" else "Editar proyecto") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nombre del proyecto *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text("Descripción") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = currency,
                        onValueChange = { currency = it.uppercase().take(6) },
                        label = { Text("Moneda") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Estado", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SelectableOptionChip("En planificación", status == "En planificación", { status = "En planificación" }, Modifier.weight(1f))
                        SelectableOptionChip("En curso", status == "En curso", { status = "En curso" }, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SelectableOptionChip("Pausado", status == "Pausado", { status = "Pausado" }, Modifier.weight(1f))
                        SelectableOptionChip("Completado", status == "Completado", { status = "Completado" }, Modifier.weight(1f))
                    }
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notas") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (editingProject == null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = addStages, onCheckedChange = { addStages = it })
                            Text("Crear etapas base en planificador", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val clean = name.trim()
                    if (clean.isEmpty()) {
                        Toast.makeText(context, "Introduce el nombre del proyecto", Toast.LENGTH_SHORT).show()
                        return@TextButton
                    }
                    val target = (editingProject ?: ProjectEntity(name = clean)).copy(
                        name = clean,
                        description = desc.trim(),
                        status = status,
                        currency = currency.ifBlank { settings.currency },
                        notes = notes.trim()
                    )
                    onSaveProject(target, addStages)
                    showEditDialog = false
                }) { Text("Guardar") }
            },
            dismissButton = { TextButton(onClick = { showEditDialog = false }) { Text("Cancelar") } }
        )
    }

    projectToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { projectToDelete = null },
            title = { Text("Eliminar proyecto") },
            text = { Text("¿Eliminar \"${target.name}\"? Las tareas asociadas también se eliminarán. Los cálculos y presupuestos quedarán sin asignar.") },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteProject(target)
                    projectToDelete = null
                }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { projectToDelete = null }) { Text("Cancelar") } }
        )
    }
}
