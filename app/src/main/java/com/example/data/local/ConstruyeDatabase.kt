package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ProjectEntity::class,
        CalculationEntity::class,
        BudgetEntity::class,
        BudgetItemEntity::class,
        RoomDesignEntity::class,
        WorkTaskEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ConstruyeDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao
    abstract fun calculationDao(): CalculationDao
    abstract fun budgetDao(): BudgetDao
    abstract fun roomDesignDao(): RoomDesignDao
    abstract fun workTaskDao(): WorkTaskDao

    companion object {
        @Volatile
        private var INSTANCE: ConstruyeDatabase? = null

        fun getInstance(context: Context): ConstruyeDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ConstruyeDatabase::class.java,
                    "construyeia_local.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
