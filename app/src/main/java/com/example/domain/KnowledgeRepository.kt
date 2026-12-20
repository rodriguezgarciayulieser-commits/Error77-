package com.example.domain

data class KnowledgeArticle(
    val id: String,
    val category: String,
    val title: String,
    val summary: String,
    val points: List<String>,
    val note: String? = null
)

object KnowledgeRepository {
    val categories: List<String> = listOf(
        "Todas",
        "Materiales",
        "Bloques",
        "Mortero",
        "Pintura",
        "Pisos",
        "Medición",
        "Organización",
        "Mantenimiento",
        "Ahorro"
    )

    val articles: List<KnowledgeArticle> = listOf(
        KnowledgeArticle(
            id = "mat_cement",
            category = "Materiales",
            title = "Cemento y arena: cuidados básicos",
            summary = "Cómo conservar y elegir los materiales más comunes en obras pequeñas.",
            points = listOf(
                "Almacena las bolsas de cemento separadas del suelo (sobre tablas) y cubiertas de la lluvia o humedad.",
                "Si el cemento tiene grumos duros que no se deshacen con los dedos, no conviene usarlo para mezclas importantes.",
                "La arena debe estar limpia, sin tierra, hojas ni exceso de sal o residuos orgánicos.",
                "Verifica el peso real de la bolsa (comúnmente 42.5 kg o 50 kg) al comparar precios."
            ),
            note = "Información orientativa. Para usos estructurales consulta siempre a un profesional."
        ),
        KnowledgeArticle(
            id = "blk_types",
            category = "Bloques",
            title = "Tipos de bloques y medidas variables",
            summary = "No todos los bloques miden igual; mide los que realmente compraste antes de calcular.",
            points = listOf(
                "Bloque de 10×20×40 cm: usado frecuentemente en tabiques divisorios ligeros interiores.",
                "Bloque de 15×20×40 cm: formato muy común para cerramientos y divisiones.",
                "Bloque de 20×20×40 cm: mayor espesor; consume más mortero y es más pesado.",
                "Ladrillo artesanal o macizo: las medidas varían bastante por lote, por eso conviene medir varios y promediar."
            )
        ),
        KnowledgeArticle(
            id = "mor_concepts",
            category = "Mortero",
            title = "Conceptos de mortero (no estructural)",
            summary = "Qué influye en la calidad de la mezcla para pega de tabiques y repellos.",
            points = listOf(
                "Mide siempre con el mismo recipiente (balde, lata o pala rasa) para mantener la proporción.",
                "Usa agua limpia y agrégala poco a poco hasta obtener una consistencia trabajable, sin exceso de líquido.",
                "Humedece ligeramente la pared o el bloque antes de pegar o repellar para que no absorban el agua de la mezcla demasiado rápido.",
                "Prepara solo la mezcla que puedas colocar en unos 45–60 minutos."
            ),
            note = "No se recomiendan dosificaciones automáticas para columnas, vigas, cimentaciones ni losas estructurales."
        ),
        KnowledgeArticle(
            id = "pnt_guide",
            category = "Pintura",
            title = "Preparación y rendimiento de pintura",
            summary = "Claves sencillas para lograr un buen acabado gastando menos pintura.",
            points = listOf(
                "Limpia polvo, grasa y pintura suelta antes de aplicar la primera mano.",
                "En superficies nuevas o muy porosas, un sellador/base evita gastar exceso de pintura de color.",
                "Deja secar el tiempo recomendado entre manos antes de repasar.",
                "Una pared rugosa puede consumir entre 20% y 35% más pintura que una pared lisa."
            )
        ),
        KnowledgeArticle(
            id = "flr_guide",
            category = "Pisos",
            title = "Colocación básica de losas",
            summary = "Cómo planificar los cortes y materiales complementarios.",
            points = listOf(
                "Compra todas las cajas o lotes posibles del mismo tono para evitar diferencias visibles.",
                "Agrega 10% de desperdicio en cuartos rectangulares y 12–15% si hay esquinas irregulares o patrón diagonal.",
                "Verifica la nivelación de la base antes de empezar a pegar losas.",
                "Guarda unas pocas losas de repuesto para futuras reparaciones puntuales."
            )
        ),
        KnowledgeArticle(
            id = "mea_guide",
            category = "Medición",
            title = "Cómo medir correctamente un espacio",
            summary = "Buenas prácticas para evitar errores de cálculo y faltantes de material.",
            points = listOf(
                "Usa una cinta métrica firme y mide siempre en la misma unidad (metros o centímetros).",
                "En habitaciones viejas, mide el largo en dos paredes opuestas: a veces no son exactamente iguales.",
                "Anota largo, ancho, alto y tamaño real de cada puerta y ventana en un cuaderno o dentro del proyecto.",
                "No redondees hacia abajo antes de sumar todas las áreas."
            )
        ),
        KnowledgeArticle(
            id = "org_guide",
            category = "Organización",
            title = "Orden de etapas en pequeñas obras",
            summary = "Secuencia práctica para evitar retrabajos y gastos innecesarios.",
            points = listOf(
                "1. Preparación y limpieza del área.",
                "2. Trabajos de albañilería liviana / divisiones.",
                "3. Instalaciones (ejecutadas por personal capacitado cuando involucren electricidad o gas).",
                "4. Repellos y preparación de superficies.",
                "5. Pisos y enchapes.",
                "6. Pintura y limpieza final."
            ),
            note = "Esta secuencia es general y puede variar según cada reparación."
        ),
        KnowledgeArticle(
            id = "mnt_guide",
            category = "Mantenimiento",
            title = "Mantenimiento doméstico preventivo",
            summary = "Revisiones simples para prolongar la vida útil de tu vivienda.",
            points = listOf(
                "Revisa periódicamente grietas finas superficiales y sella antes de que entre agua.",
                "Limpia canales y desagües antes de la temporada de lluvias para evitar filtraciones.",
                "Revisa las juntas de baños y cocinas para evitar humedad detrás de las losas.",
                "Si aparecen grietas anchas, deformaciones o humedad grave en elementos estructurales, pide revisión profesional."
            )
        ),
        KnowledgeArticle(
            id = "sav_guide",
            category = "Ahorro",
            title = "Consejos para ahorrar con recursos limitados",
            summary = "Estrategias prácticas para cuidar cada peso y material.",
            points = listOf(
                "Elabora el presupuesto antes de comprar y actualiza precios localmente.",
                "Evita mezclas excesivas al final de la jornada.",
                "Ordena los bloques y losas en lugares planos y secos para minimizar roturas.",
                "Prioriza primero las filtraciones y reparaciones que protegen la vivienda antes que los acabados estéticos."
            )
        )
    )
}
