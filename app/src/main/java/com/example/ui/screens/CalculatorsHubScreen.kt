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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FormatPaint
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.ViewModule
import androidx.compose.material.icons.rounded.ViewQuilt
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.CalculationEntity
import com.example.domain.NumberFmt
import com.example.ui.components.ConstruyeTopBar
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PillTag
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class CalcLauncher(
    val title: String,
    val desc: String,
    val icon: ImageVector,
    val route: String
)

@Composable
fun CalculatorsHubScreen(
    recentCalculations: List<CalculationEntity>,
    onNavigate: (String) -> Unit,
    onDeleteCalculation: (CalculationEntity) -> Unit
) {
    var calcToDelete by remember { mutableStateOf<CalculationEntity?>(null) }

    val calculators = listOf(
        CalcLauncher("Calculadora de materiales", "Área, volumen, desperdicio y cantidades básicas.", Icons.Rounded.Calculate, "calc_materials"),
        CalcLauncher("Calculadora de paredes", "Área neta con puertas/ventanas, bloques y mortero.", Icons.Rounded.ViewQuilt, "calc_wall"),
        CalcLauncher("Calculadora de pisos", "Losas con junta, desperdicio, pegamento y costo.", Icons.Rounded.GridOn, "calc_floor"),
        CalcLauncher("Calculadora de pintura", "Varias paredes, aberturas, manos y tipo de superficie.", Icons.Rounded.FormatPaint, "calc_paint"),
        CalcLauncher("Calculadora de mortero", "Volumen, dosificación configurable, cemento, arena y agua.", Icons.Rounded.WaterDrop, "calc_mortar"),
        CalcLauncher("Calculadora de bloques", "Rendimiento por m², peso estimado y comparativa.", Icons.Rounded.ViewModule, "calc_blocks")
    )

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ConstruyeTopBar(
            title = "Calculadoras",
            subtitle = "6 herramientas rápidas sin conexión"
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(calculators) { calc ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigate(calc.route) }
                        .testTag("hub_${calc.route}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.secondaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = calc.icon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(calc.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                calc.desc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            Icons.Rounded.ChevronRight,
                            contentDescription = "Abrir",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Spacer(Modifier.height(6.dp))
                Text("Cálculos recientes", style = MaterialTheme.typography.titleLarge)
            }

            if (recentCalculations.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Calculate,
                        title = "Aún no hay cálculos guardados",
                        subtitle = "Usa cualquiera de las 6 calculadoras y pulsa Guardar para consultarlos aquí."
                    )
                }
            } else {
                items(recentCalculations.take(12), key = { it.id }) { calc ->
                    SavedCalculationCard(calc = calc, onDelete = { calcToDelete = calc })
                }
            }
        }
    }

    if (calcToDelete != null) {
        AlertDialog(
            onDismissRequest = { calcToDelete = null },
            title = { Text("Eliminar cálculo") },
            text = { Text("¿Seguro que deseas eliminar \"${calcToDelete?.title}\"?") },
            confirmButton = {
                TextButton(onClick = {
                    calcToDelete?.let(onDeleteCalculation)
                    calcToDelete = null
                }) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { calcToDelete = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
fun SavedCalculationCard(
    calc: CalculationEntity,
    onDelete: () -> Unit
) {
    val dateStr = remember(calc.createdAt) {
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(calc.createdAt))
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PillTag(text = calc.type)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(dateStr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "Eliminar cálculo",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            Text(calc.title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(2.dp))
            Text(calc.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
            if (calc.details.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(calc.details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (calc.totalCost > 0) {
                Spacer(Modifier.height(6.dp))
                Text(
                    "Costo estimado: ${NumberFmt.money(calc.totalCost, calc.currency)}",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
