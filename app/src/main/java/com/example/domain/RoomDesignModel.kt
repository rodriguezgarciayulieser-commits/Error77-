package com.example.domain

enum class RoomElementType(val label: String) {
    DOOR("Puerta"),
    WINDOW("Ventana"),
    WALL("Pared interior")
}

data class RoomElement(
    val id: Long,
    val type: RoomElementType,
    /** Normalized position 0f..1f along room width (X) */
    val x: Float,
    /** Normalized position 0f..1f along room length (Y) */
    val y: Float,
    /** Width/length of element in meters */
    val sizeM: Float,
    /** Wall side for doors/windows: 0=Top(N), 1=Right(E), 2=Bottom(S), 3=Left(W), or 0=Horizontal/1=Vertical for interior walls */
    val orientation: Int = 0,
    val label: String = ""
)

object RoomDesignCodec {
    fun encode(elements: List<RoomElement>): String {
        return elements.joinToString(";") { el ->
            val safeLabel = el.label.replace("|", " ").replace(";", " ")
            "${el.id}|${el.type.name}|${el.x}|${el.y}|${el.sizeM}|${el.orientation}|$safeLabel"
        }
    }

    fun decode(data: String): List<RoomElement> {
        if (data.isBlank()) return emptyList()
        return data.split(";").mapNotNull { chunk ->
            val parts = chunk.split("|")
            if (parts.size < 6) return@mapNotNull null
            val type = runCatching { RoomElementType.valueOf(parts[1]) }.getOrNull() ?: return@mapNotNull null
            RoomElement(
                id = parts[0].toLongOrNull() ?: System.nanoTime(),
                type = type,
                x = parts[2].toFloatOrNull()?.coerceIn(0f, 1f) ?: 0.5f,
                y = parts[3].toFloatOrNull()?.coerceIn(0f, 1f) ?: 0.5f,
                sizeM = parts[4].toFloatOrNull()?.coerceIn(0.3f, 20f) ?: 0.9f,
                orientation = parts[5].toIntOrNull() ?: 0,
                label = parts.getOrNull(6).orEmpty()
            )
        }
    }
}
