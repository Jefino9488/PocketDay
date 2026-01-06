package app.pocketday.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import app.pocketday.data.local.db.dao.BudgetDao
import app.pocketday.data.local.db.dao.MealSlotDao
import app.pocketday.data.local.db.dao.SuggestionHistoryDao
import app.pocketday.data.local.db.dao.TransactionDao
import app.pocketday.data.local.db.entity.BudgetEntity
import app.pocketday.data.local.db.entity.MealSlotEntity
import app.pocketday.data.local.db.entity.SuggestionHistoryEntity
import app.pocketday.data.local.db.entity.TransactionEntity

@Database(
    entities = [
        TransactionEntity::class,
        BudgetEntity::class,
        MealSlotEntity::class,
        SuggestionHistoryEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class PocketDayDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun budgetDao(): BudgetDao
    abstract fun mealSlotDao(): MealSlotDao
    abstract fun suggestionHistoryDao(): SuggestionHistoryDao
}
