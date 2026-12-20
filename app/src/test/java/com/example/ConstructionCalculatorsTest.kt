package com.example

import com.example.data.local.BudgetEntity
import com.example.data.local.BudgetItemEntity
import com.example.domain.BudgetCalculator
import com.example.domain.CalcResult
import com.example.domain.ConstructionCalculators
import com.example.domain.FloorCalcInput
import com.example.domain.GeneralWorkType
import com.example.domain.LengthUnit
import com.example.domain.MaterialCalcInput
import com.example.domain.MortarCalcInput
import com.example.domain.MortarWorkType
import com.example.domain.OfflineAssistantEngine
import com.example.domain.PaintCalcInput
import com.example.domain.RoomDesignCodec
import com.example.domain.RoomElement
import com.example.domain.RoomElementType
import com.example.domain.SurfaceType
import com.example.domain.TilePriceMode
import com.example.domain.WallCalcInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ConstructionCalculatorsTest {

    @Test
    fun wallCalculator_deductsOpeningsAndAddsWaste() {
        val res = ConstructionCalculators.calculateWall(
            WallCalcInput(
                lengthM = 4.0,
                heightM = 2.5,
                wallThicknessCm = 15.0,
                blockType = "15x20x40",
                blockLengthCm = 40.0,
                blockHeightCm = 20.0,
                jointCm = 1.5,
                doorWidthM = 1.0,
                doorHeightM = 2.0,
                doorCount = 1,
                windowWidthM = 1.0,
                windowHeightM = 1.0,
                windowCount = 1,
                wastePercent = 10.0,
                blockUnitPrice = 100.0,
                mortarM3Price = 0.0
            )
        )
        assertTrue(res is CalcResult.Success)
        val out = (res as CalcResult.Success).data
        assertEquals(10.0, out.grossAreaM2, 0.01)
        assertEquals(3.0, out.openingsAreaM2, 0.01)
        assertEquals(7.0, out.netAreaM2, 0.01)
        assertTrue(out.blocksWithWaste > 0)
    }

    @Test
    fun wallCalculator_rejectsOpeningsLargerThanWall() {
        val res = ConstructionCalculators.calculateWall(
            WallCalcInput(2.0, 2.0, 15.0, "15", 40.0, 20.0, 1.5, 2.0, 2.0, 1, 0.0, 0.0, 0, 10.0, 0.0, 0.0)
        )
        assertTrue(res is CalcResult.Error)
    }

    @Test
    fun floorCalculator_computesTilesAndPrice() {
        val res = ConstructionCalculators.calculateFloor(
            FloorCalcInput(4.0, 4.0, 40.0, 40.0, 0.0, 10.0, TilePriceMode.PER_UNIT, 50.0, 200.0)
        )
        assertTrue(res is CalcResult.Success)
        val out = (res as CalcResult.Success).data
        assertEquals(16.0, out.areaM2, 0.01)
        assertEquals(110, out.tilesWithWaste)
        assertEquals(5700.0, out.totalCost, 0.01)
    }

    @Test
    fun paintCalculator_computesCoatsAndSurfaceFactor() {
        val res = ConstructionCalculators.calculatePaint(
            PaintCalcInput(listOf(4.0, 4.0), 2.5, 2.0, 9.0, 2, SurfaceType.LISA, 10.0, 0.0)
        )
        assertTrue(res is CalcResult.Success)
        val out = (res as CalcResult.Success).data
        assertEquals(18.0, out.netAreaM2, 0.01)
        assertEquals(36.0, out.totalPaintAreaM2, 0.01)
        assertEquals(4.4, out.litersWithWaste, 0.05)
    }

    @Test
    fun mortarCalculator_handlesCustomRatio() {
        val res = ConstructionCalculators.calculateMortar(
            MortarCalcInput(1.0, MortarWorkType.PEGA_TABIQUE, 1.0, 5.0, 10.0, cementBagPrice = 100.0, sandM3Price = 500.0)
        )
        assertTrue(res is CalcResult.Success)
        val out = (res as CalcResult.Success).data
        assertEquals("1:5", out.ratioLabel)
        assertTrue(out.cementBagsRounded > 0)
        assertTrue(out.sandM3 > 0)
    }

    @Test
    fun budgetCalculator_appliesDiscountAfterExtras() {
        val b = BudgetEntity(id = 1, title = "Test", currency = "CUP", laborCost = 200.0, extraCost = 100.0, discountPercent = 10.0)
        val items = listOf(BudgetItemEntity(budgetId = 1, name = "Cemento", quantity = 2.0, unit = "bolsa", unitPrice = 350.0))
        val s = BudgetCalculator.summarize(b, items)
        assertEquals(700.0, s.materialsSubtotal, 0.01)
        assertEquals(1000.0, s.grossSubtotal, 0.01)
        assertEquals(100.0, s.discountAmount, 0.01)
        assertEquals(900.0, s.total, 0.01)
    }

    @Test
    fun roomDesignCodec_roundTripsElements() {
        val original = listOf(
            RoomElement(1L, RoomElementType.DOOR, 0.3f, 1.0f, 0.9f, 2, "Principal"),
            RoomElement(2L, RoomElementType.WINDOW, 0.5f, 0.0f, 1.2f, 0, "Frente")
        )
        val decoded = RoomDesignCodec.decode(RoomDesignCodec.encode(original))
        assertEquals(2, decoded.size)
        assertEquals(RoomElementType.DOOR, decoded[0].type)
        assertEquals("Principal", decoded[0].label)
    }

    @Test
    fun assistant_blocksStructuralInstructions() {
        val r = OfflineAssistantEngine.recommendTool("Cómo calcular una columna y viga para losa estructural")
        assertNotNull(r.safetyReminder)
    }

    @Test
    fun generalMaterials_rejectsNegativeDimensions() {
        val res = ConstructionCalculators.calculateGeneralMaterials(
            MaterialCalcInput("Test", -2.0, 3.0, 0.1, LengthUnit.METERS, GeneralWorkType.PISO_RUSTICO, 10.0, true, true, false, false)
        )
        assertTrue(res is CalcResult.Error)
    }
}
