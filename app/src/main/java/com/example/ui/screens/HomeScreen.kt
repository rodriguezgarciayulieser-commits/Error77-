package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Architecture
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FormatPaint
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SquareFoot
import androidx.compose.material.icons.rounded.ViewModule
import androidx.compose.material.icons.rounded.ViewQuilt
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ProjectEntity
import com.example.data.local.WorkTaskEntity
import com.example.ui.components.DisclaimerBanner
import com.example.ui.components.PillTag
import com.example.ui.theme.Navy600
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.Orange100
import com.example.ui.theme.Orange500
import com.example.ui.theme.Orange600
import com.example.ui.theme.Orange700
import com.example.ui.theme.PureWhite

private data class HomeToolItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val route: String,
    val accentBg: Color,
    val accentTint: Color,
    val testTag: String
)

@Composable
fun HomeScreen(
    projects: List<ProjectEntity>,
    tasks: List<WorkTaskEntity>,
    calculationsCount: Int,
    budgetsCount: Int,
    currency: String,
    onNavigate: (String) -> Unit
) {
    val activeProject = projects.firstOrNull()
    val activeTasks = activeProject?.let { p -> tasks.filter { it.projectId == p.id } }.orEmpty()
    val doneTasks = activeTasks.count { it.isCompleted }
    val progress = if (activeTasks.isNotEmpty()) doneTasks.toFloat() / activeTasks.size.toFloat() else 0f

    val tools = listOf(
        HomeToolItem("Materiales", "Área, volumen y costos", Icons.Rounded.Calculate, "calc_materials", Color(0xFFEEF3F8), Navy800, "tool_materials"),
        HomeToolItem("Paredes", "Bloques y mortero", Icons.Rounded.ViewQuilt, "calc_wall", Orange100, Orange700, "tool_wall"),
        HomeToolItem("Pisos", "Losas y pegamento", Icons.Rounded.GridOn, "calc_floor", Color(0xFFE0F2FE), Color(0xFF0369A1), "tool_floor"),
        HomeToolItem("Pintura", "Litros por manos", Icons.Rounded.FormatPaint, "calc_paint", Color(0xFFFEF3C7), Color(0xFFB45309), "tool_paint"),
        HomeToolItem("Mortero", "Cemento, arena, agua", Icons.Rounded.WaterDrop, "calc_mortar", Color(0xFFCCFBF1), Color(0xFF0F766E), "tool_mortar"),
        HomeToolItem("Bloques", "Formatos y peso/m²", Icons.Rounded.ViewModule, "calc_blocks", Orange100, Orange700, "tool_blocks"),
        HomeToolItem("Presupuestos", "PDF y compartir", Icons.Rounded.ReceiptLong, "budgets", Color(0xFFEEF3F8), Navy800, "tool_budgets"),
        HomeToolItem("Diseñador 2D", "Habitaciones y puertas", Icons.Rounded.Architecture, "room_designer", Color(0xFFE0F2FE), Color(0xFF0369A1), "tool_designer"),
        HomeToolItem("Planificador", "Etapas y tareas", Icons.Rounded.Checklist, "planner", Color(0xFFDCFCE7), Color(0xFF15803D), "tool_planner"),
        HomeToolItem("Asistente", "Guía local offline", Icons.Rounded.AutoAwesome, "assistant", Orange100, Orange600, "tool_assistant"),
        HomeToolItem("Mis proyectos", "Notas y cálculos", Icons.Rounded.Folder, "projects", Color(0xFFEEF3F8), Navy800, "tool_projects"),
        HomeToolItem("Ajustes", "Moneda y precios", Icons.Rounded.Settings, "settings", Color(0xFFF1F5F9), Color(0xFF334155), "tool_settings")
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Header Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Navy900, Navy800, Navy600)
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 22.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Orange600),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SquareFoot,
                                    contentDescription = "ConstruyeIA",
                                    tint = PureWhite,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "ConstruyeIA",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = PureWhite
                                )
                                Text(
                                    text = "Obras y reparaciones · $currency",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite.copy(alpha = 0.78f)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = PureWhite.copy(alpha = 0.14f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.OfflinePin,
                                    contentDescription = null,
                                    tint = Orange500,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Offline",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    // Stats summary row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HeroMiniStat("Proyectos", projects.size.toString(), Modifier.weight(1f))
                        HeroMiniStat("Cálculos", calculationsCount.toString(), Modifier.weight(1f))
                        HeroMiniStat("Presupuestos", budgetsCount.toString(), Modifier.weight(1f))
                    }
                }
            }
        }

        // Active Project Progress Card (if exists)
        if (activeProject != null) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable { onNavigate("planner") }
                        .testTag("active_project_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PillTag(text = activeProject.status)
                            Text(
                                text = "$doneTasks/${activeTasks.size} tareas",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = activeProject.name,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = Orange600,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }
        }

        // Tools Section Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Herramientas (12)",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                PillTag(
                    text = "100% local",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        // 2-column grid of all 12 tools
        val rows = tools.chunked(2)
        items(rows.size) { rowIndex ->
            val pair = rows[rowIndex]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { tool ->
                    ToolCard(
                        item = tool,
                        onClick = { onNavigate(tool.route) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }

        // Knowledge Base Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable { onNavigate("knowledge") }
                    .testTag("home_knowledge_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Navy800)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Orange600),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MenuBook,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Base de Conocimientos",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite
                        )
                        Text(
                            text = "Guías prácticas de bloques, mortero, pisos, pintura y ahorro.",
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhite.copy(alpha = 0.8f)
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "Abrir guías",
                        tint = PureWhite
                    )
                }
            }
        }

        // Responsibility disclaimer
        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                DisclaimerBanner(
                    text = "Aviso: Los cálculos son estimaciones orientativas. Para cimentaciones, columnas, vigas, muros portantes, electricidad, gas o demoliciones consulte a un profesional cualificado.",
                    isWarning = false
                )
            }
        }
    }
}

@Composable
private fun HeroMiniStat(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = PureWhite.copy(alpha = 0.11f)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = PureWhite,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = PureWhite.copy(alpha = 0.78f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ToolCard(
    item: HomeToolItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag(item.testTag),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(item.accentBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.title,
                    tint = item.accentTint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = item.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
