package app.pocketday.di

import android.content.Context
import androidx.room.Room
import app.pocketday.data.local.db.PocketDayDatabase
import app.pocketday.data.local.db.dao.BudgetDao
import app.pocketday.data.local.db.dao.MealSlotDao
import app.pocketday.data.local.db.dao.SuggestionHistoryDao
import app.pocketday.data.local.db.dao.TransactionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): PocketDayDatabase {
        return Room.databaseBuilder(
            context,
            PocketDayDatabase::class.java,
            "pocketday.db"
        ).build()
    }

    @Provides
    fun provideTransactionDao(db: PocketDayDatabase): TransactionDao = db.transactionDao()

    @Provides
    fun provideBudgetDao(db: PocketDayDatabase): BudgetDao = db.budgetDao()

    @Provides
    fun provideMealSlotDao(db: PocketDayDatabase): MealSlotDao = db.mealSlotDao()

    @Provides
    fun provideSuggestionHistoryDao(db: PocketDayDatabase): SuggestionHistoryDao = db.suggestionHistoryDao()
}
