package com.example.ui.screens

import android.graphics.Paint
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.local.ProjectEntity
import com.example.data.local.RoomDesignEntity
import com.example.domain.NumberFmt
import com.example.domain.RoomDesignCodec
import com.example.domain.RoomElement
import com.example.domain.RoomElementType
import com.example.ui.components.ConstruyeTopBar
import com.example.ui.components.DisclaimerBanner
import com.example.ui.components.NumberInputField
import com.example.ui.components.ProjectPickerDropdown
import com.example.ui.components.ResultMetricRow
import com.example.ui.components.SectionCard
import com.example.ui.components.SelectableOptionChip
import com.example.ui.components.SoftDivider
import com.example.ui.theme.Navy800
import com.example.ui.theme.Orange600
import com.example.ui.theme.PureWhite

@Composable
fun RoomDesignerScreen(
    designs: List<RoomDesignEntity>,
    projects: List<ProjectEntity>,
    onBack: () -> Unit,
    onSaveDesign: (RoomDesignEntity) -> Unit,
    onDeleteDesign: (RoomDesignEntity) -> Unit
) {
    val context = LocalContext.current
    var currentId by remember { mutableStateOf(0L) }
    var designName by remember { mutableStateOf("Habitación básica") }
    var widthStr by remember { mutableStateOf("4.0") }
    var lengthStr by remember { mutableStateOf("3.5") }
    var heightStr by remember { mutableStateOf("2.6") }
    var selectedProjectId by remember { mutableStateOf(projects.firstOrNull()?.id) }

    val elements = remember {
        mutableStateListOf(
            RoomElement(1L, RoomElementType.DOOR, 0.25f, 1.0f, 0.9f, orientation = 2, label = "Puerta"),
            RoomElement(2L, RoomElementType.WINDOW, 0.5f, 0.0f, 1.2f, orientation = 0, label = "Ventana")
        )
    }

    var addElementDialogType by remember { mutableStateOf<RoomElementType?>(null) }
    var designToDelete by remember { mutableStateOf<RoomDesignEntity?>(null) }

    val roomW = (NumberFmt.parsePositive(widthStr) ?: 4.0).coerceIn(1.0, 25.0)
    val roomL = (NumberFmt.parsePositive(lengthStr) ?: 3.5).coerceIn(1.0, 25.0)
    val roomH = (NumberFmt.parsePositive(heightStr) ?: 2.6).coerceIn(1.8, 6.0)
    val area = NumberFmt.round2(roomW * roomL)
    val perimeter = NumberFmt.round2((roomW + roomL) * 2.0)

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ConstruyeTopBar(
            title = "Diseñador 2D básico",
            subtitle = "Croquis de habitaciones, puertas y ventanas",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                DisclaimerBanner(
                    text = "Croquis orientativo de distribución interior. No genera planos estructurales ni diseños de cimentación, columnas o vigas.",
                    isWarning = true
                )
            }

            // Live 2D Blueprint Canvas
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0D2137)),
                    border = BorderStroke(1.dp, Orange600.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = designName.ifBlank { "Vista 2D" },
                                style = MaterialTheme.typography.titleSmall,
                                color = PureWhite
                            )
                            Text(
                                text = "${NumberFmt.format(area)} m² · Perím. ${NumberFmt.format(perimeter)} m",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFB923C)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        RoomCanvas2D(
                            roomWidthM = roomW.toFloat(),
                            roomLengthM = roomL.toFloat(),
                            elements = elements,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1.2f)
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            LegendDot(color = Color(0xFFF97316), label = "Puerta")
                            LegendDot(color = Color(0xFF38BDF8), label = "Ventana")
                            LegendDot(color = Color.White, label = "Pared int.")
                        }
                    }
                }
            }

            item {
                SectionCard(title = "Dimensiones y guardado", icon = Icons.Rounded.Architecture) {
                    OutlinedTextField(
                        value = designName,
                        onValueChange = { designName = it },
                        label = { Text("Nombre del diseño") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    ProjectPickerDropdown(projects, selectedProjectId, { selectedProjectId = it })
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumberInputField(widthStr, { widthStr = it }, "Ancho (X)", "m", modifier = Modifier.weight(1f))
                        NumberInputField(lengthStr, { lengthStr = it }, "Largo (Y)", "m", modifier = Modifier.weight(1f))
                        NumberInputField(heightStr, { heightStr = it }, "Alto", "m", modifier = Modifier.weight(0.9f))
                    }
                    Spacer(Modifier.height(10.dp))
                    ResultMetricRow("Área de piso", "${NumberFmt.format(area)} m²")
                    ResultMetricRow("Perímetro de paredes", "${NumberFmt.format(perimeter)} m")
                    ResultMetricRow("Área bruta paredes (aprox.)", "${NumberFmt.format(perimeter * roomH)} m²")
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            val clean = designName.trim().ifEmpty { "Habitación ${widthStr}×${lengthStr}" }
                            onSaveDesign(
                                RoomDesignEntity(
                                    id = currentId,
                                    projectId = selectedProjectId,
                                    name = clean,
                                    lengthM = roomL,
                                    widthM = roomW,
                                    heightM = roomH,
                                    elementsData = RoomDesignCodec.encode(elements),
                                    notes = "${elements.size} elemento(s)"
                                )
                            )
                            Toast.makeText(context, "Diseño guardado localmente", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Orange600, contentColor = PureWhite),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (currentId == 0L) "Guardar diseño" else "Actualizar diseño")
                    }
                }
            }

            item {
                SectionCard(title = "Elementos (puertas, ventanas, paredes)") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedButton(
                            onClick = { addElementDialogType = RoomElementType.DOOR },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(2.dp))
                            Text("Puerta", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { addElementDialogType = RoomElementType.WINDOW },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(2.dp))
                            Text("Ventana", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { addElementDialogType = RoomElementType.WALL },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(2.dp))
                            Text("Pared", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                        }
                    }

                    if (elements.isNotEmpty()) {
                        SoftDivider()
                        elements.forEach { el ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${el.type.label}: ${el.label.ifBlank { el.type.label }}", style = MaterialTheme.typography.titleSmall)
                                    val sideText = when {
                                        el.type == RoomElementType.WALL -> if (el.orientation == 0) "Horizontal" else "Vertical"
                                        el.orientation == 0 -> "Pared superior"
                                        el.orientation == 1 -> "Pared derecha"
                                        el.orientation == 2 -> "Pared inferior"
                                        else -> "Pared izquierda"
                                    }
                                    Text(
                                        "${NumberFmt.format(el.sizeM.toDouble())} m · $sideText",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { elements.remove(el) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Quitar elemento", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }

            if (designs.isNotEmpty()) {
                item {
                    Text("Diseños guardados", style = MaterialTheme.typography.titleLarge)
                }
                items(designs, key = { it.id }) { d ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                currentId = d.id
                                designName = d.name
                                widthStr = NumberFmt.format(d.widthM)
                                lengthStr = NumberFmt.format(d.lengthM)
                                heightStr = NumberFmt.format(d.heightM)
                                selectedProjectId = d.projectId
                                elements.clear()
                                elements.addAll(RoomDesignCodec.decode(d.elementsData))
                                Toast.makeText(context, "Diseño cargado", Toast.LENGTH_SHORT).show()
                            },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(d.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${NumberFmt.format(d.widthM)} × ${NumberFmt.format(d.lengthM)} m (${NumberFmt.format(d.widthM * d.lengthM)} m²)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { designToDelete = d }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Eliminar diseño", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    addElementDialogType?.let { type ->
        var sizeStr by remember { mutableStateOf(when (type) { RoomElementType.DOOR -> "0.9"; RoomElementType.WINDOW -> "1.2"; RoomElementType.WALL -> "2.0" }) }
        var orientation by remember { mutableIntStateOf(if (type == RoomElementType.WINDOW) 0 else if (type == RoomElementType.DOOR) 2 else 1) }
        var pos by remember { mutableFloatStateOf(0.5f) }
        var label by remember { mutableStateOf(type.label) }

        AlertDialog(
            onDismissRequest = { addElementDialogType = null },
            title = { Text("Añadir ${type.label.lowercase()}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = label,
                        onValueChange = { label = it },
                        label = { Text("Etiqueta") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    NumberInputField(sizeStr, { sizeStr = it }, "Medida (ancho/largo)", "m")
                    if (type == RoomElementType.WALL) {
                        Text("Orientación", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SelectableOptionChip("Horizontal", orientation == 0, { orientation = 0 }, Modifier.weight(1f))
                            SelectableOptionChip("Vertical", orientation == 1, { orientation = 1 }, Modifier.weight(1f))
                        }
                    } else {
                        Text("Pared donde ubicar", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            SelectableOptionChip("Sup.", orientation == 0, { orientation = 0 }, Modifier.weight(1f))
                            SelectableOptionChip("Der.", orientation == 1, { orientation = 1 }, Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            SelectableOptionChip("Inf.", orientation == 2, { orientation = 2 }, Modifier.weight(1f))
                            SelectableOptionChip("Izq.", orientation == 3, { orientation = 3 }, Modifier.weight(1f))
                        }
                    }
                    Text("Posición (${(pos * 100).toInt()}%)", style = MaterialTheme.typography.labelMedium)
                    Slider(value = pos, onValueChange = { pos = it }, valueRange = 0.15f..0.85f)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val s = (NumberFmt.parsePositive(sizeStr) ?: 0.9).toFloat().coerceAtLeast(0.3f)
                    elements.add(
                        RoomElement(
                            id = System.currentTimeMillis(),
                            type = type,
                            x = if (type == RoomElementType.WALL && orientation == 1) pos else if (orientation == 1) 1f else if (orientation == 3) 0f else pos,
                            y = if (type == RoomElementType.WALL && orientation == 0) pos else if (orientation == 0) 0f else if (orientation == 2) 1f else pos,
                            sizeM = s,
                            orientation = orientation,
                            label = label.trim().ifEmpty { type.label }
                        )
                    )
                    addElementDialogType = null
                }) { Text("Añadir") }
            },
            dismissButton = {
                TextButton(onClick = { addElementDialogType = null }) { Text("Cancelar") }
            }
        )
    }

    designToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { designToDelete = null },
            title = { Text("Eliminar diseño") },
            text = { Text("¿Eliminar \"${target.name}\"?") },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteDesign(target)
                    if (currentId == target.id) currentId = 0L
                    designToDelete = null
                }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { designToDelete = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(modifier = Modifier.size(10.dp), shape = RoundedCornerShape(3.dp), color = color) {}
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = PureWhite.copy(alpha = 0.85f))
    }
}

@Composable
private fun RoomCanvas2D(
    roomWidthM: Float,
    roomLengthM: Float,
    elements: List<RoomElement>,
    modifier: Modifier = Modifier
) {
    val labelPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textSize = 30f
            textAlign = Paint.Align.CENTER
        }
    }
    val subLabelPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#CBD5E1")
            textSize = 24f
            textAlign = Paint.Align.CENTER
        }
    }

    Canvas(modifier = modifier.background(Color(0xFF0A192C), RoundedCornerShape(10.dp))) {
        val pad = 48f
        val availW = (size.width - pad * 2f).coerceAtLeast(20f)
        val availH = (size.height - pad * 2f).coerceAtLeast(20f)
        val scale = minOf(availW / roomWidthM, availH / roomLengthM)
        val rectW = roomWidthM * scale
        val rectH = roomLengthM * scale
        val left = (size.width - rectW) / 2f
        val top = (size.height - rectH) / 2f

        // Subtle blueprint grid
        val gridStep = 28f
        val gridColor = Color.White.copy(alpha = 0.06f)
        var gx = 0f
        while (gx < size.width) {
            drawLine(gridColor, Offset(gx, 0f), Offset(gx, size.height), strokeWidth = 1f)
            gx += gridStep
        }
        var gy = 0f
        while (gy < size.height) {
            drawLine(gridColor, Offset(0f, gy), Offset(size.width, gy), strokeWidth = 1f)
            gy += gridStep
        }

        // Room interior fill
        drawRect(
            color = Color(0xFF153151),
            topLeft = Offset(left, top),
            size = Size(rectW, rectH)
        )

        // Outer walls
        drawRect(
            color = Color.White,
            topLeft = Offset(left, top),
            size = Size(rectW, rectH),
            style = Stroke(width = 7f)
        )

        // Elements: interior walls, doors, windows
        elements.forEach { el ->
            when (el.type) {
                RoomElementType.WALL -> {
                    val lenPx = (el.sizeM * scale).coerceAtMost(if (el.orientation == 0) rectW else rectH)
                    if (el.orientation == 0) {
                        val yPos = top + rectH * el.y
                        val xStart = (left + rectW * el.x - lenPx / 2f).coerceIn(left, left + rectW - lenPx)
                        drawLine(Color.White, Offset(xStart, yPos), Offset(xStart + lenPx, yPos), strokeWidth = 6f)
                    } else {
                        val xPos = left + rectW * el.x
                        val yStart = (top + rectH * el.y - lenPx / 2f).coerceIn(top, top + rectH - lenPx)
                        drawLine(Color.White, Offset(xPos, yStart), Offset(xPos, yStart + lenPx), strokeWidth = 6f)
                    }
                }
                RoomElementType.DOOR -> {
                    val doorColor = Color(0xFFF97316)
                    val lenPx = (el.sizeM * scale).coerceAtMost(minOf(rectW, rectH) * 0.7f)
                    when (el.orientation) {
                        0 -> {
                            val sx = (left + rectW * el.x - lenPx / 2f).coerceIn(left + 4f, left + rectW - lenPx - 4f)
                            drawLine(Color(0xFF153151), Offset(sx, top), Offset(sx + lenPx, top), strokeWidth = 10f)
                            drawLine(doorColor, Offset(sx, top), Offset(sx, top + lenPx * 0.85f), strokeWidth = 5f)
                            drawArc(doorColor, 0f, 90f, false, Offset(sx - lenPx, top - lenPx), Size(lenPx * 2f, lenPx * 2f), style = Stroke(2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))))
                        }
                        1 -> {
                            val sy = (top + rectH * el.y - lenPx / 2f).coerceIn(top + 4f, top + rectH - lenPx - 4f)
                            drawLine(Color(0xFF153151), Offset(left + rectW, sy), Offset(left + rectW, sy + lenPx), strokeWidth = 10f)
                            drawLine(doorColor, Offset(left + rectW, sy), Offset(left + rectW - lenPx * 0.85f, sy), strokeWidth = 5f)
                        }
                        2 -> {
                            val sx = (left + rectW * el.x - lenPx / 2f).coerceIn(left + 4f, left + rectW - lenPx - 4f)
                            drawLine(Color(0xFF153151), Offset(sx, top + rectH), Offset(sx + lenPx, top + rectH), strokeWidth = 10f)
                            drawLine(doorColor, Offset(sx, top + rectH), Offset(sx, top + rectH - lenPx * 0.85f), strokeWidth = 5f)
                        }
                        else -> {
                            val sy = (top + rectH * el.y - lenPx / 2f).coerceIn(top + 4f, top + rectH - lenPx - 4f)
                            drawLine(Color(0xFF153151), Offset(left, sy), Offset(left, sy + lenPx), strokeWidth = 10f)
                            drawLine(doorColor, Offset(left, sy), Offset(left + lenPx * 0.85f, sy), strokeWidth = 5f)
                        }
                    }
                }
                RoomElementType.WINDOW -> {
                    val winColor = Color(0xFF38BDF8)
                    val lenPx = (el.sizeM * scale).coerceAtMost(minOf(rectW, rectH) * 0.75f)
                    when (el.orientation) {
                        0 -> {
                            val sx = (left + rectW * el.x - lenPx / 2f).coerceIn(left + 4f, left + rectW - lenPx - 4f)
                            drawLine(winColor, Offset(sx, top), Offset(sx + lenPx, top), strokeWidth = 9f)
                        }
                        1 -> {
                            val sy = (top + rectH * el.y - lenPx / 2f).coerceIn(top + 4f, top + rectH - lenPx - 4f)
                            drawLine(winColor, Offset(left + rectW, sy), Offset(left + rectW, sy + lenPx), strokeWidth = 9f)
                        }
                        2 -> {
                            val sx = (left + rectW * el.x - lenPx / 2f).coerceIn(left + 4f, left + rectW - lenPx - 4f)
                            drawLine(winColor, Offset(sx, top + rectH), Offset(sx + lenPx, top + rectH), strokeWidth = 9f)
                        }
                        else -> {
                            val sy = (top + rectH * el.y - lenPx / 2f).coerceIn(top + 4f, top + rectH - lenPx - 4f)
                            drawLine(winColor, Offset(left, sy), Offset(left, sy + lenPx), strokeWidth = 9f)
                        }
                    }
                }
            }
        }

        // Dimensions labels
        drawContext.canvas.nativeCanvas.drawText(
            "${NumberFmt.format(roomWidthM.toDouble())} m",
            left + rectW / 2f,
            (top - 16f).coerceAtLeast(24f),
            labelPaint
        )
        drawContext.canvas.nativeCanvas.drawText(
            "${NumberFmt.format(roomLengthM.toDouble())} m",
            (left - 24f).coerceAtLeast(28f),
            top + rectH / 2f,
            subLabelPaint
        )
        drawContext.canvas.nativeCanvas.drawText(
            "${NumberFmt.format((roomWidthM * roomLengthM).toDouble())} m²",
            left + rectW / 2f,
            top + rectH / 2f + 10f,
            subLabelPaint
        )
    }
}
