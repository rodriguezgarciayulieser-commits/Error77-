package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val description: String = "",
    val locationNote: String = "",
    val currency: String = "CUP",
    val status: String = "En curso",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "calculations",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("projectId")]
)
data class CalculationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val projectId: Long? = null,
    val type: String, // MATERIALES, PAREDES, PISOS, PINTURA, MORTERO, BLOQUES
    val title: String,
    val summary: String,
    val details: String,
    val totalCost: Double = 0.0,
    val currency: String = "CUP",
    val wastePercent: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "budgets",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("projectId")]
)
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val projectId: Long? = null,
    val title: String,
    val note: String = "",
    val currency: String = "CUP",
    val laborCost: Double = 0.0,
    val extraCost: Double = 0.0,
    val discountPercent: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "budget_items",
    foreignKeys = [
        ForeignKey(
            entity = BudgetEntity::class,
            parentColumns = ["id"],
            childColumns = ["budgetId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("budgetId")]
)
data class BudgetItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val budgetId: Long,
    val name: String,
    val quantity: Double,
    val unit: String = "u",
    val unitPrice: Double
)

@Entity(
    tableName = "room_designs",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("projectId")]
)
data class RoomDesignEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val projectId: Long? = null,
    val name: String,
    val lengthM: Double,
    val widthM: Double,
    val heightM: Double = 2.6,
    val elementsData: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "work_tasks",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("projectId")]
)
data class WorkTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val projectId: Long,
    val stageName: String,
    val title: String,
    val isCompleted: Boolean = false,
    val dueDate: String = "",
    val notes: String = "",
    val sortOrder: Int = 0
)
