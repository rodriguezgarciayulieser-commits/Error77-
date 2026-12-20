package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects ORDER BY updatedAt DESC")
    fun getAllProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE id = :id LIMIT 1")
    fun observeProjectById(id: Long): Flow<ProjectEntity?>

    @Query("SELECT * FROM projects WHERE id = :id LIMIT 1")
    suspend fun getProjectById(id: Long): ProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: ProjectEntity): Long

    @Update
    suspend fun updateProject(project: ProjectEntity)

    @Delete
    suspend fun deleteProject(project: ProjectEntity)

    @Query("DELETE FROM projects")
    suspend fun clearAll()

    @Query("SELECT COUNT(*) FROM projects")
    suspend fun count(): Int
}

@Dao
interface CalculationDao {
    @Query("SELECT * FROM calculations ORDER BY createdAt DESC")
    fun getAllCalculations(): Flow<List<CalculationEntity>>

    @Query("SELECT * FROM calculations WHERE projectId = :projectId ORDER BY createdAt DESC")
    fun getCalculationsForProject(projectId: Long): Flow<List<CalculationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalculation(calc: CalculationEntity): Long

    @Delete
    suspend fun deleteCalculation(calc: CalculationEntity)

    @Query("DELETE FROM calculations")
    suspend fun clearAll()
}

@Dao
interface BudgetDao {
    @Query("SELECT * FROM budgets ORDER BY updatedAt DESC")
    fun getAllBudgets(): Flow<List<BudgetEntity>>

    @Query("SELECT * FROM budgets WHERE projectId = :projectId ORDER BY updatedAt DESC")
    fun getBudgetsForProject(projectId: Long): Flow<List<BudgetEntity>>

    @Query("SELECT * FROM budgets WHERE id = :id LIMIT 1")
    fun observeBudgetById(id: Long): Flow<BudgetEntity?>

    @Query("SELECT * FROM budgets WHERE id = :id LIMIT 1")
    suspend fun getBudgetById(id: Long): BudgetEntity?

    @Query("SELECT * FROM budget_items WHERE budgetId = :budgetId ORDER BY id ASC")
    fun observeItemsForBudget(budgetId: Long): Flow<List<BudgetItemEntity>>

    @Query("SELECT * FROM budget_items ORDER BY id ASC")
    fun getAllItems(): Flow<List<BudgetItemEntity>>

    @Query("SELECT * FROM budget_items WHERE budgetId = :budgetId ORDER BY id ASC")
    suspend fun getItemsForBudget(budgetId: Long): List<BudgetItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudget(budget: BudgetEntity): Long

    @Update
    suspend fun updateBudget(budget: BudgetEntity)

    @Delete
    suspend fun deleteBudget(budget: BudgetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: BudgetItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<BudgetItemEntity>)

    @Update
    suspend fun updateItem(item: BudgetItemEntity)

    @Delete
    suspend fun deleteItem(item: BudgetItemEntity)

    @Query("DELETE FROM budgets")
    suspend fun clearAll()
}

@Dao
interface RoomDesignDao {
    @Query("SELECT * FROM room_designs ORDER BY updatedAt DESC")
    fun getAllDesigns(): Flow<List<RoomDesignEntity>>

    @Query("SELECT * FROM room_designs WHERE projectId = :projectId ORDER BY updatedAt DESC")
    fun getDesignsForProject(projectId: Long): Flow<List<RoomDesignEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDesign(design: RoomDesignEntity): Long

    @Update
    suspend fun updateDesign(design: RoomDesignEntity)

    @Delete
    suspend fun deleteDesign(design: RoomDesignEntity)

    @Query("DELETE FROM room_designs")
    suspend fun clearAll()
}

@Dao
interface WorkTaskDao {
    @Query("SELECT * FROM work_tasks ORDER BY projectId ASC, sortOrder ASC, id ASC")
    fun getAllTasks(): Flow<List<WorkTaskEntity>>

    @Query("SELECT * FROM work_tasks WHERE projectId = :projectId ORDER BY sortOrder ASC, id ASC")
    fun getTasksForProject(projectId: Long): Flow<List<WorkTaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: WorkTaskEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<WorkTaskEntity>)

    @Update
    suspend fun updateTask(task: WorkTaskEntity)

    @Delete
    suspend fun deleteTask(task: WorkTaskEntity)

    @Query("DELETE FROM work_tasks")
    suspend fun clearAll()
}
