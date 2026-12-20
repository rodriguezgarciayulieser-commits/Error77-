package com.example.domain

import com.example.data.local.BudgetEntity
import com.example.data.local.BudgetItemEntity

data class BudgetSummary(
    val materialsSubtotal: Double,
    val laborCost: Double,
    val extraCost: Double,
    val grossSubtotal: Double,
    val discountAmount: Double,
    val total: Double
)

object BudgetCalculator {
    fun summarize(budget: BudgetEntity, items: List<BudgetItemEntity>): BudgetSummary {
        val matSub = items.sumOf { (it.quantity.coerceAtLeast(0.0) * it.unitPrice.coerceAtLeast(0.0)) }
        val labor = budget.laborCost.coerceAtLeast(0.0)
        val extra = budget.extraCost.coerceAtLeast(0.0)
        val gross = matSub + labor + extra
        val discPct = budget.discountPercent.coerceIn(0.0, 100.0)
        val discAmt = gross * (discPct / 100.0)
        val total = (gross - discAmt).coerceAtLeast(0.0)
        return BudgetSummary(
            materialsSubtotal = NumberFmt.round2(matSub),
            laborCost = NumberFmt.round2(labor),
            extraCost = NumberFmt.round2(extra),
            grossSubtotal = NumberFmt.round2(gross),
            discountAmount = NumberFmt.round2(discAmt),
            total = NumberFmt.round2(total)
        )
    }

    fun formatShareText(budget: BudgetEntity, items: List<BudgetItemEntity>): String {
        val summary = summarize(budget, items)
        val sb = StringBuilder()
        sb.appendLine("PRESUPUESTO — ${budget.title}")
        sb.appendLine("Generado con ConstruyeIA (offline)")
        if (budget.note.isNotBlank()) {
            sb.appendLine("Nota: ${budget.note}")
        }
        sb.appendLine("────────────────────────")
        sb.appendLine("MATERIALES:")
        if (items.isEmpty()) {
            sb.appendLine("  (Sin materiales añadidos)")
        } else {
            items.forEach { item ->
                val lineTotal = NumberFmt.round2(item.quantity * item.unitPrice)
                sb.appendLine("• ${item.name}: ${NumberFmt.format(item.quantity)} ${item.unit} × ${NumberFmt.money(item.unitPrice, budget.currency)} = ${NumberFmt.money(lineTotal, budget.currency)}")
            }
        }
        sb.appendLine("────────────────────────")
        sb.appendLine("Subtotal materiales: ${NumberFmt.money(summary.materialsSubtotal, budget.currency)}")
        if (summary.laborCost > 0) sb.appendLine("Mano de obra: ${NumberFmt.money(summary.laborCost, budget.currency)}")
        if (summary.extraCost > 0) sb.appendLine("Gastos adicionales: ${NumberFmt.money(summary.extraCost, budget.currency)}")
        if (summary.discountAmount > 0) sb.appendLine("Descuento (${NumberFmt.format(budget.discountPercent, 1)}%): -${NumberFmt.money(summary.discountAmount, budget.currency)}")
        sb.appendLine("TOTAL ESTIMADO: ${NumberFmt.money(summary.total, budget.currency)}")
        sb.appendLine()
        sb.appendLine("Aviso: Estimación orientativa basada en precios y medidas introducidas manualmente.")
        return sb.toString()
    }
}
