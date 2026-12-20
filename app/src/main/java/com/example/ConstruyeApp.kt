package com.example

import android.app.Application
import com.example.data.local.ConstruyeDatabase
import com.example.data.prefs.SettingsStore
import com.example.data.repository.ConstruyeRepository

class ConstruyeApp : Application() {
    lateinit var database: ConstruyeDatabase
        private set
    lateinit var repository: ConstruyeRepository
        private set
    lateinit var settingsStore: SettingsStore
        private set

    override fun onCreate() {
        super.onCreate()
        database = ConstruyeDatabase.getInstance(this)
        repository = ConstruyeRepository(
            projectDao = database.projectDao(),
            calculationDao = database.calculationDao(),
            budgetDao = database.budgetDao(),
            roomDesignDao = database.roomDesignDao(),
            workTaskDao = database.workTaskDao()
        )
        settingsStore = SettingsStore(this)
    }
}
