package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ConstruyeApp
import com.example.data.local.BudgetEntity
import com.example.data.local.BudgetItemEntity
import com.example.data.local.CalculationEntity
import com.example.data.local.ProjectEntity
import com.example.data.local.RoomDesignEntity
import com.example.data.local.WorkTaskEntity
import com.example.data.prefs.AppSettings
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as ConstruyeApp
    private val repository = app.repository
    private val settingsStore = app.settingsStore

    val settings: StateFlow<AppSettings> = settingsStore.settings

    val projects: StateFlow<List<ProjectEntity>> = repository.projects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val calculations: StateFlow<List<CalculationEntity>> = repository.calculations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val budgets: StateFlow<List<BudgetEntity>> = repository.budgets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val budgetItems: StateFlow<List<BudgetItemEntity>> = repository.allBudgetItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val roomDesigns: StateFlow<List<RoomDesignEntity>> = repository.roomDesigns
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val workTasks: StateFlow<List<WorkTaskEntity>> = repository.workTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            if (!settingsStore.settings.value.sampleDataSeeded) {
                repository.seedSampleDataIfEmpty(settingsStore.settings.value.currency)
                settingsStore.markSampleSeeded()
            }
        }
    }

    fun updateSettings(transform: (AppSettings) -> AppSettings) = settingsStore.update(transform)

    fun saveProject(project: ProjectEntity, addDefaultStages: Boolean = false, onSaved: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.saveProject(project)
            if (addDefaultStages && project.id == 0L) {
                repository.addDefaultStagesForProject(id)
            }
            onSaved(id)
        }
    }

    fun deleteProject(project: ProjectEntity) {
        viewModelScope.launch { repository.deleteProject(project) }
    }

    fun saveCalculation(calc: CalculationEntity, onSaved: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.saveCalculation(calc)
            onSaved(id)
        }
    }

    fun deleteCalculation(calc: CalculationEntity) {
        viewModelScope.launch { repository.deleteCalculation(calc) }
    }

    fun saveBudget(budget: BudgetEntity, onSaved: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.saveBudget(budget)
            onSaved(id)
        }
    }

    fun deleteBudget(budget: BudgetEntity) {
        viewModelScope.launch { repository.deleteBudget(budget) }
    }

    fun duplicateBudget(budget: BudgetEntity, onDone: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.duplicateBudget(budget)
            onDone(id)
        }
    }

    fun saveBudgetItem(item: BudgetItemEntity) {
        viewModelScope.launch { repository.saveBudgetItem(item) }
    }

    fun deleteBudgetItem(item: BudgetItemEntity) {
        viewModelScope.launch { repository.deleteBudgetItem(item) }
    }

    fun saveRoomDesign(design: RoomDesignEntity, onSaved: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.saveRoomDesign(design)
            onSaved(id)
        }
    }

    fun deleteRoomDesign(design: RoomDesignEntity) {
        viewModelScope.launch { repository.deleteRoomDesign(design) }
    }

    fun saveTask(task: WorkTaskEntity) {
        viewModelScope.launch { repository.saveTask(task) }
    }

    fun toggleTask(task: WorkTaskEntity) {
        viewModelScope.launch { repository.toggleTask(task) }
    }

    fun deleteTask(task: WorkTaskEntity) {
        viewModelScope.launch { repository.deleteTask(task) }
    }

    fun addDefaultStages(projectId: Long) {
        viewModelScope.launch { repository.addDefaultStagesForProject(projectId) }
    }

    fun restoreSampleData(onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.seedSampleDataIfEmpty(settings.value.currency)
            onDone()
        }
    }

    fun clearAllData(onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.clearAllData()
            onDone()
        }
    }
}
