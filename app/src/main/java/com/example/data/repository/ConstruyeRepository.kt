package com.example.data.repository

import com.example.data.local.BudgetDao
import com.example.data.local.BudgetEntity
import com.example.data.local.BudgetItemEntity
import com.example.data.local.CalculationDao
import com.example.data.local.CalculationEntity
import com.example.data.local.ProjectDao
import com.example.data.local.ProjectEntity
import com.example.data.local.RoomDesignDao
import com.example.data.local.RoomDesignEntity
import com.example.data.local.WorkTaskDao
import com.example.data.local.WorkTaskEntity
import com.example.domain.RoomDesignCodec
import com.example.domain.RoomElement
import com.example.domain.RoomElementType
import kotlinx.coroutines.flow.Flow

class ConstruyeRepository(
    private val projectDao: ProjectDao,
    private val calculationDao: CalculationDao,
    private val budgetDao: BudgetDao,
    private val roomDesignDao: RoomDesignDao,
    private val workTaskDao: WorkTaskDao
) {
    val projects: Flow<List<ProjectEntity>> = projectDao.getAllProjects()
    val calculations: Flow<List<CalculationEntity>> = calculationDao.getAllCalculations()
    val budgets: Flow<List<BudgetEntity>> = budgetDao.getAllBudgets()
    val allBudgetItems: Flow<List<BudgetItemEntity>> = budgetDao.getAllItems()
    val roomDesigns: Flow<List<RoomDesignEntity>> = roomDesignDao.getAllDesigns()
    val workTasks: Flow<List<WorkTaskEntity>> = workTaskDao.getAllTasks()

    // Projects
    suspend fun saveProject(project: ProjectEntity): Long {
        val now = System.currentTimeMillis()
        return if (project.id == 0L) {
            projectDao.insertProject(project.copy(createdAt = now, updatedAt = now))
        } else {
            projectDao.updateProject(project.copy(updatedAt = now))
            project.id
        }
    }

    suspend fun deleteProject(project: ProjectEntity) = projectDao.deleteProject(project)

    // Calculations
    suspend fun saveCalculation(calc: CalculationEntity): Long = calculationDao.insertCalculation(calc)
    suspend fun deleteCalculation(calc: CalculationEntity) = calculationDao.deleteCalculation(calc)

    // Budgets
    suspend fun saveBudget(budget: BudgetEntity): Long {
        val now = System.currentTimeMillis()
        return if (budget.id == 0L) {
            budgetDao.insertBudget(budget.copy(createdAt = now, updatedAt = now))
        } else {
            budgetDao.updateBudget(budget.copy(updatedAt = now))
            budget.id
        }
    }

    suspend fun deleteBudget(budget: BudgetEntity) = budgetDao.deleteBudget(budget)

    suspend fun duplicateBudget(budget: BudgetEntity): Long {
        val now = System.currentTimeMillis()
        val copyId = budgetDao.insertBudget(
            budget.copy(
                id = 0L,
                title = "${budget.title} (Copia)",
                createdAt = now,
                updatedAt = now
            )
        )
        val originalItems = budgetDao.getItemsForBudget(budget.id)
        if (originalItems.isNotEmpty()) {
            budgetDao.insertItems(originalItems.map { it.copy(id = 0L, budgetId = copyId) })
        }
        return copyId
    }

    suspend fun saveBudgetItem(item: BudgetItemEntity): Long {
        return if (item.id == 0L) {
            budgetDao.insertItem(item)
        } else {
            budgetDao.updateItem(item)
            item.id
        }
    }

    suspend fun deleteBudgetItem(item: BudgetItemEntity) = budgetDao.deleteItem(item)

    suspend fun getBudgetItemsOnce(budgetId: Long): List<BudgetItemEntity> =
        budgetDao.getItemsForBudget(budgetId)

    // Room Designs
    suspend fun saveRoomDesign(design: RoomDesignEntity): Long {
        val now = System.currentTimeMillis()
        return if (design.id == 0L) {
            roomDesignDao.insertDesign(design.copy(createdAt = now, updatedAt = now))
        } else {
            roomDesignDao.updateDesign(design.copy(updatedAt = now))
            design.id
        }
    }

    suspend fun deleteRoomDesign(design: RoomDesignEntity) = roomDesignDao.deleteDesign(design)

    // Planner Tasks
    suspend fun saveTask(task: WorkTaskEntity): Long {
        return if (task.id == 0L) {
            workTaskDao.insertTask(task)
        } else {
            workTaskDao.updateTask(task)
            task.id
        }
    }

    suspend fun toggleTask(task: WorkTaskEntity) {
        workTaskDao.updateTask(task.copy(isCompleted = !task.isCompleted))
    }

    suspend fun deleteTask(task: WorkTaskEntity) = workTaskDao.deleteTask(task)

    suspend fun addDefaultStagesForProject(projectId: Long) {
        val defaults = listOf(
            "Preparación" to "Medir el espacio y verificar herramientas",
            "Limpieza" to "Retirar polvo, escombros y despejar el área",
            "Excavación" to "Revisión previa (solo zanjas menores no estructurales)",
            "Construcción de paredes" to "Levantar paredes divisorias con hilo y nivel",
            "Instalaciones" to "Coordinar plomería o electricidad con personal capacitado",
            "Terminaciones" to "Repello fino y nivelación de superficies",
            "Pintura" to "Sellador, dos manos de pintura y limpieza final"
        )
        workTaskDao.insertTasks(
            defaults.mapIndexed { idx, (stage, title) ->
                WorkTaskEntity(
                    projectId = projectId,
                    stageName = stage,
                    title = title,
                    isCompleted = false,
                    dueDate = "",
                    notes = "",
                    sortOrder = idx
                )
            }
        )
    }

    suspend fun clearAllData() {
        workTaskDao.clearAll()
        roomDesignDao.clearAll()
        budgetDao.clearAll()
        calculationDao.clearAll()
        projectDao.clearAll()
    }

    suspend fun seedSampleDataIfEmpty(currency: String = "CUP") {
        if (projectDao.count() > 0) return
        val now = System.currentTimeMillis()

        val p1 = projectDao.insertProject(
            ProjectEntity(
                name = "Ejemplo: Reparación de sala",
                description = "Pintura interior, cambio de losas y pequeña división no portante.",
                locationNote = "Vivienda principal",
                currency = currency,
                status = "En curso",
                notes = "Registro de ejemplo editable. Puedes modificarlo o eliminarlo desde Mis Proyectos.",
                createdAt = now - 86_400_000L * 4,
                updatedAt = now
            )
        )

        calculationDao.insertCalculation(
            CalculationEntity(
                projectId = p1,
                type = "PAREDES",
                title = "Pared divisoria sala (ejemplo)",
                summary = "Área neta: 8.60 m² · 115 bloques (10% desp.)",
                details = "Pared: 4.0 × 2.6 m (10.40 m²)\nPuerta: 0.9 × 2.0 m (1.80 m²)\nBloque 15×20×40 cm, junta 1.5 cm\nMortero estimado: 0.24 m³",
                totalCost = 0.0,
                currency = currency,
                wastePercent = 10.0,
                createdAt = now - 86_400_000L * 3
            )
        )

        calculationDao.insertCalculation(
            CalculationEntity(
                projectId = p1,
                type = "PINTURA",
                title = "Pintura interior sala (ejemplo)",
                summary = "Área: 32.0 m² · 7.9 L (2 manos)",
                details = "Superficie lisa, rendimiento 9 m²/L\nDesperdicio: 10%\nAproximadamente 2.1 galones",
                totalCost = 0.0,
                currency = currency,
                wastePercent = 10.0,
                createdAt = now - 86_400_000L * 2
            )
        )

        val b1 = budgetDao.insertBudget(
            BudgetEntity(
                projectId = p1,
                title = "Presupuesto sala (ejemplo)",
                note = "Precios ilustrativos editables según tu localidad.",
                currency = currency,
                laborCost = 0.0,
                extraCost = 0.0,
                discountPercent = 0.0,
                createdAt = now - 86_400_000L * 2,
                updatedAt = now
            )
        )
        budgetDao.insertItems(
            listOf(
                BudgetItemEntity(budgetId = b1, name = "Bloques 15×20×40 cm", quantity = 115.0, unit = "u", unitPrice = 0.0),
                BudgetItemEntity(budgetId = b1, name = "Cemento (bolsas)", quantity = 4.0, unit = "bolsa", unitPrice = 0.0),
                BudgetItemEntity(budgetId = b1, name = "Arena lavada", quantity = 0.5, unit = "m³", unitPrice = 0.0),
                BudgetItemEntity(budgetId = b1, name = "Pintura interior", quantity = 8.0, unit = "L", unitPrice = 0.0)
            )
        )

        val sampleElements = listOf(
            RoomElement(1L, RoomElementType.DOOR, 0.28f, 1.0f, 0.9f, orientation = 2, label = "Puerta"),
            RoomElement(2L, RoomElementType.WINDOW, 0.5f, 0.0f, 1.2f, orientation = 0, label = "Ventana"),
            RoomElement(3L, RoomElementType.WALL, 0.55f, 0.45f, 1.8f, orientation = 1, label = "División")
        )
        roomDesignDao.insertDesign(
            RoomDesignEntity(
                projectId = p1,
                name = "Croquis sala 4×3.5 m (ejemplo)",
                lengthM = 4.0,
                widthM = 3.5,
                heightM = 2.6,
                elementsData = RoomDesignCodec.encode(sampleElements),
                notes = "Ejemplo editable de distribución básica.",
                createdAt = now - 86_400_000L,
                updatedAt = now
            )
        )

        workTaskDao.insertTasks(
            listOf(
                WorkTaskEntity(projectId = p1, stageName = "Preparación", title = "Tomar medidas de paredes y piso", isCompleted = true, dueDate = "Día 1", notes = "Verificar desniveles", sortOrder = 0),
                WorkTaskEntity(projectId = p1, stageName = "Limpieza", title = "Despejar muebles y barrer superficie", isCompleted = true, dueDate = "Día 2", notes = "", sortOrder = 1),
                WorkTaskEntity(projectId = p1, stageName = "Construcción de paredes", title = "Levantar división ligera", isCompleted = false, dueDate = "Día 3", notes = "No portante", sortOrder = 2),
                WorkTaskEntity(projectId = p1, stageName = "Terminaciones", title = "Repellar y lijar imperfecciones", isCompleted = false, dueDate = "Día 5", notes = "", sortOrder = 3),
                WorkTaskEntity(projectId = p1, stageName = "Pintura", title = "Aplicar sellador y 2 manos de pintura", isCompleted = false, dueDate = "Día 7", notes = "", sortOrder = 4)
            )
        )
    }
}
