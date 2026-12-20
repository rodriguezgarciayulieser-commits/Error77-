package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PlaylistAddCheck
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.local.ProjectEntity
import com.example.data.local.WorkTaskEntity
import com.example.ui.components.ConstruyeTopBar
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PillTag
import com.example.ui.components.ProjectPickerDropdown
import com.example.ui.theme.Navy800
import com.example.ui.theme.Orange600
import com.example.ui.theme.PureWhite

private val defaultStageNames = listOf(
    "Preparación",
    "Limpieza",
    "Excavación",
    "Construcción de paredes",
    "Instalaciones",
    "Terminaciones",
    "Pintura",
    "Otra etapa"
)

@Composable
fun PlannerScreen(
    projects: List<ProjectEntity>,
    allTasks: List<WorkTaskEntity>,
    initialProjectId: Long? = null,
    onBack: () -> Unit,
    onToggleTask: (WorkTaskEntity) -> Unit,
    onSaveTask: (WorkTaskEntity) -> Unit,
    onDeleteTask: (WorkTaskEntity) -> Unit,
    onAddDefaultStages: (Long) -> Unit,
    onNavigateToProjects: () -> Unit
) {
    val context = LocalContext.current
    var selectedProjectId by remember(projects, initialProjectId) {
        mutableStateOf(
            initialProjectId?.takeIf { id -> projects.any { it.id == id } }
                ?: projects.firstOrNull()?.id
        )
    }
    var showAddTaskDialog by remember { mutableStateOf(false) }

    val projectTasks = remember(allTasks, selectedProjectId) {
        selectedProjectId?.let { pid -> allTasks.filter { it.projectId == pid } }.orEmpty()
    }
    val doneCount = projectTasks.count { it.isCompleted }
    val progress = if (projectTasks.isNotEmpty()) doneCount.toFloat() / projectTasks.size else 0f

    Scaffold(
        topBar = {
            ConstruyeTopBar(
                title = "Planificador de obras",
                subtitle = "Etapas, tareas, fechas y progreso",
                onBack = onBack
            )
        },
        floatingActionButton = {
            if (selectedProjectId != null) {
                FloatingActionButton(
                    onClick = { showAddTaskDialog = true },
                    containerColor = Orange600,
                    contentColor = PureWhite
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Añadir tarea")
                }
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
            if (projects.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Checklist,
                        title = "Crea primero un proyecto",
                        subtitle = "Las etapas y tareas del planificador se organizan dentro de cada proyecto.",
                        actionText = "Ir a Mis Proyectos",
                        onAction = onNavigateToProjects
                    )
                }
            } else {
                item {
                    ProjectPickerDropdown(
                        projects = projects,
                        selectedProjectId = selectedProjectId,
                        onSelect = { if (it != null) selectedProjectId = it },
                        label = "Proyecto activo"
                    )
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Navy800)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Progreso de la obra", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                                Text(
                                    "${(progress * 100).toInt()}%",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Orange600
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "$doneCount de ${projectTasks.size} tareas completadas",
                                style = MaterialTheme.typography.bodySmall,
                                color = PureWhite.copy(alpha = 0.8f)
                            )
                            Spacer(Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp)),
                                color = Orange600,
                                trackColor = PureWhite.copy(alpha = 0.2f)
                            )
                        }
                    }
                }

                if (projectTasks.isEmpty() && selectedProjectId != null) {
                    item {
                        OutlinedButton(
                            onClick = {
                                onAddDefaultStages(selectedProjectId!!)
                                Toast.makeText(context, "Etapas base añadidas", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.PlaylistAddCheck, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Cargar etapas sugeridas (7 etapas)")
                        }
                    }
                } else {
                    val grouped = projectTasks.groupBy { it.stageName }
                    grouped.forEach { (stage, tasks) ->
                        item(key = "header_$stage") {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(stage, style = MaterialTheme.typography.titleMedium)
                                PillTag(text = "${tasks.count { it.isCompleted }}/${tasks.size}")
                            }
                        }
                        items(tasks, key = { it.id }) { task ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = task.isCompleted,
                                        onCheckedChange = { onToggleTask(task) }
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = task.title,
                                            style = MaterialTheme.typography.bodyLarge,
                                            textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                            color = if (task.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                                        )
                                        if (task.dueDate.isNotBlank() || task.notes.isNotBlank()) {
                                            Text(
                                                text = listOf(task.dueDate, task.notes).filter { it.isNotBlank() }.joinToString(" · "),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    IconButton(onClick = { onDeleteTask(task) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Eliminar tarea", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(72.dp)) }
        }
    }

    if (showAddTaskDialog && selectedProjectId != null) {
        var title by remember { mutableStateOf("") }
        var stage by remember { mutableStateOf(defaultStageNames.first()) }
        var dueDate by remember { mutableStateOf("") }
        var notes by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddTaskDialog = false },
            title = { Text("Nueva tarea") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Tarea *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = stage,
                        onValueChange = { stage = it },
                        label = { Text("Etapa (ej. Pintura, Paredes)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = dueDate,
                        onValueChange = { dueDate = it },
                        label = { Text("Fecha o día (opcional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notas (opcional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val clean = title.trim()
                    if (clean.isEmpty()) {
                        Toast.makeText(context, "Escribe una descripción", Toast.LENGTH_SHORT).show()
                        return@TextButton
                    }
                    onSaveTask(
                        WorkTaskEntity(
                            projectId = selectedProjectId!!,
                            stageName = stage.trim().ifEmpty { "General" },
                            title = clean,
                            dueDate = dueDate.trim(),
                            notes = notes.trim(),
                            sortOrder = projectTasks.size
                        )
                    )
                    showAddTaskDialog = false
                }) { Text("Guardar") }
            },
            dismissButton = { TextButton(onClick = { showAddTaskDialog = false }) { Text("Cancelar") } }
        )
    }
}
