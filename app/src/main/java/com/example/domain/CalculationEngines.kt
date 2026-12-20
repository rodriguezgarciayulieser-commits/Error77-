package com.example.domain

import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToLong

sealed class CalcResult<out T> {
    data class Success<T>(val data: T) : CalcResult<T>()
    data class Error(val message: String) : CalcResult<Nothing>()
}

object NumberFmt {
    fun round2(value: Double): Double = (value * 100.0).roundToLong() / 100.0
    fun round3(value: Double): Double = (value * 1000.0).roundToLong() / 1000.0

    fun format(value: Double, decimals: Int = 2): String {
        if (value.isNaN() || value.isInfinite()) return "0"
        val formatStr = "%.${decimals}f"
        return String.format(java.util.Locale.US, formatStr, value)
            .trimEnd('0')
            .trimEnd('.')
            .ifEmpty { "0" }
    }

    fun money(value: Double, currency: String): String {
        val safe = if (value.isNaN() || value.isInfinite()) 0.0 else value
        val formatted = String.format(java.util.Locale.US, "%,.2f", safe)
        return "$formatted $currency"
    }

    fun parsePositive(input: String): Double? {
        val normalized = input.trim().replace(',', '.')
        if (normalized.isEmpty()) return null
        val value = normalized.toDoubleOrNull() ?: return null
        return if (value >= 0.0 && value.isFinite()) value else null
    }
}

enum class LengthUnit(val label: String, val symbol: String, val toMeters: Double) {
    METERS("Metros (m)", "m", 1.0),
    CENTIMETERS("Centímetros (cm)", "cm", 0.01)
}

// -----------------------------------------------------------------------------
// 1. CALCULADORA DE MATERIALES
// -----------------------------------------------------------------------------
enum class GeneralWorkType(val label: String, val note: String) {
    PISO_RUSTICO("Firme / Piso no estructural", "Estimación referencial de cemento y arena para nivelación o capa de terminación."),
    REPELIO("Repello / Enlucido de pared", "Estimación aproximada para recubrimiento de muros."),
    PARED_LIVIANA("Tabique / Pared divisoria", "Estimación referencial de bloques y mortero de pega (no portante)."),
    ALMACENAMIENTO("Cubicación general", "Cálculo puro de superficie y volumen para cuantificar cualquier material.")
}

data class MaterialCalcInput(
    val projectName: String,
    val lengthRaw: Double,
    val widthRaw: Double,
    val heightOrThicknessRaw: Double,
    val unit: LengthUnit,
    val workType: GeneralWorkType,
    val wastePercent: Double,
    val includeCement: Boolean,
    val includeSand: Boolean,
    val includeBlocks: Boolean,
    val includePaint: Boolean,
    val cementBagKg: Double = 42.5,
    val cementBagPrice: Double = 0.0,
    val sandM3Price: Double = 0.0,
    val blockPrice: Double = 0.0,
    val paintLiterPrice: Double = 0.0
)

data class MaterialLineResult(
    val name: String,
    val quantityText: String,
    val unit: String,
    val cost: Double
)

data class MaterialCalcOutput(
    val lengthM: Double,
    val widthM: Double,
    val heightM: Double,
    val surfaceM2: Double,
    val volumeM3: Double,
    val volumeWithWasteM3: Double,
    val surfaceWithWasteM2: Double,
    val wastePercent: Double,
    val lines: List<MaterialLineResult>,
    val totalCost: Double,
    val warningNote: String
)

// -----------------------------------------------------------------------------
// 2. CALCULADORA DE PAREDES
// -----------------------------------------------------------------------------
data class WallBlockPreset(val name: String, val lengthCm: Double, val heightCm: Double, val thicknessCm: Double)

val defaultBlockPresets = listOf(
    WallBlockPreset("Bloque 15×20×40 (Común)", 40.0, 20.0, 15.0),
    WallBlockPreset("Bloque 10×20×40 (Tabique)", 40.0, 20.0, 10.0),
    WallBlockPreset("Bloque 20×20×40", 40.0, 20.0, 20.0),
    WallBlockPreset("Ladrillo 6×12×24", 24.0, 6.0, 12.0),
    WallBlockPreset("Personalizado", 40.0, 20.0, 15.0)
)

data class WallCalcInput(
    val lengthM: Double,
    val heightM: Double,
    val wallThicknessCm: Double,
    val blockType: String,
    val blockLengthCm: Double,
    val blockHeightCm: Double,
    val jointCm: Double,
    val doorWidthM: Double,
    val doorHeightM: Double,
    val doorCount: Int,
    val windowWidthM: Double,
    val windowHeightM: Double,
    val windowCount: Int,
    val wastePercent: Double,
    val blockUnitPrice: Double,
    val mortarM3Price: Double
)

data class WallCalcOutput(
    val grossAreaM2: Double,
    val doorsAreaM2: Double,
    val windowsAreaM2: Double,
    val openingsAreaM2: Double,
    val netAreaM2: Double,
    val blocksPerM2: Double,
    val blocksExact: Double,
    val blocksWithWaste: Int,
    val mortarVolumeM3: Double,
    val blockCost: Double,
    val mortarCost: Double,
    val totalCost: Double,
    val notes: String
)

// -----------------------------------------------------------------------------
// 3. CALCULADORA DE PISOS
// -----------------------------------------------------------------------------
enum class TilePriceMode(val label: String) {
    PER_UNIT("Por losa / unidad"),
    PER_M2("Por m²")
}

data class FloorCalcInput(
    val roomLengthM: Double,
    val roomWidthM: Double,
    val tileLengthCm: Double,
    val tileWidthCm: Double,
    val jointMm: Double,
    val wastePercent: Double,
    val priceMode: TilePriceMode,
    val tilePrice: Double,
    val extraMaterialCost: Double,
    val adhesiveKgPerM2: Double = 4.5,
    val bagKg: Double = 25.0
)

data class FloorCalcOutput(
    val areaM2: Double,
    val areaWithWasteM2: Double,
    val singleTileAreaM2: Double,
    val tilesExact: Double,
    val tilesWithWaste: Int,
    val estimatedAdhesiveBags: Int,
    val tileCost: Double,
    val extraCost: Double,
    val totalCost: Double
)

// -----------------------------------------------------------------------------
// 4. CALCULADORA DE PINTURA
// -----------------------------------------------------------------------------
enum class SurfaceType(val label: String, val factor: Double, val tip: String) {
    LISA("Lisa / Repellada fina", 1.0, "Consumo estándar. Una base selladora mejora el acabado."),
    RUGOSA("Rugosa / Repello rústico", 1.25, "Absorbe más pintura; se estima ~25% adicional."),
    REPINTADO("Repintado (mismo tono)", 0.9, "Suele rendir un poco más si la superficie está limpia y seca."),
    POROSA("Bloque o yeso sin sellar", 1.35, "Muy absorbente; se recomienda aplicar imprimación primero.")
}

data class PaintCalcInput(
    val wallLengthsM: List<Double>,
    val wallHeightM: Double,
    val openingsAreaM2: Double,
    val coverageM2PerLiter: Double,
    val coats: Int,
    val surfaceType: SurfaceType,
    val wastePercent: Double,
    val pricePerLiter: Double
)

data class PaintCalcOutput(
    val grossAreaM2: Double,
    val openingsAreaM2: Double,
    val netAreaM2: Double,
    val totalPaintAreaM2: Double,
    val litersExact: Double,
    val litersWithWaste: Double,
    val gallonsApprox: Double,
    val totalCost: Double
)

// -----------------------------------------------------------------------------
// 5. CALCULADORA DE MORTERO
// -----------------------------------------------------------------------------
enum class MortarWorkType(
    val label: String,
    val defaultCementParts: Double,
    val defaultSandParts: Double,
    val note: String
) {
    PEGA_TABIQUE("Pega de tabiques / bloques no portantes", 1.0, 5.0, "Referencia habitual orientativa (1:5). NO apta para elementos estructurales."),
    REPELLO_EXTERIOR("Repello / enlucido general", 1.0, 4.0, "Referencia habitual orientativa (1:4). Ajustar según arena disponible."),
    REPELLO_INTERIOR("Enlucido fino interior", 1.0, 6.0, "Referencia suave orientativa (1:6)."),
    PERSONALIZADA("Dosificación personalizada", 1.0, 4.0, "Defina manualmente las partes de cemento y arena.")
}

data class MortarCalcInput(
    val volumeM3: Double,
    val workType: MortarWorkType,
    val cementParts: Double,
    val sandParts: Double,
    val wastePercent: Double,
    val waterLitersPerBag: Double = 22.0,
    val bagVolumeLiters: Double = 30.0, // ~42.5 kg cement yields ~28-30 L loose
    val cementBagPrice: Double = 0.0,
    val sandM3Price: Double = 0.0
)

data class MortarCalcOutput(
    val baseVolumeM3: Double,
    val volumeWithWasteM3: Double,
    val cementBagsExact: Double,
    val cementBagsRounded: Int,
    val sandM3: Double,
    val waterLitersApprox: Double,
    val ratioLabel: String,
    val cementCost: Double,
    val sandCost: Double,
    val totalCost: Double,
    val safetyNote: String
)

// -----------------------------------------------------------------------------
// 6. CALCULADORA DE BLOQUES (comparador / desglose detallado)
// -----------------------------------------------------------------------------
data class BlockCalcInput(
    val areaM2: Double,
    val blockLengthCm: Double,
    val blockHeightCm: Double,
    val blockThicknessCm: Double,
    val jointCm: Double,
    val wastePercent: Double,
    val unitPrice: Double,
    val unitWeightKg: Double
)

data class BlockCalcOutput(
    val areaM2: Double,
    val effectiveUnitAreaM2: Double,
    val blocksPerM2: Double,
    val blocksNet: Double,
    val blocksWithWaste: Int,
    val mortarPerM2Liters: Double,
    val totalMortarLiters: Double,
    val totalWeightKg: Double,
    val totalCost: Double
)

// -----------------------------------------------------------------------------
// PURE CALCULATION FUNCTIONS
// -----------------------------------------------------------------------------
object ConstructionCalculators {

    fun calculateGeneralMaterials(input: MaterialCalcInput): CalcResult<MaterialCalcOutput> {
        if (input.lengthRaw <= 0 || input.widthRaw <= 0 || input.heightOrThicknessRaw <= 0) {
            return CalcResult.Error("Introduce valores positivos para largo, ancho y alto/espesor.")
        }
        if (input.wastePercent < 0 || input.wastePercent > 50) {
            return CalcResult.Error("El desperdicio debe estar entre 0% y 50%.")
        }
        val l = input.lengthRaw * input.unit.toMeters
        val w = input.widthRaw * input.unit.toMeters
        val h = input.heightOrThicknessRaw * input.unit.toMeters
        val surface = NumberFmt.round3(l * w)
        val volume = NumberFmt.round3(l * w * h)
        val factor = 1.0 + (input.wastePercent / 100.0)
        val surfWaste = NumberFmt.round3(surface * factor)
        val volWaste = NumberFmt.round3(volume * factor)

        val lines = mutableListOf<MaterialLineResult>()
        var totalCost = 0.0

        when (input.workType) {
            GeneralWorkType.PISO_RUSTICO, GeneralWorkType.REPELIO -> {
                // Orientative non-structural mortar/screed breakdown (ratio ~1:4 by volume, dry expansion factor 1.3)
                val dryVol = volWaste * 1.30
                val cementVol = dryVol / 5.0
                val sandVol = dryVol * (4.0 / 5.0)
                val bags = ceil(cementVol / 0.030).toInt().coerceAtLeast(if (input.includeCement) 1 else 0)
                if (input.includeCement) {
                    val c = NumberFmt.round2(bags * max(0.0, input.cementBagPrice))
                    totalCost += c
                    lines += MaterialLineResult(
                        "Cemento (aprox. bolsas ${NumberFmt.format(input.cementBagKg, 1)} kg)",
                        bags.toString(),
                        "bolsas",
                        c
                    )
                }
                if (input.includeSand) {
                    val sM3 = NumberFmt.round2(sandVol)
                    val c = NumberFmt.round2(sM3 * max(0.0, input.sandM3Price))
                    totalCost += c
                    lines += MaterialLineResult("Arena", NumberFmt.format(sM3, 2), "m³", c)
                }
                val waterL = NumberFmt.round2(bags * 22.0)
                lines += MaterialLineResult("Agua (orientativa)", NumberFmt.format(waterL, 0), "L", 0.0)
            }
            GeneralWorkType.PARED_LIVIANA -> {
                // Assume area = largo * alto (or largo * ancho if alto is thickness)
                val wallArea = max(l * h, l * w) * factor
                val blocks = ceil(wallArea * 12.5).toInt()
                val mortarM3 = NumberFmt.round2(wallArea * 0.025)
                if (input.includeBlocks) {
                    val c = NumberFmt.round2(blocks * max(0.0, input.blockPrice))
                    totalCost += c
                    lines += MaterialLineResult("Bloques ref. 15×20×40 (aprox.)", blocks.toString(), "u", c)
                }
                if (input.includeCement) {
                    val bags = ceil((mortarM3 * 1.30 / 6.0) / 0.030).toInt().coerceAtLeast(1)
                    val c = NumberFmt.round2(bags * max(0.0, input.cementBagPrice))
                    totalCost += c
                    lines += MaterialLineResult("Cemento para pega (aprox.)", bags.toString(), "bolsas", c)
                }
                if (input.includeSand) {
                    val sandM3 = NumberFmt.round2(mortarM3 * 1.30 * (5.0 / 6.0))
                    val c = NumberFmt.round2(sandM3 * max(0.0, input.sandM3Price))
                    totalCost += c
                    lines += MaterialLineResult("Arena para pega (aprox.)", NumberFmt.format(sandM3, 2), "m³", c)
                }
            }
            GeneralWorkType.ALMACENAMIENTO -> {
                if (input.includeCement) {
                    val refBags = ceil((volWaste * 1.30 / 5.0) / 0.030).toInt()
                    val c = NumberFmt.round2(refBags * max(0.0, input.cementBagPrice))
                    totalCost += c
                    lines += MaterialLineResult("Ref. Cemento (1:4 orientativo)", refBags.toString(), "bolsas", c)
                }
                if (input.includeSand) {
                    val sand = NumberFmt.round2(volWaste)
                    val c = NumberFmt.round2(sand * max(0.0, input.sandM3Price))
                    totalCost += c
                    lines += MaterialLineResult("Volumen árido / material suelto", NumberFmt.format(sand, 2), "m³", c)
                }
                if (input.includeBlocks) {
                    val blocks = ceil(surfWaste * 12.5).toInt()
                    val c = NumberFmt.round2(blocks * max(0.0, input.blockPrice))
                    totalCost += c
                    lines += MaterialLineResult("Ref. Bloques (12.5 u/m²)", blocks.toString(), "u", c)
                }
            }
        }

        if (input.includePaint) {
            val liters = NumberFmt.round2((surfWaste * 2.0) / 9.0) // 2 coats, ~9 m2/L
            val c = NumberFmt.round2(liters * max(0.0, input.paintLiterPrice))
            totalCost += c
            lines += MaterialLineResult("Pintura (2 manos, ~9 m²/L)", NumberFmt.format(liters, 2), "L", c)
        }

        return CalcResult.Success(
            MaterialCalcOutput(
                lengthM = NumberFmt.round3(l),
                widthM = NumberFmt.round3(w),
                heightM = NumberFmt.round3(h),
                surfaceM2 = surface,
                volumeM3 = volume,
                volumeWithWasteM3 = volWaste,
                surfaceWithWasteM2 = surfWaste,
                wastePercent = input.wastePercent,
                lines = lines,
                totalCost = NumberFmt.round2(totalCost),
                warningNote = "Estimación orientativa. No sustituye un cálculo técnico para elementos estructurales."
            )
        )
    }

    fun calculateWall(input: WallCalcInput): CalcResult<WallCalcOutput> {
        if (input.lengthM <= 0 || input.heightM <= 0) {
            return CalcResult.Error("El largo y la altura de la pared deben ser mayores que cero.")
        }
        if (input.blockLengthCm <= 0 || input.blockHeightCm <= 0 || input.wallThicknessCm <= 0) {
            return CalcResult.Error("Las dimensiones del bloque y el espesor deben ser mayores que cero.")
        }
        if (input.jointCm < 0 || input.jointCm > 5) {
            return CalcResult.Error("La junta debe estar entre 0 y 5 cm.")
        }
        if (input.wastePercent < 0 || input.wastePercent > 50) {
            return CalcResult.Error("El desperdicio debe estar entre 0% y 50%.")
        }
        if (input.doorCount < 0 || input.windowCount < 0) {
            return CalcResult.Error("La cantidad de aberturas no puede ser negativa.")
        }

        val grossArea = input.lengthM * input.heightM
        val doorsArea = if (input.doorCount > 0) input.doorWidthM.coerceAtLeast(0.0) * input.doorHeightM.coerceAtLeast(0.0) * input.doorCount else 0.0
        val windowsArea = if (input.windowCount > 0) input.windowWidthM.coerceAtLeast(0.0) * input.windowHeightM.coerceAtLeast(0.0) * input.windowCount else 0.0
        val openings = doorsArea + windowsArea

        if (openings >= grossArea) {
            return CalcResult.Error("El área de puertas y ventanas no puede ser igual o mayor que la pared total.")
        }

        val netArea = grossArea - openings
        val blockLm = (input.blockLengthCm + input.jointCm) / 100.0
        val blockHm = (input.blockHeightCm + input.jointCm) / 100.0
        val effectiveUnitArea = blockLm * blockHm
        if (effectiveUnitArea <= 0.0) {
            return CalcResult.Error("Dimensiones efectivas del bloque inválidas.")
        }

        val blocksPerM2 = 1.0 / effectiveUnitArea
        val blocksExact = netArea * blocksPerM2
        val blocksWithWaste = ceil(blocksExact * (1.0 + input.wastePercent / 100.0)).toInt()

        // Mortar volume in joints (bed joint + head joint across block thickness)
        val wallThickM = input.wallThicknessCm / 100.0
        val jointM = input.jointCm / 100.0
        val mortarPerBlockM3 = ((input.blockLengthCm / 100.0) + (input.blockHeightCm / 100.0) + jointM) * jointM * wallThickM
        val mortarM3 = mortarPerBlockM3 * blocksWithWaste * 1.15 // +15% placement loss

        val blockCost = NumberFmt.round2(blocksWithWaste * max(0.0, input.blockUnitPrice))
        val mortarCost = NumberFmt.round2(mortarM3 * max(0.0, input.mortarM3Price))

        return CalcResult.Success(
            WallCalcOutput(
                grossAreaM2 = NumberFmt.round2(grossArea),
                doorsAreaM2 = NumberFmt.round2(doorsArea),
                windowsAreaM2 = NumberFmt.round2(windowsArea),
                openingsAreaM2 = NumberFmt.round2(openings),
                netAreaM2 = NumberFmt.round2(netArea),
                blocksPerM2 = NumberFmt.round2(blocksPerM2),
                blocksExact = NumberFmt.round1Or2(blocksExact),
                blocksWithWaste = blocksWithWaste,
                mortarVolumeM3 = NumberFmt.round3(mortarM3),
                blockCost = blockCost,
                mortarCost = mortarCost,
                totalCost = NumberFmt.round2(blockCost + mortarCost),
                notes = "Bloque ${input.blockType} (${NumberFmt.format(input.blockLengthCm, 1)}×${NumberFmt.format(input.blockHeightCm, 1)} cm), junta ${NumberFmt.format(input.jointCm, 1)} cm."
            )
        )
    }

    fun calculateFloor(input: FloorCalcInput): CalcResult<FloorCalcOutput> {
        if (input.roomLengthM <= 0 || input.roomWidthM <= 0) {
            return CalcResult.Error("El largo y el ancho de la habitación deben ser mayores que cero.")
        }
        if (input.tileLengthCm <= 0 || input.tileWidthCm <= 0) {
            return CalcResult.Error("El tamaño de la losa debe ser mayor que cero.")
        }
        if (input.wastePercent < 0 || input.wastePercent > 50) {
            return CalcResult.Error("El desperdicio debe estar entre 0% y 50%.")
        }
        if (input.jointMm < 0 || input.jointMm > 20) {
            return CalcResult.Error("La junta debe estar entre 0 y 20 mm.")
        }

        val area = input.roomLengthM * input.roomWidthM
        val areaWithWaste = area * (1.0 + input.wastePercent / 100.0)
        val tileLM = (input.tileLengthCm + input.jointMm / 10.0) / 100.0
        val tileWM = (input.tileWidthCm + input.jointMm / 10.0) / 100.0
        val singleTileArea = tileLM * tileWM
        if (singleTileArea <= 0.0) {
            return CalcResult.Error("Área de losa inválida.")
        }

        val tilesExact = area / singleTileArea
        val tilesWithWaste = ceil(areaWithWaste / singleTileArea).toInt()
        val adhesiveKg = areaWithWaste * max(0.0, input.adhesiveKgPerM2)
        val bagSize = input.bagKg.coerceAtLeast(1.0)
        val bags = ceil(adhesiveKg / bagSize).toInt()

        val tileCost = when (input.priceMode) {
            TilePriceMode.PER_UNIT -> tilesWithWaste * max(0.0, input.tilePrice)
            TilePriceMode.PER_M2 -> areaWithWaste * max(0.0, input.tilePrice)
        }
        val extra = max(0.0, input.extraMaterialCost)

        return CalcResult.Success(
            FloorCalcOutput(
                areaM2 = NumberFmt.round2(area),
                areaWithWasteM2 = NumberFmt.round2(areaWithWaste),
                singleTileAreaM2 = NumberFmt.round3(singleTileArea),
                tilesExact = NumberFmt.round2(tilesExact),
                tilesWithWaste = tilesWithWaste,
                estimatedAdhesiveBags = bags,
                tileCost = NumberFmt.round2(tileCost),
                extraCost = NumberFmt.round2(extra),
                totalCost = NumberFmt.round2(tileCost + extra)
            )
        )
    }

    fun calculatePaint(input: PaintCalcInput): CalcResult<PaintCalcOutput> {
        val validLengths = input.wallLengthsM.filter { it > 0.0 }
        if (validLengths.isEmpty()) {
            return CalcResult.Error("Introduce al menos una pared con largo mayor que cero.")
        }
        if (input.wallHeightM <= 0) {
            return CalcResult.Error("La altura de las paredes debe ser mayor que cero.")
        }
        if (input.coverageM2PerLiter <= 0) {
            return CalcResult.Error("El rendimiento por litro debe ser mayor que cero.")
        }
        if (input.coats <= 0 || input.coats > 10) {
            return CalcResult.Error("El número de manos debe estar entre 1 y 10.")
        }
        if (input.wastePercent < 0 || input.wastePercent > 50) {
            return CalcResult.Error("El desperdicio debe estar entre 0% y 50%.")
        }

        val grossArea = validLengths.sum() * input.wallHeightM
        val openings = input.openingsAreaM2.coerceAtLeast(0.0)
        if (openings >= grossArea) {
            return CalcResult.Error("El área a descontar no puede ser igual o mayor que la superficie total.")
        }

        val netArea = grossArea - openings
        val totalPaintArea = netArea * input.coats
        val litersExact = (totalPaintArea / input.coverageM2PerLiter) * input.surfaceType.factor
        val litersWithWaste = litersExact * (1.0 + input.wastePercent / 100.0)
        val gallons = litersWithWaste / 3.78541
        val totalCost = litersWithWaste * max(0.0, input.pricePerLiter)

        return CalcResult.Success(
            PaintCalcOutput(
                grossAreaM2 = NumberFmt.round2(grossArea),
                openingsAreaM2 = NumberFmt.round2(openings),
                netAreaM2 = NumberFmt.round2(netArea),
                totalPaintAreaM2 = NumberFmt.round2(totalPaintArea),
                litersExact = NumberFmt.round2(litersExact),
                litersWithWaste = NumberFmt.round2(litersWithWaste),
                gallonsApprox = NumberFmt.round2(gallons),
                totalCost = NumberFmt.round2(totalCost)
            )
        )
    }

    fun calculateMortar(input: MortarCalcInput): CalcResult<MortarCalcOutput> {
        if (input.volumeM3 <= 0) {
            return CalcResult.Error("El volumen requerido debe ser mayor que cero.")
        }
        if (input.cementParts <= 0 || input.sandParts <= 0) {
            return CalcResult.Error("Las partes de cemento y arena deben ser mayores que cero.")
        }
        if (input.wastePercent < 0 || input.wastePercent > 50) {
            return CalcResult.Error("El desperdicio debe estar entre 0% y 50%.")
        }

        val volWithWaste = input.volumeM3 * (1.0 + input.wastePercent / 100.0)
        // Dry volume expansion factor ~1.30 (typical loose dry mix vs compacted wet mortar)
        val dryVolM3 = volWithWaste * 1.30
        val totalParts = input.cementParts + input.sandParts
        val cementVolM3 = dryVolM3 * (input.cementParts / totalParts)
        val sandVolM3 = dryVolM3 * (input.sandParts / totalParts)

        val bagVolM3 = (input.bagVolumeLiters.coerceAtLeast(10.0)) / 1000.0
        val cementBagsExact = cementVolM3 / bagVolM3
        val cementBagsRounded = ceil(cementBagsExact).toInt()
        val waterL = cementBagsExact * input.waterLitersPerBag.coerceAtLeast(10.0)

        val cCost = NumberFmt.round2(cementBagsRounded * max(0.0, input.cementBagPrice))
        val sCost = NumberFmt.round2(NumberFmt.round3(sandVolM3) * max(0.0, input.sandM3Price))

        return CalcResult.Success(
            MortarCalcOutput(
                baseVolumeM3 = NumberFmt.round3(input.volumeM3),
                volumeWithWasteM3 = NumberFmt.round3(volWithWaste),
                cementBagsExact = NumberFmt.round2(cementBagsExact),
                cementBagsRounded = cementBagsRounded,
                sandM3 = NumberFmt.round3(sandVolM3),
                waterLitersApprox = NumberFmt.round2(waterL),
                ratioLabel = "${NumberFmt.format(input.cementParts, 1)}:${NumberFmt.format(input.sandParts, 1)}",
                cementCost = cCost,
                sandCost = sCost,
                totalCost = NumberFmt.round2(cCost + sCost),
                safetyNote = "Solo referencia para trabajos no estructurales (pega de tabiques y repellos). El agua es orientativa según humedad de la arena."
            )
        )
    }

    fun calculateBlocks(input: BlockCalcInput): CalcResult<BlockCalcOutput> {
        if (input.areaM2 <= 0) {
            return CalcResult.Error("El área neta debe ser mayor que cero.")
        }
        if (input.blockLengthCm <= 0 || input.blockHeightCm <= 0 || input.blockThicknessCm <= 0) {
            return CalcResult.Error("Las dimensiones del bloque deben ser mayores que cero.")
        }
        if (input.jointCm < 0 || input.jointCm > 5) {
            return CalcResult.Error("La junta debe estar entre 0 y 5 cm.")
        }
        if (input.wastePercent < 0 || input.wastePercent > 50) {
            return CalcResult.Error("El desperdicio debe estar entre 0% y 50%.")
        }

        val effL = (input.blockLengthCm + input.jointCm) / 100.0
        val effH = (input.blockHeightCm + input.jointCm) / 100.0
        val effArea = effL * effH
        if (effArea <= 0.0) {
            return CalcResult.Error("Dimensiones inválidas.")
        }
        val perM2 = 1.0 / effArea
        val net = input.areaM2 * perM2
        val withWaste = ceil(net * (1.0 + input.wastePercent / 100.0)).toInt()

        val jointM = input.jointCm / 100.0
        val thickM = input.blockThicknessCm / 100.0
        val mortarPerBlockL = ((input.blockLengthCm / 100.0) + (input.blockHeightCm / 100.0) + jointM) * jointM * thickM * 1000.0
        val mortarPerM2L = mortarPerBlockL * perM2 * 1.15
        val totalMortarL = mortarPerM2L * input.areaM2
        val weight = withWaste * max(0.0, input.unitWeightKg)
        val cost = withWaste * max(0.0, input.unitPrice)

        return CalcResult.Success(
            BlockCalcOutput(
                areaM2 = NumberFmt.round2(input.areaM2),
                effectiveUnitAreaM2 = NumberFmt.round3(effArea),
                blocksPerM2 = NumberFmt.round2(perM2),
                blocksNet = NumberFmt.round2(net),
                blocksWithWaste = withWaste,
                mortarPerM2Liters = NumberFmt.round2(mortarPerM2L),
                totalMortarLiters = NumberFmt.round2(totalMortarL),
                totalWeightKg = NumberFmt.round2(weight),
                totalCost = NumberFmt.round2(cost)
            )
        )
    }

    private fun NumberFmt.round1Or2(value: Double): Double = round2(value)
}
