package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.data.local.CalculationEntity
import com.example.data.local.ProjectEntity
import com.example.data.local.RoomDesignEntity
import com.example.data.local.WorkTaskEntity
import com.example.data.prefs.AppSettings
import com.example.domain.AssistantResponse
import com.example.domain.AssistantTopic
import com.example.domain.BudgetCalculator
import com.example.domain.NumberFmt
import com.example.domain.OfflineAssistantEngine
import com.example.domain.PdfExporter
import com.example.ui.components.ConstruyeTopBar
import com.example.ui.components.DisclaimerBanner
import com.example.ui.components.NumberInputField
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.ProjectPickerDropdown
import com.example.ui.components.SectionCard
import com.example.ui.components.SelectableOptionChip
import com.example.ui.components.copyToClipboard
import com.example.ui.theme.Navy800
import com.example.ui.theme.Orange600
import com.example.ui.theme.PureWhite

@Composable
fun AssistantScreen(
    settings: AppSettings,
    projects: List<ProjectEntity>,
    calculations: List<CalculationEntity>,
    budgets: List<BudgetEntity>,
    budgetItems: List<BudgetItemEntity>,
    designs: List<RoomDesignEntity>,
    tasks: List<WorkTaskEntity>,
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    var topic by remember { mutableStateOf(AssistantTopic.RECOMMEND) }
    var response by remember { mutableStateOf<AssistantResponse?>(null) }

    // Guided form states
    var goalQuery by remember { mutableStateOf("") }
    var checkType by remember { mutableStateOf("Pared") }
    var hasDim by remember { mutableStateOf(true) }
    var hasOpenings by remember { mutableStateOf(false) }
    var hasUnitSizes by remember { mutableStateOf(false) }
    var hasPrices by remember { mutableStateOf(false) }
    var hasWaste by remember { mutableStateOf(true) }

    var listWork by remember { mutableStateOf("Pared divisoria no portante") }
    var listL by remember { mutableStateOf("4.0") }
    var listH by remember { mutableStateOf("2.6") }
    var listWaste by remember { mutableStateOf("10") }

    var formulaTopic by remember { mutableStateOf("Bloques y paredes") }
    var glossaryTerm by remember { mutableStateOf("Dosificación") }
    var selectedProjectId by remember { mutableStateOf(projects.firstOrNull()?.id) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ConstruyeTopBar(
            title = "Asistente local",
            subtitle = "Reglas y fórmulas 100% sin conexión"
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                DisclaimerBanner(
                    text = "Asistente guiado basado en reglas, fórmulas y plantillas locales. No se conecta a Internet, no usa APIs externas y no sustituye a un profesional."
                )
            }

            item {
                Text("¿En qué te ayudo?", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AssistantTopic.entries.forEach { t ->
                        SelectableOptionChip(
                            text = t.label,
                            selected = topic == t,
                            onClick = {
                                topic = t
                                response = if (t == AssistantTopic.SAVING_TIPS) OfflineAssistantEngine.savingTips() else null
                            }
                        )
                    }
                }
            }

            item {
                SectionCard(title = topic.label, icon = Icons.Rounded.AutoAwesome) {
                    when (topic) {
                        AssistantTopic.RECOMMEND -> {
                            OutlinedTextField(
                                value = goalQuery,
                                onValueChange = { goalQuery = it },
                                label = { Text("Describe qué necesitas hacer") },
                                placeholder = { Text("Ej: levantar un tabique, pintar sala, losas...") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf("Pared de bloques", "Piso de losas", "Pintar cuarto", "Hacer mortero", "Presupuesto PDF").forEach { hint ->
                                    SelectableOptionChip(hint, goalQuery == hint, { goalQuery = hint })
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            PrimaryActionButton(
                                text = "Recomendar herramienta",
                                icon = Icons.Rounded.AutoAwesome,
                                testTag = "assistant_recommend_button",
                                onClick = {
                                    response = OfflineAssistantEngine.recommendTool(goalQuery)
                                }
                            )
                        }

                        AssistantTopic.MISSING_DATA -> {
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf("Pared", "Piso", "Pintura", "Mortero").forEach { ct ->
                                    SelectableOptionChip(ct, checkType == ct, { checkType = ct })
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            CheckRow("Tengo largo, ancho y/o altura", hasDim) { hasDim = it }
                            CheckRow("Tengo medidas de puertas/ventanas", hasOpenings) { hasOpenings = it }
                            CheckRow("Tengo tamaño del bloque/losa real", hasUnitSizes) { hasUnitSizes = it }
                            CheckRow("Tengo definido % de desperdicio", hasWaste) { hasWaste = it }
                            CheckRow("Tengo precios locales actualizados", hasPrices) { hasPrices = it }
                            Spacer(Modifier.height(8.dp))
                            PrimaryActionButton(
                                text = "Verificar qué falta",
                                icon = Icons.Rounded.AutoAwesome,
                                testTag = "assistant_missing_button",
                                onClick = {
                                    response = OfflineAssistantEngine.checkMissingData(
                                        checkType, hasDim, hasOpenings, hasUnitSizes, hasPrices, hasWaste
                                    )
                                }
                            )
                        }

                        AssistantTopic.MATERIAL_LIST -> {
                            listOf("Pared divisoria no portante", "Piso / Enlosado", "Pintura interior").forEach { w ->
                                SelectableOptionChip(w, listWork == w, { listWork = w }, Modifier.fillMaxWidth())
                                Spacer(Modifier.height(6.dp))
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                NumberInputField(listL, { listL = it }, "Largo", "m", modifier = Modifier.weight(1f))
                                NumberInputField(listH, { listH = it }, "Alto/Ancho", "m", modifier = Modifier.weight(1f))
                                NumberInputField(listWaste, { listWaste = it }, "Desp.", "%", modifier = Modifier.weight(0.75f))
                            }
                            Spacer(Modifier.height(10.dp))
                            PrimaryActionButton(
                                text = "Generar lista de materiales",
                                icon = Icons.Rounded.AutoAwesome,
                                testTag = "assistant_list_button",
                                onClick = {
                                    response = OfflineAssistantEngine.buildGuidedMaterialList(
                                        listWork,
                                        NumberFmt.parsePositive(listL) ?: 0.0,
                                        NumberFmt.parsePositive(listH) ?: 0.0,
                                        NumberFmt.parsePositive(listWaste) ?: 10.0,
                                        settings.currency
                                    )
                                }
                            )
                        }

                        AssistantTopic.EXPLAIN_CALC -> {
                            listOf("Bloques y paredes", "Pisos y losas", "Pintura", "Mortero").forEach { ft ->
                                SelectableOptionChip(ft, formulaTopic == ft, {
                                    formulaTopic = ft
                                    response = OfflineAssistantEngine.explainFormula(ft)
                                }, Modifier.fillMaxWidth())
                                Spacer(Modifier.height(6.dp))
                            }
                        }

                        AssistantTopic.SAVING_TIPS -> {
                            Text(
                                "Consejos prácticos cargados directamente para cuidar materiales y presupuesto.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(8.dp))
                            PrimaryActionButton(
                                text = "Mostrar consejos",
                                icon = Icons.Rounded.AutoAwesome,
                                testTag = "assistant_tips_button",
                                onClick = { response = OfflineAssistantEngine.savingTips() }
                            )
                        }

                        AssistantTopic.PROJECT_SUMMARY -> {
                            if (projects.isEmpty()) {
                                Text("Crea primero un proyecto en \"Mis Proyectos\" para generar su resumen.")
                            } else {
                                ProjectPickerDropdown(projects, selectedProjectId, { selectedProjectId = it }, "Seleccionar proyecto")
                                Spacer(Modifier.height(10.dp))
                                PrimaryActionButton(
                                    text = "Generar resumen",
                                    icon = Icons.Rounded.AutoAwesome,
                                    testTag = "assistant_summary_button",
                                    onClick = {
                                        val proj = projects.firstOrNull { it.id == selectedProjectId } ?: projects.first()
                                        val pCalcs = calculations.count { it.projectId == proj.id }
                                        val pBudgets = budgets.filter { it.projectId == proj.id }
                                        val totalB = pBudgets.sumOf { b ->
                                            val items = budgetItems.filter { it.budgetId == b.id }
                                            BudgetCalculator.summarize(b, items).total
                                        }
                                        val pTasks = tasks.filter { it.projectId == proj.id }
                                        val pDesigns = designs.count { it.projectId == proj.id }
                                        response = OfflineAssistantEngine.projectSummary(
                                            projectName = proj.name,
                                            status = proj.status,
                                            calcCount = pCalcs,
                                            budgetCount = pBudgets.size,
                                            totalBudget = totalB,
                                            currency = proj.currency,
                                            doneTasks = pTasks.count { it.isCompleted },
                                            totalTasks = pTasks.size,
                                            designCount = pDesigns
                                        )
                                    }
                                )
                            }
                        }

                        AssistantTopic.GLOSSARY -> {
                            listOf("Dosificación", "Desperdicio", "Rendimiento de pintura", "Junta de mortero", "Área neta vs bruta", "Cubicación").forEach { term ->
                                SelectableOptionChip(term, glossaryTerm == term, {
                                    glossaryTerm = term
                                    response = OfflineAssistantEngine.glossaryAnswer(term)
                                }, Modifier.fillMaxWidth())
                                Spacer(Modifier.height(6.dp))
                            }
                        }
                    }
                }
            }

            response?.let { res ->
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.5.dp, Orange600)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(res.title, style = MaterialTheme.typography.titleLarge, color = Navy800)
                            Spacer(Modifier.height(8.dp))
                            Text(res.body, style = MaterialTheme.typography.bodyMedium)
                            res.safetyReminder?.let { sr ->
                                Spacer(Modifier.height(10.dp))
                                DisclaimerBanner(text = sr, isWarning = true)
                            }
                            if (res.suggestedRoute != null && res.suggestedRouteLabel != null) {
                                Spacer(Modifier.height(12.dp))
                                Button(
                                    onClick = { onNavigate(res.suggestedRoute) },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = Navy800, contentColor = PureWhite),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(res.suggestedRouteLabel)
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            val fullText = "${res.title}\n\n${res.body}"
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        copyToClipboard(context, res.title, fullText)
                                        Toast.makeText(context, "Copiado al portapapeles", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Copiar")
                                }
                                OutlinedButton(
                                    onClick = { PdfExporter.shareText(context, fullText, res.title) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Compartir")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CheckRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Checkbox(checked = checked, onCheckedChange = onChange)
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}
