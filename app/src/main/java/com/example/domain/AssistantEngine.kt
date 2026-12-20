package com.example.domain

enum class AssistantTopic(val label: String) {
    RECOMMEND("¿Qué calculadora usar?"),
    MISSING_DATA("¿Qué datos me faltan?"),
    MATERIAL_LIST("Generar lista guiada"),
    EXPLAIN_CALC("Explicar una fórmula"),
    SAVING_TIPS("Ahorrar materiales y organizar"),
    PROJECT_SUMMARY("Resumen de proyecto"),
    GLOSSARY("Conceptos básicos")
}

data class AssistantResponse(
    val title: String,
    val body: String,
    val suggestedRoute: String? = null,
    val suggestedRouteLabel: String? = null,
    val safetyReminder: String? = null
)

object OfflineAssistantEngine {

    private val restrictedKeywords = listOf(
        "cimentación", "cimiento", "zapata", "columna", "viga", "losa estructural",
        "muro portante", "pared portante", "demolición", "demoler", "electricidad",
        "tablero eléctrico", "cableado", "gas", "balita", "tubería de gas", "techo estructural"
    )

    fun checkRestrictedSafety(query: String): String? {
        val lower = query.lowercase()
        val matched = restrictedKeywords.any { lower.contains(it) }
        return if (matched) {
            "Por seguridad, ConstruyeIA no genera instrucciones ni cálculos para cimentaciones, columnas, vigas, losas estructurales, muros portantes, electricidad, gas o demoliciones. En esos casos se recomienda la evaluación de un profesional cualificado y el cumplimiento de las normas locales aplicables."
        } else {
            null
        }
    }

    fun recommendTool(goal: String): AssistantResponse {
        val safety = checkRestrictedSafety(goal)
        if (safety != null) {
            return AssistantResponse(
                title = "Trabajo que requiere evaluación profesional",
                body = "Has mencionado un elemento estructural, instalación riesgosa o demolición. Esta herramienta se enfoca únicamente en reparaciones sencillas, acabados y obras no estructurales.",
                safetyReminder = safety
            )
        }
        val q = goal.lowercase()
        return when {
            q.contains("bloque") || q.contains("ladrillo") || q.contains("pared") || q.contains("muro") || q.contains("tabique") -> {
                AssistantResponse(
                    title = "Usa: Calculadora de Paredes o Bloques",
                    body = "Si conoces el largo, alto y aberturas (puertas y ventanas), usa la Calculadora de Paredes para obtener el área neta, bloques y mortero de pega.\n\nSi solo tienes el área total en m² y quieres comparar formatos o peso aproximado, usa la Calculadora de Bloques.",
                    suggestedRoute = "calc_wall",
                    suggestedRouteLabel = "Abrir Calculadora de Paredes",
                    safetyReminder = "Aplica solo para paredes divisorias o estimaciones generales no estructurales."
                )
            }
            q.contains("piso") || q.contains("losa") || q.contains("cerámica") || q.contains("azulejo") || q.contains("baldosa") -> {
                AssistantResponse(
                    title = "Usa: Calculadora de Pisos",
                    body = "Mide largo y ancho del local, tamaño de la losa (en cm) y junta. Agrega entre 10% y 15% de desperdicio por cortes, especialmente si el local es pequeño o lleva colocación diagonal.",
                    suggestedRoute = "calc_floor",
                    suggestedRouteLabel = "Abrir Calculadora de Pisos"
                )
            }
            q.contains("pint") || q.contains("color") || q.contains("mano") || q.contains("brocha") -> {
                AssistantResponse(
                    title = "Usa: Calculadora de Pintura",
                    body = "Anota el largo de cada pared, la altura y descuenta puertas/ventanas. Revisa el rendimiento en el envase (m²/L) y selecciona el tipo de superficie (lisa, rugosa o porosa).",
                    suggestedRoute = "calc_paint",
                    suggestedRouteLabel = "Abrir Calculadora de Pintura"
                )
            }
            q.contains("mortero") || q.contains("mezcla") || q.contains("repello") || q.contains("cemento") || q.contains("arena") -> {
                AssistantResponse(
                    title = "Usa: Calculadora de Mortero",
                    body = "Indica el volumen aproximado (en m³) y la proporción de cemento y arena según el trabajo (pega de tabiques o repello). Recuerda que el agua mostrada es orientativa.",
                    suggestedRoute = "calc_mortar",
                    suggestedRouteLabel = "Abrir Calculadora de Mortero",
                    safetyReminder = "No usar estas dosificaciones para elementos portantes o estructurales."
                )
            }
            q.contains("presup") || q.contains("costo") || q.contains("precio") || q.contains("dinero") || q.contains("pdf") -> {
                AssistantResponse(
                    title = "Usa: Presupuestos",
                    body = "Añade materiales con cantidades y precios actuales de tu zona, suma mano de obra, transporte y otros gastos, aplica descuentos si corresponde y expórtalo a PDF para compartir.",
                    suggestedRoute = "budgets",
                    suggestedRouteLabel = "Abrir Presupuestos"
                )
            }
            q.contains("plano") || q.contains("diseñ") || q.contains("habitación") || q.contains("cuarto") || q.contains("distribu") -> {
                AssistantResponse(
                    title = "Usa: Diseñador de Habitaciones",
                    body = "Crea una vista 2D básica con largo, ancho, paredes interiores, puertas y ventanas para organizar mejor el espacio antes de comprar materiales.",
                    suggestedRoute = "room_designer",
                    suggestedRouteLabel = "Abrir Diseñador 2D",
                    safetyReminder = "Es un croquis de distribución, no un plano estructural."
                )
            }
            q.contains("plan") || q.contains("etapa") || q.contains("tarea") || q.contains("organizar") || q.contains("orden") -> {
                AssistantResponse(
                    title = "Usa: Planificador de Obras",
                    body = "Organiza tus tareas por etapas (preparación, limpieza, paredes, terminaciones, pintura), añade notas y fechas y marca el avance real.",
                    suggestedRoute = "planner",
                    suggestedRouteLabel = "Abrir Planificador"
                )
            }
            else -> {
                AssistantResponse(
                    title = "Usa: Calculadora de Materiales",
                    body = "Para estimar rápidamente superficie (m²), volumen (m³) y cantidades básicas a partir de largo, ancho y alto/espesor, comienza con la Calculadora de Materiales.",
                    suggestedRoute = "calc_materials",
                    suggestedRouteLabel = "Abrir Calculadora de Materiales"
                )
            }
        }
    }

    fun checkMissingData(taskType: String, hasDimensions: Boolean, hasOpenings: Boolean, hasUnitSizes: Boolean, hasPrices: Boolean, hasWaste: Boolean): AssistantResponse {
        val missing = mutableListOf<String>()
        if (!hasDimensions) missing += "• Medidas principales (largo, ancho y/o altura en la misma unidad)."
        if (taskType in listOf("Pared", "Pintura") && !hasOpenings) {
            missing += "• Área aproximada de puertas y ventanas a descontar."
        }
        if (taskType in listOf("Pared", "Piso") && !hasUnitSizes) {
            missing += "• Dimensiones reales del bloque o la losa disponible (y ancho de junta)."
        }
        if (!hasWaste) missing += "• Porcentaje de desperdicio (habitual: 5–10% paredes, 10–15% pisos)."
        if (!hasPrices) missing += "• Precios locales actualizados (cemento, arena, bloques, pintura o losas) en tu moneda."

        val body = if (missing.isEmpty()) {
            "¡Tienes los datos esenciales para hacer una buena estimación de '$taskType'!\n\nConsejo: verifica las medidas dos veces en el sitio (esquinas y desniveles) antes de comprar materiales."
        } else {
            "Para calcular '$taskType' con menor error, te falta definir:\n\n${missing.joinToString("\n")}\n\nSugerencia: anota tus precios reales en Ajustes para que las calculadoras estimen los costos automáticamente."
        }
        return AssistantResponse(
            title = if (missing.isEmpty()) "Datos listos" else "Datos faltantes detectados (${missing.size})",
            body = body
        )
    }

    fun buildGuidedMaterialList(
        workLabel: String,
        lengthM: Double,
        heightOrWidthM: Double,
        wastePercent: Double,
        currency: String
    ): AssistantResponse {
        if (lengthM <= 0 || heightOrWidthM <= 0) {
            return AssistantResponse("Faltan medidas", "Introduce largo y ancho/altura mayores que cero.")
        }
        val area = lengthM * heightOrWidthM
        val areaW = area * (1.0 + wastePercent / 100.0)
        val body = when (workLabel) {
            "Pared divisoria no portante" -> {
                val blocks = kotlin.math.ceil(areaW * 12.5).toInt()
                val mortarM3 = NumberFmt.round3(areaW * 0.025)
                val cementBags = kotlin.math.ceil((mortarM3 * 1.3 / 6.0) / 0.030).toInt().coerceAtLeast(1)
                val sandM3 = NumberFmt.round2(mortarM3 * 1.3 * 5.0 / 6.0)
                """
                Lista orientativa para pared de ${NumberFmt.format(lengthM)} × ${NumberFmt.format(heightOrWidthM)} m (${NumberFmt.format(area)} m² netos, +${NumberFmt.format(wastePercent, 0)}% desperdicio):
                
                • Bloques ref. 15×20×40 cm: $blocks u
                • Cemento para pega (ref. 1:5): $cementBags bolsas aprox.
                • Arena para pega: $sandM3 m³ aprox.
                • Agua: ~${cementBags * 22} L (orientativa)
                • Hilo, plomada, nivel, cuchara y regla
                
                Moneda configurada: $currency (introduce precios en Presupuestos para ver el costo exacto).
                """.trimIndent()
            }
            "Piso / Enlosado" -> {
                val tiles40 = kotlin.math.ceil(areaW / 0.16).toInt()
                val adhesiveBags = kotlin.math.ceil(areaW * 4.5 / 25.0).toInt()
                """
                Lista orientativa para piso de ${NumberFmt.format(lengthM)} × ${NumberFmt.format(heightOrWidthM)} m (${NumberFmt.format(area)} m², +${NumberFmt.format(wastePercent, 0)}% desperdicio):
                
                • Losas ref. 40×40 cm: $tiles40 u (revisa el formato real que compres)
                • Mortero cola / pegamento: $adhesiveBags bolsas de 25 kg aprox.
                • Material para juntas / lechada
                • Separadores/crucetas, llana dentada y nivel
                
                Moneda configurada: $currency.
                """.trimIndent()
            }
            else -> {
                val liters = NumberFmt.round2((areaW * 2.0) / 9.0)
                """
                Lista orientativa para pintar ${NumberFmt.format(lengthM)} × ${NumberFmt.format(heightOrWidthM)} m (${NumberFmt.format(area)} m², 2 manos, +${NumberFmt.format(wastePercent, 0)}% desperdicio):
                
                • Pintura (rend. ref. 9 m²/L): $liters L (~${NumberFmt.format(liters / 3.785, 1)} gal)
                • Sellador o base (recomendado si la pared es nueva/porosa)
                • Lija fina, masilla para grietas superficiales y cinta
                • Rodillo, brocha para recortes y bandeja
                
                Moneda configurada: $currency.
                """.trimIndent()
            }
        }
        return AssistantResponse(
            title = "Lista generada: $workLabel",
            body = body,
            safetyReminder = "Cantidades aproximadas para pequeñas obras y reparaciones. Verifica dimensiones reales antes de comprar."
        )
    }

    fun explainFormula(topic: String): AssistantResponse {
        val text = when (topic) {
            "Bloques y paredes" -> """
                1) Área total = Largo × Altura.
                2) Área neta = Área total − (Área puertas + Área ventanas).
                3) Área efectiva de 1 bloque = (Largo bloque + junta) × (Alto bloque + junta), en metros.
                4) Bloques por m² = 1 / Área efectiva.
                5) Total con desperdicio = redondear arriba(Área neta × Bloques/m² × (1 + %desperdicio/100)).
                
                ¿Por qué se suma la junta? Porque el mortero entre bloques ocupa espacio y reduce la cantidad de bloques necesarios.
            """.trimIndent()
            "Pisos y losas" -> """
                1) Área = Largo × Ancho.
                2) Área losa efectiva = (Largo losa + junta) × (Ancho losa + junta), en metros.
                3) Losas = redondear arriba((Área × (1 + %desperdicio/100)) / Área losa efectiva).
                
                Se suele agregar 10% en cuartos rectangulares y hasta 15% si hay muchos cortes o diseño diagonal.
            """.trimIndent()
            "Pintura" -> """
                1) Área bruta = Suma de largos de paredes × Altura.
                2) Área neta = Área bruta − Aberturas.
                3) Litros = (Área neta × Manos / Rendimiento por litro) × Factor de superficie × (1 + %desperdicio/100).
                
                Superficies rugosas o sin sellar consumen entre 25% y 35% más pintura.
            """.trimIndent()
            else -> """
                1) Volumen con desperdicio = Volumen base × (1 + %desperdicio/100).
                2) Volumen seco aprox. = Volumen húmedo × 1.30 (ajuste por compactación).
                3) Según proporción Cemento:Arena (ej. 1:4 = 5 partes):
                   • Cemento = Volumen seco × (1/5)
                   • Arena = Volumen seco × (4/5)
                4) Bolsas = redondear arriba(Volumen cemento / 0.030 m³ aprox.).
                
                El agua se ajusta en obra poco a poco según la humedad de la arena.
            """.trimIndent()
        }
        return AssistantResponse("Explicación: $topic", text)
    }

    fun savingTips(): AssistantResponse = AssistantResponse(
        title = "Ahorro de materiales y organización (recursos limitados)",
        body = """
            • Mide dos veces y compra por etapas: evita almacenar cemento abierto o en contacto con el suelo/humedad.
            • Protege las losas y bloques al descargar: un buen manejo reduce roturas de 5% a 10%.
            • Compara precios por unidad real (ej. precio por m² o por bolsa según peso real de 42.5 kg vs 50 kg).
            • Prepara mezclas pequeñas: haz solo el mortero que puedas usar en ~45–60 minutos para no desperdiciar cemento.
            • Usa tapas o sellador antes de pintar paredes nuevas: ahorras hasta una mano completa de pintura cara.
            • Reutiliza restos sanos de bloque para remates pequeños y organiza recortes de losas para zócalos o rincones.
            • Lleva registro diario en "Presupuestos" y "Planificador" para detectar gastos extra a tiempo.
        """.trimIndent()
    )

    fun projectSummary(
        projectName: String,
        status: String,
        calcCount: Int,
        budgetCount: Int,
        totalBudget: Double,
        currency: String,
        doneTasks: Int,
        totalTasks: Int,
        designCount: Int
    ): AssistantResponse {
        val progress = if (totalTasks > 0) (doneTasks * 100) / totalTasks else 0
        val nextStep = when {
            calcCount == 0 -> "Empieza realizando un cálculo de materiales, pared o piso."
            budgetCount == 0 -> "Crea un presupuesto con los precios locales reales."
            totalTasks == 0 -> "Agrega etapas en el Planificador para controlar el avance."
            progress < 100 -> "Tienes ${totalTasks - doneTasks} tarea(s) pendiente(s) por completar."
            else -> "¡Todas las tareas registradas están completas! Revisa notas y gastos finales."
        }
        return AssistantResponse(
            title = "Resumen: $projectName",
            body = """
                Estado: $status
                Progreso del planificador: $doneTasks/$totalTasks tareas ($progress%)
                Cálculos guardados: $calcCount
                Presupuestos: $budgetCount (suma ref.: ${NumberFmt.money(totalBudget, currency)})
                Diseños 2D: $designCount
                
                Siguiente paso sugerido:
                $nextStep
            """.trimIndent()
        )
    }

    fun glossaryAnswer(term: String): AssistantResponse {
        val text = when (term) {
            "Dosificación" -> "Es la proporción entre los componentes de una mezcla (por ejemplo 1:4 = 1 parte de cemento por 4 de arena medidas en el mismo recipiente). Siempre debe medirse en volumen seco uniforme."
            "Desperdicio" -> "Porcentaje adicional para cubrir recortes, roturas, desniveles y restos de mezcla en cubos o herramientas. Evita quedarte corto a mitad del trabajo."
            "Rendimiento de pintura" -> "Es cuántos metros cuadrados cubre 1 litro en 1 mano. Depende de la calidad de la pintura, el rodillo y si la pared está lisa o porosa."
            "Junta de mortero" -> "Capa de mezcla entre bloque y bloque (o entre losas). Para bloques suele rondar 1.0 a 1.5 cm; en losas de piso, entre 2 y 5 mm."
            "Área neta vs bruta" -> "Área bruta es el total de la pared (largo × alto). Área neta es la bruta menos puertas y ventanas."
            else -> "Cubicar es medir y calcular superficies (m²), volúmenes (m³) y cantidades estimadas de materiales antes de comenzar una obra o reparación."
        }
        return AssistantResponse("Concepto: $term", text)
    }
}
